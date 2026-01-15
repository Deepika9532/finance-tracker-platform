import pytest
import pandas as pd
import numpy as np
from fastapi.testclient import TestClient
from unittest.mock import patch, MagicMock
import time
from datetime import datetime, timedelta
from main import app  # Assuming the FastAPI app is in main.py
from services.training_service import TrainingService
from services.prediction_service import PredictionService
from database.connection import DatabaseConnection


@pytest.fixture
def client():
    """Create a test client for the API."""
    return TestClient(app)


@pytest.fixture
def sample_training_data():
    """Sample training data for end-to-end testing."""
    np.random.seed(42)  # For reproducible results
    return pd.DataFrame({
        'amount': np.random.uniform(10, 1000, 100),
        'category_encoded': np.random.choice([0, 1, 2, 3], 100),
        'day_of_week': np.random.randint(0, 7, 100),
        'month': np.random.randint(1, 13, 100),
        'historical_avg': np.random.uniform(20, 500, 100),
        'predicted_amount': np.random.uniform(15, 1050, 100)  # Target variable
    })


@pytest.fixture
def sample_prediction_requests():
    """Sample prediction requests for end-to-end testing."""
    return [
        {
            "user_id": "e2e_test_user_001",
            "model_type": "spending_predictor",
            "features": {
                "amount": 100.0,
                "category": "food",
                "day_of_week": 1,
                "month": 3,
                "historical_avg": 75.5
            }
        },
        {
            "user_id": "e2e_test_user_001",
            "model_type": "spending_predictor",
            "features": {
                "amount": 250.0,
                "category": "transport",
                "day_of_week": 3,
                "month": 3,
                "historical_avg": 180.0
            }
        }
    ]


