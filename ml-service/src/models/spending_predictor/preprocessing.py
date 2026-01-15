"""Preprocessing module for spending predictor in Finance Tracker Platform."""

from typing import Any, Dict, List, Optional, Union
import numpy as np
import pandas as pd
from datetime import datetime, timedelta
from sklearn.preprocessing import StandardScaler, LabelEncoder
from sklearn.impute import SimpleImputer

from config import get_logger

logger = get_logger(__name__)


class SpendingPreprocessor:
    """Preprocessor for spending prediction features."""
    
    def __init__(self):
        """Initialize spending preprocessor."""
        self.scalers = {}
        self.encoders = {}
        self.imputers = {}
        self.feature_stats = {}
        self.is_fitted = False
        
        # Define feature groups
        self.numeric_features = [
            'amount', 'days_since_last_transaction', 'avg_monthly_spending',
            'spending_trend', 'seasonality_factor'
        ]
        self.categorical_features = ['category', 'merchant']
        self.temporal_features = ['month', 'day_of_week', 'day_of_month', 'quarter']
        
        logger.info("SpendingPreprocessor initialized")
    
    def fit(self, df: pd.DataFrame) -> 'SpendingPreprocessor':
        """Fit the preprocessor on training data.
        
        Args:
            df: Training dataframe with spending data
            
        Returns:
            Self for chaining
        """
        # Identify all available features in the dataset
        available_numeric = [f for f in self.numeric_features if f in df.columns]
        available_categorical = [f for f in self.categorical_features if f in df.columns]
        available_temporal = [f for f in self.temporal_features if f in df.columns]
        
        # Fit scalers for numeric features
        for feature in available_numeric:
            if feature not in self.scalers:
                self.scalers[feature] = StandardScaler()
            self.scalers[feature].fit(df[[feature]].fillna(0))
        
        # Fit encoders for categorical features
        for feature in available_categorical:
            if feature not in self.encoders:
                self.encoders[feature] = LabelEncoder()
            # Handle unknown categories by fitting on unique values
            unique_vals = df[feature].astype(str).unique()
            self.encoders[feature].fit(unique_vals)
        
        # Store feature statistics for temporal features
        for feature in available_temporal:
            self.feature_stats[feature] = {
                'mean': df[feature].mean(),
                'std': df[feature].std()
            }
        
        self.is_fitted = True
        logger.info(f"SpendingPreprocessor fitted on {len(df)} samples")
        return self
    
    def transform(self, df: pd.DataFrame) -> pd.DataFrame:
        """Transform the dataframe using fitted preprocessors.
        
        Args:
            df: Dataframe to transform
            
        Returns:
            Transformed dataframe
        """
        if not self.is_fitted:
            raise ValueError("Preprocessor must be fitted before transform")
        
        df_transformed = df.copy()
        
        # Transform numeric features
        available_numeric = [f for f in self.numeric_features if f in df.columns]
        for feature in available_numeric:
            if feature in self.scalers:
                # Handle missing values before scaling
                df_feature = df_transformed[[feature]].copy()
                df_feature = df_feature.fillna(df_feature.mean())
                df_transformed[feature] = self.scalers[feature].transform(df_feature)
        
        # Transform categorical features
        available_categorical = [f for f in self.categorical_features if f in df.columns]
        for feature in available_categorical:
            if feature in self.encoders:
                # Handle unknown categories by assigning them a default value
                unique_vals = df_transformed[feature].astype(str).unique()
                known_vals = set(self.encoders[feature].classes_)
                
                # Replace unknown values with a default (e.g., the most frequent known value)
                df_transformed[feature] = df_transformed[feature].astype(str)
                df_transformed[feature] = df_transformed[feature].apply(
                    lambda x: x if x in known_vals else self.encoders[feature].classes_[0]
                )
                
                # Transform using the encoder
                df_transformed[feature] = self.encoders[feature].transform(df_transformed[feature])
        
        # Transform temporal features (normalize them)
        available_temporal = [f for f in self.temporal_features if f in df.columns]
        for feature in available_temporal:
            if feature in self.feature_stats:
                mean_val = self.feature_stats[feature]['mean']
                std_val = self.feature_stats[feature]['std']
                if std_val != 0:
                    df_transformed[feature] = (df_transformed[feature] - mean_val) / std_val
                else:
                    df_transformed[feature] = df_transformed[feature] - mean_val
        
        return df_transformed
    
    def fit_transform(self, df: pd.DataFrame) -> pd.DataFrame:
        """Fit and transform in one step.
        
        Args:
            df: Dataframe to fit and transform
            
        Returns:
            Transformed dataframe
        """
        return self.fit(df).transform(df)
    
    def prepare_features(self, df: pd.DataFrame, target_column: Optional[str] = None) -> tuple:
        """Prepare features for spending prediction.
        
        Args:
            df: Raw transaction dataframe
            target_column: Name of target column (if any)
            
        Returns:
            Tuple of (features_df, target_series) if target_column provided, else (features_df, None)
        """
        df_enriched = df.copy()
        
        # Extract temporal features if date column exists
        if 'date' in df_enriched.columns:
            df_enriched['date'] = pd.to_datetime(df_enriched['date'])
            df_enriched['month'] = df_enriched['date'].dt.month
            df_enriched['day_of_week'] = df_enriched['date'].dt.dayofweek
            df_enriched['day_of_month'] = df_enriched['date'].dt.day
            df_enriched['quarter'] = df_enriched['date'].dt.quarter
            
            # Calculate days since last transaction
            df_enriched = df_enriched.sort_values(['user_id', 'date'])
            df_enriched['days_since_last_transaction'] = df_enriched.groupby('user_id')['date'].diff().dt.days.fillna(0)
        
        # Calculate additional spending features
        if 'user_id' in df_enriched.columns and 'amount' in df_enriched.columns:
            # Average monthly spending
            monthly_spending = df_enriched.groupby(['user_id', df_enriched['date'].dt.to_period('M')])['amount'].sum().reset_index()
            monthly_spending_avg = monthly_spending.groupby('user_id')['amount'].mean().rename('avg_monthly_spending')
            df_enriched = df_enriched.merge(monthly_spending_avg, left_on='user_id', right_index=True, how='left')
            
            # Spending trend (simplified)
            df_enriched['spending_trend'] = df_enriched.groupby('user_id')['amount'].pct_change().fillna(0)
        
        # Add seasonality factor (simplified)
        if 'month' in df_enriched.columns:
            # Seasonal adjustment based on month (example values)
            seasonality_map = {
                12: 1.2,  # December higher spending
                11: 1.1,  # November higher spending (Black Friday)
                1: 0.9,   # January lower spending
                2: 0.85,  # February lower spending
                6: 1.05,  # June higher spending (summer)
                7: 1.05,  # July higher spending (summer)
                8: 1.05,  # August higher spending (summer)
            }
            df_enriched['seasonality_factor'] = df_enriched['month'].map(seasonality_map).fillna(1.0)
        
        # Select only the features we need
        all_available_features = []
        for feature_list in [self.numeric_features, self.categorical_features, self.temporal_features]:
            for feature in feature_list:
                if feature in df_enriched.columns:
                    all_available_features.append(feature)
        
        X = df_enriched[all_available_features]
        
        # Get target if specified
        y = None
        if target_column and target_column in df_enriched.columns:
            y = df_enriched[target_column]
        
        return X, y
    
    def get_feature_names(self) -> List[str]:
        """Get names of features that will be generated.
        
        Returns:
            List of feature names
        """
        all_features = []
        all_features.extend([f for f in self.numeric_features if f in self.scalers])
        all_features.extend([f for f in self.categorical_features if f in self.encoders])
        all_features.extend([f for f in self.temporal_features if f in self.feature_stats])
        return all_features
    
    def reset(self):
        """Reset the preprocessor to initial state."""
        self.scalers = {}
        self.encoders = {}
        self.imputers = {}
        self.feature_stats = {}
        self.is_fitted = False
        logger.info("SpendingPreprocessor reset")