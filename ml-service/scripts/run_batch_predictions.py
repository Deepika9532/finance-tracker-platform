#!/usr/bin/env python3
"""
Batch prediction script for Finance Tracker Platform ML models.

This script runs batch predictions on large datasets using trained models.
"""

import argparse
import os
import sys
import logging
import json
from datetime import datetime
from typing import Optional, Dict, Any
import pandas as pd
import numpy as np
from concurrent.futures import ThreadPoolExecutor, as_completed
import time

# Add the src directory to the path so we can import our modules
sys.path.insert(0, os.path.join(os.path.dirname(__file__), '..', 'src'))

from services.prediction_service import PredictionService
from models.spending_predictor import SpendingPredictorModel
from models.category_classifier import CategoryClassifierModel
from models.anomaly_detector import AnomalyDetectorModel
from utils.logger import get_logger


def setup_logging(log_file: Optional[str] = None) -> logging.Logger:
    """Setup logging for the batch prediction process."""
    logger = get_logger("batch_predictions", log_file=log_file)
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


def load_batch_data(input_path: str) -> pd.DataFrame:
    """Load batch prediction data from various formats."""
    logger = get_logger("batch_predictions")
    
    file_ext = os.path.splitext(input_path)[1].lower()
    
    if file_ext == '.csv':
        df = pd.read_csv(input_path)
    elif file_ext in ['.xlsx', '.xls']:
        df = pd.read_excel(input_path)
    elif file_ext == '.json':
        df = pd.read_json(input_path)
    elif file_ext == '.parquet':
        df = pd.read_parquet(input_path)
    else:
        raise ValueError(f"Unsupported file format: {file_ext}")
    
    logger.info(f"Loaded {len(df)} rows and {len(df.columns)} columns from {input_path}")
    return df


def run_single_prediction(model, features_row: pd.Series) -> Any:
    """Run a single prediction."""
    # Convert features row to appropriate format for the model
    features_df = pd.DataFrame([features_row])
    
    # Make prediction
    prediction = model.predict(features_df)
    
    # Return the prediction value (assuming single prediction)
    return prediction[0] if isinstance(prediction, (list, np.ndarray)) else prediction


def run_batch_predictions(
    model_path: str,
    model_type: str,
    input_path: str,
    output_path: str,
    batch_size: int = 1000,
    num_threads: int = 1,
    features_columns: Optional[list] = None
) -> str:
    """Run batch predictions on the provided data."""
    logger = get_logger("batch_predictions")
    
    try:
        logger.info(f"Starting batch predictions for model: {model_path}")
        logger.info(f"Model type: {model_type}")
        logger.info(f"Input path: {input_path}")
        logger.info(f"Output path: {output_path}")
        logger.info(f"Batch size: {batch_size}")
        logger.info(f"Number of threads: {num_threads}")
        
        # Load the model
        logger.info("Loading model...")
        model = load_model(model_path, model_type)
        logger.info("Model loaded successfully")
        
        # Load batch data
        logger.info("Loading batch data...")
        df = load_batch_data(input_path)
        logger.info(f"Loaded {len(df)} rows for batch prediction")
        
        # Determine feature columns if not provided
        if features_columns is None:
            # Assume all columns except common non-feature columns are features
            exclude_cols = {'id', 'user_id', 'timestamp', 'created_at', 'updated_at', 'target', 'label'}
            features_columns = [col for col in df.columns if col.lower() not in exclude_cols]
        
        logger.info(f"Using {len(features_columns)} feature columns: {features_columns}")
        
        # Prepare features
        X = df[features_columns]
        
        # Run predictions in batches
        predictions = []
        total_batches = int(np.ceil(len(df) / batch_size))
        
        logger.info(f"Processing {total_batches} batches of size {batch_size}")
        
        start_time = time.time()
        
        if num_threads > 1:
            # Use threading for parallel processing
            logger.info(f"Running predictions with {num_threads} threads")
            
            for i in range(0, len(X), batch_size):
                batch_X = X.iloc[i:i+batch_size]
                
                # Submit batch jobs to thread pool
                with ThreadPoolExecutor(max_workers=num_threads) as executor:
                    future_to_idx = {
                        executor.submit(run_single_prediction, model, row): idx 
                        for idx, (_, row) in enumerate(batch_X.iterrows())
                    }
                    
                    # Collect results in order
                    batch_predictions = [None] * len(batch_X)
                    for future in as_completed(future_to_idx):
                        idx = future_to_idx[future]
                        try:
                            result = future.result()
                            batch_predictions[idx] = result
                        except Exception as e:
                            logger.error(f"Prediction failed for row {i+idx}: {str(e)}")
                            batch_predictions[idx] = None
                
                predictions.extend(batch_predictions)
                
                # Log progress
                processed = min(i + batch_size, len(df))
                logger.info(f"Processed {processed}/{len(df)} rows ({processed/len(df)*100:.1f}%)")
        else:
            # Sequential processing
            logger.info("Running predictions sequentially")
            
            for i in range(0, len(X), batch_size):
                batch_X = X.iloc[i:i+batch_size]
                
                # Process batch
                batch_predictions = []
                for _, row in batch_X.iterrows():
                    try:
                        pred = run_single_prediction(model, row)
                        batch_predictions.append(pred)
                    except Exception as e:
                        logger.error(f"Prediction failed for row {i+len(batch_predictions)}: {str(e)}")
                        batch_predictions.append(None)
                
                predictions.extend(batch_predictions)
                
                # Log progress
                processed = min(i + batch_size, len(df))
                logger.info(f"Processed {processed}/{len(df)} rows ({processed/len(df)*100:.1f}%)")
        
        end_time = time.time()
        total_time = end_time - start_time
        
        logger.info(f"Batch prediction completed in {total_time:.2f} seconds")
        
        # Add predictions to the dataframe
        df['prediction'] = predictions
        
        # Add metadata
        df['prediction_timestamp'] = datetime.now().isoformat()
        df['model_path'] = model_path
        df['model_type'] = model_type
        
        # Ensure output directory exists
        output_dir = os.path.dirname(output_path)
        if output_dir:
            os.makedirs(output_dir, exist_ok=True)
        
        # Save results
        file_ext = os.path.splitext(output_path)[1].lower()
        if file_ext == '.csv':
            df.to_csv(output_path, index=False)
        elif file_ext in ['.xlsx', '.xls']:
            df.to_excel(output_path, index=False)
        elif file_ext == '.json':
            df.to_json(output_path, orient='records', date_format='iso')
        elif file_ext == '.parquet':
            df.to_parquet(output_path, index=False)
        else:
            # Default to CSV
            df.to_csv(output_path, index=False)
        
        logger.info(f"Batch predictions saved to {output_path}")
        
        # Create summary
        successful_predictions = len([p for p in predictions if p is not None])
        failed_predictions = len(predictions) - successful_predictions
        
        summary = {
            "model_path": model_path,
            "model_type": model_type,
            "input_path": input_path,
            "output_path": output_path,
            "total_records": len(df),
            "successful_predictions": successful_predictions,
            "failed_predictions": failed_predictions,
            "success_rate": successful_predictions / len(df) if len(df) > 0 else 0,
            "batch_size": batch_size,
            "num_threads": num_threads,
            "processing_time_seconds": total_time,
            "predictions_per_second": len(df) / total_time if total_time > 0 else 0,
            "completed_at": datetime.now().isoformat()
        }
        
        # Save summary
        summary_path = output_path.replace('.', '_summary.')[:-4] + '.json'
        with open(summary_path, 'w') as f:
            json.dump(summary, f, indent=2)
        
        logger.info(f"Batch prediction summary saved to {summary_path}")
        
        return output_path
        
    except Exception as e:
        logger.error(f"Batch prediction failed: {str(e)}", exc_info=True)
        raise


