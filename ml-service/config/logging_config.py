"""Logging configuration for ML Service.

This module provides structured logging with JSON formatting for production
and human-readable formatting for development.
"""

import logging
import sys
from pathlib import Path
from typing import Optional

from pythonjsonlogger import jsonlogger

from config.settings import get_settings


class CustomJsonFormatter(jsonlogger.JsonFormatter):
    """Custom JSON formatter with additional fields."""
    
    def add_fields(self, log_record, record, message_dict):
        """Add custom fields to log records."""
        super().add_fields(log_record, record, message_dict)
        
        # Add standard fields
        log_record['level'] = record.levelname
        log_record['logger'] = record.name
        log_record['timestamp'] = self.formatTime(record, self.datefmt)
        
        # Add application context
        settings = get_settings()
        log_record['app_name'] = settings.app_name
        log_record['app_version'] = settings.app_version
        log_record['environment'] = settings.app_env
        
        # Add source location
        log_record['file'] = record.filename
        log_record['line'] = record.lineno
        log_record['function'] = record.funcName


def setup_logging(
    log_level: Optional[str] = None,
    log_format: Optional[str] = None,
    log_file: Optional[Path] = None
) -> None:
    """Set up application logging.
    
    Args:
        log_level: Logging level (DEBUG, INFO, WARNING, ERROR, CRITICAL)
        log_format: Log format ('json' or 'text')
        log_file: Optional path to log file
    """
    settings = get_settings()
    
    # Use provided values or fall back to settings
    log_level = log_level or settings.log_level
    log_format = log_format or settings.log_format
    log_file = log_file or settings.log_file
    
    # Set root logger level
    root_logger = logging.getLogger()
    root_logger.setLevel(getattr(logging, log_level.upper()))
    
    # Remove existing handlers
    root_logger.handlers.clear()
    
    # Console handler
    console_handler = logging.StreamHandler(sys.stdout)
    console_handler.setLevel(getattr(logging, log_level.upper()))
    
    # Set formatter based on format preference
    if log_format == "json":
        formatter = CustomJsonFormatter(
            fmt='%(timestamp)s %(level)s %(name)s %(message)s',
            datefmt='%Y-%m-%d %H:%M:%S'
        )
    else:
        # Human-readable format for development
        formatter = logging.Formatter(
            fmt='%(asctime)s - %(name)s - %(levelname)s - %(message)s',
            datefmt='%Y-%m-%d %H:%M:%S'
        )
    
    console_handler.setFormatter(formatter)
    root_logger.addHandler(console_handler)
    
    # File handler (optional)
    if log_file:
        log_file = Path(log_file)
        log_file.parent.mkdir(parents=True, exist_ok=True)
        
        file_handler = logging.FileHandler(log_file)
        file_handler.setLevel(getattr(logging, log_level.upper()))
        file_handler.setFormatter(formatter)
        root_logger.addHandler(file_handler)
    
    # Configure third-party loggers
    logging.getLogger("uvicorn").setLevel(logging.WARNING)
    logging.getLogger("uvicorn.access").setLevel(logging.WARNING)
    logging.getLogger("fastapi").setLevel(logging.INFO)
    logging.getLogger("sqlalchemy.engine").setLevel(logging.WARNING)
    
    # Log startup message
    logger = logging.getLogger(__name__)
    logger.info(
        f"Logging configured: level={log_level}, format={log_format}, "
        f"environment={settings.app_env}"
    )


def get_logger(name: str) -> logging.Logger:
    """Get a logger instance with the given name.
    
    Args:
        name: Logger name (typically __name__)
        
    Returns:
        logging.Logger: Configured logger instance
    """
    return logging.getLogger(name)


class LoggerMixin:
    """Mixin class to add logging capability to any class."""
    
    @property
    def logger(self) -> logging.Logger:
        """Get logger for this class."""
        if not hasattr(self, '_logger'):
            self._logger = get_logger(self.__class__.__name__)
        return self._logger


