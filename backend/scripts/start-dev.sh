#!/bin/bash

# Finance Tracker Development Startup Script (Kotlin/Spring Boot + React)
# This script starts both backend and frontend development servers

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Print colored output
print_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Function to check if a command exists
command_exists() {
    command -v "$1" >/dev/null 2>&1
}

# Function to check if a port is in use
port_in_use() {
    lsof -i :"$1" >/dev/null 2>&1
}

# Function to check if PostgreSQL is running
check_postgres() {
    if command_exists psql; then
        if pg_isready >/dev/null 2>&1; then
            return 0
        fi
    fi
    return 1
}

# Banner
echo ""
echo "╔═══════════════════════════════════════╗"
echo "║   Finance Tracker Development Setup   ║"
echo "║     Kotlin/Spring Boot + React        ║"
echo "╚═══════════════════════════════════════╝"
echo ""

# Check prerequisites
print_info "Checking prerequisites..."

# Check Java/JDK
if ! command_exists java; then
    print_error "Java is not installed. Please install JDK 17 or higher."
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    print_error "Java version must be 17 or higher. Current version: $(java -version 2>&1 | head -n 1)"
    exit 1
fi

print_success "Java $(java -version 2>&1 | head -n 1 | cut -d'"' -f2) is installed"

# Check Gradle
if ! command_exists gradle && [ ! -f "gradlew" ]; then
    print_error "Gradle is not installed and gradlew wrapper not found."
    print_info "Please install Gradle or run: gradle wrapper"
    exit 1
fi

if [ -f "gradlew" ]; then
    print_success "Gradle wrapper found"
    GRADLE_CMD="./gradlew"
else
    print_success "Gradle $(gradle -v | head -n 1) is installed"
    GRADLE_CMD="gradle"
fi

# Check Node.js for frontend
if ! command_exists node; then
    print_error "Node.js is not installed. Please install Node.js v18 or higher."
    exit 1
fi

NODE_VERSION=$(node -v | cut -d'v' -f2 | cut -d'.' -f1)
if [ "$NODE_VERSION" -lt 18 ]; then
    print_error "Node.js version must be 18 or higher. Current version: $(node -v)"
    exit 1
fi

print_success "Node.js $(node -v) and npm $(npm -v) are installed"

# Check PostgreSQL
if ! check_postgres; then
    print_warning "PostgreSQL is not running or not installed."
    print_info "Please start PostgreSQL or install it from: https://www.postgresql.org/"
    read -p "Do you want to continue anyway? (y/N) " -n 1 -r
    echo
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        exit 1
    fi
else
    print_success "PostgreSQL is running"
fi

# Check if ports are available
print_info "Checking if ports are available..."

if port_in_use 8080; then
    print_warning "Port 8080 (backend) is already in use"
    read -p "Do you want to kill the process and continue? (y/N) " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        lsof -ti:8080 | xargs kill -9 2>/dev/null || true
        print_success "Killed process on port 8080"
    else
        exit 1
    fi
fi

if port_in_use 5173; then
    print_warning "Port 5173 (frontend) is already in use"
    read -p "Do you want to kill the process and continue? (y/N) " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        lsof -ti:5173 | xargs kill -9 2>/dev/null || true
        print_success "Killed process on port 5173"
    else
        exit 1
    fi
fi

# Navigate to project root
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
PROJECT_ROOT="$( cd "$SCRIPT_DIR/.." && pwd )"
cd "$PROJECT_ROOT"

print_info "Project root: $PROJECT_ROOT"

# Setup Backend
print_info "Setting up Kotlin/Spring Boot backend..."

if [ ! -d "backend" ]; then
    print_error "Backend directory not found!"
    exit 1
fi

cd backend

# Check if application.properties or application.yml exists
if [ ! -f "src/main/resources/application.properties" ] && [ ! -f "src/main/resources/application.yml" ]; then
    print_warning "Application configuration not found"
    if [ -f "src/main/resources/application.properties.example" ]; then
        print_info "Copying application.properties.example"
        cp src/main/resources/application.properties.example src/main/resources/application.properties
        print_warning "Please update application.properties with your configuration"
    elif [ -f "src/main/resources/application.yml.example" ]; then
        print_info "Copying application.yml.example"
        cp src/main/resources/application.yml.example src/main/resources/application.yml
        print_warning "Please update application.yml with your configuration"
    fi
fi

# Build backend
print_info "Building backend..."
$GRADLE_CMD clean build -x test
print_success "Backend built successfully"

cd "$PROJECT_ROOT"

# Setup Frontend
print_info "Setting up React frontend..."

if [ ! -d "frontend" ]; then
    print_error "Frontend directory not found!"
    exit 1
