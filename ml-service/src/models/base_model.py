"""Base model for ML models in Finance Tracker Platform."""

from abc import ABC, abstractmethod
from typing import Any, Dict, List, Optional, Union
from datetime import datetime
import json
import pickle
import joblib
from pathlib import Path

import numpy as np
import pandas as pd
from sklearn.base import BaseEstimator

from config import get_logger

logger = get_logger(__name__)


class BaseModel(ABC):
    """Abstract base class for all ML models in the platform."""
    
    def __init__(self, model_config: Optional[Dict[str, Any]] = None):
        """Initialize base model.
        
        Args:
            model_config: Configuration dictionary for the model
        """
        self.model_config = model_config or {}
        self.model = None
        self.is_trained = False
        self.created_at = datetime.now()
        self.last_trained_at = None
        self.training_metrics = {}
        self.feature_names = []
        self.model_version = "1.0.0"
        
        # Initialize from config
        self._init_from_config()
        
        logger.info(f"Initialized {self.__class__.__name__}")
    
    def _init_from_config(self):
        """Initialize model attributes from configuration."""
        if self.model_config:
            self.model_version = self.model_config.get("version", self.model_version)
            self.feature_names = self.model_config.get("feature_names", [])
    
    @abstractmethod
    def train(self, X: Union[np.ndarray, pd.DataFrame], y: Union[np.ndarray, pd.Series], **kwargs) -> Dict[str, Any]:
        """Train the model.
        
        Args:
            X: Training features
            y: Training targets
            **kwargs: Additional training parameters
            
        Returns:
            Dictionary with training metrics
        """
        pass
    
    @abstractmethod
    def predict(self, X: Union[np.ndarray, pd.DataFrame], **kwargs) -> Union[np.ndarray, pd.Series]:
        """Make predictions with the model.
        
        Args:
            X: Input features
            **kwargs: Additional prediction parameters
            
        Returns:
            Predictions
        """
        pass
    
    @abstractmethod
    def evaluate(self, X: Union[np.ndarray, pd.DataFrame], y: Union[np.ndarray, pd.Series], **kwargs) -> Dict[str, Any]:
        """Evaluate the model.
        
        Args:
            X: Evaluation features
            y: Evaluation targets
            **kwargs: Additional evaluation parameters
            
        Returns:
            Dictionary with evaluation metrics
        """
        pass
    
    def save(self, filepath: Union[str, Path]) -> bool:
        """Save the model to disk.
        
        Args:
            filepath: Path to save the model
            
        Returns:
            True if successful, False otherwise
        """
        try:
            path = Path(filepath)
            path.parent.mkdir(parents=True, exist_ok=True)
            
            # Prepare model data to save
            model_data = {
                "model": self.model,
                "model_class": self.__class__.__name__,
                "model_config": self.model_config,
                "is_trained": self.is_trained,
                "created_at": self.created_at.isoformat(),
                "last_trained_at": self.last_trained_at.isoformat() if self.last_trained_at else None,
                "training_metrics": self.training_metrics,
                "feature_names": self.feature_names,
                "model_version": self.model_version
            }
            
            # Save using joblib
            joblib.dump(model_data, path)
            logger.info(f"Model saved to {path}")
            return True
            
        except Exception as e:
            logger.error(f"Error saving model: {str(e)}")
            return False
    
    def load(self, filepath: Union[str, Path]) -> bool:
        """Load the model from disk.
        
        Args:
            filepath: Path to load the model from
            
        Returns:
            True if successful, False otherwise
        """
        try:
            path = Path(filepath)
            if not path.exists():
                raise FileNotFoundError(f"Model file not found: {path}")
            
            # Load model data
            model_data = joblib.load(path)
            
            # Restore model attributes
            self.model = model_data["model"]
            self.model_config = model_data["model_config"]
            self.is_trained = model_data["is_trained"]
            self.created_at = datetime.fromisoformat(model_data["created_at"])
            self.last_trained_at = datetime.fromisoformat(model_data["last_trained_at"]) if model_data["last_trained_at"] else None
            self.training_metrics = model_data["training_metrics"]
            self.feature_names = model_data["feature_names"]
            self.model_version = model_data["model_version"]
            
            logger.info(f"Model loaded from {path}")
            return True
            
        except Exception as e:
            logger.error(f"Error loading model: {str(e)}")
            return False
    
    def get_feature_importance(self) -> Optional[Dict[str, float]]:
        """Get feature importance if available.
        
        Returns:
            Dictionary mapping feature names to importance scores, or None
        """
        if self.model is not None and hasattr(self.model, 'feature_importances_'):
            if self.feature_names:
                return dict(zip(self.feature_names, self.model.feature_importances_))
            else:
                return dict(enumerate(self.model.feature_importances_))
        elif self.model is not None and hasattr(self.model, 'coef_'):
            if self.feature_names:
                return dict(zip(self.feature_names, self.model.coef_))
            else:
                return dict(enumerate(self.model.coef_))
        
        return None
    
    def validate_features(self, X: Union[np.ndarray, pd.DataFrame]) -> bool:
        """Validate input features match expected format.
        
        Args:
            X: Input features to validate
            
        Returns:
            True if valid, False otherwise
        """
        if isinstance(X, pd.DataFrame):
            if self.feature_names:
                # Check if all expected features are present
                missing_features = set(self.feature_names) - set(X.columns)
                if missing_features:
                    logger.error(f"Missing features: {missing_features}")
                    return False
                
                # Check if extra features are present
                extra_features = set(X.columns) - set(self.feature_names)
                if extra_features:
                    logger.warning(f"Extra features found: {extra_features}")
            
            # Check for non-numeric values
            for col in X.columns:
                if not pd.api.types.is_numeric_dtype(X[col]):
                    try:
                        pd.to_numeric(X[col])
                    except (ValueError, TypeError):
                        logger.error(f"Non-numeric value found in column '{col}': {X[col].iloc[0]}")
                        return False
        elif isinstance(X, np.ndarray):
            if self.feature_names and X.shape[1] != len(self.feature_names):
                logger.error(f"Feature dimension mismatch: expected {len(self.feature_names)}, got {X.shape[1]}")
                return False
        
        return True
    
    def preprocess_features(self, X: Union[np.ndarray, pd.DataFrame]) -> np.ndarray:
        """Preprocess input features for the model.
        
        Args:
            X: Input features
            
        Returns:
            Preprocessed features as numpy array
        """
        if isinstance(X, pd.DataFrame):
            # Ensure all columns are in the right order
            if self.feature_names:
                X = X[self.feature_names]
            
            # Convert to numpy array with proper dtype
            X = X.values.astype(np.float32)
        elif isinstance(X, np.ndarray):
            X = X.astype(np.float32)
        
        return X
    
    def get_model_info(self) -> Dict[str, Any]:
        """Get information about the model.
        
        Returns:
            Dictionary with model information
        """
        return {
            "class_name": self.__class__.__name__,
            "model_version": self.model_version,
            "is_trained": self.is_trained,
            "created_at": self.created_at.isoformat(),
            "last_trained_at": self.last_trained_at.isoformat() if self.last_trained_at else None,
            "feature_count": len(self.feature_names),
            "feature_names": self.feature_names,
            "training_metrics": self.training_metrics,
            "model_type": type(self.model).__name__ if self.model else None
        }


class ModelRegistry:
    """Registry for managing different model types."""
    
    _models = {}
    
    @classmethod
    def register(cls, name: str, model_class):
        """Register a model class.
        
        Args:
            name: Name to register the model as
            model_class: Model class to register
        """
        cls._models[name] = model_class
        logger.info(f"Registered model: {name}")
    
    @classmethod
    def get_model_class(cls, name: str):
        """Get a registered model class.
        
        Args:
            name: Name of the model to retrieve
            
        Returns:
            Model class or None if not found
        """
        return cls._models.get(name)
    
    @classmethod
    def list_models(cls) -> List[str]:
        """List all registered model names.
        
        Returns:
            List of model names
        """
        return list(cls._models.keys())
    
    @classmethod
    def create_model(cls, name: str, config: Optional[Dict[str, Any]] = None) -> Optional[BaseModel]:
        """Create an instance of a registered model.
        
        Args:
            name: Name of the model to create
            config: Configuration for the model
            
        Returns:
            Model instance or None if not found
        """
        model_class = cls.get_model_class(name)
        if model_class:
            return model_class(config)
        return None