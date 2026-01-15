import os
import json
import pickle
import joblib
import yaml
import pandas as pd
from typing import Any, Dict, Union, Optional
from pathlib import Path
import gzip
import shutil


def save_model(model: Any, filepath: str, compress: bool = True) -> None:
    """Save a model to disk with optional compression.
    
    Args:
        model: Model object to save
        filepath: Path to save the model
        compress: Whether to compress the saved model
    """
    # Create directory if it doesn't exist
    os.makedirs(os.path.dirname(filepath), exist_ok=True)
    
    if compress:
        # Save with compression using joblib (better for scikit-learn models)
        compressed_filepath = filepath + '.gz'
        joblib.dump(model, compressed_filepath, compress=('gzip', 3))
    else:
        # Save without compression
        joblib.dump(model, filepath)


def load_model(filepath: str) -> Any:
    """Load a model from disk with automatic decompression detection.
    
    Args:
        filepath: Path to load the model from
        
    Returns:
        Loaded model object
    """
    if not os.path.exists(filepath):
        # Check if compressed version exists
        compressed_filepath = filepath + '.gz'
        if os.path.exists(compressed_filepath):
            filepath = compressed_filepath
        else:
            raise FileNotFoundError(f"Model file not found: {filepath}")
    
    # Load the model
    if filepath.endswith('.gz'):
        # Load compressed model
        model = joblib.load(filepath)
    else:
        # Load uncompressed model
        model = joblib.load(filepath)
    
    return model


def read_config(filepath: str) -> Dict[str, Any]:
    """Read configuration from JSON or YAML file.
    
    Args:
        filepath: Path to the configuration file
        
    Returns:
        Configuration dictionary
    """
    if not os.path.exists(filepath):
        raise FileNotFoundError(f"Configuration file not found: {filepath}")
    
    ext = os.path.splitext(filepath)[1].lower()
    
    with open(filepath, 'r') as f:
        if ext in ['.yml', '.yaml']:
            config = yaml.safe_load(f)
        elif ext == '.json':
            config = json.load(f)
        else:
            raise ValueError(f"Unsupported configuration file format: {ext}")
    
    return config


def write_config(config: Dict[str, Any], filepath: str) -> None:
    """Write configuration to JSON or YAML file.
    
    Args:
        config: Configuration dictionary
        filepath: Path to save the configuration
    """
    # Create directory if it doesn't exist
    os.makedirs(os.path.dirname(filepath), exist_ok=True)
    
    ext = os.path.splitext(filepath)[1].lower()
    
    with open(filepath, 'w') as f:
        if ext in ['.yml', '.yaml']:
            yaml.dump(config, f, default_flow_style=False)
        elif ext == '.json':
            json.dump(config, f, indent=2)
        else:
            raise ValueError(f"Unsupported configuration file format: {ext}")


def save_dataframe(df: pd.DataFrame, filepath: str, format: str = 'parquet') -> None:
    """Save a DataFrame to various formats.
    
    Args:
        df: DataFrame to save
        filepath: Path to save the DataFrame
        format: Format to save in ('csv', 'parquet', 'json', 'pickle')
    """
    # Create directory if it doesn't exist
    os.makedirs(os.path.dirname(filepath), exist_ok=True)
    
    if format.lower() == 'csv':
        df.to_csv(filepath, index=False)
    elif format.lower() == 'parquet':
        df.to_parquet(filepath, index=False)
    elif format.lower() == 'json':
        df.to_json(filepath, orient='records', date_format='iso')
    elif format.lower() == 'pickle':
        df.to_pickle(filepath)
    else:
        raise ValueError(f"Unsupported format: {format}. Supported formats: csv, parquet, json, pickle")


def load_dataframe(filepath: str, format: Optional[str] = None) -> pd.DataFrame:
    """Load a DataFrame from various formats.
    
    Args:
        filepath: Path to load the DataFrame from
        format: Format to load from ('csv', 'parquet', 'json', 'pickle'). 
                If None, inferred from file extension.
        
    Returns:
        Loaded DataFrame
    """
    if not os.path.exists(filepath):
        raise FileNotFoundError(f"DataFrame file not found: {filepath}")
    
    if format is None:
        format = os.path.splitext(filepath)[1][1:]  # Remove the dot
    
    if format.lower() == 'csv':
        df = pd.read_csv(filepath)
    elif format.lower() == 'parquet':
        df = pd.read_parquet(filepath)
    elif format.lower() == 'json':
        df = pd.read_json(filepath)
    elif format.lower() == 'pickle':
        df = pd.read_pickle(filepath)
    else:
        raise ValueError(f"Unsupported format: {format}. Supported formats: csv, parquet, json, pickle")
    
    return df


def copy_file(src: str, dst: str) -> None:
    """Copy a file from source to destination.
    
    Args:
        src: Source file path
        dst: Destination file path
    """
    # Create destination directory if it doesn't exist
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    
    shutil.copy2(src, dst)


def move_file(src: str, dst: str) -> None:
    """Move a file from source to destination.
    
    Args:
        src: Source file path
        dst: Destination file path
    """
    # Create destination directory if it doesn't exist
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    
    shutil.move(src, dst)


def delete_file(filepath: str) -> None:
    """Delete a file.
    
    Args:
        filepath: Path to the file to delete
    """
    if os.path.exists(filepath):
        os.remove(filepath)


def list_files(directory: str, pattern: str = "*") -> list:
    """List files in a directory matching a pattern.
    
    Args:
        directory: Directory to search
        pattern: Pattern to match (supports wildcards)
        
    Returns:
        List of file paths matching the pattern
    """
    path = Path(directory)
    return [str(p) for p in path.glob(pattern)]


def get_file_size(filepath: str) -> int:
    """Get the size of a file in bytes.
    
    Args:
        filepath: Path to the file
        
    Returns:
        Size of the file in bytes
    """
    return os.path.getsize(filepath)


def read_text_file(filepath: str, encoding: str = 'utf-8') -> str:
    """Read the contents of a text file.
    
    Args:
        filepath: Path to the text file
        encoding: Text encoding to use
        
    Returns:
        Contents of the file as a string
    """
    with open(filepath, 'r', encoding=encoding) as f:
        return f.read()


def write_text_file(content: str, filepath: str, encoding: str = 'utf-8') -> None:
    """Write content to a text file.
    
    Args:
        content: Content to write
        filepath: Path to the text file
        encoding: Text encoding to use
    """
    # Create directory if it doesn't exist
    os.makedirs(os.path.dirname(filepath), exist_ok=True)
    
    with open(filepath, 'w', encoding=encoding) as f:
        f.write(content)


def backup_file(filepath: str, backup_dir: str = None) -> str:
    """Create a backup of a file.
    
    Args:
        filepath: Path to the file to backup
        backup_dir: Directory to store the backup. If None, uses same directory with .bak extension.
        
    Returns:
        Path to the backup file
    """
    if backup_dir is None:
        backup_path = filepath + '.bak'
    else:
        os.makedirs(backup_dir, exist_ok=True)
        filename = os.path.basename(filepath)
        backup_path = os.path.join(backup_dir, filename + '.bak')
    
    copy_file(filepath, backup_path)
    return backup_path


def ensure_directory_exists(directory: str) -> None:
    """Ensure a directory exists, creating it if necessary.
    
    Args:
        directory: Directory path to ensure exists
    """
    os.makedirs(directory, exist_ok=True)


def is_file_empty(filepath: str) -> bool:
    """Check if a file is empty.
    
    Args:
        filepath: Path to the file
        
    Returns:
        True if file is empty, False otherwise
    """
    return os.path.getsize(filepath) == 0