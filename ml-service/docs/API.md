# Finance Tracker Platform API Documentation

## Overview
This document describes the API endpoints for the Finance Tracker Platform's ML service. The service provides machine learning capabilities for financial data analysis, including spending prediction, transaction categorization, anomaly detection, and budget optimization.

## Base URL
`http://localhost:8000/api/v1` (Development)
`https://ml.finance-tracker-platform.com/api/v1` (Production)

## Authentication
All API requests require a valid API key in the header:
```
Authorization: Bearer <your-api-key>
```

## Endpoints

### Predictions

#### POST /predictions
Generate predictions for financial data using trained ML models.

**Request Body:**
```json
{
  "user_id": "string",
  "model_type": "spending_predictor|category_classifier|anomaly_detector|budget_optimizer",
  "input_data": {
    "transaction_data": [],
    "features": {},
    "timestamp": "ISO8601 formatted date"
  },
  "config": {
    "model_version": "optional version string",
    "prediction_horizon": "number of periods to predict ahead"
  }
}
```

**Response:**
```json
{
  "success": true,
  "prediction_id": "unique identifier for the prediction",
  "model_used": "model type and version",
  "predictions": [
    {
      "predicted_value": "numeric or categorical prediction",
      "confidence_score": "0.0 to 1.0",
      "feature_importance": "dictionary of feature importance scores",
      "timestamp": "ISO8601 formatted date"
    }
  ],
  "processing_time_ms": "time taken to process the request"
}
```

### Training

#### POST /train
Train a new model with provided data.

**Request Body:**
```json
{
  "model_type": "spending_predictor|category_classifier|anomaly_detector|budget_optimizer",
  "user_id": "string",
  "training_data": {
    "features": [],
    "targets": [],
    "validation_data": {}
  },
  "hyperparameters": {
    "param1": "value1",
    "param2": "value2"
  },
  "config": {
    "model_name": "custom name for the model",
    "experiment_id": "optional experiment identifier"
  }
}
```

**Response:**
```json
{
  "success": true,
  "training_job_id": "unique identifier for the training job",
  "model_id": "identifier for the trained model",
  "status": "queued|running|completed|failed",
  "estimated_completion_time": "estimated time in seconds"
}
```

#### GET /train/{job_id}
Check the status of a training job.

**Response:**
```json
{
  "job_id": "training job identifier",
  "status": "queued|running|completed|failed",
  "progress": 0.0 to 1.0,
  "metrics": {
    "accuracy": "accuracy score if applicable",
    "f1_score": "f1 score if applicable",
    "mse": "mean squared error if applicable"
  },
  "model_artifact_path": "path to the saved model",
  "training_time": "actual training time in seconds"
}
```

### Model Management

#### GET /models
List all available models.

**Response:**
```json
[
  {
    "model_id": "unique identifier",
    "model_type": "type of model",
    "version": "semantic version",
    "status": "active|inactive|archived",
    "created_at": "ISO8601 formatted date",
    "accuracy_metrics": {
      "accuracy": "overall accuracy",
      "precision": "precision score",
      "recall": "recall score"
    }
  }
]
```

#### PUT /models/{model_id}/activate
Activate a model for use in production.

**Response:**
```json
{
  "success": true,
  "message": "model activated successfully",
  "model_id": "activated model identifier"
}
```

## Error Handling

All API responses follow this structure for errors:
```json
{
  "success": false,
  "error": {
    "code": "error code",
    "message": "human-readable error message",
    "details": "additional error details if available"
  }
}
```

Common error codes:
- `INVALID_INPUT`: Request body validation failed
- `MODEL_NOT_FOUND`: Requested model does not exist
- `TRAINING_FAILED`: Model training failed
- `PREDICTION_FAILED`: Prediction generation failed
- `AUTHENTICATION_FAILED`: Invalid API key or credentials
- `RATE_LIMIT_EXCEEDED`: Too many requests from the same client