"""Training Service for Finance Tracker Platform.

This service handles all model training operations, including data preprocessing,
model training, evaluation, and saving trained models.
"""

import json
import logging
import os
from typing import Dict, Any, List, Optional
from datetime import datetime

from models.spending_predictor.model import SpendingPredictor
from models.spending_predictor.preprocessing import SpendingPreprocessor
from models.spending_predictor.feature_engineering import SpendingFeatureEngineer

from models.category_classifier.model import CategoryClassifier
from models.category_classifier.text_processor import TextProcessor
from models.category_classifier.feature_extraction import CategoryFeatureExtractor

from models.anomaly_detector.model import AnomalyDetector
from models.anomaly_detector.detector import AnomalyDetectionEngine

from models.budget_optimizer.model import BudgetOptimizer
from models.budget_optimizer.optimizer import BudgetOptimizationEngine

from models.savings_forecaster.model import SavingsForecaster
from models.savings_forecaster.forecaster import SavingsForecastEngine

from data.preprocessing.cleaners import DataCleaner
from data.preprocessing.transformers import DataTransformer
from data.feature_engineering.temporal_features import TemporalFeatureEngineer
from data.feature_engineering.categorical_features import CategoricalFeatureEncoder

logger = logging.getLogger(__name__)


class TrainingService:
    """Service class to handle all model training operations."""

    def __init__(self):
        """Initialize the training service."""
        self.data_cleaner = DataCleaner()
        self.data_transformer = DataTransformer()
        self.temporal_feature_engineer = TemporalFeatureEngineer()
        self.categorical_feature_encoder = CategoricalFeatureEncoder()
        
        logger.info("TrainingService initialized")

    def train_spending_predictor(self, training_data: List[Dict[str, Any]], 
                               model_config: Optional[Dict[str, Any]] = None,
                               save_path: Optional[str] = None) -> Dict[str, Any]:
        """Train a spending predictor model.
        
        Args:
            training_data: List of dictionaries containing training samples
            model_config: Configuration for the model
            save_path: Optional path to save the trained model
            
        Returns:
            Dictionary with training metrics and model info
        """
        logger.info(f"Starting training for spending predictor with {len(training_data)} samples")
        
        try:
            # Initialize model
            model = SpendingPredictor(model_config)
            
            # Preprocess data
            preprocessor = SpendingPreprocessor()
            processed_data = preprocessor.preprocess_training_data(training_data)
            
            # Extract features
            feature_engineer = SpendingFeatureEngineer()
            X, y = feature_engineer.extract_features(processed_data)
            
            # Train model
            model.train(X, y)
            
            # Evaluate model
            metrics = model.evaluate(X, y)
            
            # Save model if path provided
            if save_path:
                model.save(save_path)
                logger.info(f"Spending predictor saved to {save_path}")
            
            result = {
                "model_type": "spending_predictor",
                "samples_trained": len(training_data),
                "metrics": metrics,
                "training_completed_at": datetime.now().isoformat(),
                "model_version": model.model_version,
                "feature_names": model.feature_names
            }
            
            logger.info(f"Spending predictor training completed: {metrics}")
            return result
            
        except Exception as e:
            logger.error(f"Error in spending predictor training: {str(e)}")
            raise

    def train_category_classifier(self, training_data: List[Dict[str, Any]], 
                                model_config: Optional[Dict[str, Any]] = None,
                                save_path: Optional[str] = None) -> Dict[str, Any]:
        """Train a category classifier model.
        
        Args:
            training_data: List of dictionaries containing training samples with descriptions and categories
            model_config: Configuration for the model
            save_path: Optional path to save the trained model
            
        Returns:
            Dictionary with training metrics and model info
        """
        logger.info(f"Starting training for category classifier with {len(training_data)} samples")
        
        try:
            # Initialize model
            model = CategoryClassifier(model_config)
            
            # Process text data
            text_processor = TextProcessor()
            processed_data = text_processor.process_training_data(training_data)
            
            # Extract features
            feature_extractor = CategoryFeatureExtractor()
            X, y = feature_extractor.extract_features(processed_data)
            
            # Train model
            model.train(X, y)
            
            # Evaluate model
            metrics = model.evaluate(X, y)
            
            # Save model if path provided
            if save_path:
                model.save(save_path)
                logger.info(f"Category classifier saved to {save_path}")
            
            result = {
                "model_type": "category_classifier",
                "samples_trained": len(training_data),
                "metrics": metrics,
                "training_completed_at": datetime.now().isoformat(),
                "model_version": model.model_version,
                "categories": model.config.get('categories', []),
                "feature_names": model.feature_names
            }
            
            logger.info(f"Category classifier training completed: {metrics}")
            return result
            
        except Exception as e:
            logger.error(f"Error in category classifier training: {str(e)}")
            raise

    def train_anomaly_detector(self, training_data: List[Dict[str, Any]], 
                             model_config: Optional[Dict[str, Any]] = None,
                             save_path: Optional[str] = None) -> Dict[str, Any]:
        """Train an anomaly detector model.
        
        Args:
            training_data: List of dictionaries containing normal transaction data
            model_config: Configuration for the model
            save_path: Optional path to save the trained model
            
        Returns:
            Dictionary with training metrics and model info
        """
        logger.info(f"Starting training for anomaly detector with {len(training_data)} samples")
        
        try:
            # Initialize model
            model = AnomalyDetector(model_config)
            
            # Process data
            detector_engine = AnomalyDetectionEngine()
            processed_data = detector_engine.prepare_training_data(training_data)
            
            # Extract features
            X = detector_engine.extract_features(processed_data)
            
            # Train model (unsupervised learning)
            model.train(X)
            
            # Evaluate model using synthetic anomalies
            synthetic_anomalies = detector_engine.generate_synthetic_anomalies(X)
            evaluation_metrics = detector_engine.evaluate_detection_performance(
                model, X, synthetic_anomalies
            )
            
            # Save model if path provided
            if save_path:
                model.save(save_path)
                logger.info(f"Anomaly detector saved to {save_path}")
            
            result = {
                "model_type": "anomaly_detector",
                "samples_trained": len(training_data),
                "metrics": evaluation_metrics,
                "training_completed_at": datetime.now().isoformat(),
                "model_version": model.model_version,
                "feature_names": model.feature_names
            }
            
            logger.info(f"Anomaly detector training completed: {evaluation_metrics}")
            return result
            
        except Exception as e:
            logger.error(f"Error in anomaly detector training: {str(e)}")
            raise

    def train_budget_optimizer(self, training_data: List[Dict[str, Any]], 
                             model_config: Optional[Dict[str, Any]] = None,
                             save_path: Optional[str] = None) -> Dict[str, Any]:
        """Train a budget optimizer model.
        
        Args:
            training_data: List of dictionaries containing user financial profiles and optimal budgets
            model_config: Configuration for the model
            save_path: Optional path to save the trained model
            
        Returns:
            Dictionary with training metrics and model info
        """
        logger.info(f"Starting training for budget optimizer with {len(training_data)} samples")
        
        try:
            # Initialize model
            model = BudgetOptimizer(model_config)
            
            # Process data
            optimizer_engine = BudgetOptimizationEngine()
            processed_data = optimizer_engine.prepare_training_data(training_data)
            
            # Extract features
            X, y = optimizer_engine.extract_features(processed_data)
            
            # Train model
            model.train(X, y)
            
            # Evaluate model
            metrics = model.evaluate(X, y)
            
            # Save model if path provided
            if save_path:
                model.save(save_path)
                logger.info(f"Budget optimizer saved to {save_path}")
            
            result = {
                "model_type": "budget_optimizer",
                "samples_trained": len(training_data),
                "metrics": metrics,
                "training_completed_at": datetime.now().isoformat(),
                "model_version": model.model_version,
                "categories": model.config.get('categories', []),
                "feature_names": model.feature_names
            }
            
            logger.info(f"Budget optimizer training completed: {metrics}")
            return result
            
        except Exception as e:
            logger.error(f"Error in budget optimizer training: {str(e)}")
            raise

    def train_savings_forecaster(self, training_data: List[Dict[str, Any]], 
                               model_config: Optional[Dict[str, Any]] = None,
                               save_path: Optional[str] = None) -> Dict[str, Any]:
        """Train a savings forecaster model.
        
        Args:
            training_data: List of dictionaries containing user financial histories and savings outcomes
            model_config: Configuration for the model
            save_path: Optional path to save the trained model
            
        Returns:
            Dictionary with training metrics and model info
        """
        logger.info(f"Starting training for savings forecaster with {len(training_data)} samples")
        
        try:
            # Initialize model
            model = SavingsForecaster(model_config)
            
            # Process data
            forecaster_engine = SavingsForecastEngine()
            processed_data = forecaster_engine.prepare_training_data(training_data)
            
            # Extract features
            X, y = forecaster_engine.extract_features(processed_data)
            
            # Train model
            model.train(X, y)
            
            # Evaluate model
            metrics = model.evaluate(X, y)
            
            # Save model if path provided
            if save_path:
                model.save(save_path)
                logger.info(f"Savings forecaster saved to {save_path}")
            
            result = {
                "model_type": "savings_forecaster",
                "samples_trained": len(training_data),
                "metrics": metrics,
                "training_completed_at": datetime.now().isoformat(),
                "model_version": model.model_version,
                "feature_names": model.feature_names
            }
            
            logger.info(f"Savings forecaster training completed: {metrics}")
            return result
            
        except Exception as e:
            logger.error(f"Error in savings forecaster training: {str(e)}")
            raise

    def retrain_model(self, model_type: str, new_training_data: List[Dict[str, Any]],
                     model_path: str, save_path: str) -> Dict[str, Any]:
        """Retrain an existing model with new data.
        
        Args:
            model_type: Type of model to retrain
            new_training_data: New data to use for retraining
            model_path: Path to the existing trained model
            save_path: Path to save the retrained model
            
        Returns:
            Dictionary with retraining metrics and model info
        """
        logger.info(f"Starting retraining for {model_type} with {len(new_training_data)} new samples")
        
        try:
            # Load existing model
            if model_type == "spending_predictor":
                model = SpendingPredictor()
                model.load(model_path)
                
                # Retrain with new data
                preprocessor = SpendingPreprocessor()
                processed_data = preprocessor.preprocess_training_data(new_training_data)
                
                feature_engineer = SpendingFeatureEngineer()
                X, y = feature_engineer.extract_features(processed_data)
                
                model.retrain(X, y)
                
            elif model_type == "category_classifier":
                model = CategoryClassifier()
                model.load(model_path)
                
                text_processor = TextProcessor()
                processed_data = text_processor.process_training_data(new_training_data)
                
                feature_extractor = CategoryFeatureExtractor()
                X, y = feature_extractor.extract_features(processed_data)
                
                model.retrain(X, y)
                
            elif model_type == "anomaly_detector":
                model = AnomalyDetector()
                model.load(model_path)
                
                detector_engine = AnomalyDetectionEngine()
                processed_data = detector_engine.prepare_training_data(new_training_data)
                
                X = detector_engine.extract_features(processed_data)
                
                model.retrain(X)
                
            elif model_type == "budget_optimizer":
                model = BudgetOptimizer()
                model.load(model_path)
                
                optimizer_engine = BudgetOptimizationEngine()
                processed_data = optimizer_engine.prepare_training_data(new_training_data)
                
                X, y = optimizer_engine.extract_features(processed_data)
                
                model.retrain(X, y)
                
            elif model_type == "savings_forecaster":
                model = SavingsForecaster()
                model.load(model_path)
                
                forecaster_engine = SavingsForecastEngine()
                processed_data = forecaster_engine.prepare_training_data(new_training_data)
                
                X, y = forecaster_engine.extract_features(processed_data)
                
                model.retrain(X, y)
                
            else:
                raise ValueError(f"Unknown model type: {model_type}")
            
            # Save retrained model
            model.save(save_path)
            
            result = {
                "model_type": model_type,
                "samples_retrained": len(new_training_data),
                "retraining_completed_at": datetime.now().isoformat(),
                "model_version": model.model_version,
                "original_model_path": model_path,
                "retrained_model_path": save_path
            }
            
            logger.info(f"Model retraining completed for {model_type}")
            return result
            
        except Exception as e:
            logger.error(f"Error in model retraining: {str(e)}")
            raise

    def cross_validate_model(self, model_type: str, training_data: List[Dict[str, Any]], 
                           cv_folds: int = 5, model_config: Optional[Dict[str, Any]] = None) -> Dict[str, Any]:
        """Perform cross-validation for a model type.
        
        Args:
            model_type: Type of model to cross-validate
            training_data: Data to use for cross-validation
            cv_folds: Number of cross-validation folds
            model_config: Configuration for the model
            
        Returns:
            Dictionary with cross-validation metrics
        """
        logger.info(f"Starting cross-validation for {model_type} with {cv_folds} folds")
        
        try:
            # Import sklearn here to avoid issues if not installed
            from sklearn.model_selection import KFold
            import numpy as np
            
            # Prepare data based on model type
            if model_type == "spending_predictor":
                preprocessor = SpendingPreprocessor()
                processed_data = preprocessor.preprocess_training_data(training_data)
                
                feature_engineer = SpendingFeatureEngineer()
                X, y = feature_engineer.extract_features(processed_data)
                
                model_class = SpendingPredictor
                
            elif model_type == "category_classifier":
                text_processor = TextProcessor()
                processed_data = text_processor.process_training_data(training_data)
                
                feature_extractor = CategoryFeatureExtractor()
                X, y = feature_extractor.extract_features(processed_data)
                
                model_class = CategoryClassifier
                
            elif model_type == "anomaly_detector":
                # Anomaly detectors are typically unsupervised, so we'll use a different approach
                detector_engine = AnomalyDetectionEngine()
                processed_data = detector_engine.prepare_training_data(training_data)
                
                X = detector_engine.extract_features(processed_data)
                
                # For anomaly detection, we'll evaluate on the same data
                # In practice, this would be more complex
                kf = KFold(n_splits=cv_folds, shuffle=True, random_state=42)
                scores = []
                
                for train_idx, val_idx in kf.split(X):
                    X_train, X_val = X[train_idx], X[val_idx]
                    
                    model = AnomalyDetector(model_config)
                    model.train(X_train)
                    
                    # Evaluate using reconstruction error or similar metric
                    score = model.evaluate(X_val)
                    scores.append(score)
                
                avg_score = np.mean(scores)
                std_score = np.std(scores)
                
                result = {
                    "model_type": model_type,
                    "cv_folds": cv_folds,
                    "mean_score": float(avg_score),
                    "std_score": float(std_score),
                    "scores": [float(s) for s in scores],
                    "cross_validation_completed_at": datetime.now().isoformat()
                }
                
                logger.info(f"Cross-validation completed for {model_type}: {result}")
                return result
                
            elif model_type == "budget_optimizer":
                optimizer_engine = BudgetOptimizationEngine()
                processed_data = optimizer_engine.prepare_training_data(training_data)
                
                X, y = optimizer_engine.extract_features(processed_data)
                
                model_class = BudgetOptimizer
                
            elif model_type == "savings_forecaster":
                forecaster_engine = SavingsForecastEngine()
                processed_data = forecaster_engine.prepare_training_data(training_data)
                
                X, y = forecaster_engine.extract_features(processed_data)
                
                model_class = SavingsForecaster
                
            else:
                raise ValueError(f"Unknown model type: {model_type}")
            
            # Perform k-fold cross-validation
            kf = KFold(n_splits=cv_folds, shuffle=True, random_state=42)
            scores = []
            
            for train_idx, val_idx in kf.split(X):
                X_train, X_val = X[train_idx], X[val_idx]
                y_train, y_val = y[train_idx], y[val_idx]
                
                model = model_class(model_config)
                model.train(X_train, y_train)
                
                score = model.evaluate(X_val, y_val)
                scores.append(score)
            
            avg_score = np.mean(scores)
            std_score = np.std(scores)
            
            result = {
                "model_type": model_type,
                "cv_folds": cv_folds,
                "mean_score": float(avg_score),
                "std_score": float(std_score),
                "scores": [float(s) for s in scores],
                "cross_validation_completed_at": datetime.now().isoformat()
            }
            
            logger.info(f"Cross-validation completed for {model_type}: {result}")
            return result
            
        except Exception as e:
            logger.error(f"Error in cross-validation: {str(e)}")
            raise