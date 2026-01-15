"""Analytics request/response schemas."""

from typing import Optional, Dict, Any, List
from datetime import datetime
from pydantic import BaseModel, Field


class AnalyticsRequest(BaseModel):
    """Request schema for analytics queries."""
    
    start_date: datetime = Field(..., description="Start date for analytics")
    end_date: datetime = Field(..., description="End date for analytics")
    
    model_version: Optional[str] = Field(None, description="Filter by model version")
    metric_names: Optional[List[str]] = Field(None, description="Specific metrics to retrieve")
    
    group_by: Optional[str] = Field(
        None,
        description="Group results by: 'day', 'week', 'month', 'model'"
    )
    
    # Additional filters
    user_id: Optional[str] = Field(None, description="Filter by user ID")
    prediction_type: Optional[str] = Field(None, description="Filter by prediction type")
    
    class Config:
        json_schema_extra = {
            "example": {
                "start_date": "2024-01-01T00:00:00Z",
                "end_date": "2024-01-31T23:59:59Z",
                "model_version": "v1.0.0",
                "group_by": "day",
                "user_id": "user_123"
            }
        }


class AnalyticsResponse(BaseModel):
    """Response schema for analytics data."""
    
    total_predictions: int = Field(..., description="Total number of predictions")
    total_errors: int = Field(default=0, description="Total number of errors")
    
    avg_inference_time_ms: float = Field(..., description="Average inference time")
    p50_inference_time_ms: float = Field(..., description="P50 inference time")
    p95_inference_time_ms: float = Field(..., description="P95 inference time")
    p99_inference_time_ms: float = Field(..., description="P99 inference time")
    
    predictions_by_day: Optional[Dict[str, int]] = Field(
        None,
        description="Predictions grouped by day"
    )
    
    error_rate: float = Field(..., ge=0.0, le=1.0, description="Error rate")
    cache_hit_rate: Optional[float] = Field(None, ge=0.0, le=1.0)
    
    model_usage: Dict[str, int] = Field(
        default_factory=dict,
        description="Predictions per model version"
    )
    
    # Additional analytics
    avg_confidence_score: Optional[float] = Field(None, ge=0.0, le=1.0, description="Average prediction confidence")
    accuracy_by_model: Optional[Dict[str, float]] = Field(None, description="Accuracy per model version")
    top_categories: Optional[List[str]] = Field(None, description="Top categories for predictions")
    
    class Config:
        json_schema_extra = {
            "example": {
                "total_predictions": 15420,
                "total_errors": 23,
                "avg_inference_time_ms": 45.2,
                "p50_inference_time_ms": 42.1,
                "p95_inference_time_ms": 89.5,
                "p99_inference_time_ms": 125.3,
                "error_rate": 0.0015,
                "cache_hit_rate": 0.73,
                "model_usage": {
                    "v1.0.0": 12340,
                    "v2.0.0": 3080
                },
                "avg_confidence_score": 0.85,
                "accuracy_by_model": {
                    "v1.0.0": 0.89,
                    "v2.0.0": 0.92
                }
            }
        }


class MetricsResponse(BaseModel):
    """Response schema for real-time metrics."""
    
    current_requests_per_second: float = Field(..., ge=0.0)
    avg_latency_ms: float = Field(..., gt=0.0)
    
    active_connections: int = Field(..., ge=0)
    queue_size: int = Field(..., ge=0)
    
    memory_usage_mb: float = Field(..., gt=0.0)
    cpu_usage_percent: float = Field(..., ge=0.0, le=100.0)
    
    cache_size: int = Field(default=0, ge=0)
    cache_hit_rate: float = Field(default=0.0, ge=0.0, le=1.0)
    
    # Additional metrics
    disk_usage_percent: Optional[float] = Field(None, ge=0.0, le=100.0, description="Disk usage percentage")
    network_io_mb: Optional[float] = Field(None, ge=0.0, description="Network I/O in MB")
    
    timestamp: datetime = Field(default_factory=datetime.utcnow)
    
    class Config:
        json_schema_extra = {
            "example": {
                "current_requests_per_second": 42.5,
                "avg_latency_ms": 45.2,
                "active_connections": 12,
                "queue_size": 3,
                "memory_usage_mb": 1250.5,
                "cpu_usage_percent": 45.8,
                "cache_size": 1500,
                "cache_hit_rate": 0.73,
                "disk_usage_percent": 65.2,
                "network_io_mb": 12.3,
                "timestamp": "2024-01-15T10:30:00Z"
            }
        }


class ModelPerformanceMetrics(BaseModel):
    """Model performance metrics over time."""
    
    model_version: str
    
    accuracy: Optional[float] = Field(None, ge=0.0, le=1.0)
    precision: Optional[float] = Field(None, ge=0.0, le=1.0)
    recall: Optional[float] = Field(None, ge=0.0, le=1.0)
    f1_score: Optional[float] = Field(None, ge=0.0, le=1.0)
    
    rmse: Optional[float] = Field(None, ge=0.0)
    mae: Optional[float] = Field(None, ge=0.0)
    r2_score: Optional[float] = Field(None)
    
    prediction_drift: Optional[float] = Field(None, description="Prediction drift score")
    feature_drift: Optional[float] = Field(None, description="Feature drift score")
    
    total_predictions: int = Field(..., ge=0)
    timestamp: datetime = Field(default_factory=datetime.utcnow)
    
    # Additional metrics
    training_date: Optional[datetime] = Field(None, description="Date when model was trained")
    last_evaluation_date: Optional[datetime] = Field(None, description="Date of last evaluation")
    feature_importance: Optional[Dict[str, float]] = Field(None, description="Feature importance scores")
    training_samples: Optional[int] = Field(None, ge=0, description="Number of samples used for training")