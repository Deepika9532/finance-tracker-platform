"""Category classifier model for Finance Tracker Platform."""

from typing import Any, Dict, List, Optional, Union
from datetime import datetime
import numpy as np
import pandas as pd
from sklearn.ensemble import RandomForestClassifier
from sklearn.linear_model import LogisticRegression
from sklearn.naive_bayes import MultinomialNB
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.metrics import accuracy_score, precision_recall_fscore_support, classification_report

from models.base_model import BaseModel
from config import get_logger

logger = get_logger(__name__)


class CategoryClassifier(BaseModel):
    """Model to classify transactions into spending categories."""
    
    def __init__(self, model_config: Optional[Dict[str, Any]] = None):
        """Initialize category classifier.
        
        Args:
            model_config: Configuration for the model
        """
        super().__init__(model_config)
        
        # Set default config
        default_config = {
            "model_type": "random_forest",  # Options: random_forest, logistic_regression, naive_bayes
            "n_estimators": 100,
            "max_depth": 10,
            "random_state": 42,
            "tfidf_max_features": 10000,
            "tfidf_ngram_range": (1, 2),
            "categories": [
                "groceries", "dining", "transportation", "shopping", 
                "utilities", "entertainment", "healthcare", "education",
                "travel", "personal_care", "other"
            ]
        }
        
        if model_config:
            default_config.update(model_config)
        
        self.model_config = default_config
        
        # Initialize TF-IDF vectorizer
        self.tfidf_vectorizer = TfidfVectorizer(
            max_features=self.model_config.get("tfidf_max_features", 10000),
            ngram_range=self.model_config.get("tfidf_ngram_range", (1, 2)),
            stop_words='english'
        )
        
        # Initialize the underlying model based on config
        self._init_model()
        
        # Store class names
        self.categories = self.model_config.get("categories", [])
        
        logger.info("CategoryClassifier initialized")
    
    def _init_model(self):
        """Initialize the underlying ML model based on configuration."""
        model_type = self.model_config.get("model_type", "random_forest")
        
        if model_type == "random_forest":
            self.model = RandomForestClassifier(
                n_estimators=self.model_config.get("n_estimators", 100),
                max_depth=self.model_config.get("max_depth", 10),
                random_state=self.model_config.get("random_state", 42),
                n_jobs=-1
            )
        elif model_type == "logistic_regression":
            self.model = LogisticRegression(
                random_state=self.model_config.get("random_state", 42),
                max_iter=1000
            )
        elif model_type == "naive_bayes":
            # Note: MultinomialNB expects non-negative features, typically counts or frequencies
            self.model = MultinomialNB()
        else:
            raise ValueError(f"Unsupported model type: {model_type}")
    
    def train(self, X: Union[np.ndarray, pd.DataFrame], y: Union[np.ndarray, pd.Series], **kwargs) -> Dict[str, Any]:
        """Train the category classification model.
        
        Args:
            X: Training features (should include 'description', 'merchant', 'amount', etc.)
            y: Training targets (category labels)
            **kwargs: Additional training parameters
            
        Returns:
            Dictionary with training metrics
        """
        try:
            # Vectorize text features if present
            X_vectorized = self._vectorize_features(X)
            
            # Train the model
            self.model.fit(X_vectorized, y)
            
            # Update training status
            self.is_trained = True
            self.last_trained_at = datetime.now()
            
            # Calculate training metrics
            y_pred = self.model.predict(X_vectorized)
            accuracy = accuracy_score(y, y_pred)
            precision, recall, f1, _ = precision_recall_fscore_support(y, y_pred, average='weighted')
            
            self.training_metrics = {
                "accuracy": float(accuracy),
                "precision": float(precision),
                "recall": float(recall),
                "f1_score": float(f1),
                "training_samples": len(y),
                "training_date": self.last_trained_at.isoformat()
            }
            
            logger.info(f"CategoryClassifier trained with Accuracy: {accuracy:.4f}, F1: {f1:.4f}")
            return self.training_metrics
            
        except Exception as e:
            logger.error(f"Error training CategoryClassifier: {str(e)}")
            raise
    
    def predict(self, X: Union[np.ndarray, pd.DataFrame], **kwargs) -> Union[np.ndarray, pd.Series]:
        """Classify transactions into categories.
        
        Args:
            X: Input features for classification
            **kwargs: Additional prediction parameters
            
        Returns:
            Predicted category labels
        """
        try:
            if not self.is_trained:
                raise ValueError("Model must be trained before making predictions")
            
            # Vectorize features
            X_vectorized = self._vectorize_features(X)
            
            # Make predictions
            predictions = self.model.predict(X_vectorized)
            
            logger.info(f"Made {len(predictions)} category classifications")
            return predictions
            
        except Exception as e:
            logger.error(f"Error making predictions with CategoryClassifier: {str(e)}")
            raise
    
    def predict_proba(self, X: Union[np.ndarray, pd.DataFrame]) -> np.ndarray:
        """Get prediction probabilities for each category.
        
        Args:
            X: Input features for classification
            
        Returns:
            Probability matrix (n_samples, n_classes)
        """
        try:
            if not self.is_trained:
                raise ValueError("Model must be trained before making predictions")
            
            # Vectorize features
            X_vectorized = self._vectorize_features(X)
            
            # Get prediction probabilities
            if hasattr(self.model, 'predict_proba'):
                probabilities = self.model.predict_proba(X_vectorized)
                return probabilities
            else:
                raise AttributeError("Model does not support probability predictions")
            
        except Exception as e:
            logger.error(f"Error getting prediction probabilities: {str(e)}")
            raise
    
    def evaluate(self, X: Union[np.ndarray, pd.DataFrame], y: Union[np.ndarray, pd.Series], **kwargs) -> Dict[str, Any]:
        """Evaluate the category classification model.
        
        Args:
            X: Evaluation features
            y: True category labels
            **kwargs: Additional evaluation parameters
            
        Returns:
            Dictionary with evaluation metrics
        """
        try:
            # Make predictions
            y_pred = self.predict(X)
            
            # Calculate metrics
            accuracy = accuracy_score(y, y_pred)
            precision, recall, f1, _ = precision_recall_fscore_support(y, y_pred, average='weighted')
            
            # Per-class metrics
            class_metrics = classification_report(y, y_pred, output_dict=True)
            
            evaluation_metrics = {
                "accuracy": float(accuracy),
                "precision": float(precision),
                "recall": float(recall),
                "f1_score": float(f1),
                "per_class_metrics": class_metrics,
                "evaluation_samples": len(y),
                "evaluated_at": datetime.now().isoformat()
            }
            
            logger.info(f"CategoryClassifier evaluation - Accuracy: {accuracy:.4f}, F1: {f1:.4f}")
            return evaluation_metrics
            
        except Exception as e:
            logger.error(f"Error evaluating CategoryClassifier: {str(e)}")
            raise
    
    def _vectorize_features(self, X: Union[np.ndarray, pd.DataFrame]) -> np.ndarray:
        """Vectorize input features for the model.
        
        Args:
            X: Input features (pandas DataFrame with text columns)
            
        Returns:
            Vectorized features as numpy array
        """
        if isinstance(X, pd.DataFrame):
            # Combine text features for TF-IDF vectorization
            text_features = []
            
            # Look for common text columns in the dataframe
            text_columns = []
            for col in X.columns:
                if col in ['description', 'memo', 'notes', 'merchant', 'category']:
                    text_features.append(X[col].astype(str))
                    text_columns.append(col)
            
            # If we found text columns, combine them
            if text_features:
                combined_text = X[text_columns].fillna('').astype(str).apply(
                    lambda x: ' '.join(x), axis=1
                )
                
                # Fit and transform the TF-IDF vectorizer if not fitted yet, or transform if already fitted
                if not hasattr(self.tfidf_vectorizer, 'vocabulary_'):
                    X_tfidf = self.tfidf_vectorizer.fit_transform(combined_text).toarray()
                else:
                    X_tfidf = self.tfidf_vectorizer.transform(combined_text).toarray()
                
                # Combine with other numerical features
                other_features = X.select_dtypes(include=[np.number]).values
                if other_features.size > 0:
                    X_combined = np.hstack([X_tfidf, other_features])
                else:
                    X_combined = X_tfidf
            else:
                # If no text columns, use numerical features directly
                X_combined = X.select_dtypes(include=[np.number]).values
            
            return X_combined
        else:
            # If input is already a numpy array, return as is
            return X.astype(np.float32)
    
    def get_feature_importance(self) -> Optional[Dict[str, float]]:
        """Get feature importance for category classification.
        
        Returns:
            Dictionary mapping feature names to importance scores
        """
        # For TF-IDF features, return top terms by importance
        if hasattr(self.model, 'feature_importances_') and hasattr(self.tfidf_vectorizer, 'get_feature_names_out'):
            feature_names = self.tfidf_vectorizer.get_feature_names_out()
            importances = self.model.feature_importances_
            
            # Create a dictionary of feature names and their importance scores
            feature_importance = dict(zip(feature_names, importances))
            
            # Sort by importance and return top 50
            sorted_features = dict(
                sorted(feature_importance.items(), key=lambda x: x[1], reverse=True)[:50]
            )
            
            return sorted_features
        elif hasattr(self.model, 'coef_'):
            # For linear models, return coefficients
            feature_names = self.tfidf_vectorizer.get_feature_names_out()
            coef = self.model.coef_[0] if len(self.model.coef_.shape) > 1 else self.model.coef_
            
            feature_importance = dict(zip(feature_names, np.abs(coef)))
            
            # Sort by importance and return top 50
            sorted_features = dict(
                sorted(feature_importance.items(), key=lambda x: x[1], reverse=True)[:50]
            )
            
            return sorted_features
        
        return None
    
    def get_categories(self) -> List[str]:
        """Get the list of possible categories.
        
        Returns:
            List of category names
        """
        return self.categories
    
    def add_category(self, category: str):
        """Add a new category to the classifier.
        
        Args:
            category: Name of the new category
        """
        if category not in self.categories:
            self.categories.append(category)
            logger.info(f"Added new category: {category}")