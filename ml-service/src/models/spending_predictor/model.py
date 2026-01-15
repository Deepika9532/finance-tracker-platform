"""Spending predictor model for Finance Tracker Platform."""

from typing import Any, Dict, List, Optional, Union
from datetime import datetime
import numpy as np
import pandas as pd
from sklearn.ensemble import RandomForestRegressor
from sklearn.linear_model import LinearRegression
from sklearn.metrics import mean_squared_error, mean_absolute_error, r2_score

from models.base_model import BaseModel
from config import get_logger

logger = get_logger(__name__)


class SpendingPredictor(BaseModel):
    """Model to predict future spending patterns based on historical data."""
    
    def __init__(self, model_config: Optional[Dict[str, Any]] = None):
        """Initialize spending predictor.
        
        Args:
            model_config: Configuration for the model
        """
        super().__init__(model_config)
        
        # Set default config
        default_config = {
            "model_type": "random_forest",  # Options: random_forest, linear_regression
            "n_estimators": 100,
            "max_depth": 10,
            "random_state": 42,
            "feature_names": [
                "month", "day_of_week", "day_of_month", "quarter",
                "amount", "category_encoded", "merchant_encoded",
                "days_since_last_transaction", "avg_monthly_spending",
                "spending_trend", "seasonality_factor"
            ]
        }
        
        if model_config:
            default_config.update(model_config)
        
        self.model_config = default_config
        
        # Initialize the underlying model based on config
        self._init_model()
        
        logger.info("SpendingPredictor initialized")
    
    def _init_model(self):
        """Initialize the underlying ML model based on configuration."""
        model_type = self.model_config.get("model_type", "random_forest")
        
        if model_type == "random_forest":
            self.model = RandomForestRegressor(
                n_estimators=self.model_config.get("n_estimators", 100),
                max_depth=self.model_config.get("max_depth", 10),
                random_state=self.model_config.get("random_state", 42),
                n_jobs=-1
            )
        elif model_type == "linear_regression":
            self.model = LinearRegression()
        else:
            raise ValueError(f"Unsupported model type: {model_type}")
    
    def train(self, X: Union[np.ndarray, pd.DataFrame], y: Union[np.ndarray, pd.Series], **kwargs) -> Dict[str, Any]:
        """Train the spending prediction model.
        
        Args:
            X: Training features (shape: n_samples, n_features)
            y: Training targets (spending amounts)
            **kwargs: Additional training parameters
            
        Returns:
            Dictionary with training metrics
        """
        try:
            # Validate features
            if not self.validate_features(X):
                raise ValueError("Feature validation failed")
            
            # Preprocess features
            X_processed = self.preprocess_features(X)
            
            # Train the model
            self.model.fit(X_processed, y)
            
            # Update training status
            self.is_trained = True
            self.last_trained_at = datetime.now()
            
            # Calculate training metrics
            y_pred = self.model.predict(X_processed)
            mse = mean_squared_error(y, y_pred)
            mae = mean_absolute_error(y, y_pred)
            r2 = r2_score(y, y_pred)
            
            self.training_metrics = {
                "mse": float(mse),
                "mae": float(mae),
                "r2": float(r2),
                "training_samples": len(y),
                "training_date": self.last_trained_at.isoformat()
            }
            
            logger.info(f"SpendingPredictor trained with MSE: {mse:.4f}, MAE: {mae:.4f}, R²: {r2:.4f}")
            return self.training_metrics
            
        except Exception as e:
            logger.error(f"Error training SpendingPredictor: {str(e)}")
            raise
    
    def predict(self, X: Union[np.ndarray, pd.DataFrame], **kwargs) -> Union[np.ndarray, pd.Series]:
        """Make spending predictions.
        
        Args:
            X: Input features for prediction
            **kwargs: Additional prediction parameters
            
        Returns:
            Predicted spending amounts
        """
        try:
            if not self.is_trained:
                raise ValueError("Model must be trained before making predictions")
            
            # Validate features
            if not self.validate_features(X):
                raise ValueError("Feature validation failed")
            
            # Preprocess features
            X_processed = self.preprocess_features(X)
            
            # Make predictions
            predictions = self.model.predict(X_processed)
            
            logger.info(f"Made {len(predictions)} spending predictions")
            return predictions
            
        except Exception as e:
            logger.error(f"Error making predictions with SpendingPredictor: {str(e)}")
            raise
    
    def evaluate(self, X: Union[np.ndarray, pd.DataFrame], y: Union[np.ndarray, pd.Series], **kwargs) -> Dict[str, Any]:
        """Evaluate the spending prediction model.
        
        Args:
            X: Evaluation features
            y: True spending amounts
            **kwargs: Additional evaluation parameters
            
        Returns:
            Dictionary with evaluation metrics
        """
        try:
            # Make predictions
            y_pred = self.predict(X)
            
            # Calculate metrics
            mse = mean_squared_error(y, y_pred)
            mae = mean_absolute_error(y, y_pred)
            r2 = r2_score(y, y_pred)
            
            evaluation_metrics = {
                "mse": float(mse),
                "mae": float(mae),
                "r2": float(r2),
                "evaluation_samples": len(y),
                "evaluated_at": datetime.now().isoformat()
            }
            
            logger.info(f"SpendingPredictor evaluation - MSE: {mse:.4f}, MAE: {mae:.4f}, R²: {r2:.4f}")
            return evaluation_metrics
            
        except Exception as e:
            logger.error(f"Error evaluating SpendingPredictor: {str(e)}")
            raise
    
    def predict_with_confidence(self, X: Union[np.ndarray, pd.DataFrame], confidence_level: float = 0.95) -> Dict[str, np.ndarray]:
        """Make predictions with confidence intervals.
        
        Args:
            X: Input features for prediction
            confidence_level: Confidence level (between 0 and 1)
            
        Returns:
            Dictionary with predictions, lower_bound, and upper_bound
        """
        if not self.is_trained:
            raise ValueError("Model must be trained before making predictions")
        
        # Validate features
        if not self.validate_features(X):
            raise ValueError("Feature validation failed")
        
        # Preprocess features
        X_processed = self.preprocess_features(X)
        
        # Get predictions
        predictions = self.model.predict(X_processed)
        
        # For Random Forest, we can estimate uncertainty using trees
        if hasattr(self.model, 'estimators_'):
            # Get predictions from each tree to estimate variance
            tree_predictions = np.array([
                tree.predict(X_processed) for tree in self.model.estimators_
            ])
            
            # Calculate standard deviation across trees
            pred_stds = np.std(tree_predictions, axis=0)
            
            # Calculate confidence bounds (assuming normal distribution)
            z_score = 1.96 if confidence_level == 0.95 else 1.645  # Approximate z-score
            lower_bounds = predictions - z_score * pred_stds
            upper_bounds = predictions + z_score * pred_stds
        else:
            # For other models, use a default approach
            # This is a simplified approach - in practice, you might use cross-validation
            # or other methods to estimate prediction intervals
            default_std = np.std(predictions) * 0.1  # 10% of std as default uncertainty
            z_score = 1.96 if confidence_level == 0.95 else 1.645
            lower_bounds = predictions - z_score * default_std
            upper_bounds = predictions + z_score * default_std
        
        return {
            "predictions": predictions,
            "lower_bound": lower_bounds,
            "upper_bound": upper_bounds,
            "confidence_level": confidence_level
        }
    
    def get_feature_importance(self) -> Optional[Dict[str, float]]:
        """Get feature importance for spending prediction.
        
        Returns:
            Dictionary mapping feature names to importance scores
        """
        importance = super().get_feature_importance()
        if importance:
            # Normalize importance scores to sum to 1
            total_importance = sum(importance.values())
            if total_importance > 0:
                normalized_importance = {
                    k: v / total_importance for k, v in importance.items()
                }
                return normalized_importance
        return importance