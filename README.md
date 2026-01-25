# 🏦 Finance Tracker Platform

A comprehensive personal finance management platform combining a robust backend API, advanced machine learning services, and cross-platform mobile applications.

## 🚀 Overview

This platform integrates three core components into a unified financial ecosystem:

- **Backend Service**: Spring Boot + Kotlin REST API with PostgreSQL and Redis
- **ML Service**: FastAPI Python service for predictive analytics and machine learning
- **Mobile App**: Flutter cross-platform application for iOS and Android

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    Finance Tracker Platform                 │
├─────────────────────────────────────────────────────────────┤
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐ │
│  │   Mobile    │  │  Frontend   │  │   Nginx Proxy       │ │
│  │   App       │  │   (React)   │  │   (Load Balancer)   │ │
│  └──────┬──────┘  └──────┬──────┘  └──────────┬──────────┘ │
│         │                │                      │            │
│         └────────────────┼──────────────────────┘            │
│                          │                                   │
│                   ┌──────▼──────┐                            │
│                   │   Backend   │                            │
│                   │  (Spring)   │                            │
│                   └──────┬──────┘                            │
│                          │                                   │
│            ┌─────────────┼─────────────┐                    │
│            │             │             │                    │
│      ┌─────▼─────┐ ┌─────▼─────┐ ┌─────▼─────┐            │
│      │ PostgreSQL│ │   Redis   │ │ ML Service│            │
│      │ Database  │ │  Cache    │ │ (FastAPI) │            │
│      └───────────┘ └───────────┘ └───────────┘            │
└─────────────────────────────────────────────────────────────┘
```

## 📦 Components

### 1. Backend Service (`/backend`)
- **Technology**: Spring Boot 3.2 + Kotlin 1.9
- **Features**: 
  - User authentication and authorization (JWT)
  - Transaction management
  - Budget tracking
  - Analytics and reporting
  - Real-time notifications (WebSocket)
  - Data import/export (CSV/Excel)

### 2. ML Service (`/ml-service`)
- **Technology**: FastAPI + Python 3.9+
- **Features**:
  - Spending prediction models
  - Anomaly detection
  - Financial trend analysis
  - Model training and evaluation
  - Batch processing capabilities

### 3. Mobile App (`/mobile-app`)
- **Technology**: Flutter 3.8+
- **Features**:
  - Cross-platform (iOS/Android)
  - Offline capabilities
  - Real-time sync
  - Biometric authentication
  - Push notifications

## 🛠️ Quick Start

### Prerequisites
- Docker & Docker Compose
- JDK 17+ (for development)
- Flutter SDK 3.8+ (for mobile development)
- Python 3.9+ (for ML service development)

### Installation

1. **Clone the repository**
```bash
git clone https://github.com/Deepika9532/finance-tracker-platform.git
cd finance-tracker-platform
```

2. **Configure environment**
```bash
cp .env.example .env
# Edit .env with your configuration
```

3. **Start the platform**
```bash
# Start all core services
docker-compose up -d

# Start with optional services (monitoring, tools)
docker-compose --profile monitoring --profile tools up -d
```

4. **Access services**
- **Backend API**: http://localhost:8080
- **Frontend**: http://localhost:5173
- **ML Service**: http://localhost:8000
- **Swagger Docs**: http://localhost:8083
- **Grafana**: http://localhost:3000 (admin/admin)
- **pgAdmin**: http://localhost:5050

## 📚 Documentation

### Core Documentation
- [Platform Architecture](./docs/ARCHITECTURE.md)
- [API Documentation](./docs/API.md)
- [Deployment Guide](./docs/DEPLOYMENT.md)
- [Development Setup](./docs/SETUP.md)

### Component-Specific Docs
- **Backend**: See `/backend/docs/`
- **ML Service**: See `/ml-service/docs/`
- **Mobile App**: See `/mobile-app/docs/`

## 🔧 Development Workflow

### Backend Development
```bash
cd backend
./gradlew bootRun
```

### ML Service Development
```bash
cd ml-service
pip install -r requirements.txt
uvicorn src.api.main:app --reload
```

### Mobile App Development
```bash
cd mobile-app
flutter pub get
flutter run
```

### Running Tests
```bash
# Backend tests
cd backend && ./gradlew test

# ML Service tests
cd ml-service && pytest

# Mobile App tests
cd mobile-app && flutter test
```

## 🎯 Service Ports

| Service | Port | Description |
|---------|------|-------------|
| Backend API | 8080 | Main REST API |
| Frontend | 5173 | React/Vite application |
| ML Service | 8000 | Machine learning API |
| Mobile Dev | 8081 | Flutter development server |
| PostgreSQL | 5432 | Database |
| Redis | 6379 | Cache |
| Nginx | 80/443 | Reverse proxy |
| Prometheus | 9090 | Metrics collection |
| Grafana | 3000 | Dashboard visualization |
| pgAdmin | 5050 | Database management |
| Swagger UI | 8083 | API documentation |

## 🔐 Security

### Authentication
- JWT tokens for API authentication
- Refresh token mechanism
- Role-based access control (RBAC)
- API key authentication for ML service

### Best Practices
- All secrets stored in environment variables
- HTTPS enforced in production
- Rate limiting on all APIs
- Input validation and sanitization
- Regular security audits

## 📊 Monitoring & Observability

### Included Tools
- **Prometheus**: Metrics collection
- **Grafana**: Dashboard and visualization
- **Health Checks**: Service status monitoring
- **Logs**: Centralized logging with structured format
- **Tracing**: Distributed tracing (Jaeger)

### Key Metrics
- API response times
- Database performance
- Cache hit rates
- ML model inference times
- Error rates and exceptions

## 🚀 Deployment

### Production Deployment
```bash
# Production profile with SSL
docker-compose --profile production up -d

# Scale services
docker-compose up -d --scale backend=3 --scale ml-service=2
```

### Kubernetes Deployment
See `/kubernetes/` directory for Helm charts and manifests.

### Cloud Providers
- AWS deployment scripts in `/deployment/aws/`
- Azure deployment in `/deployment/azure/`
- Google Cloud deployment in `/deployment/gcp/`

## 🤝 Contributing

### Branch Strategy
- `main`: Production-ready code
- `develop`: Development branch
- `feature/*`: Feature branches
- `hotfix/*`: Emergency fixes

### Code Standards
- **Backend**: Kotlin coding conventions, detekt linting
- **ML Service**: Python black formatting, flake8 linting
- **Mobile**: Flutter linting, effective Dart guidelines

### Pull Request Process
1. Create feature branch from `develop`
2. Write tests for new functionality
3. Update documentation
4. Pass all CI checks
5. Request review from team members

## 📞 Support

### Community
- GitHub Issues: Report bugs and request features
- Discussions: Ask questions and share ideas
- Slack: Join our developer community

### Enterprise Support
- SLA guaranteed response times
- Dedicated support engineer
- Custom development services
- Training and consulting

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- Spring Boot team for the excellent framework
- FastAPI community for rapid API development
- Flutter team for cross-platform mobile development
- All contributors who helped build this platform

---

<p align="center">
  Made with ❤️ for financial freedom
</p>"# Finance-Tracker-Platform" 
"# finance-tracker" 
"# finance-tracker-platform" 
"# finance-tracker-platform" 
#   F i n a n c e - T r a c k e r - P l a t f o r m  
 #   f i n a n c e - t r a c k e r  
 "# Finance-Tracker-Platform" 
