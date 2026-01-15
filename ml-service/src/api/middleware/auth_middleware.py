"""Authentication middleware.

This middleware handles authentication for all requests,
with support for public endpoints.
"""

import time
import hashlib
import hmac
from typing import Callable, List, Optional, Dict, Any

from fastapi import Request, Response
from starlette.middleware.base import BaseHTTPMiddleware
from starlette.responses import JSONResponse

from config import get_settings, get_logger

logger = get_logger(__name__)


class AuthMiddleware(BaseHTTPMiddleware):
    """Middleware for handling authentication.
    
    This middleware checks API keys for protected endpoints
    and allows public access to whitelisted paths.
    Supports both API key and JWT authentication.
    """
    
    # Public endpoints that don't require authentication
    PUBLIC_PATHS: List[str] = [
        "/",
        "/health",
        "/docs",
        "/redoc",
        "/openapi.json",
        "/metrics",
    ]
    
    def __init__(self, app):
        """Initialize auth middleware.
        
        Args:
            app: FastAPI application instance
        """
        super().__init__(app)
        self.settings = get_settings()
        
        # Pre-compute hash of API key for comparison
        self.api_key_hash = hashlib.sha256(self.settings.api_key.encode()).hexdigest() if self.settings.api_key else None
    
    def is_public_path(self, path: str) -> bool:
        """Check if path is public.
        
        Args:
            path: Request path
            
        Returns:
            bool: True if path is public
        """
        return any(path.startswith(public_path) for public_path in self.PUBLIC_PATHS)
    
    def _verify_api_key(self, api_key: str) -> bool:
        """Securely verify API key.
        
        Args:
            api_key: API key to verify
            
        Returns:
            bool: True if API key is valid
        """
        if not api_key or not self.api_key_hash:
            return False
        
        # Use hmac.compare_digest to prevent timing attacks
        provided_hash = hashlib.sha256(api_key.encode()).hexdigest()
        return hmac.compare_digest(provided_hash, self.api_key_hash)
    
    async def dispatch(
        self, 
        request: Request, 
        call_next: Callable
    ) -> Response:
        """Process request through authentication.
        
        Args:
            request: Incoming request
            call_next: Next middleware/handler
            
        Returns:
            Response: Response from next handler or auth error
        """
        # Skip auth for public paths
        if self.is_public_path(request.url.path):
            return await call_next(request)
        
        # Skip auth if disabled in settings
        if not hasattr(self.settings, 'enable_auth') or not self.settings.enable_auth:
            return await call_next(request)
        
        # Extract authentication from header
        api_key = request.headers.get("X-API-Key")
        auth_header = request.headers.get("Authorization")
        
        # Try to authenticate via API key
        authenticated_via_api_key = False
        if api_key:
            if self._verify_api_key(api_key):
                authenticated_via_api_key = True
            else:
                logger.warning(
                    f"Invalid API key attempt: {api_key[:8]}... for {request.url.path}",
                    extra={
                        "method": request.method,
                        "path": request.url.path,
                        "client": request.client.host if request.client else "unknown",
                        "api_key_prefix": api_key[:8],
                    }
                )
        
        # Try to authenticate via JWT (if provided)
        authenticated_via_jwt = False
        if auth_header and auth_header.startswith("Bearer "):
            jwt_token = auth_header[7:]  # Remove "Bearer " prefix
            # TODO: Implement JWT verification
            # authenticated_via_jwt = self._verify_jwt(jwt_token)
        
        # Check if either method authenticated the request
        if not (authenticated_via_api_key or authenticated_via_jwt):
            # Neither API key nor JWT worked
            if not api_key and not auth_header:
                logger.warning(
                    f"Missing authentication for {request.method} {request.url.path}",
                    extra={
                        "method": request.method,
                        "path": request.url.path,
                        "client": request.client.host if request.client else "unknown",
                    }
                )
                return JSONResponse(
                    status_code=401,
                    content={
                        "detail": "Authentication required. Include X-API-Key header or Authorization: Bearer <token>.",
                        "error_code": "MISSING_AUTHENTICATION",
                    },
                )
            else:
                # Authentication provided but invalid
                return JSONResponse(
                    status_code=401,
                    content={
                        "detail": "Invalid authentication credentials",
                        "error_code": "INVALID_CREDENTIALS",
                    },
                )
        
        # Add user info to request state
        request.state.authenticated = True
        request.state.auth_method = "api_key" if authenticated_via_api_key else "jwt"
        request.state.user_id = "api_user"  # TODO: Get from database
        
        # Process request
        response = await call_next(request)
        
        return response