"""Configuration module for budget optimizer in Finance Tracker Platform."""

from typing import Dict, Any, List

# Default configuration for budget optimizer
BUDGET_OPTIMIZER_CONFIG: Dict[str, Any] = {
    "model_type": "linear_regression",
    "n_estimators": 100,
    "max_depth": 10,
    "random_state": 42,
    "optimization_algorithm": "scipy",  # Options: scipy, differential_evolution
    "savings_target": 0.2,  # Target savings rate (20%)
    "categories": [
        "groceries", "dining", "transportation", "shopping", 
        "utilities", "entertainment", "healthcare", "education",
        "travel", "personal_care", "other"
    ],
    "feature_names": [
        "income", "savings_rate", "groceries_ratio", "dining_ratio", 
        "transportation_ratio", "shopping_ratio", "utilities_ratio",
        "entertainment_ratio", "healthcare_ratio", "education_ratio",
        "travel_ratio", "personal_care_ratio", "other_ratio"
    ],
    "hyperparameters": {
        "n_estimators": [50, 100, 200],
        "max_depth": [5, 10, 15, 20],
        "savings_target": [0.1, 0.15, 0.2, 0.25, 0.3]
    },
    "training": {
        "test_size": 0.2,
        "cv_folds": 5,
        "scoring": "r2",
        "early_stopping": True,
        "patience": 10
    },
    "optimization": {
        "algorithm": "differential_evolution",
        "max_iterations": 1000,
        "population_size": 15,
        "penalty_factor": 10.0,
        "risk_tolerance": 0.5,
        "random_seed": 42
    },
    "validation": {
        "min_samples": 10,
        "acceptable_mae": 0.05,  # Max acceptable mean absolute error
        "acceptable_r2": 0.7,    # Min acceptable R-squared
    },
    "feature_engineering": {
        "enable_scaling": True,
        "enable_ratio_features": True,
        "enable_income_features": True,
        "enable_savings_features": True,
    },
    "data_requirements": {
        "min_months_of_history": 3,
        "required_columns": ["income", "savings_rate", "groceries", "dining", "transportation"],
    },
    "constraint_defaults": {
        "min_allocation_ratio": 0.001,
        "max_allocation_ratio": 0.999,
        "min_savings_rate": 0.05,  # Minimum 5% savings
        "max_savings_rate": 0.8,   # Maximum 80% savings
    }
}


def get_budget_optimizer_config() -> Dict[str, Any]:
    """Get the default configuration for budget optimizer.
    
    Returns:
        Dictionary with budget optimizer configuration
    """
    return BUDGET_OPTIMIZER_CONFIG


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
        "savings_target": 0.3,
        "risk_tolerance": 0.3,
        "constraint_defaults": {
            "min_savings_rate": 0.2,
            "max_savings_rate": 0.7,
        }
    },
    "aggressive": {
        "savings_target": 0.4,
        "risk_tolerance": 0.7,
        "constraint_defaults": {
            "min_savings_rate": 0.3,
            "max_savings_rate": 0.85,
        }
    },
    "balanced": {
        "savings_target": 0.2,
        "risk_tolerance": 0.5,
        "constraint_defaults": {
            "min_savings_rate": 0.1,
            "max_savings_rate": 0.6,
        }
    },
    "beginner_friendly": {
        "savings_target": 0.1,
        "risk_tolerance": 0.4,
        "categories": ["essentials", "discretionary", "savings"],
        "constraint_defaults": {
            "min_savings_rate": 0.05,
            "max_savings_rate": 0.3,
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
    
    base_config = get_budget_optimizer_config()
    example_updates = EXAMPLE_CONFIGS[name]
    return update_config(base_config, example_updates)