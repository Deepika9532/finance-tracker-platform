"""Main FastAPI application.

This module creates and configures the FastAPI application with all routes,
middleware, and startup/shutdown handlers.
"""

from contextlib import asynccontextmanager
from typing import AsyncGenerator

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from fastapi.middleware.gzip import GZipMiddleware
from prometheus_client import make_asgi_app

from config import get_settings, setup_logging, get_logger
from api.middleware.auth_middleware import AuthMiddleware
from api.middleware.logging_middleware import LoggingMiddleware
from api.middleware.error_handler import setup_exception_handlers
from api.routes import health, predictions, training, analytics, feedback

# Setup logging
setup_logging()
logger = get_logger(__name__)


@asynccontextmanager
async def lifespan(app: FastAPI) -> AsyncGenerator:
    """Lifespan context manager for startup and shutdown events.
    
    This handles:
    - Database connection initialization
    - Model loading
    - Cache initialization
    - Cleanup on shutdown
    """
    settings = get_settings()
    
    # Startup
    logger.info(f"Starting {settings.app_name} v{settings.app_version}")
    logger.info(f"Environment: {settings.app_env}")
    
    # Initialize connections (database, redis, etc.)
    # TODO: Add database initialization
    # TODO: Add Redis initialization
    # TODO: Load ML models
    
    # Initialize model registry
    # TODO: Initialize model loading and caching mechanisms
    
    logger.info("Application startup complete")
    
    yield
    
    # Shutdown
    logger.info("Application shutdown initiated")
    
    # Cleanup connections
    # TODO: Close database connections
    # TODO: Close Redis connections
    # TODO: Cleanup model resources
    
    logger.info("Application shutdown complete")


def create_application() -> FastAPI:
    """Create and configure the FastAPI application.
    
    Returns:
        FastAPI: Configured FastAPI application instance
    """
    settings = get_settings()
    
    # Create FastAPI app
    app = FastAPI(
        title=settings.app_name,
        description="Production-ready ML service with model serving, training, and analytics",
        version=settings.app_version,
        docs_url="/docs" if settings.debug else None,
        redoc_url="/redoc" if settings.debug else None,
        openapi_url="/openapi.json" if settings.debug else None,
        lifespan=lifespan,
        # Add additional configuration
        servers=[
            {"url": f"http://{settings.api_host}:{settings.api_port}{settings.api_prefix}"}
        ],
    )
    
    # Configure CORS
    app.add_middleware(
        CORSMiddleware,
        allow_origins=settings.cors_origins,
        allow_credentials=settings.cors_allow_credentials,
        allow_methods=settings.cors_allow_methods,
        allow_headers=settings.cors_allow_headers,
    )
    
    # Add GZip compression
    app.add_middleware(GZipMiddleware, minimum_size=1000)
    
    # Add custom middleware
    app.add_middleware(LoggingMiddleware)
    app.add_middleware(AuthMiddleware)
    
    # Setup exception handlers
    setup_exception_handlers(app)
    
    # Include routers
    app.include_router(
        health.router,
        tags=["Health"],
    )
    
    app.include_router(
        predictions.router,
        prefix=settings.api_prefix,
        tags=["Predictions"],
    )
    
    app.include_router(
        training.router,
        prefix=settings.api_prefix,
        tags=["Training"],
    )
    
    app.include_router(
        analytics.router,
        prefix=settings.api_prefix,
        tags=["Analytics"],
    )
    
    app.include_router(
        feedback.router,
        prefix=settings.api_prefix,
        tags=["Feedback"],
    )
    
    # Mount Prometheus metrics endpoint
    if settings.enable_metrics:
        metrics_app = make_asgi_app()
        app.mount("/metrics", metrics_app)
    
    @app.get("/")
    async def root():
        """Root endpoint."""
        return {
            "name": settings.app_name,
            "version": settings.app_version,
            "status": "running",
            "environment": settings.app_env,
            "docs": "/docs" if settings.debug else "disabled",
            "api_prefix": settings.api_prefix,
            "health_check": f"{settings.api_prefix}/health",
        }
    
    logger.info(f"FastAPI application created: {settings.app_name}")
    
    return app


# Create the application instance
app = create_application()


if __name__ == "__main__":
    import uvicorn
    
    settings = get_settings()
    
    uvicorn.run(
        "api.main:app",
        host=settings.api_host,
        port=settings.api_port,
        reload=settings.api_reload,
        workers=1 if settings.api_reload else settings.api_workers,
        log_level=settings.log_level.lower(),
    )