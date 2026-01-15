#!/usr/bin/env python3
"""
Deployment script for Finance Tracker Platform ML models.

This script deploys trained ML models to production environments.
"""

import argparse
import os
import sys
import logging
import subprocess
import shutil
from datetime import datetime
from typing import Optional, Dict, Any
import json
import tempfile
from pathlib import Path

# Add the src directory to the path so we can import our modules
sys.path.insert(0, os.path.join(os.path.dirname(__file__), '..', 'src'))

from utils.logger import get_logger


def setup_logging(log_file: Optional[str] = None) -> logging.Logger:
    """Setup logging for the deployment process."""
    logger = get_logger("deploy_model", log_file=log_file)
    return logger


def validate_model(model_path: str) -> bool:
    """Validate that the model file exists and is accessible."""
    logger = get_logger("deploy_model")
    
    if not os.path.exists(model_path):
        logger.error(f"Model file does not exist: {model_path}")
        return False
    
    if not os.access(model_path, os.R_OK):
        logger.error(f"Model file is not readable: {model_path}")
        return False
    
    file_size = os.path.getsize(model_path)
    if file_size == 0:
        logger.error(f"Model file is empty: {model_path}")
        return False
    
    logger.info(f"Model validation passed: {model_path} ({file_size} bytes)")
    return True


def prepare_deployment_package(
    model_path: str,
    model_type: str,
    deployment_dir: str,
    requirements_path: Optional[str] = None,
    additional_files: Optional[list] = None
) -> str:
    """Prepare a deployment package with the model and dependencies."""
    logger = get_logger("deploy_model")
    
    logger.info(f"Preparing deployment package in: {deployment_dir}")
    
    # Create deployment directory
    Path(deployment_dir).mkdir(parents=True, exist_ok=True)
    
    # Copy the model file
    model_filename = os.path.basename(model_path)
    deployed_model_path = os.path.join(deployment_dir, model_filename)
    shutil.copy2(model_path, deployed_model_path)
    logger.info(f"Copied model to: {deployed_model_path}")
    
    # Create model metadata
    metadata = {
        "model_path": model_path,
        "model_type": model_type,
        "deployment_timestamp": datetime.now().isoformat(),
        "original_file_size": os.path.getsize(model_path),
        "deployed_file_size": os.path.getsize(deployed_model_path)
    }
    
    metadata_path = os.path.join(deployment_dir, "model_metadata.json")
    with open(metadata_path, 'w') as f:
        json.dump(metadata, f, indent=2)
    
    logger.info(f"Created model metadata: {metadata_path}")
    
    # Copy requirements file if provided
    if requirements_path and os.path.exists(requirements_path):
        req_filename = os.path.basename(requirements_path)
        deployed_req_path = os.path.join(deployment_dir, req_filename)
        shutil.copy2(requirements_path, deployed_req_path)
        logger.info(f"Copied requirements to: {deployed_req_path}")
    
    # Copy additional files if provided
    if additional_files:
        for file_path in additional_files:
            if os.path.exists(file_path):
                dest_path = os.path.join(deployment_dir, os.path.basename(file_path))
                shutil.copy2(file_path, dest_path)
                logger.info(f"Copied additional file to: {dest_path}")
            else:
                logger.warning(f"Additional file does not exist: {file_path}")
    
    # Create a deployment manifest
    manifest = {
        "deployment_package": deployment_dir,
        "model_file": model_filename,
        "metadata_file": "model_metadata.json",
        "requirements_file": req_filename if requirements_path and os.path.exists(requirements_path) else None,
        "additional_files": [os.path.basename(f) for f in additional_files or [] if os.path.exists(f)],
        "created_at": datetime.now().isoformat(),
        "model_type": model_type
    }
    
    manifest_path = os.path.join(deployment_dir, "deployment_manifest.json")
    with open(manifest_path, 'w') as f:
        json.dump(manifest, f, indent=2)
    
    logger.info(f"Created deployment manifest: {manifest_path}")
    
    return deployment_dir


def deploy_to_local(model_path: str, model_type: str, deployment_target: str) -> bool:
    """Deploy model to local filesystem."""
    logger = get_logger("deploy_model")
    
    logger.info(f"Deploying model to local filesystem: {deployment_target}")
    
    try:
        # Create target directory if it doesn't exist
        Path(deployment_target).mkdir(parents=True, exist_ok=True)
        
        # Copy model to target
        target_model_path = os.path.join(deployment_target, os.path.basename(model_path))
        shutil.copy2(model_path, target_model_path)
        
        # Create/update model registry entry
        registry_path = os.path.join(deployment_target, "model_registry.json")
        registry_entry = {
            "model_path": target_model_path,
            "model_type": model_type,
            "deployment_timestamp": datetime.now().isoformat(),
            "status": "active",
            "version": "1.0.0"  # This could be parameterized
        }
        
        # Load existing registry or create new one
        registry = {}
        if os.path.exists(registry_path):
            with open(registry_path, 'r') as f:
                registry = json.load(f)
        
        # Add or update the model entry
        registry[model_type] = registry_entry
        
        # Save registry
        with open(registry_path, 'w') as f:
            json.dump(registry, f, indent=2)
        
        logger.info(f"Model deployed to local filesystem: {target_model_path}")
        logger.info(f"Registry updated: {registry_path}")
        
        return True
        
    except Exception as e:
        logger.error(f"Local deployment failed: {str(e)}", exc_info=True)
        return False