fi

cd frontend

# Check if .env exists
if [ ! -f ".env" ]; then
    print_warning "Frontend .env file not found"
    if [ -f ".env.example" ]; then
        print_info "Copying .env.example to .env"
        cp .env.example .env
        print_warning "Please update frontend/.env with your configuration"
    fi
fi

# Install frontend dependencies if needed
if [ ! -d "node_modules" ]; then
    print_info "Installing frontend dependencies..."
    npm install
    print_success "Frontend dependencies installed"
else
    print_info "Frontend dependencies already installed"
fi

cd "$PROJECT_ROOT"

# Create log directory
LOG_DIR="$PROJECT_ROOT/logs"
mkdir -p "$LOG_DIR"

print_success "Setup completed!"
echo ""
print_info "Starting development servers..."
echo ""

# Start backend in background
print_info "Starting Spring Boot backend on http://localhost:8080..."
cd "$PROJECT_ROOT/backend"
$GRADLE_CMD bootRun > "$LOG_DIR/backend.log" 2>&1 &
BACKEND_PID=$!
echo $BACKEND_PID > "$LOG_DIR/backend.pid"

# Wait for backend to start
print_info "Waiting for backend to start..."
RETRY_COUNT=0
MAX_RETRIES=30

while [ $RETRY_COUNT -lt $MAX_RETRIES ]; do
    if curl -s http://localhost:8080/actuator/health > /dev/null 2>&1; then
        print_success "Backend server started (PID: $BACKEND_PID)"
        break
    fi

    if ! kill -0 $BACKEND_PID 2>/dev/null; then
        print_error "Backend failed to start. Check logs at $LOG_DIR/backend.log"
        exit 1
    fi

    sleep 2
    RETRY_COUNT=$((RETRY_COUNT + 1))
    echo -n "."
done

echo ""

if [ $RETRY_COUNT -eq $MAX_RETRIES ]; then
    print_warning "Backend startup took longer than expected, but continuing..."
fi

# Start frontend in background
print_info "Starting React frontend on http://localhost:5173..."
cd "$PROJECT_ROOT/frontend"
npm run dev > "$LOG_DIR/frontend.log" 2>&1 &
FRONTEND_PID=$!
echo $FRONTEND_PID > "$LOG_DIR/frontend.pid"

# Wait a moment for frontend to start
sleep 5

# Check if frontend started successfully
if ! kill -0 $FRONTEND_PID 2>/dev/null; then
    print_error "Frontend failed to start. Check logs at $LOG_DIR/frontend.log"
    kill $BACKEND_PID 2>/dev/null
    exit 1
fi

print_success "Frontend server started (PID: $FRONTEND_PID)"

echo ""
echo "╔═══════════════════════════════════════════════════╗"
echo "║           🚀 Development Servers Running          ║"
echo "╠═══════════════════════════════════════════════════╣"
echo "║                                                   ║"
echo "║  Backend:  http://localhost:8080                  ║"
echo "║  Frontend: http://localhost:5173                  ║"
echo "║  Swagger:  http://localhost:8080/swagger-ui.html  ║"
echo "║  Actuator: http://localhost:8080/actuator         ║"
echo "║                                                   ║"
echo "║  Logs:     $LOG_DIR/                              ║"
echo "║                                                   ║"
echo "╚═══════════════════════════════════════════════════╝"
echo ""

print_info "Press Ctrl+C to stop both servers"
echo ""

# Function to cleanup on exit
cleanup() {
    echo ""
    print_info "Stopping development servers..."

    if [ -f "$LOG_DIR/backend.pid" ]; then
        BACKEND_PID=$(cat "$LOG_DIR/backend.pid")
        kill $BACKEND_PID 2>/dev/null || true
        # Kill gradle daemon as well
        $GRADLE_CMD --stop 2>/dev/null || true
        rm "$LOG_DIR/backend.pid"
        print_success "Backend server stopped"
    fi
    
    if [ -f "$LOG_DIR/frontend.pid" ]; then
        FRONTEND_PID=$(cat "$LOG_DIR/frontend.pid")
        kill $FRONTEND_PID 2>/dev/null || true
        rm "$LOG_DIR/frontend.pid"
        print_success "Frontend server stopped"
    fi
    
    echo ""
    print_success "Development servers stopped successfully"
    exit 0
}

# Trap Ctrl+C and call cleanup
trap cleanup INT TERM

# Keep script running and tail logs
print_info "Tailing logs (Ctrl+C to stop)..."
echo ""
tail -f "$LOG_DIR/backend.log" "$LOG_DIR/frontend.log" 2>/dev/null || wait