"""Predictor module for Finance Tracker Platform.

This module contains the core prediction functionality for ML models.
"""

import logging
import numpy as np
import pandas as pd
from typing import Dict, Any, List, Optional, Union, Tuple
from datetime import datetime
import warnings

logger = logging.getLogger(__name__)


class Predictor:
    """Core predictor class for making predictions with trained ML models."""

    def __init__(self, model_loader=None):
        """Initialize the predictor.
        
        Args:
            model_loader: Optional model loader instance
        """
        self.model_loader = model_loader
        self.model = None
        self.model_loaded_at = None
        
        logger.info("Predictor initialized")

    def load_model(self, model_path: str, model_type: Optional[str] = None):
        """Load a model for making predictions.
        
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
               X: Union[np.ndarray, pd.DataFrame, List[Dict[str, Any]]], 
               return_probabilities: bool = False,
               validate_input: bool = True) -> Union[np.ndarray, Tuple[np.ndarray, np.ndarray]]:
        """Make predictions on input data.
        
        Args:
            X: Input features for prediction
            return_probabilities: Whether to return prediction probabilities (for classification)
            validate_input: Whether to validate input data before prediction
            
        Returns:
            Predictions or (predictions, probabilities) if return_probabilities is True
        """
        if self.model is None:
            raise ValueError("Model not loaded. Call load_model() first.")
        
        logger.info(f"Making predictions on {len(X) if hasattr(X, '__len__') else 'unknown'} samples")
        
        # Convert input to appropriate format
        X_processed = self._preprocess_input(X)
        
        if validate_input:
            self._validate_input(X_processed)
        
        # Make predictions
        predictions = self.model.predict(X_processed)
        
        # Return probabilities if requested and available
        if return_probabilities and hasattr(self.model, 'predict_proba'):
            probabilities = self.model.predict_proba(X_processed)
            return predictions, probabilities
        else:
            return predictions

    def predict_single(self, 
                     sample: Union[Dict[str, Any], np.ndarray, pd.Series],
                     return_probabilities: bool = False) -> Union[Any, Tuple[Any, np.ndarray]]:
        """Make prediction on a single sample.
        
        Args:
            sample: Single input sample
            return_probabilities: Whether to return prediction probabilities
            
        Returns:
            Prediction for the sample or (prediction, probabilities) if return_probabilities is True
        """
        if self.model is None:
            raise ValueError("Model not loaded. Call load_model() first.")
        
        logger.info("Making prediction on single sample")
        
        # Convert single sample to appropriate format
        X_single = self._preprocess_single_input(sample)
        
        # Make prediction
        predictions = self.model.predict(X_single)
        prediction = predictions[0]
        
        # Return probabilities if requested and available
        if return_probabilities and hasattr(self.model, 'predict_proba'):
            probabilities = self.model.predict_proba(X_single)[0]
            return prediction, probabilities
        else:
            return prediction

    def predict_with_confidence(self, 
                              X: Union[np.ndarray, pd.DataFrame], 
                              confidence_method: str = 'std_deviation') -> Dict[str, np.ndarray]:
        """Make predictions with confidence estimates.
        
        Args:
            X: Input features for prediction
            confidence_method: Method to calculate confidence ('std_deviation', 'quantile', 'bootstrap')
            
        Returns:
            Dictionary with predictions, confidence intervals, and confidence scores
        """
        if self.model is None:
            raise ValueError("Model not loaded. Call load_model() first.")
        
        logger.info(f"Making predictions with confidence using {confidence_method}")
        
        X_processed = self._preprocess_input(X)
        
        # Base predictions
        predictions = self.model.predict(X_processed)
        
        if confidence_method == 'std_deviation' and hasattr(self.model, 'predict_std'):
            # For models that support uncertainty quantification
            mean_pred, std_pred = self.model.predict_std(X_processed)
            lower_bound = mean_pred - 1.96 * std_pred  # 95% confidence interval
            upper_bound = mean_pred + 1.96 * std_pred
            confidence_scores = 1 / (1 + std_pred)  # Inverse of uncertainty
        elif confidence_method == 'quantile' and hasattr(self.model, 'predict_quantiles'):
            # For quantile regression models
            lower_pred = self.model.predict_quantiles(X_processed, alpha=0.025)
            upper_pred = self.model.predict_quantiles(X_processed, alpha=0.975)
            lower_bound = lower_pred
            upper_bound = upper_pred
            confidence_scores = 1 / (upper_pred - lower_pred)  # Inverse of interval width
        else:
            # Default method: use bootstrap or model variance if available
            # Otherwise, return predictions with placeholder confidence
            lower_bound = predictions.copy()
            upper_bound = predictions.copy()
            confidence_scores = np.ones_like(predictions)  # Default confidence of 1.0
        
        return {
            'predictions': predictions,
            'lower_bound': lower_bound,
            'upper_bound': upper_bound,
            'confidence_scores': confidence_scores
        }

    def explain_prediction(self, 
                         sample: Union[Dict[str, Any], np.ndarray, pd.DataFrame],
                         method: str = 'feature_importance') -> Dict[str, Any]:
        """Explain a prediction by highlighting important features.
        
        Args:
            sample: Input sample to explain
            method: Explanation method ('feature_importance', 'shap', 'lime')
            
        Returns:
            Dictionary with explanation details
        """
        if self.model is None:
            raise ValueError("Model not loaded. Call load_model() first.")
        
        logger.info(f"Explaining prediction using {method}")
        
        X_single = self._preprocess_single_input(sample)
        
        # Get prediction
        prediction = self.model.predict(X_single)[0]
        
        if method == 'feature_importance' and hasattr(self.model, 'feature_importances_'):
            # Use model's built-in feature importances
            feature_importances = self.model.feature_importances_
            feature_names = getattr(self, 'feature_names', [f'feature_{i}' for i in range(len(feature_importances))])
            
            explanations = list(zip(feature_names, feature_importances))
            explanations.sort(key=lambda x: abs(x[1]), reverse=True)  # Sort by importance
            
            explanation_result = {
                'prediction': prediction,
                'method': method,
                'explanations': explanations,
                'top_features': explanations[:5]  # Top 5 most important features
            }
        else:
            # Default explanation - just return the prediction
            explanation_result = {
                'prediction': prediction,
                'method': method,
                'explanations': [],
                'note': f'Method {method} not supported by this model type'
            }
        
        return explanation_result

    def _preprocess_input(self, X: Union[np.ndarray, pd.DataFrame, List[Dict[str, Any]]]) -> np.ndarray:
        """Preprocess input data to the required format.
        
        Args:
            X: Input data in various formats
            
        Returns:
            Processed input as numpy array
        """
        if isinstance(X, pd.DataFrame):
            return X.values
        elif isinstance(X, list) and len(X) > 0 and isinstance(X[0], dict):
            # Convert list of dictionaries to DataFrame then to numpy array
            df = pd.DataFrame(X)
            return df.values
        elif isinstance(X, np.ndarray):
            return X
        else:
            # Try to convert to numpy array
            try:
                return np.array(X)
            except:
                raise ValueError(f"Unable to convert input to numpy array. Got type: {type(X)}")

    def _preprocess_single_input(self, sample: Union[Dict[str, Any], np.ndarray, pd.Series]) -> np.ndarray:
        """Preprocess a single input sample.
        
        Args:
            sample: Single input sample
            
        Returns:
            Processed input as 2D numpy array (with shape [1, n_features])
        """
        if isinstance(sample, dict):
            # Convert dict to DataFrame with single row, then to numpy array
            df = pd.DataFrame([sample])
            return df.values
        elif isinstance(sample, pd.Series):
            # Convert Series to DataFrame with single row, then to numpy array
            df = pd.DataFrame([sample])
            return df.values
        elif isinstance(sample, np.ndarray):
            # Ensure it's 2D with shape [1, n_features]
            if sample.ndim == 1:
                return sample.reshape(1, -1)
            else:
                return sample
        else:
            # Try to convert to numpy array
            arr = np.array(sample)
            if arr.ndim == 1:
                return arr.reshape(1, -1)
            else:
                return arr

    def _validate_input(self, X: np.ndarray) -> bool:
        """Validate input data before making predictions.
        
        Args:
            X: Input data as numpy array
            
        Returns:
            True if valid, raises exception if invalid
        """
        if X.ndim != 2:
            raise ValueError(f"Input must be 2-dimensional. Got {X.ndim} dimensions.")
        
        if X.shape[0] == 0:
            raise ValueError("Input must have at least one sample.")
        
        # Check for infinite or NaN values
        if not np.isfinite(X).all():
            nan_count = np.isnan(X).sum()
            inf_count = np.isinf(X).sum()
            raise ValueError(f"Input contains {nan_count} NaN and {inf_count} infinite values.")
        
        logger.info("Input validation passed")
        return True

    def get_model_info(self) -> Dict[str, Any]:
        """Get information about the loaded model.
        
        Returns:
            Dictionary with model information
        """
        if self.model is None:
            return {'error': 'No model loaded'}
        
        info = {
            'model_type': type(self.model).__name__,
            'loaded_at': self.model_loaded_at.isoformat() if self.model_loaded_at else None,
            'has_predict_proba': hasattr(self.model, 'predict_proba'),
            'has_feature_importance': hasattr(self.model, 'feature_importances_'),
            'can_predict_std': hasattr(self.model, 'predict_std'),
            'can_predict_quantiles': hasattr(self.model, 'predict_quantiles')
        }
        
        # Add model-specific info if available
        if hasattr(self.model, 'n_features_in_'):
            info['n_features'] = self.model.n_features_in_
        
        return info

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

    def reset(self):
        """Reset the predictor to its initial state."""
        self.model = None
        self.model_loaded_at = None
        
        logger.info("Predictor reset to initial state")