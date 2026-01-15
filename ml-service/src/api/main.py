from flask import Flask, request, jsonify
from flask_cors import CORS
import uuid
import datetime
from typing import Dict, List, Any

app = Flask(__name__)
CORS(app)  # Enable CORS for cross-origin requests

# Mock ML prediction functions (would be replaced with actual ML models)
def mock_spending_prediction(user_data: Dict[str, Any]) -> Dict[str, Any]:
    """Mock function to simulate spending predictions"""
    return {
        "userId": user_data["userId"],
        "predictions": [
            {"date": "2023-12-01", "predictedAmount": 125.50, "category": "Food"},
            {"date": "2023-12-02", "predictedAmount": 75.25, "category": "Transportation"},
            {"date": "2023-12-03", "predictedAmount": 200.00, "category": "Shopping"}
        ],
        "confidence": 0.85,
        "timestamp": datetime.datetime.now().isoformat()
    }

def mock_anomaly_detection(user_data: Dict[str, Any]) -> Dict[str, Any]:
    """Mock function to simulate anomaly detection"""
    return {
        "userId": user_data["userId"],
        "anomalies": [
            {"transactionId": "123", "amount": 1500.00, "category": "Entertainment", "severity": "HIGH"},
            {"transactionId": "124", "amount": 45.99, "category": "Groceries", "severity": "LOW"}
        ],
        "anomalyCount": 2,
        "confidence": 0.92,
        "timestamp": datetime.datetime.now().isoformat()
    }

def mock_model_training(user_data: Dict[str, Any]) -> Dict[str, Any]:
    """Mock function to simulate model training"""
    return {
        "userId": user_data["userId"],
        "modelId": str(uuid.uuid4()),
        "status": "COMPLETED",
        "metrics": {
            "accuracy": 0.94,
            "precision": 0.91,
            "recall": 0.89
        },
        "trainedAt": datetime.datetime.now().isoformat()
    }

@app.route('/health', methods=['GET'])
def health_check():
    """Health check endpoint"""
    return jsonify({
        "status": "healthy",
        "timestamp": datetime.datetime.now().isoformat(),
        "service": "ML Prediction Service"
    })

@app.route('/api/v1/predict', methods=['POST'])
def predict():
    """Endpoint for making predictions"""
    try:
        data = request.get_json()
        if not data:
            return jsonify({"error": "No data provided"}), 400
        
        # Validate required fields
        if "userId" not in data:
            return jsonify({"error": "userId is required"}), 400
        
        # Process prediction based on type
        prediction_type = data.get("predictionType", "spending")
        
        if prediction_type == "spending":
            result = mock_spending_prediction(data)
        elif prediction_type == "anomaly":
            result = mock_anomaly_detection(data)
        else:
            result = mock_spending_prediction(data)
        
        return jsonify(result), 200
    
    except Exception as e:
        return jsonify({
            "error": str(e),
            "timestamp": datetime.datetime.now().isoformat()
        }), 500

@app.route('/api/v1/predict/batch', methods=['POST'])
def batch_predict():
    """Endpoint for making batch predictions"""
    try:
        data = request.get_json()
        if not data:
            return jsonify({"error": "No data provided"}), 400
        
        if "userId" not in data:
            return jsonify({"error": "userId is required"}), 400
        
        # Process batch prediction
        result = {
            "userId": data["userId"],
            "predictions": [],
            "totalProcessed": len(data.get("transactions", [])),
            "timestamp": datetime.datetime.now().isoformat()
        }
        
        # Mock processing of each transaction
        for i, transaction in enumerate(data.get("transactions", [])):
            result["predictions"].append({
                "index": i,
                "originalTransaction": transaction,
                "prediction": {"expected": True, "confidence": 0.85}
            })
        
        return jsonify(result), 200
    
    except Exception as e:
        return jsonify({
            "error": str(e),
            "timestamp": datetime.datetime.now().isoformat()
        }), 500

@app.route('/api/v1/predict/timeseries', methods=['POST'])
def predict_time_series():
    """Endpoint for making time series predictions"""
    try:
        data = request.get_json()
        if not data:
            return jsonify({"error": "No data provided"}), 400
        
        if "userId" not in data:
            return jsonify({"error": "userId is required"}), 400
        
        # Mock time series prediction
        result = {
            "userId": data["userId"],
            "predictions": [],
            "confidence": 0.88,
            "forecastPeriod": data.get("forecastPeriod", 30),
            "timestamp": datetime.datetime.now().isoformat()
        }
        
        # Generate mock predictions for the forecast period
        for i in range(data.get("forecastPeriod", 30)):
            result["predictions"].append({
                "dayOffset": i,
                "predictedAmount": round(50.0 + (i * 0.5) + (hash(str(i)) % 20), 2),
                "category": "General"
            })
        
        return jsonify(result), 200
    
    except Exception as e:
        return jsonify({
            "error": str(e),
            "timestamp": datetime.datetime.now().isoformat()
        }), 500

@app.route('/api/v1/model/train', methods=['POST'])
def train_model():
    """Endpoint for training models"""
    try:
        data = request.get_json()
        if not data:
            return jsonify({"error": "No data provided"}), 400
        
        if "userId" not in data:
            return jsonify({"error": "userId is required"}), 400
        
        result = mock_model_training(data)
        return jsonify(result), 200
    
    except Exception as e:
        return jsonify({
            "error": str(e),
            "timestamp": datetime.datetime.now().isoformat()
        }), 500

@app.route('/api/v1/anomaly/detect', methods=['POST'])
def detect_anomaly():
    """Endpoint for detecting anomalies"""
    try:
        data = request.get_json()
        if not data:
            return jsonify({"error": "No data provided"}), 400
        
        if "userId" not in data:
            return jsonify({"error": "userId is required"}), 400
        
        result = mock_anomaly_detection(data)
        return jsonify(result), 200
    
    except Exception as e:
        return jsonify({
            "error": str(e),
            "timestamp": datetime.datetime.now().isoformat()
        }), 500

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=8000, debug=True)