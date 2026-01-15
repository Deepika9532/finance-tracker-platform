#!/usr/bin/env python3
"""
Training script for Finance Tracker Platform ML models.

This script trains ML models for the Finance Tracker Platform based on configuration parameters.
"""

import argparse
import json
import os
import sys
import logging
from datetime import datetime
from typing import Dict, Any, Optional

# Add the src directory to the path so we can import our modules
sys.path.insert(0, os.path.join(os.path.dirname(__file__), '..', 'src'))

from services.training_service import TrainingService
from models.model_registry import ModelRegistry
from models.model_factory import ModelFactory
from utils.logger import get_logger


def setup_logging(log_file: Optional[str] = None) -> logging.Logger:
    """Setup logging for the training process."""
    logger = get_logger("train_model", log_file=log_file)
    return logger


def load_config(config_path: str) -> Dict[str, Any]:
    """Load configuration from a JSON file."""
    with open(config_path, 'r') as f:
        config = json.load(f)
    return config


def train_model(
    model_type: str,
    training_data_path: str,
    target_column: str,
    output_path: str,
    hyperparameters: Optional[Dict[str, Any]] = None,
    user_id: str = "default_user",
    validation_split: float = 0.2
) -> str:
    """Train a model with the specified parameters."""
    logger = get_logger("train_model")
    
    try:
        logger.info(f"Starting training for model type: {model_type}")
        logger.info(f"Training data path: {training_data_path}")
        logger.info(f"Target column: {target_column}")
        logger.info(f"Output path: {output_path}")
        logger.info(f"User ID: {user_id}")
        logger.info(f"Validation split: {validation_split}")
        logger.info(f"Hyperparameters: {hyperparameters}")
        
        # Initialize training service
        training_service = TrainingService()
        
        # Load training data
        import pandas as pd
        logger.info("Loading training data...")
        df = pd.read_csv(training_data_path)
        logger.info(f"Loaded {len(df)} rows of training data")
        
        # Prepare features and target
        feature_columns = [col for col in df.columns if col != target_column]
        X = df[feature_columns]
        y = df[target_column]
        
        logger.info(f"Using {len(feature_columns)} features: {feature_columns}")
        
        # Train the model
        logger.info("Starting model training...")
        trained_model = training_service.train_model(
            model_type=model_type,
            training_data=X,
            target_data=y,
            user_id=user_id,
            hyperparameters=hyperparameters or {}
        )
        
        logger.info("Model training completed successfully")
        
        # Save the trained model
        logger.info(f"Saving model to {output_path}...")
        trained_model.save(output_path)
        
        # Register the model
        model_registry = ModelRegistry()
        model_registry.register_model(user_id, model_type, trained_model)
        logger.info(f"Model registered for user {user_id} and type {model_type}")
        
        # Log training completion
        training_completion_msg = (
            f"Training completed successfully!\n"
            f"Model Type: {model_type}\n"
            f"Training Samples: {len(df)}\n"
            f"Features: {len(feature_columns)}\n"
            f"Output Path: {output_path}\n"
            f"Completed at: {datetime.now().isoformat()}"
        )
        logger.info(training_completion_msg)
        
        return output_path
        
    except Exception as e:
        logger.error(f"Training failed: {str(e)}", exc_info=True)
        raise


def main():
    parser = argparse.ArgumentParser(description="Train ML models for Finance Tracker Platform")
    parser.add_argument("--model-type", type=str, required=True, 
                       choices=["spending_predictor", "category_classifier", "anomaly_detector"],
                       help="Type of model to train")
    parser.add_argument("--data-path", type=str, required=True,
                       help="Path to training data CSV file")
    parser.add_argument("--target-column", type=str, required=True,
                       help="Name of the target column in the training data")
    parser.add_argument("--output-path", type=str, required=True,
                       help="Path to save the trained model")
    parser.add_argument("--user-id", type=str, default="default_user",
                       help="User ID for model registration (default: default_user)")
    parser.add_argument("--config", type=str,
                       help="Path to configuration JSON file")
    parser.add_argument("--hyperparameters", type=str,
                       help="JSON string of hyperparameters")
    parser.add_argument("--validation-split", type=float, default=0.2,
                       help="Fraction of data to use for validation (default: 0.2)")
    parser.add_argument("--log-file", type=str,
                       help="Path to log file")
    
    args = parser.parse_args()
    
    # Setup logging
    logger = setup_logging(args.log_file)
    
    try:
        # Load configuration if provided
        config = {}
        if args.config:
            logger.info(f"Loading configuration from {args.config}")
            config = load_config(args.config)
        
        # Parse hyperparameters
        hyperparameters = {}
        if args.hyperparameters:
            try:
                hyperparameters = json.loads(args.hyperparameters)
            except json.JSONDecodeError:
                logger.error("Invalid hyperparameters JSON string")
                sys.exit(1)
        elif 'hyperparameters' in config:
            hyperparameters = config['hyperparameters']
        
        # Override config values with command-line arguments if provided
        model_type = args.model_type
        training_data_path = args.data_path
        target_column = args.target_column
        output_path = args.output_path
        user_id = args.user_id
        validation_split = args.validation_split
        
        # Run training
        model_path = train_model(
            model_type=model_type,
            training_data_path=training_data_path,
            target_column=target_column,
            output_path=output_path,
            hyperparameters=hyperparameters,
            user_id=user_id,
            validation_split=validation_split
        )
        
        print(f"Model training completed successfully!")
        print(f"Model saved to: {model_path}")
        
    except KeyboardInterrupt:
        logger.info("Training interrupted by user")
        sys.exit(1)
    except Exception as e:
        logger.error(f"Training failed: {str(e)}", exc_info=True)
        sys.exit(1)


if __name__ == "__main__":
    main()