def deploy_to_container(model_path: str, model_type: str, image_name: str, container_registry: str) -> bool:
    """Deploy model by building a Docker container."""
    logger = get_logger("deploy_model")
    
    logger.info(f"Building Docker image: {image_name}")
    
    try:
        # Create a temporary directory for the Docker build context
        with tempfile.TemporaryDirectory() as temp_dir:
            # Prepare the deployment package in the temp directory
            prepare_deployment_package(
                model_path, 
                model_type, 
                temp_dir,
                requirements_path=os.path.join(os.path.dirname(__file__), "..", "requirements.txt")
            )
            
            # Create Dockerfile
            dockerfile_content = f"""
FROM python:3.9-slim

WORKDIR /app

# Install dependencies
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

# Copy model and application code
COPY . /app

# Expose port for the model service
EXPOSE 8000

# Command to run the model service
CMD ["python", "-m", "uvicorn", "main:app", "--host", "0.0.0.0", "--port", "8000"]
"""
            
            dockerfile_path = os.path.join(temp_dir, "Dockerfile")
            with open(dockerfile_path, 'w') as f:
                f.write(dockerfile_content)
            
            # Build Docker image
            result = subprocess.run([
                "docker", "build", 
                "-t", image_name,
                temp_dir
            ], capture_output=True, text=True)
            
            if result.returncode != 0:
                logger.error(f"Docker build failed: {result.stderr}")
                return False
            
            logger.info(f"Docker image built successfully: {image_name}")
            
            # Tag for registry if provided
            if container_registry:
                tagged_image = f"{container_registry}/{image_name}"
                tag_result = subprocess.run([
                    "docker", "tag", 
                    image_name, 
                    tagged_image
                ], capture_output=True, text=True)
                
                if tag_result.returncode != 0:
                    logger.error(f"Docker tag failed: {tag_result.stderr}")
                    return False
                
                logger.info(f"Docker image tagged for registry: {tagged_image}")
                
                # Push to registry
                push_result = subprocess.run([
                    "docker", "push", 
                    tagged_image
                ], capture_output=True, text=True)
                
                if push_result.returncode != 0:
                    logger.error(f"Docker push failed: {push_result.stderr}")
                    return False
                
                logger.info(f"Docker image pushed to registry: {tagged_image}")
            
            return True
    
    except Exception as e:
        logger.error(f"Container deployment failed: {str(e)}", exc_info=True)
        return False


def deploy_model(
    model_path: str,
    model_type: str,
    deployment_type: str,
    deployment_target: str,
    **kwargs
) -> bool:
    """Deploy model based on deployment type."""
    logger = get_logger("deploy_model")
    
    try:
        logger.info(f"Starting deployment for model: {model_path}")
        logger.info(f"Model type: {model_type}")
        logger.info(f"Deployment type: {deployment_type}")
        logger.info(f"Deployment target: {deployment_target}")
        
        # Validate model
        if not validate_model(model_path):
            logger.error("Model validation failed")
            return False
        
        # Perform deployment based on type
        if deployment_type == "local":
            return deploy_to_local(model_path, model_type, deployment_target)
        
        elif deployment_type == "container":
            image_name = kwargs.get("image_name", f"finance-model-{model_type}:latest")
            container_registry = kwargs.get("container_registry", "")
            return deploy_to_container(model_path, model_type, image_name, container_registry)
        
        else:
            logger.error(f"Unsupported deployment type: {deployment_type}")
            return False
    
    except Exception as e:
        logger.error(f"Deployment failed: {str(e)}", exc_info=True)
        return False


def main():
    parser = argparse.ArgumentParser(description="Deploy ML models for Finance Tracker Platform")
    parser.add_argument("--model-path", type=str, required=True,
                       help="Path to the trained model file")
    parser.add_argument("--model-type", type=str, required=True,
                       choices=["spending_predictor", "category_classifier", "anomaly_detector"],
                       help="Type of model to deploy")
    parser.add_argument("--deployment-type", type=str, required=True,
                       choices=["local", "container"],
                       help="Type of deployment to perform")
    parser.add_argument("--deployment-target", type=str, required=True,
                       help="Target for deployment (directory for local, registry for container)")
    parser.add_argument("--image-name", type=str,
                       help="Name for Docker image (for container deployment)")
    parser.add_argument("--container-registry", type=str,
                       help="Container registry URL (for container deployment)")
    parser.add_argument("--requirements-path", type=str,
                       help="Path to requirements.txt file")
    parser.add_argument("--additional-files", nargs='+',
                       help="Additional files to include in deployment")
    parser.add_argument("--log-file", type=str,
                       help="Path to log file")
    
    args = parser.parse_args()
    
    # Setup logging
    logger = setup_logging(args.log_file)
    
    try:
        # Prepare deployment kwargs
        deploy_kwargs = {}
        if args.image_name:
            deploy_kwargs["image_name"] = args.image_name
        if args.container_registry:
            deploy_kwargs["container_registry"] = args.container_registry
        
        # Run deployment
        success = deploy_model(
            model_path=args.model_path,
            model_type=args.model_type,
            deployment_type=args.deployment_type,
            deployment_target=args.deployment_target,
            **deploy_kwargs
        )
        
        if success:
            print(f"Model deployment completed successfully!")
            print(f"Model: {args.model_path}")
            print(f"Model Type: {args.model_type}")
            print(f"Deployment Type: {args.deployment_type}")
            print(f"Target: {args.deployment_target}")
        else:
            print("Model deployment failed!")
            sys.exit(1)
        
    except KeyboardInterrupt:
        logger.info("Deployment interrupted by user")
        sys.exit(1)
    except Exception as e:
        logger.error(f"Deployment failed: {str(e)}", exc_info=True)
        sys.exit(1)


if __name__ == "__main__":
    main()