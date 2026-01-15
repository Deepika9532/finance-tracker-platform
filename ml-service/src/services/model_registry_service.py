import json
import logging
import os
import hashlib
from typing import Dict, Any, List, Optional, Union
from datetime import datetime
from dataclasses import dataclass, asdict
from enum import Enum

logger = logging.getLogger(__name__)


class ModelStatus(Enum):
    """Enum for model statuses."""
    DRAFT = "draft"
    TRAINING = "training"
    VALIDATED = "validated"
    DEPLOYED = "deployed"
    ARCHIVED = "archived"


@dataclass
class ModelMetadata:
    """Data class to store model metadata."""
    model_id: str
    model_name: str
    model_type: str
    version: str
    status: ModelStatus
    created_at: datetime
    last_updated: datetime
    training_data_hash: str
    model_size_bytes: int
    performance_metrics: Dict[str, float]
    hyperparameters: Dict[str, Any]
    dependencies: List[str]
    description: str = ""
    owner: str = ""
    tags: List[str] = None
    
    def __post_init__(self):
        if self.tags is None:
            self.tags = []


class ModelRegistryService:
    """Service class to handle model registration and management."""

    def __init__(self, registry_path: str = "./model_registry.json"):
        """Initialize the model registry service.
        
        Args:
            registry_path: Path to the model registry file
        """
        self.registry_path = registry_path
        self.models: Dict[str, ModelMetadata] = {}
        self.load_registry()
        
        logger.info(f"ModelRegistryService initialized with registry at {registry_path}")

    def register_model(self, 
                      model_name: str,
                      model_type: str,
                      version: str,
                      model_path: str,
                      training_data: List[Dict[str, Any]],
                      performance_metrics: Dict[str, float],
                      hyperparameters: Dict[str, Any],
                      description: str = "",
                      owner: str = "",
                      tags: List[str] = None) -> str:
        """Register a new model in the registry.
        
        Args:
            model_name: Name of the model
            model_type: Type of the model (e.g., 'spending_predictor', 'category_classifier')
            version: Version string (e.g., '1.0.0')
            model_path: File path to the saved model
            training_data: Training data used for the model
            performance_metrics: Dictionary of performance metrics
            hyperparameters: Dictionary of model hyperparameters
            description: Optional description of the model
            owner: Owner of the model
            tags: Optional list of tags for the model
            
        Returns:
            Model ID of the registered model
        """
        logger.info(f"Registering model: {model_name} (version {version})")
        
        try:
            # Generate model ID
            model_id = self._generate_model_id(model_name, version)
            
            # Calculate training data hash
            training_data_str = json.dumps(training_data, sort_keys=True, default=str)
            training_data_hash = hashlib.sha256(training_data_str.encode()).hexdigest()
            
            # Get model size
            model_size = os.path.getsize(model_path) if os.path.exists(model_path) else 0
            
            # Create model metadata
            model_metadata = ModelMetadata(
                model_id=model_id,
                model_name=model_name,
                model_type=model_type,
                version=version,
                status=ModelStatus.DRAFT,
                created_at=datetime.now(),
                last_updated=datetime.now(),
                training_data_hash=training_data_hash,
                model_size_bytes=model_size,
                performance_metrics=performance_metrics,
                hyperparameters=hyperparameters,
                dependencies=self._get_model_dependencies(model_type),
                description=description,
                owner=owner,
                tags=tags or []
            )
            
            # Add to registry
            self.models[model_id] = model_metadata
            
            # Save registry
            self.save_registry()
            
            logger.info(f"Model {model_name} (ID: {model_id}) registered successfully")
            return model_id
            
        except Exception as e:
            logger.error(f"Error registering model: {str(e)}")
            raise

    def update_model_status(self, model_id: str, status: ModelStatus) -> bool:
        """Update the status of a registered model.
        
        Args:
            model_id: ID of the model to update
            status: New status for the model
            
        Returns:
            True if update was successful, False otherwise
        """
        logger.info(f"Updating status of model {model_id} to {status.value}")
        
        if model_id not in self.models:
            logger.error(f"Model {model_id} not found in registry")
            return False
        
        try:
            self.models[model_id].status = status
            self.models[model_id].last_updated = datetime.now()
            
            # Save registry
            self.save_registry()
            
            logger.info(f"Status of model {model_id} updated to {status.value}")
            return True
            
        except Exception as e:
            logger.error(f"Error updating model status: {str(e)}")
            return False

    def get_model(self, model_id: str) -> Optional[ModelMetadata]:
        """Get model metadata by ID.
        
        Args:
            model_id: ID of the model to retrieve
            
        Returns:
            ModelMetadata object or None if not found
        """
        return self.models.get(model_id)

    def get_model_by_name_and_version(self, model_name: str, version: str) -> Optional[ModelMetadata]:
        """Get model metadata by name and version.
        
        Args:
            model_name: Name of the model
            version: Version of the model
            
        Returns:
            ModelMetadata object or None if not found
        """
        model_id = self._generate_model_id(model_name, version)
        return self.models.get(model_id)

    def get_latest_model(self, model_name: str) -> Optional[ModelMetadata]:
        """Get the latest version of a model by name.
        
        Args:
            model_name: Name of the model
            
        Returns:
            ModelMetadata object of the latest version or None if not found
        """
        latest_version = None
        latest_model = None
        
        for model in self.models.values():
            if model.model_name == model_name:
                if latest_version is None or self._compare_versions(model.version, latest_version) > 0:
                    latest_version = model.version
                    latest_model = model
        
        return latest_model

    def search_models(self, 
                     model_type: Optional[str] = None,
                     status: Optional[ModelStatus] = None,
                     tags: Optional[List[str]] = None,
                     owner: Optional[str] = None) -> List[ModelMetadata]:
        """Search for models based on criteria.
        
        Args:
            model_type: Type of model to search for
            status: Status of models to search for
            tags: Tags that models should have
            owner: Owner of models to search for
            
        Returns:
            List of matching ModelMetadata objects
        """
        logger.info(f"Searching for models with criteria: type={model_type}, status={status}, tags={tags}, owner={owner}")
        
        results = []
        
        for model in self.models.values():
            match = True
            
            if model_type and model.model_type != model_type:
                match = False
            if status and model.status != status:
                match = False
            if owner and model.owner != owner:
                match = False
            if tags:
                for tag in tags:
                    if tag not in model.tags:
                        match = False
                        break
            
            if match:
                results.append(model)
        
        logger.info(f"Found {len(results)} matching models")
        return results

    def delete_model(self, model_id: str) -> bool:
        """Delete a model from the registry.
        
        Args:
            model_id: ID of the model to delete
            
        Returns:
            True if deletion was successful, False otherwise
        """
        logger.info(f"Deleting model {model_id} from registry")
        
        if model_id not in self.models:
            logger.error(f"Model {model_id} not found in registry")
            return False
        
        try:
            del self.models[model_id]
            
            # Save registry
            self.save_registry()
            
            logger.info(f"Model {model_id} deleted successfully")
            return True
            
        except Exception as e:
            logger.error(f"Error deleting model: {str(e)}")
            return False

    def archive_model(self, model_id: str) -> bool:
        """Archive a model by setting its status to archived.
        
        Args:
            model_id: ID of the model to archive
            
        Returns:
            True if archiving was successful, False otherwise
        """
        logger.info(f"Archiving model {model_id}")
        
        if model_id not in self.models:
            logger.error(f"Model {model_id} not found in registry")
            return False
        
        try:
            self.models[model_id].status = ModelStatus.ARCHIVED
            self.models[model_id].last_updated = datetime.now()
            
            # Save registry
            self.save_registry()
            
            logger.info(f"Model {model_id} archived successfully")
            return True
            
        except Exception as e:
            logger.error(f"Error archiving model: {str(e)}")
            return False

    def promote_model(self, model_id: str, target_status: ModelStatus) -> bool:
        """Promote a model to a higher status level.
        
        Args:
            model_id: ID of the model to promote
            target_status: Target status to promote to
            
        Returns:
            True if promotion was successful, False otherwise
        """
        logger.info(f"Promoting model {model_id} to {target_status.value}")
        
        if model_id not in self.models:
            logger.error(f"Model {model_id} not found in registry")
            return False
        
        current_status = self.models[model_id].status
        
        # Validate status transition
        if not self._is_valid_status_transition(current_status, target_status):
            logger.error(f"Invalid status transition from {current_status.value} to {target_status.value}")
            return False
        
        try:
            self.models[model_id].status = target_status
            self.models[model_id].last_updated = datetime.now()
            
            # Save registry
            self.save_registry()
            
            logger.info(f"Model {model_id} promoted to {target_status.value}")
            return True
            
        except Exception as e:
            logger.error(f"Error promoting model: {str(e)}")
            return False

    def get_model_performance_history(self, model_name: str) -> List[Dict[str, Any]]:
        """Get performance history for all versions of a model.
        
        Args:
            model_name: Name of the model
            
        Returns:
            List of performance metrics for each version
        """
        logger.info(f"Getting performance history for model {model_name}")
        
        history = []
        
        for model in self.models.values():
            if model.model_name == model_name:
                history.append({
                    'model_id': model.model_id,
                    'version': model.version,
                    'status': model.status.value,
                    'created_at': model.created_at.isoformat(),
                    'performance_metrics': model.performance_metrics,
                    'hyperparameters': model.hyperparameters
                })
        
        # Sort by version
        history.sort(key=lambda x: self._parse_version(x['version']))
        
        logger.info(f"Retrieved performance history for {len(history)} versions of {model_name}")
        return history

    def validate_model_compatibility(self, model_id: str, required_features: List[str]) -> Dict[str, Any]:
        """Validate if a model is compatible with required features.
        
        Args:
            model_id: ID of the model to validate
            required_features: List of required feature names
            
        Returns:
            Dictionary with validation results
        """
        logger.info(f"Validating model {model_id} compatibility with {len(required_features)} features")
        
        model = self.get_model(model_id)
        if not model:
            return {"valid": False, "reason": f"Model {model_id} not found"}
        
        # This is a simplified validation - in practice, you'd have more sophisticated checks
        # based on the model's expected inputs
        validation_result = {
            "model_id": model_id,
            "model_name": model.model_name,
            "version": model.version,
            "valid": True,
            "missing_features": [],
            "extra_features": [],
            "validation_timestamp": datetime.now().isoformat()
        }
        
        # For now, we'll assume all models are compatible
        # In a real implementation, you'd check the model's expected features
        # against the required features
        
        logger.info(f"Model {model_id} validation completed: {validation_result['valid']}")
        return validation_result

    def load_registry(self):
        """Load the model registry from file."""
        logger.info(f"Loading model registry from {self.registry_path}")
        
        try:
            if os.path.exists(self.registry_path):
                with open(self.registry_path, 'r') as f:
                    registry_data = json.load(f)
                
                for model_id, model_data in registry_data.items():
                    # Convert dict back to ModelMetadata object
                    model_data['status'] = ModelStatus(model_data['status'])
                    model_data['created_at'] = datetime.fromisoformat(model_data['created_at'])
                    model_data['last_updated'] = datetime.fromisoformat(model_data['last_updated'])
                    model_data['tags'] = model_data.get('tags', [])
                    
                    self.models[model_id] = ModelMetadata(**model_data)
            
            logger.info(f"Model registry loaded with {len(self.models)} models")
            
        except FileNotFoundError:
            logger.info("Model registry file not found, starting with empty registry")
            self.models = {}
        except Exception as e:
            logger.error(f"Error loading model registry: {str(e)}")
            self.models = {}

    def save_registry(self):
        """Save the model registry to file."""
        logger.info(f"Saving model registry to {self.registry_path}")
        
        try:
            # Convert ModelMetadata objects to dictionaries
            registry_data = {}
            for model_id, model_metadata in self.models.items():
                model_dict = asdict(model_metadata)
                model_dict['status'] = model_metadata.status.value
                model_dict['created_at'] = model_metadata.created_at.isoformat()
                model_dict['last_updated'] = model_metadata.last_updated.isoformat()
                registry_data[model_id] = model_dict
            
            with open(self.registry_path, 'w') as f:
                json.dump(registry_data, f, indent=2)
            
            logger.info("Model registry saved successfully")
            
        except Exception as e:
            logger.error(f"Error saving model registry: {str(e)}")
            raise

    def _generate_model_id(self, model_name: str, version: str) -> str:
        """Generate a unique model ID based on name and version."""
        return f"{model_name}_{version}_{hashlib.md5((model_name + version).encode()).hexdigest()[:8]}"

    def _get_model_dependencies(self, model_type: str) -> List[str]:
        """Get dependencies for a specific model type."""
        dependencies_map = {
            'spending_predictor': ['numpy', 'pandas', 'scikit-learn'],
            'category_classifier': ['numpy', 'pandas', 'scikit-learn', 'nltk'],
            'anomaly_detector': ['numpy', 'pandas', 'scikit-learn'],
            'budget_optimizer': ['numpy', 'pandas', 'scikit-learn', 'scipy'],
            'savings_forecaster': ['numpy', 'pandas', 'scikit-learn'],
        }
        return dependencies_map.get(model_type, ['numpy', 'pandas', 'scikit-learn'])

    def _compare_versions(self, v1: str, v2: str) -> int:
        """Compare two version strings.
        
        Returns:
            -1 if v1 < v2, 0 if v1 == v2, 1 if v1 > v2
        """
        v1_parts = self._parse_version(v1)
        v2_parts = self._parse_version(v2)
        
        for i in range(min(len(v1_parts), len(v2_parts))):
            if v1_parts[i] < v2_parts[i]:
                return -1
            elif v1_parts[i] > v2_parts[i]:
                return 1
        
        return 0 if len(v1_parts) == len(v2_parts) else (-1 if len(v1_parts) < len(v2_parts) else 1)

    def _parse_version(self, version: str) -> List[int]:
        """Parse a version string into integer parts."""
        try:
            return [int(part) for part in version.split('.') if part.isdigit()]
        except:
            # If parsing fails, return a default version
            return [0, 0, 0]

    def _is_valid_status_transition(self, current: ModelStatus, target: ModelStatus) -> bool:
        """Check if a status transition is valid."""
        valid_transitions = {
            ModelStatus.DRAFT: [ModelStatus.TRAINING, ModelStatus.ARCHIVED],
            ModelStatus.TRAINING: [ModelStatus.VALIDATED, ModelStatus.ARCHIVED],
            ModelStatus.VALIDATED: [ModelStatus.DEPLOYED, ModelStatus.ARCHIVED],
            ModelStatus.DEPLOYED: [ModelStatus.ARCHIVED],
            ModelStatus.ARCHIVED: []  # No transitions from archived
        }
        
        return target in valid_transitions.get(current, [])