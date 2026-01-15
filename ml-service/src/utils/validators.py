import numpy as np
import pandas as pd
from typing import Any, Dict, List, Union, Optional
from datetime import datetime
import re


def validate_input(data: Any, schema: Optional[Dict] = None) -> bool:
    """Validate input data against a schema.
    
    Args:
        data: Input data to validate
        schema: Schema defining expected structure and types
        
    Returns:
        True if validation passes, False otherwise
    """
    if schema is None:
        # Basic validation for common data types
        if isinstance(data, (pd.DataFrame, pd.Series)):
            return not data.empty
        elif isinstance(data, np.ndarray):
            return data.size > 0
        elif isinstance(data, (list, tuple)):
            return len(data) > 0
        else:
            return data is not None
    
    # Validate against schema
    if isinstance(data, pd.DataFrame):
        # Validate DataFrame columns and types
        for col, expected_type in schema.items():
            if col not in data.columns:
                raise ValueError(f"Missing required column: {col}")
            
            if expected_type == 'numeric':
                if not pd.api.types.is_numeric_dtype(data[col]):
                    raise TypeError(f"Column {col} should be numeric, got {data[col].dtype}")
            elif expected_type == 'categorical':
                if not pd.api.types.is_object_dtype(data[col]) and not pd.api.types.is_categorical_dtype(data[col]):
                    raise TypeError(f"Column {col} should be categorical, got {data[col].dtype}")
            elif expected_type == 'datetime':
                if not pd.api.types.is_datetime64_any_dtype(data[col]):
                    raise TypeError(f"Column {col} should be datetime, got {data[col].dtype}")
    elif isinstance(data, dict):
        # Validate dictionary keys and value types
        for key, expected_type in schema.items():
            if key not in data:
                raise ValueError(f"Missing required key: {key}")
            
            if expected_type == 'numeric' and not isinstance(data[key], (int, float, np.number)):
                raise TypeError(f"Value for key {key} should be numeric, got {type(data[key])}")
            elif expected_type == 'string' and not isinstance(data[key], str):
                raise TypeError(f"Value for key {key} should be string, got {type(data[key])}")
            elif expected_type == 'list' and not isinstance(data[key], list):
                raise TypeError(f"Value for key {key} should be list, got {type(data[key])}")
    
    return True


def validate_model_config(config: Dict[str, Any]) -> bool:
    """Validate model configuration dictionary.
    
    Args:
        config: Model configuration dictionary
        
    Returns:
        True if validation passes, False otherwise
    """
    required_keys = ['model_type', 'features', 'target']
    
    for key in required_keys:
        if key not in config:
            raise ValueError(f"Missing required configuration key: {key}")
    
    # Validate model type
    valid_model_types = [
        'spending_predictor', 'category_classifier', 'anomaly_detector', 
        'budget_optimizer', 'savings_forecaster'
    ]
    if config['model_type'] not in valid_model_types:
        raise ValueError(f"Invalid model_type: {config['model_type']}. Valid types: {valid_model_types}")
    
    # Validate features
    if not isinstance(config['features'], (list, tuple)):
        raise TypeError("Features should be a list or tuple")
    
    if len(config['features']) == 0:
        raise ValueError("Features list cannot be empty")
    
    # Validate target
    if not isinstance(config['target'], str):
        raise TypeError("Target should be a string")
    
    # Validate optional parameters
    if 'hyperparameters' in config and not isinstance(config['hyperparameters'], dict):
        raise TypeError("Hyperparameters should be a dictionary")
    
    if 'validation_split' in config:
        if not isinstance(config['validation_split'], (int, float)) or not (0 <= config['validation_split'] <= 1):
            raise ValueError("Validation split should be a float between 0 and 1")
    
    if 'epochs' in config and not isinstance(config['epochs'], int):
        raise TypeError("Epochs should be an integer")
    
    if 'batch_size' in config and not isinstance(config['batch_size'], int):
        raise TypeError("Batch size should be an integer")
    
    return True


def validate_data_quality(df: pd.DataFrame) -> Dict[str, Union[int, float]]:
    """Validate data quality and return statistics.
    
    Args:
        df: DataFrame to validate
        
    Returns:
        Dictionary containing data quality statistics
    """
    stats = {
        'total_rows': len(df),
        'total_columns': len(df.columns),
        'missing_values': df.isnull().sum().sum(),
        'duplicate_rows': df.duplicated().sum(),
        'columns_with_missing_values': len([col for col in df.columns if df[col].isnull().any()])
    }
    
    # Calculate missing percentage
    total_cells = stats['total_rows'] * stats['total_columns']
    stats['missing_percentage'] = (stats['missing_values'] / total_cells) * 100 if total_cells > 0 else 0
    
    return stats


def validate_numerical_range(series: pd.Series, min_val: Optional[float] = None, max_val: Optional[float] = None) -> bool:
    """Validate that a numerical series is within the specified range.
    
    Args:
        series: Numerical series to validate
        min_val: Minimum allowed value
        max_val: Maximum allowed value
        
    Returns:
        True if validation passes, False otherwise
    """
    if not pd.api.types.is_numeric_dtype(series):
        raise TypeError("Series should be numeric")
    
    series_clean = series.dropna()
    
    if min_val is not None and series_clean.min() < min_val:
        raise ValueError(f"Values in series are below minimum allowed value {min_val}")
    
    if max_val is not None and series_clean.max() > max_val:
        raise ValueError(f"Values in series are above maximum allowed value {max_val}")
    
    return True


def validate_datetime_format(date_str: str, format_str: str = "%Y-%m-%d") -> bool:
    """Validate that a date string matches the expected format.
    
    Args:
        date_str: Date string to validate
        format_str: Expected date format
        
    Returns:
        True if validation passes, False otherwise
    """
    try:
        datetime.strptime(date_str, format_str)
        return True
    except ValueError:
        return False


def validate_email_format(email: str) -> bool:
    """Validate email format using regex.
    
    Args:
        email: Email string to validate
        
    Returns:
        True if validation passes, False otherwise
    """
    pattern = r'^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$'
    return re.match(pattern, email) is not None


def validate_phone_number(phone: str, country_code: str = "+1") -> bool:
    """Validate phone number format.
    
    Args:
        phone: Phone number string to validate
        country_code: Country code for validation
        
    Returns:
        True if validation passes, False otherwise
    """
    # Remove all non-digit characters
    clean_phone = re.sub(r'\D', '', phone)
    
    if country_code == "+1":
        # US phone number: 10 digits
        return len(clean_phone) == 10
    else:
        # Generic validation: at least 7 digits, max 15
        return 7 <= len(clean_phone) <= 15