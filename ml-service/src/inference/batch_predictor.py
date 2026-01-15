"""Batch Predictor module for Finance Tracker Platform.

This module contains the functionality for making predictions on large datasets.
"""

import logging
import numpy as np
import pandas as pd
from typing import Dict, Any, List, Optional, Union, Generator, Iterator
from datetime import datetime
from concurrent.futures import ThreadPoolExecutor, ProcessPoolExecutor, as_completed
import multiprocessing as mp
import queue
import threading
from tqdm import tqdm

logger = logging.getLogger(__name__)


class BatchPredictor:
    """Core batch predictor class for making predictions on large datasets."""

    def __init__(self, model_loader=None, batch_size: int = 1000, num_workers: int = 1):
        """Initialize the batch predictor.
        
        Args:
            model_loader: Optional model loader instance
            batch_size: Size of each batch for processing
            num_workers: Number of worker processes/threads to use
        """
        self.model_loader = model_loader
        self.model = None
        self.batch_size = batch_size
        self.num_workers = num_workers
        self.model_loaded_at = None
        
        logger.info(f"BatchPredictor initialized with batch_size={batch_size}, num_workers={num_workers}")

    def load_model(self, model_path: str, model_type: Optional[str] = None):
        """Load a model for making batch predictions.
        
        Args:
            model_path: Path to the saved model
            model_type: Type of model to load
        """
        logger.info(f"Loading model from {model_path}")
        
        if self.model_loader:
            self.model = self.model_loader.load_model(model_path, model_type)
        else:
            # Fallback to direct loading if no model loader provided
            import joblib
            self.model = joblib.load(model_path)
        
        self.model_loaded_at = datetime.now()
        logger.info(f"Model loaded successfully at {self.model_loaded_at}")

    def set_model(self, model: Any):
        """Set a model directly.
        
        Args:
            model: Trained model instance
        """
        logger.info("Setting model directly")
        self.model = model
        self.model_loaded_at = datetime.now()
        logger.info(f"Model set successfully at {self.model_loaded_at}")

    def predict_batch(self, 
                     X: Union[np.ndarray, pd.DataFrame], 
                     batch_size: Optional[int] = None,
                     use_threading: bool = True) -> np.ndarray:
        """Make predictions on data in batches.
        
        Args:
            X: Input features for prediction
            batch_size: Size of each batch (uses instance default if None)
            use_threading: Whether to use threading for batch processing
            
        Returns:
            Predictions for all samples
        """
        if self.model is None:
            raise ValueError("Model not loaded. Call load_model() first.")
        
        batch_size = batch_size or self.batch_size
        
        logger.info(f"Making batch predictions on {len(X)} samples with batch_size={batch_size}")
        
        # Convert input to numpy array if needed
        if isinstance(X, pd.DataFrame):
            X = X.values
        
        total_samples = len(X)
        predictions = np.empty(total_samples, dtype=object if hasattr(self.model, 'predict') else float)
        
        # Process data in batches
        if use_threading and self.num_workers > 1:
            # Use threading for batch processing
            futures = []
            
            with ThreadPoolExecutor(max_workers=self.num_workers) as executor:
                for i in range(0, total_samples, batch_size):
                    end_idx = min(i + batch_size, total_samples)
                    batch_X = X[i:end_idx]
                    
                    future = executor.submit(self._predict_batch_worker, batch_X)
                    futures.append((future, i, end_idx))
                
                for future, start_idx, end_idx in futures:
                    batch_predictions = future.result()
                    predictions[start_idx:end_idx] = batch_predictions
        else:
            # Process sequentially
            for i in tqdm(range(0, total_samples, batch_size), desc="Processing batches"):
                end_idx = min(i + batch_size, total_samples)
                batch_X = X[i:end_idx]
                batch_predictions = self.model.predict(batch_X)
                predictions[i:end_idx] = batch_predictions
        
        logger.info(f"Batch prediction completed for {total_samples} samples")
        return predictions

    def predict_generator(self, 
                         data_generator: Generator[Union[np.ndarray, pd.DataFrame], None, None],
                         use_threading: bool = True) -> Generator[np.ndarray, None, None]:
        """Make predictions on data from a generator.
        
        Args:
            data_generator: Generator yielding batches of input data
            use_threading: Whether to use threading for processing
            
        Yields:
            Predictions for each batch
        """
        if self.model is None:
            raise ValueError("Model not loaded. Call load_model() first.")
        
        logger.info("Starting prediction with data generator")
        
        if use_threading and self.num_workers > 1:
            # Use threading for generator processing
            with ThreadPoolExecutor(max_workers=self.num_workers) as executor:
                # Submit first few batches
                futures = []
                for _ in range(min(self.num_workers, 4)):  # Start with 4 workers
                    try:
                        batch_X = next(data_generator)
                        if isinstance(batch_X, pd.DataFrame):
                            batch_X = batch_X.values
                        future = executor.submit(self._predict_batch_worker, batch_X)
                        futures.append(future)
                    except StopIteration:
                        break
                
                # Process batches as they complete
                while futures:
                    completed = []
                    for future in futures:
                        if future.done():
                            batch_predictions = future.result()
                            yield batch_predictions
                            completed.append(future)
                    
                    # Remove completed futures
                    for future in completed:
                        futures.remove(future)
                    
                    # Add new batch if available
                    if len(futures) < self.num_workers:
                        try:
                            batch_X = next(data_generator)
                            if isinstance(batch_X, pd.DataFrame):
                                batch_X = batch_X.values
                            future = executor.submit(self._predict_batch_worker, batch_X)
                            futures.append(future)
                        except StopIteration:
                            # No more data, wait for remaining futures
                            for future in futures:
                                batch_predictions = future.result()
                                yield batch_predictions
                            break
        else:
            # Process sequentially
            for batch_X in data_generator:
                if isinstance(batch_X, pd.DataFrame):
                    batch_X = batch_X.values
                batch_predictions = self.model.predict(batch_X)
                yield batch_predictions

    def predict_streaming(self, 
                         X: Union[np.ndarray, pd.DataFrame],
                         callback: Optional[callable] = None,
                         progress_callback: Optional[callable] = None) -> np.ndarray:
        """Make predictions with streaming updates.
        
        Args:
            X: Input features for prediction
            callback: Optional function to call with each batch result
            progress_callback: Optional function to call with progress updates
            
        Returns:
            Predictions for all samples
        """
        if self.model is None:
            raise ValueError("Model not loaded. Call load_model() first.")
        
        if isinstance(X, pd.DataFrame):
            X = X.values
        
        total_samples = len(X)
        predictions = np.empty(total_samples, dtype=object if hasattr(self.model, 'predict') else float)
        
        completed_samples = 0
        for i in tqdm(range(0, total_samples, self.batch_size), desc="Streaming predictions"):
            end_idx = min(i + self.batch_size, total_samples)
            batch_X = X[i:end_idx]
            
            # Make batch prediction
            batch_predictions = self.model.predict(batch_X)
            predictions[i:end_idx] = batch_predictions
            
            # Call callbacks if provided
            if callback:
                callback(i, end_idx, batch_predictions)
            
            if progress_callback:
                completed_samples += len(batch_predictions)
                progress_callback(completed_samples, total_samples)
        
        logger.info(f"Streaming prediction completed for {total_samples} samples")
        return predictions

    def predict_with_memory_management(self, 
                                     X: Union[np.ndarray, pd.DataFrame],
                                     max_memory_mb: int = 1000) -> np.ndarray:
        """Make predictions while managing memory usage.
        
        Args:
            X: Input features for prediction
            max_memory_mb: Maximum memory to use in MB
            
        Returns:
            Predictions for all samples
        """
        if self.model is None:
            raise ValueError("Model not loaded. Call load_model() first.")
        
        if isinstance(X, pd.DataFrame):
            X = X.values
        
        # Estimate memory usage per sample
        sample_size_bytes = X[0].nbytes if X.dtype.itemsize else X.itemsize * X.shape[1]
        max_samples_per_batch = int((max_memory_mb * 1024 * 1024) / sample_size_bytes)
        
        # Adjust batch size based on memory constraint
        effective_batch_size = min(self.batch_size, max_samples_per_batch)
        
        logger.info(f"Making memory-managed predictions with batch_size={effective_batch_size}")
        
        total_samples = len(X)
        predictions = np.empty(total_samples, dtype=object if hasattr(self.model, 'predict') else float)
        
        for i in range(0, total_samples, effective_batch_size):
            end_idx = min(i + effective_batch_size, total_samples)
            batch_X = X[i:end_idx]
            
            batch_predictions = self.model.predict(batch_X)
            predictions[i:end_idx] = batch_predictions
        
        logger.info(f"Memory-managed prediction completed for {total_samples} samples")
        return predictions

    def predict_async(self, 
                     X: Union[np.ndarray, pd.DataFrame],
                     timeout: Optional[float] = None) -> np.ndarray:
        """Make predictions asynchronously.
        
        Args:
            X: Input features for prediction
            timeout: Optional timeout in seconds
            
        Returns:
            Predictions for all samples
        """
        if self.model is None:
            raise ValueError("Model not loaded. Call load_model() first.")
        
        if isinstance(X, pd.DataFrame):
            X = X.values
        
        total_samples = len(X)
        predictions = np.empty(total_samples, dtype=object if hasattr(self.model, 'predict') else float)
        
        # Use ProcessPoolExecutor for CPU-intensive prediction
        with ProcessPoolExecutor(max_workers=self.num_workers) as executor:
            futures = []
            
            for i in range(0, total_samples, self.batch_size):
                end_idx = min(i + self.batch_size, total_samples)
                batch_X = X[i:end_idx]
                
                # Submit batch for processing
                future = executor.submit(self._predict_batch_worker, batch_X)
                futures.append((future, i, end_idx))
            
            # Collect results
            for future in as_completed(futures, timeout=timeout):
                # Find the corresponding indices
                for f, start_idx, end_idx in futures:
                    if f == future:
                        batch_predictions = future.result()
                        predictions[start_idx:end_idx] = batch_predictions
                        break
        
        logger.info(f"Asynchronous prediction completed for {total_samples} samples")
        return predictions

    def _predict_batch_worker(self, X_batch: np.ndarray) -> np.ndarray:
        """Worker function for making predictions on a batch.
        
        Args:
            X_batch: Batch of input features
            
        Returns:
            Predictions for the batch
        """
        return self.model.predict(X_batch)

    def get_processing_stats(self, 
                           X: Union[np.ndarray, pd.DataFrame]) -> Dict[str, Any]:
        """Get statistics about the batch processing.
        
        Args:
            X: Input features to analyze
            
        Returns:
            Dictionary with processing statistics
        """
        if isinstance(X, pd.DataFrame):
            X = X.values
        
        total_samples = len(X)
        total_batches = (total_samples + self.batch_size - 1) // self.batch_size
        memory_usage_mb = (X.nbytes) / (1024 * 1024)
        
        stats = {
            'total_samples': total_samples,
            'batch_size': self.batch_size,
            'total_batches': total_batches,
            'last_batch_size': total_samples % self.batch_size or self.batch_size,
            'memory_usage_mb': round(memory_usage_mb, 2),
            'estimated_processing_time': self._estimate_processing_time(total_samples),
            'recommended_workers': self._recommend_workers(total_samples)
        }
        
        return stats

    def _estimate_processing_time(self, n_samples: int) -> float:
        """Estimate processing time based on sample size.
        
        Args:
            n_samples: Number of samples to process
            
        Returns:
            Estimated processing time in seconds
        """
        # This is a simplified estimation - in practice, this would be based on benchmarking
        base_time_per_sample = 0.001  # 1ms per sample as baseline
        return n_samples * base_time_per_sample

    def _recommend_workers(self, n_samples: int) -> int:
        """Recommend number of workers based on sample size.
        
        Args:
            n_samples: Number of samples to process
            
        Returns:
            Recommended number of workers
        """
        if n_samples < 1000:
            return 1
        elif n_samples < 10000:
            return min(2, mp.cpu_count())
        elif n_samples < 100000:
            return min(4, mp.cpu_count())
        else:
            return min(8, mp.cpu_count())

    def process_large_dataset(self, 
                            input_file_path: str,
                            output_file_path: str,
                            chunk_size: int = 10000,
                            input_format: str = 'csv',
                            output_format: str = 'csv') -> Dict[str, Any]:
        """Process a large dataset that doesn't fit in memory.
        
        Args:
            input_file_path: Path to input file
            output_file_path: Path to output file
            chunk_size: Number of rows to process at a time
            input_format: Format of input file ('csv', 'parquet', 'json')
            output_format: Format of output file ('csv', 'parquet', 'json')
            
        Returns:
            Dictionary with processing results
        """
        if self.model is None:
            raise ValueError("Model not loaded. Call load_model() first.")
        
        logger.info(f"Processing large dataset from {input_file_path} to {output_file_path}")
        
        start_time = datetime.now()
        
        total_processed = 0
        total_chunks = 0
        
        # Process data in chunks
        if input_format == 'csv':
            chunk_iterator = pd.read_csv(input_file_path, chunksize=chunk_size)
        elif input_format == 'parquet':
            # For parquet, we'd need to read in chunks differently
            chunk_iterator = [pd.read_parquet(input_file_path)]  # Simplified for demo
            chunk_size = len(chunk_iterator[0])  # Process entire file as one chunk
        else:
            raise ValueError(f"Unsupported input format: {input_format}")
        
        # Prepare output writer
        first_chunk = True
        for chunk in tqdm(chunk_iterator, desc="Processing chunks"):
            # Make predictions on chunk
            chunk_predictions = self.predict_batch(chunk, batch_size=self.batch_size)
            
            # Add predictions to chunk
            chunk['prediction'] = chunk_predictions
            
            # Write chunk to output
            if output_format == 'csv':
                chunk.to_csv(
                    output_file_path, 
                    mode='a' if not first_chunk else 'w', 
                    header=first_chunk, 
                    index=False
                )
            elif output_format == 'parquet':
                if first_chunk:
                    chunk.to_parquet(output_file_path, index=False)
                else:
                    # Append to existing parquet file (requires pyarrow)
                    import pyarrow as pa
                    import pyarrow.parquet as pq
                    table = pa.Table.from_pandas(chunk)
                    pq.write_to_dataset(table, root_path=output_file_path.replace('.parquet', ''))
            else:
                raise ValueError(f"Unsupported output format: {output_format}")
            
            total_processed += len(chunk)
            total_chunks += 1
            first_chunk = False
        
        processing_time = (datetime.now() - start_time).total_seconds()
        
        results = {
            'total_processed': total_processed,
            'total_chunks': total_chunks,
            'processing_time_seconds': processing_time,
            'samples_per_second': total_processed / processing_time if processing_time > 0 else 0,
            'output_path': output_file_path
        }
        
        logger.info(f"Large dataset processing completed: {total_processed} samples in {processing_time:.2f}s")
        return results

    def reset(self):
        """Reset the batch predictor to its initial state."""
        self.model = None
        self.model_loaded_at = None
        
        logger.info("BatchPredictor reset to initial state")