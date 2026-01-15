"""Feedback Service for Finance Tracker Platform.

This service handles all model feedback operations, including collecting,
processing, and applying feedback to improve model performance.
"""

import json
import logging
import hashlib
from typing import Dict, Any, List, Optional
from datetime import datetime
from dataclasses import dataclass, asdict
from enum import Enum

logger = logging.getLogger(__name__)


class FeedbackType(Enum):
    """Enum for feedback types."""
    CORRECT_PREDICTION = "correct_prediction"
    INCORRECT_PREDICTION = "incorrect_prediction"
    CATEGORY_MISCLASSIFICATION = "category_misclassification"
    ANOMALY_FALSE_POSITIVE = "anomaly_false_positive"
    ANOMALY_FALSE_NEGATIVE = "anomaly_false_negative"
    SPENDING_ACCURACY_FEEDBACK = "spending_accuracy_feedback"
    BUDGET_RECOMMENDATION_FEEDBACK = "budget_recommendation_feedback"
    SAVINGS_FORECAST_FEEDBACK = "savings_forecast_feedback"
    GENERAL_FEEDBACK = "general_feedback"


class FeedbackSource(Enum):
    """Enum for feedback sources."""
    USER_INTERFACE = "user_interface"
    AUTOMATED_MONITORING = "automated_monitoring"
    ADMIN_PANEL = "admin_panel"
    API_CALL = "api_call"


@dataclass
class FeedbackRecord:
    """Data class to store feedback records."""
    feedback_id: str
    model_id: str
    feedback_type: FeedbackType
    feedback_source: FeedbackSource
    original_prediction: Any
    actual_outcome: Any
    confidence_score: float
    feedback_data: Dict[str, Any]
    user_id: Optional[str]
    timestamp: datetime
    resolved: bool
    resolution_notes: str = ""
    
    def __post_init__(self):
        if isinstance(self.feedback_type, str):
            self.feedback_type = FeedbackType(self.feedback_type)
        if isinstance(self.feedback_source, str):
            self.feedback_source = FeedbackSource(self.feedback_source)


