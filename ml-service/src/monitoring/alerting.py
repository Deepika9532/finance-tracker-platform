import smtplib
import asyncio
from datetime import datetime, timedelta
from typing import Dict, List, Optional, Callable, Any
from dataclasses import dataclass
from enum import Enum
import logging
import json
import os
from email.mime.text import MIMEText
from email.mime.multipart import MIMEMultipart
import requests
from threading import Thread
import time


class AlertSeverity(Enum):
    """Enumeration for alert severity levels."""
    LOW = "low"
    MEDIUM = "medium"
    HIGH = "high"
    CRITICAL = "critical"


class AlertType(Enum):
    """Enumeration for alert types."""
    PERFORMANCE_DEGRADATION = "performance_degradation"
    ANOMALY_DETECTION = "anomaly_detection"
    SYSTEM_HEALTH = "system_health"
    DATA_DRIFT = "data_drift"
    MODEL_DRIFT = "model_drift"
    THRESHOLD_CROSSED = "threshold_crossed"
    TRAINING_FAILED = "training_failed"
    INFERENCE_ERROR = "inference_error"


@dataclass
class Alert:
    """Represents an alert with all relevant information."""
    alert_id: str
    alert_type: AlertType
    severity: AlertSeverity
    title: str
    description: str
    timestamp: datetime
    model_name: Optional[str] = None
    metric_name: Optional[str] = None
    current_value: Optional[float] = None
    threshold_value: Optional[float] = None
    details: Optional[Dict[str, Any]] = None
    resolved: bool = False
    resolved_at: Optional[datetime] = None


