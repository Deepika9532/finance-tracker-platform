import pytest
import pandas as pd
import numpy as np
from unittest.mock import Mock, patch
from models.category_classifier import CategoryClassifierModel


class TestCategoryClassifierModel:
    """Unit tests for the CategoryClassifierModel class."""
    
    @pytest.fixture
    def model(self):
        """Create a fresh model instance for each test."""
        return CategoryClassifierModel()
    
    def test_initialization(self, model):
        """Test that the model initializes correctly."""
        assert model is not None
        assert model.model is None
        assert model.trained is False
        assert model.label_encoder is not None
        assert model.vectorizer is not None
    
    def test_train_method(self, model):
        """Test the train method with sample data."""
        # Create sample training data
        X_train = pd.DataFrame({
            'description': ['grocery shopping', 'gas station', 'movie ticket', 'restaurant dinner', 'utility bill'],
            'amount': [85.30, 45.20, 12.50, 67.80, 120.00],
            'merchant_category': ['grocery', 'gas', 'entertainment', 'dining', 'utilities']
        })
        y_train = ['food', 'transport', 'entertainment', 'food', 'utilities']  # Categories to predict
        
        # Train the model
        model.train(X_train, y_train)
        
        # Verify the model was trained
        assert model.model is not None
        assert model.trained is True
        assert len(model.label_encoder.classes_) > 0
    
    def test_predict_method_before_training(self, model):
        """Test that predict raises an exception when called before training."""
        X_test = pd.DataFrame({
            'description': ['coffee shop purchase'],
            'amount': [4.50],
            'merchant_category': ['cafe']
        })
        
        with pytest.raises(ValueError, match="Model must be trained before making predictions"):
            model.predict(X_test)
    
    def test_predict_method_after_training(self, model):
        """Test the predict method after training."""
        # Train the model first
        X_train = pd.DataFrame({
            'description': ['grocery shopping', 'gas station', 'movie ticket', 'restaurant dinner', 'utility bill'],
            'amount': [85.30, 45.20, 12.50, 67.80, 120.00],
            'merchant_category': ['grocery', 'gas', 'entertainment', 'dining', 'utilities']
        })
        y_train = ['food', 'transport', 'entertainment', 'food', 'utilities']
        
        model.train(X_train, y_train)
        
        # Make predictions
        X_test = pd.DataFrame({
            'description': ['coffee shop purchase', 'pharmacy visit'],
            'amount': [4.50, 25.30],
            'merchant_category': ['cafe', 'healthcare']
        })
        
        predictions = model.predict(X_test)
        
        # Verify predictions
        assert len(predictions) == 2
        assert all(isinstance(pred, str) for pred in predictions)
        # All predictions should be in the training classes
        assert all(pred in ['food', 'transport', 'entertainment', 'utilities'] for pred in predictions)
    
    def test_predict_proba_method_after_training(self, model):
        """Test the predict_proba method after training."""
        # Train the model first
        X_train = pd.DataFrame({
            'description': ['grocery shopping', 'gas station', 'movie ticket', 'restaurant dinner', 'utility bill'],
            'amount': [85.30, 45.20, 12.50, 67.80, 120.00],
            'merchant_category': ['grocery', 'gas', 'entertainment', 'dining', 'utilities']
        })
        y_train = ['food', 'transport', 'entertainment', 'food', 'utilities']
        
        model.train(X_train, y_train)
        
        # Make probability predictions
        X_test = pd.DataFrame({
            'description': ['coffee shop purchase'],
            'amount': [4.50],
            'merchant_category': ['cafe']
        })
        
        probas = model.predict_proba(X_test)
        
        # Verify probabilities
        assert len(probas) == 1
        assert isinstance(probas[0], dict)
        assert len(probas[0]) == 4  # Number of unique classes in y_train
        assert all(0 <= prob <= 1 for prob in probas[0].values())
        # Probabilities should sum to approximately 1
        assert abs(sum(probas[0].values()) - 1.0) < 0.001
    
    def test_evaluate_method(self, model):
        """Test the evaluate method."""
        # Train the model first
        X_train = pd.DataFrame({
            'description': ['grocery shopping', 'gas station', 'movie ticket', 'restaurant dinner', 'utility bill'],
            'amount': [85.30, 45.20, 12.50, 67.80, 120.00],
            'merchant_category': ['grocery', 'gas', 'entertainment', 'dining', 'utilities']
        })
        y_train = ['food', 'transport', 'entertainment', 'food', 'utilities']
        
        model.train(X_train, y_train)
        
        # Evaluate the model
        X_test = pd.DataFrame({
            'description': ['coffee shop purchase', 'pharmacy visit'],
            'amount': [4.50, 25.30],
            'merchant_category': ['cafe', 'healthcare']
        })
        y_test = ['food', 'healthcare']  # Note: 'healthcare' wasn't in training, so will be mapped
        
        metrics = model.evaluate(X_test, y_test)
        
        # Verify metrics structure
        assert 'accuracy' in metrics
        assert 'precision' in metrics
        assert 'recall' in metrics
        assert 'f1' in metrics
        assert isinstance(metrics['accuracy'], (int, float, np.number))
    
    def test_save_and_load_model(self, model, tmp_path):
        """Test saving and loading the model."""
        # Train the model first
        X_train = pd.DataFrame({
            'description': ['grocery shopping', 'gas station', 'movie ticket', 'restaurant dinner', 'utility bill'],
            'amount': [85.30, 45.20, 12.50, 67.80, 120.00],
            'merchant_category': ['grocery', 'gas', 'entertainment', 'dining', 'utilities']
        })
        y_train = ['food', 'transport', 'entertainment', 'food', 'utilities']
        
        model.train(X_train, y_train)
        
        # Save the model
        model_path = tmp_path / "test_model.pkl"
        model.save(str(model_path))
        
        # Verify the file exists
        assert model_path.exists()
        
        # Create a new model instance and load the saved model
        new_model = CategoryClassifierModel()
        new_model.load(str(model_path))
        
        # Verify the new model is properly loaded
        assert new_model.model is not None
        assert new_model.trained is True
        assert new_model.label_encoder is not None
        assert new_model.vectorizer is not None
    
    def test_feature_importance(self, model):
        """Test the feature_importance property."""
        # Train the model first
        X_train = pd.DataFrame({
            'description': ['grocery shopping', 'gas station', 'movie ticket', 'restaurant dinner', 'utility bill'],
            'amount': [85.30, 45.20, 12.50, 67.80, 120.00],
            'merchant_category': ['grocery', 'gas', 'entertainment', 'dining', 'utilities']
        })
        y_train = ['food', 'transport', 'entertainment', 'food', 'utilities']
        
        model.train(X_train, y_train)
        
        # Get feature importances
        importances = model.feature_importance
        
        # Verify the structure of feature importances
        assert isinstance(importances, dict)
        # Should have at least some features with importances
        assert len(importances) > 0
        assert all(isinstance(value, (int, float, np.number)) for value in importances.values())
    
    def test_preprocessing_methods(self, model):
        """Test preprocessing helper methods."""
        # Test preprocess_features method
        raw_features = {
            'description': 'Coffee at Starbucks',
            'amount': 4.95,
            'merchant_category': 'cafe'
        }
        
        processed_features = model.preprocess_features(raw_features)
        
        # Verify the output structure
        assert isinstance(processed_features, pd.DataFrame)
        # Should contain processed text features
        assert processed_features.shape[0] == 1