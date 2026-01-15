"""Trainer module for Finance Tracker Platform.

This module contains the core training functionality for ML models.
"""

import logging
import numpy as np
import pandas as pd
from typing import Dict, Any, List, Optional, Tuple, Union
from datetime import datetime
import joblib
import os
from sklearn.model_selection import train_test_split
from sklearn.metrics import mean_squared_error, accuracy_score, precision_score, recall_score, f1_score

logger = logging.getLogger(__name__)


class Trainer:
    """Core trainer class for ML models."""

    def __init__(self, model_config: Optional[Dict[str, Any]] = None):
        """Initialize the trainer.
        
        Args:
            model_config: Configuration dictionary for the trainer
        """
        self.model_config = model_config or {}
        self.model = None
        self.trained = False
        self.training_history = []
        self.best_model = None
        self.best_score = float('-inf')
        
        logger.info("Trainer initialized")

    def train(self, 
              model: Any, 
              X: Union[np.ndarray, pd.DataFrame], 
              y: Union[np.ndarray, pd.Series],
              validation_split: float = 0.2,
              epochs: int = 100,
              batch_size: int = 32,
              verbose: bool = True) -> Dict[str, Any]:
        """Train a model with the provided data.
        
        Args:
            model: ML model to train
            X: Feature matrix
            y: Target vector
            validation_split: Fraction of data to use for validation
            epochs: Number of training epochs (for iterative models)
            batch_size: Batch size for training (for iterative models)
            verbose: Whether to print training progress
            
        Returns:
            Dictionary with training results and metrics
        """
        logger.info(f"Starting training with {len(X)} samples")
        
        start_time = datetime.now()
        
        # Split data into train and validation sets
        X_train, X_val, y_train, y_val = train_test_split(
            X, y, test_size=validation_split, random_state=42
        )
        
        self.model = model
        
        # Determine if model has a fit method that accepts validation data
        if hasattr(model, 'fit'):
            # For scikit-learn style models
            if hasattr(model, 'partial_fit'):
                # For incremental learning models
                self._train_incremental(model, X_train, y_train, X_val, y_val, epochs, batch_size, verbose)
            else:
                # For standard scikit-learn models
                model.fit(X_train, y_train)
        else:
            raise ValueError("Model must have a 'fit' method")
        
        # Evaluate the trained model
        train_pred = model.predict(X_train)
        val_pred = model.predict(X_val)
        
        # Calculate metrics
        train_metrics = self._calculate_metrics(y_train, train_pred, model)
        val_metrics = self._calculate_metrics(y_val, val_pred, model)
        
        # Record training history
        training_result = {
            'model_type': type(model).__name__,
            'training_samples': len(X_train),
            'validation_samples': len(X_val),
            'training_metrics': train_metrics,
            'validation_metrics': val_metrics,
            'start_time': start_time.isoformat(),
            'end_time': datetime.now().isoformat(),
            'duration_seconds': (datetime.now() - start_time).total_seconds()
        }
        
        self.training_history.append(training_result)
        self.trained = True
        
        # Update best model if current model is better
        current_score = val_metrics.get('accuracy', val_metrics.get('mse', val_metrics.get('f1_score', 0)))
        if current_score > self.best_score:
            self.best_model = model
            self.best_score = current_score
        
        if verbose:
            logger.info(f"Training completed. Validation metrics: {val_metrics}")
        
        return training_result

    def _train_incremental(self, model: Any, X_train: np.ndarray, y_train: np.ndarray,
                          X_val: np.ndarray, y_val: np.ndarray, 
                          epochs: int, batch_size: int, verbose: bool):
        """Train a model incrementally (for models that support partial_fit).
        
        Args:
            model: Incremental learning model
            X_train: Training features
            y_train: Training targets
            X_val: Validation features
            y_val: Validation targets
            epochs: Number of epochs to train
            batch_size: Batch size for training
            verbose: Whether to print training progress
        """
        # Get unique classes for classifiers that need them
        if hasattr(model, 'classes_'):
            classes = np.unique(y_train)
        
        for epoch in range(epochs):
            # Shuffle training data
            indices = np.random.permutation(len(X_train))
            X_train_shuffled = X_train[indices]
            y_train_shuffled = y_train[indices]
            
            # Train in batches
            for i in range(0, len(X_train), batch_size):
                X_batch = X_train_shuffled[i:i+batch_size]
                y_batch = y_train_shuffled[i:i+batch_size]
                
                if hasattr(model, 'partial_fit'):
                    if epoch == 0:  # On first epoch, pass classes for classifiers
                        model.partial_fit(X_batch, y_batch, classes=classes)
                    else:
                        model.partial_fit(X_batch, y_batch)
            
            # Evaluate on validation set periodically
            if verbose and (epoch + 1) % 10 == 0:
                val_pred = model.predict(X_val)
                val_metrics = self._calculate_metrics(y_val, val_pred, model)
                logger.info(f"Epoch {epoch + 1}/{epochs}, Validation Metrics: {val_metrics}")

    def _calculate_metrics(self, y_true: Union[np.ndarray, pd.Series], 
                          y_pred: Union[np.ndarray, pd.Series], 
                          model: Any) -> Dict[str, float]:
        """Calculate evaluation metrics for the model.
        
        Args:
            y_true: True target values
            y_pred: Predicted target values
            model: The trained model
            
        Returns:
            Dictionary with calculated metrics
        """
        metrics = {}
        
        # Determine if this is a classification or regression problem
        if len(np.unique(y_true)) / len(y_true) < 0.05:  # Heuristic for classification
            # Classification metrics
            metrics['accuracy'] = accuracy_score(y_true, y_pred)
            metrics['precision'] = precision_score(y_true, y_pred, average='weighted', zero_division=0)
            metrics['recall'] = recall_score(y_true, y_pred, average='weighted', zero_division=0)
            metrics['f1_score'] = f1_score(y_true, y_pred, average='weighted', zero_division=0)
        else:
            # Regression metrics
            metrics['mse'] = mean_squared_error(y_true, y_pred)
            metrics['rmse'] = np.sqrt(metrics['mse'])
            metrics['mae'] = np.mean(np.abs(y_true - y_pred))
            
            # Calculate R² score
            ss_res = np.sum((y_true - y_pred) ** 2)
            ss_tot = np.sum((y_true - np.mean(y_true)) ** 2)
            metrics['r2_score'] = 1 - (ss_res / ss_tot) if ss_tot != 0 else 0.0
        
        return metrics

    def fine_tune_model(self, 
                       model: Any,
                       X: Union[np.ndarray, pd.DataFrame], 
                       y: Union[np.ndarray, pd.Series],
                       param_grid: Dict[str, List[Any]],
                       cv: int = 5) -> Tuple[Any, Dict[str, Any]]:
        """Fine-tune model hyperparameters using grid search.
        
        Args:
            model: ML model to fine-tune
            X: Feature matrix
            y: Target vector
            param_grid: Dictionary of hyperparameters to tune
            cv: Number of cross-validation folds
            
        Returns:
            Tuple of (best_model, tuning_results)
        """
        from sklearn.model_selection import GridSearchCV
        
        logger.info(f"Starting hyperparameter tuning with grid search")
        
        # Create grid search object
        grid_search = GridSearchCV(
            estimator=model,
            param_grid=param_grid,
            cv=cv,
            scoring='accuracy' if len(np.unique(y)) / len(y) < 0.05 else 'neg_mean_squared_error',
            n_jobs=-1
        )
        
        # Fit grid search
        grid_search.fit(X, y)
        
        # Get results
        tuning_results = {
            'best_params': grid_search.best_params_,
            'best_score': grid_search.best_score_,
            'best_estimator': grid_search.best_estimator_,
            'cv_results': grid_search.cv_results_
        }
        
        logger.info(f"Hyperparameter tuning completed. Best score: {grid_search.best_score_}")
        
        return grid_search.best_estimator_, tuning_results

    def save_model(self, model: Any, filepath: str):
        """Save a trained model to disk.
        
        Args:
            model: Trained model to save
            filepath: Path to save the model
        """
        logger.info(f"Saving model to {filepath}")
        
        # Create directory if it doesn't exist
        os.makedirs(os.path.dirname(filepath), exist_ok=True)
        
        joblib.dump(model, filepath)
        logger.info("Model saved successfully")

    def load_model(self, filepath: str) -> Any:
        """Load a trained model from disk.
        
        Args:
            filepath: Path to load the model from
            
        Returns:
            Loaded model
        """
        logger.info(f"Loading model from {filepath}")
        
        model = joblib.load(filepath)
        logger.info("Model loaded successfully")
        
        return model

    def get_training_history(self) -> List[Dict[str, Any]]:
        """Get the training history.
        
        Returns:
            List of training results
        """
        return self.training_history

    def reset(self):
        """Reset the trainer to its initial state."""
        self.model = None
        self.trained = False
        self.training_history = []
        self.best_model = None
        self.best_score = float('-inf')
        
        logger.info("Trainer reset to initial state")