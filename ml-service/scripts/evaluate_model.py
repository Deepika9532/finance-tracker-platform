#!/usr/bin/env python3
"""
Evaluation script for Finance Tracker Platform ML models.

This script evaluates trained ML models using test data and generates performance metrics.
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
from models.spending_predictor import SpendingPredictorModel
from models.category_classifier import CategoryClassifierModel
from models.anomaly_detector import AnomalyDetectorModel
from utils.logger import get_logger
from utils.metrics import calculate_metrics


def setup_logging(log_file: Optional[str] = None) -> logging.Logger:
    """Setup logging for the evaluation process."""
    logger = get_logger("evaluate_model", log_file=log_file)
    return logger


def load_model(model_path: str, model_type: str):
    """Load a trained model based on its type."""
    if model_type == "spending_predictor":
        model = SpendingPredictorModel()
    elif model_type == "category_classifier":
        model = CategoryClassifierModel()
    elif model_type == "anomaly_detector":
        model = AnomalyDetectorModel()
    else:
        raise ValueError(f"Unknown model type: {model_type}")
    
    model.load(model_path)
    return model


def evaluate_model(
    model_path: str,
    model_type: str,
    test_data_path: str,
    target_column: str,
    output_path: Optional[str] = None
) -> Dict[str, Any]:
    """Evaluate a model with the specified test data."""
    logger = get_logger("evaluate_model")
    
    try:
        logger.info(f"Starting evaluation for model: {model_path}")
        logger.info(f"Model type: {model_type}")
        logger.info(f"Test data path: {test_data_path}")
        logger.info(f"Target column: {target_column}")
        
        # Load the model
        logger.info("Loading model...")
        model = load_model(model_path, model_type)
        logger.info("Model loaded successfully")
        
        # Load test data
        import pandas as pd
        logger.info("Loading test data...")
        df = pd.read_csv(test_data_path)
        logger.info(f"Loaded {len(df)} rows of test data")
        
        # Prepare features and target
        feature_columns = [col for col in df.columns if col != target_column]
        X = df[feature_columns]
        y_true = df[target_column]
        
        logger.info(f"Using {len(feature_columns)} features: {feature_columns}")
        
        # Make predictions
        logger.info("Making predictions...")
        y_pred = model.predict(X)
        
        # Calculate metrics based on model type
        if model_type in ["spending_predictor"]:
            task_type = "regression"
        elif model_type in ["category_classifier"]:
            task_type = "classification"
        elif model_type in ["anomaly_detector"]:
            task_type = "classification"  # Anomaly detection is binary classification
        else:
            task_type = "regression"  # Default
        
        logger.info(f"Calculating metrics for {task_type} task...")
        metrics = calculate_metrics(y_true, y_pred, task_type=task_type)
        
        # Additional model-specific evaluations
        if hasattr(model, 'evaluate'):
            try:
                additional_metrics = model.evaluate(X, y_true)
                metrics.update(additional_metrics)
            except Exception as e:
                logger.warning(f"Could not compute additional metrics: {str(e)}")
        
        # Log evaluation results
        evaluation_msg = (
            f"Evaluation completed successfully!\n"
            f"Model: {model_path}\n"
            f"Model Type: {model_type}\n"
            f"Test Samples: {len(df)}\n"
            f"Features: {len(feature_columns)}\n"
            f"Metrics: {json.dumps(metrics, indent=2)}\n"
            f"Completed at: {datetime.now().isoformat()}"
        )
        logger.info(evaluation_msg)
        
        # Save results if output path provided
        if output_path:
            logger.info(f"Saving evaluation results to {output_path}...")
            with open(output_path, 'w') as f:
                json.dump({
                    "evaluation_timestamp": datetime.now().isoformat(),
                    "model_path": model_path,
                    "model_type": model_type,
                    "test_samples": len(df),
                    "features_count": len(feature_columns),
                    "metrics": metrics
                }, f, indent=2)
            logger.info("Evaluation results saved successfully")
        
        return {
            "model_path": model_path,
            "model_type": model_type,
            "test_samples": len(df),
            "features_count": len(feature_columns),
            "metrics": metrics
        }
        
    except Exception as e:
        logger.error(f"Evaluation failed: {str(e)}", exc_info=True)
        raise


def print_metrics_table(metrics: Dict[str, float]):
    """Print metrics in a formatted table."""
    print("\n" + "="*50)
    print("MODEL EVALUATION RESULTS")
    print("="*50)
    
    # Determine column widths
    max_key_len = max(len(str(k)) for k in metrics.keys()) + 2
    max_val_len = max(len(str(v)) for v in metrics.values()) + 2
    col_width = max(max_key_len, max_val_len, 15)
    
    # Print header
    print(f"{'Metric':<{col_width}} | {'Value':<{col_width}}")
    print("-" * (col_width * 2 + 3))
    
    # Print each metric
    for key, value in metrics.items():
        print(f"{key:<{col_width}} | {value:<{col_width}.4f}")
    
    print("="*50)


def main():
    parser = argparse.ArgumentParser(description="Evaluate ML models for Finance Tracker Platform")
    parser.add_argument("--model-path", type=str, required=True,
                       help="Path to the trained model file")
    parser.add_argument("--model-type", type=str, required=True,
                       choices=["spending_predictor", "category_classifier", "anomaly_detector"],
                       help="Type of model to evaluate")
    parser.add_argument("--test-data-path", type=str, required=True,
                       help="Path to test data CSV file")
    parser.add_argument("--target-column", type=str, required=True,
                       help="Name of the target column in the test data")
    parser.add_argument("--output-path", type=str,
                       help="Path to save evaluation results JSON file")
    parser.add_argument("--log-file", type=str,
                       help="Path to log file")
    
    args = parser.parse_args()
    
    # Setup logging
    logger = setup_logging(args.log_file)
    
    try:
        # Run evaluation
        results = evaluate_model(
            model_path=args.model_path,
            model_type=args.model_type,
            test_data_path=args.test_data_path,
            target_column=args.target_column,
            output_path=args.output_path
        )
        
        # Print results
        print_metrics_table(results["metrics"])
        
        print(f"\nModel evaluation completed successfully!")
        print(f"Model: {args.model_path}")
        print(f"Model Type: {args.model_type}")
        print(f"Test Samples: {results['test_samples']}")
        print(f"Features: {results['features_count']}")
        
        if args.output_path:
            print(f"Evaluation results saved to: {args.output_path}")
        
    except KeyboardInterrupt:
        logger.info("Evaluation interrupted by user")
        sys.exit(1)
    except Exception as e:
        logger.error(f"Evaluation failed: {str(e)}", exc_info=True)
        sys.exit(1)


if __name__ == "__main__":
    main()