"""Hyperparameter Tuner module for Finance Tracker Platform.

This module contains the hyperparameter tuning functionality for ML models.
"""

import logging
import numpy as np
import pandas as pd
from typing import Dict, Any, List, Optional, Union, Tuple
from datetime import datetime
from sklearn.model_selection import GridSearchCV, RandomizedSearchCV
from sklearn.model_selection import cross_val_score
from sklearn.metrics import make_scorer
import optuna
from optuna.samplers import TPESampler
import joblib
import os

logger = logging.getLogger(__name__)


class HyperparameterTuner:
    """Core hyperparameter tuner class for ML models."""

    def __init__(self, tuner_config: Optional[Dict[str, Any]] = None):
        """Initialize the hyperparameter tuner.
        
        Args:
            tuner_config: Configuration dictionary for the tuner
        """
        self.tuner_config = tuner_config or {}
        self.study = None
        self.best_params = None
        self.best_score = float('-inf')
        self.tuning_history = []
        
        logger.info("HyperparameterTuner initialized")

    def tune_with_grid_search(self, 
                            model: Any,
                            param_grid: Dict[str, List[Any]], 
                            X: Union[np.ndarray, pd.DataFrame], 
                            y: Union[np.ndarray, pd.Series],
                            cv: int = 5,
                            scoring: Optional[str] = None,
                            n_jobs: int = -1) -> Dict[str, Any]:
        """Tune hyperparameters using grid search.
        
        Args:
            model: ML model to tune
            param_grid: Dictionary of hyperparameters to search
            X: Feature matrix
            y: Target vector
            cv: Number of cross-validation folds
            scoring: Scoring metric to use (if None, auto-determined)
            n_jobs: Number of jobs to run in parallel
            
        Returns:
            Dictionary with tuning results
        """
        logger.info(f"Starting grid search hyperparameter tuning with {len(param_grid)} parameters")
        
        start_time = datetime.now()
        
        # Determine scoring if not specified
        if scoring is None:
            scoring = 'accuracy' if len(np.unique(y)) / len(y) < 0.05 else 'neg_mean_squared_error'
        
        # Create grid search object
        grid_search = GridSearchCV(
            estimator=model,
            param_grid=param_grid,
            cv=cv,
            scoring=scoring,
            n_jobs=n_jobs,
            verbose=1
        )
        
        # Fit grid search
        grid_search.fit(X, y)
        
        # Prepare tuning result
        tuning_result = {
            'method': 'grid_search',
            'best_params': grid_search.best_params_,
            'best_score': grid_search.best_score_,
            'best_estimator': grid_search.best_estimator_,
            'cv_results': self._format_cv_results(grid_search.cv_results_),
            'scoring': scoring,
            'cv_folds': cv,
            'start_time': start_time.isoformat(),
            'end_time': datetime.now().isoformat(),
            'duration_seconds': (datetime.now() - start_time).total_seconds()
        }
        
        self.best_params = grid_search.best_params_
        self.best_score = grid_search.best_score_
        self.tuning_history.append(tuning_result)
        
        logger.info(f"Grid search completed. Best score: {grid_search.best_score_}")
        return tuning_result

    def tune_with_random_search(self, 
                              model: Any,
                              param_distributions: Dict[str, Any], 
                              X: Union[np.ndarray, pd.DataFrame], 
                              y: Union[np.ndarray, pd.Series],
                              n_iter: int = 10,
                              cv: int = 5,
                              scoring: Optional[str] = None,
                              n_jobs: int = -1) -> Dict[str, Any]:
        """Tune hyperparameters using random search.
        
        Args:
            model: ML model to tune
            param_distributions: Dictionary of hyperparameter distributions
            X: Feature matrix
            y: Target vector
            n_iter: Number of iterations to run
            cv: Number of cross-validation folds
            scoring: Scoring metric to use (if None, auto-determined)
            n_jobs: Number of jobs to run in parallel
            
        Returns:
            Dictionary with tuning results
        """
        logger.info(f"Starting random search hyperparameter tuning with {n_iter} iterations")
        
        start_time = datetime.now()
        
        # Determine scoring if not specified
        if scoring is None:
            scoring = 'accuracy' if len(np.unique(y)) / len(y) < 0.05 else 'neg_mean_squared_error'
        
        # Create random search object
        random_search = RandomizedSearchCV(
            estimator=model,
            param_distributions=param_distributions,
            n_iter=n_iter,
            cv=cv,
            scoring=scoring,
            n_jobs=n_jobs,
            random_state=42,
            verbose=1
        )
        
        # Fit random search
        random_search.fit(X, y)
        
        # Prepare tuning result
        tuning_result = {
            'method': 'random_search',
            'best_params': random_search.best_params_,
            'best_score': random_search.best_score_,
            'best_estimator': random_search.best_estimator_,
            'cv_results': self._format_cv_results(random_search.cv_results_),
            'scoring': scoring,
            'cv_folds': cv,
            'n_iterations': n_iter,
            'start_time': start_time.isoformat(),
            'end_time': datetime.now().isoformat(),
            'duration_seconds': (datetime.now() - start_time).total_seconds()
        }
        
        self.best_params = random_search.best_params_
        self.best_score = random_search.best_score_
        self.tuning_history.append(tuning_result)
        
        logger.info(f"Random search completed. Best score: {random_search.best_score_}")
        return tuning_result

    def tune_with_optuna(self, 
                        model_class: Any,
                        param_space: Dict[str, Any],
                        X: Union[np.ndarray, pd.DataFrame], 
                        y: Union[np.ndarray, pd.Series],
                        n_trials: int = 100,
                        cv: int = 5,
                        scoring: Optional[str] = None,
                        direction: str = 'maximize') -> Dict[str, Any]:
        """Tune hyperparameters using Optuna Bayesian optimization.
        
        Args:
            model_class: ML model class (not instance) to tune
            param_space: Dictionary defining parameter search space
            X: Feature matrix
            y: Target vector
            n_trials: Number of trials to run
            cv: Number of cross-validation folds
            scoring: Scoring metric to use (if None, auto-determined)
            direction: Direction to optimize ('maximize' or 'minimize')
            
        Returns:
            Dictionary with tuning results
        """
        logger.info(f"Starting Optuna hyperparameter tuning with {n_trials} trials")
        
        start_time = datetime.now()
        
        # Determine scoring if not specified
        if scoring is None:
            scoring = 'accuracy' if len(np.unique(y)) / len(y) < 0.05 else 'neg_mean_squared_error'
        
        # Define objective function
        def objective(trial):
            # Suggest hyperparameters based on the param_space
            params = {}
            for param_name, param_config in param_space.items():
                if isinstance(param_config, dict) and 'type' in param_config:
                    param_type = param_config['type']
                    if param_type == 'int':
                        params[param_name] = trial.suggest_int(
                            param_name, 
                            param_config['low'], 
                            param_config['high'],
                            step=param_config.get('step', 1)
                        )
                    elif param_type == 'float':
                        params[param_name] = trial.suggest_float(
                            param_name, 
                            param_config['low'], 
                            param_config['high'],
                            step=param_config.get('step')
                        )
                    elif param_type == 'categorical':
                        params[param_name] = trial.suggest_categorical(
                            param_name, 
                            param_config['choices']
                        )
                    elif param_type == 'log_uniform':
                        params[param_name] = trial.suggest_float(
                            param_name, 
                            param_config['low'], 
                            param_config['high'],
                            log=True
                        )
                else:
                    # Default to suggesting categorical values
                    if isinstance(param_config, list):
                        params[param_name] = trial.suggest_categorical(param_name, param_config)
                    else:
                        params[param_name] = param_config
            
            # Create model with suggested parameters
            model = model_class(**params)
            
            # Perform cross-validation
            scores = cross_val_score(model, X, y, cv=cv, scoring=scoring)
            score = np.mean(scores)
            
            return score
        
        # Create study
        self.study = optuna.create_study(direction=direction, sampler=TPESampler(seed=42))
        
        # Optimize
        self.study.optimize(objective, n_trials=n_trials)
        
        # Get best parameters
        best_params = self.study.best_params
        best_score = self.study.best_value
        
        # Create best model
        best_model = model_class(**best_params)
        best_model.fit(X, y)
        
        # Prepare tuning result
        tuning_result = {
            'method': 'optuna_bayesian',
            'best_params': best_params,
            'best_score': best_score,
            'best_estimator': best_model,
            'study_trials': len(self.study.trials),
            'study_direction': direction,
            'n_trials': n_trials,
            'scoring': scoring,
            'cv_folds': cv,
            'trials_history': [
                {
                    'trial_number': trial.number,
                    'params': trial.params,
                    'value': trial.value,
                    'state': str(trial.state)
                } for trial in self.study.trials if trial.state.name == 'COMPLETE'
            ],
            'start_time': start_time.isoformat(),
            'end_time': datetime.now().isoformat(),
            'duration_seconds': (datetime.now() - start_time).total_seconds()
        }
        
        self.best_params = best_params
        self.best_score = best_score
        self.tuning_history.append(tuning_result)
        
        logger.info(f"Optuna tuning completed. Best score: {best_score}")
        return tuning_result

    def _format_cv_results(self, cv_results: Dict[str, Any]) -> Dict[str, Any]:
        """Format cross-validation results for better readability.
        
        Args:
            cv_results: Raw cross-validation results from sklearn
            
        Returns:
            Formatted cross-validation results
        """
        formatted = {}
        
        # Extract important metrics
        for key, value in cv_results.items():
            if 'time' in key or 'score' in key:
                formatted[key] = value[:10].tolist() if hasattr(value, 'tolist') else value[:10]  # Limit to first 10 results for brevity
            elif key == 'params':
                formatted[key] = value[:10]  # Limit to first 10 parameter sets
            elif key == 'rank_test_score':
                formatted[key] = value[:10].tolist() if hasattr(value, 'tolist') else value[:10]
        
        return formatted

    def compare_tuning_methods(self, 
                             model: Any,
                             param_grid: Dict[str, List[Any]],
                             param_distributions: Dict[str, Any],
                             X: Union[np.ndarray, pd.DataFrame], 
                             y: Union[np.ndarray, pd.Series],
                             cv: int = 5,
                             scoring: Optional[str] = None) -> Dict[str, Any]:
        """Compare different hyperparameter tuning methods.
        
        Args:
            model: ML model to tune
            param_grid: Parameter grid for grid search
            param_distributions: Parameter distributions for random search
            X: Feature matrix
            y: Target vector
            cv: Number of cross-validation folds
            scoring: Scoring metric to use
            
        Returns:
            Dictionary with comparison results
        """
        logger.info("Comparing hyperparameter tuning methods")
        
        comparison_results = {}
        
        # Grid search
        try:
            grid_result = self.tune_with_grid_search(
                model, param_grid, X, y, cv=cv, scoring=scoring
            )
            comparison_results['grid_search'] = grid_result
        except Exception as e:
            logger.error(f"Grid search failed: {str(e)}")
            comparison_results['grid_search'] = {'error': str(e)}
        
        # Random search
        try:
            random_result = self.tune_with_random_search(
                model, param_distributions, X, y, n_iter=50, cv=cv, scoring=scoring
            )
            comparison_results['random_search'] = random_result
        except Exception as e:
            logger.error(f"Random search failed: {str(e)}")
            comparison_results['random_search'] = {'error': str(e)}
        
        comparison_summary = {
            'method_comparison': comparison_results,
            'best_method': self._find_best_method(comparison_results),
            'comparison_timestamp': datetime.now().isoformat()
        }
        
        logger.info("Hyperparameter tuning method comparison completed")
        return comparison_summary

    def _find_best_method(self, comparison_results: Dict[str, Dict]) -> str:
        """Find the best tuning method based on scores.
        
        Args:
            comparison_results: Dictionary with tuning results for each method
            
        Returns:
            Name of the best method
        """
        best_method = None
        best_score = float('-inf')
        
        for method_name, result in comparison_results.items():
            if 'error' in result:
                continue  # Skip methods with errors
            
            score = result.get('best_score', float('-inf'))
            if score > best_score:
                best_score = score
                best_method = method_name
        
        return best_method or 'unknown'

    def save_tuning_results(self, results: Dict[str, Any], filepath: str):
        """Save tuning results to disk.
        
        Args:
            results: Tuning results to save
            filepath: Path to save the results
        """
        logger.info(f"Saving tuning results to {filepath}")
        
        # Create directory if it doesn't exist
        os.makedirs(os.path.dirname(filepath), exist_ok=True)
        
        joblib.dump(results, filepath)
        logger.info("Tuning results saved successfully")

    def load_tuning_results(self, filepath: str) -> Dict[str, Any]:
        """Load tuning results from disk.
        
        Args:
            filepath: Path to load the results from
            
        Returns:
            Loaded tuning results
        """
        logger.info(f"Loading tuning results from {filepath}")
        
        results = joblib.load(filepath)
        logger.info("Tuning results loaded successfully")
        
        return results

    def get_tuning_history(self) -> List[Dict[str, Any]]:
        """Get the tuning history.
        
        Returns:
            List of tuning results
        """
        return self.tuning_history

    def generate_tuning_report(self, 
                             tuning_result: Dict[str, Any], 
                             output_path: Optional[str] = None) -> str:
        """Generate a detailed tuning report.
        
        Args:
            tuning_result: Result from a tuning method
            output_path: Optional path to save the report
            
        Returns:
            Tuning report as a string
        """
        report = f"""
Hyperparameter Tuning Report
============================

Method: {tuning_result['method']}
Best Score: {tuning_result['best_score']:.4f}
Scoring Metric: {tuning_result['scoring']}
CV Folds: {tuning_result['cv_folds']}
Duration: {tuning_result['duration_seconds']:.2f} seconds
Start Time: {tuning_result['start_time']}
End Time: {tuning_result['end_time']}

Best Parameters:
----------------
"""
        
        for param, value in tuning_result['best_params'].items():
            report += f"- {param}: {value}\n"
        
        if 'n_iterations' in tuning_result:
            report += f"\nIterations: {tuning_result['n_iterations']}"
        
        if output_path:
            with open(output_path, 'w') as f:
                f.write(report)
            logger.info(f"Tuning report saved to {output_path}")
        
        return report

    def reset(self):
        """Reset the tuner to its initial state."""
        self.study = None
        self.best_params = None
        self.best_score = float('-inf')
        self.tuning_history = []
        
        logger.info("HyperparameterTuner reset to initial state")