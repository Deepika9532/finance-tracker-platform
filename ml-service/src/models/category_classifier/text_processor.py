"""Text processor for category classifier in Finance Tracker Platform."""

from typing import Any, Dict, List, Optional, Union
import re
import nltk
import numpy as np
import pandas as pd
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.preprocessing import LabelEncoder

try:
    nltk.download('punkt', quiet=True)
    nltk.download('stopwords', quiet=True)
    nltk.download('wordnet', quiet=True)
    from nltk.tokenize import word_tokenize
    from nltk.corpus import stopwords
    from nltk.stem import WordNetLemmatizer
except ImportError:
    # Fallback to basic processing if NLTK is not available
    word_tokenize = None
    stopwords = None
    WordNetLemmatizer = None

from config import get_logger

logger = get_logger(__name__)


class TextProcessor:
    """Text processor for transaction descriptions and merchant names."""
    
    def __init__(self, use_nltk: bool = True):
        """Initialize text processor.
        
        Args:
            use_nltk: Whether to use NLTK for advanced processing
        """
        self.use_nltk = use_nltk
        self.stop_words = set(stopwords.words('english')) if self.use_nltk and stopwords else set()
        self.lemmatizer = WordNetLemmatizer() if self.use_nltk and WordNetLemmatizer else None
        self.vectorizer = None
        self.is_fitted = False
        
        logger.info(f"TextProcessor initialized with NLTK: {use_nltk}")
    
    def preprocess_text(self, text: str) -> str:
        """Preprocess a single text string.
        
        Args:
            text: Input text string
            
        Returns:
            Preprocessed text string
        """
        if not isinstance(text, str):
            text = str(text) if text is not None else ""
        
        # Convert to lowercase
        text = text.lower()
        
        # Remove special characters and digits
        text = re.sub(r'[^a-zA-Z\s]', ' ', text)
        
        # Tokenize
        if self.use_nltk and word_tokenize:
            tokens = word_tokenize(text)
        else:
            tokens = text.split()
        
        # Remove stopwords and lemmatize
        processed_tokens = []
        for token in tokens:
            if token not in self.stop_words:
                if self.lemmatizer:
                    token = self.lemmatizer.lemmatize(token)
                processed_tokens.append(token)
        
        # Join tokens back into a string
        processed_text = ' '.join(processed_tokens)
        
        return processed_text
    
    def preprocess_batch(self, texts: List[str]) -> List[str]:
        """Preprocess a batch of text strings.
        
        Args:
            texts: List of input text strings
            
        Returns:
            List of preprocessed text strings
        """
        return [self.preprocess_text(text) for text in texts]
    
    def fit_vectorizer(self, texts: List[str], **vectorizer_params) -> 'TextProcessor':
        """Fit the TF-IDF vectorizer on texts.
        
        Args:
            texts: List of text strings to fit on
            **vectorizer_params: Additional parameters for TfidfVectorizer
            
        Returns:
            Self for chaining
        """
        # Preprocess texts
        processed_texts = self.preprocess_batch(texts)
        
        # Set default parameters
        default_params = {
            'max_features': 10000,
            'ngram_range': (1, 2),
            'stop_words': 'english',
            'lowercase': False  # We already handled lowercasing
        }
        default_params.update(vectorizer_params)
        
        # Initialize and fit vectorizer
        self.vectorizer = TfidfVectorizer(**default_params)
        self.vectorizer.fit(processed_texts)
        
        self.is_fitted = True
        logger.info(f"TextProcessor vectorizer fitted on {len(texts)} texts")
        return self
    
    def transform_texts(self, texts: List[str]) -> np.ndarray:
        """Transform texts using the fitted vectorizer.
        
        Args:
            texts: List of text strings to transform
            
        Returns:
            TF-IDF matrix as numpy array
        """
        if not self.is_fitted or self.vectorizer is None:
            raise ValueError("TextProcessor must be fitted before transform")
        
        # Preprocess texts
        processed_texts = self.preprocess_batch(texts)
        
        # Transform using vectorizer
        tfidf_matrix = self.vectorizer.transform(processed_texts)
        
        return tfidf_matrix.toarray()
    
    def fit_transform(self, texts: List[str], **vectorizer_params) -> np.ndarray:
        """Fit and transform in one step.
        
        Args:
            texts: List of text strings to fit and transform
            **vectorizer_params: Additional parameters for TfidfVectorizer
            
        Returns:
            TF-IDF matrix as numpy array
        """
        return self.fit_vectorizer(texts, **vectorizer_params).transform_texts(texts)
    
    def extract_features(self, df: pd.DataFrame, text_columns: Optional[List[str]] = None) -> pd.DataFrame:
        """Extract text-based features from a dataframe.
        
        Args:
            df: Input dataframe with text columns
            text_columns: List of text columns to process (if None, auto-detect)
            
        Returns:
            Dataframe with extracted text features
        """
        if text_columns is None:
            # Auto-detect text columns
            text_columns = []
            for col in df.columns:
                if df[col].dtype == 'object':  # Likely text column
                    text_columns.append(col)
        
        df_features = df.copy()
        
        for col in text_columns:
            if col in df_features.columns:
                # Create processed text column
                processed_col_name = f"{col}_processed"
                df_features[processed_col_name] = df_features[col].apply(self.preprocess_text)
                
                # Create length features
                df_features[f"{col}_length"] = df_features[col].astype(str).str.len()
                df_features[f"{col}_word_count"] = df_features[col].astype(str).str.split().str.len()
                
                # Create keyword-based features
                df_features[f"{col}_has_numbers"] = df_features[col].astype(str).str.contains(r'\d').astype(int)
                df_features[f"{col}_has_special"] = df_features[col].astype(str).str.contains(r'[^a-zA-Z0-9\s]').astype(int)
        
        return df_features
    
    def get_vocabulary(self) -> Optional[List[str]]:
        """Get the vocabulary of the fitted vectorizer.
        
        Returns:
            List of vocabulary terms or None if not fitted
        """
        if self.vectorizer:
            return list(self.vectorizer.vocabulary_.keys())
        return None
    
    def get_feature_names(self) -> Optional[List[str]]:
        """Get the feature names of the fitted vectorizer.
        
        Returns:
            List of feature names or None if not fitted
        """
        if self.vectorizer:
            return self.vectorizer.get_feature_names_out().tolist()
        return None
    
    def reset(self):
        """Reset the text processor to initial state."""
        self.vectorizer = None
        self.is_fitted = False
        logger.info("TextProcessor reset")
    
    def get_text_statistics(self, texts: List[str]) -> Dict[str, Any]:
        """Get statistics about a collection of texts.
        
        Args:
            texts: List of text strings
            
        Returns:
            Dictionary with text statistics
        """
        processed_texts = self.preprocess_batch(texts)
        
        stats = {
            "total_texts": len(texts),
            "avg_length": np.mean([len(text) for text in texts]),
            "avg_word_count": np.mean([len(text.split()) for text in texts]),
            "total_unique_words": len(set(" ".join(processed_texts).split())),
            "avg_unique_words_per_text": np.mean([
                len(set(text.split())) for text in processed_texts if text.strip()
            ]) if any(processed_texts) else 0
        }
        
        return stats