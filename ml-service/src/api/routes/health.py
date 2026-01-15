"""Health check endpoints."""

import time
from datetime import datetime
from fastapi import APIRouter, Depends

from config import get_settings, Settings, get_logger
from api.schemas.response_schema import HealthResponse, StatusResponse

logger = get_logger(__name__)
router = APIRouter()

# Track application start time
APP_START_TIME = time.time()


@router.get("/health", response_model=SuccessResponse[HealthResponse], tags=["Health"])
async def health_check(settings: Settings = Depends(get_settings)):
    """Comprehensive health check.
    
    Checks the health of:
    - Application
    - Database connection
    - Redis connection
    - Model availability
    
    Returns:
        HealthResponse: Health status of all services
    """
    services = {}
    overall_status = "healthy"
    
    # Check database
    try:
        # TODO: Implement actual database health check
        # db.execute("SELECT 1")
        services["database"] = "healthy"
    except Exception as e:
        logger.error(f"Database health check failed: {e}")
        services["database"] = "unhealthy"
        overall_status = "degraded"
    
    # Check Redis
    try:
        # TODO: Implement actual Redis health check
        # await redis.ping()
        services["redis"] = "healthy"
    except Exception as e:
        logger.error(f"Redis health check failed: {e}")
        services["redis"] = "unhealthy"
        overall_status = "degraded"
    
    # Check model availability
    try:
        # TODO: Implement actual model health check
        services["model"] = "healthy"
    except Exception as e:
        logger.error(f"Model health check failed: {e}")
        services["model"] = "unhealthy"
        overall_status = "degraded"
    
    uptime_seconds = time.time() - APP_START_TIME
    
    health_response = HealthResponse(
        status=overall_status,
        version=settings.app_version,
        uptime_seconds=uptime_seconds,
        services=services,
        timestamp=datetime.utcnow(),
    )
    
    return SuccessResponse[
        HealthResponse
    ](data=health_response, message="Health check completed successfully")


@router.get("/health/ready", response_model=StatusResponse, tags=["Health"])
async def readiness_check():
    """Readiness probe for Kubernetes.
    
    Returns 200 if the service is ready to accept traffic.
    
    Returns:
        StatusResponse: Readiness status
    """
    # TODO: Add actual readiness checks
    # - Are models loaded?
    # - Is database accessible?
    # - Is Redis accessible?
    
    return StatusResponse(
        status="ready",
        message="Service is ready to accept requests",
    )


@router.get("/health/live", response_model=StatusResponse, tags=["Health"])
async def liveness_check():
    """Liveness probe for Kubernetes.
    
    Returns 200 if the service is running (even if not ready).
    
    Returns:
        StatusResponse: Liveness status
    """
    return StatusResponse(
        status="alive",
        message="Service is running",
    )


@router.get("/health/startup", response_model=StatusResponse, tags=["Health"])
async def startup_check():
    """Startup probe for Kubernetes.
    
    Returns 200 once the service has completed startup.
    
    Returns:
        StatusResponse: Startup status
    """
    # TODO: Add actual startup checks
    # - Have all models been loaded?
    # - Are all connections established?
    
    uptime = time.time() - APP_START_TIME
    
    return StatusResponse(
        status="started",
        message=f"Service started successfully (uptime: {uptime:.1f}s)",
    )