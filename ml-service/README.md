# ML Service

A production-ready machine learning service built with FastAPI, providing scalable model serving with monitoring, caching, and database integration.

## Features

- 🚀 **FastAPI Framework**: High-performance async API
- 🤖 **ML Model Serving**: Support for scikit-learn, PyTorch, TensorFlow
- 📊 **Monitoring**: Prometheus metrics & Grafana dashboards
- 💾 **Caching**: Redis integration for fast predictions
- 🗄️ **Database**: PostgreSQL for model metadata and results
- 🐳 **Docker**: Containerized deployment with docker-compose
- 🔒 **Security**: API key authentication and rate limiting
- 📝 **Logging**: Structured JSON logging
- ✅ **Testing**: Comprehensive test suite with pytest

## Quick Start

### Prerequisites

- Python 3.9+
- Docker & Docker Compose (optional)
- PostgreSQL 15+ (if not using Docker)
- Redis 7+ (if not using Docker)

### Local Development

1. **Clone the repository**
```bash
git clone https://github.com/yourusername/ml-service.git
cd ml-service
```

2. **Create virtual environment**
```bash
python -m venv venv
source venv/bin/activate  # On Windows: venv\Scripts\activate
```

3. **Install dependencies**
```bash
pip install -r requirements.txt
pip install -r requirements-dev.txt
```

4. **Set up environment variables**
```bash
cp .env.example .env
# Edit .env with your configuration
```

5. **Run the service**
```bash
uvicorn src.ml_service.main:app --reload --host 0.0.0.0 --port 8000
```

### Docker Deployment

1. **Build and start all services**
```bash
docker-compose up -d
```

2. **Check service status**
```bash
docker-compose ps
```

3. **View logs**
```bash
docker-compose logs -f ml-service
```

4. **Stop services**
```bash
docker-compose down
```

## API Documentation

Once the service is running, access:

- **Interactive API docs**: http://localhost:8000/docs
- **Alternative docs**: http://localhost:8000/redoc
- **Health check**: http://localhost:8000/health
- **Metrics**: http://localhost:8000/metrics

### Example Endpoints

```bash
# Health check
curl http://localhost:8000/health

# Make a prediction
curl -X POST http://localhost:8000/api/v1/predict \
  -H "Content-Type: application/json" \
  -H "X-API-Key: your-api-key" \
  -d '{"features": [1.0, 2.0, 3.0, 4.0]}'

# Get model info
curl http://localhost:8000/api/v1/models/current
```

## Project Structure

```
ml-service/
├── src/
│   └── ml_service/
│       ├── __init__.py
│       ├── main.py              # FastAPI application
│       ├── api/                 # API routes
│       ├── models/              # ML model loading/inference
│       ├── db/                  # Database models
│       ├── cache/               # Redis caching
│       ├── config.py            # Configuration
│       └── utils/               # Utilities
├── tests/                       # Test suite
├── models/                      # Trained models
├── data/                        # Data storage
├── monitoring/                  # Monitoring configs
├── scripts/                     # Utility scripts
├── requirements.txt             # Python dependencies
├── requirements-dev.txt         # Dev dependencies
├── Dockerfile                   # Container definition
├── docker-compose.yml           # Multi-service orchestration
└── README.md                    # This file
```

## Configuration

Key configuration options in `.env`:

- `DATABASE_URL`: PostgreSQL connection string
- `REDIS_URL`: Redis connection string
- `MODEL_PATH`: Directory containing ML models
- `API_KEY`: API authentication key
- `LOG_LEVEL`: Logging verbosity (DEBUG, INFO, WARNING, ERROR)

## Testing

Run the test suite:

```bash
# Run all tests
pytest

# Run with coverage
pytest --cov=src/ml_service --cov-report=html

# Run specific test file
pytest tests/test_api.py

# Run with verbose output
pytest -v
```

## Monitoring

Access monitoring tools:

- **Prometheus**: http://localhost:9090
- **Grafana**: http://localhost:3000 (admin/admin)

### Key Metrics

- Request latency (p50, p95, p99)
- Request rate and error rate
- Model inference time
- Cache hit rate
- Database connection pool stats

## Deployment

### Production Checklist

- [ ] Change all default passwords in `.env`
- [ ] Set secure `SECRET_KEY` and `API_KEY`
- [ ] Configure CORS origins
- [ ] Set up SSL/TLS certificates
- [ ] Configure proper logging (e.g., to CloudWatch, ELK)
- [ ] Set up automated backups for PostgreSQL
- [ ] Configure Redis persistence
- [ ] Set resource limits in docker-compose
- [ ] Enable rate limiting
- [ ] Set up monitoring alerts

### Scaling

**Horizontal Scaling:**
```yaml
# In docker-compose.yml
ml-service:
  deploy:
    replicas: 3
```

**Load Balancer:**
Add nginx or traefik for load balancing across replicas.

## Development

### Code Quality

```bash
# Format code
black src/ tests/

# Sort imports
isort src/ tests/

# Lint
flake8 src/ tests/

# Type checking
mypy src/
```

### Pre-commit Hooks

```bash
pre-commit install
pre-commit run --all-files
```

## Troubleshooting

### Common Issues

**Database connection errors:**
```bash
# Check if PostgreSQL is running
docker-compose ps postgres
# Check logs
docker-compose logs postgres
```

**Redis connection errors:**
```bash
# Check if Redis is running
docker-compose ps redis
# Test connection
redis-cli ping
```

**Model loading errors:**
- Ensure models are in the correct directory
- Check model file permissions
- Verify MODEL_PATH in .env

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For issues and questions:
- Create an issue on GitHub
- Email: support@example.com
- Documentation: https://docs.example.com

## Acknowledgments

- FastAPI for the excellent web framework
- scikit-learn, PyTorch, TensorFlow communities
- All contributors and maintainers