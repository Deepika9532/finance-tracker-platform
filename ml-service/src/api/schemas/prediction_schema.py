"""Prediction request/response schemas."""

from typing import List, Dict, Any, Optional
from datetime import datetime
from pydantic import BaseModel, Field, field_validator


class PredictionRequest(BaseModel):
    """Request schema for single prediction.
    
    Example:
        {
            "features": {
                "age": 35,
                "income": 75000,
                "tenure_months": 24,
                "num_products": 2,
                "is_active": true,
                "region": "north"
            },
            "model_version": "v1"
        }
    """
    
    features: Dict[str, Any] = Field(
        ...,
        description="Feature values for prediction",
        examples=[{
            "age": 35,
            "income": 75000,
            "tenure_months": 24
        }]
    )
    
    model_version: Optional[str] = Field(
        default=None,
        description="Specific model version to use (optional)"
    )
    
    return_probabilities: bool = Field(
        default=True,
        description="Return prediction probabilities"
    )
    
    return_feature_importance: bool = Field(
        default=False,
        description="Return feature importance values"
    )
    
    # Additional fields
    user_id: Optional[str] = Field(None, description="ID of user requesting prediction")
    request_metadata: Optional[Dict[str, Any]] = Field(None, description="Additional request metadata")
    explain_prediction: bool = Field(default=False, description="Whether to provide prediction explanation")
    
    class Config:
        json_schema_extra = {
            "example": {
                "features": {
                    "age": 35,
                    "income": 75000,
                    "tenure_months": 24,
                    "num_products": 2,
                    "is_active": True,
                    "region": "north"
                },
                "model_version": "v1",
                "return_probabilities": True,
                "user_id": "user_123",
                "explain_prediction": True
            }
        }


class PredictionResponse(BaseModel):
    """Response schema for single prediction.
    
    Example:
        {
            "prediction": 0,
            "prediction_label": "no_churn",
            "probabilities": {"no_churn": 0.73, "churn": 0.27},
            "confidence": 0.73,
            "model_version": "v1",
            "inference_time_ms": 12.5
        }
    """
    
    prediction: Any = Field(
        ...,
        description="Predicted value or class"
    )
    
    prediction_label: Optional[str] = Field(
        default=None,
        description="Human-readable prediction label"
    )
    
    probabilities: Optional[Dict[str, float]] = Field(
        default=None,
        description="Class probabilities (for classification)"
    )
    
    confidence: Optional[float] = Field(
        default=None,
        description="Prediction confidence score",
        ge=0.0,
        le=1.0
    )
    
    feature_importance: Optional[Dict[str, float]] = Field(
        default=None,
        description="Feature importance values"
    )
    
    model_version: str = Field(
        ...,
        description="Model version used"
    )
    
    inference_time_ms: float = Field(
        ...,
        description="Inference time in milliseconds",
        gt=0
    )
    
    prediction_id: str = Field(
        ...,
        description="Unique prediction identifier"
    )
    
    timestamp: datetime = Field(
        default_factory=datetime.utcnow,
        description="Prediction timestamp"
    )
    
    # Additional fields
    prediction_explanation: Optional[str] = Field(None, description="Explanation for the prediction")
    prediction_confidence_range: Optional[Dict[str, float]] = Field(None, description="Confidence range for the prediction")
    model_bias_indicators: Optional[Dict[str, Any]] = Field(None, description="Indicators of potential model bias")
    
    class Config:
        json_schema_extra = {
            "example": {
                "prediction": 0,
                "prediction_label": "no_churn",
                "probabilities": {
                    "no_churn": 0.73,
                    "churn": 0.27
                },
                "confidence": 0.73,
                "model_version": "v1.0.0",
                "inference_time_ms": 12.5,
                "prediction_id": "pred_abc123",
                "timestamp": "2024-01-15T10:30:00Z",
                "prediction_explanation": "High tenure and low product count indicate low churn risk",
                "prediction_confidence_range": {
                    "lower_bound": 0.65,
                    "upper_bound": 0.80
                }
            }
        }