def main():
    parser = argparse.ArgumentParser(description="Run batch predictions with Finance Tracker Platform models")
    parser.add_argument("--model-path", type=str, required=True,
                       help="Path to the trained model file")
    parser.add_argument("--model-type", type=str, required=True,
                       choices=["spending_predictor", "category_classifier", "anomaly_detector"],
                       help="Type of model to use for predictions")
    parser.add_argument("--input-path", type=str, required=True,
                       help="Path to input data file for predictions")
    parser.add_argument("--output-path", type=str, required=True,
                       help="Path to save prediction results")
    parser.add_argument("--batch-size", type=int, default=1000,
                       help="Size of each batch for processing (default: 1000)")
    parser.add_argument("--num-threads", type=int, default=1,
                       help="Number of threads for parallel processing (default: 1)")
    parser.add_argument("--features-columns", nargs='+',
                       help="Names of feature columns to use for predictions")
    parser.add_argument("--log-file", type=str,
                       help="Path to log file")
    
    args = parser.parse_args()
    
    # Setup logging
    logger = setup_logging(args.log_file)
    
    try:
        # Run batch predictions
        output_path = run_batch_predictions(
            model_path=args.model_path,
            model_type=args.model_type,
            input_path=args.input_path,
            output_path=args.output_path,
            batch_size=args.batch_size,
            num_threads=args.num_threads,
            features_columns=args.features_columns
        )
        
        print(f"Batch predictions completed successfully!")
        print(f"Model: {args.model_path}")
        print(f"Model Type: {args.model_type}")
        print(f"Input: {args.input_path}")
        print(f"Output: {output_path}")
        print(f"Batch Size: {args.batch_size}")
        print(f"Threads: {args.num_threads}")
        
        # Read and display summary
        summary_path = output_path.replace('.', '_summary.')[:-4] + '.json'
        if os.path.exists(summary_path):
            with open(summary_path, 'r') as f:
                summary = json.load(f)
            
            print(f"\nSUMMARY:")
            print(f"  Total Records: {summary['total_records']}")
            print(f"  Successful Predictions: {summary['successful_predictions']}")
            print(f"  Failed Predictions: {summary['failed_predictions']}")
            print(f"  Success Rate: {summary['success_rate']*100:.2f}%")
            print(f"  Processing Time: {summary['processing_time_seconds']:.2f}s")
            print(f"  Predictions/Second: {summary['predictions_per_second']:.2f}")
        
    except KeyboardInterrupt:
        logger.info("Batch prediction interrupted by user")
        sys.exit(1)
    except Exception as e:
        logger.error(f"Batch prediction failed: {str(e)}", exc_info=True)
        sys.exit(1)


if __name__ == "__main__":
    main()