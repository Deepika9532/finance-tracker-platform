"""Evaluator module for Finance Tracker Platform.

This module contains the evaluation functionality for ML models.
"""

import logging
import numpy as np
import pandas as pd
from typing import Dict, Any, List, Optional, Union, Tuple
from datetime import datetime
import matplotlib.pyplot as plt
import seaborn as sns
from sklearn.metrics import (
    accuracy_score, precision_score, recall_score, f1_score, 
    mean_squared_error, mean_absolute_error, r2_score,
    confusion_matrix, classification_report, roc_auc_score, roc_curve
)
from sklearn.model_selection import cross_val_score

logger = logging.getLogger(__name__)


class Evaluator:
    """Core evaluator class for ML models."""

    def __init__(self):
        """Initialize the evaluator."""
        self.evaluation_history = []
        
        logger.info("Evaluator initialized")

    def evaluate_model(self, 
                      model: Any, 
                      X_test: Union[np.ndarray, pd.DataFrame], 
                      y_test: Union[np.ndarray, pd.Series],
                      model_type: str = 'auto') -> Dict[str, Any]:
        """Evaluate a trained model on test data.
        
        Args:
            model: Trained ML model to evaluate
            X_test: Test feature matrix
            y_test: Test target vector
            model_type: Type of model ('classification', 'regression', or 'auto')
            
        Returns:
            Dictionary with evaluation results and metrics
        """
        logger.info(f"Evaluating model on {len(X_test)} test samples")
        
        start_time = datetime.now()
        
        # Make predictions
        y_pred = model.predict(X_test)
        
        # Determine model type if not specified
        if model_type == 'auto':
            model_type = 'classification' if len(np.unique(y_test)) / len(y_test) < 0.05 else 'regression'
        
        # Calculate metrics based on model type
        if model_type == 'classification':
            metrics = self._evaluate_classification(y_test, y_pred, model, X_test)
        else:
            metrics = self._evaluate_regression(y_test, y_pred)
        
        # Prepare evaluation result
        evaluation_result = {
            'model_type': model_type,
            'test_samples': len(X_test),
            'evaluation_metrics': metrics,
            'start_time': start_time.isoformat(),
            'end_time': datetime.now().isoformat(),
            'duration_seconds': (datetime.now() - start_time).total_seconds()
        }
        
        self.evaluation_history.append(evaluation_result)
        
        logger.info(f"Model evaluation completed. Metrics: {metrics}")
        return evaluation_result

    def _evaluate_classification(self, 
                               y_true: Union[np.ndarray, pd.Series], 
                               y_pred: Union[np.ndarray, pd.Series],
                               model: Any,
                               X: Union[np.ndarray, pd.DataFrame]) -> Dict[str, Any]:
        """Evaluate classification model.
        
        Args:
            y_true: True target values
            y_pred: Predicted target values
            model: Trained classification model
            X: Feature matrix (for calculating additional metrics)
            
        Returns:
            Dictionary with classification metrics
        """
        metrics = {}
        
        # Basic classification metrics
        metrics['accuracy'] = accuracy_score(y_true, y_pred)
        metrics['precision'] = precision_score(y_true, y_pred, average='weighted', zero_division=0)
        metrics['recall'] = recall_score(y_true, y_pred, average='weighted', zero_division=0)
        metrics['f1_score'] = f1_score(y_true, y_pred, average='weighted', zero_division=0)
        
        # Per-class metrics
        metrics['classification_report'] = classification_report(y_true, y_pred, output_dict=True)
        
        # Confusion matrix
        cm = confusion_matrix(y_true, y_pred)
        metrics['confusion_matrix'] = cm.tolist()
        
        # Calculate additional metrics if possible
        try:
            # ROC AUC (only for binary classification or if probabilities are available)
            if hasattr(model, "predict_proba"):
                y_proba = model.predict_proba(X)
                if y_proba.shape[1] == 2:  # Binary classification
                    metrics['roc_auc'] = roc_auc_score(y_true, y_proba[:, 1])
                else:  # Multiclass
                    metrics['roc_auc'] = roc_auc_score(y_true, y_proba, multi_class='ovr', average='weighted')
            elif len(np.unique(y_true)) == 2:  # Binary classification
                metrics['roc_auc'] = roc_auc_score(y_true, y_pred)
        except Exception as e:
            logger.warning(f"Could not calculate ROC AUC: {str(e)}")
        
        return metrics

    def _evaluate_regression(self, 
                           y_true: Union[np.ndarray, pd.Series], 
                           y_pred: Union[np.ndarray, pd.Series]) -> Dict[str, Any]:
        """Evaluate regression model.
        
        Args:
            y_true: True target values
            y_pred: Predicted target values
            
        Returns:
            Dictionary with regression metrics
        """
        metrics = {}
        
        # Basic regression metrics
        metrics['mse'] = mean_squared_error(y_true, y_pred)
        metrics['rmse'] = np.sqrt(metrics['mse'])
        metrics['mae'] = mean_absolute_error(y_true, y_pred)
        metrics['r2_score'] = r2_score(y_true, y_pred)
        
        # Mean Absolute Percentage Error (MAPE)
        metrics['mape'] = np.mean(np.abs((y_true - y_pred) / (y_true + 1e-8))) * 100
        
        # Additional metrics
        metrics['explained_variance'] = self._explained_variance_score(y_true, y_pred)
        
        return metrics

    def _explained_variance_score(self, y_true: np.ndarray, y_pred: np.ndarray) -> float:
        """Calculate explained variance score.
        
        Args:
            y_true: True target values
            y_pred: Predicted target values
            
        Returns:
            Explained variance score
        """
        var_y_true = np.var(y_true)
        if var_y_true == 0:
            return 1.0 if np.var(y_true - y_pred) == 0 else 0.0
        return 1 - (np.var(y_true - y_pred) / var_y_true)

    def cross_validate(self, 
                      model: Any, 
                      X: Union[np.ndarray, pd.DataFrame], 
                      y: Union[np.ndarray, pd.Series],
                      cv: int = 5,
                      scoring: Optional[str] = None) -> Dict[str, Any]:
        """Perform cross-validation evaluation.
        
        Args:
            model: ML model to evaluate
            X: Feature matrix
            y: Target vector
            cv: Number of cross-validation folds
            scoring: Scoring metric to use (if None, auto-determined)
            
        Returns:
            Dictionary with cross-validation results
        """
        logger.info(f"Performing {cv}-fold cross-validation")
        
        start_time = datetime.now()
        
        # Determine scoring if not specified
        if scoring is None:
            scoring = 'accuracy' if len(np.unique(y)) / len(y) < 0.05 else 'neg_mean_squared_error'
        
        # Perform cross-validation
        cv_scores = cross_val_score(model, X, y, cv=cv, scoring=scoring)
        
        # Calculate metrics
        cv_metrics = {
            'mean_cv_score': float(np.mean(cv_scores)),
            'std_cv_score': float(np.std(cv_scores)),
            'cv_scores': [float(score) for score in cv_scores],
            'min_cv_score': float(np.min(cv_scores)),
            'max_cv_score': float(np.max(cv_scores))
        }
        
        cv_result = {
            'cv_folds': cv,
            'scoring_metric': scoring,
            'cv_metrics': cv_metrics,
            'start_time': start_time.isoformat(),
            'end_time': datetime.now().isoformat(),
            'duration_seconds': (datetime.now() - start_time).total_seconds()
        }
        
        logger.info(f"Cross-validation completed. Mean score: {cv_metrics['mean_cv_score']:.4f} (+/- {cv_metrics['std_cv_score']*2:.4f})")
        return cv_result

    def compare_models(self, 
                      models: List[Tuple[Any, str]], 
                      X_test: Union[np.ndarray, pd.DataFrame], 
                      y_test: Union[np.ndarray, pd.Series],
                      model_type: str = 'auto') -> Dict[str, Any]:
        """Compare multiple models on the same test data.
        
        Args:
            models: List of tuples containing (model, model_name)
            X_test: Test feature matrix
            y_test: Test target vector
            model_type: Type of model ('classification', 'regression', or 'auto')
            
        Returns:
            Dictionary with comparison results
        """
        logger.info(f"Comparing {len(models)} models")
        
        comparison_results = {}
        
        for model, model_name in models:
            logger.info(f"Evaluating model: {model_name}")
            try:
                result = self.evaluate_model(model, X_test, y_test, model_type)
                comparison_results[model_name] = result['evaluation_metrics']
            except Exception as e:
                logger.error(f"Error evaluating model {model_name}: {str(e)}")
                comparison_results[model_name] = {'error': str(e)}
        
        comparison_summary = {
            'model_comparison': comparison_results,
            'best_model': self._find_best_model(comparison_results, model_type),
            'comparison_timestamp': datetime.now().isoformat()
        }
        
        logger.info("Model comparison completed")
        return comparison_summary

    def _find_best_model(self, comparison_results: Dict[str, Dict], model_type: str) -> str:
        """Find the best model based on evaluation metrics.
        
        Args:
            comparison_results: Dictionary with evaluation results for each model
            model_type: Type of model ('classification' or 'regression')
            
        Returns:
            Name of the best model
        """
        best_model = None
        best_score = float('-inf')
        
        for model_name, metrics in comparison_results.items():
            if 'error' in metrics:
                continue  # Skip models with errors
                
            if model_type == 'classification':
                score = metrics.get('f1_score', metrics.get('accuracy', 0))
            else:
                score = metrics.get('r2_score', -metrics.get('rmse', float('inf')))
            
            if score > best_score:
                best_score = score
                best_model = model_name
        
        return best_model or 'unknown'

    def generate_evaluation_report(self, 
                                 evaluation_result: Dict[str, Any], 
                                 output_path: Optional[str] = None) -> str:
        """Generate a detailed evaluation report.
        
        Args:
            evaluation_result: Result from evaluate_model
            output_path: Optional path to save the report
            
        Returns:
            Evaluation report as a string
        """
        report = f"""
Model Evaluation Report
======================

Model Type: {evaluation_result['model_type']}
Test Samples: {evaluation_result['test_samples']}
Evaluation Time: {evaluation_result['duration_seconds']:.2f} seconds
Start Time: {evaluation_result['start_time']}
End Time: {evaluation_result['end_time']}

Metrics:
--------
"""
        
        metrics = evaluation_result['evaluation_metrics']
        for key, value in metrics.items():
            if key not in ['confusion_matrix', 'classification_report']:
                if isinstance(value, float):
                    report += f"- {key}: {value:.4f}\n"
                else:
                    report += f"- {key}: {value}\n"
        
        if 'classification_report' in metrics:
            report += "\nClassification Report:\n"
            report += str(metrics['classification_report'])
        
        if output_path:
            with open(output_path, 'w') as f:
                f.write(report)
            logger.info(f"Evaluation report saved to {output_path}")
        
        return report

    def plot_confusion_matrix(self, 
                            y_true: Union[np.ndarray, pd.Series], 
                            y_pred: Union[np.ndarray, pd.Series],
                            class_names: Optional[List[str]] = None,
                            output_path: Optional[str] = None):
        """Plot a confusion matrix.
        
        Args:
            y_true: True target values
            y_pred: Predicted target values
            class_names: Names of the classes
            output_path: Optional path to save the plot
        """
        cm = confusion_matrix(y_true, y_pred)
        
        plt.figure(figsize=(10, 8))
        sns.heatmap(
            cm, 
            annot=True, 
            fmt='d', 
            cmap='Blues',
            xticklabels=class_names or sorted(np.unique(y_true)),
            yticklabels=class_names or sorted(np.unique(y_true))
        )
        plt.title('Confusion Matrix')
        plt.xlabel('Predicted Label')
        plt.ylabel('True Label')
        
        if output_path:
            plt.savefig(output_path)
            plt.close()
            logger.info(f"Confusion matrix plot saved to {output_path}")
        else:
            plt.show()

    def plot_roc_curve(self, 
                      model: Any, 
                      X: Union[np.ndarray, pd.DataFrame], 
                      y: Union[np.ndarray, pd.Series],
                      output_path: Optional[str] = None):
        """Plot ROC curve for binary classification models.
        
        Args:
            model: Trained binary classification model
            X: Feature matrix
            y: Target vector
            output_path: Optional path to save the plot
        """
        if not hasattr(model, "predict_proba"):
            logger.warning("Model does not support probability prediction, cannot plot ROC curve")
            return
        
        y_proba = model.predict_proba(X)
        
        if y_proba.shape[1] != 2:
            logger.warning("ROC curve is only available for binary classification")
            return
        
        fpr, tpr, _ = roc_curve(y, y_proba[:, 1])
        auc_score = roc_auc_score(y, y_proba[:, 1])
        
        plt.figure(figsize=(8, 6))
        plt.plot(fpr, tpr, color='darkorange', lw=2, label=f'ROC curve (AUC = {auc_score:.2f})')
        plt.plot([0, 1], [0, 1], color='navy', lw=2, linestyle='--', label='Random Classifier')
        plt.xlim([0.0, 1.0])
        plt.ylim([0.0, 1.05])
        plt.xlabel('False Positive Rate')
        plt.ylabel('True Positive Rate')
        plt.title('Receiver Operating Characteristic (ROC) Curve')
        plt.legend(loc="lower right")
        
        if output_path:
            plt.savefig(output_path)
            plt.close()
            logger.info(f"ROC curve plot saved to {output_path}")
        else:
            plt.show()

    def get_evaluation_history(self) -> List[Dict[str, Any]]:
        """Get the evaluation history.
        
        Returns:
            List of evaluation results
        """
        return self.evaluation_history

    def reset(self):
        """Reset the evaluator to its initial state."""
        self.evaluation_history = []
        
        logger.info("Evaluator reset to initial state")