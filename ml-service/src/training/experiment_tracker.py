"""Experiment Tracker module for Finance Tracker Platform.

This module contains the functionality for tracking ML experiments and results.
"""

import logging
import json
import os
import hashlib
from datetime import datetime
from typing import Dict, Any, List, Optional, Union
import pandas as pd
import numpy as np
import joblib
from dataclasses import dataclass, asdict
from enum import Enum

logger = logging.getLogger(__name__)


class ExperimentStatus(Enum):
    """Enum for experiment statuses."""
    PENDING = "pending"
    RUNNING = "running"
    COMPLETED = "completed"
    FAILED = "failed"
    CANCELLED = "cancelled"


@dataclass
class ExperimentResult:
    """Data class to store experiment results."""
    experiment_id: str
    experiment_name: str
    model_type: str
    parameters: Dict[str, Any]
    metrics: Dict[str, float]
    training_duration: float
    start_time: datetime
    end_time: datetime
    status: ExperimentStatus
    artifacts_path: str
    tags: List[str]
    metadata: Dict[str, Any]


class ExperimentTracker:
    """Core experiment tracker class for ML experiments."""

    def __init__(self, storage_path: str = "./experiment_logs"):
        """Initialize the experiment tracker.
        
        Args:
            storage_path: Path to store experiment logs and artifacts
        """
        self.storage_path = storage_path
        self.experiments: Dict[str, ExperimentResult] = {}
        self.current_experiment = None
        
        # Create storage directory
        os.makedirs(self.storage_path, exist_ok=True)
        
        logger.info(f"ExperimentTracker initialized with storage at {storage_path}")

    def start_experiment(self, 
                        experiment_name: str,
                        model_type: str,
                        parameters: Dict[str, Any],
                        tags: Optional[List[str]] = None,
                        metadata: Optional[Dict[str, Any]] = None) -> str:
        """Start a new experiment.
        
        Args:
            experiment_name: Name of the experiment
            model_type: Type of model being used
            parameters: Hyperparameters and configuration
            tags: Optional tags for the experiment
            metadata: Optional additional metadata
            
        Returns:
            Experiment ID
        """
        logger.info(f"Starting experiment: {experiment_name}")
        
        # Generate unique experiment ID
        experiment_id = self._generate_experiment_id(experiment_name)
        
        # Create experiment artifacts directory
        experiment_dir = os.path.join(self.storage_path, experiment_id)
        os.makedirs(experiment_dir, exist_ok=True)
        
        # Create experiment result object
        experiment_result = ExperimentResult(
            experiment_id=experiment_id,
            experiment_name=experiment_name,
            model_type=model_type,
            parameters=parameters,
            metrics={},
            training_duration=0.0,
            start_time=datetime.now(),
            end_time=datetime.now(),  # Will be updated when experiment ends
            status=ExperimentStatus.RUNNING,
            artifacts_path=experiment_dir,
            tags=tags or [],
            metadata=metadata or {}
        )
        
        # Store the experiment
        self.experiments[experiment_id] = experiment_result
        self.current_experiment = experiment_result
        
        logger.info(f"Experiment started with ID: {experiment_id}")
        return experiment_id

    def log_metrics(self, 
                   experiment_id: str, 
                   metrics: Dict[str, Union[float, int, str]]) -> bool:
        """Log metrics for an experiment.
        
        Args:
            experiment_id: ID of the experiment
            metrics: Dictionary of metrics to log
            
        Returns:
            True if successful, False otherwise
        """
        if experiment_id not in self.experiments:
            logger.error(f"Experiment {experiment_id} not found")
            return False
        
        logger.info(f"Logging metrics for experiment {experiment_id}: {list(metrics.keys())}")
        
        # Update experiment metrics
        self.experiments[experiment_id].metrics.update(metrics)
        
        # Save metrics to file
        metrics_file = os.path.join(self.experiments[experiment_id].artifacts_path, "metrics.json")
        with open(metrics_file, 'w') as f:
            json.dump(self.experiments[experiment_id].metrics, f, indent=2, default=str)
        
        return True

    def log_parameters(self, 
                      experiment_id: str, 
                      parameters: Dict[str, Any]) -> bool:
        """Log parameters for an experiment.
        
        Args:
            experiment_id: ID of the experiment
            parameters: Dictionary of parameters to log
            
        Returns:
            True if successful, False otherwise
        """
        if experiment_id not in self.experiments:
            logger.error(f"Experiment {experiment_id} not found")
            return False
        
        logger.info(f"Logging parameters for experiment {experiment_id}: {list(parameters.keys())}")
        
        # Update experiment parameters
        self.experiments[experiment_id].parameters.update(parameters)
        
        # Save parameters to file
        params_file = os.path.join(self.experiments[experiment_id].artifacts_path, "parameters.json")
        with open(params_file, 'w') as f:
            json.dump(self.experiments[experiment_id].parameters, f, indent=2, default=str)
        
        return True

    def log_artifact(self, 
                    experiment_id: str, 
                    artifact: Any, 
                    filename: str) -> bool:
        """Log an artifact for an experiment.
        
        Args:
            experiment_id: ID of the experiment
            artifact: Artifact to save (model, dataframe, etc.)
            filename: Name of the file to save the artifact as
            
        Returns:
            True if successful, False otherwise
        """
        if experiment_id not in self.experiments:
            logger.error(f"Experiment {experiment_id} not found")
            return False
        
        logger.info(f"Logging artifact {filename} for experiment {experiment_id}")
        
        # Create full path for the artifact
        artifact_path = os.path.join(self.experiments[experiment_id].artifacts_path, filename)
        
        # Save artifact based on its type
        if isinstance(artifact, (pd.DataFrame, np.ndarray)):
            artifact.to_csv(artifact_path) if isinstance(artifact, pd.DataFrame) else np.savetxt(artifact_path, artifact)
        elif hasattr(artifact, 'save'):  # For models with a save method
            artifact.save(artifact_path)
        else:
            # Use joblib for general Python objects
            joblib.dump(artifact, artifact_path)
        
        logger.info(f"Artifact saved to {artifact_path}")
        return True

    def end_experiment(self, 
                      experiment_id: str, 
                      status: ExperimentStatus = ExperimentStatus.COMPLETED,
                      additional_metrics: Optional[Dict[str, float]] = None) -> bool:
        """End an experiment and finalize its results.
        
        Args:
            experiment_id: ID of the experiment
            status: Final status of the experiment
            additional_metrics: Additional metrics to log before ending
            
        Returns:
            True if successful, False otherwise
        """
        if experiment_id not in self.experiments:
            logger.error(f"Experiment {experiment_id} not found")
            return False
        
        logger.info(f"Ending experiment {experiment_id} with status: {status.value}")
        
        # Update metrics if provided
        if additional_metrics:
            self.experiments[experiment_id].metrics.update(additional_metrics)
        
        # Update end time and status
        self.experiments[experiment_id].end_time = datetime.now()
        self.experiments[experiment_id].status = status
        
        # Calculate training duration
        duration = (self.experiments[experiment_id].end_time - 
                   self.experiments[experiment_id].start_time).total_seconds()
        self.experiments[experiment_id].training_duration = duration
        
        # Save final experiment result
        self._save_experiment_result(experiment_id)
        
        # Update current experiment if this was the active one
        if self.current_experiment and self.current_experiment.experiment_id == experiment_id:
            self.current_experiment = None
        
        logger.info(f"Experiment {experiment_id} ended successfully")
        return True

    def get_experiment(self, experiment_id: str) -> Optional[ExperimentResult]:
        """Get details of a specific experiment.
        
        Args:
            experiment_id: ID of the experiment
            
        Returns:
            ExperimentResult object or None if not found
        """
        return self.experiments.get(experiment_id)

    def get_experiments_by_status(self, status: ExperimentStatus) -> List[ExperimentResult]:
        """Get all experiments with a specific status.
        
        Args:
            status: Status to filter by
            
        Returns:
            List of ExperimentResult objects
        """
        return [exp for exp in self.experiments.values() if exp.status == status]

    def get_experiments_by_tag(self, tag: str) -> List[ExperimentResult]:
        """Get all experiments with a specific tag.
        
        Args:
            tag: Tag to filter by
            
        Returns:
            List of ExperimentResult objects
        """
        return [exp for exp in self.experiments.values() if tag in exp.tags]

    def get_all_experiments(self) -> List[ExperimentResult]:
        """Get all experiments.
        
        Returns:
            List of all ExperimentResult objects
        """
        return list(self.experiments.values())

    def get_experiment_summary(self, experiment_id: str) -> Dict[str, Any]:
        """Get a summary of an experiment.
        
        Args:
            experiment_id: ID of the experiment
            
        Returns:
            Dictionary with experiment summary
        """
        if experiment_id not in self.experiments:
            logger.error(f"Experiment {experiment_id} not found")
            return {}
        
        exp = self.experiments[experiment_id]
        return {
            'experiment_id': exp.experiment_id,
            'experiment_name': exp.experiment_name,
            'model_type': exp.model_type,
            'status': exp.status.value,
            'start_time': exp.start_time.isoformat(),
            'end_time': exp.end_time.isoformat(),
            'duration': exp.training_duration,
            'metrics': exp.metrics,
            'parameters': exp.parameters,
            'tags': exp.tags,
            'artifacts_path': exp.artifacts_path
        }

    def compare_experiments(self, 
                           experiment_ids: List[str],
                           metric_name: str = 'accuracy') -> List[Dict[str, Any]]:
        """Compare multiple experiments based on a specific metric.
        
        Args:
            experiment_ids: List of experiment IDs to compare
            metric_name: Name of the metric to compare on
            
        Returns:
            List of experiment summaries sorted by the metric
        """
        logger.info(f"Comparing {len(experiment_ids)} experiments on metric: {metric_name}")
        
        comparisons = []
        for exp_id in experiment_ids:
            if exp_id in self.experiments:
                exp = self.experiments[exp_id]
                comparisons.append({
                    'experiment_id': exp.experiment_id,
                    'experiment_name': exp.experiment_name,
                    'model_type': exp.model_type,
                    'metric_value': exp.metrics.get(metric_name, 0),
                    'parameters': exp.parameters,
                    'status': exp.status.value
                })
        
        # Sort by metric value (descending)
        comparisons.sort(key=lambda x: x['metric_value'], reverse=True)
        
        logger.info(f"Comparison completed for {len(comparisons)} experiments")
        return comparisons

    def find_best_experiment(self, 
                           model_type: Optional[str] = None,
                           tag: Optional[str] = None,
                           metric_name: str = 'accuracy') -> Optional[ExperimentResult]:
        """Find the best experiment based on a specific metric.
        
        Args:
            model_type: Optional model type to filter by
            tag: Optional tag to filter by
            metric_name: Name of the metric to optimize
            
        Returns:
            Best ExperimentResult object or None if not found
        """
        logger.info(f"Finding best experiment for metric: {metric_name}")
        
        candidates = list(self.experiments.values())
        
        # Apply filters
        if model_type:
            candidates = [exp for exp in candidates if exp.model_type == model_type]
        if tag:
            candidates = [exp for exp in candidates if tag in exp.tags]
        
        if not candidates:
            logger.warning("No experiments found matching the criteria")
            return None
        
        # Find best experiment based on metric
        best_exp = max(candidates, key=lambda x: x.metrics.get(metric_name, float('-inf')))
        
        logger.info(f"Best experiment found: {best_exp.experiment_id} with {metric_name} = {best_exp.metrics.get(metric_name, 0)}")
        return best_exp

    def export_experiment_data(self, 
                             filepath: str,
                             experiment_ids: Optional[List[str]] = None) -> bool:
        """Export experiment data to a file.
        
        Args:
            filepath: Path to export the data to
            experiment_ids: Optional list of specific experiment IDs to export
            
        Returns:
            True if successful, False otherwise
        """
        logger.info(f"Exporting experiment data to {filepath}")
        
        # Filter experiments if specific IDs provided
        if experiment_ids:
            experiments_to_export = {exp_id: self.experiments[exp_id] 
                                   for exp_id in experiment_ids if exp_id in self.experiments}
        else:
            experiments_to_export = self.experiments
        
        # Convert ExperimentResult objects to dictionaries
        export_data = {}
        for exp_id, exp_result in experiments_to_export.items():
            exp_dict = asdict(exp_result)
            # Convert datetime objects to ISO format strings
            exp_dict['start_time'] = exp_result.start_time.isoformat()
            exp_dict['end_time'] = exp_result.end_time.isoformat()
            exp_dict['status'] = exp_result.status.value
            export_data[exp_id] = exp_dict
        
        try:
            with open(filepath, 'w') as f:
                json.dump(export_data, f, indent=2, default=str)
            
            logger.info(f"Experiment data exported to {filepath}")
            return True
        except Exception as e:
            logger.error(f"Error exporting experiment data: {str(e)}")
            return False

    def import_experiment_data(self, filepath: str) -> bool:
        """Import experiment data from a file.
        
        Args:
            filepath: Path to import the data from
            
        Returns:
            True if successful, False otherwise
        """
        logger.info(f"Importing experiment data from {filepath}")
        
        try:
            with open(filepath, 'r') as f:
                import_data = json.load(f)
            
            # Convert dictionaries back to ExperimentResult objects
            for exp_id, exp_dict in import_data.items():
                # Convert status string back to enum
                exp_dict['status'] = ExperimentStatus(exp_dict['status'])
                # Convert datetime strings back to datetime objects
                exp_dict['start_time'] = datetime.fromisoformat(exp_dict['start_time'])
                exp_dict['end_time'] = datetime.fromisoformat(exp_dict['end_time'])
                
                # Create ExperimentResult object and add to experiments
                experiment_result = ExperimentResult(**exp_dict)
                self.experiments[exp_id] = experiment_result
            
            logger.info(f"Experiment data imported from {filepath}")
            return True
        except Exception as e:
            logger.error(f"Error importing experiment data: {str(e)}")
            return False

    def delete_experiment(self, experiment_id: str) -> bool:
        """Delete an experiment and its artifacts.
        
        Args:
            experiment_id: ID of the experiment to delete
            
        Returns:
            True if successful, False otherwise
        """
        if experiment_id not in self.experiments:
            logger.error(f"Experiment {experiment_id} not found")
            return False
        
        logger.info(f"Deleting experiment {experiment_id}")
        
        # Remove experiment from memory
        del self.experiments[experiment_id]
        
        # Remove experiment artifacts directory
        import shutil
        experiment_dir = os.path.join(self.storage_path, experiment_id)
        if os.path.exists(experiment_dir):
            shutil.rmtree(experiment_dir)
        
        logger.info(f"Experiment {experiment_id} deleted successfully")
        return True

    def _generate_experiment_id(self, experiment_name: str) -> str:
        """Generate a unique experiment ID.
        
        Args:
            experiment_name: Name of the experiment
            
        Returns:
            Unique experiment ID
        """
        timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
        name_hash = hashlib.md5(experiment_name.encode()).hexdigest()[:8]
        return f"exp_{timestamp}_{name_hash}"

    def _save_experiment_result(self, experiment_id: str):
        """Save experiment result to file.
        
        Args:
            experiment_id: ID of the experiment to save
        """
        if experiment_id not in self.experiments:
            logger.error(f"Experiment {experiment_id} not found")
            return
        
        exp_result = self.experiments[experiment_id]
        
        # Create result dictionary
        result_dict = asdict(exp_result)
        # Convert datetime objects to ISO format strings
        result_dict['start_time'] = exp_result.start_time.isoformat()
        result_dict['end_time'] = exp_result.end_time.isoformat()
        result_dict['status'] = exp_result.status.value
        
        # Save to file
        result_file = os.path.join(exp_result.artifacts_path, "experiment_result.json")
        with open(result_file, 'w') as f:
            json.dump(result_dict, f, indent=2, default=str)

    def get_statistics(self) -> Dict[str, Any]:
        """Get statistics about tracked experiments.
        
        Returns:
            Dictionary with experiment statistics
        """
        stats = {
            'total_experiments': len(self.experiments),
            'status_breakdown': {},
            'model_type_breakdown': {},
            'tag_breakdown': {},
            'average_duration': 0.0,
            'best_metrics': {},
            'timestamp': datetime.now().isoformat()
        }
        
        if not self.experiments:
            return stats
        
        # Calculate status breakdown
        for exp in self.experiments.values():
            status = exp.status.value
            stats['status_breakdown'][status] = stats['status_breakdown'].get(status, 0) + 1
            
            model_type = exp.model_type
            stats['model_type_breakdown'][model_type] = stats['model_type_breakdown'].get(model_type, 0) + 1
            
            for tag in exp.tags:
                stats['tag_breakdown'][tag] = stats['tag_breakdown'].get(tag, 0) + 1
        
        # Calculate average duration
        durations = [exp.training_duration for exp in self.experiments.values()]
        stats['average_duration'] = sum(durations) / len(durations) if durations else 0.0
        
        # Find best metrics across all experiments
        all_metrics = {}
        for exp in self.experiments.values():
            for metric, value in exp.metrics.items():
                if metric not in all_metrics or value > all_metrics[metric]['value']:
                    all_metrics[metric] = {
                        'value': value,
                        'experiment_id': exp.experiment_id,
                        'experiment_name': exp.experiment_name
                    }
        
        stats['best_metrics'] = all_metrics
        
        return stats

    def reset(self):
        """Reset the tracker to its initial state."""
        self.experiments = {}
        self.current_experiment = None
        
        logger.info("ExperimentTracker reset to initial state")