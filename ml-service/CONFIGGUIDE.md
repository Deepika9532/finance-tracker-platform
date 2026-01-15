# Configuration Module Guide

## Overview

The `config/` module provides centralized, type-safe configuration management for the ML Service using Pydantic. It includes:

- **settings.py**: Application settings with environment variable support
- **logging_config.py**: Structured logging with JSON formatting
- **model_config.yaml**: Comprehensive model configuration
- **__init__.py**: Clean exports for easy importing

## 📁 Files

### 1. settings.py

Comprehensive application settings using Pydantic BaseSettings:

```python
from config import get_settings

settings = get_settings()
print(settings.database_url)
print(settings.model_path)
```

**Key Features:**
- Type-safe configuration with validation
- Environment variable support
- Cached settings (loaded once)
- Sensitive data masking
- Helper properties (is_production, is_development)

**Configuration Categories:**
- Application settings (name, version, environment)
- API configuration (host, port, workers)
- Security (API keys, JWT secrets)
- Database (PostgreSQL connection)
- Redis (caching)
- Model settings (paths, versions)
- MLflow integration
- Monitoring & metrics
- Rate limiting
- Cloud provider settings (AWS)

**Example Usage:**

```python
from config.settings import get_settings, is_production

# Get settings
settings = get_settings()

# Check environment
if is_production():
    print("Running in production mode")

# Access configuration
db_url = settings.database_url_str
model_path = settings.model_path

# Get safe dict (sensitive values masked)
safe_config = settings.dict_safe()
```

### 2. logging_config.py

Production-ready structured logging:

```python
from config import setup_logging, get_logger

# Setup logging (call once at startup)
setup_logging()

# Get logger in your modules
logger = get_logger(__name__)
logger.info("Application started")
```

**Key Features:**
- JSON formatting for production (machine-readable)
- Human-readable formatting for development
- Custom fields (app_name, version, environment)
- Context managers for temporary log levels
- Decorators for function call logging
- Structured metric logging

**JSON Log Format:**
```json
{
  "timestamp": "2024-01-13 10:30:45",
  "level": "INFO",
  "logger": "ml_service.api",
  "message": "Prediction completed",
  "app_name": "ml-service",
  "app_version": "0.1.0",
  "environment": "production",
  "file": "predictor.py",
  "line": 42,
  "function": "predict",
  "duration_seconds": 0.123
}
```

**Advanced Features:**

```python
from config.logging_config import (
    TemporaryLogLevel,
    log_function_call,
    log_exceptions,
    log_metric,
    log_performance,
    log_api_request,
    LoggerMixin
)

# Temporary log level
with TemporaryLogLevel('DEBUG'):
    # Debug logs here
    pass

# Decorator for logging function calls
@log_function_call()
def process_data(data):
    return data

# Decorator for exception logging
@log_exceptions()
def risky_operation():
    raise ValueError("Something went wrong")

# Log metrics
log_metric(logger, "accuracy", 0.95, model="v1")

# Log performance
log_performance(logger, "model_inference", 0.123, batch_size=32)

# Log API requests
log_api_request(logger, "POST", "/predict", 200, 0.5)

# Use LoggerMixin in classes
class MyService(LoggerMixin):
    def process(self):
        self.logger.info("Processing...")
```

### 3. model_config.yaml

Comprehensive model configuration with multiple examples:

**Features:**
- Multiple model definitions (classifier, regressor, neural net)
- Feature definitions with validation rules
- Preprocessing pipelines
- Inference settings
- Global configuration
- Monitoring settings
- A/B testing configuration
- Model versioning

**Loading the Configuration:**

```python
import yaml
from pathlib import Path

def load_model_config():
    config_path = Path("config/model_config.yaml")
    with open(config_path) as f:
        return yaml.safe_load(f)

config = load_model_config()
classifier = config['models']['classifier_v1']
```

**Model Types Included:**

1. **classifier_v1**: Binary classification (scikit-learn)
   - Customer churn prediction
   - Feature validation
   - Preprocessing pipeline
   - Probability outputs

2. **regressor_v1**: Regression (XGBoost)
   - Price prediction
   - Feature engineering
   - Post-processing
   - Output clipping

3. **neural_net_v1**: Deep learning (PyTorch)
   - Image classification
   - CNN architecture
   - GPU support
   - Top-K predictions

## 🚀 Quick Start

### 1. Basic Setup

```python
# main.py
from config import setup_logging, get_settings, get_logger

# Initialize
setup_logging()
settings = get_settings()
logger = get_logger(__name__)

logger.info(f"Starting {settings.app_name} v{settings.app_version}")
logger.info(f"Environment: {settings.app_env}")
logger.info(f"Debug mode: {settings.debug}")
```

### 2. Using in FastAPI

```python
# app.py
from fastapi import FastAPI, Depends
from config import get_settings, Settings

app = FastAPI()

@app.get("/config")
async def get_config(settings: Settings = Depends(get_settings)):
    return settings.dict_safe()

@app.get("/health")
async def health_check(settings: Settings = Depends(get_settings)):
    return {
        "status": "healthy",
        "app": settings.app_name,
        "version": settings.app_version,
        "environment": settings.app_env
    }
```

### 3. Database Connection

