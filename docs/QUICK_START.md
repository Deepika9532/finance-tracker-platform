# Finance Tracker Platform - Quick Start Guide

## 🚀 Getting Started in 5 Minutes

This guide will help you get the entire platform running quickly for development and testing.

## 📋 Prerequisites

Before you begin, ensure you have:

- **Docker** (v20.10+) and **Docker Compose** (v2.0+)
- **Git** for version control
- **8GB RAM** minimum (16GB recommended)
- **20GB free disk space**

## ⚡ Quick Installation

### 1. Clone and Setup (1 minute)

```bash
# Clone the repository
git clone https://github.com/yourusername/finance-tracker-platform.git
cd finance-tracker-platform

# Copy environment configuration
cp .env.example .env
```

### 2. Start Core Services (2 minutes)

```bash
# Start the main platform services
docker-compose up -d postgres redis backend ml-service

# Wait for services to initialize
docker-compose ps
```

Expected output when ready:
```
NAME                        STATUS         PORTS
finance-tracker-postgres    healthy        0.0.0.0:5432->5432/tcp
finance-tracker-redis       healthy        0.0.0.0:6379->6379/tcp
finance-tracker-backend     healthy        0.0.0.0:8080->8080/tcp
finance-tracker-ml-service  healthy        0.0.0.0:8000->8000/tcp
```

### 3. Access the Platform (30 seconds)

Open your browser and visit:

- **Backend API**: http://localhost:8080
- **API Documentation**: http://localhost:8080/swagger-ui.html
- **ML Service**: http://localhost:8000/docs
- **Health Check**: http://localhost:8080/actuator/health

### 4. Test the Integration (1 minute)

```bash
# Test backend health
curl http://localhost:8080/actuator/health

# Test ML service health
curl http://localhost:8000/health

# Test database connection
docker-compose exec postgres pg_isready -U postgres
```

## 🛠️ Development Setup

### Backend Development

```bash
cd backend

# Start backend in development mode
./gradlew bootRun

# Or with Docker (hot reload)
docker-compose up backend-dev
```

### ML Service Development

```bash
cd ml-service

# Install dependencies
pip install -r requirements.txt

# Start development server
uvicorn src.api.main:app --reload --host 0.0.0.0 --port 8000
```

### Mobile App Development

```bash
cd mobile-app

# Get dependencies
flutter pub get

# Run on emulator/device
flutter run

# Run with specific target
flutter run -d chrome  # Web
flutter run -d iphone  # iOS Simulator
```

## 🎯 Common Development Tasks

### Adding New Features

1. **Create feature branch**:
   ```bash
   git checkout -b feature/new-financial-feature
   ```

2. **Update services**:
   - Modify backend in `/backend/src/main/kotlin/`
   - Update ML models in `/ml-service/src/models/`
   - Adjust mobile UI in `/mobile-app/lib/`

3. **Test integration**:
   ```bash
   docker-compose up -d
   # Run integration tests
   ```

### Database Changes

1. **Create migration**:
   ```bash
   cd backend
   # Create new changelog in db/changelog/changes/
   ```

2. **Apply migration**:
   ```bash
   docker-compose up -d postgres
   # Migration runs automatically on backend startup
   ```

### ML Model Updates

1. **Train new model**:
   ```bash
   cd ml-service
   python scripts/train_model.py
   ```

2. **Deploy model**:
   ```bash
   python scripts/deploy_model.py
   ```

## 🔍 Troubleshooting

### Common Issues

**Services won't start:**
```bash
# Check logs
docker-compose logs backend
docker-compose logs ml-service

# Restart problematic service
docker-compose restart backend
```

**Database connection failed:**
```bash
# Check if PostgreSQL is running
docker-compose ps postgres

# Reset database
docker-compose down -v
docker-compose up -d postgres
```

**Port conflicts:**
```bash
# Check which ports are in use
netstat -an | grep -E ":(8080|8000|5432|6379)"

# Change ports in .env file
```

**Insufficient memory:**
```bash
# Reduce service scale
docker-compose up -d --scale backend=1 --scale ml-service=1

# Increase Docker memory allocation in Docker Desktop settings
```

### Health Check Commands

```bash
# Check all services
docker-compose ps

# Check specific service logs
docker-compose logs backend --tail 50

# Execute commands inside containers
docker-compose exec backend bash
docker-compose exec postgres psql -U postgres
```

## 📊 Monitoring Your Setup

### View Service Status
```bash
# Watch services in real-time
watch docker-compose ps

# View resource usage
docker stats
```

### Access Monitoring Tools
```bash
# Prometheus metrics
open http://localhost:9090

# Grafana dashboards
open http://localhost:3000
# Username: admin, Password: admin

# Database management
open http://localhost:5050  # pgAdmin
```

## 🧪 Testing the Platform

### Run Automated Tests

```bash
# Backend tests
cd backend && ./gradlew test

# ML service tests
cd ml-service && pytest

# Mobile app tests
cd mobile-app && flutter test

# Integration tests
docker-compose -f docker-compose.test.yml up --abort-on-container-exit
```

### Manual Testing

1. **Register a new user**:
   ```bash
   curl -X POST http://localhost:8080/api/auth/register \
     -H "Content-Type: application/json" \
     -d '{"email":"test@example.com","password":"password123"}'
   ```

2. **Create a transaction**:
   ```bash
   curl -X POST http://localhost:8080/api/transactions \
     -H "Authorization: Bearer YOUR_TOKEN" \
     -H "Content-Type: application/json" \
     -d '{"amount": 100.50, "description": "Groceries", "categoryId": 1}'
   ```

3. **Get predictions**:
   ```bash
   curl -X POST http://localhost:8000/api/v1/predict/spending \
     -H "Content-Type: application/json" \
     -d '{"userId": 1, "months": 3}'
   ```

## 🚀 Next Steps

Once you have the platform running:

1. **Explore the APIs**: Visit the Swagger documentation
2. **Review the code**: Check the `/docs/` directory
3. **Customize settings**: Modify the `.env` file
4. **Add your features**: Start developing new functionality
5. **Join the community**: Contribute to the project

## 🆘 Need Help?

- **Documentation**: Check `/docs/` directory
- **Issues**: Open GitHub issues for bugs
- **Discussions**: Join community discussions
- **Support**: Contact enterprise support for production help

---

**Happy coding! 🎉**