# Context manager for temporarily changing log level
class TemporaryLogLevel:
    """Context manager to temporarily change log level.
    
    Example:
        with TemporaryLogLevel('DEBUG'):
            # Code here will have DEBUG logging
            pass
    """
    
    def __init__(self, level: str, logger_name: Optional[str] = None):
        """Initialize temporary log level context.
        
        Args:
            level: Log level to set
            logger_name: Optional logger name (defaults to root logger)
        """
        self.level = level
        self.logger = logging.getLogger(logger_name)
        self.original_level = None
    
    def __enter__(self):
        """Enter context and change log level."""
        self.original_level = self.logger.level
        self.logger.setLevel(getattr(logging, self.level.upper()))
        return self
    
    def __exit__(self, exc_type, exc_val, exc_tb):
        """Exit context and restore original log level."""
        self.logger.setLevel(self.original_level)


# Decorators for logging
def log_function_call(logger: Optional[logging.Logger] = None):
    """Decorator to log function calls with arguments and results.
    
    Args:
        logger: Optional logger instance
        
    Example:
        @log_function_call()
        def my_function(x, y):
            return x + y
    """
    def decorator(func):
        nonlocal logger
        if logger is None:
            logger = get_logger(func.__module__)
        
        def wrapper(*args, **kwargs):
            logger.debug(
                f"Calling {func.__name__}",
                extra={
                    'function': func.__name__,
                    'args': str(args),
                    'kwargs': str(kwargs)
                }
            )
            try:
                result = func(*args, **kwargs)
                logger.debug(
                    f"Completed {func.__name__}",
                    extra={
                        'function': func.__name__,
                        'result': str(result)
                    }
                )
                return result
            except Exception as e:
                logger.error(
                    f"Error in {func.__name__}: {str(e)}",
                    extra={
                        'function': func.__name__,
                        'error': str(e)
                    },
                    exc_info=True
                )
                raise
        
        return wrapper
    return decorator


def log_exceptions(logger: Optional[logging.Logger] = None):
    """Decorator to log exceptions with full traceback.
    
    Args:
        logger: Optional logger instance
        
    Example:
        @log_exceptions()
        def my_function():
            raise ValueError("Something went wrong")
    """
    def decorator(func):
        nonlocal logger
        if logger is None:
            logger = get_logger(func.__module__)
        
        def wrapper(*args, **kwargs):
            try:
                return func(*args, **kwargs)
            except Exception as e:
                logger.exception(
                    f"Exception in {func.__name__}: {str(e)}",
                    extra={
                        'function': func.__name__,
                        'exception_type': type(e).__name__
                    }
                )
                raise
        
        return wrapper
    return decorator


# Utility functions for structured logging
def log_metric(logger: logging.Logger, metric_name: str, value: float, **kwargs):
    """Log a metric with structured data.
    
    Args:
        logger: Logger instance
        metric_name: Name of the metric
        value: Metric value
        **kwargs: Additional context
    """
    logger.info(
        f"Metric: {metric_name}",
        extra={
            'metric_name': metric_name,
            'metric_value': value,
            **kwargs
        }
    )


def log_performance(logger: logging.Logger, operation: str, duration: float, **kwargs):
    """Log performance metrics.
    
    Args:
        logger: Logger instance
        operation: Name of the operation
        duration: Duration in seconds
        **kwargs: Additional context
    """
    logger.info(
        f"Performance: {operation}",
        extra={
            'operation': operation,
            'duration_seconds': duration,
            **kwargs
        }
    )


def log_api_request(
    logger: logging.Logger,
    method: str,
    path: str,
    status_code: int,
    duration: float,
    **kwargs
):
    """Log API request with structured data.
    
    Args:
        logger: Logger instance
        method: HTTP method
        path: Request path
        status_code: Response status code
        duration: Request duration in seconds
        **kwargs: Additional context
    """
    logger.info(
        f"API Request: {method} {path}",
        extra={
            'http_method': method,
            'path': path,
            'status_code': status_code,
            'duration_seconds': duration,
            **kwargs
        }
    )