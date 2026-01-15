# Finance Tracker Platform ML Service Setup Guide

## Prerequisites

### System Requirements
- Operating System: Windows 10+, macOS 10.14+, or Linux (Ubuntu 18.04+, CentOS 7+)
- Python: 3.8 or higher
- RAM: 8GB minimum, 16GB recommended
- Disk Space: 10GB free space
- CPU: Multi-core processor recommended

### Software Dependencies
- Python 3.8+
- pip package manager
- Git
- Docker (optional, for containerized deployment)
- PostgreSQL or MySQL (for production deployments)

## Installation Steps

### 1. Clone the Repository
```bash
git clone https://github.com/finance-tracker-platform/ml-service.git
cd ml-service
```

### 2. Create Virtual Environment
```bash
python -m venv venv
source venv/bin/activate  # On Windows: venv\Scripts\activate
```

### 3. Install Dependencies
```bash
pip install -r requirements.txt
```

If requirements.txt doesn't exist, install the essential packages:
```bash
pip install fastapi uvicorn scikit-learn pandas numpy tensorflow flask sqlalchemy psycopg2-binary python-dotenv pydantic
```

### 4. Environment Configuration
Create a `.env` file in the project root with the following variables:

```env
# Database Configuration
DATABASE_URL=postgresql://username:password@localhost:5432/finance_tracker_ml
# Or for SQLite: sqlite:///./finance_tracker_ml.db

# API Configuration
API_KEY=your-secret-api-key
API_VERSION=v1

# Model Storage
MODEL_STORAGE_PATH=./models

# Logging
LOG_LEVEL=INFO
LOG_FILE_PATH=./logs/app.log

# External Services
EXTERNAL_API_KEY=your-external-service-api-key

# Security
SECRET_KEY=your-super-secret-key-for-security
ALGORITHM=HS256
ACCESS_TOKEN_EXPIRE_MINUTES=30
```

### 5. Initialize Database
```bash
# Run database migrations
python -m alembic upgrade head
# Or if using a simple setup script:
python scripts/init_db.py
```

### 6. Download Pre-trained Models (Optional)
If you want to start with pre-trained models:

```bash
# Create models directory
mkdir -p models/production

# Download pre-trained models (example commands)
curl -o models/production/spending_predictor.pkl "https://example.com/spending_predictor.pkl"
curl -o models/production/category_classifier.pkl "https://example.com/category_classifier.pkl"
curl -o models/production/anomaly_detector.pkl "https://example.com/anomaly_detector.pkl"
```

### 7. Run the Application
```bash
# For development
uvicorn main:app --reload --host 0.0.0.0 --port 8000

# For production (using gunicorn, install separately if needed)
gunicorn main:app --workers 4 --worker-class uvicorn.workers.UvicornWorker --bind 0.0.0.0:8000
```

## Configuration Options

### Core Configuration
The service can be configured through environment variables or a configuration file:

```python
# config.py
class Settings:
    api_key: str = os.getenv("API_KEY", "")
    database_url: str = os.getenv("DATABASE_URL", "sqlite:///./finance_tracker_ml.db")
    model_storage_path: str = os.getenv("MODEL_STORAGE_PATH", "./models")
    log_level: str = os.getenv("LOG_LEVEL", "INFO")
    secret_key: str = os.getenv("SECRET_KEY", "dev-secret-key")
    algorithm: str = os.getenv("ALGORITHM", "HS256")
    access_token_expire_minutes: int = int(os.getenv("ACCESS_TOKEN_EXPIRE_MINUTES", "30"))
```

### Model Configuration
Each model type has specific configuration parameters that can be adjusted:

```yaml
# config/models.yml
spending_predictor:
  n_estimators: 100
  max_depth: 10
  prediction_horizon: 7
  feature_columns:
    - amount
    - category
    - day_of_week
    - month
    - user_id_encoded

category_classifier:
  max_features: 1000
  n_estimators: 100
  min_samples_leaf: 10
  text_columns:
    - description
    - merchant_name
```

## Running Tests
```bash
# Run all tests
pytest tests/

# Run specific test suites
pytest tests/unit/
pytest tests/integration/
pytest tests/e2e/

# Run tests with coverage
pytest --cov=src tests/
```

## Development Setup

### Installing in Development Mode
```bash
pip install -e .
```

### Setting Up Pre-commit Hooks
```bash
pip install pre-commit
pre-commit install
```

### IDE Configuration
For VS Code, create `.vscode/settings.json`:
```json
{
    "python.defaultInterpreterPath": "./venv/bin/python",
    "python.linting.enabled": true,
    "python.linting.pylintEnabled": true,
    "python.formatting.provider": "black",
    "python.linting.flake8Enabled": true
}
```

## Docker Setup (Optional)

### Build Docker Image
```bash
docker build -t finance-tracker-ml-service -f deployment/docker/Dockerfile.prod .
```

### Run with Docker
```bash
docker run -d -p 8000:8000 \
  -e DATABASE_URL=postgresql://user:pass@host:5432/db \
  -e API_KEY=your-api-key \
  --name ml-service \
  finance-tracker-ml-service
```

### Run with Docker Compose
```bash
docker-compose -f deployment/docker/docker-compose.prod.yml up -d
```

## Troubleshooting

### Common Issues
1. **Import errors**: Make sure virtual environment is activated and all dependencies are installed
2. **Database connection errors**: Verify database server is running and credentials are correct
3. **Port already in use**: Change the port in the run command or stop the conflicting service

### Checking Service Status
```bash
# Check if service is running
curl http://localhost:8000/health

# Check logs
tail -f logs/app.log
```

## Next Steps
After successful setup:
1. Train your first model using the training API
2. Configure monitoring and alerting
3. Set up automated retraining pipeline
4. Integrate with the main Finance Tracker Platform application