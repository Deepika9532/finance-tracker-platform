#!/bin/bash

# Finance Tracker Test Runner Script
# This script runs tests for both backend and frontend with various options

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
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

print_header() {
    echo -e "${CYAN}$1${NC}"
}

# Default options
RUN_BACKEND=true
RUN_FRONTEND=true
RUN_E2E=false
COVERAGE=false
WATCH=false
VERBOSE=false

# Parse command line arguments
while [[ $# -gt 0 ]]; do
    case $1 in
        --backend-only)
            RUN_BACKEND=true
            RUN_FRONTEND=false
            shift
            ;;
        --frontend-only)
            RUN_BACKEND=false
            RUN_FRONTEND=true
            shift
            ;;
        --e2e)
            RUN_E2E=true
            shift
            ;;
        --coverage)
            COVERAGE=true
            shift
            ;;
        --watch)
            WATCH=true
            shift
            ;;
        --verbose)
            VERBOSE=true
            shift
            ;;
        --help)
            echo "Usage: ./run-tests.sh [OPTIONS]"
            echo ""
            echo "Options:"
            echo "  --backend-only    Run only backend tests"
            echo "  --frontend-only   Run only frontend tests"
            echo "  --e2e             Run end-to-end tests"
            echo "  --coverage        Generate coverage reports"
            echo "  --watch           Run tests in watch mode"
            echo "  --verbose         Show verbose output"
            echo "  --help            Show this help message"
            echo ""
            echo "Examples:"
            echo "  ./run-tests.sh                    # Run all unit tests"
            echo "  ./run-tests.sh --coverage         # Run tests with coverage"
            echo "  ./run-tests.sh --backend-only     # Run only backend tests"
            echo "  ./run-tests.sh --e2e              # Run E2E tests"
            echo "  ./run-tests.sh --watch            # Run tests in watch mode"
            exit 0
            ;;
        *)
            print_error "Unknown option: $1"
            echo "Use --help to see available options"
            exit 1
            ;;
    esac
done

# Navigate to project root
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
PROJECT_ROOT="$( cd "$SCRIPT_DIR/.." && pwd )"
cd "$PROJECT_ROOT"

# Test results
BACKEND_PASSED=false
FRONTEND_PASSED=false
E2E_PASSED=false
EXIT_CODE=0

# Banner
echo ""
echo "╔═══════════════════════════════════════╗"
echo "║      Finance Tracker Test Suite       ║"
echo "╚═══════════════════════════════════════╝"
echo ""

# Display test configuration
print_info "Test Configuration:"
echo "  Backend Tests:  $([ "$RUN_BACKEND" = true ] && echo "✓" || echo "✗")"
echo "  Frontend Tests: $([ "$RUN_FRONTEND" = true ] && echo "✓" || echo "✗")"
echo "  E2E Tests:      $([ "$RUN_E2E" = true ] && echo "✓" || echo "✗")"
echo "  Coverage:       $([ "$COVERAGE" = true ] && echo "✓" || echo "✗")"
echo "  Watch Mode:     $([ "$WATCH" = true ] && echo "✓" || echo "✗")"
echo ""

# Function to run backend tests
run_backend_tests() {
    print_header "═══════════════════════════════════════"
    print_header "Running Backend Tests"
    print_header "═══════════════════════════════════════"
    echo ""
    
    if [ ! -d "backend" ]; then
        print_error "Backend directory not found!"
        return 1
    fi
    
    cd "$PROJECT_ROOT/backend"
    
    # Check if node_modules exists
    if [ ! -d "node_modules" ]; then
        print_warning "Backend dependencies not installed. Installing..."
        npm install
    fi
    
    # Build test command
    TEST_CMD="npm test"
    
    if [ "$COVERAGE" = true ]; then
        TEST_CMD="npm run test:coverage"
    elif [ "$WATCH" = true ]; then
        TEST_CMD="npm run test:watch"
    fi
    
    if [ "$VERBOSE" = true ]; then
        TEST_CMD="$TEST_CMD -- --verbose"
    fi
    
    print_info "Running: $TEST_CMD"
    echo ""
    
    # Run tests
    if eval "$TEST_CMD"; then
        echo ""
        print_success "Backend tests passed ✓"
        BACKEND_PASSED=true
        
        if [ "$COVERAGE" = true ]; then
            print_info "Coverage report: backend/coverage/index.html"
        fi
        return 0
    else
        echo ""
        print_error "Backend tests failed ✗"
        return 1
    fi
}

