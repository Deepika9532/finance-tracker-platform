"""Configuration module for spending predictor in Finance Tracker Platform."""

from typing import Dict, Any, List

# Default configuration for spending predictor
SPENDING_PREDICTOR_CONFIG: Dict[str, Any] = {
    "model_type": "random_forest",
    "n_estimators": 100,
    "max_depth": 10,
    "random_state": 42,
    "feature_names": [
        "month", "day_of_week", "day_of_month", "quarter",
        "amount", "category_encoded", "merchant_encoded",
        "days_since_last_transaction", "avg_monthly_spending",
        "spending_trend", "seasonality_factor", "is_weekend",
        "amount_vs_user_avg", "amount_bucket_encoded", "user_transaction_count",
        "user_avg_spending", "user_total_spending", "seasonal_factor",
        "prev_amount", "amount_change", "amount_change_pct",
        "amount_ma_3", "amount_ma_7"
    ],
    "hyperparameters": {
        "n_estimators": [50, 100, 200],
        "max_depth": [5, 10, 15, 20],
        "min_samples_split": [2, 5, 10],
        "min_samples_leaf": [1, 2, 4]
    },
    "training": {
        "test_size": 0.2,
        "cv_folds": 5,
        "scoring": "neg_mean_squared_error",
        "early_stopping": True,
        "patience": 10
    },
    "prediction": {
        "confidence_level": 0.95,
        "default_threshold": 0.1,  # 10% threshold for significant changes
    },
    "validation": {
        "min_samples": 10,
        "acceptable_mae": 50.0,  # Max acceptable mean absolute error
        "acceptable_r2": 0.7,    # Min acceptable R-squared
    },
    "feature_engineering": {
        "enable_scaling": True,
        "enable_encoding": True,
        "enable_temporal_features": True,
        "enable_lagged_features": True,
        "max_lag_days": 30,
    },
    "data_requirements": {
        "min_transactions_per_user": 5,
        "min_data_months": 3,
        "required_columns": ["user_id", "date", "amount", "category"],
    }
}


def get_spending_predictor_config() -> Dict[str, Any]:
    """Get the default configuration for spending predictor.
    
    Returns:
        Dictionary with spending predictor configuration
    """
    return SPENDING_PREDICTOR_CONFIG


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
    "conservative": {
        "n_estimators": 50,
        "max_depth": 5,
        "feature_names": [
            "month", "day_of_week", "amount", "category_encoded",
            "avg_monthly_spending", "user_avg_spending"
        ]
    },
    "aggressive": {
        "n_estimators": 200,
        "max_depth": 20,
        "feature_names": SPENDING_PREDICTOR_CONFIG["feature_names"]
    },
    "fast_prediction": {
        "model_type": "linear_regression",
        "feature_names": ["amount", "category_encoded", "user_avg_spending"]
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
    
    base_config = get_spending_predictor_config()
    example_updates = EXAMPLE_CONFIGS[name]
    return update_config(base_config, example_updates)