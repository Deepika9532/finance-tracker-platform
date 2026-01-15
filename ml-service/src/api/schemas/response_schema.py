"""Common response schemas."""

from typing import Generic, TypeVar, Optional, List, Any, Dict, Union
from datetime import datetime
from pydantic import BaseModel, Field

T = TypeVar('T')


class SuccessResponse(BaseModel, Generic[T]):
    """Generic success response wrapper.
    
    Example:
        SuccessResponse[PredictionResponse](
            success=True,
            data=prediction_response,
            message="Prediction completed successfully"
        )
    """
    
    success: bool = Field(default=True, description="Operation success status")
    data: Optional[T] = Field(None, description="Response data")
    message: Optional[str] = Field(None, description="Optional success message")
    timestamp: datetime = Field(default_factory=datetime.utcnow)
    request_id: Optional[str] = Field(None, description="Request ID for tracking")


class ErrorResponse(BaseModel):
    """Standard error response.
    
    Example:
        {
            "error": {
                "message": "Model not found",
                "status_code": 404,
                "error_code": "MODEL_NOT_FOUND",
                "details": {"model_name": "v3"}
            },
            "request_id": "req_abc123"
        }
    """
    
    success: bool = Field(default=False, description="Operation success status")
    error: Dict[str, Any] = Field(
        ..., 
        description="Error details",
        examples=[{
            "message": "Validation failed",
            "status_code": 422,
            "error_code": "VALIDATION_ERROR"
        }]
    )
    request_id: Optional[str] = Field(None, description="Request ID for tracking")
    timestamp: datetime = Field(default_factory=datetime.utcnow)


class PaginatedResponse(BaseModel, Generic[T]):
    """Paginated response wrapper.
    
    Example:
        PaginatedResponse[PredictionResponse](
            items=[pred1, pred2, pred3],
            total=100,
            page=1,
            page_size=10,
            total_pages=10
        )
    """
    
    items: List[T] = Field(..., description="List of items")
    total: int = Field(..., ge=0, description="Total number of items")
    
    page: int = Field(default=1, ge=1, description="Current page number")
    page_size: int = Field(default=10, ge=1, le=1000, description="Items per page")
    total_pages: int = Field(..., ge=0, description="Total number of pages")
    
    has_next: bool = Field(..., description="Whether there's a next page")
    has_previous: bool = Field(..., description="Whether there's a previous page")
    
    @classmethod
    def create(
        cls,
        items: List[T],
        total: int,
        page: int = 1,
        page_size: int = 10
    ) -> "PaginatedResponse[T]":
        """Create paginated response with calculated fields.
        
        Args:
            items: List of items for current page
            total: Total number of items
            page: Current page number
            page_size: Items per page
            
        Returns:
            PaginatedResponse: Paginated response instance
        """
        total_pages = (total + page_size - 1) // page_size  # Ceiling division
        
        return cls(
            items=items,
            total=total,
            page=page,
            page_size=page_size,
            total_pages=total_pages,
            has_next=page < total_pages,
            has_previous=page > 1,
        )


class HealthResponse(BaseModel):
    """Health check response.
    
    Example:
        {
            "status": "healthy",
            "version": "0.1.0",
            "uptime_seconds": 3600,
            "services": {
                "database": "healthy",
                "redis": "healthy",
                "model": "healthy"
            }
        }
    """
    
    status: str = Field(..., description="Overall health status")
    version: str = Field(..., description="Application version")
    
    uptime_seconds: float = Field(..., ge=0.0, description="Service uptime")
    
    services: Dict[str, str] = Field(
        default_factory=dict,
        description="Health status of individual services"
    )
    
    timestamp: datetime = Field(default_factory=datetime.utcnow)
    
    class Config:
        json_schema_extra = {
            "example": {
                "status": "healthy",
                "version": "0.1.0",
                "uptime_seconds": 3600.5,
                "services": {
                    "database": "healthy",
                    "redis": "healthy",
                    "model": "healthy"
                },
                "timestamp": "2024-01-15T10:30:00Z"
            }
        }


class StatusResponse(BaseModel):
    """Simple status response."""
    
    status: str = Field(..., description="Status message")
    message: Optional[str] = Field(None, description="Optional message")
    timestamp: datetime = Field(default_factory=datetime.utcnow)


class MessageResponse(BaseModel):
    """Simple message response."""
    
    message: str = Field(..., description="Response message")
    request_id: Optional[str] = Field(None, description="Request ID for tracking")
    timestamp: datetime = Field(default_factory=datetime.utcnow)


class ValidationErrorDetail(BaseModel):
    """Validation error detail."""
    
    field: str = Field(..., description="Field that failed validation")
    message: str = Field(..., description="Validation error message")
    type: str = Field(..., description="Error type")
    value: Optional[Any] = Field(None, description="Invalid value")


class DetailedErrorResponse(BaseModel):
    """Detailed error response with validation errors."""
    
    success: bool = Field(default=False, description="Operation success status")
    error: str = Field(..., description="Error message")
    status_code: int = Field(..., description="HTTP status code")
    error_code: Optional[str] = Field(None, description="Application error code")
    details: Optional[Dict[str, Any]] = Field(None, description="Additional error details")
    validation_errors: Optional[List[ValidationErrorDetail]] = Field(
        None,
        description="Detailed validation errors"
    )
    request_id: Optional[str] = Field(None, description="Request ID for tracking")
    timestamp: datetime = Field(default_factory=datetime.utcnow)