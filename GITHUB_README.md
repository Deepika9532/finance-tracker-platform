# Finance Tracker Platform 📊💰

[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Docker-blue)](https://www.docker.com/)
[![Backend](https://img.shields.io/badge/backend-Spring%20Boot-green)](https://spring.io/projects/spring-boot)
[![ML](https://img.shields.io/badge/ml-FastAPI-orange)](https://fastapi.tiangolo.com/)
[![Mobile](https://img.shields.io/badge/mobile-Flutter-blue)](https://flutter.dev/)

A comprehensive, production-ready financial tracking platform built with microservices architecture, featuring AI-powered insights and cross-platform mobile application.

## 🚀 Features

### Core Functionality
- **Expense Tracking** - Categorize and monitor spending habits
- **Budget Management** - Set budgets and receive alerts when limits are approached
- **Savings Goals** - Track progress toward financial objectives
- **Financial Analytics** - AI-powered spending insights and predictions
- **Multi-Currency Support** - Handle transactions in different currencies

### Technical Highlights
- **Microservices Architecture** - Scalable, maintainable service design
- **Machine Learning Integration** - Predictive analytics and anomaly detection
- **Cross-Platform Mobile App** - Native Flutter experience for iOS and Android
- **Real-time Notifications** - Instant alerts for budget breaches and goals
- **Comprehensive Security** - JWT authentication, encrypted data storage

## 🏗️ Architecture Overview

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Mobile App    │    │   Backend API   │    │   ML Service    │
│    (Flutter)    │◄──►│  (Spring Boot)  │◄──►│   (FastAPI)     │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                              │                         │
                              ▼                         ▼
                       ┌─────────────┐         ┌─────────────┐
                       │  PostgreSQL │         │    Redis    │
                       │  (Primary)  │         │  (Cache)    │
                       └─────────────┘         └─────────────┘
```

## 📦 Services Included

### 1. Backend Service (`backend/`)
- **Technology**: Spring Boot (Kotlin)
- **Features**: 
  - RESTful API endpoints
  - JWT authentication
  - Transaction processing
  - Budget management
  - User management

### 2. Machine Learning Service (`ml-service/`)
- **Technology**: FastAPI (Python)
- **Features**:
  - Spending prediction models
  - Anomaly detection
  - Budget optimization
  - Category classification
  - Savings forecasting

### 3. Mobile Application (`mobile-app/`)
- **Technology**: Flutter (Dart)
- **Features**:
  - Cross-platform UI (iOS/Android)
  - Offline capability
  - Biometric authentication
  - Real-time sync
  - Push notifications

## 🛠️ Getting Started

### Prerequisites
- **JDK 17+**
- **Docker & Docker Compose**
- **Flutter SDK 3.8+**
- **Python 3.9+**

### Quick Start

1. **Clone the Repository**
```bash
git clone https://github.com/your-username/Finance-Tracker_Platform.git
cd Finance-Tracker_Platform
```

2. **Configure Environment**
```bash
# Copy environment template
cp .env.example .env

# Edit .env with your configuration
# See SECURE_PASSWORDS.md for generated passwords
```

3. **Start the Platform**
```bash
# Start core services
docker-compose up -d

# Or start with monitoring tools
docker-compose --profile monitoring up -d
```

4. **Access Services**
- **Frontend**: http://localhost:5173
- **Backend API**: http://localhost:8080
- **ML Service**: http://localhost:8000
- **Grafana**: http://localhost:3000 (admin/admin)
- **pgAdmin**: http://localhost:5050

### Development Setup

```bash
# Backend development
cd backend
./gradlew bootRun

# ML service development  
cd ml-service
pip install -r requirements.txt
uvicorn src.api.main:app --reload

# Mobile app development
cd mobile-app
flutter pub get
flutter run
```

## 📁 Project Structure

```
Finance-Tracker_Platform/
├── backend/              # Spring Boot backend service
│   ├── src/
│   ├── build.gradle.kts
│   └── docker/
├── ml-service/           # FastAPI machine learning service
│   ├── src/
│   ├── requirements.txt
│   └── Dockerfile
├── mobile-app/           # Flutter mobile application
│   ├── lib/
│   ├── pubspec.yaml
│   └── test/
├── docker-compose.yml    # Multi-service orchestration
├── .env.example         # Environment template
├── .gitignore           # Git ignore rules
├── README.md            # This file
└── docs/                # Documentation
```

## 🔧 Configuration

### Environment Files
- `.env.dev` - Development configuration
- `.env.staging` - Staging environment
- `.env.production` - Production configuration
- `.env.example` - Template (safe to commit)

### Security
See `SECURE_PASSWORDS.md` for:
- Database passwords
- Admin panel credentials
- API keys and secrets
- Password rotation guidelines

## 📊 Monitoring & Tools

### Built-in Tools
- **Grafana** - Dashboard and visualization
- **Prometheus** - Metrics collection
- **pgAdmin** - PostgreSQL administration
- **Adminer** - Database management
- **Swagger** - API documentation

### Health Checks
```bash
# Check service status
docker-compose ps

# View logs
docker-compose logs -f [service]

# Health endpoints
curl http://localhost:8080/actuator/health
curl http://localhost:8000/health
```

## 🚀 Deployment

### Production Deployment
```bash
# Use production configuration
cp .env.production .env

# Start with production profile
docker-compose --profile production up -d
```

### Kubernetes Deployment
```bash
# Apply Kubernetes manifests
kubectl apply -f kubernetes/
```

## 🧪 Testing

### Run Tests
```bash
# Backend tests
cd backend && ./gradlew test

# ML service tests
cd ml-service && pytest

# Mobile app tests
cd mobile-app && flutter test
```

### Integration Testing
```bash
# Run integration verification
./scripts/verify-integration.sh
```

## 🤝 Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

### Development Guidelines
- Follow existing code style
- Write tests for new features
- Update documentation
- Use conventional commit messages

## 📚 Documentation

- **Architecture**: `docs/ARCHITECTURE.md`
- **API Reference**: Swagger UI at `/swagger-ui.html`
- **Deployment Guide**: `DEPLOYMENT_SUMMARY.md`
- **Docker Reference**: `DOCKER_COMPOSE_REFERENCE.md`
- **Security Guide**: `SECURE_PASSWORDS.md`

## 🛡️ Security

- **Authentication**: JWT tokens with refresh mechanism
- **Authorization**: Role-based access control
- **Data Encryption**: AES-256 for sensitive data
- **Input Validation**: Comprehensive validation and sanitization
- **Rate Limiting**: API request throttling
- **Audit Logging**: Comprehensive activity tracking

## 🆘 Support

- **Issues**: [GitHub Issues](https://github.com/your-username/Finance-Tracker_Platform/issues)
- **Documentation**: See `docs/` directory
- **Community**: Join our discussion forum

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- Thanks to all contributors who helped build this platform
- Inspired by modern personal finance management needs
- Built with amazing open-source technologies

---

<p align="center">
  Made with ❤️ for financial freedom
</p>