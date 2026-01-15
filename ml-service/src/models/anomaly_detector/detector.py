"""Anomaly detection engine for Finance Tracker Platform."""

from typing import Any, Dict, List, Optional, Union
import numpy as np
import pandas as pd
from datetime import datetime, timedelta
from sklearn.ensemble import IsolationForest
from sklearn.preprocessing import StandardScaler
from sklearn.neighbors import LocalOutlierFactor
import warnings

from config import get_logger

logger = get_logger(__name__)


class AnomalyDetectionEngine:
    """Advanced anomaly detection engine for financial transactions."""
    
    def __init__(self, config: Optional[Dict[str, Any]] = None):
        """Initialize anomaly detection engine.
        
        Args:
            config: Configuration for the detection engine
        """
        self.config = config or {}
        self.models = {}
        self.scalers = {}
        self.feature_stats = {}
        self.is_fitted = False
        
        # Detection parameters
        self.contamination = self.config.get('contamination', 0.1)
        self.normal_threshold = self.config.get('normal_threshold', 0.5)
        self.anomaly_threshold = self.config.get('anomaly_threshold', 0.8)
        
        # Initialize detection models
        self._init_models()
        
        logger.info("AnomalyDetectionEngine initialized")
    
    def _init_models(self):
        """Initialize multiple anomaly detection models."""
        # Isolation Forest - good for multivariate anomalies
        self.models['isolation_forest'] = IsolationForest(
            contamination=self.contamination,
            random_state=self.config.get('random_state', 42),
            n_estimators=self.config.get('n_estimators', 100)
        )
        
        # Local Outlier Factor - good for local density anomalies
        self.models['local_outlier'] = LocalOutlierFactor(
            contamination=self.contamination,
            novelty=True  # Allows for prediction on new data
        )
        
        # Initialize scalers for each model
        for model_name in self.models.keys():
            self.scalers[model_name] = StandardScaler()
        
        logger.info(f"Initialized models: {list(self.models.keys())}")
    
    def fit(self, df: pd.DataFrame) -> 'AnomalyDetectionEngine':
        """Fit the anomaly detection engine on training data.
        
        Args:
            df: Training dataframe with transaction data
            
        Returns:
            Self for chaining
        """
        # Prepare features for anomaly detection
        X = self._prepare_features(df)
        
        # Calculate feature statistics
        self._calculate_feature_stats(X)
        
        # Fit each model
        for model_name, model in self.models.items():
            logger.info(f"Fitting {model_name} model")
            
            # Scale features
            X_scaled = self.scalers[model_name].fit_transform(X)
            
            # Fit the model
            model.fit(X_scaled)
        
        self.is_fitted = True
        logger.info(f"AnomalyDetectionEngine fitted on {len(df)} samples")
        return self
    
    def detect_anomalies(self, df: pd.DataFrame) -> pd.DataFrame:
        """Detect anomalies in transaction data.
        
        Args:
            df: Dataframe with transaction data
            
        Returns:
            Dataframe with anomaly scores and labels
        """
        if not self.is_fitted:
            raise ValueError("AnomalyDetectionEngine must be fitted before detection")
        
        # Prepare features
        X = self._prepare_features(df)
        
        # Get anomaly scores from each model
        results = df.copy()
        
        for model_name, model in self.models.items():
            # Scale features
            X_scaled = self.scalers[model_name].transform(X)
            
            # Get predictions and scores
            if model_name == 'isolation_forest':
                # For Isolation Forest, decision_function gives anomaly scores
                anomaly_scores = -model.decision_function(X_scaled)  # Negative because IF has inverted scores
                predictions = model.predict(X_scaled)
            elif model_name == 'local_outlier':
                # For LOF, use negative outlier factor
                anomaly_scores = -model.negative_outlier_factor_
                # Convert to predictions based on threshold
                predictions = np.where(anomaly_scores > np.percentile(anomaly_scores, (1-self.contamination)*100), 1, -1)
            
            # Add results to dataframe
            results[f'{model_name}_anomaly_score'] = anomaly_scores
            results[f'{model_name}_prediction'] = predictions
        
        # Calculate ensemble score
        ensemble_score = self._calculate_ensemble_score(results)
        results['ensemble_anomaly_score'] = ensemble_score
        
        # Calculate final anomaly label based on ensemble
        results['is_anomaly'] = np.where(ensemble_score > self.anomaly_threshold, True, False)
        
        # Add anomaly type classification
        results['anomaly_type'] = self._classify_anomaly_type(results)
        
        return results
    
    def _prepare_features(self, df: pd.DataFrame) -> np.ndarray:
        """Prepare features for anomaly detection.
        
        Args:
            df: Input dataframe
            
        Returns:
            Feature matrix as numpy array
        """
        df_features = df.copy()
        
        # Add temporal features if date column exists
        if 'date' in df_features.columns:
            df_features['date'] = pd.to_datetime(df_features['date'])
            df_features['hour'] = df_features['date'].dt.hour
            df_features['day_of_week'] = df_features['date'].dt.dayofweek
            df_features['day_of_month'] = df_features['date'].dt.day
            df_features['month'] = df_features['date'].dt.month
            df_features['is_weekend'] = (df_features['day_of_week'] >= 5).astype(int)
        
        # Add amount-based features
        if 'amount' in df_features.columns:
            # Log transform for skewed distributions
            df_features['amount_log'] = np.log1p(df_features['amount'])
            
            # Compare to user's average
            if 'user_id' in df_features.columns:
                user_avg = df_features.groupby('user_id')['amount'].transform('mean')
                df_features['amount_vs_avg'] = df_features['amount'] / (user_avg + 1e-8)
        
        # Add frequency features if user_id exists
        if 'user_id' in df_features.columns:
            # Count transactions per user per time period
            df_features['daily_transaction_count'] = df_features.groupby(
                ['user_id', df_features['date'].dt.date]
            ).cumcount() + 1
        
        # Select only numerical features for anomaly detection
        numerical_features = df_features.select_dtypes(include=[np.number]).columns.tolist()
        X = df_features[numerical_features].fillna(0).values
        
        return X.astype(np.float32)
    
    def _calculate_feature_stats(self, X: np.ndarray):
        """Calculate statistics for features.
        
        Args:
            X: Feature matrix
        """
        self.feature_stats = {
            'mean': np.mean(X, axis=0),
            'std': np.std(X, axis=0),
            'min': np.min(X, axis=0),
            'max': np.max(X, axis=0)
        }
    
    def _calculate_ensemble_score(self, results: pd.DataFrame) -> np.ndarray:
        """Calculate ensemble anomaly score from multiple models.
        
        Args:
            results: Dataframe with individual model results
            
        Returns:
            Ensemble anomaly scores
        """
        # Get all anomaly scores from different models
        score_cols = [col for col in results.columns if col.endswith('_anomaly_score')]
        
        if not score_cols:
            return np.zeros(len(results))
        
        # Normalize scores to 0-1 range
        normalized_scores = []
        for col in score_cols:
            scores = results[col].values
            # Normalize using min-max scaling
            min_score, max_score = np.min(scores), np.max(scores)
            if max_score != min_score:
                norm_scores = (scores - min_score) / (max_score - min_score)
            else:
                norm_scores = np.zeros_like(scores)
            normalized_scores.append(norm_scores)
        
        # Average the normalized scores
        ensemble_scores = np.mean(normalized_scores, axis=0)
        
        return ensemble_scores
    
    def _classify_anomaly_type(self, results: pd.DataFrame) -> pd.Series:
        """Classify the type of anomaly detected.
        
        Args:
            results: Dataframe with anomaly detection results
            
        Returns:
            Series with anomaly type classifications
        """
        def classify_row(row):
            if not row['is_anomaly']:
                return 'normal'
            
            # Check for amount-related anomalies
            if 'amount' in results.columns:
                if row['amount'] > 2 * self.feature_stats['mean'][results.columns.get_loc('amount')] + \
                   2 * self.feature_stats['std'][results.columns.get_loc('amount')]:
                    return 'unusual_amount'
            
            # Check for temporal anomalies
            if 'hour' in results.columns:
                # Unusual time (e.g., very late night)
                if row['hour'] < 6 or row['hour'] > 23:
                    return 'unusual_time'
            
            # Check for frequency anomalies
            if 'daily_transaction_count' in results.columns:
                if row['daily_transaction_count'] > 10:  # Very high frequency
                    return 'high_frequency'
            
            # Default to general anomaly
            return 'general_anomaly'
        
        return results.apply(classify_row, axis=1)
    
    def get_anomaly_report(self, df: pd.DataFrame) -> Dict[str, Any]:
        """Generate a comprehensive anomaly detection report.
        
        Args:
            df: Dataframe with transaction data
            
        Returns:
            Dictionary with anomaly detection report
        """
        results = self.detect_anomalies(df)
        
        anomaly_count = results['is_anomaly'].sum()
        total_count = len(results)
        
        report = {
            "total_transactions": total_count,
            "anomalous_transactions": int(anomaly_count),
            "anomaly_rate": float(anomaly_count) / total_count if total_count > 0 else 0,
            "detection_timestamp": datetime.now().isoformat(),
            "model_performance": {},
            "anomaly_types": results['anomaly_type'].value_counts().to_dict(),
            "top_anomalies": self._get_top_anomalies(results)
        }
        
        return report
    
    def _get_top_anomalies(self, results: pd.DataFrame, n: int = 10) -> List[Dict[str, Any]]:
        """Get the top N most anomalous transactions.
        
        Args:
            results: Dataframe with anomaly detection results
            n: Number of top anomalies to return
            
        Returns:
            List of top anomalies with details
        """
        # Sort by ensemble score in descending order
        sorted_results = results.sort_values('ensemble_anomaly_score', ascending=False)
        
        top_anomalies = []
        for idx, row in sorted_results.head(n).iterrows():
            anomaly_info = {
                "index": idx,
                "anomaly_score": float(row['ensemble_anomaly_score']),
                "is_anomaly": bool(row['is_anomaly']),
                "anomaly_type": row['anomaly_type'],
                "details": {col: row[col] for col in results.columns if col not in 
                           ['ensemble_anomaly_score', 'is_anomaly', 'anomaly_type']}
            }
            top_anomalies.append(anomaly_info)
        
        return top_anomalies
    
    def update_thresholds(self, contamination: Optional[float] = None, 
                         anomaly_threshold: Optional[float] = None):
        """Update anomaly detection thresholds.
        
        Args:
            contamination: New contamination rate
            anomaly_threshold: New anomaly threshold
        """
        if contamination is not None:
            self.contamination = contamination
        if anomaly_threshold is not None:
            self.anomaly_threshold = anomaly_threshold
        
        logger.info(f"Thresholds updated - contamination: {self.contamination}, anomaly_threshold: {self.anomaly_threshold}")
    
    def reset(self):
        """Reset the anomaly detection engine."""
        self.models = {}
        self.scalers = {}
        self.feature_stats = {}
        self.is_fitted = False
        
        # Reinitialize models
        self._init_models()
        logger.info("AnomalyDetectionEngine reset")