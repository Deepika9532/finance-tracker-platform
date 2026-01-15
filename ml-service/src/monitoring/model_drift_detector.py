"""Model Drift Detector module for Finance Tracker Platform.

This module contains the functionality for detecting model drift.
"""

import logging
import numpy as np
import pandas as pd
from typing import Dict, Any, List, Optional, Union
from datetime import datetime
import warnings
from sklearn.metrics import accuracy_score, mean_squared_error
from sklearn.ensemble import RandomForestRegressor
import json
import os

logger = logging.getLogger(__name__)


class ModelDriftDetector:
    """Core model drift detector class for monitoring model performance degradation."""

    def __init__(self, 
                 performance_window: int = 1000,
                 drift_threshold: float = 0.05,
                 min_samples_for_detection: int = 50):
        """Initialize the model drift detector.
        
        Args:
            performance_window: Number of recent predictions to consider for drift detection
            drift_threshold: Threshold for detecting performance degradation
            min_samples_for_detection: Minimum samples required for drift detection
        """
        self.performance_window = performance_window
        self.drift_threshold = drift_threshold
        self.min_samples_for_detection = min_samples_for_detection
        
        # Storage for model predictions and actuals
        self.predictions_history = {}
        self.actuals_history = {}
        self.features_history = {}
        self.drift_scores = {}
        self.drift_history = {}
        
        logger.info(f"ModelDriftDetector initialized with window={performance_window}, threshold={drift_threshold}")

    def update_predictions(self, 
                         model_id: str,
                         predictions: Union[np.ndarray, List],
                         actuals: Union[np.ndarray, List],
                         features: Optional[Union[np.ndarray, pd.DataFrame]] = None):
        """Update the detector with new predictions and actuals.
        
        Args:
            model_id: ID of the model
            predictions: Model predictions
            actuals: Actual values
            features: Input features (optional, for feature-based drift detection)
        """
        logger.info(f"Updating predictions for model {model_id}")
        
        # Convert to numpy arrays
        predictions = np.array(predictions)
        actuals = np.array(actuals)
        
        # Initialize history for this model if not present
        if model_id not in self.predictions_history:
            self.predictions_history[model_id] = []
            self.actuals_history[model_id] = []
            self.features_history[model_id] = []
        
        # Add new data to history
        self.predictions_history[model_id].extend(predictions)
        self.actuals_history[model_id].extend(actuals)
        
        # Store features if provided
        if features is not None:
            if isinstance(features, pd.DataFrame):
                features = features.values
            self.features_history[model_id].extend(features)
        
        # Trim history to maintain window size
        self._trim_history(model_id)
        
        logger.info(f"Updated predictions for model {model_id}. Total samples: {len(self.predictions_history[model_id])}")

    def _trim_history(self, model_id: str):
        """Trim the history to maintain the window size.
        
        Args:
            model_id: ID of the model
        """
        if len(self.predictions_history[model_id]) > self.performance_window:
            # Keep only the most recent samples
            start_idx = len(self.predictions_history[model_id]) - self.performance_window
            self.predictions_history[model_id] = self.predictions_history[model_id][start_idx:]
            self.actuals_history[model_id] = self.actuals_history[model_id][start_idx:]
            if self.features_history[model_id]:
                self.features_history[model_id] = self.features_history[model_id][start_idx:]

    def detect_drift(self, model_id: str, 
                     metric: str = 'auto',
                     window_size: Optional[int] = None) -> Dict[str, Any]:
        """Detect model drift based on performance degradation.
        
        Args:
            model_id: ID of the model
            metric: Performance metric to use ('accuracy', 'mse', 'mae', 'auto')
            window_size: Specific window size to use (optional, defaults to instance setting)
            
        Returns:
            Dictionary with drift detection results
        """
        if model_id not in self.predictions_history:
            raise ValueError(f"No prediction history found for model {model_id}")
        
        if len(self.predictions_history[model_id]) < self.min_samples_for_detection:
            return {
                'model_id': model_id,
                'drift_detected': False,
                'drift_score': 0.0,
                'error': 'Insufficient samples for drift detection',
                'sample_size': len(self.predictions_history[model_id])
            }
        
        logger.info(f"Detecting drift for model {model_id}")
        
        # Convert to numpy arrays
        predictions = np.array(self.predictions_history[model_id])
        actuals = np.array(self.actuals_history[model_id])
        
        # Determine problem type and metric
        is_classification = len(np.unique(actuals)) / len(actuals) < 0.05
        if metric == 'auto':
            metric = 'accuracy' if is_classification else 'mse'
        
        # Calculate current performance
        if metric == 'accuracy':
            current_performance = float(accuracy_score(actuals, predictions))
        elif metric == 'mse':
            current_performance = float(mean_squared_error(actuals, predictions))
        elif metric == 'mae':
            from sklearn.metrics import mean_absolute_error
            current_performance = float(mean_absolute_error(actuals, predictions))
        else:
            raise ValueError(f"Unknown metric: {metric}")
        
        # Calculate performance over time windows
        window_size = window_size or min(self.performance_window // 4, len(predictions) // 2)
        if window_size < 10:
            window_size = min(10, len(predictions))
        
        if len(predictions) < 2 * window_size:
            return {
                'model_id': model_id,
                'drift_detected': False,
                'drift_score': 0.0,
                'error': 'Insufficient samples for window-based comparison',
                'sample_size': len(predictions)
            }
        
        # Calculate recent and historical performance
        recent_predictions = predictions[-window_size:]
        recent_actuals = actuals[-window_size:]
        
        historical_predictions = predictions[-2*window_size:-window_size]
        historical_actuals = actuals[-2*window_size:-window_size]
        
        # Calculate performance for recent and historical periods
        if metric == 'accuracy':
            recent_perf = float(accuracy_score(recent_actuals, recent_predictions))
            historical_perf = float(accuracy_score(historical_actuals, historical_predictions))
        elif metric == 'mse':
            recent_perf = float(mean_squared_error(recent_actuals, recent_predictions))
            historical_perf = float(mean_squared_error(historical_actuals, historical_predictions))
        elif metric == 'mae':
            from sklearn.metrics import mean_absolute_error
            recent_perf = float(mean_absolute_error(recent_actuals, recent_predictions))
            historical_perf = float(mean_absolute_error(historical_actuals, historical_predictions))
        
        # Calculate drift score
        # For metrics where lower is better (like MSE), a higher recent value indicates degradation
        # For metrics where higher is better (like accuracy), a lower recent value indicates degradation
        if metric in ['mse', 'mae']:
            # Higher value means worse performance
            perf_change = recent_perf - historical_perf
            drift_score = max(0, perf_change / (abs(historical_perf) + 1e-8))
            drift_detected = perf_change > self.drift_threshold * historical_perf
        else:
            # Higher value means better performance
            perf_change = historical_perf - recent_perf
            drift_score = max(0, perf_change / (abs(historical_perf) + 1e-8))
            drift_detected = perf_change > self.drift_threshold * historical_perf
        
        drift_result = {
            'model_id': model_id,
            'timestamp': datetime.now().isoformat(),
            'drift_detected': drift_detected,
            'drift_score': drift_score,
            'metric': metric,
            'current_performance': current_performance,
            'recent_performance': recent_perf,
            'historical_performance': historical_perf,
            'performance_change': float(recent_perf - historical_perf),
            'sample_size': len(predictions),
            'window_size': window_size
        }
        
        # Store drift score
        if model_id not in self.drift_scores:
            self.drift_scores[model_id] = []
        self.drift_scores[model_id].append(drift_result)
        
        # Store in drift history
        if model_id not in self.drift_history:
            self.drift_history[model_id] = []
        self.drift_history[model_id].append(drift_result)
        
        logger.info(f"Drift detection completed for model {model_id}. Drift detected: {drift_detected}")
        return drift_result

    def detect_feature_drift_impact(self, model_id: str) -> Dict[str, Any]:
        """Detect which features contribute most to model drift.
        
        Args:
            model_id: ID of the model
            
        Returns:
            Dictionary with feature contribution analysis
        """
        if model_id not in self.features_history or not self.features_history[model_id]:
            return {
                'model_id': model_id,
                'error': 'No feature history available for drift impact analysis'
            }
        
        logger.info(f"Detecting feature drift impact for model {model_id}")
        
        # Convert to numpy arrays
        features = np.array(self.features_history[model_id])
        predictions = np.array(self.predictions_history[model_id])
        actuals = np.array(self.actuals_history[model_id])
        
        if features.shape[0] != len(predictions) or features.shape[0] != len(actuals):
            return {
                'model_id': model_id,
                'error': 'Mismatch between features and predictions/actuals'
            }
        
        # Calculate residuals (prediction errors)
        residuals = np.abs(predictions - actuals)
        
        # Train a model to predict residuals from features
        # This helps identify which features correlate with poor performance
        try:
            model = RandomForestRegressor(n_estimators=50, random_state=42)
            model.fit(features, residuals)
            
            # Get feature importances
            feature_importances = model.feature_importances_
            
            # Create results
            feature_impact = {
                'model_id': model_id,
                'timestamp': datetime.now().isoformat(),
                'feature_importances': [float(imp) for imp in feature_importances],
                'top_contributing_features': sorted(
                    [(i, float(imp)) for i, imp in enumerate(feature_importances)], 
                    key=lambda x: x[1], 
                    reverse=True
                )[:10]  # Top 10 contributing features
            }
            
            return feature_impact
        except Exception as e:
            logger.error(f"Error in feature drift impact analysis: {str(e)}")
            return {
                'model_id': model_id,
                'error': f'Error in feature drift impact analysis: {str(e)}'
            }

    def detect_concept_drift(self, model_id: str, 
                           detection_method: str = 'adwin') -> Dict[str, Any]:
        """Detect concept drift in the model's environment.
        
        Args:
            model_id: ID of the model
            detection_method: Method to use for concept drift detection ('adwin', 'page_hinkley', 'cusum')
            
        Returns:
            Dictionary with concept drift detection results
        """
        if model_id not in self.predictions_history:
            return {
                'model_id': model_id,
                'drift_detected': False,
                'error': 'No prediction history available'
            }
        
        logger.info(f"Detecting concept drift for model {model_id} using {detection_method}")
        
        predictions = np.array(self.predictions_history[model_id])
        actuals = np.array(self.actuals_history[model_id])
        
        # Calculate prediction errors
        errors = np.abs(predictions - actuals)
        
        if detection_method == 'adwin':
            # Approximate ADWIN algorithm (simplified version)
            drift_detected = self._adwin_approximation(errors)
        elif detection_method == 'page_hinkley':
            drift_detected = self._page_hinkley_test(errors)
        elif detection_method == 'cusum':
            drift_detected = self._cusum_test(errors)
        else:
            raise ValueError(f"Unknown detection method: {detection_method}")
        
        concept_drift_result = {
            'model_id': model_id,
            'timestamp': datetime.now().isoformat(),
            'drift_detected': drift_detected,
            'detection_method': detection_method,
            'sample_size': len(errors),
            'mean_error': float(np.mean(errors)),
            'std_error': float(np.std(errors))
        }
        
        return concept_drift_result

    def _adwin_approximation(self, errors: np.ndarray) -> bool:
        """Approximate ADWIN (Adaptive Windowing) algorithm for drift detection.
        
        Args:
            errors: Array of prediction errors
            
        Returns:
            True if drift detected, False otherwise
        """
        # Simplified approximation - in practice, ADWIN is more complex
        if len(errors) < 100:
            return False
        
        # Compare early and late error rates
        mid_point = len(errors) // 2
        early_errors = errors[:mid_point]
        late_errors = errors[mid_point:]
        
        if len(early_errors) < 20 or len(late_errors) < 20:
            return False
        
        early_mean = np.mean(early_errors)
        late_mean = np.mean(late_errors)
        
        # Use a simplified statistical test
        pooled_std = np.sqrt((np.var(early_errors) + np.var(late_errors)) / 2)
        if pooled_std == 0:
            return False
        
        t_stat = abs(late_mean - early_mean) / (pooled_std * np.sqrt(2 / min(len(early_errors), len(late_errors))))
        
        # If t-statistic is high, drift is likely
        return t_stat > 2.0  # Rough threshold

    def _page_hinkley_test(self, errors: np.ndarray) -> bool:
        """Page-Hinkley test for drift detection.
        
        Args:
            errors: Array of prediction errors
            
        Returns:
            True if drift detected, False otherwise
        """
        # Page-Hinkley test parameters
        min_instances = 30
        delta = 0.005
        lambda_param = 50
        
        if len(errors) < min_instances:
            return False
        
        # Calculate cumulative sum
        mean_so_far = 0
        sum_so_far = 0
        threshold = float('inf')
        
        for i, error in enumerate(errors):
            if i == 0:
                mean_so_far = error
            else:
                mean_so_far = mean_so_far + (error - mean_so_far) / (i + 1)
            
            sum_so_far += error - mean_so_far - delta
            threshold = lambda_param + (i + 1) * delta
        
            if sum_so_far > threshold:
                return True  # Drift detected
        
        return False

    def _cusum_test(self, errors: np.ndarray) -> bool:
        """CUSUM (Cumulative Sum Control Chart) test for drift detection.
        
        Args:
            errors: Array of prediction errors
            
        Returns:
            True if drift detected, False otherwise
        """
        # CUSUM parameters
        threshold_multiplier = 5
        reference_value = np.mean(errors[:len(errors)//2]) if len(errors) > 10 else np.mean(errors)
        
        if len(errors) < 10:
            return False
        
        # Calculate CUSUM statistics
        sum_pos = 0
        sum_neg = 0
        
        for error in errors:
            # Update cumulative sums
            sum_pos = max(0, sum_pos + error - reference_value - 0.5)
            sum_neg = max(0, sum_neg + reference_value - error - 0.5)
            
            # Check if either sum exceeds threshold
            threshold = threshold_multiplier * np.std(errors) if len(errors) > 1 else 1.0
            if sum_pos > threshold or sum_neg > threshold:
                return True  # Drift detected
        
        return False

    def get_drift_alerts(self, model_id: str, 
                        severity_threshold: float = 0.3) -> List[Dict[str, Any]]:
        """Get drift alerts above a certain severity threshold.
        
        Args:
            model_id: ID of the model
            severity_threshold: Threshold for alert severity (drift score)
            
        Returns:
            List of drift alerts
        """
        if model_id not in self.drift_history:
            return []
        
        alerts = []
        for drift_record in self.drift_history[model_id]:
            if drift_record.get('drift_score', 0) > severity_threshold:
                alerts.append({
                    'timestamp': drift_record['timestamp'],
                    'severity': drift_record['drift_score'],
                    'drift_detected': drift_record['drift_detected'],
                    'current_performance': drift_record['current_performance'],
                    'recent_performance': drift_record['recent_performance'],
                    'historical_performance': drift_record['historical_performance']
                })
        
        return alerts

    def calculate_drift_trend(self, model_id: str, window_hours: int = 24) -> Dict[str, Any]:
        """Calculate the trend of model drift over time.
        
        Args:
            model_id: ID of the model
            window_hours: Time window in hours to calculate trend
            
        Returns:
            Dictionary with drift trend information
        """
        if model_id not in self.drift_history:
            return {'error': 'No drift history available'}
        
        end_time = datetime.now()
        start_time = end_time - pd.Timedelta(hours=window_hours)
        
        # Filter recent history
        recent_history = []
        for record in self.drift_history[model_id]:
            record_time = datetime.fromisoformat(record['timestamp'])
            if start_time <= record_time <= end_time:
                recent_history.append(record)
        
        if len(recent_history) < 2:
            return {'trend': 'insufficient_data', 'slope': 0, 'points': len(recent_history)}
        
        # Calculate trend using the drift scores over time
        timestamps = []
        drift_scores = []
        
        for record in recent_history:
            timestamps.append(datetime.fromisoformat(record['timestamp']).timestamp())
            drift_scores.append(record['drift_score'])
        
        # Calculate trend using linear regression
        timestamps = np.array(timestamps)
        drift_scores = np.array(drift_scores)
        
        # Calculate slope
        coeffs = np.polyfit(timestamps, drift_scores, 1)
        slope = float(coeffs[0])
        
        # Determine trend direction
        if slope > 1e-7:  # Small threshold to account for floating point precision
            trend = 'increasing'
        elif slope < -1e-7:
            trend = 'decreasing'
        else:
            trend = 'stable'
        
        return {
            'trend': trend,
            'slope': slope,
            'points_used': len(drift_scores),
            'window_hours': window_hours,
            'start_score': float(drift_scores[0]),
            'end_score': float(drift_scores[-1])
        }

    def get_model_stability_score(self, model_id: str) -> Dict[str, float]:
        """Get a stability score for the model based on drift history.
        
        Args:
            model_id: ID of the model
            
        Returns:
            Dictionary with stability metrics
        """
        if model_id not in self.drift_history:
            return {'error': 'No drift history available'}
        
        drift_records = self.drift_history[model_id]
        
        if not drift_records:
            return {'error': 'No drift records available'}
        
        # Calculate stability metrics
        drift_scores = [record['drift_score'] for record in drift_records]
        drift_detections = [record['drift_detected'] for record in drift_records]
        
        stability_metrics = {
            'average_drift_score': float(np.mean(drift_scores)),
            'max_drift_score': float(np.max(drift_scores)),
            'drift_detection_rate': float(sum(drift_detections) / len(drift_detections)),
            'stability_score': 1.0 - float(np.mean(drift_scores)),  # Higher stability with lower drift
            'total_evaluations': len(drift_records),
            'recent_drift_score': float(drift_scores[-1]) if drift_scores else 0.0
        }
        
        return stability_metrics

    def save_state(self, filepath: str):
        """Save the drift detector state to file.
        
        Args:
            filepath: Path to save the state
        """
        logger.info(f"Saving model drift detector state to {filepath}")
        
        # Prepare data for serialization
        serializable_data = {
            'predictions_history': {k: [float(x) for x in v] for k, v in self.predictions_history.items()},
            'actuals_history': {k: [float(x) for x in v] for k, v in self.actuals_history.items()},
            'features_history': {k: [arr.tolist() if isinstance(arr, np.ndarray) else arr for arr in v] 
                                for k, v in self.features_history.items()},
            'drift_scores': self.drift_scores,
            'drift_history': self.drift_history,
            'config': {
                'performance_window': self.performance_window,
                'drift_threshold': self.drift_threshold,
                'min_samples_for_detection': self.min_samples_for_detection
            }
        }
        
        with open(filepath, 'w') as f:
            json.dump(serializable_data, f, indent=2, default=str)
        
        logger.info("Model drift detector state saved successfully")

    def load_state(self, filepath: str):
        """Load the drift detector state from file.
        
        Args:
            filepath: Path to load the state from
        """
        logger.info(f"Loading model drift detector state from {filepath}")
        
        with open(filepath, 'r') as f:
            serializable_data = json.load(f)
        
        # Restore configuration
        config = serializable_data['config']
        self.performance_window = config['performance_window']
        self.drift_threshold = config['drift_threshold']
        self.min_samples_for_detection = config['min_samples_for_detection']
        
        # Restore history data
        self.predictions_history = {k: [np.float64(x) for x in v] for k, v in serializable_data['predictions_history'].items()}
        self.actuals_history = {k: [np.float64(x) for x in v] for k, v in serializable_data['actuals_history'].items()}
        self.features_history = {k: [np.array(arr) if isinstance(arr, list) else arr for arr in v] 
                                for k, v in serializable_data['features_history'].items()}
        self.drift_scores = serializable_data['drift_scores']
        self.drift_history = serializable_data['drift_history']
        
        logger.info("Model drift detector state loaded successfully")

    def reset(self):
        """Reset the drift detector to its initial state."""
        self.predictions_history = {}
        self.actuals_history = {}
        self.features_history = {}
        self.drift_scores = {}
        self.drift_history = {}
        
        logger.info("ModelDriftDetector reset to initial state")