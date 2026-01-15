import time
import threading
from typing import Dict, Any, Optional, List
from datetime import datetime
import json
import os
import psutil
from collections import defaultdict, deque
from dataclasses import dataclass
import statistics


@dataclass
class MetricPoint:
    """Represents a single metric measurement."""
    timestamp: datetime
    value: float
    tags: Dict[str, str]
    metric_type: str


class MetricsCollector:
    """Collects and stores various system and model metrics."""
    
    def __init__(self, storage_path: str = "./metrics_data", max_points: int = 10000):
        """Initialize the metrics collector.
        
        Args:
            storage_path: Path to store collected metrics
            max_points: Maximum number of metric points to keep in memory
        """
        self.storage_path = storage_path
        self.max_points = max_points
        self.metrics_data = defaultdict(lambda: deque(maxlen=max_points))
        self.lock = threading.Lock()
        self.system_monitoring = False
        self.monitoring_thread = None
        
        # Create storage directory
        os.makedirs(self.storage_path, exist_ok=True)
        
        print(f"MetricsCollector initialized with storage at {storage_path}")
    
    def collect_metric(self, name: str, value: float, tags: Optional[Dict[str, str]] = None, 
                      metric_type: str = "gauge") -> None:
        """Collect a single metric point.
        
        Args:
            name: Name of the metric
            value: Value of the metric
            tags: Optional tags to attach to the metric
            metric_type: Type of metric ('gauge', 'counter', 'histogram', 'timer')
        """
        with self.lock:
            metric_point = MetricPoint(
                timestamp=datetime.utcnow(),
                value=value,
                tags=tags or {},
                metric_type=metric_type
            )
            self.metrics_data[name].append(metric_point)
    
    def collect_system_metrics(self) -> None:
        """Collect system-level metrics like CPU, memory, disk usage."""
        timestamp = datetime.utcnow()
        
        # CPU metrics
        cpu_percent = psutil.cpu_percent(interval=1)
        cpu_count = psutil.cpu_count()
        self.collect_metric("system.cpu.percent", cpu_percent, {"unit": "percent"})
        self.collect_metric("system.cpu.count", cpu_count, {"unit": "cores"})
        
        # Memory metrics
        memory = psutil.virtual_memory()
        self.collect_metric("system.memory.percent", memory.percent, {"unit": "percent"})
        self.collect_metric("system.memory.used", memory.used, {"unit": "bytes"})
        self.collect_metric("system.memory.available", memory.available, {"unit": "bytes"})
        self.collect_metric("system.memory.total", memory.total, {"unit": "bytes"})
        
        # Disk metrics
        disk = psutil.disk_usage('/')
        self.collect_metric("system.disk.percent", disk.percent, {"unit": "percent"})
        self.collect_metric("system.disk.used", disk.used, {"unit": "bytes"})
        self.collect_metric("system.disk.total", disk.total, {"unit": "bytes"})
        
        # Process metrics
        process = psutil.Process()
        self.collect_metric("process.memory.percent", process.memory_percent(), {"unit": "percent"})
        self.collect_metric("process.cpu.percent", process.cpu_percent(), {"unit": "percent"})
        
        print(f"System metrics collected at {timestamp}")
    
    def collect_model_performance_metrics(self, model_name: str, metrics: Dict[str, float]) -> None:
        """Collect model-specific performance metrics.
        
        Args:
            model_name: Name of the model
            metrics: Dictionary of metric names and values
        """
        for metric_name, metric_value in metrics.items():
            tags = {"model": model_name}
            self.collect_metric(f"model.{model_name}.{metric_name}", metric_value, tags)
    
    def get_latest_value(self, name: str) -> Optional[MetricPoint]:
        """Get the latest value for a specific metric.
        
        Args:
            name: Name of the metric
            
        Returns:
            Latest MetricPoint or None if metric doesn't exist
        """
        with self.lock:
            if name in self.metrics_data and len(self.metrics_data[name]) > 0:
                return self.metrics_data[name][-1]
            return None
    
    def get_metric_series(self, name: str, limit: Optional[int] = None) -> List[MetricPoint]:
        """Get a time series of values for a specific metric.
        
        Args:
            name: Name of the metric
            limit: Maximum number of points to return (None for all)
            
        Returns:
            List of MetricPoints
        """
        with self.lock:
            if name not in self.metrics_data:
                return []
            
            data = list(self.metrics_data[name])
            if limit:
                return data[-limit:]
            return data
    
    def get_aggregated_metrics(self, name: str, window_minutes: int = 60) -> Dict[str, float]:
        """Get aggregated metrics for a specific time window.
        
        Args:
            name: Name of the metric
            window_minutes: Time window in minutes
            
        Returns:
            Dictionary with aggregated metrics (min, max, mean, median, std)
        """
        with self.lock:
            if name not in self.metrics_data:
                return {}
            
            cutoff_time = datetime.utcnow().timestamp() - (window_minutes * 60)
            recent_data = [
                mp for mp in self.metrics_data[name] 
                if mp.timestamp.timestamp() >= cutoff_time
            ]
            
            if not recent_data:
                return {}
            
            values = [mp.value for mp in recent_data]
            
            return {
                "min": min(values),
                "max": max(values),
                "mean": statistics.mean(values),
                "median": statistics.median(values),
                "std": statistics.stdev(values) if len(values) > 1 else 0.0,
                "count": len(values),
                "start_time": recent_data[0].timestamp.isoformat(),
                "end_time": recent_data[-1].timestamp.isoformat()
            }
    
    def get_all_metric_names(self) -> List[str]:
        """Get all metric names currently being tracked.
        
        Returns:
            List of metric names
        """
        with self.lock:
            return list(self.metrics_data.keys())
    
    def start_system_monitoring(self, interval: int = 60) -> None:
        """Start continuous system monitoring in a separate thread.
        
        Args:
            interval: Interval in seconds between metric collections
        """
        if self.system_monitoring:
            print("System monitoring is already running")
            return
        
        self.system_monitoring = True
        
        def monitor_loop():
            while self.system_monitoring:
                try:
                    self.collect_system_metrics()
                    time.sleep(interval)
                except Exception as e:
                    print(f"Error collecting system metrics: {e}")
                    time.sleep(interval)
        
        self.monitoring_thread = threading.Thread(target=monitor_loop, daemon=True)
        self.monitoring_thread.start()
        print(f"Started system monitoring with {interval}s interval")
    
    def stop_system_monitoring(self) -> None:
        """Stop the system monitoring thread."""
        self.system_monitoring = False
        if self.monitoring_thread:
            self.monitoring_thread.join(timeout=2)
        print("Stopped system monitoring")
    
    def export_metrics(self, filename: str, metric_filter: Optional[str] = None) -> str:
        """Export metrics to a JSON file.
        
        Args:
            filename: Name of the file to export to
            metric_filter: Optional filter for metric names (partial match)
            
        Returns:
            Path to the exported file
        """
        export_data = {}
        
        with self.lock:
            for name, points in self.metrics_data.items():
                if metric_filter is None or metric_filter in name:
                    export_data[name] = [
                        {
                            "timestamp": point.timestamp.isoformat(),
                            "value": point.value,
                            "tags": point.tags,
                            "metric_type": point.metric_type
                        }
                        for point in points
                    ]
        
        filepath = os.path.join(self.storage_path, filename)
        with open(filepath, 'w') as f:
            json.dump(export_data, f, indent=2, default=str)
        
        print(f"Exported metrics to {filepath}")
        return filepath
    
    def import_metrics(self, filename: str) -> None:
        """Import metrics from a JSON file.
        
        Args:
            filename: Name of the file to import from
        """
        filepath = os.path.join(self.storage_path, filename)
        if not os.path.exists(filepath):
            raise FileNotFoundError(f"Metrics file not found: {filepath}")
        
        with open(filepath, 'r') as f:
            import_data = json.load(f)
        
        with self.lock:
            for name, points in import_data.items():
                for point_data in points:
                    metric_point = MetricPoint(
                        timestamp=datetime.fromisoformat(point_data["timestamp"]),
                        value=point_data["value"],
                        tags=point_data["tags"],
                        metric_type=point_data["metric_type"]
                    )
                    self.metrics_data[name].append(metric_point)
        
        print(f"Imported metrics from {filepath}")
    
    def clear_metrics(self, name: Optional[str] = None) -> None:
        """Clear stored metrics.
        
        Args:
            name: Specific metric name to clear (None to clear all)
        """
        with self.lock:
            if name:
                if name in self.metrics_data:
                    del self.metrics_data[name]
                    print(f"Cleared metrics for {name}")
            else:
                self.metrics_data.clear()
                print("Cleared all metrics")
    
    def get_system_health_status(self) -> Dict[str, Any]:
        """Get overall system health status based on collected metrics.
        
        Returns:
            Dictionary with health status information
        """
        cpu_metric = self.get_latest_value("system.cpu.percent")
        memory_metric = self.get_latest_value("system.memory.percent")
        
        health_status = {
            "overall_status": "healthy",
            "checks": {},
            "timestamp": datetime.utcnow().isoformat()
        }
        
        if cpu_metric:
            cpu_percent = cpu_metric.value
            health_status["checks"]["cpu"] = {
                "value": cpu_percent,
                "unit": "percent",
                "status": "warning" if cpu_percent > 80 else "critical" if cpu_percent > 95 else "healthy"
            }
            
            if cpu_percent > 95:
                health_status["overall_status"] = "critical"
            elif cpu_percent > 80 and health_status["overall_status"] == "healthy":
                health_status["overall_status"] = "warning"
        
        if memory_metric:
            memory_percent = memory_metric.value
            health_status["checks"]["memory"] = {
                "value": memory_percent,
                "unit": "percent",
                "status": "warning" if memory_percent > 85 else "critical" if memory_percent > 95 else "healthy"
            }
            
            if memory_percent > 95:
                health_status["overall_status"] = "critical"
            elif memory_percent > 85 and health_status["overall_status"] == "healthy":
                health_status["overall_status"] = "warning"
        
        return health_status