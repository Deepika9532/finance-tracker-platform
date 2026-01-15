"""Model Loader module for Finance Tracker Platform.

This module contains the functionality for loading trained ML models.
"""

import logging
import os
import joblib
import pickle
from typing import Dict, Any, Optional, Union
from datetime import datetime
import importlib

logger = logging.getLogger(__name__)


class ModelLoader:
    """Core model loader class for loading trained ML models."""

    def __init__(self):
        """Initialize the model loader."""
        self.loaded_models = {}
        
        logger.info("ModelLoader initialized")

    def load_model(self, model_path: str, model_type: Optional[str] = None) -> Any:
        """Load a trained model from disk.
        
        Args:
            model_path: Path to the saved model
            model_type: Type of model ('joblib', 'pickle', 'sklearn', 'tensorflow', 'pytorch', etc.)
            
        Returns:
            Loaded model object
        """
        logger.info(f"Loading model from {model_path}")
        
        if not os.path.exists(model_path):
            raise FileNotFoundError(f"Model file not found: {model_path}")
        
        # Determine model type if not specified
        if model_type is None:
            model_type = self._detect_model_type(model_path)
        
        # Load model based on type
        if model_type == 'joblib':
            model = self._load_joblib_model(model_path)
        elif model_type == 'pickle':
            model = self._load_pickle_model(model_path)
        elif model_type == 'sklearn':
            model = self._load_sklearn_model(model_path)
        else:
            # Default to joblib for unknown types (most common)
            try:
                model = self._load_joblib_model(model_path)
            except:
                model = self._load_pickle_model(model_path)
        
        # Cache the loaded model
        model_id = os.path.basename(model_path)
        self.loaded_models[model_id] = {
            'model': model,
            'path': model_path,
            'loaded_at': datetime.now(),
            'type': model_type
        }
        
        logger.info(f"Model loaded successfully from {model_path}")
        return model

    def _detect_model_type(self, model_path: str) -> str:
        """Detect model type based on file extension and content.
        
        Args:
            model_path: Path to the model file
            
        Returns:
            Detected model type
        """
        _, ext = os.path.splitext(model_path.lower())
        
        if ext == '.joblib':
            return 'joblib'
        elif ext == '.pkl' or ext == '.pickle':
            return 'pickle'
        elif ext == '.sav':
            return 'sklearn'
        else:
            # Try to determine by attempting to load
            try:
                with open(model_path, 'rb') as f:
                    # Peek at the file content to determine type
                    content = f.read(100)
                    if b'joblib' in content:
                        return 'joblib'
                    else:
                        return 'pickle'  # Default assumption
            except:
                return 'pickle'  # Default fallback

    def _load_joblib_model(self, model_path: str) -> Any:
        """Load a model saved with joblib.
        
        Args:
            model_path: Path to the joblib model file
            
        Returns:
            Loaded model object
        """
        try:
            model = joblib.load(model_path)
            return model
        except Exception as e:
            logger.error(f"Error loading joblib model from {model_path}: {str(e)}")
            raise

    def _load_pickle_model(self, model_path: str) -> Any:
        """Load a model saved with pickle.
        
        Args:
            model_path: Path to the pickle model file
            
        Returns:
            Loaded model object
        """
        try:
            with open(model_path, 'rb') as f:
                model = pickle.load(f)
            return model
        except Exception as e:
            logger.error(f"Error loading pickle model from {model_path}: {str(e)}")
            raise

    def _load_sklearn_model(self, model_path: str) -> Any:
        """Load a sklearn model (specialized handling if needed).
        
        Args:
            model_path: Path to the sklearn model file
            
        Returns:
            Loaded model object
        """
        # Sklearn models are typically saved with joblib or pickle
        # This method can be expanded if specific sklearn handling is needed
        return self._load_joblib_model(model_path)

    def load_model_from_memory(self, model_id: str) -> Any:
        """Load a model that's already cached in memory.
        
        Args:
            model_id: ID of the model to retrieve from cache
            
        Returns:
            Cached model object
        """
        if model_id not in self.loaded_models:
            raise KeyError(f"Model with ID '{model_id}' not found in cache")
        
        logger.info(f"Retrieving model {model_id} from memory cache")
        return self.loaded_models[model_id]['model']

    def get_model_info(self, model_path: str) -> Dict[str, Any]:
        """Get information about a model file without loading it.
        
        Args:
            model_path: Path to the model file
            
        Returns:
            Dictionary with model information
        """
        if not os.path.exists(model_path):
            raise FileNotFoundError(f"Model file not found: {model_path}")
        
        # Get file stats
        stat_info = os.stat(model_path)
        
        info = {
            'file_path': model_path,
            'file_size_bytes': stat_info.st_size,
            'file_size_mb': round(stat_info.st_size / (1024 * 1024), 2),
            'modified_at': datetime.fromtimestamp(stat_info.st_mtime).isoformat(),
            'model_type': self._detect_model_type(model_path),
            'exists': True
        }
        
        # Try to get model metadata if possible
        try:
            # Attempt to peek at the model without fully loading it
            with open(model_path, 'rb') as f:
                # This is a simplified approach - actual implementation would depend on model format
                pass
        except Exception as e:
            logger.warning(f"Could not get detailed model info: {str(e)}")
        
        return info

    def validate_model(self, model: Any) -> bool:
        """Validate that a loaded model has the required methods.
        
        Args:
            model: Model object to validate
            
        Returns:
            True if model is valid, False otherwise
        """
        required_methods = ['predict']
        
        for method in required_methods:
            if not hasattr(model, method):
                logger.error(f"Model missing required method: {method}")
                return False
        
        # Additional validation can be added based on model type
        return True

    def list_cached_models(self) -> Dict[str, Dict[str, Any]]:
        """List all models currently cached in memory.
        
        Returns:
            Dictionary mapping model IDs to their information
        """
        cached_info = {}
        for model_id, model_data in self.loaded_models.items():
            cached_info[model_id] = {
                'path': model_data['path'],
                'type': model_data['type'],
                'loaded_at': model_data['loaded_at'].isoformat(),
                'model_class': type(model_data['model']).__name__
            }
        
        return cached_info

    def clear_cache(self):
        """Clear all cached models from memory."""
        count = len(self.loaded_models)
        self.loaded_models.clear()
        logger.info(f"Cleared {count} models from cache")

    def unload_model(self, model_id: str):
        """Unload a specific model from cache.
        
        Args:
            model_id: ID of the model to unload
        """
        if model_id in self.loaded_models:
            del self.loaded_models[model_id]
            logger.info(f"Unloaded model {model_id} from cache")
        else:
            logger.warning(f"Model {model_id} not found in cache")

    def save_model(self, model: Any, model_path: str, model_type: str = 'joblib'):
        """Save a model to disk.
        
        Args:
            model: Model object to save
            model_path: Path to save the model
            model_type: Type of serialization to use
        """
        logger.info(f"Saving model to {model_path}")
        
        # Create directory if it doesn't exist
        os.makedirs(os.path.dirname(model_path), exist_ok=True)
        
        if model_type == 'joblib':
            joblib.dump(model, model_path)
        elif model_type == 'pickle':
            with open(model_path, 'wb') as f:
                pickle.dump(model, f)
        else:
            # Default to joblib
            joblib.dump(model, model_path)
        
        logger.info(f"Model saved successfully to {model_path}")

    def get_model_dependencies(self, model_path: str) -> List[str]:
        """Get the Python dependencies required by a model file.
        
        Args:
            model_path: Path to the model file
            
        Returns:
            List of required packages
        """
        # This is a simplified implementation
        # A full implementation would analyze the pickled object to determine dependencies
        dependencies = ['numpy', 'pandas']  # Common dependencies
        
        # Add model-type specific dependencies
        model_type = self._detect_model_type(model_path)
        if model_type in ['sklearn']:
            dependencies.append('scikit-learn')
        elif model_type in ['tensorflow', 'keras']:
            dependencies.extend(['tensorflow', 'keras'])
        elif model_type in ['pytorch', 'torch']:
            dependencies.append('torch')
        
        return dependencies