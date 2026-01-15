"""FastAPI dependencies for dependency injection.

This module provides reusable dependencies for:
- Configuration access
- Database sessions
- Cache connections
- Authentication
- Rate limiting
"""

from typing import Optional, Annotated, Dict, Any
from fastapi import Depends, HTTPException, Header, status
from sqlalchemy.orm import Session

from config import get_settings, Settings, get_logger

logger = get_logger(__name__)


def get_app_settings() -> Settings:
    """Get application settings.
    
    Returns:
        Settings: Application settings instance
    """
    return get_settings()


def get_db() -> Session:
    """Get database session.
    
    Yields:
        Session: SQLAlchemy database session
        
    Example:
        @app.get("/items")
        def get_items(db: Session = Depends(get_db)):
            return db.query(Item).all()
    """
    # TODO: Implement database session management
    # db = SessionLocal()
    # try:
    #     yield db
    # finally:
    #     db.close()
    raise NotImplementedError("Database session not implemented yet")


# Redis dependency
async def get_redis():
    """Get Redis connection.
    
    Yields:
        Redis client instance
        
    Example:
        @app.get("/cached")
        async def get_cached(redis = Depends(get_redis)):
            return await redis.get("key")
    """
    # TODO: Implement Redis connection management
    # redis_client = await aioredis.from_url(settings.redis_url)
    # try:
    #     yield redis_client
    # finally:
    #     await redis_client.close()
    raise NotImplementedError("Redis connection not implemented yet")


# Authentication dependencies
async def verify_api_key(
    x_api_key: Annotated[Optional[str], Header()] = None,
    settings: Settings = Depends(get_app_settings)
) -> str:
    """Verify API key from request header.
    
    Args:
        x_api_key: API key from X-API-Key header
        settings: Application settings
        
    Returns:
        str: Validated API key
        
    Raises:
        HTTPException: If API key is invalid or missing
        
    Example:
        @app.get("/protected")
        def protected_route(api_key: str = Depends(verify_api_key)):
            return {"message": "Authorized"}
    """
    if not x_api_key:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="API key missing. Include X-API-Key header.",
            headers={"WWW-Authenticate": "ApiKey"},
        )
    
    if x_api_key != settings.api_key:
        logger.warning(f"Invalid API key attempt: {x_api_key[:8]}...")
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Invalid API key",
            headers={"WWW-Authenticate": "ApiKey"},
        )
    
    return x_api_key


async def get_current_user(
    x_api_key: str = Depends(verify_api_key)
) -> dict:
    """Get current authenticated user.
    
    Args:
        x_api_key: Validated API key
        
    Returns:
        dict: User information
        
    Example:
        @app.get("/me")
        def get_me(user: dict = Depends(get_current_user)):
            return user
    """
    # TODO: Implement user lookup from API key
    return {
        "id": "user_123",
        "username": "api_user",
        "api_key": x_api_key[:8] + "...",
    }


# Optional authentication (for public endpoints with optional features)
async def verify_optional_api_key(
    x_api_key: Annotated[Optional[str], Header()] = None,
    settings: Settings = Depends(get_app_settings)
) -> Optional[str]:
    """Verify API key if provided, but don't fail if missing.
    
    Args:
        x_api_key: Optional API key from header
        settings: Application settings
        
    Returns:
        Optional[str]: API key if valid, None otherwise
        
    Example:
        @app.get("/public")
        def public_route(api_key: Optional[str] = Depends(verify_optional_api_key)):
            if api_key:
                # Enhanced features for authenticated users
                pass
            return {"message": "Public access"}
    """
    if not x_api_key:
        return None
    
    if x_api_key == settings.api_key:
        return x_api_key
    
    logger.warning(f"Invalid optional API key: {x_api_key[:8]}...")
    return None


# Rate limiting dependency
class RateLimiter:
    """Rate limiter dependency.
    
    Example:
        limiter = RateLimiter(requests_per_minute=60)
        
        @app.get("/limited")
        def limited_route(_: None = Depends(limiter)):
            return {"message": "Rate limited"}
    """
    
    def __init__(self, requests_per_minute: int = 100):
        """Initialize rate limiter.
        
        Args:
            requests_per_minute: Maximum requests per minute
        """
        self.requests_per_minute = requests_per_minute
        # TODO: Implement actual rate limiting with Redis
    
    async def __call__(
        self,
        x_forwarded_for: Annotated[Optional[str], Header()] = None,
    ):
        """Check rate limit for request.
        
        Args:
            x_forwarded_for: Client IP from proxy header
            
        Raises:
            HTTPException: If rate limit exceeded
        """
        # TODO: Implement rate limit checking
        # client_ip = x_forwarded_for or "unknown"
        # rate_limit_key = f"rate_limit:{client_ip}"
        # count = await redis.incr(rate_limit_key)
        # if count == 1:
        #     await redis.expire(rate_limit_key, 60)
        # if count > self.requests_per_minute:
        #     raise HTTPException(
        #         status_code=status.HTTP_429_TOO_MANY_REQUESTS,
        #         detail="Rate limit exceeded"
        #     )
        pass


