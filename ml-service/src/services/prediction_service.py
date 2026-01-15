import json
import logging
from typing import Dict, Any, List, Optional
from datetime import datetime

from models.spending_predictor.model import SpendingPredictor
from models.category_classifier.model import CategoryClassifier
from models.anomaly_detector.model import AnomalyDetector
from models.budget_optimizer.model import BudgetOptimizer
from models.savings_forecaster.model import SavingsForecaster

logger = logging.getLogger(__name__)


class PredictionService:
    """Service class to handle all prediction operations."""

    def __init__(self):
        """Initialize the prediction service."""
        self.spending_predictor = None
        self.category_classifier = None
        self.anomaly_detector = None
        self.budget_optimizer = None
        self.savings_forecaster = None
        
        logger.info("PredictionService initialized")

    def load_model(self, model_type: str, model_path: str):
        """Load a trained model of specified type.
        
        Args:
            model_type: Type of model to load ('spending_predictor', 'category_classifier', etc.)
            model_path: Path to the saved model file
        """
        if model_type == "spending_predictor":
            self.spending_predictor = SpendingPredictor()
            self.spending_predictor.load(model_path)
        elif model_type == "category_classifier":
            self.category_classifier = CategoryClassifier()
            self.category_classifier.load(model_path)
        elif model_type == "anomaly_detector":
            self.anomaly_detector = AnomalyDetector()
            self.anomaly_detector.load(model_path)
        elif model_type == "budget_optimizer":
            self.budget_optimizer = BudgetOptimizer()
            self.budget_optimizer.load(model_path)
        elif model_type == "savings_forecaster":
            self.savings_forecaster = SavingsForecaster()
            self.savings_forecaster.load(model_path)
        else:
            raise ValueError(f"Unknown model type: {model_type}")

        logger.info(f"Loaded {model_type} from {model_path}")

    def predict_spending(self, user_data: Dict[str, Any]) -> Dict[str, Any]:
        """Predict future spending patterns for a user.
        
        Args:
            user_data: Dictionary containing user financial data
            
        Returns:
            Dictionary with spending predictions and confidence intervals
        """
        if not self.spending_predictor:
            raise ValueError("Spending predictor model not loaded")
        
        try:
            # Validate input data
            required_fields = ['historical_transactions', 'user_profile']
            for field in required_fields:
                if field not in user_data:
                    raise ValueError(f"Missing required field: {field}")
            
            # Prepare features for prediction
            features = self._prepare_spending_features(user_data)
            
            # Make prediction
            prediction = self.spending_predictor.predict(features)
            
            # Format result
            result = {
                "predicted_spending": float(prediction[0]),
                "confidence_interval": [float(prediction[0] * 0.95), float(prediction[0] * 1.05)],
                "timestamp": datetime.now().isoformat(),
                "model_version": getattr(self.spending_predictor, 'model_version', 'unknown')
            }
            
            logger.info(f"Spending prediction completed: {result['predicted_spending']}")
            return result
            
        except Exception as e:
            logger.error(f"Error in spending prediction: {str(e)}")
            raise

    def classify_category(self, transaction_description: str, merchant_name: str = "") -> Dict[str, Any]:
        """Classify a transaction into a spending category.
        
        Args:
            transaction_description: Description of the transaction
            merchant_name: Name of the merchant (optional)
            
        Returns:
            Dictionary with predicted category and confidence score
        """
        if not self.category_classifier:
            raise ValueError("Category classifier model not loaded")
        
        try:
            # Prepare features for prediction
            features = self._prepare_category_features(transaction_description, merchant_name)
            
            # Make prediction
            prediction = self.category_classifier.predict([features])
            probabilities = self.category_classifier.predict_proba([features])[0]
            
            # Get the predicted category and confidence
            predicted_category = prediction[0]
            confidence_score = float(max(probabilities))
            
            # Get all category probabilities
            categories = self.category_classifier.config.get('categories', [])
            category_probs = {cat: float(prob) for cat, prob in zip(categories, probabilities)}
            
            result = {
                "predicted_category": predicted_category,
                "confidence_score": confidence_score,
                "all_probabilities": category_probs,
                "timestamp": datetime.now().isoformat(),
                "model_version": getattr(self.category_classifier, 'model_version', 'unknown')
            }
            
            logger.info(f"Category classification completed: {predicted_category}")
            return result
            
        except Exception as e:
            logger.error(f"Error in category classification: {str(e)}")
            raise

    def detect_anomaly(self, transaction_data: Dict[str, Any]) -> Dict[str, Any]:
        """Detect if a transaction is anomalous.
        
        Args:
            transaction_data: Dictionary containing transaction details
            
        Returns:
            Dictionary with anomaly detection result and explanation
        """
        if not self.anomaly_detector:
            raise ValueError("Anomaly detector model not loaded")
        
        try:
            # Prepare features for prediction
            features = self._prepare_anomaly_features(transaction_data)
            
            # Make prediction
            prediction = self.anomaly_detector.predict([features])
            scores = self.anomaly_detector.decision_function([features])
            
            is_anomaly = bool(prediction[0])
            anomaly_score = float(scores[0])
            
            result = {
                "is_anomaly": is_anomaly,
                "anomaly_score": anomaly_score,
                "risk_level": self._get_risk_level(anomaly_score),
                "timestamp": datetime.now().isoformat(),
                "model_version": getattr(self.anomaly_detector, 'model_version', 'unknown')
            }
            
            if is_anomaly:
                logger.warning(f"Anomalous transaction detected: {transaction_data.get('id', 'unknown')}")
            else:
                logger.info(f"Normal transaction confirmed: {transaction_data.get('id', 'unknown')}")
                
            return result
            
        except Exception as e:
            logger.error(f"Error in anomaly detection: {str(e)}")
            raise

    def optimize_budget(self, user_financial_data: Dict[str, Any]) -> Dict[str, Any]:
        """Optimize budget allocation based on user's financial data.
        
        Args:
            user_financial_data: Dictionary containing user income, expenses, goals, etc.
            
        Returns:
            Dictionary with optimized budget recommendations
        """
        if not self.budget_optimizer:
            raise ValueError("Budget optimizer model not loaded")
        
        try:
            # Prepare features for prediction
            features = self._prepare_budget_features(user_financial_data)
            
            # Make prediction
            recommendation = self.budget_optimizer.optimize_budget(features)
            
            result = {
                "recommended_budget": recommendation,
                "savings_potential": self._calculate_savings_potential(recommendation),
                "timestamp": datetime.now().isoformat(),
                "model_version": getattr(self.budget_optimizer, 'model_version', 'unknown')
            }
            
            logger.info(f"Budget optimization completed")
            return result
            
        except Exception as e:
            logger.error(f"Error in budget optimization: {str(e)}")
            raise

    def forecast_savings(self, user_data: Dict[str, Any]) -> Dict[str, Any]:
        """Forecast future savings based on user's financial habits.
        
        Args:
            user_data: Dictionary containing user financial history and goals
            
        Returns:
            Dictionary with savings forecast and timeline
        """
        if not self.savings_forecaster:
            raise ValueError("Savings forecaster model not loaded")
        
        try:
            # Prepare features for prediction
            features = self._prepare_savings_features(user_data)
            
            # Make prediction
            forecast = self.savings_forecaster.forecast(features)
            
            result = {
                "forecasted_savings": forecast,
                "timeline_months": len(forecast) if isinstance(forecast, list) else 12,
                "probability_of_goal_achievement": self._calculate_goal_probability(forecast, user_data),
                "timestamp": datetime.now().isoformat(),
                "model_version": getattr(self.savings_forecaster, 'model_version', 'unknown')
            }
            
            logger.info(f"Savings forecast completed")
            return result
            
        except Exception as e:
            logger.error(f"Error in savings forecasting: {str(e)}")
            raise

    def _prepare_spending_features(self, user_data: Dict[str, Any]) -> List[float]:
        """Prepare features for spending prediction."""
        # This is a simplified implementation - in practice, this would involve
        # more complex feature engineering based on historical transactions
        features = []
        
        # Extract relevant features from user data
        historical_transactions = user_data.get('historical_transactions', [])
        user_profile = user_data.get('user_profile', {})
        
        # Add temporal features
        current_month = datetime.now().month
        current_day_of_week = datetime.now().weekday()
        current_day_of_month = datetime.now().day
        current_quarter = (datetime.now().month - 1) // 3 + 1
        
        features.extend([current_month, current_day_of_week, current_day_of_month, current_quarter])
        
        # Add aggregate features from historical data
        if historical_transactions:
            recent_transactions = historical_transactions[-10:]  # Last 10 transactions
            avg_amount = sum(t.get('amount', 0) for t in recent_transactions) / len(recent_transactions)
            features.append(avg_amount)
        else:
            features.append(0.0)
        
        # Add encoded categorical features (simplified)
        features.append(hash(user_profile.get('primary_category', 'other')) % 1000)
        features.append(hash(user_profile.get('merchant', 'unknown')) % 1000)
        
        # Add derived features
        features.append(user_data.get('days_since_last_transaction', 1))
        features.append(user_data.get('avg_monthly_spending', 0.0))
        features.append(user_data.get('spending_trend', 0.0))
        features.append(user_data.get('seasonality_factor', 1.0))
        
        return features

    def _prepare_category_features(self, description: str, merchant: str) -> str:
        """Prepare features for category classification."""
        # Combine description and merchant for text processing
        combined_text = f"{description} {merchant}".strip()
        return combined_text

    def _prepare_anomaly_features(self, transaction_data: Dict[str, Any]) -> List[float]:
        """Prepare features for anomaly detection."""
        features = []
        
        # Add numerical features
        features.append(transaction_data.get('amount', 0.0))
        
        # Add temporal features
        timestamp = transaction_data.get('timestamp', datetime.now())
        if isinstance(timestamp, str):
            timestamp = datetime.fromisoformat(timestamp.replace('Z', '+00:00'))
        
        features.append(timestamp.weekday())  # day of week
        features.append(timestamp.hour)       # hour
        
        # Add encoded categorical features
        features.append(hash(transaction_data.get('merchant', 'unknown')) % 1000)
        
        # Add behavioral features
        features.append(transaction_data.get('days_since_last_transaction', 1))
        features.append(transaction_data.get('amount_vs_user_avg', 1.0))
        features.append(transaction_data.get('rolling_avg_amount', 0.0))
        features.append(transaction_data.get('transaction_frequency', 1.0))
        
        return features

    def _prepare_budget_features(self, user_financial_data: Dict[str, Any]) -> Dict[str, Any]:
        """Prepare features for budget optimization."""
        return user_financial_data

    def _prepare_savings_features(self, user_data: Dict[str, Any]) -> Dict[str, Any]:
        """Prepare features for savings forecasting."""
        return user_data

    def _get_risk_level(self, anomaly_score: float) -> str:
        """Convert anomaly score to risk level."""
        if anomaly_score > 0.8:
            return "high"
        elif anomaly_score > 0.5:
            return "medium"
        else:
            return "low"

    def _calculate_savings_potential(self, budget_recommendation: Dict[str, float]) -> float:
        """Calculate potential savings from budget recommendation."""
        # Simplified calculation - in practice, this would be more complex
        return sum(budget_recommendation.values())

    def _calculate_goal_probability(self, forecast: List[float], user_data: Dict[str, Any]) -> float:
        """Calculate probability of achieving savings goal."""
        # Simplified calculation - in practice, this would use statistical models
        return 0.85  # Placeholder