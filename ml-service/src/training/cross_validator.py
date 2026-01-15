"""Cross Validator module for Finance Tracker Platform.

This module contains the cross-validation functionality for ML models.
"""

import logging
import numpy as np
import pandas as pd
from typing import Dict, Any, List, Optional, Union, Callable, Tuple
from datetime import datetime
from sklearn.model_selection import (
    cross_val_score, StratifiedKFold, KFold, 
    LeaveOneOut, ShuffleSplit, TimeSeriesSplit
)
from sklearn.metrics import (
    make_scorer, accuracy_score, mean_squared_error,
    precision_score, recall_score, f1_score, r2_score
)
import matplotlib.pyplot as plt
import seaborn as sns

logger = logging.getLogger(__name__)


class CrossValidator:
    """Core cross-validator class for ML models."""

    def __init__(self, validator_config: Optional[Dict[str, Any]] = None):
        """Initialize the cross-validator.
        
        Args:
            validator_config: Configuration dictionary for the validator
        """
        self.validator_config = validator_config or {}
        self.validation_history = []
        
        logger.info("CrossValidator initialized")

    def validate(self, 
                model: Any, 
                X: Union[np.ndarray, pd.DataFrame], 
                y: Union[np.ndarray, pd.Series],
                cv: int = 5,
                scoring: Optional[Union[str, Callable]] = None,
                cv_strategy: str = 'kfold',
                stratify: bool = True,
                random_state: int = 42) -> Dict[str, Any]:
        """Perform cross-validation on the model.
        
        Args:
            model: ML model to validate
            X: Feature matrix
            y: Target vector
            cv: Number of cross-validation folds or CV splitter
            scoring: Scoring metric to use (if None, auto-determined)
            cv_strategy: Cross-validation strategy ('kfold', 'stratified', 'timeseries', 'shuffle', 'leaveoneout')
            stratify: Whether to stratify the splits (for classification)
            random_state: Random state for reproducibility
            
        Returns:
            Dictionary with validation results
        """
        logger.info(f"Starting {cv}-fold cross-validation using {cv_strategy} strategy")
        
        start_time = datetime.now()
        
        # Determine scoring if not specified
        if scoring is None:
            scoring = 'accuracy' if len(np.unique(y)) / len(y) < 0.05 else 'neg_mean_squared_error'
        
        # Determine CV strategy
        if cv_strategy == 'kfold':
            cv_splitter = KFold(n_splits=cv, shuffle=True, random_state=random_state)
        elif cv_strategy == 'stratified':
            if stratify and len(np.unique(y)) < 20:  # Only for classification with reasonable number of classes
                cv_splitter = StratifiedKFold(n_splits=cv, shuffle=True, random_state=random_state)
            else:
                cv_splitter = KFold(n_splits=cv, shuffle=True, random_state=random_state)
        elif cv_strategy == 'timeseries':
            cv_splitter = TimeSeriesSplit(n_splits=cv)
        elif cv_strategy == 'shuffle':
            cv_splitter = ShuffleSplit(n_splits=cv, test_size=0.2, random_state=random_state)
        elif cv_strategy == 'leaveoneout':
            cv_splitter = LeaveOneOut()
        else:
            raise ValueError(f"Unknown cross-validation strategy: {cv_strategy}")
        
        # Perform cross-validation
        scores = cross_val_score(model, X, y, cv=cv_splitter, scoring=scoring)
        
        # Calculate metrics
        cv_metrics = {
            'mean_score': float(np.mean(scores)),
            'std_score': float(np.std(scores)),
            'min_score': float(np.min(scores)),
            'max_score': float(np.max(scores)),
            'scores': [float(score) for score in scores],
            'n_splits': len(scores)
        }
        
        # Prepare validation result
        validation_result = {
            'model_type': type(model).__name__,
            'cv_strategy': cv_strategy,
            'cv_folds': cv,
            'scoring': scoring if isinstance(scoring, str) else 'custom_scorer',
            'cv_metrics': cv_metrics,
            'stratify_used': stratify if cv_strategy == 'stratified' else None,
            'start_time': start_time.isoformat(),
            'end_time': datetime.now().isoformat(),
            'duration_seconds': (datetime.now() - start_time).total_seconds()
        }
        
        self.validation_history.append(validation_result)
        
        logger.info(f"Cross-validation completed. Mean score: {cv_metrics['mean_score']:.4f} (+/- {cv_metrics['std_score']*2:.4f})")
        return validation_result

    def validate_with_multiple_metrics(self, 
                                    model: Any, 
                                    X: Union[np.ndarray, pd.DataFrame], 
                                    y: Union[np.ndarray, pd.Series],
                                    cv: int = 5,
                                    scoring: Optional[List[str]] = None,
                                    cv_strategy: str = 'kfold',
                                    random_state: int = 42) -> Dict[str, Any]:
        """Perform cross-validation with multiple metrics.
        
        Args:
            model: ML model to validate
            X: Feature matrix
            y: Target vector
            cv: Number of cross-validation folds
            scoring: List of scoring metrics to use
            cv_strategy: Cross-validation strategy
            random_state: Random state for reproducibility
            
        Returns:
            Dictionary with validation results for multiple metrics
        """
        logger.info(f"Starting cross-validation with multiple metrics: {scoring}")
        
        from sklearn.model_selection import cross_validate
        
        start_time = datetime.now()
        
        # Determine scoring if not specified
        if scoring is None:
            if len(np.unique(y)) / len(y) < 0.05:  # Classification
                scoring = ['accuracy', 'precision_weighted', 'recall_weighted', 'f1_weighted']
            else:  # Regression
                scoring = ['neg_mean_squared_error', 'neg_mean_absolute_error', 'r2']
        
        # Perform cross-validation with multiple metrics
        cv_results = cross_validate(
            model, X, y, 
            cv=cv, 
            scoring=scoring,
            return_train_score=True
        )
        
        # Process results
        multi_metrics = {}
        for metric in scoring:
            test_scores = cv_results[f'test_{metric}']
            train_scores = cv_results[f'train_{metric}']
            
            multi_metrics[metric] = {
                'test_mean': float(np.mean(test_scores)),
                'test_std': float(np.std(test_scores)),
                'test_min': float(np.min(test_scores)),
                'test_max': float(np.max(test_scores)),
                'test_scores': [float(score) for score in test_scores],
                'train_mean': float(np.mean(train_scores)),
                'train_std': float(np.std(train_scores)),
                'train_scores': [float(score) for score in train_scores],
                'overfitting_gap': float(np.mean(train_scores) - np.mean(test_scores))
            }
        
        # Prepare validation result
        validation_result = {
            'model_type': type(model).__name__,
            'cv_strategy': cv_strategy,
            'cv_folds': cv,
            'multi_metrics': multi_metrics,
            'scoring_metrics': scoring,
            'start_time': start_time.isoformat(),
            'end_time': datetime.now().isoformat(),
            'duration_seconds': (datetime.now() - start_time).total_seconds()
        }
        
        self.validation_history.append(validation_result)
        
        logger.info(f"Multi-metric cross-validation completed with {len(scoring)} metrics")
        return validation_result

    def time_series_validation(self, 
                             model: Any, 
                             X: Union[np.ndarray, pd.DataFrame], 
                             y: Union[np.ndarray, pd.Series],
                             n_splits: int = 5) -> Dict[str, Any]:
        """Perform time series cross-validation.
        
        Args:
            model: ML model to validate
            X: Feature matrix (should be temporally ordered)
            y: Target vector (should be temporally ordered)
            n_splits: Number of splits for time series CV
            
        Returns:
            Dictionary with time series validation results
        """
        logger.info(f"Starting time series cross-validation with {n_splits} splits")
        
        start_time = datetime.now()
        
        # Use TimeSeriesSplit for time series validation
        tscv = TimeSeriesSplit(n_splits=n_splits)
        
        scores = []
        fold_results = []
        
        for fold, (train_idx, test_idx) in enumerate(tscv.split(X)):
            X_train, X_test = X[train_idx], X[test_idx]
            y_train, y_test = y[train_idx], y[test_idx]
            
            # Train model
            model_fold = type(model)(**model.get_params()) if hasattr(model, 'get_params') else model
            model_fold.fit(X_train, y_train)
            
            # Evaluate model
            y_pred = model_fold.predict(X_test)
            
            # Calculate metric based on problem type
            if len(np.unique(y)) / len(y) < 0.05:  # Classification
                score = accuracy_score(y_test, y_pred)
            else:  # Regression
                score = r2_score(y_test, y_pred)
            
            scores.append(score)
            
            fold_result = {
                'fold': fold,
                'train_size': len(train_idx),
                'test_size': len(test_idx),
                'score': score,
                'train_indices': train_idx.tolist(),
                'test_indices': test_idx.tolist()
            }
            fold_results.append(fold_result)
        
        # Calculate metrics
        cv_metrics = {
            'mean_score': float(np.mean(scores)),
            'std_score': float(np.std(scores)),
            'min_score': float(np.min(scores)),
            'max_score': float(np.max(scores)),
            'scores': [float(score) for score in scores],
            'fold_results': fold_results,
            'n_splits': n_splits
        }
        
        # Prepare validation result
        validation_result = {
            'model_type': type(model).__name__,
            'cv_strategy': 'time_series',
            'cv_metrics': cv_metrics,
            'start_time': start_time.isoformat(),
            'end_time': datetime.now().isoformat(),
            'duration_seconds': (datetime.now() - start_time).total_seconds()
        }
        
        self.validation_history.append(validation_result)
        
        logger.info(f"Time series cross-validation completed. Mean score: {cv_metrics['mean_score']:.4f}")
        return validation_result

    def nested_cross_validation(self, 
                              model_class: Any,
                              param_grid: Dict[str, List[Any]],
                              X: Union[np.ndarray, pd.DataFrame], 
                              y: Union[np.ndarray, pd.Series],
                              outer_cv: int = 5,
                              inner_cv: int = 3,
                              scoring: Optional[str] = None) -> Dict[str, Any]:
        """Perform nested cross-validation for unbiased model evaluation.
        
        Args:
            model_class: ML model class (not instance) to validate
            param_grid: Parameter grid for hyperparameter tuning
            X: Feature matrix
            y: Target vector
            outer_cv: Number of folds for outer CV loop
            inner_cv: Number of folds for inner CV loop (for hyperparameter tuning)
            scoring: Scoring metric to use
            
        Returns:
            Dictionary with nested validation results
        """
        logger.info(f"Starting nested cross-validation ({outer_cv}-outer, {inner_cv}-inner)")
        
        from sklearn.model_selection import GridSearchCV
        
        start_time = datetime.now()
        
        # Determine scoring if not specified
        if scoring is None:
            scoring = 'accuracy' if len(np.unique(y)) / len(y) < 0.05 else 'neg_mean_squared_error'
        
        outer_scores = []
        nested_results = []
        
        # Outer cross-validation loop
        outer_cv_splitter = KFold(n_splits=outer_cv, shuffle=True, random_state=42)
        
        for fold, (train_idx, test_idx) in enumerate(outer_cv_splitter.split(X)):
            X_train_outer, X_test_outer = X[train_idx], X[test_idx]
            y_train_outer, y_test_outer = y[train_idx], y[test_idx]
            
            # Inner cross-validation for hyperparameter tuning
            grid_search = GridSearchCV(
                estimator=model_class(),
                param_grid=param_grid,
                cv=inner_cv,
                scoring=scoring
            )
            
            grid_search.fit(X_train_outer, y_train_outer)
            
            # Evaluate best model on outer test set
            best_model = grid_search.best_estimator_
            outer_score = best_model.score(X_test_outer, y_test_outer)
            
            outer_scores.append(outer_score)
            
            fold_result = {
                'fold': fold,
                'best_params': grid_search.best_params_,
                'best_score_inner': grid_search.best_score_,
                'outer_score': outer_score,
                'train_indices': train_idx.tolist(),
                'test_indices': test_idx.tolist()
            }
            nested_results.append(fold_result)
        
        # Calculate metrics
        nested_metrics = {
            'mean_outer_score': float(np.mean(outer_scores)),
            'std_outer_score': float(np.std(outer_scores)),
            'min_outer_score': float(np.min(outer_scores)),
            'max_outer_score': float(np.max(outer_scores)),
            'outer_scores': [float(score) for score in outer_scores],
            'nested_results': nested_results,
            'outer_cv_folds': outer_cv,
            'inner_cv_folds': inner_cv
        }
        
        # Prepare validation result
        validation_result = {
            'model_type': model_class.__name__,
            'cv_strategy': 'nested',
            'param_grid_size': len(param_grid) if isinstance(param_grid, dict) else 0,
            'nested_metrics': nested_metrics,
            'scoring': scoring,
            'start_time': start_time.isoformat(),
            'end_time': datetime.now().isoformat(),
            'duration_seconds': (datetime.now() - start_time).total_seconds()
        }
        
        self.validation_history.append(validation_result)
        
        logger.info(f"Nested cross-validation completed. Mean outer score: {nested_metrics['mean_outer_score']:.4f}")
        return validation_result

    def plot_cv_results(self, 
                       validation_result: Dict[str, Any], 
                       output_path: Optional[str] = None):
        """Plot cross-validation results.
        
        Args:
            validation_result: Result from a validation method
            output_path: Optional path to save the plot
        """
        if 'cv_metrics' not in validation_result:
            logger.warning("No cv_metrics found in validation result")
            return
        
        cv_metrics = validation_result['cv_metrics']
        
        if 'scores' not in cv_metrics:
            logger.warning("No scores found in cv_metrics")
            return
        
        scores = cv_metrics['scores']
        
        plt.figure(figsize=(10, 6))
        
        # Plot scores
        plt.subplot(1, 2, 1)
        plt.plot(range(1, len(scores) + 1), scores, marker='o')
        plt.title('Cross-Validation Scores by Fold')
        plt.xlabel('Fold')
        plt.ylabel('Score')
        plt.grid(True)
        
        # Plot distribution of scores
        plt.subplot(1, 2, 2)
        plt.hist(scores, bins=min(10, len(scores)), edgecolor='black')
        plt.title('Distribution of CV Scores')
        plt.xlabel('Score')
        plt.ylabel('Frequency')
        
        plt.tight_layout()
        
        if output_path:
            plt.savefig(output_path)
            plt.close()
            logger.info(f"CV results plot saved to {output_path}")
        else:
            plt.show()

    def compare_cv_strategies(self, 
                            model: Any,
                            X: Union[np.ndarray, pd.DataFrame], 
                            y: Union[np.ndarray, pd.Series],
                            strategies: List[str] = ['kfold', 'stratified', 'shuffle'],
                            cv: int = 5) -> Dict[str, Any]:
        """Compare different cross-validation strategies.
        
        Args:
            model: ML model to validate
            X: Feature matrix
            y: Target vector
            strategies: List of CV strategies to compare
            cv: Number of folds for each strategy
            
        Returns:
            Dictionary with comparison results
        """
        logger.info(f"Comparing CV strategies: {strategies}")
        
        comparison_results = {}
        
        for strategy in strategies:
            try:
                result = self.validate(model, X, y, cv=cv, cv_strategy=strategy)
                comparison_results[strategy] = result
            except Exception as e:
                logger.error(f"Error with {strategy} strategy: {str(e)}")
                comparison_results[strategy] = {'error': str(e)}
        
        comparison_summary = {
            'strategy_comparison': comparison_results,
            'best_strategy': self._find_best_strategy(comparison_results),
            'compared_strategies': strategies,
            'comparison_timestamp': datetime.now().isoformat()
        }
        
        logger.info("CV strategy comparison completed")
        return comparison_summary

    def _find_best_strategy(self, comparison_results: Dict[str, Dict]) -> str:
        """Find the best CV strategy based on scores.
        
        Args:
            comparison_results: Dictionary with validation results for each strategy
            
        Returns:
            Name of the best strategy
        """
        best_strategy = None
        best_score = float('-inf')
        
        for strategy_name, result in comparison_results.items():
            if 'error' in result:
                continue  # Skip strategies with errors
            
            score = result['cv_metrics']['mean_score']
            if score > best_score:
                best_score = score
                best_strategy = strategy_name
        
        return best_strategy or 'unknown'

    def get_validation_history(self) -> List[Dict[str, Any]]:
        """Get the validation history.
        
        Returns:
            List of validation results
        """
        return self.validation_history

    def generate_validation_report(self, 
                                 validation_result: Dict[str, Any], 
                                 output_path: Optional[str] = None) -> str:
        """Generate a detailed validation report.
        
        Args:
            validation_result: Result from a validation method
            output_path: Optional path to save the report
            
        Returns:
            Validation report as a string
        """
        report = f"""
Cross-Validation Report
=======================

Model Type: {validation_result['model_type']}
CV Strategy: {validation_result['cv_strategy']}
CV Folds: {validation_result['cv_folds']}
Scoring Metric: {validation_result['scoring']}
Duration: {validation_result['duration_seconds']:.2f} seconds
Start Time: {validation_result['start_time']}
End Time: {validation_result['end_time']}

Results:
--------
"""
        
        if 'cv_metrics' in validation_result:
            metrics = validation_result['cv_metrics']
            report += f"- Mean Score: {metrics['mean_score']:.4f}\n"
            report += f"- Std Score: {metrics['std_score']:.4f}\n"
            report += f"- Min Score: {metrics['min_score']:.4f}\n"
            report += f"- Max Score: {metrics['max_score']:.4f}\n"
            report += f"- Number of Splits: {metrics['n_splits']}\n"
        elif 'multi_metrics' in validation_result:
            multi_metrics = validation_result['multi_metrics']
            report += "Multi-Metric Results:\n"
            for metric, values in multi_metrics.items():
                report += f"  {metric}:\n"
                report += f"    - Test Mean: {values['test_mean']:.4f}\n"
                report += f"    - Test Std: {values['test_std']:.4f}\n"
                report += f"    - Overfitting Gap: {values['overfitting_gap']:.4f}\n"
        
        if output_path:
            with open(output_path, 'w') as f:
                f.write(report)
            logger.info(f"Validation report saved to {output_path}")
        
        return report

    def reset(self):
        """Reset the validator to its initial state."""
        self.validation_history = []
        
        logger.info("CrossValidator reset to initial state")