import pytest
import pandas as pd
import numpy as np
from utils.validators import (
    validate_input, 
    validate_model_config,
    validate_data_quality,
    validate_numerical_range,
    validate_datetime_format,
    validate_email_format,
    validate_phone_number
)


class TestValidators:
    """Unit tests for validator functions."""
    
    def test_validate_input_basic_dataframe(self):
        """Test validating a basic DataFrame."""
        df = pd.DataFrame({
            'col1': [1, 2, 3],
            'col2': ['a', 'b', 'c']
        })
        
        # Should return True for non-empty DataFrame
        assert validate_input(df) is True
    
    def test_validate_input_empty_dataframe(self):
        """Test validating an empty DataFrame."""
        df = pd.DataFrame()
        
        # Should raise ValueError for empty DataFrame
        with pytest.raises(ValueError):
            validate_input(df)
    
    def test_validate_input_with_schema_dataframe(self):
        """Test validating DataFrame with schema."""
        df = pd.DataFrame({
            'amount': [100.0, 200.0, 150.0],
            'category': ['food', 'transport', 'entertainment'],
            'date': pd.date_range('2023-01-01', periods=3)
        })
        
        schema = {
            'amount': 'numeric',
            'category': 'categorical',
            'date': 'datetime'
        }
        
        # Should return True for DataFrame matching schema
        assert validate_input(df, schema) is True
    
    def test_validate_input_with_schema_missing_column(self):
        """Test validating DataFrame with missing column in schema."""
        df = pd.DataFrame({
            'amount': [100.0, 200.0],
            'category': ['food', 'transport']
            # Missing 'date' column
        })
        
        schema = {
            'amount': 'numeric',
            'category': 'categorical',
            'date': 'datetime'  # This column is missing from df
        }
        
        # Should raise ValueError for missing column
        with pytest.raises(ValueError, match="Missing required column: date"):
            validate_input(df, schema)
    
    def test_validate_input_with_schema_wrong_type(self):
        """Test validating DataFrame with wrong column type."""
        df = pd.DataFrame({
            'amount': ['not_a_number', 'also_not_a_number'],  # Should be numeric
            'category': ['food', 'transport']
        })
        
        schema = {
            'amount': 'numeric',
            'category': 'categorical'
        }
        
        # Should raise TypeError for wrong type
        with pytest.raises(TypeError, match="should be numeric"):
            validate_input(df, schema)
    
    def test_validate_model_config_complete(self):
        """Test validating a complete model configuration."""
        config = {
            'model_type': 'spending_predictor',
            'features': ['amount', 'category', 'day_of_week'],
            'target': 'predicted_amount',
            'hyperparameters': {'n_estimators': 100},
            'validation_split': 0.2
        }
        
        # Should return True for valid config
        assert validate_model_config(config) is True
    
    def test_validate_model_config_missing_required_fields(self):
        """Test validating config with missing required fields."""
        config = {
            # Missing 'model_type'
            'features': ['amount', 'category'],
            # Missing 'target'
        }
        
        # Should raise ValueError for missing required fields
        with pytest.raises(ValueError, match="Missing required configuration key: model_type"):
            validate_model_config(config)
    
    def test_validate_model_config_invalid_model_type(self):
        """Test validating config with invalid model type."""
        config = {
            'model_type': 'invalid_model_type',
            'features': ['amount', 'category'],
            'target': 'predicted_amount'
        }
        
        # Should raise ValueError for invalid model type
        with pytest.raises(ValueError, match="Invalid model_type: invalid_model_type"):
            validate_model_config(config)
    
    def test_validate_model_config_invalid_validation_split(self):
        """Test validating config with invalid validation split."""
        config = {
            'model_type': 'spending_predictor',
            'features': ['amount', 'category'],
            'target': 'predicted_amount',
            'validation_split': 1.5  # Invalid: > 1
        }
        
        # Should raise ValueError for invalid validation split
        with pytest.raises(ValueError, match="Validation split should be a float between 0 and 1"):
            validate_model_config(config)
    
    def test_validate_data_quality_complete(self):
        """Test validating data quality of a complete dataset."""
        df = pd.DataFrame({
            'col1': [1, 2, 3, 4, 5],
            'col2': ['a', 'b', 'c', 'd', 'e'],
            'col3': [1.1, 2.2, 3.3, 4.4, 5.5]
        })
        
        quality_stats = validate_data_quality(df)
        
        # Check the structure of the returned stats
        assert 'total_rows' in quality_stats
        assert 'total_columns' in quality_stats
        assert 'missing_values' in quality_stats
        assert 'duplicate_rows' in quality_stats
        assert 'missing_percentage' in quality_stats
        
        # Check values for our clean dataset
        assert quality_stats['total_rows'] == 5
        assert quality_stats['total_columns'] == 3
        assert quality_stats['missing_values'] == 0
        assert quality_stats['duplicate_rows'] == 0
        assert quality_stats['missing_percentage'] == 0.0
    
    def test_validate_data_quality_with_missing_values(self):
        """Test validating data quality with missing values."""
        df = pd.DataFrame({
            'col1': [1, 2, None, 4, 5],
            'col2': ['a', 'b', 'c', None, 'e'],
            'col3': [1.1, 2.2, 3.3, 4.4, 5.5]
        })
        
        quality_stats = validate_data_quality(df)
        
        # Check values for our dataset with missing values
        assert quality_stats['total_rows'] == 5
        assert quality_stats['total_columns'] == 3
        assert quality_stats['missing_values'] == 2  # 1 in col1, 1 in col2
        assert quality_stats['missing_percentage'] == (2 / 15) * 100  # 2 missing out of 15 total cells
        assert quality_stats['columns_with_missing_values'] == 2  # col1 and col2 have missing values
    
    def test_validate_numerical_range_within_bounds(self):
        """Test validating numerical range within bounds."""
        series = pd.Series([1, 2, 3, 4, 5])
        
        # Should return True when values are within bounds
        assert validate_numerical_range(series, min_val=0, max_val=10) is True
    
    def test_validate_numerical_range_outside_bounds(self):
        """Test validating numerical range outside bounds."""
        series = pd.Series([1, 2, 3, 4, 15])  # 15 is above max of 10
        
        # Should raise ValueError when values are outside bounds
        with pytest.raises(ValueError, match="Values in series are above maximum allowed value"):
            validate_numerical_range(series, min_val=0, max_val=10)
    
    def test_validate_datetime_format_valid(self):
        """Test validating valid datetime format."""
        # Should return True for valid date
        assert validate_datetime_format("2023-01-15", "%Y-%m-%d") is True
    
    def test_validate_datetime_format_invalid(self):
        """Test validating invalid datetime format."""
        # Should return False for invalid date
        assert validate_datetime_format("2023-13-45", "%Y-%m-%d") is False  # Invalid month/day
    
    def test_validate_email_format_valid(self):
        """Test validating valid email format."""
        # Should return True for valid email
        assert validate_email_format("user@example.com") is True
        assert validate_email_format("user.name+tag@example-domain.co.uk") is True
    
    def test_validate_email_format_invalid(self):
        """Test validating invalid email format."""
        # Should return False for invalid emails
        assert validate_email_format("invalid-email") is False
        assert validate_email_format("@example.com") is False
        assert validate_email_format("user@") is False
    
    def test_validate_phone_number_us_valid(self):
        """Test validating valid US phone number."""
        # Should return True for valid US phone numbers
        assert validate_phone_number("123-456-7890") is True
        assert validate_phone_number("(123) 456-7890") is True
        assert validate_phone_number("1234567890") is True
        assert validate_phone_number("+1-123-456-7890") is True
    
    def test_validate_phone_number_international_valid(self):
        """Test validating valid international phone number."""
        # Should return True for valid international numbers (within reasonable range)
        assert validate_phone_number("+44 20 7946 0958") is True  # UK number
        assert validate_phone_number("+33 1 23 45 67 89") is True  # French number
    
    def test_validate_phone_number_invalid(self):
        """Test validating invalid phone number."""
        # Should return False for invalid numbers
        assert validate_phone_number("123") is False  # Too short
        assert validate_phone_number("12345678901234567890") is False  # Too long