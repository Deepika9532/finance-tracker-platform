"""Anomaly detector model for Finance Tracker Platform."""

from typing import Any, Dict, List, Optional, Union
from datetime import datetime
import numpy as np
import pandas as pd
from sklearn.ensemble import IsolationForest
from sklearn.neighbors import LocalOutlierFactor
from sklearn.svm import OneClassSVM
from sklearn.preprocessing import StandardScaler
from sklearn.metrics import precision_score, recall_score, f1_score
import warnings

from models.base_model import BaseModel
from config import get_logger

logger = get_logger(__name__)


class AnomalyDetector(BaseModel):
    """Model to detect unusual or suspicious transactions."""
    
    def __init__(self, model_config: Optional[Dict[str, Any]] = None):
        """Initialize anomaly detector.
        
        Args:
            model_config: Configuration for the model
        """
        super().__init__(model_config)
        
        # Set default config
        default_config = {
            "model_type": "isolation_forest",  # Options: isolation_forest, local_outlier_factor, one_class_svm
            "contamination": 0.1,  # Expected proportion of anomalies
            "n_estimators": 100,
            "max_samples": "auto",
            "random_state": 42,
            "feature_names": [
                "amount", "day_of_week", "hour", "merchant_encoded", 
                "days_since_last_transaction", "amount_vs_user_avg",
                "rolling_avg_amount", "transaction_frequency"
            ]
        }
        
        if model_config:
            default_config.update(model_config)
        
        self.model_config = default_config
        
        # Initialize feature scaler
        self.scaler = StandardScaler()
        self.is_scaled = False
        
        # Initialize the underlying model based on config
        self._init_model()
        
        logger.info("AnomalyDetector initialized")
    
    def _init_model(self):
        """Initialize the underlying ML model based on configuration."""
        model_type = self.model_config.get("model_type", "isolation_forest")
        
        if model_type == "isolation_forest":
            self.model = IsolationForest(
                contamination=self.model_config.get("contamination", 0.1),
                n_estimators=self.model_config.get("n_estimators", 100),
                max_samples=self.model_config.get("max_samples", "auto"),
                random_state=self.model_config.get("random_state", 42),
                n_jobs=-1
            )
        elif model_type == "local_outlier_factor":
            self.model = LocalOutlierFactor(
                contamination=self.model_config.get("contamination", 0.1),
                novelty=True  # For using with predict on new data
            )
        elif model_type == "one_class_svm":
            self.model = OneClassSVM(
                nu=self.model_config.get("contamination", 0.1),
                kernel='rbf',
                gamma='scale'
            )
        else:
            raise ValueError(f"Unsupported model type: {model_type}")
    
    def train(self, X: Union[np.ndarray, pd.DataFrame], y: Union[np.ndarray, pd.Series] = None, **kwargs) -> Dict[str, Any]:
        """Train the anomaly detection model.
        
        Args:
            X: Training features (normal transactions)
            y: Labels (ignored for unsupervised anomaly detection)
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
            
            # Scale features
            X_scaled = self.scaler.fit_transform(X_processed)
            self.is_scaled = True
            
            # Train the model
            self.model.fit(X_scaled)
            
            # Update training status
            self.is_trained = True
            self.last_trained_at = datetime.now()
            
            # Calculate training metrics (unsupervised metrics are limited)
            train_predictions = self.model.predict(X_scaled)
            normal_count = np.sum(train_predictions == 1)
            anomaly_count = np.sum(train_predictions == -1)
            
            self.training_metrics = {
                "training_samples": len(X_scaled),
                "normal_samples": int(normal_count),
                "anomaly_samples": int(anomaly_count),
                "anomaly_rate": float(anomaly_count) / len(X_scaled),
                "training_date": self.last_trained_at.isoformat()
            }
            
            logger.info(f"AnomalyDetector trained on {len(X_scaled)} samples, {anomaly_count} anomalies detected")
            return self.training_metrics
            
        except Exception as e:
            logger.error(f"Error training AnomalyDetector: {str(e)}")
            raise
    
    def predict(self, X: Union[np.ndarray, pd.DataFrame], **kwargs) -> Union[np.ndarray, pd.Series]:
        """Detect anomalies in transactions.
        
        Args:
            X: Input features for anomaly detection
            **kwargs: Additional prediction parameters
            
        Returns:
            Anomaly labels (-1 for anomaly, 1 for normal)
        """
        try:
            if not self.is_trained:
                raise ValueError("Model must be trained before making predictions")
            
            # Validate features
            if not self.validate_features(X):
                raise ValueError("Feature validation failed")
            
            # Preprocess features
            X_processed = self.preprocess_features(X)
            
            # Scale features
            if self.is_scaled:
                X_scaled = self.scaler.transform(X_processed)
            else:
                X_scaled = self.scaler.fit_transform(X_processed)
                self.is_scaled = True
            
            # Make predictions
            predictions = self.model.predict(X_scaled)
            
            logger.info(f"Detected anomalies in {len(predictions)} transactions")
            return predictions
            
        except Exception as e:
            logger.error(f"Error making predictions with AnomalyDetector: {str(e)}")
            raise
    
    def predict_proba(self, X: Union[np.ndarray, pd.DataFrame]) -> np.ndarray:
        """Get anomaly scores for each transaction.
        
        Args:
            X: Input features for anomaly detection
            
        Returns:
            Anomaly scores (higher scores indicate more anomalous)
        """
        try:
            if not self.is_trained:
                raise ValueError("Model must be trained before making predictions")
            
            # Preprocess features
            X_processed = self.preprocess_features(X)
            
            # Scale features
            if self.is_scaled:
                X_scaled = self.scaler.transform(X_processed)
            else:
                X_scaled = self.scaler.fit_transform(X_processed)
                self.is_scaled = True
            
            # Get anomaly scores based on model type
            if hasattr(self.model, 'decision_function'):
                scores = self.model.decision_function(X_scaled)
                # Convert to probabilities-like scores (higher = more anomalous)
                # For decision_function, negative values indicate anomalies
                scores = -scores  # Flip sign so higher = more anomalous
            elif hasattr(self.model, 'score_samples'):
                scores = -self.model.score_samples(X_scaled)  # Negative because score is higher for normal
            else:
                # Fallback: use distance to nearest neighbors for LOF
                if isinstance(self.model, LocalOutlierFactor):
                    scores = self.model.negative_outlier_factor_
                else:
                    raise AttributeError("Model does not support score calculation")
            
            return scores
            
        except Exception as e:
            logger.error(f"Error getting anomaly scores: {str(e)}")
            raise
    
    def evaluate(self, X: Union[np.ndarray, pd.DataFrame], y_true: Union[np.ndarray, pd.Series], **kwargs) -> Dict[str, Any]:
        """Evaluate the anomaly detection model.
        
        Args:
            X: Evaluation features
            y_true: True anomaly labels (1 for normal, -1 for anomaly)
            **kwargs: Additional evaluation parameters
            
        Returns:
            Dictionary with evaluation metrics
        """
        try:
            # Make predictions
            y_pred = self.predict(X)
            
            # Calculate metrics
            precision = precision_score(y_true, y_pred, pos_label=-1)
            recall = recall_score(y_true, y_pred, pos_label=-1)
            f1 = f1_score(y_true, y_pred, pos_label=-1)
            
            evaluation_metrics = {
                "precision": float(precision),
                "recall": float(recall),
                "f1_score": float(f1),
                "evaluation_samples": len(y_true),
                "evaluated_at": datetime.now().isoformat()
            }
            
            logger.info(f"AnomalyDetector evaluation - Precision: {precision:.4f}, Recall: {recall:.4f}, F1: {f1:.4f}")
            return evaluation_metrics
            
        except Exception as e:
            logger.error(f"Error evaluating AnomalyDetector: {str(e)}")
            raise
    
    def preprocess_features(self, X: Union[np.ndarray, pd.DataFrame]) -> np.ndarray:
        """Preprocess input features for the model.
        
        Args:
            X: Input features
            
        Returns:
            Preprocessed features as numpy array
        """
        if isinstance(X, pd.DataFrame):
            # Handle missing values
            X = X.fillna(0)
            
            # Ensure all columns are in the right order and convert to numpy array
            X = X.values.astype(np.float32)
        elif isinstance(X, np.ndarray):
            X = X.astype(np.float32)
        
        return X
    
    def get_anomaly_details(self, X: Union[np.ndarray, pd.DataFrame], predictions: np.ndarray) -> List[Dict[str, Any]]:
        """Get detailed information about detected anomalies.
        
        Args:
            X: Input features
            predictions: Anomaly predictions (-1 for anomaly, 1 for normal)
            
        Returns:
            List of dictionaries with anomaly details
        """
        if isinstance(X, pd.DataFrame):
            X_array = X.values
        else:
            X_array = X
        
        anomaly_details = []
        for i, pred in enumerate(predictions):
            if pred == -1:  # Anomaly detected
                anomaly_info = {
                    "transaction_index": i,
                    "is_anomaly": True,
                    "features": X_array[i].tolist() if isinstance(X_array[i], np.ndarray) else list(X_array[i]),
                    "anomaly_score": float(self.predict_proba(X_array[i:i+1])[0])
                }
                anomaly_details.append(anomaly_info)
        
        return anomaly_details


class AnomalyDetectionEngine:
    """Engine for managing multiple anomaly detection approaches."""
    
    def __init__(self, config: Optional[Dict[str, Any]] = None):
        """Initialize anomaly detection engine.
        
        Args:
            config: Configuration for the engine
        """
        self.config = config or {}
        self.detectors = {}
        self.weights = {}
        
        # Initialize multiple detection methods
        self._init_detectors()
        
        logger.info("AnomalyDetectionEngine initialized")
    
    def _init_detectors(self):
        """Initialize multiple anomaly detection models."""
        # Statistical detector (based on amount deviations)
        self.detectors['statistical'] = StatisticalAnomalyDetector()
        
        # Isolation forest detector
        self.detectors['isolation_forest'] = AnomalyDetector({
            'model_type': 'isolation_forest',
            'contamination': 0.1
        })
        
        # Local outlier factor detector
        self.detectors['local_outlier'] = AnomalyDetector({
            'model_type': 'local_outlier_factor',
            'contamination': 0.1
        })
        
        # Set default weights
        self.weights = {
            'statistical': 0.3,
            'isolation_forest': 0.4,
            'local_outlier': 0.3
        }
    
    def train(self, X: pd.DataFrame, y: Optional[pd.Series] = None) -> Dict[str, Any]:
        """Train all detectors.
        
        Args:
            X: Training data
            y: True labels (optional)
            
        Returns:
            Dictionary with training results
        """
        results = {}
        
        for name, detector in self.detectors.items():
            logger.info(f"Training {name} detector")
            try:
                if name == 'statistical':
                    # Statistical detector might not need traditional training
                    results[name] = {"status": "configured", "samples": len(X)}
                else:
                    results[name] = detector.train(X, y)
            except Exception as e:
                logger.error(f"Error training {name} detector: {str(e)}")
                results[name] = {"status": "error", "error": str(e)}
        
        return results
    
    def predict(self, X: pd.DataFrame) -> Dict[str, Any]:
        """Get anomaly predictions from all detectors.
        
        Args:
            X: Input data
            
        Returns:
            Dictionary with predictions from each detector and ensemble result
        """
        predictions = {}
        
        for name, detector in self.detectors.items():
            try:
                if name == 'statistical':
                    # For statistical detector, we might use a different approach
                    pred = self._statistical_detect(X)
                else:
                    pred = detector.predict(X)
                
                predictions[name] = pred
            except Exception as e:
                logger.error(f"Error predicting with {name} detector: {str(e)}")
                predictions[name] = np.array([1] * len(X))  # Default to normal
        
        # Ensemble prediction using weighted voting
        ensemble_pred = self._ensemble_predict(predictions)
        predictions['ensemble'] = ensemble_pred
        
        return predictions
    
    def _statistical_detect(self, X: pd.DataFrame) -> np.ndarray:
        """Statistical anomaly detection based on amount deviations.
        
        Args:
            X: Input data
            
        Returns:
            Anomaly predictions
        """
        if 'amount' not in X.columns:
            return np.array([1] * len(X))  # Default to normal
        
        # Calculate z-scores for amounts
        mean_amount = X['amount'].mean()
        std_amount = X['amount'].std()
        
        if std_amount == 0:
            return np.array([1] * len(X))  # All values are the same
        
        z_scores = np.abs((X['amount'] - mean_amount) / std_amount)
        
        # Flag as anomaly if z-score > 3 (or configurable threshold)
        threshold = self.config.get('statistical_threshold', 3.0)
        anomalies = z_scores > threshold
        
        # Convert boolean to -1 (anomaly) and 1 (normal)
        result = np.where(anomalies, -1, 1)
        return result
    
    def _ensemble_predict(self, predictions: Dict[str, np.ndarray]) -> np.ndarray:
        """Combine predictions from multiple detectors using weighted voting.
        
        Args:
            predictions: Dictionary of predictions from each detector
            
        Returns:
            Ensemble predictions
        """
        if not predictions:
            return np.array([])
        
        # Get prediction arrays
        pred_arrays = [predictions[name] for name in predictions.keys() if name != 'ensemble']
        names = [name for name in predictions.keys() if name != 'ensemble']
        
        if not pred_arrays:
            return np.array([])
        
        # Convert to binary: -1 (anomaly) becomes 1, 1 (normal) becomes 0
        binary_preds = []
        for pred in pred_arrays:
            binary_pred = (pred == -1).astype(int)  # 1 for anomaly, 0 for normal
            binary_preds.append(binary_pred)
        
        # Weighted voting
        weighted_votes = np.zeros_like(binary_preds[0], dtype=float)
        
        for i, (name, binary_pred) in enumerate(zip(names, binary_preds)):
            weight = self.weights.get(name, 1.0 / len(names))  # Default equal weight
            weighted_votes += binary_pred * weight
        
        # Threshold for ensemble decision (more than 50% of weighted votes)
        ensemble_pred = np.where(weighted_votes > 0.5, -1, 1)
        
        return ensemble_pred


class StatisticalAnomalyDetector:
    """Simple statistical anomaly detector based on thresholding."""
    
    def __init__(self, threshold_multiplier: float = 3.0):
        """Initialize statistical detector.
        
        Args:
            threshold_multiplier: Multiplier for standard deviation threshold
        """
        self.threshold_multiplier = threshold_multiplier
        self.stats_calculated = False
        self.mean_val = None
        self.std_val = None
    
    def detect(self, values: np.ndarray) -> np.ndarray:
        """Detect anomalies based on statistical thresholds.
        
        Args:
            values: Values to check for anomalies
            
        Returns:
            Anomaly labels (-1 for anomaly, 1 for normal)
        """
        if len(values) == 0:
            return np.array([])
        
        mean_val = np.mean(values)
        std_val = np.std(values)
        
        if std_val == 0:
            return np.ones(len(values))  # All values are the same
        
        # Calculate z-scores
        z_scores = np.abs((values - mean_val) / std_val)
        
        # Flag as anomaly if z-score exceeds threshold
        anomalies = z_scores > self.threshold_multiplier
        result = np.where(anomalies, -1, 1)
        
        return result