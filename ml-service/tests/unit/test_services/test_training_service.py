import pytest
import pandas as pd
import numpy as np
from unittest.mock import Mock, patch, MagicMock
from services.training_service import TrainingService
from models.base_model import BaseModel


class TestTrainingService:
    """Unit tests for the TrainingService class."""
    
    @pytest.fixture
    def training_service(self):
        """Create a fresh training service instance for each test."""
        return TrainingService()
    
    def test_initialization(self, training_service):
        """Test that the training service initializes correctly."""
        assert training_service is not None
        assert training_service.model_factory is not None
        assert training_service.model_registry is not None
        assert hasattr(training_service, 'train_model')
        assert hasattr(training_service, 'evaluate_model')
    
    @patch('services.training_service.ModelFactory')
    def test_create_model(self, mock_factory_class):
        """Test creating a model through the service."""
        # Setup mock factory
        mock_factory = Mock()
        mock_model = Mock(spec=BaseModel)
        mock_factory.create_model.return_value = mock_model
        mock_factory_class.return_value = mock_factory
        
        # Create service with mocked factory
        service = TrainingService()
        service.model_factory = mock_factory
        
        # Create a model
        model = service.create_model("spending_predictor", {})
        
        # Verify the call was made correctly
        mock_factory.create_model.assert_called_once_with("spending_predictor", {})
        assert model is mock_model
    
    @patch('services.training_service.ModelFactory')
    def test_train_model(self, mock_factory_class):
        """Test training a model."""
        # Setup mock factory and model
        mock_factory = Mock()
        mock_model = Mock(spec=BaseModel)
        mock_model.train.return_value = None
        mock_factory.create_model.return_value = mock_model
        mock_factory_class.return_value = mock_factory
        
        # Create service with mocked factory
        service = TrainingService()
        service.model_factory = mock_factory
        
        # Prepare test data
        model_type = "spending_predictor"
        training_data = pd.DataFrame({
            'feature1': [1, 2, 3],
            'feature2': [4, 5, 6]
        })
        target_data = [7, 8, 9]
        user_id = "test_user"
        hyperparameters = {"n_estimators": 100}
        
        # Train the model
        result = service.train_model(model_type, training_data, target_data, user_id, hyperparameters)
        
        # Verify the model was trained
        mock_factory.create_model.assert_called_once_with(model_type, hyperparameters)
        mock_model.train.assert_called_once_with(training_data, target_data)
        assert result is mock_model
    
    @patch('services.training_service.ModelFactory')
    @patch('services.training_service.ModelRegistry')
    def test_train_and_register_model(self, mock_registry_class, mock_factory_class):
        """Test training and registering a model."""
        # Setup mocks
        mock_factory = Mock()
        mock_registry = Mock()
        mock_model = Mock(spec=BaseModel)
        mock_model.train.return_value = None
        mock_factory.create_model.return_value = mock_model
        mock_registry.register_model.return_value = None
        mock_factory_class.return_value = mock_factory
        mock_registry_class.return_value = mock_registry
        
        # Create service with mocked components
        service = TrainingService()
        service.model_factory = mock_factory
        service.model_registry = mock_registry
        
        # Prepare test data
        model_type = "spending_predictor"
        training_data = pd.DataFrame({
            'feature1': [1, 2, 3],
            'feature2': [4, 5, 6]
        })
        target_data = [7, 8, 9]
        user_id = "test_user"
        hyperparameters = {"n_estimators": 100}
        
        # Train and register the model
        result = service.train_and_register_model(model_type, training_data, target_data, user_id, hyperparameters)
        
        # Verify the model was trained and registered
        mock_factory.create_model.assert_called_once_with(model_type, hyperparameters)
        mock_model.train.assert_called_once_with(training_data, target_data)
        mock_registry.register_model.assert_called_once_with(user_id, model_type, mock_model)
        assert result is mock_model
    
    def test_validate_training_request_valid(self, training_service):
        """Test validating a valid training request."""
        request_data = {
            'model_type': 'spending_predictor',
            'user_id': 'test_user_123',
            'data': {
                'features': ['amount', 'category', 'day_of_week'],
                'target': 'predicted_amount',
                'training_data': 'path/to/training/data.csv'
            },
            'hyperparameters': {
                'n_estimators': 100,
                'max_depth': 10
            }
        }
        
        # Should not raise an exception
        training_service.validate_training_request(request_data)
    
    def test_validate_training_request_invalid(self, training_service):
        """Test validating an invalid training request."""
        # Missing required fields
        request_data = {
            'model_type': 'spending_predictor',
            # Missing user_id and data
        }
        
        with pytest.raises(ValueError, match="Missing required field"):
            training_service.validate_training_request(request_data)
    
    @patch('services.training_service.ModelFactory')
    def test_evaluate_model(self, mock_factory_class):
        """Test evaluating a model."""
        # Setup mock factory and model
        mock_factory = Mock()
        mock_model = Mock(spec=BaseModel)
        expected_metrics = {'accuracy': 0.95, 'precision': 0.92, 'recall': 0.90}
        mock_model.evaluate.return_value = expected_metrics
        mock_factory.create_model.return_value = mock_model
        mock_factory_class.return_value = mock_factory
        
        # Create service with mocked factory
        service = TrainingService()
        service.model_factory = mock_factory
        
        # Prepare test data
        model_type = "category_classifier"
        test_data = pd.DataFrame({
            'feature1': [1, 2, 3],
            'feature2': [4, 5, 6]
        })
        true_targets = [7, 8, 9]
        
        # Create and train a model first
        model = service.create_model(model_type, {})
        # Evaluate the model
        metrics = service.evaluate_model(model, test_data, true_targets)
        
        # Verify evaluation was called
        mock_model.evaluate.assert_called_once_with(test_data, true_targets)
        assert metrics == expected_metrics
    
    @patch('services.training_service.ModelFactory')
    def test_hyperparameter_tuning(self, mock_factory_class):
        """Test hyperparameter tuning."""
        # Setup mock factory and model
        mock_factory = Mock()
        mock_model = Mock(spec=BaseModel)
        mock_factory.create_model.return_value = mock_model
        mock_factory_class.return_value = mock_factory
        
        # Create service with mocked factory
        service = TrainingService()
        service.model_factory = mock_factory
        
        # Prepare test data
        model_type = "spending_predictor"
        training_data = pd.DataFrame({
            'feature1': [1, 2, 3, 4, 5],
            'feature2': [6, 7, 8, 9, 10]
        })
        target_data = [11, 12, 13, 14, 15]
        user_id = "test_user"
        param_grid = {
            'n_estimators': [50, 100, 200],
            'max_depth': [5, 10, 15]
        }
        
        # Perform hyperparameter tuning
        best_model, best_params, best_score = service.tune_hyperparameters(
            model_type, training_data, target_data, user_id, param_grid
        )
        
        # Verify the model was created and trained multiple times
        # (This would be more complex in a real scenario with actual hyperparameter tuning)
        assert best_model is mock_model
        assert isinstance(best_params, dict)
        assert isinstance(best_score, (int, float))
    
    @patch('services.training_service.ModelFactory')
    def test_cross_validation(self, mock_factory_class):
        """Test cross-validation."""
        # Setup mock factory and model
        mock_factory = Mock()
        mock_model = Mock(spec=BaseModel)
        mock_factory.create_model.return_value = mock_model
        mock_factory_class.return_value = mock_factory
        
        # Create service with mocked factory
        service = TrainingService()
        service.model_factory = mock_factory
        
        # Prepare test data
        model_type = "spending_predictor"
        training_data = pd.DataFrame({
            'feature1': [1, 2, 3, 4, 5, 6],
            'feature2': [7, 8, 9, 10, 11, 12]
        })
        target_data = [13, 14, 15, 16, 17, 18]
        cv_folds = 3
        
        # Perform cross-validation
        cv_scores = service.cross_validate(model_type, training_data, target_data, cv_folds)
        
        # Verify cross-validation was performed
        assert isinstance(cv_scores, list)
        assert len(cv_scores) == cv_folds
        assert all(isinstance(score, (int, float)) for score in cv_scores)
    
    def test_get_supported_models(self, training_service):
        """Test getting supported model types."""
        supported_models = training_service.get_supported_models()
        
        # Verify it returns a list of supported model types
        assert isinstance(supported_models, list)
        assert len(supported_models) > 0
        assert "spending_predictor" in supported_models
        assert "category_classifier" in supported_models
        assert "anomaly_detector" in supported_models
    
    @patch('services.training_service.ModelFactory')
    def test_train_model_with_error_handling(self, mock_factory_class):
        """Test training a model with error handling."""
        # Setup mock factory and model that raises an error
        mock_factory = Mock()
        mock_model = Mock(spec=BaseModel)
        mock_model.train.side_effect = Exception("Training failed")
        mock_factory.create_model.return_value = mock_model
        mock_factory_class.return_value = mock_factory
        
        # Create service with mocked factory
        service = TrainingService()
        service.model_factory = mock_factory
        
        # Prepare test data
        model_type = "spending_predictor"
        training_data = pd.DataFrame({
            'feature1': [1, 2, 3],
            'feature2': [4, 5, 6]
        })
        target_data = [7, 8, 9]
        user_id = "test_user"
        hyperparameters = {"n_estimators": 100}
        
        # Call train_model and expect an exception
        with pytest.raises(Exception, match="Training failed"):
            service.train_model(model_type, training_data, target_data, user_id, hyperparameters)