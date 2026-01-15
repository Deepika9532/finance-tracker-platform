import json
import logging
import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional, Tuple
from datetime import datetime
from sklearn.preprocessing import StandardScaler, LabelEncoder, MinMaxScaler
from sklearn.feature_selection import SelectKBest, f_regression, f_classif
from sklearn.decomposition import PCA

from data.preprocessing.cleaners import DataCleaner
from data.preprocessing.transformers import DataTransformer
from data.feature_engineering.temporal_features import TemporalFeatureEngineer
from data.feature_engineering.categorical_features import CategoricalFeatureEncoder
from data.feature_engineering.aggregation_features import AggregationFeatureEngineer
from data.feature_engineering.text_features import TextFeatureExtractor

logger = logging.getLogger(__name__)


class FeatureService:
    """Service class to handle all feature processing and engineering operations."""

    def __init__(self):
        """Initialize the feature service."""
        self.data_cleaner = DataCleaner()
        self.data_transformer = DataTransformer()
        self.temporal_feature_engineer = TemporalFeatureEngineer()
        self.categorical_feature_encoder = CategoricalFeatureEncoder()
        self.aggregation_feature_engineer = AggregationFeatureEngineer()
        self.text_feature_extractor = TextFeatureExtractor()
        
        # Initialize scalers and encoders
        self.scalers = {}
        self.encoders = {}
        
        logger.info("FeatureService initialized")

    def extract_temporal_features(self, transactions: List[Dict[str, Any]]) -> pd.DataFrame:
        """Extract temporal features from transaction data.
        
        Args:
            transactions: List of transaction dictionaries
            
        Returns:
            DataFrame with extracted temporal features
        """
        logger.info(f"Extracting temporal features from {len(transactions)} transactions")
        
        try:
            df = pd.DataFrame(transactions)
            
            if df.empty:
                return pd.DataFrame()
            
            # Ensure timestamp column exists and is in datetime format
            if 'timestamp' not in df.columns:
                raise ValueError("Transactions must contain 'timestamp' column")
            
            df['timestamp'] = pd.to_datetime(df['timestamp'])
            
            # Extract temporal features
            temporal_features = self.temporal_feature_engineer.extract_features(df)
            
            logger.info(f"Temporal features extracted: {list(temporal_features.columns)}")
            return temporal_features
            
        except Exception as e:
            logger.error(f"Error in temporal feature extraction: {str(e)}")
            raise

    def encode_categorical_features(self, data: pd.DataFrame, 
                                  categorical_columns: List[str]) -> pd.DataFrame:
        """Encode categorical features using appropriate encoding techniques.
        
        Args:
            data: Input DataFrame
            categorical_columns: List of column names to encode
            
        Returns:
            DataFrame with encoded categorical features
        """
        logger.info(f"Encoding categorical features: {categorical_columns}")
        
        try:
            encoded_data = data.copy()
            
            for col in categorical_columns:
                if col not in data.columns:
                    logger.warning(f"Categorical column '{col}' not found in data")
                    continue
                
                # Use label encoding for ordinal data or when cardinality is low
                # Use one-hot encoding for nominal data with low cardinality
                unique_values = data[col].nunique()
                
                if unique_values <= 10:
                    # One-hot encode for low cardinality
                    dummies = pd.get_dummies(data[col], prefix=col)
                    encoded_data = pd.concat([encoded_data, dummies], axis=1)
                    encoded_data.drop(col, axis=1, inplace=True)
                else:
                    # Label encode for high cardinality
                    if col not in self.encoders:
                        self.encoders[col] = LabelEncoder()
                        encoded_data[col] = self.encoders[col].fit_transform(
                            data[col].astype(str)
                        )
                    else:
                        encoded_data[col] = self.encoders[col].transform(
                            data[col].astype(str)
                        )
            
            logger.info(f"Categorical features encoded successfully")
            return encoded_data
            
        except Exception as e:
            logger.error(f"Error in categorical feature encoding: {str(e)}")
            raise

    def extract_text_features(self, text_data: List[str], 
                            max_features: int = 1000, 
                            ngram_range: Tuple[int, int] = (1, 2)) -> np.ndarray:
        """Extract features from text data using TF-IDF.
        
        Args:
            text_data: List of text strings
            max_features: Maximum number of features to extract
            ngram_range: Range of n-grams to consider
            
        Returns:
            Array of text features
        """
        logger.info(f"Extracting text features from {len(text_data)} text samples")
        
        try:
            features = self.text_feature_extractor.extract_features(
                text_data, max_features, ngram_range
            )
            
            logger.info(f"Text features extracted with shape: {features.shape}")
            return features
            
        except Exception as e:
            logger.error(f"Error in text feature extraction: {str(e)}")
            raise

    def scale_features(self, data: np.ndarray, 
                      scaler_type: str = 'standard',
                      feature_set_name: str = 'default') -> np.ndarray:
        """Scale features using specified scaling technique.
        
        Args:
            data: Input feature array
            scaler_type: Type of scaler ('standard', 'minmax', 'robust')
            feature_set_name: Name to identify this feature set
            
        Returns:
            Scaled feature array
        """
        logger.info(f"Scaling features using {scaler_type} scaler")
        
        try:
            # Initialize scaler if not already done for this feature set
            if feature_set_name not in self.scalers:
                if scaler_type == 'standard':
                    self.scalers[feature_set_name] = StandardScaler()
                elif scaler_type == 'minmax':
                    self.scalers[feature_set_name] = MinMaxScaler()
                elif scaler_type == 'robust':
                    from sklearn.preprocessing import RobustScaler
                    self.scalers[feature_set_name] = RobustScaler()
                else:
                    raise ValueError(f"Unknown scaler type: {scaler_type}")
            
            # Fit and transform the data
            scaled_data = self.scalers[feature_set_name].fit_transform(data)
            
            logger.info(f"Features scaled successfully")
            return scaled_data
            
        except Exception as e:
            logger.error(f"Error in feature scaling: {str(e)}")
            raise

    def select_features(self, X: np.ndarray, y: np.ndarray, 
                       method: str = 'kbest', 
                       k: int = 10, 
                       score_func: str = 'f_regression') -> Tuple[np.ndarray, List[int]]:
        """Select the most important features using feature selection techniques.
        
        Args:
            X: Feature matrix
            y: Target vector
            method: Selection method ('kbest', 'pca')
            k: Number of features to select (for kbest) or components (for pca)
            score_func: Scoring function ('f_regression', 'f_classif')
            
        Returns:
            Tuple of (selected_features, selected_indices)
        """
        logger.info(f"Selecting features using {method} method, k={k}")
        
        try:
            if method == 'kbest':
                # Determine scoring function
                if score_func == 'f_regression':
                    scorer = f_regression
                elif score_func == 'f_classif':
                    scorer = f_classif
                else:
                    raise ValueError(f"Unknown score function: {score_func}")
                
                selector = SelectKBest(score_func=scorer, k=k)
                X_selected = selector.fit_transform(X, y)
                selected_indices = selector.get_support(indices=True)
                
            elif method == 'pca':
                # Principal Component Analysis
                pca = PCA(n_components=min(k, X.shape[1]))
                X_selected = pca.fit_transform(X)
                selected_indices = list(range(X_selected.shape[1]))  # All components
                
            else:
                raise ValueError(f"Unknown selection method: {method}")
            
            logger.info(f"Feature selection completed. Selected {X_selected.shape[1]} features")
            return X_selected, selected_indices
            
        except Exception as e:
            logger.error(f"Error in feature selection: {str(e)}")
            raise

    def engineer_aggregate_features(self, transactions: List[Dict[str, Any]], 
                                  group_by_column: str = 'user_id') -> pd.DataFrame:
        """Engineer aggregate features from transaction data.
        
        Args:
            transactions: List of transaction dictionaries
            group_by_column: Column to group by for aggregation
            
        Returns:
            DataFrame with engineered aggregate features
        """
        logger.info(f"Engineering aggregate features from {len(transactions)} transactions")
        
        try:
            df = pd.DataFrame(transactions)
            
            if df.empty:
                return pd.DataFrame()
            
            # Engineer aggregate features
            aggregate_features = self.aggregation_feature_engineer.create_aggregates(
                df, group_by_column
            )
            
            logger.info(f"Aggregate features engineered: {list(aggregate_features.columns)}")
            return aggregate_features
            
        except Exception as e:
            logger.error(f"Error in aggregate feature engineering: {str(e)}")
            raise

    def create_feature_pipeline(self, raw_data: List[Dict[str, Any]], 
                              config: Dict[str, Any]) -> Tuple[np.ndarray, List[str]]:
        """Create a complete feature pipeline from raw data.
        
        Args:
            raw_data: Raw input data
            config: Configuration dictionary specifying pipeline steps
            
        Returns:
            Tuple of (processed_features, feature_names)
        """
        logger.info("Creating feature pipeline")
        
        try:
            # Step 1: Clean the data
            cleaned_data = self.data_cleaner.clean(raw_data)
            
            # Convert to DataFrame if needed
            if isinstance(cleaned_data, list):
                df = pd.DataFrame(cleaned_data)
            else:
                df = cleaned_data
            
            # Step 2: Apply transformations
            transformed_data = self.data_transformer.transform(df, config.get('transformations', []))
            
            # Step 3: Extract temporal features if timestamps are present
            if 'timestamp' in transformed_data.columns and config.get('extract_temporal', True):
                temporal_features = self.extract_temporal_features(transformed_data.to_dict('records'))
                transformed_data = pd.concat([transformed_data, temporal_features], axis=1)
            
            # Step 4: Encode categorical features
            categorical_cols = config.get('categorical_columns', [])
            if categorical_cols:
                transformed_data = self.encode_categorical_features(transformed_data, categorical_cols)
            
            # Step 5: Extract text features if text columns are present
            text_cols = config.get('text_columns', [])
            if text_cols:
                for col in text_cols:
                    if col in transformed_data.columns:
                        text_data = transformed_data[col].fillna('').astype(str).tolist()
                        text_features = self.extract_text_features(
                            text_data, 
                            config.get('text_max_features', 1000),
                            tuple(config.get('text_ngram_range', [1, 2]))
                        )
                        
                        # Add text features to the dataframe
                        text_df = pd.DataFrame(
                            text_features, 
                            index=transformed_data.index,
                            columns=[f"text_feature_{i}" for i in range(text_features.shape[1])]
                        )
                        transformed_data = pd.concat([transformed_data, text_df], axis=1)
            
            # Step 6: Engineer aggregate features
            if config.get('engineer_aggregates', False):
                group_col = config.get('aggregate_group_by', 'user_id')
                if group_col in transformed_data.columns:
                    agg_features = self.engineer_aggregate_features(
                        transformed_data.to_dict('records'), group_col
                    )
                    # Merge aggregate features back to main dataset
                    transformed_data = transformed_data.merge(
                        agg_features, left_on=group_col, right_index=True, how='left'
                    )
            
            # Step 7: Handle missing values
            transformed_data = transformed_data.fillna(transformed_data.median(numeric_only=True))
            
            # Step 8: Scale features
            numeric_columns = transformed_data.select_dtypes(include=[np.number]).columns.tolist()
            if numeric_columns and config.get('scale_features', True):
                scaler_type = config.get('scaler_type', 'standard')
                feature_array = transformed_data[numeric_columns].values
                scaled_features = self.scale_features(feature_array, scaler_type)
                
                # Replace the numeric columns with scaled values
                for i, col in enumerate(numeric_columns):
                    transformed_data[col] = scaled_features[:, i]
            
            # Step 9: Select top features if specified
            if config.get('select_features', False) and len(numeric_columns) > 0:
                y_col = config.get('target_column')
                if y_col and y_col in transformed_data.columns:
                    y = transformed_data[y_col].values
                    X = transformed_data[numeric_columns].values
                    
                    # Remove target column from features
                    X = np.delete(X, numeric_columns.index(y_col), axis=1)
                    feature_names = [name for name in numeric_columns if name != y_col]
                    
                    if len(feature_names) > config.get('max_features', len(feature_names)):
                        X_selected, selected_indices = self.select_features(
                            X, y,
                            method=config.get('selection_method', 'kbest'),
                            k=config.get('max_features', 10),
                            score_func=config.get('score_function', 'f_regression')
                        )
                        
                        selected_feature_names = [feature_names[i] for i in selected_indices]
                        return X_selected, selected_feature_names
                else:
                    logger.warning("Target column not specified for feature selection, skipping")
            
            # Return the processed features
            final_numeric_columns = transformed_data.select_dtypes(include=[np.number]).columns.tolist()
            features_array = transformed_data[final_numeric_columns].values
            
            logger.info(f"Feature pipeline completed. Final shape: {features_array.shape}")
            return features_array, final_numeric_columns
            
        except Exception as e:
            logger.error(f"Error in feature pipeline: {str(e)}")
            raise

    def get_feature_importance(self, model, feature_names: List[str]) -> Dict[str, float]:
        """Get feature importance scores from a trained model.
        
        Args:
            model: Trained ML model with feature importance attribute
            feature_names: List of feature names corresponding to model features
            
        Returns:
            Dictionary mapping feature names to importance scores
        """
        logger.info("Getting feature importance from model")
        
        try:
            if hasattr(model, 'feature_importances_'):
                importances = model.feature_importances_
            elif hasattr(model, 'coef_'):
                importances = np.abs(model.coef_[0]) if len(model.coef_.shape) > 1 else np.abs(model.coef_)
            else:
                raise ValueError("Model does not support feature importance")
            
            if len(importances) != len(feature_names):
                raise ValueError(f"Mismatch between feature importance length ({len(importances)}) and feature names length ({len(feature_names)})")
            
            feature_importance = dict(zip(feature_names, importances))
            
            # Sort by importance (descending)
            sorted_importance = dict(
                sorted(feature_importance.items(), key=lambda x: x[1], reverse=True)
            )
            
            logger.info(f"Feature importance calculated for {len(sorted_importance)} features")
            return sorted_importance
            
        except Exception as e:
            logger.error(f"Error getting feature importance: {str(e)}")
            raise

    def save_feature_pipeline(self, filepath: str):
        """Save the feature pipeline (scalers, encoders) to a file.
        
        Args:
            filepath: Path to save the pipeline
        """
        logger.info(f"Saving feature pipeline to {filepath}")
        
        try:
            import pickle
            
            pipeline_data = {
                'scalers': self.scalers,
                'encoders': self.encoders,
                'created_at': datetime.now().isoformat()
            }
            
            with open(filepath, 'wb') as f:
                pickle.dump(pipeline_data, f)
            
            logger.info("Feature pipeline saved successfully")
            
        except Exception as e:
            logger.error(f"Error saving feature pipeline: {str(e)}")
            raise

    def load_feature_pipeline(self, filepath: str):
        """Load a feature pipeline (scalers, encoders) from a file.
        
        Args:
            filepath: Path to load the pipeline from
        """
        logger.info(f"Loading feature pipeline from {filepath}")
        
        try:
            import pickle
            
            with open(filepath, 'rb') as f:
                pipeline_data = pickle.load(f)
            
            self.scalers = pipeline_data['scalers']
            self.encoders = pipeline_data['encoders']
            
            logger.info("Feature pipeline loaded successfully")
            
        except Exception as e:
            logger.error(f"Error loading feature pipeline: {str(e)}")
            raise

    def transform_with_loaded_pipeline(self, data: pd.DataFrame, 
                                     categorical_columns: List[str] = None) -> pd.DataFrame:
        """Transform data using a previously loaded pipeline.
        
        Args:
            data: Input DataFrame to transform
            categorical_columns: List of categorical columns to encode
            
        Returns:
            Transformed DataFrame
        """
        logger.info("Transforming data with loaded pipeline")
        
        try:
            transformed_data = data.copy()
            
            # Apply categorical encodings if available
            if categorical_columns:
                for col in categorical_columns:
                    if col in transformed_data.columns and col in self.encoders:
                        # Only transform values that were seen during fitting
                        unique_vals = set(self.encoders[col].classes_)
                        mask = transformed_data[col].isin(unique_vals)
                        transformed_data.loc[mask, col] = self.encoders[col].transform(
                            transformed_data.loc[mask, col]
                        )
                        # For unseen categories, use a default value or drop
                        transformed_data.loc[~mask, col] = -1  # Use -1 for unseen categories
            
            # Apply scaling if applicable
            numeric_columns = transformed_data.select_dtypes(include=[np.number]).columns.tolist()
            for name, scaler in self.scalers.items():
                if name in numeric_columns:
                    transformed_data[name] = scaler.transform(
                        transformed_data[[name]]
                    ).flatten()
            
            logger.info("Data transformed with loaded pipeline")
            return transformed_data
            
        except Exception as e:
            logger.error(f"Error transforming data with pipeline: {str(e)}")
            raise