class TestPredictionFlow:
    """End-to-end tests for the complete prediction flow."""
    
    def test_complete_prediction_flow(self, client, sample_training_data, sample_prediction_requests):
        """Test the complete flow: train model -> make prediction -> validate result."""
        user_id = "e2e_test_user_001"
        model_type = "spending_predictor"
        
        # Step 1: Train a model
        training_request = {
            "model_type": model_type,
            "user_id": user_id,
            "data": {
                "features": ["amount", "category_encoded", "day_of_week", "month", "historical_avg"],
                "target": "predicted_amount",
                "training_data_path": "tests/data/sample_training_data.csv"  # This won't be used in mock
            },
            "hyperparameters": {
                "n_estimators": 50,  # Smaller for faster testing
                "random_state": 42
            }
        }
        
        # Mock the training service to avoid actual training
        with patch('main.TrainingService') as mock_training_service_class:
            mock_training_service = MagicMock()
            mock_model = MagicMock()
            mock_model.evaluate.return_value = {"accuracy": 0.85, "mse": 10.5}
            mock_training_service.train_and_register_model.return_value = mock_model
            mock_training_service_class.return_value = mock_training_service
            
            train_response = client.post("/train", json=training_request)
            
            assert train_response.status_code == 200
            train_data = train_response.json()
            assert train_data["status"] == "started"
        
        # Step 2: Wait for training to complete (simulated)
        time.sleep(0.1)  # Simulate brief processing time
        
        # Step 3: Make a prediction using the trained model
        prediction_request = sample_prediction_requests[0]
        predict_response = client.post("/predict", json=prediction_request)
        
        assert predict_response.status_code == 200
        predict_data = predict_response.json()
        
        # Step 4: Validate prediction response
        assert "prediction" in predict_data
        assert "confidence" in predict_data
        assert isinstance(predict_data["prediction"], (int, float))
        assert 0 <= predict_data["confidence"] <= 1
    
    def test_multiple_predictions_same_model(self, client, sample_prediction_requests):
        """Test making multiple predictions with the same trained model."""
        # First, ensure the model is trained (using mock)
        with patch('main.TrainingService') as mock_training_service_class:
            mock_training_service = MagicMock()
            mock_model = MagicMock()
            mock_model.evaluate.return_value = {"accuracy": 0.85, "mse": 10.5}
            mock_training_service.train_and_register_model.return_value = mock_model
            mock_training_service_class.return_value = mock_training_service
            
            training_request = {
                "model_type": "spending_predictor",
                "user_id": "e2e_test_user_002",
                "data": {
                    "features": ["amount", "category_encoded", "day_of_week", "month", "historical_avg"],
                    "target": "predicted_amount",
                    "training_data_path": "tests/data/sample_training_data.csv"
                },
                "hyperparameters": {
                    "n_estimators": 50,
                    "random_state": 42
                }
            }
            
            client.post("/train", json=training_request)
        
        # Make multiple predictions
        predictions = []
        for req in sample_prediction_requests:
            response = client.post("/predict", json=req)
            assert response.status_code == 200
            data = response.json()
            assert "prediction" in data
            predictions.append(data["prediction"])
        
        # Verify all predictions were made
        assert len(predictions) == len(sample_prediction_requests)
        assert all(isinstance(pred, (int, float)) for pred in predictions)
    
    def test_prediction_history_flow(self, client):
        """Test the flow of making predictions and retrieving history."""
        user_id = "e2e_test_user_003"
        
        # Mock training
        with patch('main.TrainingService') as mock_training_service_class:
            mock_training_service = MagicMock()
            mock_model = MagicMock()
            mock_model.evaluate.return_value = {"accuracy": 0.85, "mse": 10.5}
            mock_training_service.train_and_register_model.return_value = mock_model
            mock_training_service_class.return_value = mock_training_service
            
            training_request = {
                "model_type": "spending_predictor",
                "user_id": user_id,
                "data": {
                    "features": ["amount", "category_encoded", "day_of_week", "month", "historical_avg"],
                    "target": "predicted_amount",
                    "training_data_path": "tests/data/sample_training_data.csv"
                },
                "hyperparameters": {"n_estimators": 50}
            }
            
            client.post("/train", json=training_request)
        
        # Make several predictions
        prediction_requests = [
            {
                "user_id": user_id,
                "model_type": "spending_predictor",
                "features": {
                    "amount": 100.0 + i * 10,
                    "category": "food",
                    "day_of_week": i,
                    "month": 3,
                    "historical_avg": 75.5 + i * 5
                }
            }
            for i in range(3)
        ]
        
        for req in prediction_requests:
            response = client.post("/predict", json=req)
            assert response.status_code == 200
        
        # Retrieve prediction history
        history_response = client.get(f"/predict/history/{user_id}")
        assert history_response.status_code == 200
        history_data = history_response.json()
        
        # Verify history contains the predictions
        assert "predictions" in history_data
        assert len(history_data["predictions"]) >= 3  # May include other test predictions
        assert history_data["user_id"] == user_id
    
    def test_batch_prediction_flow(self, client):
        """Test the complete batch prediction flow."""
        user_id = "e2e_test_user_004"
        model_type = "spending_predictor"
        
        # Mock training
        with patch('main.TrainingService') as mock_training_service_class:
            mock_training_service = MagicMock()
            mock_model = MagicMock()
            mock_model.evaluate.return_value = {"accuracy": 0.85, "mse": 10.5}
            mock_training_service.train_and_register_model.return_value = mock_model
            mock_training_service_class.return_value = mock_training_service
            
            training_request = {
                "model_type": model_type,
                "user_id": user_id,
                "data": {
                    "features": ["amount", "category_encoded", "day_of_week", "month", "historical_avg"],
                    "target": "predicted_amount",
                    "training_data_path": "tests/data/sample_training_data.csv"
                },
                "hyperparameters": {"n_estimators": 50}
            }
            
            client.post("/train", json=training_request)
        
        # Prepare batch prediction request
        batch_request = {
            "user_id": user_id,
            "model_type": model_type,
            "features_list": [
                {
                    "amount": 100.0,
                    "category": "food",
                    "day_of_week": 1,
                    "month": 3,
                    "historical_avg": 75.5
                },
                {
                    "amount": 200.0,
                    "category": "transport",
                    "day_of_week": 2,
                    "month": 3,
                    "historical_avg": 150.0
                },
                {
                    "amount": 150.0,
                    "category": "entertainment",
                    "day_of_week": 3,
                    "month": 3,
                    "historical_avg": 100.0
                }
            ]
        }
        
        # Make batch prediction
        batch_response = client.post("/predict/batch", json=batch_request)
        
        assert batch_response.status_code == 200
        batch_data = batch_response.json()
        
        # Validate batch response
        assert "predictions" in batch_data
        assert "model_version" in batch_data
        assert isinstance(batch_data["predictions"], list)
        assert len(batch_data["predictions"]) == 3
        assert all(isinstance(pred, (int, float)) for pred in batch_data["predictions"])
    
    def test_model_lifecycle_flow(self, client):
        """Test the complete model lifecycle: train, predict, retrain, predict again."""
        user_id = "e2e_test_user_005"
        model_type = "spending_predictor"
        
        # Phase 1: Initial training
        with patch('main.TrainingService') as mock_training_service_class:
            mock_training_service = MagicMock()
            mock_model = MagicMock()
            mock_model.evaluate.return_value = {"accuracy": 0.75, "mse": 15.0}
            mock_training_service.train_and_register_model.return_value = mock_model
            mock_training_service_class.return_value = mock_training_service
            
            initial_training_request = {
                "model_type": model_type,
                "user_id": user_id,
                "data": {
                    "features": ["amount", "category_encoded", "day_of_week", "month", "historical_avg"],
                    "target": "predicted_amount",
                    "training_data_path": "tests/data/initial_data.csv"
                },
                "hyperparameters": {"n_estimators": 50}
            }
            
            initial_train_response = client.post("/train", json=initial_training_request)
            assert initial_train_response.status_code == 200
        
        # Make initial prediction
        initial_predict_request = {
            "user_id": user_id,
            "model_type": model_type,
            "features": {
                "amount": 120.0,
                "category": "food",
                "day_of_week": 2,
                "month": 3,
                "historical_avg": 80.0
            }
        }
        
        initial_predict_response = client.post("/predict", json=initial_predict_request)
        assert initial_predict_response.status_code == 200
        initial_prediction = initial_predict_response.json()["prediction"]
        
        # Phase 2: Retrain with new data
        retrain_request = {
            "user_id": user_id,
            "model_type": model_type,
            "data": {
                "features": ["amount", "category_encoded", "day_of_week", "month", "historical_avg"],
                "target": "predicted_amount",
                "training_data_path": "tests/data/new_data.csv"
            },
            "hyperparameters": {
                "n_estimators": 100,  # Different hyperparameter
                "max_depth": 10
            }
        }
        
        with patch('main.TrainingService') as mock_training_service_class:
            mock_training_service = MagicMock()
            mock_model = MagicMock()
            mock_model.evaluate.return_value = {"accuracy": 0.85, "mse": 10.0}  # Improved metrics
            mock_training_service.train_and_register_model.return_value = mock_model
            mock_training_service_class.return_value = mock_training_service
            
            retrain_response = client.post("/train/retrain", json=retrain_request)
            assert retrain_response.status_code == 200
        
        # Make prediction with retrained model
        retrain_predict_response = client.post("/predict", json=initial_predict_request)
        assert retrain_predict_response.status_code == 200
        retrain_prediction = retrain_predict_response.json()["prediction"]
        
        # Both predictions should be valid numbers, but values may differ due to retraining
        assert isinstance(initial_prediction, (int, float))
        assert isinstance(retrain_prediction, (int, float))
    
    def test_error_handling_flow(self, client):
        """Test error handling throughout the prediction flow."""
        # Attempt to make prediction with non-existent model
        invalid_predict_request = {
            "user_id": "nonexistent_user_999",
            "model_type": "spending_predictor",
            "features": {
                "amount": 100.0,
                "category": "food",
                "day_of_week": 1,
                "month": 3,
                "historical_avg": 75.5
            }
        }
        
        predict_response = client.post("/predict", json=invalid_predict_request)
        
        # Should return appropriate error status
        assert predict_response.status_code in [404, 400]
        
        # Attempt to get history for non-existent user
        history_response = client.get("/predict/history/nonexistent_user_999")
        assert history_response.status_code in [200, 404]  # Behavior depends on implementation
        
        # Attempt to train with invalid data
        invalid_training_request = {
            "model_type": "invalid_model_type",
            "user_id": "test_user",
            "data": {
                "features": [],
                "target": "",
                "training_data_path": "invalid/path.csv"
            },
            "hyperparameters": {}
        }
        
        train_response = client.post("/train", json=invalid_training_request)
        assert train_response.status_code in [400, 422]