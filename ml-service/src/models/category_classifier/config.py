"""Configuration module for category classifier in Finance Tracker Platform."""

from typing import Dict, Any, List

# Default configuration for category classifier
CATEGORY_CLASSIFIER_CONFIG: Dict[str, Any] = {
    "model_type": "random_forest",
    "n_estimators": 100,
    "max_depth": 10,
    "random_state": 42,
    "tfidf_max_features": 10000,
    "tfidf_ngram_range": (1, 2),
    "categories": [
        "groceries", "dining", "transportation", "shopping", 
        "utilities", "entertainment", "healthcare", "education",
        "travel", "personal_care", "other"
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
        "scoring": "f1_weighted",
        "early_stopping": True,
        "patience": 10
    },
    "prediction": {
        "confidence_threshold": 0.7,
        "top_k_predictions": 3,
    },
    "validation": {
        "min_samples": 10,
        "acceptable_accuracy": 0.8,  # Min acceptable accuracy
        "acceptable_f1": 0.75,      # Min acceptable F1 score
    },
    "feature_engineering": {
        "enable_tfidf": True,
        "enable_scaling": True,
        "enable_encoding": True,
        "enable_temporal_features": True,
        "enable_amount_features": True,
        "enable_merchant_features": True,
    },
    "text_processing": {
        "use_nltk": True,
        "remove_stopwords": True,
        "lemmatize": True,
        "max_text_length": 100,
    },
    "data_requirements": {
        "min_transactions_per_category": 5,
        "required_columns": ["description", "merchant", "amount", "date"],
    }
}


def get_category_classifier_config() -> Dict[str, Any]:
    """Get the default configuration for category classifier.
    
    Returns:
        Dictionary with category classifier configuration
    """
    return CATEGORY_CLASSIFIER_CONFIG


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
    "accurate": {
        "n_estimators": 200,
        "max_depth": 20,
        "tfidf_max_features": 15000,
        "categories": [
            "groceries", "dining", "transportation", "shopping", 
            "utilities", "entertainment", "healthcare", "education",
            "travel", "personal_care", "subscriptions", "gifts_donations",
            "financial", "business_services", "home", "auto_transport",
            "kids", "pets", "other"
        ]
    },
    "fast": {
        "model_type": "logistic_regression",
        "tfidf_max_features": 5000,
        "categories": ["groceries", "dining", "transportation", "other"]
    },
    "balanced": {
        "n_estimators": 100,
        "max_depth": 10,
        "tfidf_max_features": 10000,
        "categories": [
            "groceries", "dining", "transportation", "shopping", 
            "utilities", "entertainment", "healthcare", "education",
            "travel", "personal_care", "other"
        ]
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
    
    base_config = get_category_classifier_config()
    example_updates = EXAMPLE_CONFIGS[name]
    return update_config(base_config, example_updates)