"""Application settings using Pydantic BaseSettings.

This module provides type-safe configuration management with validation.
Settings are loaded from environment variables and .env files.
"""

from functools import lru_cache
from typing import List, Optional
from pathlib import Path

from pydantic import Field, field_validator, PostgresDsn, RedisDsn
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    """Main application settings."""
    
    # Application
    app_name: str = Field(default="ml-service", description="Application name")
    app_version: str = Field(default="0.1.0", description="Application version")
    app_env: str = Field(default="development", description="Environment (development/staging/production)")
    debug: bool = Field(default=False, description="Debug mode")
    
    # API Configuration
    api_host: str = Field(default="0.0.0.0", description="API host")
    api_port: int = Field(default=8000, description="API port")
    api_workers: int = Field(default=4, description="Number of API workers")
    api_reload: bool = Field(default=True, description="Auto-reload on code changes")
    api_prefix: str = Field(default="/api/v1", description="API route prefix")
    
    # Security
    secret_key: str = Field(default="change-this-secret-key", description="Secret key for signing")
    api_key: str = Field(default="change-this-api-key", description="API authentication key")
    jwt_secret_key: str = Field(default="change-this-jwt-secret", description="JWT secret key")
    jwt_algorithm: str = Field(default="HS256", description="JWT algorithm")
    access_token_expire_minutes: int = Field(default=30, description="Access token expiration")
    
    # CORS
    cors_origins: List[str] = Field(
        default=["http://localhost:3000", "http://localhost:8000"],
        description="Allowed CORS origins"
    )
    cors_allow_credentials: bool = Field(default=True, description="Allow credentials in CORS")
    cors_allow_methods: List[str] = Field(default=["*"], description="Allowed HTTP methods")
    cors_allow_headers: List[str] = Field(default=["*"], description="Allowed HTTP headers")
    
    # Database
    database_url: PostgresDsn = Field(
        default="postgresql://mluser:mlpassword@localhost:5432/mldb",
        description="PostgreSQL connection URL"
    )
    database_pool_size: int = Field(default=20, description="Database connection pool size")
    database_max_overflow: int = Field(default=10, description="Max overflow connections")
    database_echo: bool = Field(default=False, description="Echo SQL statements")
    
    # Redis
    redis_url: RedisDsn = Field(
        default="redis://localhost:6379/0",
        description="Redis connection URL"
    )
    redis_max_connections: int = Field(default=50, description="Maximum Redis connections")
    cache_ttl: int = Field(default=3600, description="Default cache TTL in seconds")
    cache_enabled: bool = Field(default=True, description="Enable caching")
    
    # Model Configuration
    model_path: Path = Field(default=Path("./models"), description="Path to model files")
    model_version: str = Field(default="v1", description="Current model version")
    model_batch_size: int = Field(default=32, description="Batch size for inference")
    max_prediction_batch_size: int = Field(default=100, description="Maximum batch size for predictions")
    model_cache_enabled: bool = Field(default=True, description="Cache model predictions")
    
    # MLflow
    mlflow_tracking_uri: str = Field(
        default="http://localhost:5000",
        description="MLflow tracking server URI"
    )
    mlflow_experiment_name: str = Field(
        default="ml-service-experiment",
        description="MLflow experiment name"
    )
    mlflow_enabled: bool = Field(default=False, description="Enable MLflow tracking")
    
    # Logging
    log_level: str = Field(default="INFO", description="Logging level")
    log_format: str = Field(default="json", description="Log format (json/text)")
    log_file: Optional[Path] = Field(default=None, description="Log file path")
    
    # Monitoring & Metrics
    enable_metrics: bool = Field(default=True, description="Enable Prometheus metrics")
    metrics_port: int = Field(default=9090, description="Metrics endpoint port")
    prometheus_multiproc_dir: Optional[Path] = Field(
        default=None,
        description="Prometheus multiprocess directory"
    )
    
    # Feature Flags
    enable_async_predictions: bool = Field(default=True, description="Enable async predictions")
    enable_model_caching: bool = Field(default=True, description="Cache loaded models in memory")
    enable_request_logging: bool = Field(default=True, description="Log all API requests")
    
    # Rate Limiting
    rate_limit_enabled: bool = Field(default=True, description="Enable rate limiting")
    rate_limit_per_minute: int = Field(default=100, description="Requests per minute per IP")
    rate_limit_per_hour: int = Field(default=1000, description="Requests per hour per IP")
    
    # AWS Configuration (optional)
    aws_access_key_id: Optional[str] = Field(default=None, description="AWS access key")
    aws_secret_access_key: Optional[str] = Field(default=None, description="AWS secret key")
    aws_default_region: str = Field(default="us-east-1", description="AWS region")
    s3_bucket_name: Optional[str] = Field(default=None, description="S3 bucket for models")
    
    # Email Configuration (optional)
    smtp_host: Optional[str] = Field(default=None, description="SMTP host")
    smtp_port: int = Field(default=587, description="SMTP port")
    smtp_user: Optional[str] = Field(default=None, description="SMTP username")
    smtp_password: Optional[str] = Field(default=None, description="SMTP password")
    alert_email: Optional[str] = Field(default=None, description="Email for alerts")
    
    # Sentry (Error Tracking)
    sentry_dsn: Optional[str] = Field(default=None, description="Sentry DSN for error tracking")
    sentry_environment: Optional[str] = Field(default=None, description="Sentry environment")
    sentry_traces_sample_rate: float = Field(default=1.0, description="Sentry trace sampling rate")
    
    # Testing
    test_database_url: Optional[PostgresDsn] = Field(
        default=None,
        description="Test database URL"
    )
    
    model_config = SettingsConfigDict(
        env_file=".env",
        env_file_encoding="utf-8",
        case_sensitive=False,
        extra="ignore"
    )
    
    @field_validator("log_level")
    @classmethod
    def validate_log_level(cls, v: str) -> str:
        """Validate log level."""
        valid_levels = ["DEBUG", "INFO", "WARNING", "ERROR", "CRITICAL"]
        v = v.upper()
        if v not in valid_levels:
            raise ValueError(f"log_level must be one of {valid_levels}")
        return v
    
    @field_validator("app_env")
    @classmethod
    def validate_app_env(cls, v: str) -> str:
        """Validate application environment."""
        valid_envs = ["development", "staging", "production"]
        v = v.lower()
        if v not in valid_envs:
            raise ValueError(f"app_env must be one of {valid_envs}")
        return v
    
    @field_validator("model_path")
    @classmethod
    def validate_model_path(cls, v: Path) -> Path:
        """Ensure model path exists."""
        if not v.exists():
            v.mkdir(parents=True, exist_ok=True)
        return v
    
    @property
    def is_production(self) -> bool:
        """Check if running in production."""
        return self.app_env == "production"
    
    @property
    def is_development(self) -> bool:
        """Check if running in development."""
        return self.app_env == "development"
    
    @property
    def database_url_str(self) -> str:
        """Get database URL as string."""
        return str(self.database_url)
    
    @property
    def redis_url_str(self) -> str:
        """Get Redis URL as string."""
        return str(self.redis_url)
    
    def get_model_config_path(self) -> Path:
        """Get path to model configuration file."""
        return Path(__file__).parent / "model_config.yaml"
    
    def dict_safe(self) -> dict:
        """Return settings as dict with sensitive values masked."""
        data = self.model_dump()
        sensitive_keys = [
            "secret_key",
            "api_key",
            "jwt_secret_key",
            "database_url",
            "redis_url",
            "aws_access_key_id",
            "aws_secret_access_key",
            "smtp_password",
            "sentry_dsn",
        ]
        for key in sensitive_keys:
            if key in data and data[key]:
                data[key] = "***REDACTED***"
        return data


@lru_cache()
def get_settings() -> Settings:
    """Get cached settings instance.
    
    This function uses lru_cache to ensure settings are loaded only once.
    
    Returns:
        Settings: Application settings instance
    """
    return Settings()


# Convenience function for common use cases
def get_db_url() -> str:
    """Get database URL string."""
    return get_settings().database_url_str


def get_redis_url() -> str:
    """Get Redis URL string."""
    return get_settings().redis_url_str


def is_production() -> bool:
    """Check if running in production environment."""
    return get_settings().is_production


def is_development() -> bool:
    """Check if running in development environment."""
    return get_settings().is_development