class FeedbackService:
    """Service class to handle all model feedback operations."""

    def __init__(self, storage_path: str = "./feedback_storage.json"):
        """Initialize the feedback service.
        
        Args:
            storage_path: Path to the feedback storage file
        """
        self.storage_path = storage_path
        self.feedback_records: Dict[str, FeedbackRecord] = {}
        self.load_feedback_storage()
        
        logger.info(f"FeedbackService initialized with storage at {storage_path}")

    def submit_feedback(self, 
                      model_id: str,
                      feedback_type: FeedbackType,
                      original_prediction: Any,
                      actual_outcome: Any,
                      confidence_score: float,
                      feedback_data: Dict[str, Any],
                      user_id: Optional[str] = None,
                      feedback_source: FeedbackSource = FeedbackSource.USER_INTERFACE) -> str:
        """Submit feedback for a model prediction.
        
        Args:
            model_id: ID of the model that made the prediction
            feedback_type: Type of feedback being submitted
            original_prediction: Original prediction made by the model
            actual_outcome: Actual outcome that occurred
            confidence_score: Confidence score of the original prediction
            feedback_data: Additional feedback data
            user_id: Optional ID of the user submitting feedback
            feedback_source: Source of the feedback
            
        Returns:
            Feedback ID of the submitted feedback
        """
        logger.info(f"Submitting feedback for model {model_id}, type: {feedback_type.value}")
        
        try:
            # Generate feedback ID
            feedback_id = self._generate_feedback_id(model_id, feedback_type, user_id or "anonymous")
            
            # Create feedback record
            feedback_record = FeedbackRecord(
                feedback_id=feedback_id,
                model_id=model_id,
                feedback_type=feedback_type,
                feedback_source=feedback_source,
                original_prediction=original_prediction,
                actual_outcome=actual_outcome,
                confidence_score=confidence_score,
                feedback_data=feedback_data,
                user_id=user_id,
                timestamp=datetime.now(),
                resolved=False
            )
            
            # Add to storage
            self.feedback_records[feedback_id] = feedback_record
            
            # Save feedback storage
            self.save_feedback_storage()
            
            logger.info(f"Feedback {feedback_id} submitted successfully")
            return feedback_id
            
        except Exception as e:
            logger.error(f"Error submitting feedback: {str(e)}")
            raise

    def get_feedback(self, feedback_id: str) -> Optional[FeedbackRecord]:
        """Get feedback record by ID.
        
        Args:
            feedback_id: ID of the feedback to retrieve
            
        Returns:
            FeedbackRecord object or None if not found
        """
        return self.feedback_records.get(feedback_id)

    def get_feedback_for_model(self, model_id: str) -> List[FeedbackRecord]:
        """Get all feedback for a specific model.
        
        Args:
            model_id: ID of the model
            
        Returns:
            List of FeedbackRecord objects for the model
        """
        logger.info(f"Getting feedback for model {model_id}")
        
        results = []
        for feedback_record in self.feedback_records.values():
            if feedback_record.model_id == model_id:
                results.append(feedback_record)
        
        logger.info(f"Found {len(results)} feedback records for model {model_id}")
        return results

    def get_unresolved_feedback(self) -> List[FeedbackRecord]:
        """Get all unresolved feedback records.
        
        Returns:
            List of unresolved FeedbackRecord objects
        """
        logger.info("Getting unresolved feedback")
        
        results = []
        for feedback_record in self.feedback_records.values():
            if not feedback_record.resolved:
                results.append(feedback_record)
        
        logger.info(f"Found {len(results)} unresolved feedback records")
        return results

    def mark_feedback_resolved(self, feedback_id: str, resolution_notes: str = "") -> bool:
        """Mark a feedback record as resolved.
        
        Args:
            feedback_id: ID of the feedback to mark as resolved
            resolution_notes: Optional notes about how the feedback was resolved
            
        Returns:
            True if marking as resolved was successful, False otherwise
        """
        logger.info(f"Marking feedback {feedback_id} as resolved")
        
        if feedback_id not in self.feedback_records:
            logger.error(f"Feedback {feedback_id} not found")
            return False
        
        try:
            self.feedback_records[feedback_id].resolved = True
            self.feedback_records[feedback_id].resolution_notes = resolution_notes
            
            # Save feedback storage
            self.save_feedback_storage()
            
            logger.info(f"Feedback {feedback_id} marked as resolved")
            return True
            
        except Exception as e:
            logger.error(f"Error marking feedback as resolved: {str(e)}")
            return False

    def batch_submit_feedback(self, feedback_list: List[Dict[str, Any]]) -> List[str]:
        """Submit multiple feedback records at once.
        
        Args:
            feedback_list: List of feedback dictionaries
            
        Returns:
            List of feedback IDs for the submitted feedback
        """
        logger.info(f"Batch submitting {len(feedback_list)} feedback records")
        
        feedback_ids = []
        
        for feedback_data in feedback_list:
            feedback_id = self.submit_feedback(
                model_id=feedback_data['model_id'],
                feedback_type=FeedbackType(feedback_data['feedback_type']),
                original_prediction=feedback_data.get('original_prediction'),
                actual_outcome=feedback_data.get('actual_outcome'),
                confidence_score=feedback_data.get('confidence_score', 0.0),
                feedback_data=feedback_data.get('feedback_data', {}),
                user_id=feedback_data.get('user_id'),
                feedback_source=FeedbackSource(feedback_data.get('feedback_source', 'user_interface'))
            )
            feedback_ids.append(feedback_id)
        
        logger.info(f"Batch submission completed, {len(feedback_ids)} feedback records submitted")
        return feedback_ids

    def get_feedback_statistics(self) -> Dict[str, Any]:
        """Get statistics about collected feedback.
        
        Returns:
            Dictionary with feedback statistics
        """
        logger.info("Getting feedback statistics")
        
        stats = {
            "total_feedback": len(self.feedback_records),
            "unresolved_feedback": 0,
            "feedback_by_type": {},
            "feedback_by_source": {},
            "feedback_by_model": {},
            "accuracy_by_model": {},
            "timestamp": datetime.now().isoformat()
        }
        
        for feedback_record in self.feedback_records.values():
            # Count unresolved feedback
            if not feedback_record.resolved:
                stats["unresolved_feedback"] += 1
            
            # Count by type
            feedback_type = feedback_record.feedback_type.value
            stats["feedback_by_type"][feedback_type] = stats["feedback_by_type"].get(feedback_type, 0) + 1
            
            # Count by source
            feedback_source = feedback_record.feedback_source.value
            stats["feedback_by_source"][feedback_source] = stats["feedback_by_source"].get(feedback_source, 0) + 1
            
            # Count by model
            model_id = feedback_record.model_id
            stats["feedback_by_model"][model_id] = stats["feedback_by_model"].get(model_id, 0) + 1
            
            # Calculate accuracy by model (for prediction-related feedback)
            if feedback_record.feedback_type in [
                FeedbackType.CORRECT_PREDICTION, 
                FeedbackType.INCORRECT_PREDICTION,
                FeedbackType.CATEGORY_MISCLASSIFICATION
            ]:
                if model_id not in stats["accuracy_by_model"]:
                    stats["accuracy_by_model"][model_id] = {"correct": 0, "total": 0}
                
                stats["accuracy_by_model"][model_id]["total"] += 1
                if feedback_record.feedback_type in [
                    FeedbackType.CORRECT_PREDICTION,
                    FeedbackType.CATEGORY_CORRECT_CLASSIFICATION
                ]:
                    stats["accuracy_by_model"][model_id]["correct"] += 1
        
        # Calculate accuracy percentages
        for model_id, counts in stats["accuracy_by_model"].items():
            if counts["total"] > 0:
                accuracy = counts["correct"] / counts["total"]
                stats["accuracy_by_model"][model_id]["accuracy_percentage"] = accuracy
        
        logger.info(f"Feedback statistics generated: {stats['total_feedback']} total feedback records")
        return stats

    def get_feedback_for_retraining(self, model_id: str, 
                                  feedback_types: Optional[List[FeedbackType]] = None) -> List[Dict[str, Any]]:
        """Get feedback suitable for retraining a specific model.
        
        Args:
            model_id: ID of the model to get feedback for
            feedback_types: Optional list of feedback types to include
            
        Returns:
            List of feedback records suitable for retraining
        """
        logger.info(f"Getting feedback for retraining model {model_id}")
        
        retraining_data = []
        
        for feedback_record in self.feedback_records.values():
            if feedback_record.model_id == model_id:
                # Filter by feedback type if specified
                if feedback_types and feedback_record.feedback_type not in feedback_types:
                    continue
                
                # Only include feedback that can be used for retraining
                if feedback_record.actual_outcome is not None:
                    retraining_item = {
                        "original_prediction": feedback_record.original_prediction,
                        "actual_outcome": feedback_record.actual_outcome,
                        "feedback_data": feedback_record.feedback_data,
                        "confidence_score": feedback_record.confidence_score,
                        "timestamp": feedback_record.timestamp.isoformat()
                    }
                    retraining_data.append(retraining_item)
        
        logger.info(f"Found {len(retraining_data)} feedback records for retraining model {model_id}")
        return retraining_data

    def export_feedback_data(self, filepath: str, 
                          feedback_types: Optional[List[FeedbackType]] = None) -> bool:
        """Export feedback data to a file.
        
        Args:
            filepath: Path to export the feedback data to
            feedback_types: Optional list of feedback types to include in export
            
        Returns:
            True if export was successful, False otherwise
        """
        logger.info(f"Exporting feedback data to {filepath}")
        
        try:
            export_data = []
            
            for feedback_record in self.feedback_records.values():
                # Filter by feedback type if specified
                if feedback_types and feedback_record.feedback_type not in feedback_types:
                    continue
                
                # Convert feedback record to dictionary
                record_dict = asdict(feedback_record)
                record_dict['feedback_type'] = feedback_record.feedback_type.value
                record_dict['feedback_source'] = feedback_record.feedback_source.value
                record_dict['timestamp'] = feedback_record.timestamp.isoformat()
                
                export_data.append(record_dict)
            
            with open(filepath, 'w') as f:
                json.dump(export_data, f, indent=2, default=str)
            
            logger.info(f"Feedback data exported to {filepath} with {len(export_data)} records")
            return True
            
        except Exception as e:
            logger.error(f"Error exporting feedback data: {str(e)}")
            return False

    def import_feedback_data(self, filepath: str) -> bool:
        """Import feedback data from a file.
        
        Args:
            filepath: Path to import the feedback data from
            
        Returns:
            True if import was successful, False otherwise
        """
        logger.info(f"Importing feedback data from {filepath}")
        
        try:
            with open(filepath, 'r') as f:
                import_data = json.load(f)
            
            imported_count = 0
            for record_data in import_data:
                try:
                    # Convert dict back to FeedbackRecord object
                    record_data['feedback_type'] = FeedbackType(record_data['feedback_type'])
                    record_data['feedback_source'] = FeedbackSource(record_data['feedback_source'])
                    record_data['timestamp'] = datetime.fromisoformat(record_data['timestamp'])
                    
                    feedback_record = FeedbackRecord(**record_data)
                    
                    # Add to storage
                    self.feedback_records[feedback_record.feedback_id] = feedback_record
                    imported_count += 1
                except Exception as e:
                    logger.warning(f"Error importing feedback record: {str(e)}")
                    continue
            
            # Save feedback storage
            self.save_feedback_storage()
            
            logger.info(f"Feedback data imported from {filepath}, {imported_count} records added")
            return True
            
        except Exception as e:
            logger.error(f"Error importing feedback data: {str(e)}")
            return False

    def analyze_feedback_impact(self, model_id: str) -> Dict[str, Any]:
        """Analyze the impact of feedback on model performance.
        
        Args:
            model_id: ID of the model to analyze
            
        Returns:
            Dictionary with feedback impact analysis
        """
        logger.info(f"Analyzing feedback impact for model {model_id}")
        
        feedback_records = self.get_feedback_for_model(model_id)
        
        analysis = {
            "model_id": model_id,
            "total_feedback": len(feedback_records),
            "positive_feedback": 0,
            "negative_feedback": 0,
            "feedback_by_type": {},
            "confidence_correlation": None,
            "time_series_analysis": {},
            "recommendations": []
        }
        
        confidence_scores = []
        accuracy_indicators = []
        
        for feedback_record in feedback_records:
            # Count positive/negative feedback
            if feedback_record.feedback_type in [
                FeedbackType.CORRECT_PREDICTION,
                FeedbackType.GENERAL_FEEDBACK
            ]:
                analysis["positive_feedback"] += 1
            else:
                analysis["negative_feedback"] += 1
            
            # Count by type
            feedback_type = feedback_record.feedback_type.value
            analysis["feedback_by_type"][feedback_type] = analysis["feedback_by_type"].get(feedback_type, 0) + 1
            
            # Collect confidence scores for correlation analysis
            if feedback_record.confidence_score is not None:
                confidence_scores.append(feedback_record.confidence_score)
                
                # Map feedback type to accuracy indicator
                is_correct = feedback_record.feedback_type in [
                    FeedbackType.CORRECT_PREDICTION,
                    FeedbackType.CATEGORY_CORRECT_CLASSIFICATION
                ]
                accuracy_indicators.append(1 if is_correct else 0)
        
        # Calculate confidence-accuracy correlation if we have enough data
        if len(confidence_scores) > 1 and len(accuracy_indicators) == len(confidence_scores):
            try:
                import numpy as np
                corr_matrix = np.corrcoef(confidence_scores, accuracy_indicators)
                analysis["confidence_correlation"] = float(corr_matrix[0, 1])
            except ImportError:
                logger.warning("NumPy not available, skipping correlation analysis")
        
        # Generate recommendations based on analysis
        if analysis["negative_feedback"] > analysis["positive_feedback"]:
            analysis["recommendations"].append("Model performance may need improvement based on feedback ratio")
        
        if analysis["confidence_correlation"] is not None and analysis["confidence_correlation"] < 0.3:
            analysis["recommendations"].append("Confidence scores may not accurately reflect prediction quality")
        
        if analysis["feedback_by_type"].get(FeedbackType.CATEGORY_MISCLASSIFICATION.value, 0) > 0:
            analysis["recommendations"].append("Consider retraining category classifier with misclassification examples")
        
        logger.info(f"Feedback impact analysis completed for model {model_id}")
        return analysis

    def load_feedback_storage(self):
        """Load the feedback storage from file."""
        logger.info(f"Loading feedback storage from {self.storage_path}")
        
        try:
            if os.path.exists(self.storage_path):
                with open(self.storage_path, 'r') as f:
                    storage_data = json.load(f)
                
                for feedback_id, feedback_data in storage_data.items():
                    # Convert dict back to FeedbackRecord object
                    feedback_data['feedback_type'] = FeedbackType(feedback_data['feedback_type'])
                    feedback_data['feedback_source'] = FeedbackSource(feedback_data['feedback_source'])
                    feedback_data['timestamp'] = datetime.fromisoformat(feedback_data['timestamp'])
                    
                    self.feedback_records[feedback_id] = FeedbackRecord(**feedback_data)
            
            logger.info(f"Feedback storage loaded with {len(self.feedback_records)} records")
            
        except FileNotFoundError:
            logger.info("Feedback storage file not found, starting with empty storage")
            self.feedback_records = {}
        except Exception as e:
            logger.error(f"Error loading feedback storage: {str(e)}")
            self.feedback_records = {}

    def save_feedback_storage(self):
        """Save the feedback storage to file."""
        logger.info(f"Saving feedback storage to {self.storage_path}")
        
        try:
            # Convert FeedbackRecord objects to dictionaries
            storage_data = {}
            for feedback_id, feedback_record in self.feedback_records.items():
                record_dict = asdict(feedback_record)
                record_dict['feedback_type'] = feedback_record.feedback_type.value
                record_dict['feedback_source'] = feedback_record.feedback_source.value
                record_dict['timestamp'] = feedback_record.timestamp.isoformat()
                storage_data[feedback_id] = record_dict
            
            with open(self.storage_path, 'w') as f:
                json.dump(storage_data, f, indent=2)
            
            logger.info("Feedback storage saved successfully")
            
        except Exception as e:
            logger.error(f"Error saving feedback storage: {str(e)}")
            raise

    def _generate_feedback_id(self, model_id: str, feedback_type: FeedbackType, user_id: str) -> str:
        """Generate a unique feedback ID."""
        timestamp_str = datetime.now().isoformat()
        unique_str = f"{model_id}_{feedback_type.value}_{user_id}_{timestamp_str}"
        return hashlib.md5(unique_str.encode()).hexdigest()

    def _validate_feedback_data(self, feedback_data: Dict[str, Any]) -> bool:
        """Validate feedback data structure."""
        # This is a basic validation - in practice, you'd have more specific validation
        # depending on the feedback type
        required_keys = ['transaction_id', 'user_context']  # Example keys
        
        # Not all feedback necessarily needs these keys, so we'll just return True
        # for now. More specific validation would depend on feedback type
        return True