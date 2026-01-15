"""API schemas module.

This module contains Pydantic models for request/response validation.
"""

from api.schemas.prediction_schema import (
    PredictionRequest,
    PredictionResponse,
    BatchPredictionRequest,
    BatchPredictionResponse,
    ModelInfoResponse,
)
from api.schemas.training_schema import (
    TrainingRequest,
    TrainingResponse,
    TrainingStatus,
    TrainingJobStatus,
)
from api.schemas.analytics_schema import (
    AnalyticsRequest,
    AnalyticsResponse,
    MetricsResponse,
    ModelPerformanceMetrics,
)
from api.schemas.feedback_schema import (
    FeedbackRequest,
    FeedbackResponse,
    FeedbackSummary,
)
from api.schemas.response_schema import (
    SuccessResponse,
    ErrorResponse,
    PaginatedResponse,
    HealthResponse,
    StatusResponse,
    MessageResponse,
    ValidationErrorDetail,
    DetailedErrorResponse,
)

__all__ = [
    # Prediction
    "PredictionRequest",
    "PredictionResponse",
    "BatchPredictionRequest",
    "BatchPredictionResponse",
    "ModelInfoResponse",
    # Training
    "TrainingRequest",
    "TrainingResponse",
    "TrainingStatus",
    "TrainingJobStatus",
    # Analytics
    "AnalyticsRequest",
    "AnalyticsResponse",
    "MetricsResponse",
    "ModelPerformanceMetrics",
    # Feedback
    "FeedbackRequest",
    "FeedbackResponse",
    "FeedbackSummary",
    # Common
    "SuccessResponse",
    "ErrorResponse",
    "PaginatedResponse",
    "HealthResponse",
    "StatusResponse",
    "MessageResponse",
    "ValidationErrorDetail",
    "DetailedErrorResponse",
]