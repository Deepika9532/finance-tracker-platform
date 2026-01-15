# Finance Tracker Platform - Running the Application

Welcome to the Finance Tracker Platform! This guide will help you run the application and see it in action.

## 🏗️ Current Infrastructure Status

Your database infrastructure is already running:

- **PostgreSQL Database**: Available and healthy on port 5432
- **Redis Cache**: Available and healthy on port 6379

## 🚀 Quick Start Options

### Option 1: Web Interface (Recommended)

The platform includes a web interface that you can access once all services are running:

1. **Backend API**: Will be available at `http://localhost:8080`
2. **Frontend Web App**: Will be available at `http://localhost:5173`
3. **ML Service**: Will be available at `http://localhost:8000`
4. **Monitoring**: Grafana at `http://localhost:3000`

### Option 2: Docker Compose (Currently Building)

The Docker Compose setup is currently building the services. You can check status with:

```bash
# Check running containers
docker-compose ps

# View service logs
docker-compose logs backend
docker-compose logs ml-service
```

## 📋 Complete Setup Instructions

### Prerequisites
- **Java 17+** (for Spring Boot backend)
- **Docker Desktop** (already running with PostgreSQL and Redis)
- **Python 3.9+** (for ML service)
- **Flutter SDK** (for mobile app)
- **Node.js/npm** (for frontend)

### Step-by-Step Setup

#### 1. Environment Configuration
```bash
# Copy environment template
cp .env.example .env

# Edit .env with your preferences (optional for basic usage)
```

#### 2. Database Services (Already Running!)
```bash
# These are already running in your system:
# PostgreSQL: Available on port 5432
# Redis: Available on port 6379
```

#### 3. Running Individual Services

##### Backend Service (Spring Boot)
If the Docker build completes successfully:
```bash
# Check if backend is running
docker-compose ps
```

If Docker build fails, you can run locally:
```bash
cd backend
# If you have Java 17+ and Gradle installed
./gradlew bootRun
```

##### ML Service (FastAPI)
```bash
# In a new terminal
cd ml-service
pip install -r requirements.txt
uvicorn src.api.main:app --reload
```

##### Frontend (React/Vite)
```bash
# In a new terminal
cd frontend  # or wherever frontend is located
npm install
npm run dev
```

## 🌐 Accessing the Application

Once all services are running, you can access:

- **Web Application**: http://localhost:5173
- **Backend API**: http://localhost:8080/api/v1/
- **API Documentation**: http://localhost:8080/swagger-ui.html
- **ML Service API**: http://localhost:8000/docs
- **Monitoring Dashboard**: http://localhost:3000 (Grafana)

## 🛠️ Troubleshooting

### If Docker Builds Fail
The Docker builds may fail due to annotation processing issues in the Kotlin code. This is common with MapStruct and kapt. Alternative approaches:

1. **Run services individually** using the native runtimes
2. **Fix annotation processing** by updating the build configuration
3. **Use pre-built JARs** if available

### Current Running Services
You currently have these services running:
- PostgreSQL (Database)
- Redis (Cache)

### Checking Service Status
```bash
# Check Docker services
docker ps

# Check application logs
docker-compose logs
```

## 📱 Features You'll See

### Finance Tracker Features:
- **Dashboard**: Financial overview with charts and analytics
- **Transactions**: Add, edit, categorize expenses and income
- **Budgets**: Set and track spending limits
- **Goals**: Savings goals tracking
- **Reports**: Financial insights and trends
- **ML Insights**: Predictive analytics and spending recommendations

### Technical Features:
- **JWT Authentication**: Secure login and session management
- **Real-time Updates**: Live data synchronization
- **Responsive Design**: Works on desktop and mobile
- **Offline Capability**: Some features work offline
- **Data Visualization**: Charts and graphs for financial insights

## 🚀 Ready to Use!

Your database infrastructure is ready! The PostgreSQL database and Redis cache are running and available. 

To see the application:
1. Wait for the Docker builds to complete (this may take a few minutes)
2. Or run services individually using the native runtimes
3. Access the web interface once available

## 🆘 Getting Help

If you encounter issues:
1. Check `docker-compose ps` to see running services
2. View logs with `docker-compose logs [service-name]`
3. Ensure all prerequisites are installed
4. Check firewall settings if accessing from external devices

---

**Enjoy your Finance Tracker Platform!** 🎉

The platform is designed to help you manage finances effectively with AI-powered insights and a beautiful, responsive interface.