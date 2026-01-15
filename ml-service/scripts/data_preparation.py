#!/usr/bin/env python3
"""
Data preparation script for Finance Tracker Platform ML models.

This script prepares raw financial data for training ML models.
"""

import argparse
import os
import sys
import logging
from datetime import datetime
from typing import Optional, Dict, Any, List
import pandas as pd
import numpy as np
from sklearn.preprocessing import StandardScaler, LabelEncoder, OneHotEncoder
from sklearn.impute import SimpleImputer
import json

# Add the src directory to the path so we can import our modules
sys.path.insert(0, os.path.join(os.path.dirname(__file__), '..', 'src'))

from utils.logger import get_logger
from data.preprocessing.preprocessor import DataPreprocessor
from data.feature_engineering.feature_extractor import FeatureExtractor


def setup_logging(log_file: Optional[str] = None) -> logging.Logger:
    """Setup logging for the data preparation process."""
    logger = get_logger("data_preparation", log_file=log_file)
    return logger


def load_raw_data(input_path: str) -> pd.DataFrame:
    """Load raw data from various formats."""
    logger = get_logger("data_preparation")
    
    file_ext = os.path.splitext(input_path)[1].lower()
    
    if file_ext == '.csv':
        df = pd.read_csv(input_path)
    elif file_ext in ['.xlsx', '.xls']:
        df = pd.read_excel(input_path)
    elif file_ext == '.json':
        df = pd.read_json(input_path)
    elif file_ext == '.parquet':
        df = pd.read_parquet(input_path)
    else:
        raise ValueError(f"Unsupported file format: {file_ext}")
    
    logger.info(f"Loaded {len(df)} rows and {len(df.columns)} columns from {input_path}")
    return df


def clean_data(df: pd.DataFrame, cleaning_config: Dict[str, Any]) -> pd.DataFrame:
    """Apply data cleaning operations."""
    logger = get_logger("data_preparation")
    logger.info("Starting data cleaning...")
    
    initial_rows = len(df)
    
    # Handle missing values
    if cleaning_config.get('handle_missing', True):
        missing_strategy = cleaning_config.get('missing_strategy', 'drop_rows')
        if missing_strategy == 'drop_rows':
            df = df.dropna()
        elif missing_strategy == 'drop_cols':
            df = df.dropna(axis=1)
        elif missing_strategy == 'fill_mean':
            numeric_cols = df.select_dtypes(include=[np.number]).columns
            df[numeric_cols] = df[numeric_cols].fillna(df[numeric_cols].mean())
        elif missing_strategy == 'fill_median':
            numeric_cols = df.select_dtypes(include=[np.number]).columns
            df[numeric_cols] = df[numeric_cols].fillna(df[numeric_cols].median())
        elif missing_strategy == 'fill_mode':
            for col in df.columns:
                df[col] = df[col].fillna(df[col].mode().iloc[0] if not df[col].mode().empty else '')
    
    # Remove duplicates
    if cleaning_config.get('remove_duplicates', True):
        df = df.drop_duplicates()
    
    # Handle outliers
    if cleaning_config.get('handle_outliers', True):
        outlier_method = cleaning_config.get('outlier_method', 'iqr')
        numeric_cols = df.select_dtypes(include=[np.number]).columns
        
        if outlier_method == 'iqr':
            for col in numeric_cols:
                Q1 = df[col].quantile(0.25)
                Q3 = df[col].quantile(0.75)
                IQR = Q3 - Q1
                lower_bound = Q1 - 1.5 * IQR
                upper_bound = Q3 + 1.5 * IQR
                df = df[(df[col] >= lower_bound) & (df[col] <= upper_bound)]
        elif outlier_method == 'zscore':
            z_threshold = cleaning_config.get('zscore_threshold', 3)
            for col in numeric_cols:
                z_scores = np.abs((df[col] - df[col].mean()) / df[col].std())
                df = df[z_scores < z_threshold]
    
    logger.info(f"Data cleaning completed. Rows reduced from {initial_rows} to {len(df)}")
    return df


def transform_features(df: pd.DataFrame, transformation_config: Dict[str, Any]) -> pd.DataFrame:
    """Apply feature transformations."""
    logger = get_logger("data_preparation")
    logger.info("Starting feature transformations...")
    
    # Apply transformations
    for transform in transformation_config.get('transforms', []):
        if transform['type'] == 'normalize':
            cols = transform['columns']
            scaler = StandardScaler()
            df[cols] = scaler.fit_transform(df[cols])
        elif transform['type'] == 'log_transform':
            cols = transform['columns']
            for col in cols:
                df[col] = np.log1p(df[col])  # log(1+x) to handle zeros
        elif transform['type'] == 'one_hot_encode':
            col = transform['column']
            if col in df.columns:
                dummies = pd.get_dummies(df[col], prefix=col)
                df = pd.concat([df, dummies], axis=1)
                if transform.get('drop_original', True):
                    df = df.drop(col, axis=1)
        elif transform['type'] == 'label_encode':
            col = transform['column']
            if col in df.columns:
                le = LabelEncoder()
                df[col] = le.fit_transform(df[col].astype(str))
    
    logger.info(f"Feature transformations completed. New shape: {df.shape}")
    return df


