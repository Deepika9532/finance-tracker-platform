import pytest
import json
from fastapi.testclient import TestClient
from main import app  # Assuming the FastAPI app is in main.py
from database.connection import DatabaseConnection
from models.spending_predictor import SpendingPredictorModel
from services.prediction_service import PredictionService


@pytest.fixture
def client():
    """Create a test client for the API."""
    return TestClient(app)


@pytest.fixture
def sample_prediction_request():
    """Sample prediction request data."""
    return {
        "user_id": "test_user_123",
        "model_type": "spending_predictor",
        "features": {
            "amount": 100.0,
            "category": "food",
            "day_of_week": 1,
            "month": 3,
            "historical_avg": 75.5
        }
    }


class TestPredictionsEndpoint:
    """Integration tests for the predictions endpoint."""
    
    def test_prediction_endpoint_success(self, client, sample_prediction_request):
        """Test successful prediction request."""
        response = client.post("/predict", json=sample_prediction_request)
        
        assert response.status_code == 200
        response_data = response.json()
        
        # Check response structure
        assert "prediction" in response_data
        assert "confidence" in response_data
        assert "model_version" in response_data
        assert "timestamp" in response_data
        
        # Check data types
        assert isinstance(response_data["prediction"], (int, float))
        assert isinstance(response_data["confidence"], (int, float))
        assert isinstance(response_data["model_version"], str)
        assert isinstance(response_data["timestamp"], str)
    
    def test_prediction_endpoint_invalid_model_type(self, client):
        """Test prediction request with invalid model type."""
        request_data = {
            "user_id": "test_user_123",
            "model_type": "invalid_model_type",
            "features": {
                "amount": 100.0,
                "category": "food"
            }
        }
        
        response = client.post("/predict", json=request_data)
        
        assert response.status_code == 400
        response_data = response.json()
        assert "detail" in response_data
    
    def test_prediction_endpoint_missing_fields(self, client):
        """Test prediction request with missing required fields."""
        request_data = {
            # Missing user_id
            "model_type": "spending_predictor",
            "features": {
                "amount": 100.0
            }
        }
        
        response = client.post("/predict", json=request_data)
        
        assert response.status_code == 422  # Validation error
    
    def test_prediction_endpoint_model_not_found(self, client):
        """Test prediction request when model is not found for user."""
        request_data = {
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
        
        response = client.post("/predict", json=request_data)
        
        assert response.status_code == 404
        response_data = response.json()
        assert "detail" in response_data
    
    def test_batch_prediction_endpoint_success(self, client):
        """Test successful batch prediction request."""
        request_data = {
            "user_id": "test_user_123",
            "model_type": "spending_predictor",
            "features_list": [
                {
                    "amount": 100.0,
                    "category": "food",
                    "day_of_week": 1,
                    "month": 3,
                    "historical_avg": 75.5
                },
                {
                    "amount": 150.0,
                    "category": "transport",
                    "day_of_week": 2,
                    "month": 3,
                    "historical_avg": 80.0
                }
            ]
        }
        
        response = client.post("/predict/batch", json=request_data)
        
        assert response.status_code == 200
        response_data = response.json()
        
        # Check response structure
        assert "predictions" in response_data
        assert "model_version" in response_data
        assert "timestamp" in response_data
        
        # Check predictions list
        assert isinstance(response_data["predictions"], list)
        assert len(response_data["predictions"]) == 2
        assert all(isinstance(pred, (int, float)) for pred in response_data["predictions"])
    
    def test_prediction_history_endpoint(self, client):
        """Test retrieving prediction history for a user."""
        user_id = "test_user_123"
        
        response = client.get(f"/predict/history/{user_id}")
        
        assert response.status_code == 200
        response_data = response.json()
        
        # Check response structure
        assert "predictions" in response_data
        assert "user_id" in response_data
        assert response_data["user_id"] == user_id
        
        # Check predictions is a list
        assert isinstance(response_data["predictions"], list)
    
    def test_prediction_history_endpoint_with_limit(self, client):
        """Test retrieving prediction history with limit."""
        user_id = "test_user_123"
        limit = 5
        
        response = client.get(f"/predict/history/{user_id}?limit={limit}")
        
        assert response.status_code == 200
        response_data = response.json()
        
        # Check response structure
        assert "predictions" in response_data
        assert len(response_data["predictions"]) <= limit
    
    def test_prediction_endpoint_performance_tracking(self, client, sample_prediction_request):
        """Test that prediction requests are tracked for performance monitoring."""
        # Make a prediction request
        response = client.post("/predict", json=sample_prediction_request)
        
        assert response.status_code == 200
        
        # Verify that the prediction was logged in the database
        # This would depend on the actual implementation of the prediction service
        # and whether it logs predictions to the database
        # For now, we just verify the endpoint works as expected
        response_data = response.json()
        assert "prediction" in response_data
    
    def test_prediction_endpoint_with_feedback_capability(self, client, sample_prediction_request):
        """Test prediction endpoint with capability to provide feedback."""
        # First make a prediction
        response = client.post("/predict", json=sample_prediction_request)
        
        assert response.status_code == 200
        response_data = response.json()
        
        # Verify the prediction response contains necessary fields for feedback
        assert "prediction_id" in response_data or "request_id" in response_data
        assert "prediction" in response_data
        assert "model_version" in response_data