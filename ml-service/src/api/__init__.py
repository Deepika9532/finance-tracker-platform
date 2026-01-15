"""API module for ML Service.

This module contains all API-related components including:
- FastAPI application setup
- Route handlers
- Middleware
- Request/response schemas
- Dependencies
"""

from api.main import app, create_application
from api.dependencies import (
    ApiKeyDep,
    OptionalApiKeyDep,
    CurrentUserDep,
    SettingsDep,
    DBSessionDep,
    get_app_settings,
    get_db,
    get_current_user,
    verify_api_key,
    verify_optional_api_key,
    get_model_service,
    PaginationDep,
    CommonQueryDep,
)
from api.schemas import (
    PredictionRequest,
    PredictionResponse,
    BatchPredictionRequest,
    BatchPredictionResponse,
    TrainingRequest,
    TrainingResponse,
    TrainingStatus,
    AnalyticsRequest,
    AnalyticsResponse,
    MetricsResponse,
    FeedbackRequest,
    FeedbackResponse,
    SuccessResponse,
    ErrorResponse,
    HealthResponse,
)

__all__ = [
    # Application
    "app", "create_application",
    
    # Dependencies
    "ApiKeyDep",
    "OptionalApiKeyDep",
    "CurrentUserDep",
    "SettingsDep",
    "DBSessionDep",
    "get_app_settings",
    "get_db",
    "get_current_user",
    "verify_api_key",
    "verify_optional_api_key",
    "get_model_service",
    "PaginationDep",
    "CommonQueryDep",
    
    # Schemas
    "PredictionRequest",
    "PredictionResponse",
    "BatchPredictionRequest",
    "BatchPredictionResponse",
    "TrainingRequest",
    "TrainingResponse",
    "TrainingStatus",
    "AnalyticsRequest",
    "AnalyticsResponse",
    "MetricsResponse",
    "FeedbackRequest",
    "FeedbackResponse",
    "SuccessResponse",
    "ErrorResponse",
    "HealthResponse",
]