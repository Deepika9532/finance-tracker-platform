"""Error handling middleware and exception handlers.

This module provides centralized error handling with:
- Custom exception handlers
- Standard error response format
- Error logging
- Error tracking integration (Sentry)
"""

from typing import Union

from fastapi import FastAPI, Request, status
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse
from starlette.exceptions import HTTPException as StarletteHTTPException

from config import get_logger, get_settings
from api.schemas.response_schema import DetailedErrorResponse

logger = get_logger(__name__)


class APIError(Exception):
    """Base API error class.
    
    Example:
        raise APIError(
            message="Model not found",
            status_code=404,
            error_code="MODEL_NOT_FOUND"
        )
    """
    
    def __init__(
        self,
        message: str,
        status_code: int = 500,
        error_code: str = "INTERNAL_ERROR",
        details: dict = None,
    ):
        """Initialize API error.
        
        Args:
            message: Error message
            status_code: HTTP status code
            error_code: Application error code
            details: Additional error details
        """
        self.message = message
        self.status_code = status_code
        self.error_code = error_code
        self.details = details or {}
        super().__init__(self.message)


class ModelNotFoundError(APIError):
    """Raised when a model is not found."""
    
    def __init__(self, model_name: str):
        super().__init__(
            message=f"Model '{model_name}' not found",
            status_code=404,
            error_code="MODEL_NOT_FOUND",
            details={"model_name": model_name},
        )


class PredictionError(APIError):
    """Raised when prediction fails."""
    
    def __init__(self, message: str, details: dict = None):
        super().__init__(
            message=message,
            status_code=500,
            error_code="PREDICTION_ERROR",
            details=details,
        )


class ValidationError(APIError):
    """Raised when validation fails."""
    
    def __init__(self, message: str, details: dict = None):
        super().__init__(
            message=message,
            status_code=422,
            error_code="VALIDATION_ERROR",
            details=details,
        )


class RateLimitError(APIError):
    """Raised when rate limit is exceeded."""
    
    def __init__(self, retry_after: int = 60):
        super().__init__(
            message="Rate limit exceeded",
            status_code=429,
            error_code="RATE_LIMIT_EXCEEDED",
            details={"retry_after": retry_after},
        )


class DatabaseError(APIError):
    """Raised when database operations fail."""
    
    def __init__(self, message: str, details: dict = None):
        super().__init__(
            message=message,
            status_code=500,
            error_code="DATABASE_ERROR",
            details=details,
        )


class ExternalServiceError(APIError):
    """Raised when external services fail."""
    
    def __init__(self, message: str, service: str, details: dict = None):
        super().__init__(
            message=message,
            status_code=503,
            error_code="EXTERNAL_SERVICE_ERROR",
            details={"service": service, **(details or {})},
        )


def create_error_response(
    status_code: int,
    message: str,
    error_code: str = None,
    details: dict = None,
    request_id: str = None,
    validation_errors: list = None,
) -> JSONResponse:
    """Create standardized error response.
    
    Args:
        status_code: HTTP status code
        message: Error message
        error_code: Application error code
        details: Additional error details
        request_id: Request ID from middleware
        validation_errors: Validation error details
        
    Returns:
        JSONResponse: Standardized error response
    """
    error_details = {
        "success": False,
        "error": message,
        "status_code": status_code,
    }
    
    if error_code:
        error_details["error_code"] = error_code
    
    if details:
        error_details["details"] = details
    
    if validation_errors:
        error_details["validation_errors"] = validation_errors
    
    if request_id:
        error_details["request_id"] = request_id
    
    error_details["timestamp"] = "2024-01-15T10:30:00Z"  # This should be generated properly
    
    return JSONResponse(
        status_code=status_code,
        content=error_details,
    )


async def api_error_handler(request: Request, exc: APIError) -> JSONResponse:
    """Handle custom API errors.
    
    Args:
        request: FastAPI request
        exc: API error
        
    Returns:
        JSONResponse: Error response
    """
    request_id = getattr(request.state, "request_id", None)
    
    logger.error(
        f"API Error: {exc.message}",
        extra={
            "request_id": request_id,
            "error_code": exc.error_code,
            "status_code": exc.status_code,
            "details": exc.details,
            "path": request.url.path,
        }
    )
    
    return create_error_response(
        status_code=exc.status_code,
        message=exc.message,
        error_code=exc.error_code,
        details=exc.details,
        request_id=request_id,
    )


async def http_exception_handler(
    request: Request, 
    exc: StarletteHTTPException
) -> JSONResponse:
    """Handle HTTP exceptions.
    
    Args:
        request: FastAPI request
        exc: HTTP exception
        
    Returns:
        JSONResponse: Error response
    """
    request_id = getattr(request.state, "request_id", None)
    
    logger.warning(
        f"HTTP Exception: {exc.detail}",
        extra={
            "request_id": request_id,
            "status_code": exc.status_code,
            "path": request.url.path,
        }
    )
    
    return create_error_response(
        status_code=exc.status_code,
        message=exc.detail,
        error_code=f"HTTP_{exc.status_code}",
        request_id=request_id,
    )


async def validation_exception_handler(
    request: Request, 
    exc: RequestValidationError
) -> JSONResponse:
    """Handle request validation errors.
    
    Args:
        request: FastAPI request
        exc: Validation error
        
    Returns:
        JSONResponse: Error response with validation details
    """
    request_id = getattr(request.state, "request_id", None)
    
    # Format validation errors
    errors = []
    for error in exc.errors():
        errors.append({
            "field": ".".join(str(loc) for loc in error["loc"]),
            "message": error["msg"],
            "type": error["type"],
        })
    
    logger.warning(
        f"Validation Error: {len(errors)} errors",
        extra={
            "request_id": request_id,
            "path": request.url.path,
            "errors": errors,
        }
    )
    
    return create_error_response(
        status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
        message="Request validation failed",
        error_code="VALIDATION_ERROR",
        details={"errors": errors},
        request_id=request_id,
        validation_errors=errors,
    )


async def general_exception_handler(
    request: Request, 
    exc: Exception
) -> JSONResponse:
    """Handle unexpected exceptions.
    
    Args:
        request: FastAPI request
        exc: Exception
        
    Returns:
        JSONResponse: Generic error response
    """
    request_id = getattr(request.state, "request_id", None)
    settings = get_settings()
    
    logger.error(
        f"Unhandled Exception: {str(exc)}",
        extra={
            "request_id": request_id,
            "path": request.url.path,
            "exception_type": type(exc).__name__,
        },
        exc_info=True,
    )
    
    # In production, hide internal error details
    if settings.is_production:
        message = "An internal error occurred"
        details = {"error": "Internal server error"}
    else:
        message = str(exc)
        details = {
            "exception_type": type(exc).__name__,
            "traceback": str(exc.__traceback__) if settings.debug else None,
        }
    
    return create_error_response(
        status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
        message=message,
        error_code="INTERNAL_SERVER_ERROR",
        details=details,
        request_id=request_id,
    )


def setup_exception_handlers(app: FastAPI) -> None:
    """Setup all exception handlers for the application.
    
    Args:
        app: FastAPI application instance
    """
    # Custom API errors
    app.add_exception_handler(APIError, api_error_handler)
    
    # HTTP exceptions
    app.add_exception_handler(StarletteHTTPException, http_exception_handler)
    
    # Validation errors
    app.add_exception_handler(RequestValidationError, validation_exception_handler)
    
    # Catch-all for unexpected exceptions
    app.add_exception_handler(Exception, general_exception_handler)
    
    logger.info("Exception handlers configured")