# Model dependency
async def get_model_service():
    """Get ML model service instance.
    
    Yields:
        Model service instance
        
    Example:
        @app.post("/predict")
        async def predict(
            model_service = Depends(get_model_service)
        ):
            return await model_service.predict(data)
    """
    # TODO: Implement model service
    # from services.model_service import ModelService
    # model_service = ModelService()
    # yield model_service
    raise NotImplementedError("Model service not implemented yet")


# Pagination dependency
class PaginationParams:
    """Pagination parameters.
    
    Example:
        @app.get("/items")
        def get_items(
            pagination: PaginationParams = Depends()
        ):
            return paginate(items, pagination.skip, pagination.limit)
    """
    
    def __init__(
        self,
        skip: int = 0,
        limit: int = 100,
    ):
        """Initialize pagination parameters.
        
        Args:
            skip: Number of items to skip
            limit: Maximum number of items to return
        """
        self.skip = max(0, skip)
        self.limit = min(1000, max(1, limit))  # Cap at 1000


# Common query parameters
class CommonQueryParams:
    """Common query parameters for filtering and sorting.
    
    Example:
        @app.get("/items")
        def get_items(
            commons: CommonQueryParams = Depends()
        ):
            return filter_and_sort(items, commons)
    """
    
    def __init__(
        self,
        skip: int = 0,
        limit: int = 100,
        sort_by: Optional[str] = None,
        sort_order: str = "asc",
        filter_field: Optional[str] = None,
        filter_value: Optional[str] = None,
    ):
        """Initialize common query parameters.
        
        Args:
            skip: Number of items to skip
            limit: Maximum items to return
            sort_by: Field to sort by
            sort_order: Sort order ('asc' or 'desc')
            filter_field: Field to filter by
            filter_value: Value to filter for
        """
        self.skip = max(0, skip)
        self.limit = min(1000, max(1, limit))
        self.sort_by = sort_by
        self.sort_order = sort_order.lower() if sort_order in ["asc", "desc"] else "asc"
        self.filter_field = filter_field
        self.filter_value = filter_value


# Model loading dependency
class ModelLoader:
    """Dependency for loading ML models.
    
    Example:
        model_loader = ModelLoader(model_name="churn_classifier")
        
        @app.get("/predict")
        def predict(model = Depends(model_loader)):
            return model.predict(data)
    """
    
    def __init__(self, model_name: str):
        """Initialize model loader.
        
        Args:
            model_name: Name of the model to load
        """
        self.model_name = model_name
    
    async def __call__(self):
        """Load and return the model.
        
        Returns:
            Loaded model instance
        """
        # TODO: Implement model loading
        # model_path = f"models/{self.model_name}.pkl"
        # with open(model_path, 'rb') as f:
        #     model = pickle.load(f)
        # return model
        return {"model_name": self.model_name}


# Feature validation dependency
class FeatureValidator:
    """Dependency for validating model features.
    
    Example:
        validator = FeatureValidator(required_features=["age", "income"])
        
        @app.post("/predict")
        def predict(features: dict = Depends(validator)):
            return validate_and_process(features)
    """
    
    def __init__(self, required_features: list):
        """Initialize feature validator.
        
        Args:
            required_features: List of required feature names
        """
        self.required_features = required_features
    
    async def __call__(self, request_body: Dict[str, Any] = ...) -> Dict[str, Any]:
        """Validate features in request body.
        
        Args:
            request_body: Request body containing features
            
        Returns:
            Validated features
            
        Raises:
            HTTPException: If validation fails
        """
        # Extract features from request body
        features = request_body.get("features", {})
        
        # Check if all required features are present
        missing_features = [f for f in self.required_features if f not in features]
        if missing_features:
            raise HTTPException(
                status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
                detail=f"Missing required features: {missing_features}",
            )
        
        # Validate feature types/values
        for feature_name, feature_value in features.items():
            if not isinstance(feature_value, (int, float, str, bool)):
                raise HTTPException(
                    status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
                    detail=f"Invalid feature value type for {feature_name}: {type(feature_value)}",
                )
        
        return features


# Annotated types for cleaner dependency injection
SettingsDep = Annotated[Settings, Depends(get_app_settings)]
DBSessionDep = Annotated[Session, Depends(get_db)]
ApiKeyDep = Annotated[str, Depends(verify_api_key)]
OptionalApiKeyDep = Annotated[Optional[str], Depends(verify_optional_api_key)]
CurrentUserDep = Annotated[dict, Depends(get_current_user)]
PaginationDep = Annotated[PaginationParams, Depends()]
CommonQueryDep = Annotated[CommonQueryParams, Depends()]
