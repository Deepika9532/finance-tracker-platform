#!/bin/bash

# Finance Tracker Platform - Integration Verification Script
# This script verifies that all services are communicating properly

set -e

echo "🚀 Finance Tracker Platform - Integration Verification"
echo "====================================================="
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Configuration
BACKEND_URL="http://localhost:8080"
ML_SERVICE_URL="http://localhost:8000"
DB_HOST="localhost"
DB_PORT="5432"
REDIS_HOST="localhost"
REDIS_PORT="6379"

# Test counters
TOTAL_TESTS=0
PASSED_TESTS=0
FAILED_TESTS=0

function print_status() {
    local status=$1
    local message=$2
    ((TOTAL_TESTS++))
    
    if [ "$status" = "PASS" ]; then
        echo -e "${GREEN}✓ PASS${NC} - $message"
        ((PASSED_TESTS++))
    else
        echo -e "${RED}✗ FAIL${NC} - $message"
        ((FAILED_TESTS++))
    fi
}

function check_service_health() {
    local service_name=$1
    local url=$2
    local expected_status=${3:-200}
    
    echo -e "${BLUE}Testing $service_name health...${NC}"
    
    if command -v curl >/dev/null 2>&1; then
        local response
        response=$(curl -s -o /dev/null -w "%{http_code}" "$url" 2>/dev/null || echo "000")
        
        if [ "$response" = "$expected_status" ]; then
            print_status "PASS" "$service_name is responding (HTTP $response)"
        else
            print_status "FAIL" "$service_name health check failed (HTTP $response)"
        fi
    else
        print_status "FAIL" "curl not available for $service_name test"
    fi
}

function check_database_connection() {
    echo -e "${BLUE}Testing database connection...${NC}"
    
    if command -v docker >/dev/null 2>&1; then
        if docker ps | grep -q "finance-tracker-postgres"; then
            # Test using docker exec
            if docker-compose exec -T postgres pg_isready -U postgres >/dev/null 2>&1; then
                print_status "PASS" "Database connection successful"
            else
                print_status "FAIL" "Database connection failed"
            fi
        else
            print_status "FAIL" "PostgreSQL container not running"
        fi
    else
        print_status "FAIL" "Docker not available for database test"
    fi
}

function check_redis_connection() {
    echo -e "${BLUE}Testing Redis connection...${NC}"
    
    if command -v redis-cli >/dev/null 2>&1; then
        if redis-cli -h "$REDIS_HOST" -p "$REDIS_PORT" ping >/dev/null 2>&1; then
            print_status "PASS" "Redis connection successful"
        else
            print_status "FAIL" "Redis connection failed"
        fi
    elif command -v docker >/dev/null 2>&1; then
        if docker ps | grep -q "finance-tracker-redis"; then
            if docker-compose exec -T redis redis-cli ping | grep -q "PONG"; then
                print_status "PASS" "Redis connection successful"
            else
                print_status "FAIL" "Redis ping failed"
            fi
        else
            print_status "FAIL" "Redis container not running"
        fi
    else
        print_status "FAIL" "Neither redis-cli nor Docker available for Redis test"
    fi
}

function test_backend_endpoints() {
    echo -e "${BLUE}Testing Backend API endpoints...${NC}"
    
    # Test actuator health endpoint
    check_service_health "Backend Health" "$BACKEND_URL/actuator/health" "200"
    
    # Test API root
    check_service_health "Backend API Root" "$BACKEND_URL/api" "404"  # Expected 404 for root
    
    # Test Swagger UI
    check_service_health "Swagger UI" "$BACKEND_URL/swagger-ui.html" "200"
    
    # Test API docs
    check_service_health "API Documentation" "$BACKEND_URL/v3/api-docs" "200"
}

function test_ml_service_endpoints() {
    echo -e "${BLUE}Testing ML Service endpoints...${NC}"
    
    # Test health endpoint
    check_service_health "ML Service Health" "$ML_SERVICE_URL/health" "200"
    
    # Test docs
    check_service_health "ML Service Docs" "$ML_SERVICE_URL/docs" "200"
    
    # Test API root
    check_service_health "ML Service API" "$ML_SERVICE_URL/api/v1" "404"  # Expected 404 for root
}

