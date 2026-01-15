# Finance Tracker Platform - Integration Verification Script (PowerShell)
# This script verifies that all services are communicating properly

param(
    [string]$BackendUrl = "http://localhost:8080",
    [string]$MlServiceUrl = "http://localhost:8000",
    [string]$DbHost = "localhost",
    [string]$DbPort = "5432",
    [string]$RedisHost = "localhost",
    [string]$RedisPort = "6379"
)

Write-Host "🚀 Finance Tracker Platform - Integration Verification" -ForegroundColor Cyan
Write-Host "=====================================================" -ForegroundColor Cyan
Write-Host ""

# Test counters
$TotalTests = 0
$PassedTests = 0
$FailedTests = 0

function Write-Status {
    param(
        [string]$Status,
        [string]$Message
    )
    
    $TotalTests++
    
    if ($Status -eq "PASS") {
        Write-Host "✓ PASS - $Message" -ForegroundColor Green
        $script:PassedTests++
    } else {
        Write-Host "✗ FAIL - $Message" -ForegroundColor Red
        $script:FailedTests++
    }
}

function Test-ServiceHealth {
    param(
        [string]$ServiceName,
        [string]$Url,
        [int]$ExpectedStatus = 200
    )
    
    Write-Host "Testing $ServiceName health..." -ForegroundColor Blue
    
    try {
        $response = Invoke-WebRequest -Uri $Url -UseBasicParsing -TimeoutSec 10 -ErrorAction Stop
        $statusCode = $response.StatusCode
        
        if ($statusCode -eq $ExpectedStatus) {
            Write-Status "PASS" "$ServiceName is responding (HTTP $statusCode)"
        } else {
            Write-Status "FAIL" "$ServiceName health check failed (HTTP $statusCode)"
        }
    } catch {
        Write-Status "FAIL" "$ServiceName is not responding - $($_.Exception.Message)"
    }
}

function Test-DatabaseConnection {
    Write-Host "Testing database connection..." -ForegroundColor Blue
    
    # Check if Docker is available and PostgreSQL container is running
    try {
        $dockerPs = docker ps 2>$null
        if ($dockerPs -match "finance-tracker-postgres") {
            Write-Status "PASS" "PostgreSQL container is running"
        } else {
            Write-Status "FAIL" "PostgreSQL container not found in running containers"
        }
    } catch {
        Write-Status "FAIL" "Docker not available for database test"
    }
}

function Test-RedisConnection {
    Write-Host "Testing Redis connection..." -ForegroundColor Blue
    
    # Check if Redis container is running
    try {
        $dockerPs = docker ps 2>$null
        if ($dockerPs -match "finance-tracker-redis") {
            Write-Status "PASS" "Redis container is running"
        } else {
            Write-Status "FAIL" "Redis container not found in running containers"
        }
    } catch {
        Write-Status "FAIL" "Docker not available for Redis test"
    }
}

function Test-DockerComposeStatus {
    Write-Host "Testing Docker Compose status..." -ForegroundColor Blue
    
    try {
        $services = docker-compose ps --services --filter "status=running" 2>$null
        $runningCount = ($services | Measure-Object).Count
        
        if ($runningCount -ge 4) {
            Write-Status "PASS" "Docker Compose services are running ($runningCount services)"
            
            # Check specific required services
            $requiredServices = @("postgres", "redis", "backend", "ml-service")
            foreach ($service in $requiredServices) {
                if ($services -contains $service) {
                    Write-Status "PASS" "$service service is running"
                } else {
                    Write-Status "FAIL" "$service service is not running"
                }
            }
        } else {
            Write-Status "FAIL" "Not enough Docker services running ($runningCount/4 minimum)"
        }
    } catch {
        Write-Status "FAIL" "docker-compose not available or failed to execute"
    }
}

function Test-CrossServiceCommunication {
    Write-Host "Testing cross-service communication..." -ForegroundColor Blue
    
    # This would test if backend can reach ML service
    # Since we don't have a specific endpoint, we'll just verify both are running
    try {
        $backendResponse = Invoke-WebRequest -Uri "$BackendUrl/actuator/health" -UseBasicParsing -TimeoutSec 5 -ErrorAction Stop
        $mlResponse = Invoke-WebRequest -Uri "$MlServiceUrl/health" -UseBasicParsing -TimeoutSec 5 -ErrorAction Stop
        
        if ($backendResponse.StatusCode -eq 200 -and $mlResponse.StatusCode -eq 200) {
            Write-Status "PASS" "Both Backend and ML Service are responding"
        } else {
            Write-Status "FAIL" "One or both services not responding properly"
        }
    } catch {
        Write-Status "FAIL" "Cannot verify cross-service communication - $($_.Exception.Message)"
    }
}

function Show-Summary {
    Write-Host ""
    Write-Host "=====================================================" -ForegroundColor Cyan
    Write-Host "📊 Integration Test Summary" -ForegroundColor Cyan
    Write-Host "=====================================================" -ForegroundColor Cyan
    Write-Host "Total Tests: $TotalTests"
    Write-Host "Passed: $PassedTests" -ForegroundColor Green
    Write-Host "Failed: $FailedTests" -ForegroundColor Red
    
    if ($FailedTests -eq 0) {
        Write-Host ""
        Write-Host "🎉 All integration tests passed!" -ForegroundColor Green
        Write-Host "The Finance Tracker Platform is properly configured and integrated."
        Write-Host ""
        Write-Host "Available Services:"
        Write-Host "  - Backend API: $BackendUrl"
        Write-Host "  - ML Service: $MlServiceUrl" 
        Write-Host "  - Database: $DbHost`:$DbPort"
        Write-Host "  - Redis: $RedisHost`:$RedisPort"
        Write-Host ""
        Write-Host "Next steps:"
        Write-Host "  1. Visit $BackendUrl/swagger-ui.html for API documentation"
        Write-Host "  2. Explore $MlServiceUrl/docs for ML service documentation"
        Write-Host "  3. Start developing your features!"
        return $true
    } else {
        Write-Host ""
        Write-Host "❌ Some integration tests failed." -ForegroundColor Red
        Write-Host "Please check the errors above and ensure all services are running."
        Write-Host ""
        Write-Host "Troubleshooting tips:"
        Write-Host "  1. Run: docker-compose ps"
        Write-Host "  2. Check logs: docker-compose logs <service>"
        Write-Host "  3. Restart services: docker-compose restart"
        Write-Host "  4. Rebuild: docker-compose up --build"
        return $false
    }
}

# Main execution
Write-Host "Starting integration verification tests..." -ForegroundColor Yellow
Write-Host ""

# Run all tests
Test-DockerComposeStatus
Test-DatabaseConnection
Test-RedisConnection

# Test service endpoints
Test-ServiceHealth "Backend Health" "$BackendUrl/actuator/health" 200
Test-ServiceHealth "Backend API Root" "$BackendUrl/api" 404  # Expected 404 for root
Test-ServiceHealth "Swagger UI" "$BackendUrl/swagger-ui.html" 200

Test-ServiceHealth "ML Service Health" "$MlServiceUrl/health" 200
Test-ServiceHealth "ML Service Docs" "$MlServiceUrl/docs" 200

Test-CrossServiceCommunication

# Print final summary
$result = Show-Summary

# Exit with appropriate code
if ($result) {
    exit 0
} else {
    exit 1
}