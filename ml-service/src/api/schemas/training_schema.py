"""Training request/response schemas."""

from typing import Optional, Dict, Any, List
from datetime import datetime
from enum import Enum
from pydantic import BaseModel, Field


class TrainingStatus(str, Enum):
    """Training job status enumeration."""
    PENDING = "pending"
    RUNNING = "running"
    COMPLETED = "completed"
    FAILED = "failed"
    CANCELLED = "cancelled"
    PAUSED = "paused"
    QUEUED = "queued"


class TrainingRequest(BaseModel):
    """Request schema for starting a training job."""
    
    model_name: str = Field(..., description="Name for the model")
    model_type: str = Field(..., description="Type of model (classification/regression)")
    
    training_data_path: str = Field(..., description="Path to training data")
    validation_data_path: Optional[str] = Field(None, description="Path to validation data")
    
    hyperparameters: Dict[str, Any] = Field(
        default_factory=dict,
        description="Model hyperparameters"
    )
    
    features: List[str] = Field(..., description="Feature column names")
    target: str = Field(..., description="Target column name")
    
    test_size: float = Field(default=0.2, ge=0.1, le=0.5, description="Test set ratio")
    random_state: int = Field(default=42, description="Random seed")
    
    enable_mlflow: bool = Field(default=True, description="Log to MLflow")
    tags: Dict[str, str] = Field(default_factory=dict, description="Training job tags")
    
    # Additional fields
    experiment_name: Optional[str] = Field(None, description="MLflow experiment name")
    gpu_enabled: bool = Field(default=False, description="Whether to use GPU for training")
    max_runtime_hours: float = Field(default=24.0, ge=0.1, description="Maximum training runtime in hours")
    early_stopping_patience: Optional[int] = Field(None, description="Patience for early stopping")
    cross_validation_folds: Optional[int] = Field(None, ge=2, description="Number of cross-validation folds")
    
    class Config:
        json_schema_extra = {
            "example": {
                "model_name": "churn_classifier_v2",
                "model_type": "classification",
                "training_data_path": "data/train.csv",
                "hyperparameters": {
                    "max_depth": 10,
                    "n_estimators": 100,
                    "learning_rate": 0.1
                },
                "features": ["age", "income", "tenure_months"],
                "target": "churn",
                "test_size": 0.2,
                "enable_mlflow": True,
                "experiment_name": "churn_prediction_experiment",
                "gpu_enabled": False,
                "max_runtime_hours": 12.0,
                "early_stopping_patience": 5,
                "cross_validation_folds": 5
            }
        }


class TrainingResponse(BaseModel):
    """Response schema for training job."""
    
    job_id: str = Field(..., description="Training job ID")
    status: TrainingStatus = Field(..., description="Current job status")
    
    model_name: str = Field(..., description="Model name")
    model_version: Optional[str] = Field(None, description="Model version if completed")
    
    started_at: datetime = Field(default_factory=datetime.utcnow)
    completed_at: Optional[datetime] = Field(None, description="Completion timestamp")
    
    metrics: Optional[Dict[str, float]] = Field(None, description="Training metrics")
    error_message: Optional[str] = Field(None, description="Error message if failed")
    
    mlflow_run_id: Optional[str] = Field(None, description="MLflow run ID")
    
    # Additional fields
    experiment_id: Optional[str] = Field(None, description="MLflow experiment ID")
    model_artifact_path: Optional[str] = Field(None, description="Path to saved model artifact")
    training_duration_seconds: Optional[float] = Field(None, ge=0.0, description="Total training duration in seconds")
    best_checkpoint_path: Optional[str] = Field(None, description="Path to best checkpoint during training")
    peak_gpu_memory_mb: Optional[float] = Field(None, ge=0.0, description="Peak GPU memory usage in MB")
    peak_cpu_memory_mb: Optional[float] = Field(None, ge=0.0, description="Peak CPU memory usage in MB")
    
    class Config:
        json_schema_extra = {
            "example": {
                "job_id": "job_abc123",
                "status": "completed",
                "model_name": "churn_classifier_v2",
                "model_version": "v2.0.0",
                "started_at": "2024-01-15T10:00:00Z",
                "completed_at": "2024-01-15T10:15:00Z",
                "metrics": {
                    "accuracy": 0.89,
                    "precision": 0.87,
                    "recall": 0.91,
                    "f1_score": 0.89
                },
                "mlflow_run_id": "run_xyz789",
                "experiment_id": "exp_123456",
                "model_artifact_path": "artifacts/model.pkl",
                "training_duration_seconds": 900.5,
                "peak_gpu_memory_mb": 2048.0,
                "peak_cpu_memory_mb": 4096.0
            }
        }


class TrainingJobStatus(BaseModel):
    """Detailed training job status."""
    
    job_id: str
    status: TrainingStatus
    progress: float = Field(ge=0.0, le=100.0, description="Progress percentage")
    
    current_epoch: Optional[int] = None
    total_epochs: Optional[int] = None
    
    current_step: Optional[int] = None
    total_steps: Optional[int] = None
    
    elapsed_time_seconds: float = Field(ge=0.0)
    estimated_time_remaining_seconds: Optional[float] = None
    
    logs: List[str] = Field(default_factory=list, description="Recent log messages")
    
    # Additional fields
    current_loss: Optional[float] = Field(None, description="Current loss value")
    best_loss: Optional[float] = Field(None, description="Best loss achieved so far")
    learning_rate: Optional[float] = Field(None, description="Current learning rate")
    epoch_start_time: Optional[datetime] = Field(None, description="Start time of current epoch")
    metrics_history: Optional[Dict[str, List[float]]] = Field(None, description="Historical metrics per epoch")