# Function to run frontend tests
run_frontend_tests() {
    print_header "═══════════════════════════════════════"
    print_header "Running Frontend Tests"
    print_header "═══════════════════════════════════════"
    echo ""
    
    if [ ! -d "frontend" ]; then
        print_error "Frontend directory not found!"
        return 1
    fi
    
    cd "$PROJECT_ROOT/frontend"
    
    # Check if node_modules exists
    if [ ! -d "node_modules" ]; then
        print_warning "Frontend dependencies not installed. Installing..."
        npm install
    fi
    
    # Build test command
    TEST_CMD="npm test"
    
    if [ "$COVERAGE" = true ]; then
        TEST_CMD="npm run test:coverage"
    elif [ "$WATCH" = true ]; then
        TEST_CMD="npm run test:watch"
    fi
    
    if [ "$VERBOSE" = true ]; then
        TEST_CMD="$TEST_CMD -- --verbose"
    fi
    
    print_info "Running: $TEST_CMD"
    echo ""
    
    # Run tests
    if eval "$TEST_CMD"; then
        echo ""
        print_success "Frontend tests passed ✓"
        FRONTEND_PASSED=true
        
        if [ "$COVERAGE" = true ]; then
            print_info "Coverage report: frontend/coverage/index.html"
        fi
        return 0
    else
        echo ""
        print_error "Frontend tests failed ✗"
        return 1
    fi
}

# Function to run E2E tests
run_e2e_tests() {
    print_header "═══════════════════════════════════════"
    print_header "Running End-to-End Tests"
    print_header "═══════════════════════════════════════"
    echo ""
    
    if [ ! -d "e2e" ] && [ ! -d "tests/e2e" ]; then
        print_warning "E2E tests directory not found. Skipping E2E tests."
        return 0
    fi
    
    # Check if servers are running
    if ! curl -s http://localhost:3000/api/health > /dev/null 2>&1; then
        print_warning "Backend server is not running on port 3000"
        print_info "Starting backend server..."
        cd "$PROJECT_ROOT/backend"
        npm run dev > /tmp/backend-e2e.log 2>&1 &
        BACKEND_PID=$!
        sleep 5
    fi
    
    if ! curl -s http://localhost:5173 > /dev/null 2>&1; then
        print_warning "Frontend server is not running on port 5173"
        print_info "Starting frontend server..."
        cd "$PROJECT_ROOT/frontend"
        npm run dev > /tmp/frontend-e2e.log 2>&1 &
        FRONTEND_PID=$!
        sleep 5
    fi
    
    # Run E2E tests
    cd "$PROJECT_ROOT"
    
    if [ -d "e2e" ]; then
        cd e2e
    else
        cd tests/e2e
    fi
    
    print_info "Running E2E tests with Playwright..."
    
    if npx playwright test; then
        echo ""
        print_success "E2E tests passed ✓"
        E2E_PASSED=true
        
        # Cleanup
        if [ ! -z "$BACKEND_PID" ]; then
            kill $BACKEND_PID 2>/dev/null || true
        fi
        if [ ! -z "$FRONTEND_PID" ]; then
            kill $FRONTEND_PID 2>/dev/null || true
        fi
        
        return 0
    else
        echo ""
        print_error "E2E tests failed ✗"
        
        # Cleanup
        if [ ! -z "$BACKEND_PID" ]; then
            kill $BACKEND_PID 2>/dev/null || true
        fi
        if [ ! -z "$FRONTEND_PID" ]; then
            kill $FRONTEND_PID 2>/dev/null || true
        fi
        
        return 1
    fi
}

# Run tests based on configuration
START_TIME=$(date +%s)

if [ "$RUN_BACKEND" = true ]; then
    if ! run_backend_tests; then
        EXIT_CODE=1
    fi
    echo ""
fi

if [ "$RUN_FRONTEND" = true ]; then
    if ! run_frontend_tests; then
        EXIT_CODE=1
    fi
    echo ""
fi

if [ "$RUN_E2E" = true ]; then
    if ! run_e2e_tests; then
        EXIT_CODE=1
    fi
    echo ""
fi

END_TIME=$(date +%s)
DURATION=$((END_TIME - START_TIME))

# Print summary
print_header "═══════════════════════════════════════"
print_header "Test Summary"
print_header "═══════════════════════════════════════"
echo ""

if [ "$RUN_BACKEND" = true ]; then
    if [ "$BACKEND_PASSED" = true ]; then
        echo -e "Backend Tests:  ${GREEN}✓ PASSED${NC}"
    else
        echo -e "Backend Tests:  ${RED}✗ FAILED${NC}"
    fi
fi

if [ "$RUN_FRONTEND" = true ]; then
    if [ "$FRONTEND_PASSED" = true ]; then
        echo -e "Frontend Tests: ${GREEN}✓ PASSED${NC}"
    else
        echo -e "Frontend Tests: ${RED}✗ FAILED${NC}"
    fi
fi

if [ "$RUN_E2E" = true ]; then
    if [ "$E2E_PASSED" = true ]; then
        echo -e "E2E Tests:      ${GREEN}✓ PASSED${NC}"
    else
        echo -e "E2E Tests:      ${RED}✗ FAILED${NC}"
    fi
fi

echo ""
print_info "Total duration: ${DURATION}s"
echo ""

if [ $EXIT_CODE -eq 0 ]; then
    print_success "All tests passed! ✨"
else
    print_error "Some tests failed. Please review the output above."
fi

echo ""

exit $EXIT_CODE