class BatchPredictionRequest(BaseModel):
    """Request schema for batch predictions.
    
    Example:
        {
            "instances": [
                {"age": 35, "income": 75000},
                {"age": 42, "income": 95000}
            ],
            "model_version": "v1"
        }
    """
    
    instances: List[Dict[str, Any]] = Field(
        ...,
        description="List of feature dictionaries",
        min_length=1,
        max_length=1000
    )
    
    model_version: Optional[str] = Field(
        default=None,
        description="Specific model version to use"
    )
    
    return_probabilities: bool = Field(
        default=True,
        description="Return prediction probabilities"
    )
    
    batch_mode: str = Field(
        default="parallel",
        description="Batch processing mode: 'parallel' or 'sequential'"
    )
    
    # Additional fields
    user_id: Optional[str] = Field(None, description="ID of user requesting predictions")
    priority: str = Field(default="normal", description="Priority level: 'low', 'normal', 'high'")
    
    @field_validator('batch_mode')
    @classmethod
    def validate_batch_mode(cls, v: str) -> str:
        """Validate batch mode."""
        if v not in ['parallel', 'sequential']:
            raise ValueError("batch_mode must be 'parallel' or 'sequential'")
        return v
    
    @field_validator('priority')
    @classmethod
    def validate_priority(cls, v: str) -> str:
        """Validate priority level."""
        valid_priorities = ['low', 'normal', 'high', 'critical']
        if v not in valid_priorities:
            raise ValueError(f"priority must be one of {valid_priorities}")
        return v
    
    class Config:
        json_schema_extra = {
            "example": {
                "instances": [
                    {
                        "age": 35,
                        "income": 75000,
                        "tenure_months": 24,
                        "num_products": 2,
                        "is_active": True,
                        "region": "north"
                    },
                    {
                        "age": 42,
                        "income": 95000,
                        "tenure_months": 36,
                        "num_products": 3,
                        "is_active": True,
                        "region": "south"
                    }
                ],
                "model_version": "v1",
                "return_probabilities": True,
                "batch_mode": "parallel",
                "user_id": "user_123",
                "priority": "high"
            }
        }


class BatchPredictionResponse(BaseModel):
    """Response schema for batch predictions.
    
    Example:
        {
            "predictions": [
                {"prediction": 0, "probabilities": {...}},
                {"prediction": 1, "probabilities": {...}}
            ],
            "batch_size": 2,
            "total_inference_time_ms": 45.2,
            "model_version": "v1"
        }
    """
    
    predictions: List[PredictionResponse] = Field(
        ...,
        description="List of predictions"
    )
    
    batch_size: int = Field(
        ...,
        description="Number of predictions",
        gt=0
    )
    
    successful_predictions: int = Field(
        ...,
        description="Number of successful predictions",
        ge=0
    )
    
    failed_predictions: int = Field(
        default=0,
        description="Number of failed predictions",
        ge=0
    )
    
    total_inference_time_ms: float = Field(
        ...,
        description="Total inference time in milliseconds",
        gt=0
    )
    
    avg_inference_time_ms: float = Field(
        ...,
        description="Average inference time per prediction",
        gt=0
    )
    
    model_version: str = Field(
        ...,
        description="Model version used"
    )
    
    batch_id: str = Field(
        ...,
        description="Unique batch identifier"
    )
    
    timestamp: datetime = Field(
        default_factory=datetime.utcnow,
        description="Batch prediction timestamp"
    )
    
    # Additional fields
    throughput_per_second: Optional[float] = Field(None, description="Predictions per second")
    resource_usage: Optional[Dict[str, Any]] = Field(None, description="Resource usage during batch processing")
    
    class Config:
        json_schema_extra = {
            "example": {
                "predictions": [
                    {
                        "prediction": 0,
                        "prediction_label": "no_churn",
                        "probabilities": {"no_churn": 0.73, "churn": 0.27},
                        "confidence": 0.73,
                        "model_version": "v1.0.0",
                        "inference_time_ms": 12.5,
                        "prediction_id": "pred_abc123",
                        "timestamp": "2024-01-15T10:30:00Z",
                        "prediction_explanation": "High tenure and low product count indicate low churn risk"
                    }
                ],
                "batch_size": 2,
                "successful_predictions": 2,
                "failed_predictions": 0,
                "total_inference_time_ms": 45.2,
                "avg_inference_time_ms": 22.6,
                "model_version": "v1.0.0",
                "batch_id": "batch_xyz789",
                "timestamp": "2024-01-15T10:30:00Z",
                "throughput_per_second": 88.5,
                "resource_usage": {
                    "cpu_peak_percent": 75.2,
                    "memory_peak_mb": 1250.3
                }
            }
        }


class ModelInfoResponse(BaseModel):
    """Response schema for model information.
    
    Example:
        {
            "name": "churn_classifier",
            "version": "v1.0.0",
            "type": "classification",
            "framework": "scikit-learn"
        }
    """
    
    name: str = Field(..., description="Model name")
    version: str = Field(..., description="Model version")
    type: str = Field(..., description="Model type (classification/regression)")
    framework: str = Field(..., description="ML framework")
    description: Optional[str] = Field(None, description="Model description")
    
    features: List[str] = Field(..., description="Required feature names")
    num_features: int = Field(..., description="Number of features")
    
    metrics: Optional[Dict[str, float]] = Field(
        None,
        description="Model performance metrics"
    )
    
    trained_date: Optional[datetime] = Field(
        None,
        description="Model training date"
    )
    
    last_used: Optional[datetime] = Field(
        None,
        description="Last time model was used"
    )
    
    num_predictions: Optional[int] = Field(
        None,
        description="Total number of predictions made"
    )
    
    # Additional fields
    model_size_bytes: Optional[int] = Field(None, description="Size of the model in bytes")
    model_license: Optional[str] = Field(None, description="License of the model")
    model_owner: Optional[str] = Field(None, description="Owner of the model")
    model_tags: Optional[List[str]] = Field(None, description="Tags associated with the model")
    model_dependencies: Optional[Dict[str, str]] = Field(None, description="Dependencies of the model")