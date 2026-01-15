"""Feedback request/response schemas."""

from typing import Optional, Dict, Any
from datetime import datetime
from pydantic import BaseModel, Field, field_validator


class FeedbackRequest(BaseModel):
    """Request schema for submitting prediction feedback."""
    
    prediction_id: str = Field(..., description="ID of the prediction to provide feedback for")
    
    actual_value: Any = Field(..., description="Actual observed value/outcome")
    
    feedback_type: str = Field(
        default="outcome",
        description="Type of feedback: 'outcome', 'quality', 'error'"
    )
    
    correctness_score: Optional[float] = Field(
        None,
        ge=0.0,
        le=1.0,
        description="How correct the prediction was (0-1)"
    )
    
    comments: Optional[str] = Field(
        None,
        max_length=1000,
        description="Additional feedback comments"
    )
    
    metadata: Dict[str, Any] = Field(
        default_factory=dict,
        description="Additional metadata"
    )
    
    # Additional fields
    user_id: Optional[str] = Field(None, description="ID of the user providing feedback")
    confidence_before_feedback: Optional[float] = Field(None, ge=0.0, le=1.0, description="Confidence of the original prediction")
    confidence_after_review: Optional[float] = Field(None, ge=0.0, le=1.0, description="Confidence after review")
    
    @field_validator('feedback_type')
    @classmethod
    def validate_feedback_type(cls, v: str) -> str:
        """Validate feedback type."""
        valid_types = ['outcome', 'quality', 'error', 'issue', 'improvement_suggestion']
        if v not in valid_types:
            raise ValueError(f"feedback_type must be one of {valid_types}")
        return v
    
    class Config:
        json_schema_extra = {
            "example": {
                "prediction_id": "pred_abc123",
                "actual_value": 1,
                "feedback_type": "outcome",
                "correctness_score": 0.0,
                "comments": "Customer did churn as predicted",
                "metadata": {
                    "source": "crm_system",
                    "verified": True
                },
                "user_id": "user_123",
                "confidence_before_feedback": 0.75,
                "confidence_after_review": 0.90
            }
        }


class FeedbackResponse(BaseModel):
    """Response schema for feedback submission."""
    
    feedback_id: str = Field(..., description="Unique feedback ID")
    prediction_id: str = Field(..., description="Related prediction ID")
    
    status: str = Field(default="received", description="Feedback status")
    
    prediction_correct: Optional[bool] = Field(
        None,
        description="Whether the prediction was correct"
    )
    
    model_updated: bool = Field(
        default=False,
        description="Whether feedback triggered model update"
    )
    
    created_at: datetime = Field(
        default_factory=datetime.utcnow,
        description="Feedback submission timestamp"
    )
    
    # Additional fields
    processed_at: Optional[datetime] = Field(None, description="When feedback was processed")
    feedback_impact: Optional[float] = Field(None, ge=0.0, le=1.0, description="Impact of feedback on model")
    suggested_improvements: Optional[List[str]] = Field(None, description="Suggested improvements from feedback")
    
    class Config:
        json_schema_extra = {
            "example": {
                "feedback_id": "fb_xyz789",
                "prediction_id": "pred_abc123",
                "status": "received",
                "prediction_correct": False,
                "model_updated": False,
                "created_at": "2024-01-15T10:30:00Z",
                "processed_at": "2024-01-15T10:35:00Z",
                "feedback_impact": 0.1,
                "suggested_improvements": ["Add feature X", "Improve preprocessing"]
            }
        }


class FeedbackSummary(BaseModel):
    """Summary of feedback for a model."""
    
    model_version: str
    
    total_feedback: int = Field(..., ge=0)
    correct_predictions: int = Field(..., ge=0)
    incorrect_predictions: int = Field(..., ge=0)
    
    accuracy_from_feedback: float = Field(..., ge=0.0, le=1.0)
    
    avg_correctness_score: Optional[float] = Field(None, ge=0.0, le=1.0)
    
    feedback_by_type: Dict[str, int] = Field(
        default_factory=dict,
        description="Feedback count by type"
    )
    
    last_updated: datetime = Field(default_factory=datetime.utcnow)
    
    # Additional summary fields
    avg_resolution_time_hours: Optional[float] = Field(None, ge=0.0, description="Average resolution time in hours")
    feedback_by_source: Optional[Dict[str, int]] = Field(None, description="Feedback count by source")
    feedback_by_category: Optional[Dict[str, int]] = Field(None, description="Feedback count by category")
    
    class Config:
        json_schema_extra = {
            "example": {
                "model_version": "v1.0.0",
                "total_feedback": 1000,
                "correct_predictions": 890,
                "incorrect_predictions": 110,
                "accuracy_from_feedback": 0.89,
                "avg_correctness_score": 0.85,
                "feedback_by_type": {
                    "outcome": 950,
                    "quality": 30,
                    "error": 20
                },
                "last_updated": "2024-01-15T10:30:00Z",
                "avg_resolution_time_hours": 2.5,
                "feedback_by_source": {
                    "web_ui": 600,
                    "api": 300,
                    "mobile": 100
                },
                "feedback_by_category": {
                    "accuracy": 800,
                    "interface": 150,
                    "performance": 50
                }
            }
        }