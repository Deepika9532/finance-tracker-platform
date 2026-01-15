"""Feature extraction module for category classifier in Finance Tracker Platform."""

from typing import Any, Dict, List, Optional, Union
import numpy as np
import pandas as pd
from datetime import datetime, timedelta
from sklearn.preprocessing import StandardScaler, LabelEncoder
from sklearn.feature_extraction.text import TfidfVectorizer

from config import get_logger

logger = get_logger(__name__)


class CategoryFeatureExtractor:
    """Feature extractor for category classification."""
    
    def __init__(self):
        """Initialize category feature extractor."""
        self.text_vectorizers = {}
        self.scalers = {}
        self.encoders = {}
        self.feature_configs = {}
        self.is_fitted = False
        
        logger.info("CategoryFeatureExtractor initialized")
    
    def fit(self, df: pd.DataFrame) -> 'CategoryFeatureExtractor':
        """Fit the feature extractor on training data.
        
        Args:
            df: Training dataframe with transaction data
            
        Returns:
            Self for chaining
        """
        df_processed = df.copy()
        
        # Identify text columns for TF-IDF vectorization
        text_columns = []
        for col in df_processed.columns:
            if df_processed[col].dtype == 'object':  # Likely text column
                text_columns.append(col)
        
        # Fit TF-IDF vectorizers for text columns
        for col in text_columns:
            if col not in self.text_vectorizers:
                self.text_vectorizers[col] = TfidfVectorizer(
                    max_features=1000,
                    ngram_range=(1, 2),
                    stop_words='english',
                    lowercase=True
                )
                
                # Fit on non-null values
                texts = df_processed[col].dropna().astype(str)
                self.text_vectorizers[col].fit(texts)
        
        # Fit scalers for numerical columns
        numeric_columns = df_processed.select_dtypes(include=[np.number]).columns.tolist()
        for col in numeric_columns:
            if col not in self.scalers:
                self.scalers[col] = StandardScaler()
                self.scalers[col].fit(df_processed[[col]])
        
        # Fit encoders for categorical columns
        categorical_columns = df_processed.select_dtypes(include=['object']).columns.tolist()
        for col in categorical_columns:
            if col not in self.encoders and col not in text_columns:
                self.encoders[col] = LabelEncoder()
                # Handle NaN values
                non_null_values = df_processed[col].dropna().astype(str)
                if len(non_null_values) > 0:
                    self.encoders[col].fit(non_null_values)
        
        self.is_fitted = True
        logger.info(f"CategoryFeatureExtractor fitted on {len(df)} samples")
        return self
    
    def transform(self, df: pd.DataFrame) -> pd.DataFrame:
        """Transform the dataframe using fitted feature extraction.
        
        Args:
            df: Dataframe to transform
            
        Returns:
            Transformed dataframe with extracted features
        """
        if not self.is_fitted:
            raise ValueError("Feature extractor must be fitted before transform")
        
        df_extracted = df.copy()
        
        # Apply TF-IDF transformation to text columns
        for col, vectorizer in self.text_vectorizers.items():
            if col in df_extracted.columns:
                # Handle missing values
                texts = df_extracted[col].fillna('').astype(str)
                tfidf_matrix = vectorizer.transform(texts)
                
                # Create new column names for TF-IDF features
                feature_names = [f"{col}_tfidf_{i}" for i in range(tfidf_matrix.shape[1])]
                
                # Add TF-IDF features to dataframe
                for i, feature_name in enumerate(feature_names):
                    df_extracted[feature_name] = tfidf_matrix.toarray()[:, i]
        
        # Apply scaling to numerical columns
        for col, scaler in self.scalers.items():
            if col in df_extracted.columns:
                df_extracted[col] = scaler.transform(df_extracted[[col]])
        
        # Apply encoding to categorical columns
        for col, encoder in self.encoders.items():
            if col in df_extracted.columns:
                # Handle unknown categories and missing values
                def safe_encode(val):
                    if pd.isna(val):
                        return -1  # Use -1 for unknown/missing
                    val_str = str(val)
                    if val_str in encoder.classes_:
                        return encoder.transform([val_str])[0]
                    else:
                        return -1  # Use -1 for unknown categories
                
                df_extracted[f"{col}_encoded"] = df_extracted[col].apply(safe_encode)
        
        # Create additional categorical features
        df_extracted = self._create_additional_features(df_extracted)
        
        return df_extracted
    
    def _create_additional_features(self, df: pd.DataFrame) -> pd.DataFrame:
        """Create additional categorical-related features.
        
        Args:
            df: Input dataframe
            
        Returns:
            Dataframe with additional features
        """
        df_features = df.copy()
        
        # Extract temporal features if date column exists
        if 'date' in df_features.columns:
            df_features['date'] = pd.to_datetime(df_features['date'])
            df_features['day_of_week'] = df_features['date'].dt.dayofweek
            df_features['day_of_month'] = df_features['date'].dt.day
            df_features['month'] = df_features['date'].dt.month
            df_features['quarter'] = df_features['date'].dt.quarter
            
            # Weekend indicator
            df_features['is_weekend'] = (df_features['day_of_week'] >= 5).astype(int)
        
        # Extract amount-based features
        if 'amount' in df_features.columns:
            # Amount magnitude
            df_features['amount_log'] = np.log1p(df_features['amount'].abs())
            
            # Amount relative features
            if 'user_id' in df_features.columns:
                user_avg_amount = df_features.groupby('user_id')['amount'].transform('mean')
                df_features['amount_vs_user_avg'] = df_features['amount'] / (user_avg_amount + 1e-8)
        
        # Extract merchant-related features
        if 'merchant' in df_features.columns:
            # Merchant frequency
            merchant_counts = df_features['merchant'].value_counts()
            df_features['merchant_frequency'] = df_features['merchant'].map(merchant_counts)
            
            # Merchant name length
            df_features['merchant_name_length'] = df_features['merchant'].astype(str).str.len()
        
        # Extract description-based features
        for col in df_features.columns:
            if 'description' in col.lower() or 'memo' in col.lower() or 'notes' in col.lower():
                # Text length features
                df_features[f'{col}_length'] = df_features[col].astype(str).str.len()
                df_features[f'{col}_word_count'] = df_features[col].astype(str).str.split().str.len()
                
                # Keyword features
                df_features[f'{col}_has_numbers'] = df_features[col].astype(str).str.contains(r'\d').astype(int)
                df_features[f'{col}_has_currency'] = df_features[col].astype(str).str.contains(r'[$€£¥]').astype(int)
                df_features[f'{col}_has_card_digits'] = df_features[col].astype(str).str.contains(r'\d{4}').astype(int)
        
        # Create interaction features
        if 'amount' in df_features.columns and 'day_of_week' in df_features.columns:
            df_features['amount_day_interaction'] = df_features['amount'] * df_features['day_of_week']
        
        return df_features
    
    def fit_transform(self, df: pd.DataFrame) -> pd.DataFrame:
        """Fit and transform in one step.
        
        Args:
            df: Dataframe to fit and transform
            
        Returns:
            Transformed dataframe with extracted features
        """
        return self.fit(df).transform(df)
    
    def extract_features(self, df: pd.DataFrame, target_column: Optional[str] = None) -> tuple:
        """Extract features for category classification.
        
        Args:
            df: Input dataframe with transaction data
            target_column: Name of target column (category) if any
            
        Returns:
            Tuple of (features_df, target_series) if target_column provided, else (features_df, None)
        """
        df_features = self.transform(df)
        
        # Separate features and target
        if target_column and target_column in df_features.columns:
            X = df_features.drop(columns=[target_column])
            y = df_features[target_column]
            return X, y
        else:
            return df_features, None
    
    def get_feature_names(self) -> List[str]:
        """Get names of features that will be generated.
        
        Returns:
            List of feature names
        """
        if not self.is_fitted:
            return []
        
        # This is a simplified version - in practice, you'd return the actual feature names
        # based on what was created during fit/transform
        feature_names = []
        
        # Add text vectorizer features
        for col, vectorizer in self.text_vectorizers.items():
            for i in range(min(10, len(vectorizer.vocabulary_))):  # Limit to first 10 features
                feature_names.append(f"{col}_tfidf_{i}")
        
        # Add scaled features
        feature_names.extend(list(self.scalers.keys()))
        
        # Add encoded features
        feature_names.extend([f"{col}_encoded" for col in self.encoders.keys()])
        
        # Add manually created features
        manual_features = [
            'day_of_week', 'day_of_month', 'month', 'quarter', 'is_weekend',
            'amount_log', 'amount_vs_user_avg', 'merchant_frequency', 'merchant_name_length',
            'description_length', 'description_word_count', 'description_has_numbers',
            'description_has_currency', 'description_has_card_digits',
            'amount_day_interaction'
        ]
        feature_names.extend(manual_features)
        
        return feature_names
    
    def get_feature_descriptions(self) -> Dict[str, str]:
        """Get descriptions of extracted features.
        
        Returns:
            Dictionary mapping feature names to descriptions
        """
        return {
            'day_of_week': 'Day of the week (0=Monday)',
            'day_of_month': 'Day of the month',
            'month': 'Month of the year',
            'quarter': 'Quarter of the year',
            'is_weekend': 'Whether the transaction occurred on weekend',
            'amount_log': 'Logarithm of the transaction amount',
            'amount_vs_user_avg': 'Transaction amount relative to user\'s average',
            'merchant_frequency': 'How often this merchant appears in data',
            'merchant_name_length': 'Length of the merchant name',
            'description_length': 'Length of the transaction description',
            'description_word_count': 'Number of words in description',
            'description_has_numbers': 'Whether description contains numbers',
            'description_has_currency': 'Whether description contains currency symbols',
            'description_has_card_digits': 'Whether description contains card-like digit sequences',
            'amount_day_interaction': 'Interaction between amount and day of week'
        }
    
    def reset(self):
        """Reset the feature extractor to initial state."""
        self.text_vectorizers = {}
        self.scalers = {}
        self.encoders = {}
        self.feature_configs = {}
        self.is_fitted = False
        logger.info("CategoryFeatureExtractor reset")