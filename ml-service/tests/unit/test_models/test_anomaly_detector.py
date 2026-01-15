import pytest
import pandas as pd
import numpy as np
from unittest.mock import Mock, patch
from models.anomaly_detector import AnomalyDetectorModel


class TestAnomalyDetectorModel:
    """Unit tests for the AnomalyDetectorModel class."""
    
    @pytest.fixture
    def model(self):
        """Create a fresh model instance for each test."""
        return AnomalyDetectorModel(contamination=0.1)
    
    def test_initialization(self, model):
        """Test that the model initializes correctly."""
        assert model is not None
        assert model.model is not None
        assert model.trained is False
        assert model.contamination == 0.1
    
    def test_train_method(self, model):
        """Test the train method with sample data."""
        # Create sample training data (normal transactions)
        X_train = pd.DataFrame({
            'amount': np.random.normal(100, 20, 1000),  # Normal amounts around 100
            'frequency': np.random.poisson(2, 1000),    # Normal frequency
            'time_since_last': np.random.exponential(1, 1000),  # Time since last transaction
            'day_of_week': np.random.randint(0, 7, 1000),  # Day of week
            'is_weekend': np.random.choice([0, 1], 1000)  # Weekend indicator
        })
        
        # Train the model
        model.train(X_train)
        
        # Verify the model was trained
        assert model.model is not None
        assert model.trained is True
        assert hasattr(model.model, 'fit')
    
    def test_detect_method_before_training(self, model):
        """Test that detect raises an exception when called before training."""
        X_test = pd.DataFrame({
            'amount': [100, 5000],  # 5000 is likely anomalous
            'frequency': [2, 10],
            'time_since_last': [1, 24],
            'day_of_week': [2, 4],
            'is_weekend': [0, 1]
        })
        
        with pytest.raises(ValueError, match="Model must be trained before detecting anomalies"):
            model.detect(X_test)
    
    def test_detect_method_after_training(self, model):
        """Test the detect method after training."""
        # Train the model first with normal data
        X_train = pd.DataFrame({
            'amount': np.random.normal(100, 20, 1000),
            'frequency': np.random.poisson(2, 1000),
            'time_since_last': np.random.exponential(1, 1000),
            'day_of_week': np.random.randint(0, 7, 1000),
            'is_weekend': np.random.choice([0, 1], 1000)
        })
        
        model.train(X_train)
        
        # Test detection on mixed normal/anomalous data
        X_test = pd.DataFrame({
            'amount': [100, 5000, 120, 80],  # 5000 is likely anomalous
            'frequency': [2, 50, 2, 1],
            'time_since_last': [1, 100, 2, 0.5],
            'day_of_week': [2, 4, 3, 1],
            'is_weekend': [0, 1, 0, 0]
        })
        
        anomalies = model.detect(X_test)
        
        # Verify anomalies detection
        assert len(anomalies) == 4
        assert isinstance(anomalies, list)
        assert all(isinstance(anomaly, (bool, np.bool_)) for anomaly in anomalies)
        # The anomalous transaction (5000 amount) should be detected as anomaly
        # (this depends on the model's sensitivity and training data)
    
    def test_detect_with_scores_method_after_training(self, model):
        """Test the detect_with_scores method after training."""
        # Train the model first
        X_train = pd.DataFrame({
            'amount': np.random.normal(100, 20, 1000),
            'frequency': np.random.poisson(2, 1000),
            'time_since_last': np.random.exponential(1, 1000),
            'day_of_week': np.random.randint(0, 7, 1000),
            'is_weekend': np.random.choice([0, 1], 1000)
        })
        
        model.train(X_train)
        
        # Test detection with scores
        X_test = pd.DataFrame({
            'amount': [100, 5000],
            'frequency': [2, 50],
            'time_since_last': [1, 100],
            'day_of_week': [2, 4],
            'is_weekend': [0, 1]
        })
        
        anomalies, scores = model.detect_with_scores(X_test)
        
        # Verify both anomalies and scores
        assert len(anomalies) == 2
        assert len(scores) == 2
        assert all(isinstance(score, (int, float, np.number)) for score in scores)
        # Scores should be between 0 and 1 (anomaly scores)
        assert all(0 <= score <= 1 for score in scores)
    
    def test_save_and_load_model(self, model, tmp_path):
        """Test saving and loading the model."""
        # Train the model first
        X_train = pd.DataFrame({
            'amount': np.random.normal(100, 20, 1000),
            'frequency': np.random.poisson(2, 1000),
            'time_since_last': np.random.exponential(1, 1000),
            'day_of_week': np.random.randint(0, 7, 1000),
            'is_weekend': np.random.choice([0, 1], 1000)
        })
        
        model.train(X_train)
        
        # Save the model
        model_path = tmp_path / "test_model.pkl"
        model.save(str(model_path))
        
        # Verify the file exists
        assert model_path.exists()
        
        # Create a new model instance and load the saved model
        new_model = AnomalyDetectorModel(contamination=0.1)
        new_model.load(str(model_path))
        
        # Verify the new model is properly loaded
        assert new_model.model is not None
        assert new_model.trained is True
        assert new_model.contamination == 0.1
    
    def test_get_anomaly_score_method(self, model):
        """Test the get_anomaly_score method."""
        # Train the model first
        X_train = pd.DataFrame({
            'amount': np.random.normal(100, 20, 1000),
            'frequency': np.random.poisson(2, 1000),
            'time_since_last': np.random.exponential(1, 1000),
            'day_of_week': np.random.randint(0, 7, 1000),
            'is_weekend': np.random.choice([0, 1], 1000)
        })
        
        model.train(X_train)
        
        # Get anomaly scores
        X_test = pd.DataFrame({
            'amount': [100, 5000],
            'frequency': [2, 50],
            'time_since_last': [1, 100],
            'day_of_week': [2, 4],
            'is_weekend': [0, 1]
        })
        
        scores = model.get_anomaly_score(X_test)
        
        # Verify scores
        assert len(scores) == 2
        assert all(isinstance(score, (int, float, np.number)) for score in scores)
        assert all(0 <= score <= 1 for score in scores)
    
    def test_preprocessing_methods(self, model):
        """Test preprocessing helper methods."""
        # Test preprocess_features method
        raw_features = {
            'amount': 5000.0,
            'frequency': 50,
            'time_since_last': 100.0,
            'day_of_week': 4,
            'is_weekend': 1
        }
        
        processed_features = model.preprocess_features(raw_features)
        
        # Verify the output structure
        assert isinstance(processed_features, pd.DataFrame)
        assert 'amount' in processed_features.columns
        assert 'frequency' in processed_features.columns
        assert 'time_since_last' in processed_features.columns
        assert 'day_of_week' in processed_features.columns
        assert 'is_weekend' in processed_features.columns
        assert processed_features.shape[0] == 1
    
    def test_set_contamination_level(self, model):
        """Test setting contamination level."""
        initial_contamination = model.contamination
        new_contamination = 0.2
        
        model.set_contamination(new_contamination)
        
        assert model.contamination == new_contamination
        assert model.contamination != initial_contamination