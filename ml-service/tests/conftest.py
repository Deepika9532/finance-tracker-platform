import pytest
import tempfile
import os
from unittest.mock import MagicMock, patch
import pandas as pd
import numpy as np
from datetime import datetime, timedelta
from models.spending_predictor import SpendingPredictorModel
from models.category_classifier import CategoryClassifierModel
from models.anomaly_detector import AnomalyDetectorModel
from services.prediction_service import PredictionService
from services.training_service import TrainingService
from database.connection import DatabaseConnection


@pytest.fixture
def sample_transaction_data():
    """Sample transaction data for testing."""
    return pd.DataFrame({
        'user_id': ['user1', 'user2', 'user3'] * 10,
        'amount': np.random.uniform(10, 1000, 30),
        'category': np.random.choice(['food', 'transport', 'entertainment', 'utilities'], 30),
        'date': [datetime.now() - timedelta(days=x) for x in range(30)],
        'description': ['Sample transaction'] * 30
    })


@pytest.fixture
def sample_spending_model():
    """Sample spending predictor model for testing."""
    return SpendingPredictorModel()


@pytest.fixture
def sample_category_model():
    """Sample category classifier model for testing."""
    return CategoryClassifierModel()


@pytest.fixture
def sample_anomaly_model():
    """Sample anomaly detector model for testing."""
    return AnomalyDetectorModel()


@pytest.fixture
def prediction_service():
    """Sample prediction service for testing."""
    return PredictionService()


@pytest.fixture
def training_service():
    """Sample training service for testing."""
    return TrainingService()


@pytest.fixture
def mock_db_connection():
    """Mock database connection for testing."""
    with patch('database.connection.DatabaseConnection') as mock_db:
        mock_instance = MagicMock()
        mock_db.return_value = mock_instance
        yield mock_instance


@pytest.fixture
def temp_model_dir():
    """Temporary directory for model saving/loading tests."""
    with tempfile.TemporaryDirectory() as tmpdirname:
        yield tmpdirname


@pytest.fixture
def sample_prediction_request():
    """Sample prediction request data."""
    return {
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


@pytest.fixture
def sample_training_request():
    """Sample training request data."""
    return {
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