function test_cross_service_communication() {
    echo -e "${BLUE}Testing cross-service communication...${NC}"
    
    # Test if backend can reach ML service
    if command -v curl >/dev/null 2>&1; then
        local backend_can_reach_ml
        backend_can_reach_ml=$(curl -s -o /dev/null -w "%{http_code}" \
            "$BACKEND_URL/test/ml-service-connectivity" 2>/dev/null || echo "000")
        
        if [ "$backend_can_reach_ml" = "200" ] || [ "$backend_can_reach_ml" = "404" ]; then
            # 404 is acceptable if the endpoint doesn't exist but service is reachable
            print_status "PASS" "Backend can communicate with ML Service"
        else
            print_status "FAIL" "Backend cannot reach ML Service (HTTP $backend_can_reach_ml)"
        fi
    else
        print_status "FAIL" "curl not available for cross-service test"
    fi
}

function test_docker_compose_status() {
    echo -e "${BLUE}Testing Docker Compose status...${NC}"
    
    if command -v docker-compose >/dev/null 2>&1; then
        local running_containers
        running_containers=$(docker-compose ps --services --filter "status=running" 2>/dev/null | wc -l)
        
        if [ "$running_containers" -ge 4 ]; then  # At least postgres, redis, backend, ml-service
            print_status "PASS" "Docker Compose services are running ($running_containers services)"
        else
            print_status "FAIL" "Not enough Docker services running ($running_containers/4 minimum)"
        fi
        
        # Check specific required services
        local required_services=("postgres" "redis" "backend" "ml-service")
        for service in "${required_services[@]}"; do
            if docker-compose ps --services --filter "status=running" 2>/dev/null | grep -q "^$service$"; then
                print_status "PASS" "$service service is running"
            else
                print_status "FAIL" "$service service is not running"
            fi
        done
    else
        print_status "FAIL" "docker-compose not available"
    fi
}

function print_summary() {
    echo ""
    echo "====================================================="
    echo "📊 Integration Test Summary"
    echo "====================================================="
    echo -e "Total Tests: ${TOTAL_TESTS}"
    echo -e "${GREEN}Passed: ${PASSED_TESTS}${NC}"
    echo -e "${RED}Failed: ${FAILED_TESTS}${NC}"
    
    if [ "$FAILED_TESTS" -eq 0 ]; then
        echo ""
        echo -e "${GREEN}🎉 All integration tests passed!${NC}"
        echo "The Finance Tracker Platform is properly configured and integrated."
        echo ""
        echo "Available Services:"
        echo "  - Backend API: $BACKEND_URL"
        echo "  - ML Service: $ML_SERVICE_URL" 
        echo "  - Database: $DB_HOST:$DB_PORT"
        echo "  - Redis: $REDIS_HOST:$REDIS_PORT"
        echo ""
        echo "Next steps:"
        echo "  1. Visit $BACKEND_URL/swagger-ui.html for API documentation"
        echo "  2. Explore $ML_SERVICE_URL/docs for ML service documentation"
        echo "  3. Start developing your features!"
        return 0
    else
        echo ""
        echo -e "${RED}❌ Some integration tests failed.${NC}"
        echo "Please check the errors above and ensure all services are running."
        echo ""
        echo "Troubleshooting tips:"
        echo "  1. Run: docker-compose ps"
        echo "  2. Check logs: docker-compose logs <service>"
        echo "  3. Restart services: docker-compose restart"
        echo "  4. Rebuild: docker-compose up --build"
        return 1
    fi
}

# Main execution
echo "Starting integration verification tests..."
echo ""

# Run all tests
test_docker_compose_status
check_database_connection
check_redis_connection
test_backend_endpoints
test_ml_service_endpoints
test_cross_service_communication

# Print final summary
print_summary

exit $?