"""Feature engineering module for spending predictor in Finance Tracker Platform."""

from typing import Any, Dict, List, Optional, Union
import numpy as np
import pandas as pd
from datetime import datetime, timedelta
from sklearn.preprocessing import StandardScaler, LabelEncoder
from sklearn.cluster import KMeans

from config import get_logger

logger = get_logger(__name__)


class SpendingFeatureEngineer:
    """Feature engineer for spending prediction features."""
    
    def __init__(self):
        """Initialize spending feature engineer."""
        self.feature_configs = {}
        self.scalers = {}
        self.encoders = {}
        self.clusters = {}
        self.stats = {}
        self.is_fitted = False
        
        logger.info("SpendingFeatureEngineer initialized")
    
    def fit(self, df: pd.DataFrame) -> 'SpendingFeatureEngineer':
        """Fit the feature engineer on training data.
        
        Args:
            df: Training dataframe with spending data
            
        Returns:
            Self for chaining
        """
        # Calculate statistics for various features
        if 'amount' in df.columns:
            self.stats['amount'] = {
                'mean': df['amount'].mean(),
                'std': df['amount'].std(),
                'median': df['amount'].median(),
                'q25': df['amount'].quantile(0.25),
                'q75': df['amount'].quantile(0.75),
            }
        
        if 'date' in df.columns:
            df_with_date = df.copy()
            df_with_date['date'] = pd.to_datetime(df_with_date['date'])
            
            # Calculate seasonal patterns
            monthly_totals = df_with_date.groupby(df_with_date['date'].dt.to_period('M'))['amount'].sum()
            self.stats['seasonal'] = monthly_totals.groupby(monthly_totals.index.month).mean().to_dict()
        
        if 'user_id' in df.columns:
            # User-based statistics
            user_stats = df.groupby('user_id').agg({
                'amount': ['mean', 'std', 'median', 'sum'],
                'date': ['count', 'min', 'max']
            }).round(2)
            
            # Flatten column names
            user_stats.columns = ['_'.join(col).strip() for col in user_stats.columns]
            self.stats['user_stats'] = user_stats.to_dict('index')
        
        # Fit scalers for numerical features
        numerical_features = ['amount', 'days_since_last_transaction', 'avg_monthly_spending']
        for feature in numerical_features:
            if feature in df.columns:
                self.scalers[feature] = StandardScaler()
                self.scalers[feature].fit(df[[feature]].fillna(0))
        
        # Fit encoders for categorical features
        categorical_features = ['category', 'merchant']
        for feature in categorical_features:
            if feature in df.columns:
                self.encoders[feature] = LabelEncoder()
                unique_vals = df[feature].astype(str).unique()
                self.encoders[feature].fit(unique_vals)
        
        self.is_fitted = True
        logger.info(f"SpendingFeatureEngineer fitted on {len(df)} samples")
        return self
    
    def transform(self, df: pd.DataFrame) -> pd.DataFrame:
        """Transform the dataframe using fitted feature engineering.
        
        Args:
            df: Dataframe to transform
            
        Returns:
            Transformed dataframe with engineered features
        """
        if not self.is_fitted:
            raise ValueError("Feature engineer must be fitted before transform")
        
        df_engineered = df.copy()
        
        # Add temporal features
        if 'date' in df_engineered.columns:
            df_engineered['date'] = pd.to_datetime(df_engineered['date'])
            df_engineered['month'] = df_engineered['date'].dt.month
            df_engineered['day_of_week'] = df_engineered['date'].dt.dayofweek
            df_engineered['day_of_month'] = df_engineered['date'].dt.day
            df_engineered['quarter'] = df_engineered['date'].dt.quarter
            df_engineered['year'] = df_engineered['date'].dt.year
            
            # Weekend indicator
            df_engineered['is_weekend'] = (df_engineered['day_of_week'] >= 5).astype(int)
            
            # Days from beginning of month
            df_engineered['days_from_month_start'] = df_engineered['date'].dt.day
            
            # Days from end of month
            df_engineered['days_to_month_end'] = (
                df_engineered['date'].dt.days_in_month - df_engineered['date'].dt.day
            )
        
        # Add amount-based features
        if 'amount' in df_engineered.columns:
            # Amount relative to user's average
            if 'user_id' in df_engineered.columns and 'user_stats' in self.stats:
                df_engineered['amount_vs_user_avg'] = df_engineered.apply(
                    lambda row: row['amount'] / self.stats['user_stats'].get(row['user_id'], {}).get('amount_mean', 1.0),
                    axis=1
                )
            
            # Amount quantile buckets
            if 'amount' in self.stats:
                q25 = self.stats['amount']['q25']
                q75 = self.stats['amount']['q75']
                df_engineered['amount_bucket'] = df_engineered['amount'].apply(
                    lambda x: 'low' if x <= q25 else ('high' if x >= q75 else 'medium')
                )
                df_engineered['amount_bucket_encoded'] = pd.Categorical(
                    df_engineered['amount_bucket']
                ).codes
        
        # Add user-based features
        if 'user_id' in df_engineered.columns:
            # Transaction frequency features
            user_transaction_counts = df_engineered.groupby('user_id').size()
            df_engineered['user_transaction_count'] = df_engineered['user_id'].map(user_transaction_counts)
            
            # User spending patterns
            if 'user_stats' in self.stats:
                df_engineered['user_avg_spending'] = df_engineered['user_id'].map(
                    lambda uid: self.stats['user_stats'].get(uid, {}).get('amount_mean', 0.0)
                )
                df_engineered['user_total_spending'] = df_engineered['user_id'].map(
                    lambda uid: self.stats['user_stats'].get(uid, {}).get('amount_sum', 0.0)
                )
        
        # Add categorical encodings
        for feature in ['category', 'merchant']:
            if feature in df_engineered.columns and feature in self.encoders:
                # Handle unknown categories
                df_engineered[f'{feature}_encoded'] = df_engineered[feature].apply(
                    lambda x: x if x in self.encoders[feature].classes_ else self.encoders[feature].classes_[0]
                )
                df_engineered[f'{feature}_encoded'] = self.encoders[feature].transform(
                    df_engineered[f'{feature}_encoded']
                )
        
        # Add seasonal features
        if 'month' in df_engineered.columns and 'seasonal' in self.stats:
            df_engineered['seasonal_factor'] = df_engineered['month'].map(self.stats['seasonal']).fillna(1.0)
        
        # Add lagged features (simplified)
        if 'user_id' in df_engineered.columns and 'date' in df_engineered.columns and 'amount' in df_engineered.columns:
            df_engineered = df_engineered.sort_values(['user_id', 'date'])
            df_engineered['prev_amount'] = df_engineered.groupby('user_id')['amount'].shift(1).fillna(0)
            df_engineered['amount_change'] = df_engineered['amount'] - df_engineered['prev_amount']
            df_engineered['amount_change_pct'] = df_engineered['amount_change'] / df_engineered['prev_amount'].replace(0, 1)
        
        # Add rolling averages
        if 'user_id' in df_engineered.columns and 'date' in df_engineered.columns and 'amount' in df_engineered.columns:
            df_engineered = df_engineered.sort_values(['user_id', 'date'])
            df_engineered['amount_ma_3'] = df_engineered.groupby('user_id')['amount'].transform(
                lambda x: x.rolling(window=3, min_periods=1).mean()
            )
            df_engineered['amount_ma_7'] = df_engineered.groupby('user_id')['amount'].transform(
                lambda x: x.rolling(window=7, min_periods=1).mean()
            )
        
        return df_engineered
    
    def fit_transform(self, df: pd.DataFrame) -> pd.DataFrame:
        """Fit and transform in one step.
        
        Args:
            df: Dataframe to fit and transform
            
        Returns:
            Transformed dataframe with engineered features
        """
        return self.fit(df).transform(df)
    
    def create_features(self, df: pd.DataFrame) -> pd.DataFrame:
        """Create all engineered features for spending prediction.
        
        Args:
            df: Input dataframe with raw features
            
        Returns:
            Dataframe with all engineered features
        """
        df_features = df.copy()
        
        # Apply transformations
        df_features = self.transform(df_features)
        
        # Ensure all necessary features exist with defaults
        required_features = [
            'month', 'day_of_week', 'day_of_month', 'quarter', 'year',
            'is_weekend', 'days_from_month_start', 'days_to_month_end',
            'amount_vs_user_avg', 'amount_bucket_encoded', 'user_transaction_count',
            'user_avg_spending', 'user_total_spending', 'seasonal_factor',
            'prev_amount', 'amount_change', 'amount_change_pct',
            'amount_ma_3', 'amount_ma_7'
        ]
        
        for feature in required_features:
            if feature not in df_features.columns:
                df_features[feature] = 0  # Default value
        
        return df_features
    
    def get_feature_names(self) -> List[str]:
        """Get names of features that will be generated.
        
        Returns:
            List of feature names
        """
        # This is a simplified version - in practice, you'd return the actual feature names
        # based on what was created during fit/transform
        return [
            'month', 'day_of_week', 'day_of_month', 'quarter', 'year',
            'is_weekend', 'days_from_month_start', 'days_to_month_end',
            'amount_vs_user_avg', 'amount_bucket_encoded', 'user_transaction_count',
            'user_avg_spending', 'user_total_spending', 'seasonal_factor',
            'prev_amount', 'amount_change', 'amount_change_pct',
            'amount_ma_3', 'amount_ma_7'
        ]
    
    def get_feature_descriptions(self) -> Dict[str, str]:
        """Get descriptions of engineered features.
        
        Returns:
            Dictionary mapping feature names to descriptions
        """
        return {
            'month': 'Month of the transaction',
            'day_of_week': 'Day of the week (0=Monday)',
            'day_of_month': 'Day of the month',
            'quarter': 'Quarter of the year',
            'year': 'Year of the transaction',
            'is_weekend': 'Indicator if transaction was on weekend',
            'days_from_month_start': 'Days from beginning of month',
            'days_to_month_end': 'Days until end of month',
            'amount_vs_user_avg': 'Amount relative to user\'s average spending',
            'amount_bucket_encoded': 'Quantile bucket of amount (low/med/high)',
            'user_transaction_count': 'Total number of transactions for user',
            'user_avg_spending': 'Average spending amount for user',
            'user_total_spending': 'Total spending amount for user',
            'seasonal_factor': 'Seasonal adjustment factor',
            'prev_amount': 'Previous transaction amount',
            'amount_change': 'Change from previous amount',
            'amount_change_pct': 'Percentage change from previous amount',
            'amount_ma_3': '3-day moving average of amount',
            'amount_ma_7': '7-day moving average of amount'
        }