"""Online Predictor module for Finance Tracker Platform.

This module contains the functionality for making real-time predictions.
"""

import logging
import numpy as np
import pandas as pd
from typing import Dict, Any, List, Optional, Union, Callable
from datetime import datetime, timedelta
import asyncio
import threading
import queue
from concurrent.futures import ThreadPoolExecutor
import time
import warnings

logger = logging.getLogger(__name__)


class OnlinePredictor:
    """Core online predictor class for real-time predictions."""

    def __init__(self, model_loader=None, cache_size: int = 1000):
        """Initialize the online predictor.
        
        Args:
            model_loader: Optional model loader instance
            cache_size: Size of the prediction cache
        """
        self.model_loader = model_loader
        self.model = None
        self.model_loaded_at = None
        
        # Caching
        self.cache_size = cache_size
        self.prediction_cache = {}
        self.cache_order = []  # Track order for LRU eviction
        
        # Threading and async
        self.executor = ThreadPoolExecutor(max_workers=4)
        self.lock = threading.Lock()
        
        # Performance tracking
        self.prediction_times = []
        self.last_prediction_time = None
        
        logger.info(f"OnlinePredictor initialized with cache_size={cache_size}")

    def load_model(self, model_path: str, model_type: Optional[str] = None):
        """Load a model for making online predictions.
        
        Args:
            model_path: Path to the saved model
            model_type: Type of model to load
        """
        logger.info(f"Loading model from {model_path}")
        
        if self.model_loader:
            self.model = self.model_loader.load_model(model_path, model_type)
        else:
            # Fallback to direct loading if no model loader provided
            import joblib
            self.model = joblib.load(model_path)
        
        self.model_loaded_at = datetime.now()
        logger.info(f"Model loaded successfully at {self.model_loaded_at}")

    def set_model(self, model: Any):
        """Set a model directly.
        
        Args:
            model: Trained model instance
        """
        logger.info("Setting model directly")
        self.model = model
        self.model_loaded_at = datetime.now()
        logger.info(f"Model set successfully at {self.model_loaded_at}")

    def predict(self, 
               X: Union[np.ndarray, pd.DataFrame, Dict[str, Any]], 
               use_cache: bool = True,
               return_metadata: bool = False) -> Union[np.ndarray, Tuple[np.ndarray, Dict[str, Any]]]:
        """Make a real-time prediction.
        
        Args:
            X: Input features for prediction
            use_cache: Whether to use cached predictions
            return_metadata: Whether to return prediction metadata
            
        Returns:
            Predictions or (predictions, metadata) if return_metadata is True
        """
        if self.model is None:
            raise ValueError("Model not loaded. Call load_model() first.")
        
        start_time = time.time()
        
        # Convert input to consistent format
        X_processed = self._preprocess_input(X)
        
        # Create cache key
        cache_key = self._create_cache_key(X_processed)
        
        # Check cache if enabled
        if use_cache:
            with self.lock:
                if cache_key in self.prediction_cache:
                    predictions = self.prediction_cache[cache_key]
                    self._update_cache_order(cache_key)
                    
                    prediction_time = time.time() - start_time
                    self._track_prediction_time(prediction_time)
                    
                    if return_metadata:
                        metadata = self._create_prediction_metadata(prediction_time, cached=True)
                        return predictions, metadata
                    else:
                        return predictions
        
        # Make actual prediction
        predictions = self.model.predict(X_processed)
        
        # Update cache if enabled
        if use_cache:
            with self.lock:
                self._add_to_cache(cache_key, predictions)
        
        prediction_time = time.time() - start_time
        self._track_prediction_time(prediction_time)
        
        if return_metadata:
            metadata = self._create_prediction_metadata(prediction_time, cached=False)
            return predictions, metadata
        else:
            return predictions

    def predict_async(self, 
                     X: Union[np.ndarray, pd.DataFrame, Dict[str, Any]],
                     callback: Optional[Callable] = None) -> asyncio.Future:
        """Make an asynchronous prediction.
        
        Args:
            X: Input features for prediction
            callback: Optional callback function to call with results
            
        Returns:
            Future object for the prediction result
        """
        if self.model is None:
            raise ValueError("Model not loaded. Call load_model() first.")
        
        # Submit prediction to thread pool
        future = self.executor.submit(self.predict, X, use_cache=True, return_metadata=False)
        
        if callback:
            def on_complete(fut):
                result = fut.result()
                callback(result)
            
            future.add_done_callback(on_complete)
        
        return future

    def predict_stream(self, 
                     data_stream: List[Union[np.ndarray, pd.DataFrame, Dict[str, Any]]],
                     max_concurrent: int = 5) -> List[np.ndarray]:
        """Make predictions on a stream of data concurrently.
        
        Args:
            data_stream: List of input samples to predict
            max_concurrent: Maximum number of concurrent predictions
            
        Returns:
            List of predictions
        """
        if self.model is None:
            raise ValueError("Model not loaded. Call load_model() first.")
        
        predictions = [None] * len(data_stream)
        
        # Process in batches to limit concurrency
        for i in range(0, len(data_stream), max_concurrent):
            batch_end = min(i + max_concurrent, len(data_stream))
            batch_futures = []
            
            # Submit batch to executor
            for j in range(i, batch_end):
                future = self.executor.submit(self.predict, data_stream[j], use_cache=True, return_metadata=False)
                batch_futures.append((j, future))
            
            # Collect results
            for j, future in batch_futures:
                predictions[j] = future.result()
        
        return predictions

    def warm_up(self, X_sample: Union[np.ndarray, pd.DataFrame]):
        """Warm up the model by making a prediction on sample data.
        
        Args:
            X_sample: Sample input to use for warming up
        """
        logger.info("Warming up model with sample prediction")
        
        try:
            # Make a prediction to initialize any lazy components
            _ = self.predict(X_sample)
            logger.info("Model warmed up successfully")
        except Exception as e:
            logger.warning(f"Model warm-up failed: {str(e)}")

    def get_prediction_latency(self) -> Dict[str, float]:
        """Get prediction latency statistics.
        
        Returns:
            Dictionary with latency statistics
        """
        if not self.prediction_times:
            return {'error': 'No predictions made yet'}
        
        latencies = np.array(self.prediction_times)
        
        stats = {
            'mean_latency_ms': float(np.mean(latencies) * 1000),
            'median_latency_ms': float(np.median(latencies) * 1000),
            'min_latency_ms': float(np.min(latencies) * 1000),
            'max_latency_ms': float(np.max(latencies) * 1000),
            'p95_latency_ms': float(np.percentile(latencies, 95) * 1000),
            'p99_latency_ms': float(np.percentile(latencies, 99) * 1000),
            'total_predictions': len(self.prediction_times),
            'last_prediction_time': self.last_prediction_time.isoformat() if self.last_prediction_time else None
        }
        
        return stats

    def clear_cache(self):
        """Clear the prediction cache."""
        with self.lock:
            self.prediction_cache.clear()
            self.cache_order.clear()
        
        logger.info("Prediction cache cleared")

    def get_cache_stats(self) -> Dict[str, Any]:
        """Get cache statistics.
        
        Returns:
            Dictionary with cache statistics
        """
        with self.lock:
            stats = {
                'cache_size': len(self.prediction_cache),
                'max_cache_size': self.cache_size,
                'cache_utilization': len(self.prediction_cache) / self.cache_size if self.cache_size > 0 else 0,
                'cache_keys': list(self.prediction_cache.keys())
            }
        
        return stats

    def _preprocess_input(self, X: Union[np.ndarray, pd.DataFrame, Dict[str, Any]]) -> np.ndarray:
        """Preprocess input data to the required format.
        
        Args:
            X: Input data in various formats
            
        Returns:
            Processed input as numpy array
        """
        if isinstance(X, dict):
            # Convert dict to DataFrame with single row, then to numpy array
            df = pd.DataFrame([X])
            return df.values
        elif isinstance(X, pd.DataFrame):
            return X.values
        elif isinstance(X, np.ndarray):
            # Ensure it's 2D
            if X.ndim == 1:
                return X.reshape(1, -1)
            else:
                return X
        else:
            # Try to convert to numpy array
            arr = np.array(X)
            if arr.ndim == 1:
                return arr.reshape(1, -1)
            else:
                return arr

    def _create_cache_key(self, X: np.ndarray) -> str:
        """Create a cache key for the input data.
        
        Args:
            X: Input data as numpy array
            
        Returns:
            String cache key
        """
        # Create a hash of the input data
        import hashlib
        # Convert to bytes for hashing
        data_bytes = X.tobytes()
        return hashlib.md5(data_bytes).hexdigest()

    def _add_to_cache(self, key: str, predictions: np.ndarray):
        """Add a prediction to the cache.
        
        Args:
            key: Cache key
            predictions: Prediction results
        """
        # Evict oldest entry if cache is full
        if len(self.prediction_cache) >= self.cache_size:
            oldest_key = self.cache_order.pop(0)
            del self.prediction_cache[oldest_key]
        
        # Add new entry
        self.prediction_cache[key] = predictions
        self.cache_order.append(key)

    def _update_cache_order(self, key: str):
        """Update the cache order when a key is accessed.
        
        Args:
            key: Accessed cache key
        """
        # Move key to end (most recently used)
        self.cache_order.remove(key)
        self.cache_order.append(key)

    def _track_prediction_time(self, prediction_time: float):
        """Track prediction time for performance monitoring.
        
        Args:
            prediction_time: Time taken for prediction in seconds
        """
        self.prediction_times.append(prediction_time)
        
        # Keep only last 1000 measurements to prevent memory issues
        if len(self.prediction_times) > 1000:
            self.prediction_times = self.prediction_times[-1000:]
        
        self.last_prediction_time = datetime.now()

    def _create_prediction_metadata(self, prediction_time: float, cached: bool) -> Dict[str, Any]:
        """Create metadata for a prediction.
        
        Args:
            prediction_time: Time taken for prediction
            cached: Whether the result was from cache
            
        Returns:
            Dictionary with prediction metadata
        """
        return {
            'prediction_time_ms': prediction_time * 1000,
            'cached': cached,
            'timestamp': datetime.now().isoformat(),
            'model_type': type(self.model).__name__ if self.model else 'unknown'
        }

    def health_check(self) -> Dict[str, Any]:
        """Perform a health check on the predictor.
        
        Returns:
            Dictionary with health status
        """
        status = {
            'healthy': True,
            'model_loaded': self.model is not None,
            'last_prediction_time': self.last_prediction_time.isoformat() if self.last_prediction_time else None,
            'prediction_count': len(self.prediction_times),
            'cache_stats': self.get_cache_stats(),
            'latency_stats': self.get_prediction_latency(),
            'timestamp': datetime.now().isoformat()
        }
        
        # Mark as unhealthy if no model is loaded
        if not status['model_loaded']:
            status['healthy'] = False
            status['error'] = 'No model loaded'
        
        # Mark as unhealthy if no predictions have been made
        if status['prediction_count'] == 0:
            status['healthy'] = False
            status['warning'] = 'No predictions made yet'
        
        return status

    def predict_with_timeout(self, 
                           X: Union[np.ndarray, pd.DataFrame, Dict[str, Any]], 
                           timeout: float = 1.0) -> Union[np.ndarray, None]:
        """Make a prediction with a timeout.
        
        Args:
            X: Input features for prediction
            timeout: Maximum time to wait for prediction in seconds
            
        Returns:
            Predictions or None if timeout occurs
        """
        if self.model is None:
            raise ValueError("Model not loaded. Call load_model() first.")
        
        # Submit prediction to executor
        future = self.executor.submit(self.predict, X, use_cache=True, return_metadata=False)
        
        try:
            result = future.result(timeout=timeout)
            return result
        except Exception as e:
            logger.warning(f"Prediction timed out after {timeout}s: {str(e)}")
            return None

    def batch_predict_optimized(self, 
                              X: Union[np.ndarray, pd.DataFrame],
                              batch_size: int = 32) -> np.ndarray:
        """Make optimized batch predictions for online serving.
        
        Args:
            X: Input features for prediction
            batch_size: Size of each mini-batch
            
        Returns:
            Predictions for all samples
        """
        if self.model is None:
            raise ValueError("Model not loaded. Call load_model() first.")
        
        if isinstance(X, pd.DataFrame):
            X = X.values
        
        total_samples = len(X)
        predictions = np.empty(total_samples, dtype=object if hasattr(self.model, 'predict') else float)
        
        # Process in mini-batches for online optimization
        for i in range(0, total_samples, batch_size):
            end_idx = min(i + batch_size, total_samples)
            batch_X = X[i:end_idx]
            
            # Make batch prediction
            batch_predictions = self.model.predict(batch_X)
            predictions[i:end_idx] = batch_predictions
        
        return predictions

    def reset(self):
        """Reset the online predictor to its initial state."""
        self.model = None
        self.model_loaded_at = None
        
        # Clear caches and stats
        self.prediction_cache.clear()
        self.cache_order.clear()
        self.prediction_times.clear()
        self.last_prediction_time = None
        
        logger.info("OnlinePredictor reset to initial state")