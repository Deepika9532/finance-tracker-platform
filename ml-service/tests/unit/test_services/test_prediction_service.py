import pytest
import pandas as pd
import numpy as np
from unittest.mock import Mock, patch, MagicMock
from services.prediction_service import PredictionService
from models.base_model import BaseModel


class TestPredictionService:
    """Unit tests for the PredictionService class."""
    
    @pytest.fixture
    def prediction_service(self):
        """Create a fresh prediction service instance for each test."""
        return PredictionService()
    
    def test_initialization(self, prediction_service):
        """Test that the prediction service initializes correctly."""
        assert prediction_service is not None
        assert prediction_service.model_registry is not None
        assert hasattr(prediction_service, 'predict')
        assert hasattr(prediction_service, 'batch_predict')
    
    def test_register_model(self, prediction_service):
        """Test registering a model with the service."""
        mock_model = Mock(spec=BaseModel)
        mock_model.name = "test_model"
        
        prediction_service.register_model("test_user", "spending_predictor", mock_model)
        
        # Verify the model was registered
        assert "test_user" in prediction_service.model_registry.users
        user_models = prediction_service.model_registry.users["test_user"]
        assert "spending_predictor" in user_models
    
    def test_get_model(self, prediction_service):
        """Test getting a registered model."""
        mock_model = Mock(spec=BaseModel)
        mock_model.name = "test_model"
        
        # Register the model first
        prediction_service.register_model("test_user", "spending_predictor", mock_model)
        
        # Get the model
        retrieved_model = prediction_service.get_model("test_user", "spending_predictor")
        
        # Verify the model was retrieved correctly
        assert retrieved_model is mock_model
    
    def test_get_model_not_found(self, prediction_service):
        """Test getting a model that doesn't exist."""
        with pytest.raises(ValueError, match="Model not found"):
            prediction_service.get_model("nonexistent_user", "nonexistent_model")
    
    @patch('services.prediction_service.ModelRegistry')
    def test_predict_method(self, mock_registry_class):
        """Test the predict method."""
        # Setup mock registry
        mock_registry = Mock()
        mock_registry.get_model.return_value = Mock(spec=BaseModel)
        mock_model = mock_registry.get_model.return_value
        mock_model.predict.return_value = [150.0]
        
        # Create service with mocked registry
        service = PredictionService()
        service.model_registry = mock_registry
        
        # Prepare test data
        user_id = "test_user"
        model_type = "spending_predictor"
        features = {
            'amount': 100.0,
            'category': 'food',
            'day_of_week': 1,
            'month': 3,
            'historical_avg': 75.5
        }
        
        # Call predict
        result = service.predict(user_id, model_type, features)
        
        # Verify the call was made correctly
        mock_registry.get_model.assert_called_once_with(user_id, model_type)
        mock_model.predict.assert_called_once()
        assert result == [150.0]
    
    @patch('services.prediction_service.ModelRegistry')
    def test_batch_predict_method(self, mock_registry_class):
        """Test the batch_predict method."""
        # Setup mock registry
        mock_registry = Mock()
        mock_registry.get_model.return_value = Mock(spec=BaseModel)
        mock_model = mock_registry.get_model.return_value
        mock_model.predict.return_value = [150.0, 200.0, 175.5]
        
        # Create service with mocked registry
        service = PredictionService()
        service.model_registry = mock_registry
        
        # Prepare test data
        user_id = "test_user"
        model_type = "spending_predictor"
        features_list = [
            {'amount': 100.0, 'category': 'food', 'day_of_week': 1, 'month': 3, 'historical_avg': 75.5},
            {'amount': 120.0, 'category': 'transport', 'day_of_week': 2, 'month': 3, 'historical_avg': 80.0},
            {'amount': 110.0, 'category': 'entertainment', 'day_of_week': 3, 'month': 3, 'historical_avg': 65.0}
        ]
        
        # Call batch_predict
        results = service.batch_predict(user_id, model_type, features_list)
        
        # Verify the call was made correctly
        mock_registry.get_model.assert_called_once_with(user_id, model_type)
        mock_model.predict.assert_called_once()
        assert len(results) == 3
        assert results == [150.0, 200.0, 175.5]
    
    def test_validate_prediction_request_valid(self, prediction_service):
        """Test validating a valid prediction request."""
        request_data = {
            'user_id': 'test_user_123',
            'model_type': 'spending_predictor',
            'features': {
                'amount': 100.0,
                'category': 'food',
                'day_of_week': 1,
                'month': 3,
                'historical_avg': 75.5
            }
        }
        
        # Should not raise an exception
        prediction_service.validate_prediction_request(request_data)
    
    def test_validate_prediction_request_invalid(self, prediction_service):
        """Test validating an invalid prediction request."""
        # Missing required fields
        request_data = {
            'user_id': 'test_user_123',
            # Missing model_type
            'features': {
                'amount': 100.0
            }
        }
        
        with pytest.raises(ValueError, match="Missing required field"):
            prediction_service.validate_prediction_request(request_data)
    
    @patch('services.prediction_service.ModelRegistry')
    def test_predict_with_preprocessing(self, mock_registry_class):
        """Test the predict method with preprocessing."""
        # Setup mock registry and model
        mock_registry = Mock()
        mock_model = Mock(spec=BaseModel)
        mock_model.preprocess_features.return_value = pd.DataFrame({'amount': [100.0]})
        mock_model.predict.return_value = [150.0]
        mock_registry.get_model.return_value = mock_model
        
        service = PredictionService()
        service.model_registry = mock_registry
        
        # Prepare test data
        user_id = "test_user"
        model_type = "spending_predictor"
        features = {'amount': 100.0}
        
        # Call predict
        result = service.predict(user_id, model_type, features)
        
        # Verify preprocessing was called
        mock_model.preprocess_features.assert_called_once_with(features)
        assert result == [150.0]
    
    @patch('services.prediction_service.ModelRegistry')
    def test_predict_with_error_handling(self, mock_registry_class):
        """Test the predict method with error handling."""
        # Setup mock registry and model that raises an error
        mock_registry = Mock()
        mock_model = Mock(spec=BaseModel)
        mock_model.predict.side_effect = Exception("Model prediction failed")
        mock_registry.get_model.return_value = mock_model
        
        service = PredictionService()
        service.model_registry = mock_registry
        
        # Prepare test data
        user_id = "test_user"
        model_type = "spending_predictor"
        features = {'amount': 100.0}
        
        # Call predict and expect an exception
        with pytest.raises(Exception, match="Model prediction failed"):
            service.predict(user_id, model_type, features)
    
    def test_get_available_models(self, prediction_service):
        """Test getting available models."""
        # Initially should return empty list
        available_models = prediction_service.get_available_models()
        assert available_models == []
        
        # Register a model
        mock_model = Mock(spec=BaseModel)
        mock_model.name = "test_model"
        prediction_service.register_model("test_user", "spending_predictor", mock_model)
        
        # Now should return the registered model info
        available_models = prediction_service.get_available_models()
        assert len(available_models) == 1
        assert available_models[0]['user_id'] == "test_user"
        assert available_models[0]['model_type'] == "spending_predictor"