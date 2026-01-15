"""Configuration module for anomaly detector in Finance Tracker Platform."""

from typing import Dict, Any, List

# Default configuration for anomaly detector
ANOMALY_DETECTOR_CONFIG: Dict[str, Any] = {
    "model_type": "isolation_forest",
    "contamination": 0.1,  # Expected proportion of anomalies
    "n_estimators": 100,
    "max_samples": "auto",
    "random_state": 42,
    "feature_names": [
        "amount", "day_of_week", "hour", "merchant_encoded", 
        "days_since_last_transaction", "amount_vs_user_avg",
        "rolling_avg_amount", "transaction_frequency"
    ],
    "hyperparameters": {
        "contamination": [0.05, 0.1, 0.15, 0.2],
        "n_estimators": [50, 100, 200],
        "max_samples": ["auto", 0.8, 0.9]
    },
    "training": {
        "validation_size": 0.2,
        "cv_folds": 3,
        "scoring": "f1",
        "early_stopping": False,
    },
    "detection": {
        "anomaly_threshold": 0.8,
        "normal_threshold": 0.5,
        "min_confidence": 0.7,
    },
    "validation": {
        "min_samples": 50,
        "acceptable_precision": 0.8,
        "acceptable_recall": 0.7,
    },
    "feature_engineering": {
        "enable_scaling": True,
        "enable_temporal_features": True,
        "enable_amount_features": True,
        "enable_frequency_features": True,
    },
    "data_requirements": {
        "min_transactions_per_user": 10,
        "required_columns": ["user_id", "date", "amount"],
    },
    "alert_settings": {
        "critical_anomaly_score": 0.9,
        "warning_anomaly_score": 0.7,
        "notification_enabled": True,
        "auto_block_threshold": 0.95,
    }
}


def get_anomaly_detector_config() -> Dict[str, Any]:
    """Get the default configuration for anomaly detector.
    
    Returns:
        Dictionary with anomaly detector configuration
    """
    return ANOMALY_DETECTOR_CONFIG


def update_config(config: Dict[str, Any], updates: Dict[str, Any]) -> Dict[str, Any]:
    """Update configuration with new values.
    
    Args:
        config: Original configuration
        updates: Updates to apply
        
    Returns:
        Updated configuration
    """
    import copy
    updated_config = copy.deepcopy(config)
    
    def deep_update(d, u):
        for k, v in u.items():
            if isinstance(v, dict) and k in d and isinstance(d[k], dict):
                deep_update(d[k], v)
            else:
                d[k] = v
    
    deep_update(updated_config, updates)
    return updated_config


# Example usage configurations
EXAMPLE_CONFIGS = {
    "strict": {
        "contamination": 0.05,
        "anomaly_threshold": 0.7,
        "alert_settings": {
            "critical_anomaly_score": 0.8,
            "warning_anomaly_score": 0.6,
            "auto_block_threshold": 0.85
        }
    },
    "permissive": {
        "contamination": 0.15,
        "anomaly_threshold": 0.9,
        "alert_settings": {
            "critical_anomaly_score": 0.95,
            "warning_anomaly_score": 0.85,
            "auto_block_threshold": 0.98
        }
    },
    "fraud_detection": {
        "model_type": "isolation_forest",
        "contamination": 0.02,  # Lower contamination for fraud detection
        "feature_names": [
            "amount", "day_of_week", "hour", "merchant_encoded", 
            "days_since_last_transaction", "amount_vs_user_avg",
            "location_encoded", "device_encoded", "ip_encoded"
        ],
        "alert_settings": {
            "critical_anomaly_score": 0.85,
            "warning_anomaly_score": 0.65,
            "notification_enabled": True,
            "auto_block_threshold": 0.9
        }
    }
}


def get_example_config(name: str) -> Dict[str, Any]:
    """Get an example configuration by name.
    
    Args:
        name: Name of the example configuration
        
    Returns:
        Example configuration dictionary
    """
    if name not in EXAMPLE_CONFIGS:
        raise ValueError(f"Unknown example config: {name}. Available: {list(EXAMPLE_CONFIGS.keys())}")
    
    base_config = get_anomaly_detector_config()
    example_updates = EXAMPLE_CONFIGS[name]
    return update_config(base_config, example_updates)