def create_features(df: pd.DataFrame, feature_config: Dict[str, Any]) -> pd.DataFrame:
    """Create new features based on configuration."""
    logger = get_logger("data_preparation")
    logger.info("Starting feature creation...")
    
    # Create datetime-based features if date column is specified
    date_col = feature_config.get('date_column')
    if date_col and date_col in df.columns:
        df[date_col] = pd.to_datetime(df[date_col])
        df['year'] = df[date_col].dt.year
        df['month'] = df[date_col].dt.month
        df['day'] = df[date_col].dt.day
        df['day_of_week'] = df[date_col].dt.dayofweek
        df['quarter'] = df[date_col].dt.quarter
        df['is_weekend'] = df[date_col].dt.dayofweek >= 5
    
    # Create amount-based features if amount column is specified
    amount_col = feature_config.get('amount_column')
    if amount_col and amount_col in df.columns:
        df[f'{amount_col}_log'] = np.log1p(df[amount_col])
        df[f'{amount_col}_squared'] = df[amount_col] ** 2
        
        # Rolling windows if user_id is specified
        user_col = feature_config.get('user_id_column')
        if user_col and user_col in df.columns:
            df = df.sort_values([user_col, date_col]) if date_col else df.sort_values(user_col)
            for window in [3, 5, 10]:
                df[f'{amount_col}_rolling_mean_{window}'] = df.groupby(user_col)[amount_col].transform(
                    lambda x: x.rolling(window=window, min_periods=1).mean()
                )
                df[f'{amount_col}_rolling_std_{window}'] = df.groupby(user_col)[amount_col].transform(
                    lambda x: x.rolling(window=window, min_periods=1).std().fillna(0)
                )
    
    logger.info(f"Feature creation completed. New shape: {df.shape}")
    return df


def prepare_data(
    input_path: str,
    output_path: str,
    config_path: Optional[str] = None
) -> str:
    """Prepare data according to the specified configuration."""
    logger = get_logger("data_preparation")
    
    # Default configuration
    default_config = {
        "cleaning": {
            "handle_missing": True,
            "missing_strategy": "drop_rows",
            "remove_duplicates": True,
            "handle_outliers": True,
            "outlier_method": "iqr"
        },
        "transformations": {
            "transforms": []
        },
        "feature_creation": {
            "date_column": "date",
            "amount_column": "amount",
            "user_id_column": "user_id"
        }
    }
    
    # Load configuration if provided
    config = default_config
    if config_path:
        logger.info(f"Loading configuration from {config_path}")
        with open(config_path, 'r') as f:
            config = {**default_config, **json.load(f)}
    
    try:
        logger.info(f"Starting data preparation for {input_path}")
        logger.info(f"Output path: {output_path}")
        
        # Load raw data
        df = load_raw_data(input_path)
        
        # Apply cleaning
        df = clean_data(df, config['cleaning'])
        
        # Apply transformations
        df = transform_features(df, config['transformations'])
        
        # Create new features
        df = create_features(df, config['feature_creation'])
        
        # Ensure output directory exists
        output_dir = os.path.dirname(output_path)
        if output_dir:
            os.makedirs(output_dir, exist_ok=True)
        
        # Save prepared data
        file_ext = os.path.splitext(output_path)[1].lower()
        if file_ext == '.csv':
            df.to_csv(output_path, index=False)
        elif file_ext in ['.xlsx', '.xls']:
            df.to_excel(output_path, index=False)
        elif file_ext == '.json':
            df.to_json(output_path, orient='records', date_format='iso')
        elif file_ext == '.parquet':
            df.to_parquet(output_path, index=False)
        else:
            # Default to CSV
            df.to_csv(output_path, index=False)
        
        logger.info(f"Data preparation completed. Saved to {output_path}")
        logger.info(f"Final dataset shape: {df.shape}")
        
        # Log preparation summary
        summary = {
            "input_path": input_path,
            "output_path": output_path,
            "initial_shape": str(df.shape),  # This will be updated after cleaning
            "final_shape": str(df.shape),
            "preparation_timestamp": datetime.now().isoformat(),
            "configuration": config
        }
        
        summary_path = output_path.replace('.', '_summary.')[:-4] + '.json'
        with open(summary_path, 'w') as f:
            json.dump(summary, f, indent=2)
        
        logger.info(f"Preparation summary saved to {summary_path}")
        
        return output_path
        
    except Exception as e:
        logger.error(f"Data preparation failed: {str(e)}", exc_info=True)
        raise


def main():
    parser = argparse.ArgumentParser(description="Prepare financial data for ML model training")
    parser.add_argument("--input-path", type=str, required=True,
                       help="Path to input raw data file")
    parser.add_argument("--output-path", type=str, required=True,
                       help="Path to save prepared data file")
    parser.add_argument("--config-path", type=str,
                       help="Path to configuration JSON file")
    parser.add_argument("--date-column", type=str, default="date",
                       help="Name of the date column (default: date)")
    parser.add_argument("--amount-column", type=str, default="amount",
                       help="Name of the amount column (default: amount)")
    parser.add_argument("--user-id-column", type=str, default="user_id",
                       help="Name of the user ID column (default: user_id)")
    parser.add_argument("--log-file", type=str,
                       help="Path to log file")
    
    args = parser.parse_args()
    
    # Setup logging
    logger = setup_logging(args.log_file)
    
    try:
        # Prepare configuration
        config = {
            "feature_creation": {
                "date_column": args.date_column,
                "amount_column": args.amount_column,
                "user_id_column": args.user_id_column
            }
        }
        
        # If config path is provided, merge with command line args
        if args.config_path:
            with open(args.config_path, 'r') as f:
                file_config = json.load(f)
                config = {**file_config, **config}
        
        # Run data preparation
        output_path = prepare_data(
            input_path=args.input_path,
            output_path=args.output_path,
            config_path=None  # We're passing config via parameters
        )
        
        print(f"Data preparation completed successfully!")
        print(f"Input: {args.input_path}")
        print(f"Output: {output_path}")
        
    except KeyboardInterrupt:
        logger.info("Data preparation interrupted by user")
        sys.exit(1)
    except Exception as e:
        logger.error(f"Data preparation failed: {str(e)}", exc_info=True)
        sys.exit(1)


if __name__ == "__main__":
    main()