class AlertManager:
    """Manages alerts for the ML system."""
    
    def __init__(self, config: Optional[Dict[str, Any]] = None):
        """Initialize the alert manager.
        
        Args:
            config: Configuration dictionary for alerting system
        """
        self.config = config or {}
        self.alerts = []
        self.active_alerts = []
        self.alert_handlers = []
        self.notification_channels = []
        self.rules = []
        
        # Setup logging
        self.logger = logging.getLogger(__name__)
        
        # Load configuration
        self.smtp_server = self.config.get("smtp_server", "localhost")
        self.smtp_port = self.config.get("smtp_port", 587)
        self.email_username = self.config.get("email_username", "")
        self.email_password = self.config.get("email_password", "")
        self.sender_email = self.config.get("sender_email", "")
        self.recipient_emails = self.config.get("recipient_emails", [])
        
        # Webhook configuration
        self.webhooks = self.config.get("webhooks", [])
        
        print("AlertManager initialized")
    
    def add_notification_channel(self, channel_type: str, config: Dict[str, Any]) -> None:
        """Add a notification channel.
        
        Args:
            channel_type: Type of notification channel ('email', 'webhook', 'slack', 'pagerduty')
            config: Configuration for the notification channel
        """
        channel = {
            "type": channel_type,
            "config": config
        }
        self.notification_channels.append(channel)
        print(f"Added notification channel: {channel_type}")
    
    def add_alert_rule(self, rule: Dict[str, Any]) -> None:
        """Add an alert rule.
        
        Args:
            rule: Rule definition with conditions and actions
        """
        self.rules.append(rule)
        print(f"Added alert rule: {rule.get('name', 'unnamed')}")
    
    def trigger_alert(self, alert_type: AlertType, severity: AlertSeverity, title: str, 
                     description: str, model_name: Optional[str] = None, 
                     metric_name: Optional[str] = None, current_value: Optional[float] = None,
                     threshold_value: Optional[float] = None, details: Optional[Dict[str, Any]] = None) -> Alert:
        """Trigger an alert.
        
        Args:
            alert_type: Type of alert
            severity: Severity level
            title: Alert title
            description: Detailed description
            model_name: Associated model name
            metric_name: Associated metric name
            current_value: Current metric value
            threshold_value: Threshold value
            details: Additional details
            
        Returns:
            Created Alert object
        """
        import uuid
        alert_id = str(uuid.uuid4())
        
        alert = Alert(
            alert_id=alert_id,
            alert_type=alert_type,
            severity=severity,
            title=title,
            description=description,
            timestamp=datetime.utcnow(),
            model_name=model_name,
            metric_name=metric_name,
            current_value=current_value,
            threshold_value=threshold_value,
            details=details or {}
        )
        
        self.alerts.append(alert)
        self.active_alerts.append(alert)
        
        # Log the alert
        self.logger.warning(f"ALERT [{severity.value.upper()}]: {title} - {description}")
        
        # Send notifications
        self._send_notifications(alert)
        
        # Execute alert handlers
        self._execute_alert_handlers(alert)
        
        print(f"Triggered alert: {title} (ID: {alert_id})")
        return alert
    
    def resolve_alert(self, alert_id: str, resolution_notes: Optional[str] = None) -> bool:
        """Resolve an active alert.
        
        Args:
            alert_id: ID of the alert to resolve
            resolution_notes: Optional notes about resolution
            
        Returns:
            True if alert was resolved, False otherwise
        """
        for alert in self.active_alerts:
            if alert.alert_id == alert_id:
                alert.resolved = True
                alert.resolved_at = datetime.utcnow()
                if resolution_notes:
                    if not alert.details:
                        alert.details = {}
                    alert.details["resolution_notes"] = resolution_notes
                
                # Remove from active alerts
                self.active_alerts.remove(alert)
                
                # Log resolution
                self.logger.info(f"Resolved alert: {alert.title} (ID: {alert_id})")
                print(f"Resolved alert: {alert_id}")
                return True
        
        return False
    
    def get_active_alerts(self) -> List[Alert]:
        """Get all active alerts.
        
        Returns:
            List of active Alert objects
        """
        return self.active_alerts.copy()
    
    def get_alerts_by_type(self, alert_type: AlertType) -> List[Alert]:
        """Get alerts of a specific type.
        
        Args:
            alert_type: Type of alerts to retrieve
            
        Returns:
            List of Alert objects
        """
        return [alert for alert in self.alerts if alert.alert_type == alert_type]
    
    def get_alerts_by_severity(self, severity: AlertSeverity) -> List[Alert]:
        """Get alerts of a specific severity.
        
        Args:
            severity: Severity level to retrieve
            
        Returns:
            List of Alert objects
        """
        return [alert for alert in self.alerts if alert.severity == severity]
    
    def get_alerts_by_model(self, model_name: str) -> List[Alert]:
        """Get alerts for a specific model.
        
        Args:
            model_name: Name of the model
            
        Returns:
            List of Alert objects
        """
        return [alert for alert in self.alerts if alert.model_name == model_name]
    
    def get_alert_summary(self) -> Dict[str, Any]:
        """Get a summary of alerts.
        
        Returns:
            Dictionary with alert summary information
        """
        total_alerts = len(self.alerts)
        active_alerts = len(self.active_alerts)
        
        # Count by type
        type_counts = {}
        for alert_type in AlertType:
            type_counts[alert_type.value] = len(self.get_alerts_by_type(alert_type))
        
        # Count by severity
        severity_counts = {}
        for severity in AlertSeverity:
            severity_counts[severity.value] = len(self.get_alerts_by_severity(severity))
        
        # Count by status
        resolved_alerts = total_alerts - active_alerts
        
        return {
            "total_alerts": total_alerts,
            "active_alerts": active_alerts,
            "resolved_alerts": resolved_alerts,
            "alerts_by_type": type_counts,
            "alerts_by_severity": severity_counts,
            "last_updated": datetime.utcnow().isoformat()
        }
    
    def add_alert_handler(self, handler: Callable[[Alert], None]) -> None:
        """Add an alert handler function.
        
        Args:
            handler: Function to handle alerts
        """
        self.alert_handlers.append(handler)
        print(f"Added alert handler: {handler.__name__}")
    
    def _send_notifications(self, alert: Alert) -> None:
        """Send notifications for an alert using configured channels.
        
        Args:
            alert: Alert to send notifications for
        """
        # Prepare notification content
        subject = f"[{alert.severity.value.upper()}] {alert.title}"
        body = self._format_alert_message(alert)
        
        # Send via different channels
        for channel in self.notification_channels:
            try:
                if channel["type"] == "email":
                    self._send_email_notification(subject, body, channel["config"])
                elif channel["type"] == "webhook":
                    self._send_webhook_notification(alert, channel["config"])
                elif channel["type"] == "slack":
                    self._send_slack_notification(alert, channel["config"])
            except Exception as e:
                self.logger.error(f"Failed to send notification via {channel['type']}: {e}")
    
    def _format_alert_message(self, alert: Alert) -> str:
        """Format an alert message for notification.
        
        Args:
            alert: Alert to format
            
        Returns:
            Formatted message string
        """
        message = f"""
Alert: {alert.title}
Type: {alert.alert_type.value}
Severity: {alert.severity.value}
Description: {alert.description}
Timestamp: {alert.timestamp.isoformat()}
Model: {alert.model_name or 'N/A'}
Metric: {alert.metric_name or 'N/A'}
Current Value: {alert.current_value or 'N/A'}
Threshold: {alert.threshold_value or 'N/A'}

Details:
{json.dumps(alert.details, indent=2, default=str)}
        """
        return message.strip()
    
    def _send_email_notification(self, subject: str, body: str, config: Dict[str, Any]) -> None:
        """Send an email notification.
        
        Args:
            subject: Email subject
            body: Email body
            config: Email configuration
        """
        recipients = config.get("recipients", self.recipient_emails)
        smtp_server = config.get("smtp_server", self.smtp_server)
        smtp_port = config.get("smtp_port", self.smtp_port)
        username = config.get("username", self.email_username)
        password = config.get("password", self.email_password)
        sender = config.get("sender", self.sender_email)
        
        if not recipients or not sender:
            self.logger.warning("Email notification skipped: missing recipient or sender")
            return
        
        msg = MIMEMultipart()
        msg['From'] = sender
        msg['To'] = ", ".join(recipients)
        msg['Subject'] = subject
        
        msg.attach(MIMEText(body, 'plain'))
        
        try:
            server = smtplib.SMTP(smtp_server, smtp_port)
            server.starttls()
            server.login(username, password)
            text = msg.as_string()
            server.sendmail(sender, recipients, text)
            server.quit()
            self.logger.info(f"Email notification sent to {recipients}")
        except Exception as e:
            self.logger.error(f"Failed to send email notification: {e}")
    
    def _send_webhook_notification(self, alert: Alert, config: Dict[str, Any]) -> None:
        """Send a webhook notification.
        
        Args:
            alert: Alert to send
            config: Webhook configuration
        """
        url = config.get("url")
        headers = config.get("headers", {})
        
        if not url:
            self.logger.warning("Webhook notification skipped: missing URL")
            return
        
        payload = {
            "alert_id": alert.alert_id,
            "title": alert.title,
            "type": alert.alert_type.value,
            "severity": alert.severity.value,
            "description": alert.description,
            "timestamp": alert.timestamp.isoformat(),
            "model_name": alert.model_name,
            "metric_name": alert.metric_name,
            "current_value": alert.current_value,
            "threshold_value": alert.threshold_value,
            "details": alert.details
        }
        
        try:
            response = requests.post(url, json=payload, headers=headers, timeout=10)
            if response.status_code == 200:
                self.logger.info(f"Webhook notification sent to {url}")
            else:
                self.logger.error(f"Webhook notification failed: {response.status_code}")
        except Exception as e:
            self.logger.error(f"Failed to send webhook notification: {e}")
    
    def _send_slack_notification(self, alert: Alert, config: Dict[str, Any]) -> None:
        """Send a Slack notification.
        
        Args:
            alert: Alert to send
            config: Slack configuration
        """
        webhook_url = config.get("webhook_url")
        
        if not webhook_url:
            self.logger.warning("Slack notification skipped: missing webhook URL")
            return
        
        # Format message for Slack
        slack_message = {
            "text": f":warning: *[{alert.severity.value.upper()}] {alert.title}*",
            "blocks": [
                {
                    "type": "section",
                    "text": {
                        "type": "mrkdwn",
                        "text": f"*Alert:* {alert.title}\n*Type:* {alert.alert_type.value}\n*Severity:* {alert.severity.value}\n*Description:* {alert.description}"
                    }
                },
                {
                    "type": "context",
                    "elements": [
                        {
                            "type": "mrkdwn",
                            "text": f"Model: {alert.model_name or 'N/A'} | Metric: {alert.metric_name or 'N/A'} | Time: {alert.timestamp.strftime('%Y-%m-%d %H:%M:%S UTC')}"
                        }
                    ]
                }
            ]
        }
        
        try:
            response = requests.post(webhook_url, json=slack_message, timeout=10)
            if response.status_code == 200:
                self.logger.info("Slack notification sent")
            else:
                self.logger.error(f"Slack notification failed: {response.status_code}")
        except Exception as e:
            self.logger.error(f"Failed to send Slack notification: {e}")
    
    def _execute_alert_handlers(self, alert: Alert) -> None:
        """Execute registered alert handlers.
        
        Args:
            alert: Alert to process
        """
        for handler in self.alert_handlers:
            try:
                # Run handler in separate thread to avoid blocking
                thread = Thread(target=handler, args=(alert,))
                thread.daemon = True
                thread.start()
            except Exception as e:
                self.logger.error(f"Alert handler failed: {e}")
    
    def check_threshold_alerts(self, metric_name: str, current_value: float, 
                              threshold_config: Dict[str, Any]) -> Optional[Alert]:
        """Check if a metric crosses any configured thresholds.
        
        Args:
            metric_name: Name of the metric
            current_value: Current value of the metric
            threshold_config: Configuration for thresholds
            
        Returns:
            Triggered Alert if threshold crossed, None otherwise
        """
        for condition in threshold_config.get("conditions", []):
            threshold_value = condition["threshold"]
            operator = condition["operator"]  # 'gt', 'lt', 'ge', 'le', 'eq', 'ne'
            severity = AlertSeverity(condition.get("severity", "medium"))
            alert_type = AlertType.THRESHOLD_CROSSED
            
            # Check if condition is met
            condition_met = False
            if operator == "gt":
                condition_met = current_value > threshold_value
            elif operator == "lt":
                condition_met = current_value < threshold_value
            elif operator == "ge":
                condition_met = current_value >= threshold_value
            elif operator == "le":
                condition_met = current_value <= threshold_value
            elif operator == "eq":
                condition_met = current_value == threshold_value
            elif operator == "ne":
                condition_met = current_value != threshold_value
            
            if condition_met:
                title = f"Threshold Crossed: {metric_name}"
                description = f"The metric '{metric_name}' has crossed the threshold of {threshold_value} with current value {current_value}"
                
                return self.trigger_alert(
                    alert_type=alert_type,
                    severity=severity,
                    title=title,
                    description=description,
                    metric_name=metric_name,
                    current_value=current_value,
                    threshold_value=threshold_value,
                    details={
                        "condition": condition,
                        "operator": operator
                    }
                )
        
        return None
    
    def cleanup_resolved_alerts(self, retention_hours: int = 24) -> int:
        """Clean up resolved alerts older than specified hours.
        
        Args:
            retention_hours: Number of hours to retain resolved alerts
            
        Returns:
            Number of alerts cleaned up
        """
        cutoff_time = datetime.utcnow() - timedelta(hours=retention_hours)
        original_count = len(self.alerts)
        
        # Filter out old resolved alerts
        self.alerts = [
            alert for alert in self.alerts 
            if not alert.resolved or alert.resolved_at is None or alert.resolved_at > cutoff_time
        ]
        
        cleaned_count = original_count - len(self.alerts)
        print(f"Cleaned up {cleaned_count} old resolved alerts")
        return cleaned_count