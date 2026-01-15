"""Request/response logging middleware.

This middleware logs all API requests and responses with
detailed information for monitoring and debugging.
"""

import time
import uuid
from typing import Callable, Dict, Any

from fastapi import Request, Response
from starlette.middleware.base import BaseHTTPMiddleware

from config import get_logger, get_settings

logger = get_logger(__name__)


class LoggingMiddleware(BaseHTTPMiddleware):
    """Middleware for logging HTTP requests and responses.
    
    Logs include:
    - Request ID (generated)
    - HTTP method and path
    - Status code
    - Duration
    - Client IP
    - User agent
    """
    
    def __init__(self, app):
        """Initialize logging middleware.
        
        Args:
            app: FastAPI application instance
        """
        super().__init__(app)
        self.settings = get_settings()
        
        # Define sensitive headers to mask
        self.sensitive_headers = {'authorization', 'x-api-key', 'cookie'}
    
    async def dispatch(
        self, 
        request: Request, 
        call_next: Callable
    ) -> Response:
        """Log request and response.
        
        Args:
            request: Incoming request
            call_next: Next middleware/handler
            
        Returns:
            Response: Response from next handler
        """
        # Generate request ID
        request_id = str(uuid.uuid4())
        request.state.request_id = request_id
        
        # Extract request info
        client_ip = request.client.host if request.client else "unknown"
        user_agent = request.headers.get("user-agent", "unknown")
        
        # Mask sensitive headers
        masked_headers = self._mask_sensitive_headers(dict(request.headers))
        
        # Start timer
        start_time = time.time()
        
        # Log incoming request
        if self.settings.enable_request_logging:
            logger.info(
                f"Request started: {request.method} {request.url.path}",
                extra={
                    "request_id": request_id,
                    "method": request.method,
                    "path": request.url.path,
                    "query_params": str(request.query_params),
                    "client_ip": client_ip,
                    "user_agent": user_agent,
                    "headers": masked_headers,
                    "event": "request_started",
                }
            )
        
        # Process request
        try:
            response = await call_next(request)
        except Exception as e:
            # Log exception
            duration = time.time() - start_time
            logger.error(
                f"Request failed: {request.method} {request.url.path}",
                extra={
                    "request_id": request_id,
                    "method": request.method,
                    "path": request.url.path,
                    "duration_seconds": duration,
                    "error": str(e),
                    "event": "request_failed",
                },
                exc_info=True,
            )
            raise
        
        # Calculate duration
        duration = time.time() - start_time
        
        # Add custom headers
        response.headers["X-Request-ID"] = request_id
        response.headers["X-Process-Time"] = f"{duration:.4f}"
        
        # Log response
        if self.settings.enable_request_logging:
            logger.info(
                f"Request completed: {request.method} {request.url.path}",
                extra={
                    "request_id": request_id,
                    "method": request.method,
                    "path": request.url.path,
                    "status_code": response.status_code,
                    "duration_seconds": duration,
                    "client_ip": client_ip,
                    "event": "request_completed",
                }
            )
        
        # Log slow requests
        if duration > self.settings.slow_request_threshold:  # Threshold from settings
            logger.warning(
                f"Slow request detected: {request.method} {request.url.path}",
                extra={
                    "request_id": request_id,
                    "method": request.method,
                    "path": request.url.path,
                    "duration_seconds": duration,
                    "status_code": response.status_code,
                    "event": "slow_request",
                }
            )
        
        return response
    
    def _mask_sensitive_headers(self, headers: Dict[str, str]) -> Dict[str, str]:
        """Mask sensitive headers in logs.
        
        Args:
            headers: Dictionary of request headers
            
        Returns:
            Dict[str, str]: Headers with sensitive values masked
        """
        masked = headers.copy()
        for header_name, header_value in headers.items():
            if header_name.lower() in self.sensitive_headers:
                masked[header_name] = "***MASKED***"
        return masked


class RequestIDMiddleware(BaseHTTPMiddleware):
    """Simpler middleware that just adds request IDs.
    
    Use this if you don't need full logging.
    """
    
    async def dispatch(
        self, 
        request: Request, 
        call_next: Callable
    ) -> Response:
        """Add request ID to request and response.
        
        Args:
            request: Incoming request
            call_next: Next middleware/handler
            
        Returns:
            Response: Response with X-Request-ID header
        """
        # Get request ID from header if provided, otherwise generate
        request_id = request.headers.get("X-Request-ID") or str(uuid.uuid4())
        request.state.request_id = request_id
        
        response = await call_next(request)
        response.headers["X-Request-ID"] = request_id
        
        return response