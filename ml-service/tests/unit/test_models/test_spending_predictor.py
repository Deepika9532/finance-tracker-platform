import pytest
import pandas as pd
import numpy as np
from unittest.mock import Mock, patch
from models.spending_predictor import SpendingPredictorModel


class TestSpendingPredictorModel:
    """Unit tests for the SpendingPredictorModel class."""
    
    @pytest.fixture
    def model(self):
        """Create a fresh model instance for each test."""
        return SpendingPredictorModel()
    
    def test_initialization(self, model):
        """Test that the model initializes correctly."""
        assert model is not None
        assert model.model is None
        assert model.trained is False
        assert model.feature_names is None
    
    def test_train_method(self, model):
        """Test the train method with sample data."""
        # Create sample training data
        X_train = pd.DataFrame({
            'amount': [100, 200, 150, 300, 250],
            'category_encoded': [1, 2, 1, 3, 2],
            'day_of_week': [1, 2, 3, 4, 5],
            'month': [1, 1, 2, 2, 3]
        })
        y_train = [110, 210, 160, 310, 260]  # Sample spending amounts
        
        # Train the model
        model.train(X_train, y_train)
        
        # Verify the model was trained
        assert model.model is not None
        assert model.trained is True
        assert model.feature_names is not None
        assert len(model.feature_names) == X_train.shape[1]
    
    def test_predict_method_before_training(self, model):
        """Test that predict raises an exception when called before training."""
        X_test = pd.DataFrame({
            'amount': [120],
            'category_encoded': [1],
            'day_of_week': [2],
            'month': [1]
        })
        
        with pytest.raises(ValueError, match="Model must be trained before making predictions"):
            model.predict(X_test)
    
    def test_predict_method_after_training(self, model):
        """Test the predict method after training."""
        # Train the model first
        X_train = pd.DataFrame({
            'amount': [100, 200, 150, 300, 250],
            'category_encoded': [1, 2, 1, 3, 2],
            'day_of_week': [1, 2, 3, 4, 5],
            'month': [1, 1, 2, 2, 3]
        })
        y_train = [110, 210, 160, 310, 260]
        
        model.train(X_train, y_train)
        
        # Make predictions
        X_test = pd.DataFrame({
            'amount': [120, 180],
            'category_encoded': [1, 2],
            'day_of_week': [2, 3],
            'month': [1, 2]
        })
        
        predictions = model.predict(X_test)
        
        # Verify predictions
        assert len(predictions) == 2
        assert all(isinstance(pred, (int, float, np.number)) for pred in predictions)
    
    def test_evaluate_method(self, model):
        """Test the evaluate method."""
        # Train the model first
        X_train = pd.DataFrame({
            'amount': [100, 200, 150, 300, 250],
            'category_encoded': [1, 2, 1, 3, 2],
            'day_of_week': [1, 2, 3, 4, 5],
            'month': [1, 1, 2, 2, 3]
        })
        y_train = [110, 210, 160, 310, 260]
        
        model.train(X_train, y_train)
        
        # Evaluate the model
        X_test = pd.DataFrame({
            'amount': [120, 180],
            'category_encoded': [1, 2],
            'day_of_week': [2, 3],
            'month': [1, 2]
        })
        y_test = [125, 185]
        
        metrics = model.evaluate(X_test, y_test)
        
        # Verify metrics structure
        assert 'mse' in metrics
        assert 'rmse' in metrics
        assert 'mae' in metrics
        assert 'r2' in metrics
        assert isinstance(metrics['mse'], (int, float, np.number))
    
    def test_save_and_load_model(self, model, tmp_path):
        """Test saving and loading the model."""
        # Train the model first
        X_train = pd.DataFrame({
            'amount': [100, 200, 150, 300, 250],
            'category_encoded': [1, 2, 1, 3, 2],
            'day_of_week': [1, 2, 3, 4, 5],
            'month': [1, 1, 2, 2, 3]
        })
        y_train = [110, 210, 160, 310, 260]
        
        model.train(X_train, y_train)
        
        # Save the model
        model_path = tmp_path / "test_model.pkl"
        model.save(str(model_path))
        
        # Verify the file exists
        assert model_path.exists()
        
        # Create a new model instance and load the saved model
        new_model = SpendingPredictorModel()
        new_model.load(str(model_path))
        
        # Verify the new model is properly loaded
        assert new_model.model is not None
        assert new_model.trained is True
        assert new_model.feature_names is not None
    
    def test_feature_importance(self, model):
        """Test the feature_importance property."""
        # Train the model first
        X_train = pd.DataFrame({
            'amount': [100, 200, 150, 300, 250],
            'category_encoded': [1, 2, 1, 3, 2],
            'day_of_week': [1, 2, 3, 4, 5],
            'month': [1, 1, 2, 2, 3]
        })
        y_train = [110, 210, 160, 310, 260]
        
        model.train(X_train, y_train)
        
        # Get feature importances
        importances = model.feature_importance
        
        # Verify the structure of feature importances
        assert isinstance(importances, dict)
        assert len(importances) == X_train.shape[1]
        assert all(isinstance(value, (int, float, np.number)) for value in importances.values())
    
    def test_preprocessing_methods(self, model):
        """Test preprocessing helper methods."""
        # Test preprocess_features method
        raw_features = {
            'amount': 123.45,
            'category': 'food',
            'day_of_week': 2,
            'month': 3
        }
        
        processed_features = model.preprocess_features(raw_features)
        
        # Verify the output structure
        assert isinstance(processed_features, pd.DataFrame)
        assert 'amount' in processed_features.columns
        assert 'day_of_week' in processed_features.columns
        assert 'month' in processed_features.columns