```python
from sqlalchemy import create_engine
from config import get_settings

settings = get_settings()
engine = create_engine(
    settings.database_url_str,
    pool_size=settings.database_pool_size,
    max_overflow=settings.database_max_overflow,
    echo=settings.database_echo
)
```

### 4. Redis Connection

```python
import redis
from config import get_settings

settings = get_settings()
redis_client = redis.from_url(
    settings.redis_url_str,
    max_connections=settings.redis_max_connections,
    decode_responses=True
)
```

## 🔧 Environment Variables

Create a `.env` file in the project root:

```bash
# Application
APP_ENV=production
DEBUG=false
LOG_LEVEL=INFO
LOG_FORMAT=json

# Database
DATABASE_URL=postgresql://user:pass@localhost:5432/mldb

# Redis
REDIS_URL=redis://localhost:6379/0

# Security (IMPORTANT: Change these!)
SECRET_KEY=your-super-secret-key-change-this
API_KEY=your-api-key-change-this
JWT_SECRET_KEY=your-jwt-secret-change-this

# Models
MODEL_PATH=/app/models
MODEL_VERSION=v1

# Features
ENABLE_METRICS=true
ENABLE_REQUEST_LOGGING=true
RATE_LIMIT_ENABLED=true
```

## 📊 Model Configuration Usage

```python
import yaml
from pathlib import Path
from typing import Dict, Any

class ModelConfigLoader:
    """Load and manage model configurations."""
    
    def __init__(self, config_path: str = "config/model_config.yaml"):
        self.config_path = Path(config_path)
        self._config = None
    
    @property
    def config(self) -> Dict[str, Any]:
        """Load configuration (cached)."""
        if self._config is None:
            with open(self.config_path) as f:
                self._config = yaml.safe_load(f)
        return self._config
    
    def get_model_config(self, model_name: str) -> Dict[str, Any]:
        """Get configuration for a specific model."""
        models = self.config.get('models', {})
        if model_name not in models:
            raise ValueError(f"Model {model_name} not found in config")
        return models[model_name]
    
    def get_features(self, model_name: str) -> list:
        """Get feature definitions for a model."""
        model_config = self.get_model_config(model_name)
        return model_config.get('features', [])
    
    def validate_input(self, model_name: str, input_data: dict) -> bool:
        """Validate input data against model schema."""
        features = self.get_features(model_name)
        
        for feature in features:
            name = feature['name']
            required = feature.get('required', False)
            
            # Check required fields
            if required and name not in input_data:
                raise ValueError(f"Missing required feature: {name}")
            
            if name in input_data:
                value = input_data[name]
                
                # Validate numeric ranges
                if feature['type'] in ['numeric', 'integer']:
                    min_val = feature.get('min')
                    max_val = feature.get('max')
                    if min_val is not None and value < min_val:
                        raise ValueError(f"{name} below minimum: {value} < {min_val}")
                    if max_val is not None and value > max_val:
                        raise ValueError(f"{name} above maximum: {value} > {max_val}")
                
                # Validate categorical values
                if feature['type'] == 'categorical':
                    categories = feature.get('categories', [])
                    if value not in categories:
                        raise ValueError(f"{name} not in valid categories: {categories}")
        
        return True

# Usage
loader = ModelConfigLoader()
model_config = loader.get_model_config('classifier_v1')
loader.validate_input('classifier_v1', {'age': 25, 'income': 50000, ...})
```

## 🎯 Best Practices

1. **Always use get_settings()** - It's cached and returns the same instance
2. **Setup logging once** - Call setup_logging() at application startup
3. **Use structured logging** - Include context with extra fields
4. **Validate configuration** - Pydantic validates on load
5. **Never commit .env** - Keep in .gitignore
6. **Use environment-specific configs** - Different .env files per environment
7. **Log sensitive operations** - Use appropriate log levels
8. **Monitor configuration changes** - Track config updates in production

## 🔒 Security Notes

- **Never commit secrets** to version control
- **Change default passwords** before deployment
- **Use environment variables** for sensitive data
- **Enable settings.dict_safe()** for logging configs
- **Rotate API keys** regularly
- **Use strong secret keys** (at least 32 characters)

## 📝 Testing Configuration

```python
# tests/test_config.py
import pytest
from config import get_settings, Settings

def test_settings_validation():
    """Test settings validation."""
    settings = get_settings()
    assert settings.app_name == "ml-service"
    assert settings.app_version == "0.1.0"

def test_database_url():
    """Test database URL formatting."""
    settings = get_settings()
    assert settings.database_url_str.startswith("postgresql://")

def test_production_check():
    """Test environment detection."""
    settings = get_settings()
    # Based on APP_ENV in .env
    assert isinstance(settings.is_production, bool)
```

## 🚦 Deployment Checklist

- [ ] Set `APP_ENV=production`
- [ ] Change all default secrets
- [ ] Configure database URL
- [ ] Configure Redis URL
- [ ] Set proper log level (INFO or WARNING)
- [ ] Enable JSON logging
- [ ] Disable debug mode
- [ ] Configure monitoring
- [ ] Set rate limits
- [ ] Review model configurations
- [ ] Test all environment variables

---

This configuration system provides a solid foundation for production ML services with proper validation, security, and observability! 🎉