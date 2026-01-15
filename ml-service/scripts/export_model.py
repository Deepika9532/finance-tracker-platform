#!/usr/bin/env python3
"""
Export script for Finance Tracker Platform ML models.

This script exports trained ML models to various formats for deployment.
"""

import argparse
import os
import sys
import logging
from datetime import datetime
from typing import Optional
import shutil
import zipfile
import json

# Add the src directory to the path so we can import our modules
sys.path.insert(0, os.path.join(os.path.dirname(__file__), '..', 'src'))

from models.spending_predictor import SpendingPredictorModel
from models.category_classifier import CategoryClassifierModel
from models.anomaly_detector import AnomalyDetectorModel
from utils.logger import get_logger


def setup_logging(log_file: Optional[str] = None) -> logging.Logger:
    """Setup logging for the export process."""
    logger = get_logger("export_model", log_file=log_file)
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


def export_model(
    model_path: str,
    model_type: str,
    export_format: str,
    output_path: str,
    include_metadata: bool = True,
    metadata: Optional[dict] = None
):
    """Export a model in the specified format."""
    logger = get_logger("export_model")
    
    try:
        logger.info(f"Starting export for model: {model_path}")
        logger.info(f"Model type: {model_type}")
        logger.info(f"Export format: {export_format}")
        logger.info(f"Output path: {output_path}")
        
        # Load the model
        logger.info("Loading model...")
        model = load_model(model_path, model_type)
        logger.info("Model loaded successfully")
        
        # Create export directory if it doesn't exist
        export_dir = os.path.dirname(output_path)
        if export_dir:
            os.makedirs(export_dir, exist_ok=True)
        
        # Export based on format
        if export_format == "pickle":
            # Simply copy the model file (it's already in pickle format)
            shutil.copy2(model_path, output_path)
            logger.info(f"Model exported to {output_path} in pickle format")
            
        elif export_format == "zip":
            # Create a zip archive with the model and metadata
            with zipfile.ZipFile(output_path, 'w', zipfile.ZIP_DEFLATED) as zipf:
                # Add the model file
                zipf.write(model_path, os.path.basename(model_path))
                
                # Add metadata if requested
                if include_metadata:
                    meta_data = metadata or {}
                    meta_data.update({
                        "export_timestamp": datetime.now().isoformat(),
                        "model_type": model_type,
                        "original_model_path": model_path,
                        "export_format": export_format
                    })
                    
                    # Write metadata to a separate file
                    meta_path = os.path.join(export_dir, "model_metadata.json") if export_dir else "model_metadata.json"
                    with open(meta_path, 'w') as f:
                        json.dump(meta_data, f, indent=2)
                    
                    zipf.write(meta_path, "model_metadata.json")
                    
                    # Clean up temporary metadata file
                    if os.path.exists(meta_path):
                        os.remove(meta_path)
            
            logger.info(f"Model exported to {output_path} in zip format with metadata")
            
        elif export_format == "onnx":
            # Convert to ONNX format (requires additional dependencies)
            try:
                import torch
                import torch.onnx as onnx
                from sklearn import pipeline
                
                # This is a simplified example - actual implementation would depend on the specific model
                # For now, we'll raise an exception indicating this format isn't fully implemented
                raise NotImplementedError("ONNX export is not yet implemented for all model types")
                
            except ImportError:
                logger.error("ONNX export requires 'torch' and 'onnx' packages. Please install them.")
                raise
                
        elif export_format == "pmml":
            # Convert to PMML format (requires jpmml-sklearn)
            try:
                # This is a simplified example - actual implementation would require external tools
                raise NotImplementedError("PMML export is not yet implemented for all model types")
                
            except ImportError:
                logger.error("PMML export requires 'jpmml-sklearn'. Please install it.")
                raise
                
        else:
            raise ValueError(f"Unsupported export format: {export_format}")
        
        # Log export completion
        export_completion_msg = (
            f"Export completed successfully!\n"
            f"Source Model: {model_path}\n"
            f"Model Type: {model_type}\n"
            f"Export Format: {export_format}\n"
            f"Output Path: {output_path}\n"
            f"Include Metadata: {include_metadata}\n"
            f"Completed at: {datetime.now().isoformat()}"
        )
        logger.info(export_completion_msg)
        
        return output_path
        
    except Exception as e:
        logger.error(f"Export failed: {str(e)}", exc_info=True)
        raise


def main():
    parser = argparse.ArgumentParser(description="Export ML models for Finance Tracker Platform")
    parser.add_argument("--model-path", type=str, required=True,
                       help="Path to the trained model file")
    parser.add_argument("--model-type", type=str, required=True,
                       choices=["spending_predictor", "category_classifier", "anomaly_detector"],
                       help="Type of model to export")
    parser.add_argument("--format", type=str, required=True,
                       choices=["pickle", "zip", "onnx", "pmml"],
                       help="Export format")
    parser.add_argument("--output-path", type=str, required=True,
                       help="Path to save the exported model")
    parser.add_argument("--include-metadata", action="store_true",
                       help="Include model metadata in export (for zip format)")
    parser.add_argument("--model-name", type=str,
                       help="Name of the model (for metadata)")
    parser.add_argument("--model-version", type=str,
                       help="Version of the model (for metadata)")
    parser.add_argument("--model-description", type=str,
                       help="Description of the model (for metadata)")
    parser.add_argument("--log-file", type=str,
                       help="Path to log file")
    
    args = parser.parse_args()
    
    # Setup logging
    logger = setup_logging(args.log_file)
    
    try:
        # Prepare metadata
        metadata = {}
        if args.model_name:
            metadata["model_name"] = args.model_name
        if args.model_version:
            metadata["model_version"] = args.model_version
        if args.model_description:
            metadata["model_description"] = args.model_description
        metadata["export_command"] = " ".join(sys.argv)
        
        # Run export
        exported_path = export_model(
            model_path=args.model_path,
            model_type=args.model_type,
            export_format=args.format,
            output_path=args.output_path,
            include_metadata=args.include_metadata,
            metadata=metadata
        )
        
        print(f"Model export completed successfully!")
        print(f"Model: {args.model_path}")
        print(f"Model Type: {args.model_type}")
        print(f"Export Format: {args.format}")
        print(f"Exported to: {exported_path}")
        
        if args.include_metadata and args.format == "zip":
            print("Metadata included in export")
        
    except KeyboardInterrupt:
        logger.info("Export interrupted by user")
        sys.exit(1)
    except Exception as e:
        logger.error(f"Export failed: {str(e)}", exc_info=True)
        sys.exit(1)


if __name__ == "__main__":
    main()