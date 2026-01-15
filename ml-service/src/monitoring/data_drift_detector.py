"""Data Drift Detector module for Finance Tracker Platform.

This module contains the functionality for detecting data drift in input features.
"""

import logging
import numpy as np
import pandas as pd
from typing import Dict, Any, List, Optional, Union
from datetime import datetime
import warnings
from scipy import stats
from sklearn.metrics.pairwise import pairwise_distances
from sklearn.preprocessing import StandardScaler
from sklearn.ensemble import IsolationForest
import json
import os

logger = logging.getLogger(__name__)


class DataDriftDetector:
    """Core data drift detector class for monitoring changes in data distribution."""

    def __init__(self, reference_window_size: int = 1000, 
                 detection_threshold: float = 0.05,
                 statistical_tests: List[str] = None):
        """Initialize the data drift detector.
        
        Args:
            reference_window_size: Size of the reference window for comparison
            detection_threshold: Threshold for detecting drift (p-value for statistical tests)
            statistical_tests: List of statistical tests to use for drift detection
        """
        self.reference_window_size = reference_window_size
        self.detection_threshold = detection_threshold
        self.statistical_tests = statistical_tests or ['ks', 'chi2', 'psi']
        
        # Reference data storage
        self.reference_data = {}
        self.reference_features = {}
        self.drift_history = {}
        
        logger.info(f"DataDriftDetector initialized with window_size={reference_window_size}, threshold={detection_threshold}")

    def set_reference_data(self, 
                          data: Union[pd.DataFrame, np.ndarray], 
                          model_id: str = 'default',
                          feature_names: Optional[List[str]] = None):
        """Set reference data for drift comparison.
        
        Args:
            data: Reference data to compare against
            model_id: ID of the model this reference data belongs to
            feature_names: Names of features in the data
        """
        logger.info(f"Setting reference data for model {model_id}")
        
        if isinstance(data, np.ndarray):
            if feature_names is None:
                feature_names = [f'feature_{i}' for i in range(data.shape[1])]
            data = pd.DataFrame(data, columns=feature_names)
        
        # Store reference data
        self.reference_data[model_id] = data.copy()
        
        # Store feature statistics
        self.reference_features[model_id] = {}
        for col in data.columns:
            if pd.api.types.is_numeric_dtype(data[col]):
                self.reference_features[model_id][col] = {
                    'mean': float(data[col].mean()),
                    'std': float(data[col].std()),
                    'min': float(data[col].min()),
                    'max': float(data[col].max()),
                    'percentiles': data[col].quantile([0.25, 0.5, 0.75]).to_dict()
                }
            else:
                # For categorical features, store value counts
                self.reference_features[model_id][col] = {
                    'value_counts': data[col].value_counts().to_dict(),
                    'unique_count': int(data[col].nunique())
                }
        
        logger.info(f"Reference data set for model {model_id} with {len(data)} samples and {len(data.columns)} features")

    def detect_drift(self, 
                     current_data: Union[pd.DataFrame, np.ndarray],
                     model_id: str = 'default',
                     feature_subset: Optional[List[str]] = None) -> Dict[str, Any]:
        """Detect drift in current data compared to reference data.
        
        Args:
            current_data: Current data to check for drift
            model_id: ID of the model to check drift for
            feature_subset: Optional subset of features to check for drift
            
        Returns:
            Dictionary with drift detection results
        """
        if model_id not in self.reference_data:
            raise ValueError(f"No reference data found for model {model_id}. Call set_reference_data() first.")
        
        logger.info(f"Detecting drift for model {model_id}")
        
        if isinstance(current_data, np.ndarray):
            # Convert to DataFrame using reference feature names
            feature_names = list(self.reference_features[model_id].keys())
            current_data = pd.DataFrame(current_data, columns=feature_names)
        
        # Get features to check
        if feature_subset is None:
            features_to_check = list(self.reference_data[model_id].columns)
        else:
            features_to_check = [f for f in feature_subset if f in self.reference_data[model_id].columns]
        
        drift_results = {
            'model_id': model_id,
            'timestamp': datetime.now().isoformat(),
            'drift_detected': False,
            'drift_features': [],
            'feature_drift_details': {},
            'overall_drift_score': 0.0,
            'sample_size': len(current_data)
        }
        
        drift_count = 0
        total_drift_score = 0.0
        
        for feature in features_to_check:
            if feature not in self.reference_features[model_id]:
                continue
            
            ref_data = self.reference_data[model_id][feature]
            curr_data = current_data[feature]
            
            # Perform drift detection for this feature
            feature_drift = self._detect_feature_drift(ref_data, curr_data, feature, model_id)
            
            drift_results['feature_drift_details'][feature] = feature_drift
            
            if feature_drift['drift_detected']:
                drift_results['drift_features'].append(feature)
                drift_count += 1
            
            total_drift_score += feature_drift['drift_score']
        
        # Calculate overall metrics
        drift_results['drift_detected'] = len(drift_results['drift_features']) > 0
        drift_results['overall_drift_score'] = total_drift_score / len(features_to_check) if features_to_check else 0.0
        drift_results['drift_percentage'] = (drift_count / len(features_to_check)) * 100 if features_to_check else 0.0
        
        # Record drift in history
        if model_id not in self.drift_history:
            self.drift_history[model_id] = []
        
        self.drift_history[model_id].append(drift_results)
        
        logger.info(f"Drift detection completed for model {model_id}. Drift detected in {drift_count}/{len(features_to_check)} features")
        return drift_results

    def _detect_feature_drift(self, 
                            ref_data: pd.Series, 
                            curr_data: pd.Series, 
                            feature_name: str,
                            model_id: str) -> Dict[str, Any]:
        """Detect drift for a single feature.
        
        Args:
            ref_data: Reference data for the feature
            curr_data: Current data for the feature
            feature_name: Name of the feature
            model_id: ID of the model
            
        Returns:
            Dictionary with drift detection results for the feature
        """
        is_numeric = pd.api.types.is_numeric_dtype(ref_data)
        
        feature_drift = {
            'feature_name': feature_name,
            'is_numeric': is_numeric,
            'drift_detected': False,
            'drift_score': 0.0,
            'drift_methods': {},
            'statistics': {}
        }
        
        if is_numeric:
            # Perform statistical tests for numerical features
            for test_name in self.statistical_tests:
                if test_name == 'ks':
                    # Kolmogorov-Smirnov test
                    ks_stat, p_value = stats.ks_2samp(ref_data.dropna(), curr_data.dropna())
                    feature_drift['drift_methods']['ks_test'] = {
                        'statistic': float(ks_stat),
                        'p_value': float(p_value),
                        'significant': p_value < self.detection_threshold
                    }
                    
                    # Use p-value complement as drift score (higher means more drift)
                    feature_drift['drift_score'] = max(feature_drift['drift_score'], 1 - p_value)
                    if p_value < self.detection_threshold:
                        feature_drift['drift_detected'] = True
                
                elif test_name == 'psi':
                    # Population Stability Index
                    psi_value = self._calculate_psi(ref_data, curr_data)
                    feature_drift['drift_methods']['psi'] = {
                        'value': float(psi_value),
                        'interpretation': self._interpret_psi(psi_value)
                    }
                    
                    feature_drift['drift_score'] = max(feature_drift['drift_score'], psi_value)
                    if psi_value > 0.1:  # PSI > 0.1 indicates moderate to significant drift
                        feature_drift['drift_detected'] = True
            
            # Add statistical summaries
            feature_drift['statistics'] = {
                'reference': {
                    'mean': float(ref_data.mean()),
                    'std': float(ref_data.std()),
                    'min': float(ref_data.min()),
                    'max': float(ref_data.max())
                },
                'current': {
                    'mean': float(curr_data.mean()),
                    'std': float(curr_data.std()),
                    'min': float(curr_data.min()),
                    'max': float(curr_data.max())
                },
                'difference': {
                    'mean_diff': float(abs(ref_data.mean() - curr_data.mean())),
                    'std_ratio': float(curr_data.std() / ref_data.std()) if ref_data.std() != 0 else float('inf')
                }
            }
        else:
            # For categorical features, use chi-square test or distribution comparison
            for test_name in self.statistical_tests:
                if test_name == 'chi2':
                    # Chi-square test
                    ref_counts = pd.Series(ref_data).value_counts()
                    curr_counts = pd.Series(curr_data).value_counts()
                    
                    # Align both series to have the same index
                    all_categories = set(ref_counts.index) | set(curr_counts.index)
                    ref_aligned = pd.Series({cat: ref_counts.get(cat, 0) for cat in all_categories})
                    curr_aligned = pd.Series({cat: curr_counts.get(cat, 0) for cat in all_categories})
                    
                    # Perform chi-square test
                    try:
                        chi2_stat, p_value = stats.chisquare(curr_aligned, f_exp=ref_aligned)
                        feature_drift['drift_methods']['chi2_test'] = {
                            'statistic': float(chi2_stat),
                            'p_value': float(p_value),
                            'significant': p_value < self.detection_threshold
                        }
                        
                        feature_drift['drift_score'] = max(feature_drift['drift_score'], 1 - p_value)
                        if p_value < self.detection_threshold:
                            feature_drift['drift_detected'] = True
                    except ValueError as e:
                        logger.warning(f"Chi-square test failed for feature {feature_name}: {str(e)}")
                
                elif test_name == 'psi':
                    # For categorical features, calculate PSI based on distribution
                    psi_value = self._calculate_categorical_psi(ref_data, curr_data)
                    feature_drift['drift_methods']['psi'] = {
                        'value': float(psi_value),
                        'interpretation': self._interpret_psi(psi_value)
                    }
                    
                    feature_drift['drift_score'] = max(feature_drift['drift_score'], psi_value)
                    if psi_value > 0.1:
                        feature_drift['drift_detected'] = True
            
            # Add categorical statistics
            feature_drift['statistics'] = {
                'reference_distribution': ref_data.value_counts(normalize=True).to_dict(),
                'current_distribution': curr_data.value_counts(normalize=True).to_dict(),
                'unique_categories_ref': int(ref_data.nunique()),
                'unique_categories_curr': int(curr_data.nunique())
            }
        
        return feature_drift

    def _calculate_psi(self, ref_data: pd.Series, curr_data: pd.Series) -> float:
        """Calculate Population Stability Index for numerical features.
        
        Args:
            ref_data: Reference data
            curr_data: Current data
            
        Returns:
            PSI value
        """
        # Create bins based on reference data
        ref_min, ref_max = ref_data.min(), ref_data.max()
        bins = np.linspace(ref_min, ref_max, 11)  # 10 bins
        
        # Calculate distribution in reference data
        ref_hist, _ = np.histogram(ref_data, bins=bins, density=False)
        ref_dist = ref_hist / len(ref_data)
        
        # Calculate distribution in current data
        curr_hist, _ = np.histogram(curr_data, bins=bins, density=False)
        curr_dist = curr_hist / len(curr_data)
        
        # Add small constant to avoid division by zero
        ref_dist = ref_dist + 1e-8
        curr_dist = curr_dist + 1e-8
        
        # Calculate PSI
        psi_values = (curr_dist - ref_dist) * np.log(curr_dist / ref_dist)
        psi = float(np.sum(psi_values))
        
        return psi

    def _calculate_categorical_psi(self, ref_data: pd.Series, curr_data: pd.Series) -> float:
        """Calculate Population Stability Index for categorical features.
        
        Args:
            ref_data: Reference data
            curr_data: Current data
            
        Returns:
            PSI value
        """
        # Calculate distributions
        ref_counts = ref_data.value_counts()
        curr_counts = curr_data.value_counts()
        
        # Get all unique categories
        all_categories = set(ref_counts.index) | set(curr_counts.index)
        
        # Calculate distributions
        ref_total = len(ref_data)
        curr_total = len(curr_data)
        
        psi = 0.0
        for cat in all_categories:
            ref_pct = ref_counts.get(cat, 0) / ref_total
            curr_pct = curr_counts.get(cat, 0) / curr_total
            
            # Add small constant to avoid log(0)
            ref_pct = max(ref_pct, 1e-8)
            curr_pct = max(curr_pct, 1e-8)
            
            psi += (curr_pct - ref_pct) * np.log(curr_pct / ref_pct)
        
        return float(psi)

    def _interpret_psi(self, psi_value: float) -> str:
        """Interpret PSI value.
        
        Args:
            psi_value: PSI value to interpret
            
        Returns:
            Interpretation string
        """
        if psi_value < 0.1:
            return "No significant change"
        elif psi_value < 0.25:
            return "Minor change"
        else:
            return "Major change"

    def detect_multivariate_drift(self, 
                                 current_data: Union[pd.DataFrame, np.ndarray],
                                 model_id: str = 'default',
                                 method: str = 'distance') -> Dict[str, Any]:
        """Detect multivariate drift using distance-based methods.
        
        Args:
            current_data: Current data to check for drift
            model_id: ID of the model to check drift for
            method: Method to use ('distance', 'isolation_forest')
            
        Returns:
            Dictionary with multivariate drift detection results
        """
        if model_id not in self.reference_data:
            raise ValueError(f"No reference data found for model {model_id}. Call set_reference_data() first.")
        
        logger.info(f"Detecting multivariate drift for model {model_id} using {method}")
        
        if isinstance(current_data, np.ndarray):
            feature_names = list(self.reference_features[model_id].keys())
            current_data = pd.DataFrame(current_data, columns=feature_names)
        
        # Prepare data for comparison (scale for distance-based methods)
        scaler = StandardScaler()
        ref_scaled = scaler.fit_transform(self.reference_data[model_id].select_dtypes(include=[np.number]))
        curr_scaled = scaler.transform(current_data.select_dtypes(include=[np.number]))
        
        multivariate_drift = {
            'model_id': model_id,
            'timestamp': datetime.now().isoformat(),
            'method': method,
            'drift_detected': False,
            'drift_score': 0.0,
            'details': {}
        }
        
        if method == 'distance':
            # Calculate average distance between reference and current data
            distances = pairwise_distances(curr_scaled, ref_scaled)
            avg_distance = np.mean(distances)
            
            multivariate_drift['details']['avg_distance'] = float(avg_distance)
            multivariate_drift['drift_score'] = float(avg_distance)
            
            # Determine if drift is detected based on a threshold
            # This is a simplified approach - in practice, you'd establish a baseline
            distance_threshold = np.mean(pairwise_distances(ref_scaled, ref_scaled))
            multivariate_drift['drift_detected'] = avg_distance > distance_threshold * 1.5
        
        elif method == 'isolation_forest':
            # Use isolation forest to detect anomalies in current data relative to reference
            iso_forest = IsolationForest(contamination=0.1, random_state=42)
            
            # Combine reference and current data
            combined_data = np.vstack([ref_scaled, curr_scaled])
            labels = iso_forest.fit_predict(combined_data)
            
            # Check if current data points are more anomalous than reference
            ref_labels = labels[:len(ref_scaled)]
            curr_labels = labels[len(ref_scaled):]
            
            # Anomaly score (more negative means more anomalous)
            anomaly_scores = iso_forest.decision_function(combined_data)
            ref_anomaly_score = np.mean(anomaly_scores[:len(ref_scaled)])
            curr_anomaly_score = np.mean(anomaly_scores[len(ref_scaled):])
            
            multivariate_drift['details']['ref_avg_anomaly_score'] = float(ref_anomaly_score)
            multivariate_drift['details']['curr_avg_anomaly_score'] = float(curr_anomaly_score)
            multivariate_drift['drift_score'] = float(curr_anomaly_score - ref_anomaly_score)
            
            # If current data has significantly lower anomaly scores, it's drifted
            multivariate_drift['drift_detected'] = curr_anomaly_score < ref_anomaly_score - 0.1
        
        logger.info(f"Multivariate drift detection completed for model {model_id}")
        return multivariate_drift

    def get_drift_alerts(self, 
                        model_id: str,
                        severity_threshold: float = 0.5) -> List[Dict[str, Any]]:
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
            if drift_record['overall_drift_score'] > severity_threshold:
                alerts.append({
                    'timestamp': drift_record['timestamp'],
                    'severity': drift_record['overall_drift_score'],
                    'drift_features': drift_record['drift_features'],
                    'drift_percentage': drift_record['drift_percentage']
                })
        
        return alerts

    def calculate_drift_trend(self, model_id: str, window_hours: int = 24) -> Dict[str, Any]:
        """Calculate the trend of drift over time.
        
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
            drift_scores.append(record['overall_drift_score'])
        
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

    def save_state(self, filepath: str):
        """Save the drift detector state to file.
        
        Args:
            filepath: Path to save the state
        """
        logger.info(f"Saving drift detector state to {filepath}")
        
        # Prepare data for serialization
        serializable_data = {
            'reference_data': {},
            'reference_features': self.reference_features,
            'drift_history': self.drift_history,
            'config': {
                'reference_window_size': self.reference_window_size,
                'detection_threshold': self.detection_threshold,
                'statistical_tests': self.statistical_tests
            }
        }
        
        # Convert DataFrame to dict for serialization
        for model_id, df in self.reference_data.items():
            serializable_data['reference_data'][model_id] = df.to_dict('records')
        
        with open(filepath, 'w') as f:
            json.dump(serializable_data, f, indent=2, default=str)
        
        logger.info("Drift detector state saved successfully")

    def load_state(self, filepath: str):
        """Load the drift detector state from file.
        
        Args:
            filepath: Path to load the state from
        """
        logger.info(f"Loading drift detector state from {filepath}")
        
        with open(filepath, 'r') as f:
            serializable_data = json.load(f)
        
        # Restore configuration
        config = serializable_data['config']
        self.reference_window_size = config['reference_window_size']
        self.detection_threshold = config['detection_threshold']
        self.statistical_tests = config['statistical_tests']
        
        # Restore reference data
        self.reference_data = {}
        for model_id, records in serializable_data['reference_data'].items():
            self.reference_data[model_id] = pd.DataFrame.from_records(records)
        
        # Restore other attributes
        self.reference_features = serializable_data['reference_features']
        self.drift_history = serializable_data['drift_history']
        
        logger.info("Drift detector state loaded successfully")

    def reset(self):
        """Reset the drift detector to its initial state."""
        self.reference_data = {}
        self.reference_features = {}
        self.drift_history = {}
        
        logger.info("DataDriftDetector reset to initial state")