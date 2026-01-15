"""Middleware module for FastAPI.

This module contains custom middleware for:
- Authentication
- Request/response logging
- Error handling
- Rate limiting
"""

from api.middleware.auth_middleware import AuthMiddleware
from api.middleware.logging_middleware import LoggingMiddleware
from api.middleware.error_handler import setup_exception_handlers

__all__ = [
    "AuthMiddleware",
    "LoggingMiddleware",
    "setup_exception_handlers",
]