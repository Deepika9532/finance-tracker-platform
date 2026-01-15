"""API routes module.

This module contains all API route handlers organized by functionality.
"""

from api.routes import health, predictions, training, analytics, feedback

__all__ = [
    "health",
    "predictions", 
    "training", 
    "analytics", 
    "feedback",
    # Add new route modules here
]