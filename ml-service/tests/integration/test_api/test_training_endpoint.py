import pytest
import json
from fastapi.testclient import TestClient
from unittest.mock import patch, MagicMock
from main import app  # Assuming the FastAPI app is in main.py
from services.training_service import TrainingService


@pytest.fixture
def client():
    """Create a test client for the API."""
    return TestClient(app)


@pytest.fixture
def sample_training_request():
    """Sample training request data."""
    return {
        "model_type": "spending_predictor",
        "user_id": "test_user_123",
        "data": {
            "features": ["amount", "category_encoded", "day_of_week", "month"],
            "target": "predicted_amount",
            "training_data_path": "tests/data/sample_training_data.csv"
        },
        "hyperparameters": {
            "n_estimators": 100,
            "max_depth": 10
        }
    }


class TestTrainingEndpoint:
    """Integration tests for the training endpoint."""
    
    def test_training_endpoint_success(self, client, sample_training_request):
        """Test successful training request."""
        # Mock the training service to avoid actual training
        with patch('main.TrainingService') as mock_training_service_class:
            mock_training_service = MagicMock()
            mock_training_service.train_and_register_model.return_value = MagicMock()
            mock_training_service_class.return_value = mock_training_service
            
            response = client.post("/train", json=sample_training_request)
            
            assert response.status_code == 200
            response_data = response.json()
            
            # Check response structure
            assert "status" in response_data
            assert "model_id" in response_data
            assert "message" in response_data
            assert "training_job_id" in response_data
            
            # Check values
            assert response_data["status"] == "started"
            assert isinstance(response_data["model_id"], str)
            assert isinstance(response_data["training_job_id"], str)
            assert "Training job initiated" in response_data["message"]
    
    def test_training_endpoint_invalid_model_type(self, client):
        """Test training request with invalid model type."""
        request_data = {
            "model_type": "invalid_model_type",
            "user_id": "test_user_123",
            "data": {
                "features": ["amount"],
                "target": "predicted_amount"
            },
            "hyperparameters": {}
        }
        
        response = client.post("/train", json=request_data)
        
        assert response.status_code == 400
        response_data = response.json()
        assert "detail" in response_data
    
    def test_training_endpoint_missing_fields(self, client):
        """Test training request with missing required fields."""
        request_data = {
            # Missing model_type
            "user_id": "test_user_123",
            "data": {
                "features": ["amount"],
                "target": "predicted_amount"
            }
        }
        
        response = client.post("/train", json=request_data)
        
        assert response.status_code == 422  # Validation error
    
    def test_training_endpoint_invalid_data_path(self, client, sample_training_request):
        """Test training request with invalid data path."""
        sample_training_request["data"]["training_data_path"] = "invalid/path/to/data.csv"
        
        response = client.post("/train", json=sample_training_request)
        
        # Response code may vary depending on implementation
        # Could be 400 for bad request or 500 for internal error
        assert response.status_code in [400, 500]
    
    def test_get_training_status(self, client):
        """Test getting training job status."""
        training_job_id = "test_job_123"
        
        response = client.get(f"/train/status/{training_job_id}")
        
        assert response.status_code == 200
        response_data = response.json()
        
        # Check response structure
        assert "job_id" in response_data
        assert "status" in response_data
        assert "progress" in response_data
        assert "created_at" in response_data
        
        # Check types
        assert response_data["job_id"] == training_job_id
        assert isinstance(response_data["status"], str)
        assert isinstance(response_data["progress"], (int, float))
        assert isinstance(response_data["created_at"], str)
    
    def test_get_training_status_not_found(self, client):
        """Test getting status for non-existent training job."""
        training_job_id = "nonexistent_job_456"
        
        # Mock to simulate job not found
        with patch('main.training_jobs', {}):
            response = client.get(f"/train/status/{training_job_id}")
            
            assert response.status_code == 404
            response_data = response.json()
            assert "detail" in response_data
    
    def test_cancel_training_job(self, client):
        """Test canceling a training job."""
        training_job_id = "test_job_123"
        
        response = client.post(f"/train/cancel/{training_job_id}")
        
        assert response.status_code == 200
        response_data = response.json()
        
        # Check response structure
        assert "status" in response_data
        assert "message" in response_data
        assert response_data["status"] == "cancelled"
        assert "Training job cancelled" in response_data["message"]
    
    def test_get_model_info(self, client):
        """Test getting model information."""
        user_id = "test_user_123"
        model_type = "spending_predictor"
        
        response = client.get(f"/model/info/{user_id}/{model_type}")
        
        assert response.status_code == 200
        response_data = response.json()
        
        # Check response structure
        assert "user_id" in response_data
        assert "model_type" in response_data
        assert "version" in response_data
        assert "created_at" in response_data
        assert "metrics" in response_data
        
        # Check values
        assert response_data["user_id"] == user_id
        assert response_data["model_type"] == model_type
        assert isinstance(response_data["version"], str)
        assert isinstance(response_data["created_at"], str)
        assert isinstance(response_data["metrics"], dict)
    
    def test_get_model_info_not_found(self, client):
        """Test getting info for non-existent model."""
        user_id = "nonexistent_user_456"
        model_type = "spending_predictor"
        
        response = client.get(f"/model/info/{user_id}/{model_type}")
        
        assert response.status_code == 404
        response_data = response.json()
        assert "detail" in response_data
    
    def test_list_user_models(self, client):
        """Test listing models for a user."""
        user_id = "test_user_123"
        
        response = client.get(f"/model/list/{user_id}")
        
        assert response.status_code == 200
        response_data = response.json()
        
        # Check response structure
        assert "user_id" in response_data
        assert "models" in response_data
        assert response_data["user_id"] == user_id
        assert isinstance(response_data["models"], list)
        
        # Each model should have certain properties
        for model in response_data["models"]:
            assert "model_type" in model
            assert "version" in model
            assert "created_at" in model
            assert "status" in model
    
    def test_retrain_model_endpoint(self, client):
        """Test retraining an existing model."""
        request_data = {
            "user_id": "test_user_123",
            "model_type": "spending_predictor",
            "data": {
                "features": ["amount", "category_encoded", "day_of_week", "month"],
                "target": "predicted_amount",
                "training_data_path": "tests/data/new_training_data.csv"
            },
            "hyperparameters": {
                "n_estimators": 150,  # Different from default
                "max_depth": 12
            }
        }
        
        # Mock the training service
        with patch('main.TrainingService') as mock_training_service_class:
            mock_training_service = MagicMock()
            mock_training_service.train_and_register_model.return_value = MagicMock()
            mock_training_service_class.return_value = mock_training_service
            
            response = client.post("/train/retrain", json=request_data)
            
            assert response.status_code == 200
            response_data = response.json()
            
            # Check response structure
            assert "status" in response_data
            assert "model_id" in response_data
            assert "message" in response_data
            assert response_data["status"] == "retraining_started"
    
    def test_training_endpoint_with_validation_error(self, client, sample_training_request):
        """Test training request that fails validation."""
        # Modify request to have invalid hyperparameters
        sample_training_request["hyperparameters"] = {
            "invalid_param": "value"  # Parameter that doesn't exist
        }
        
        response = client.post("/train", json=sample_training_request)
        
        # Should return 422 for validation error or 400 for bad request
        assert response.status_code in [400, 422]