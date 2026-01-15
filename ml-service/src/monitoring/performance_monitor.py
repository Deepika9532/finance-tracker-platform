"""Performance Monitor module for Finance Tracker Platform.

This module contains the functionality for monitoring model performance.
"""

import logging
import numpy as np
import pandas as pd
from typing import Dict, Any, List, Optional, Union
from datetime import datetime, timedelta
import json
import os
from sklearn.metrics import (
    accuracy_score, precision_score, recall_score, f1_score,
    mean_squared_error, mean_absolute_error, r2_score, roc_auc_score
)

logger = logging.getLogger(__name__)


class PerformanceMonitor:
    """Core performance monitor class for tracking model performance metrics."""

    def __init__(self, storage_path: str = "./performance_logs"):
        """Initialize the performance monitor.
        
        Args:
            storage_path: Path to store performance logs
        """
        self.storage_path = storage_path
        self.performance_logs = {}
        self.thresholds = {}
        self.performance_history = {}
        
        # Create storage directory
        os.makedirs(self.storage_path, exist_ok=True)
        
        logger.info(f"PerformanceMonitor initialized with storage at {storage_path}")

    def log_performance(self, 
                       model_id: str, 
                       y_true: Union[np.ndarray, pd.Series], 
                       y_pred: Union[np.ndarray, pd.Series],
                       timestamp: Optional[datetime] = None) -> Dict[str, float]:
        """Log performance metrics for a model.
        
        Args:
            model_id: ID of the model being monitored
            y_true: True target values
            y_pred: Predicted target values
            timestamp: Timestamp for the performance measurement
            
        Returns:
            Dictionary with calculated performance metrics
        """
        if timestamp is None:
            timestamp = datetime.now()
        
        logger.info(f"Logging performance for model {model_id}")
        
        # Calculate metrics based on problem type
        if len(np.unique(y_true)) / len(y_true) < 0.05:  # Classification
            metrics = self._calculate_classification_metrics(y_true, y_pred)
        else:  # Regression
            metrics = self._calculate_regression_metrics(y_true, y_pred)
        
        # Store the performance log
        log_entry = {
            'timestamp': timestamp,
            'metrics': metrics,
            'sample_size': len(y_true)
        }
        
        if model_id not in self.performance_logs:
            self.performance_logs[model_id] = []
        
        self.performance_logs[model_id].append(log_entry)
        
        # Update performance history
        if model_id not in self.performance_history:
            self.performance_history[model_id] = {'timestamps': [], 'metrics': []}
        
        self.performance_history[model_id]['timestamps'].append(timestamp)
        self.performance_history[model_id]['metrics'].append(metrics)
        
        # Check thresholds and trigger alerts if needed
        self._check_thresholds(model_id, metrics)
        
        logger.info(f"Performance logged for model {model_id}. Metrics: {metrics}")
        return metrics

    def _calculate_classification_metrics(self, y_true: Union[np.ndarray, pd.Series], 
                                       y_pred: Union[np.ndarray, pd.Series]) -> Dict[str, float]:
        """Calculate classification metrics.
        
        Args:
            y_true: True target values
            y_pred: Predicted target values
            
        Returns:
            Dictionary with classification metrics
        """
        metrics = {}
        
        # Basic metrics
        metrics['accuracy'] = float(accuracy_score(y_true, y_pred))
        metrics['precision'] = float(precision_score(y_true, y_pred, average='weighted', zero_division=0))
        metrics['recall'] = float(recall_score(y_true, y_pred, average='weighted', zero_division=0))
        metrics['f1_score'] = float(f1_score(y_true, y_pred, average='weighted', zero_division=0))
        
        # Additional metrics
        if len(np.unique(y_true)) == 2:  # Binary classification
            try:
                # Need prediction probabilities for ROC AUC
                # For now, we'll use a simplified approach
                metrics['roc_auc'] = float(roc_auc_score(y_true, (y_pred == y_pred[0]).astype(int) if len(set(y_pred)) == 1 else y_pred))
            except:
                metrics['roc_auc'] = 0.5  # Default for cases where calculation fails
        
        return metrics

    def _calculate_regression_metrics(self, y_true: Union[np.ndarray, pd.Series], 
                                    y_pred: Union[np.ndarray, pd.Series]) -> Dict[str, float]:
        """Calculate regression metrics.
        
        Args:
            y_true: True target values
            y_pred: Predicted target values
            
        Returns:
            Dictionary with regression metrics
        """
        metrics = {}
        
        # Basic metrics
        metrics['mse'] = float(mean_squared_error(y_true, y_pred))
        metrics['rmse'] = float(np.sqrt(metrics['mse']))
        metrics['mae'] = float(mean_absolute_error(y_true, y_pred))
        metrics['r2_score'] = float(r2_score(y_true, y_pred))
        
        # Additional metrics
        metrics['mape'] = float(np.mean(np.abs((y_true - y_pred) / (y_true + 1e-8))) * 100)
        
        return metrics

    def set_thresholds(self, model_id: str, thresholds: Dict[str, float]):
        """Set performance thresholds for a model.
        
        Args:
            model_id: ID of the model
            thresholds: Dictionary mapping metric names to threshold values
        """
        logger.info(f"Setting thresholds for model {model_id}: {thresholds}")
        
        self.thresholds[model_id] = thresholds

    def _check_thresholds(self, model_id: str, metrics: Dict[str, float]):
        """Check if metrics violate any thresholds.
        
        Args:
            model_id: ID of the model
            metrics: Current metrics to check
        """
        if model_id not in self.thresholds:
            return
        
        for metric_name, threshold_value in self.thresholds[model_id].items():
            if metric_name in metrics:
                current_value = metrics[metric_name]
                
                # For metrics where higher is better (accuracy, precision, recall, f1, r2, roc_auc)
                if metric_name in ['accuracy', 'precision', 'recall', 'f1_score', 'r2_score', 'roc_auc']:
                    if current_value < threshold_value:
                        logger.warning(f"Threshold violated for {model_id}: {metric_name} = {current_value} < {threshold_value}")
                # For metrics where lower is better (mse, rmse, mae, mape)
                elif metric_name in ['mse', 'rmse', 'mae', 'mape']:
                    if current_value > threshold_value:
                        logger.warning(f"Threshold violated for {model_id}: {metric_name} = {current_value} > {threshold_value}")

    def get_current_performance(self, model_id: str) -> Optional[Dict[str, float]]:
        """Get the most recent performance metrics for a model.
        
        Args:
            model_id: ID of the model
            
        Returns:
            Dictionary with the most recent performance metrics or None if not available
        """
        if model_id not in self.performance_logs or not self.performance_logs[model_id]:
            return None
        
        return self.performance_logs[model_id][-1]['metrics']

    def get_performance_history(self, model_id: str, 
                              start_time: Optional[datetime] = None,
                              end_time: Optional[datetime] = None) -> List[Dict[str, Any]]:
        """Get performance history for a model within a time range.
        
        Args:
            model_id: ID of the model
            start_time: Start time for filtering (inclusive)
            end_time: End time for filtering (inclusive)
            
        Returns:
            List of performance logs within the time range
        """
        if model_id not in self.performance_logs:
            return []
        
        logs = self.performance_logs[model_id]
        
        if start_time or end_time:
            filtered_logs = []
            for log in logs:
                timestamp = log['timestamp']
                if start_time and timestamp < start_time:
                    continue
                if end_time and timestamp > end_time:
                    continue
                filtered_logs.append(log)
            return filtered_logs
        
        return logs

    def calculate_trend(self, model_id: str, metric_name: str, 
                       window_hours: int = 24) -> Dict[str, float]:
        """Calculate the trend for a specific metric over a time window.
        
        Args:
            model_id: ID of the model
            metric_name: Name of the metric to calculate trend for
            window_hours: Time window in hours
            
        Returns:
            Dictionary with trend information
        """
        if model_id not in self.performance_history:
            return {'error': 'No performance history available'}
        
        end_time = datetime.now()
        start_time = end_time - timedelta(hours=window_hours)
        
        # Get performance logs within the time window
        logs = self.get_performance_history(model_id, start_time, end_time)
        
        if len(logs) < 2:
            return {'trend': 0, 'slope': 0, 'points_used': len(logs)}
        
        # Extract timestamps and metric values
        timestamps = []
        values = []
        
        for log in logs:
            if metric_name in log['metrics']:
                timestamps.append(log['timestamp'].timestamp())
                values.append(log['metrics'][metric_name])
        
        if len(values) < 2:
            return {'trend': 0, 'slope': 0, 'points_used': len(values)}
        
        # Calculate trend using linear regression
        timestamps = np.array(timestamps)
        values = np.array(values)
        
        # Calculate slope (trend)
        coeffs = np.polyfit(timestamps, values, 1)
        slope = float(coeffs[0])
        
        # Determine trend direction
        if slope > 0:
            trend_direction = 1  # Improving
        elif slope < 0:
            trend_direction = -1  # Deteriorating
        else:
            trend_direction = 0  # Stable
        
        return {
            'trend_direction': trend_direction,
            'slope': slope,
            'points_used': len(values),
            'start_value': float(values[0]),
            'end_value': float(values[-1]),
            'window_hours': window_hours
        }

    def get_performance_summary(self, model_id: str) -> Dict[str, Any]:
        """Get a summary of performance for a model.
        
        Args:
            model_id: ID of the model
            
        Returns:
            Dictionary with performance summary
        """
        if model_id not in self.performance_logs:
            return {'error': 'No performance logs available for this model'}
        
        logs = self.performance_logs[model_id]
        
        if not logs:
            return {'error': 'No performance logs available for this model'}
        
        # Calculate summary statistics
        all_metrics = {}
        for log in logs:
            for metric, value in log['metrics'].items():
                if metric not in all_metrics:
                    all_metrics[metric] = []
                all_metrics[metric].append(value)
        
        summary = {
            'model_id': model_id,
            'total_evaluations': len(logs),
            'latest_evaluation': logs[-1]['timestamp'].isoformat(),
            'earliest_evaluation': logs[0]['timestamp'].isoformat(),
            'summary_statistics': {}
        }
        
        for metric, values in all_metrics.items():
            values = np.array(values)
            summary['summary_statistics'][metric] = {
                'mean': float(np.mean(values)),
                'std': float(np.std(values)),
                'min': float(np.min(values)),
                'max': float(np.max(values)),
                'count': len(values)
            }
        
        return summary

    def detect_performance_degradation(self, model_id: str, 
                                     metric_name: str = 'f1_score',
                                     degradation_threshold: float = 0.05,
                                     window_hours: int = 24) -> Dict[str, Any]:
        """Detect performance degradation for a model.
        
        Args:
            model_id: ID of the model
            metric_name: Name of the metric to monitor
            degradation_threshold: Threshold for detecting degradation (fraction)
            window_hours: Time window to compare against
            
        Returns:
            Dictionary with degradation detection results
        """
        if model_id not in self.performance_history:
            return {'degradation_detected': False, 'error': 'No performance history'}
        
        # Get recent performance
        recent_logs = self.get_performance_history(model_id)
        
        if len(recent_logs) < 2:
            return {'degradation_detected': False, 'error': 'Insufficient data'}
        
        # Calculate recent average
        recent_count = min(5, len(recent_logs))  # Use last 5 evaluations
        recent_metrics = [log['metrics'].get(metric_name, 0) for log in recent_logs[-recent_count:]]
        recent_avg = np.mean(recent_metrics)
        
        # Calculate historical average (excluding recent)
        if len(recent_logs) > recent_count:
            historical_logs = recent_logs[:len(recent_logs) - recent_count]
            historical_metrics = [log['metrics'].get(metric_name, 0) for log in historical_logs]
            historical_avg = np.mean(historical_metrics)
        else:
            # If not enough historical data, use overall average excluding recent
            all_but_recent = [log['metrics'].get(metric_name, 0) for log in recent_logs[:-recent_count]]
            if all_but_recent:
                historical_avg = np.mean(all_but_recent)
            else:
                return {'degradation_detected': False, 'error': 'Insufficient historical data'}
        
        # Calculate degradation
        if historical_avg != 0:
            degradation = (historical_avg - recent_avg) / historical_avg
        else:
            degradation = 0 if recent_avg == 0 else float('inf')
        
        degradation_detected = degradation > degradation_threshold
        
        return {
            'degradation_detected': degradation_detected,
            'degradation_percentage': float(degradation * 100),
            'recent_average': float(recent_avg),
            'historical_average': float(historical_avg),
            'threshold': degradation_threshold,
            'recent_count': recent_count,
            'historical_count': len(historical_metrics)
        }

    def save_logs(self, filepath: Optional[str] = None):
        """Save performance logs to file.
        
        Args:
            filepath: Path to save logs (uses default if None)
        """
        if filepath is None:
            filepath = os.path.join(self.storage_path, "performance_logs.json")
        
        logger.info(f"Saving performance logs to {filepath}")
        
        # Convert datetime objects to ISO format strings for JSON serialization
        serializable_logs = {}
        for model_id, logs in self.performance_logs.items():
            serializable_logs[model_id] = []
            for log in logs:
                serializable_log = {
                    'timestamp': log['timestamp'].isoformat(),
                    'metrics': log['metrics'],
                    'sample_size': log['sample_size']
                }
                serializable_logs[model_id].append(serializable_log)
        
        with open(filepath, 'w') as f:
            json.dump(serializable_logs, f, indent=2)
        
        logger.info("Performance logs saved successfully")

    def load_logs(self, filepath: Optional[str] = None):
        """Load performance logs from file.
        
        Args:
            filepath: Path to load logs from (uses default if None)
        """
        if filepath is None:
            filepath = os.path.join(self.storage_path, "performance_logs.json")
        
        logger.info(f"Loading performance logs from {filepath}")
        
        with open(filepath, 'r') as f:
            serializable_logs = json.load(f)
        
        # Convert ISO format strings back to datetime objects
        self.performance_logs = {}
        for model_id, logs in serializable_logs.items():
            self.performance_logs[model_id] = []
            for log in logs:
                parsed_log = {
                    'timestamp': datetime.fromisoformat(log['timestamp']),
                    'metrics': log['metrics'],
                    'sample_size': log['sample_size']
                }
                self.performance_logs[model_id].append(parsed_log)
        
        logger.info("Performance logs loaded successfully")

    def reset(self):
        """Reset the performance monitor to its initial state."""
        self.performance_logs = {}
        self.thresholds = {}
        self.performance_history = {}
        
        logger.info("PerformanceMonitor reset to initial state")