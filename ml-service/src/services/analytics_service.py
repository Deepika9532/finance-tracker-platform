import json
import logging
import pandas as pd
from typing import Dict, Any, List, Optional
from datetime import datetime, timedelta
from collections import defaultdict
import numpy as np

from models.spending_predictor.model import SpendingPredictor
from models.category_classifier.model import CategoryClassifier
from models.anomaly_detector.model import AnomalyDetector
from models.budget_optimizer.model import BudgetOptimizer
from models.savings_forecaster.model import SavingsForecaster

logger = logging.getLogger(__name__)


class AnalyticsService:
    """Service class to handle all data analytics and insights generation."""

    def __init__(self):
        """Initialize the analytics service."""
        self.spending_predictor = None
        self.category_classifier = None
        self.anomaly_detector = None
        self.budget_optimizer = None
        self.savings_forecaster = None
        
        logger.info("AnalyticsService initialized")

    def load_models_for_analysis(self, model_paths: Dict[str, str]):
        """Load models required for analytics.
        
        Args:
            model_paths: Dictionary mapping model types to their file paths
        """
        for model_type, path in model_paths.items():
            if model_type == "spending_predictor":
                self.spending_predictor = SpendingPredictor()
                self.spending_predictor.load(path)
            elif model_type == "category_classifier":
                self.category_classifier = CategoryClassifier()
                self.category_classifier.load(path)
            elif model_type == "anomaly_detector":
                self.anomaly_detector = AnomalyDetector()
                self.anomaly_detector.load(path)
            elif model_type == "budget_optimizer":
                self.budget_optimizer = BudgetOptimizer()
                self.budget_optimizer.load(path)
            elif model_type == "savings_forecaster":
                self.savings_forecaster = SavingsForecaster()
                self.savings_forecaster.load(path)
            else:
                logger.warning(f"Unknown model type: {model_type}")

        logger.info(f"Loaded models for analysis: {list(model_paths.keys())}")

    def generate_spending_insights(self, user_transactions: List[Dict[str, Any]]) -> Dict[str, Any]:
        """Generate insights about user's spending patterns.
        
        Args:
            user_transactions: List of user's transaction records
            
        Returns:
            Dictionary with spending insights and analytics
        """
        logger.info(f"Generating spending insights for {len(user_transactions)} transactions")
        
        try:
            # Convert transactions to DataFrame for easier analysis
            df = pd.DataFrame(user_transactions)
            
            if df.empty:
                return {"message": "No transactions available for analysis"}
            
            # Ensure timestamp column is datetime
            df['timestamp'] = pd.to_datetime(df['timestamp'])
            
            # Calculate basic spending metrics
            total_spending = float(df['amount'].sum())
            avg_transaction = float(df['amount'].mean())
            median_transaction = float(df['amount'].median())
            max_transaction = float(df['amount'].max())
            min_transaction = float(df['amount'].min())
            
            # Analyze spending by category if available
            category_spending = {}
            if 'category' in df.columns:
                category_spending = df.groupby('category')['amount'].sum().to_dict()
                category_spending = {k: float(v) for k, v in category_spending.items()}
            
            # Analyze spending trends over time
            df.set_index('timestamp', inplace=True)
            monthly_spending = df.resample('M')['amount'].sum()
            monthly_spending_dict = {str(k.date()): float(v) for k, v in monthly_spending.items()}
            
            # Identify top spending merchants
            merchant_spending = {}
            if 'merchant' in df.columns:
                merchant_spending = df.groupby('merchant')['amount'].sum().sort_values(ascending=False).head(10).to_dict()
                merchant_spending = {k: float(v) for k, v in merchant_spending.items()}
            
            # Calculate spending velocity (transactions per day)
            date_range = df.index.max() - df.index.min()
            days_active = max(date_range.days, 1)
            spending_velocity = len(df) / days_active
            
            # Calculate spending frequency patterns
            daily_spending = df.resample('D')['amount'].sum()
            daily_spending = daily_spending[daily_spending > 0]  # Only days with spending
            avg_daily_spending = float(daily_spending.mean()) if len(daily_spending) > 0 else 0.0
            
            # Identify seasonal patterns
            df['month'] = df.index.month
            monthly_patterns = df.groupby('month')['amount'].mean().to_dict()
            monthly_patterns = {int(k): float(v) for k, v in monthly_patterns.items()}
            
            # Analyze day-of-week patterns
            df['day_of_week'] = df.index.dayofweek
            weekly_patterns = df.groupby('day_of_week')['amount'].mean().to_dict()
            weekly_patterns = {int(k): float(v) for k, v in weekly_patterns.items()}
            
            insights = {
                "basic_metrics": {
                    "total_spending": total_spending,
                    "average_transaction": avg_transaction,
                    "median_transaction": median_transaction,
                    "max_transaction": max_transaction,
                    "min_transaction": min_transaction,
                    "transaction_count": len(user_transactions),
                    "active_days": days_active,
                    "spending_velocity": spending_velocity
                },
                "category_breakdown": category_spending,
                "monthly_spending_trends": monthly_spending_dict,
                "top_merchants": merchant_spending,
                "seasonal_patterns": monthly_patterns,
                "weekly_patterns": weekly_patterns,
                "daily_average": avg_daily_spending,
                "analysis_timestamp": datetime.now().isoformat()
            }
            
            logger.info(f"Spending insights generated successfully")
            return insights
            
        except Exception as e:
            logger.error(f"Error in spending insights generation: {str(e)}")
            raise

    def analyze_spending_trends(self, user_transactions: List[Dict[str, Any]], 
                              time_period: str = "6M") -> Dict[str, Any]:
        """Analyze spending trends over a specified time period.
        
        Args:
            user_transactions: List of user's transaction records
            time_period: Time period to analyze (e.g., "6M", "1Y", "3M")
            
        Returns:
            Dictionary with trend analysis results
        """
        logger.info(f"Analyzing spending trends for {time_period}")
        
        try:
            df = pd.DataFrame(user_transactions)
            
            if df.empty:
                return {"message": "No transactions available for trend analysis"}
            
            df['timestamp'] = pd.to_datetime(df['timestamp'])
            df.set_index('timestamp', inplace=True)
            
            # Resample based on time period
            if time_period.endswith('M'):
                period = int(time_period[:-1])
                resampled = df.resample(f'{period}M')['amount'].agg(['sum', 'count', 'mean']).fillna(0)
            elif time_period.endswith('Y'):
                period = int(time_period[:-1])
                resampled = df.resample(f'{period}Y')['amount'].agg(['sum', 'count', 'mean']).fillna(0)
            else:
                # Default to monthly if unrecognized
                resampled = df.resample('M')['amount'].agg(['sum', 'count', 'mean']).fillna(0)
            
            # Calculate trend indicators
            amounts = resampled['sum'].values
            if len(amounts) > 1:
                # Calculate growth rate
                initial_value = amounts[0]
                final_value = amounts[-1]
                growth_rate = ((final_value - initial_value) / initial_value) * 100 if initial_value != 0 else 0
                
                # Calculate moving averages
                ma_3 = pd.Series(amounts).rolling(window=min(3, len(amounts))).mean().tolist()
                
                # Calculate volatility
                volatility = float(np.std(amounts)) if len(amounts) > 1 else 0
            else:
                growth_rate = 0
                ma_3 = amounts.tolist() if len(amounts) > 0 else []
                volatility = 0
            
            # Identify trend direction
            if len(amounts) >= 2:
                recent_change = ((amounts[-1] - amounts[-2]) / amounts[-2]) * 100 if amounts[-2] != 0 else 0
                if recent_change > 10:
                    trend_direction = "increasing"
                elif recent_change < -10:
                    trend_direction = "decreasing"
                else:
                    trend_direction = "stable"
            else:
                trend_direction = "insufficient_data"
            
            trends = {
                "time_period": time_period,
                "periodic_summary": {
                    str(k.date()): {
                        "total_spending": float(v['sum']),
                        "transaction_count": int(v['count']),
                        "average_amount": float(v['mean'])
                    } for k, v in resampled.iterrows()
                },
                "growth_rate_percent": growth_rate,
                "recent_trend_direction": trend_direction,
                "volatility": volatility,
                "moving_average_3_periods": [float(x) for x in ma_3],
                "analysis_timestamp": datetime.now().isoformat()
            }
            
            logger.info(f"Spending trends analyzed for {time_period}")
            return trends
            
        except Exception as e:
            logger.error(f"Error in trend analysis: {str(e)}")
            raise

    def assess_financial_health(self, user_data: Dict[str, Any]) -> Dict[str, Any]:
        """Assess overall financial health based on user data.
        
        Args:
            user_data: Dictionary containing user's financial information
            
        Returns:
            Dictionary with financial health assessment
        """
        logger.info("Assessing financial health")
        
        try:
            # Extract user data
            transactions = user_data.get('transactions', [])
            income = user_data.get('income', 0)
            savings = user_data.get('savings', 0)
            debts = user_data.get('debts', 0)
            expenses = user_data.get('expenses', {})
            
            if not transactions:
                return {"message": "Insufficient data for financial health assessment"}
            
            df = pd.DataFrame(transactions)
            df['timestamp'] = pd.to_datetime(df['timestamp'])
            
            # Calculate key financial ratios
            total_expenses = float(df['amount'].sum())
            
            # Savings rate
            savings_rate = (savings / income) * 100 if income > 0 else 0
            
            # Expense-to-income ratio
            expense_to_income = (total_expenses / income) * 100 if income > 0 else 0
            
            # Debt-to-income ratio
            debt_to_income = (debts / income) * 100 if income > 0 else 0
            
            # Emergency fund adequacy (3-6 months of expenses)
            monthly_expenses = total_expenses / 12 if len(df) > 0 else 0
            emergency_fund_months = savings / monthly_expenses if monthly_expenses > 0 else 0
            
            # Calculate spending categories
            category_spending = {}
            if 'category' in df.columns:
                category_spending = df.groupby('category')['amount'].sum().to_dict()
                category_spending = {k: float(v) for k, v in category_spending.items()}
            
            # Assess budget adherence if budget data is available
            budget_data = user_data.get('budget', {})
            budget_adherence = {}
            if budget_data and category_spending:
                for category, budgeted_amount in budget_data.items():
                    actual_amount = category_spending.get(category, 0)
                    adherence = (actual_amount / budgeted_amount) * 100 if budgeted_amount > 0 else 0
                    budget_adherence[category] = {
                        "budgeted": budgeted_amount,
                        "actual": actual_amount,
                        "adherence_percentage": adherence
                    }
            
            # Risk assessment based on transaction patterns
            risk_indicators = self._assess_risk_indicators(df, user_data)
            
            # Generate health score
            health_score = self._calculate_health_score(
                savings_rate, expense_to_income, debt_to_income, emergency_fund_months, risk_indicators
            )
            
            # Generate health rating
            if health_score >= 80:
                health_rating = "Excellent"
            elif health_score >= 65:
                health_rating = "Good"
            elif health_score >= 50:
                health_rating = "Fair"
            elif health_score >= 30:
                health_rating = "Poor"
            else:
                health_rating = "Critical"
            
            health_assessment = {
                "financial_ratios": {
                    "savings_rate_percent": savings_rate,
                    "expense_to_income_ratio": expense_to_income,
                    "debt_to_income_ratio": debt_to_income,
                    "emergency_fund_months": emergency_fund_months
                },
                "budget_adherence": budget_adherence,
                "spending_categories": category_spending,
                "total_expenses": total_expenses,
                "risk_indicators": risk_indicators,
                "health_score": health_score,
                "health_rating": health_rating,
                "recommendations": self._generate_recommendations(
                    savings_rate, expense_to_income, debt_to_income, emergency_fund_months
                ),
                "assessment_timestamp": datetime.now().isoformat()
            }
            
            logger.info(f"Financial health assessment completed with score: {health_score}")
            return health_assessment
            
        except Exception as e:
            logger.error(f"Error in financial health assessment: {str(e)}")
            raise

    def identify_spending_anomalies(self, user_transactions: List[Dict[str, Any]]) -> Dict[str, Any]:
        """Identify unusual spending patterns or anomalies.
        
        Args:
            user_transactions: List of user's transaction records
            
        Returns:
            Dictionary with anomaly detection results
        """
        logger.info(f"Identifying spending anomalies in {len(user_transactions)} transactions")
        
        try:
            if not self.anomaly_detector:
                # If no trained model is available, use statistical methods
                return self._statistical_anomaly_detection(user_transactions)
            
            df = pd.DataFrame(user_transactions)
            if df.empty:
                return {"message": "No transactions available for anomaly detection"}
            
            df['timestamp'] = pd.to_datetime(df['timestamp'])
            
            # Prepare features for anomaly detection
            anomalies = []
            
            for idx, transaction in df.iterrows():
                # Prepare features for this transaction
                features = self._prepare_anomaly_features(transaction)
                
                # Detect anomaly using the trained model
                is_anomaly = bool(self.anomaly_detector.predict([features])[0])
                
                if is_anomaly:
                    anomalies.append({
                        "transaction_id": transaction.get('id', idx),
                        "amount": float(transaction['amount']),
                        "timestamp": transaction['timestamp'].isoformat(),
                        "merchant": transaction.get('merchant', 'unknown'),
                        "category": transaction.get('category', 'unknown'),
                        "anomaly_score": float(self.anomaly_detector.decision_function([features])[0])
                    })
            
            anomaly_analysis = {
                "total_transactions": len(user_transactions),
                "anomalous_transactions": len(anomalies),
                "anomaly_rate": len(anomalies) / len(user_transactions) if user_transactions else 0,
                "anomalies": anomalies,
                "analysis_timestamp": datetime.now().isoformat()
            }
            
            logger.info(f"Anomaly detection completed: {len(anomalies)} anomalies found")
            return anomaly_analysis
            
        except Exception as e:
            logger.error(f"Error in anomaly detection: {str(e)}")
            raise

    def generate_budget_recommendations(self, user_data: Dict[str, Any]) -> Dict[str, Any]:
        """Generate personalized budget recommendations.
        
        Args:
            user_data: Dictionary containing user's financial information
            
        Returns:
            Dictionary with budget recommendations
        """
        logger.info("Generating budget recommendations")
        
        try:
            if not self.budget_optimizer:
                return {"message": "Budget optimizer model not loaded"}
            
            # Prepare features for budget optimization
            features = self._prepare_budget_features(user_data)
            
            # Get optimized budget allocation
            optimized_budget = self.budget_optimizer.optimize_budget(features)
            
            # Compare with current spending
            current_spending = user_data.get('current_spending', {})
            
            recommendations = {
                "optimized_budget": optimized_budget,
                "current_spending": current_spending,
                "savings_potential": self._calculate_savings_potential(optimized_budget, current_spending),
                "allocation_changes": self._calculate_allocation_changes(optimized_budget, current_spending),
                "priority_adjustments": self._identify_priority_adjustments(optimized_budget, current_spending),
                "recommendation_timestamp": datetime.now().isoformat()
            }
            
            logger.info("Budget recommendations generated")
            return recommendations
            
        except Exception as e:
            logger.error(f"Error in budget recommendations: {str(e)}")
            raise

    def forecast_savings_trajectory(self, user_data: Dict[str, Any]) -> Dict[str, Any]:
        """Forecast user's savings trajectory.
        
        Args:
            user_data: Dictionary containing user's financial history and goals
            
        Returns:
            Dictionary with savings forecast
        """
        logger.info("Forecasting savings trajectory")
        
        try:
            if not self.savings_forecaster:
                return {"message": "Savings forecaster model not loaded"}
            
            # Prepare features for savings forecasting
            features = self._prepare_savings_features(user_data)
            
            # Generate forecast
            forecast = self.savings_forecaster.forecast(features)
            
            # Calculate probability of meeting goals
            goal_amount = user_data.get('savings_goal', 0)
            time_horizon = user_data.get('time_horizon_months', 12)
            
            # Extract forecast values for the time horizon
            forecast_values = forecast[:time_horizon] if isinstance(forecast, list) else [forecast] * time_horizon
            projected_savings = forecast_values[-1] if forecast_values else 0
            
            probability_of_success = self._calculate_goal_probability(
                forecast_values, goal_amount
            )
            
            trajectory = {
                "forecasted_savings": forecast_values,
                "projected_savings": projected_savings,
                "savings_goal": goal_amount,
                "time_horizon_months": time_horizon,
                "probability_of_success": probability_of_success,
                "monthly_projections": {
                    i + 1: float(val) for i, val in enumerate(forecast_values)
                },
                "trajectory_timestamp": datetime.now().isoformat()
            }
            
            logger.info("Savings trajectory forecasted")
            return trajectory
            
        except Exception as e:
            logger.error(f"Error in savings forecasting: {str(e)}")
            raise

    def _prepare_anomaly_features(self, transaction: pd.Series) -> List[float]:
        """Prepare features for anomaly detection."""
        features = []
        
        # Add numerical features
        features.append(float(transaction['amount']))
        
        # Add temporal features
        features.append(transaction.name.weekday())  # day of week
        features.append(transaction.name.hour)       # hour
        
        # Add encoded categorical features
        merchant_hash = hash(transaction.get('merchant', 'unknown')) % 1000
        features.append(merchant_hash)
        
        # Add behavioral features
        features.append(transaction.get('days_since_last_transaction', 1))
        features.append(transaction.get('amount_vs_user_avg', 1.0))
        features.append(transaction.get('rolling_avg_amount', 0.0))
        features.append(transaction.get('transaction_frequency', 1.0))
        
        return features

    def _prepare_budget_features(self, user_data: Dict[str, Any]) -> Dict[str, Any]:
        """Prepare features for budget optimization."""
        return user_data

    def _prepare_savings_features(self, user_data: Dict[str, Any]) -> Dict[str, Any]:
        """Prepare features for savings forecasting."""
        return user_data

    def _statistical_anomaly_detection(self, transactions: List[Dict[str, Any]]) -> Dict[str, Any]:
        """Perform statistical anomaly detection when ML model is not available."""
        df = pd.DataFrame(transactions)
        
        if df.empty:
            return {"message": "No transactions available for anomaly detection"}
        
        # Calculate statistical measures
        mean_amount = df['amount'].mean()
        std_amount = df['amount'].std()
        
        if std_amount == 0:
            # If all amounts are the same, no anomalies possible
            return {
                "total_transactions": len(transactions),
                "anomalous_transactions": 0,
                "anomaly_rate": 0,
                "anomalies": [],
                "analysis_method": "statistical",
                "analysis_timestamp": datetime.now().isoformat()
            }
        
        # Identify outliers using z-score
        df['z_score'] = (df['amount'] - mean_amount) / std_amount
        outliers = df[abs(df['z_score']) > 2]  # Values more than 2 standard deviations
        
        anomalies = []
        for _, row in outliers.iterrows():
            anomalies.append({
                "transaction_id": row.get('id', 'unknown'),
                "amount": float(row['amount']),
                "z_score": float(row['z_score']),
                "timestamp": row.get('timestamp', '').isoformat() if 'timestamp' in row else 'unknown',
                "merchant": row.get('merchant', 'unknown'),
                "category": row.get('category', 'unknown')
            })
        
        return {
            "total_transactions": len(transactions),
            "anomalous_transactions": len(anomalies),
            "anomaly_rate": len(anomalies) / len(transactions),
            "anomalies": anomalies,
            "analysis_method": "statistical",
            "analysis_timestamp": datetime.now().isoformat()
        }

    def _assess_risk_indicators(self, df: pd.DataFrame, user_data: Dict[str, Any]) -> Dict[str, str]:
        """Assess various risk indicators."""
        risk_indicators = {}
        
        # High-value transaction risk
        high_value_threshold = df['amount'].quantile(0.95)
        high_value_transactions = df[df['amount'] > high_value_threshold]
        risk_indicators['high_value_risk'] = "high" if len(high_value_transactions) > len(df) * 0.1 else "low"
        
        # Frequent spending risk
        daily_spending_counts = df.groupby(df.index.date).size()
        avg_daily_transactions = daily_spending_counts.mean()
        risk_indicators['frequent_spending_risk'] = "high" if avg_daily_transactions > 5 else "low"
        
        # Irregular timing risk
        hour_counts = df.groupby(df.index.hour).size()
        entropy = -sum((count/len(df)) * np.log(count/len(df)) for count in hour_counts if count > 0)
        risk_indicators['irregular_timing_risk'] = "high" if entropy < 2.0 else "low"  # Low entropy = predictable timing
        
        # Large percentage of income spent
        total_income = user_data.get('income', 1)
        total_expenses = df['amount'].sum()
        expense_to_income_ratio = (total_expenses / total_income) * 100
        risk_indicators['expense_to_income_risk'] = "high" if expense_to_income_ratio > 70 else "low"
        
        return risk_indicators

    def _calculate_health_score(self, savings_rate: float, expense_to_income: float, 
                              debt_to_income: float, emergency_fund: float, 
                              risk_indicators: Dict[str, str]) -> float:
        """Calculate overall financial health score."""
        score = 0
        
        # Savings rate contributes up to 25 points
        score += min(savings_rate / 4, 25)  # Cap at 25 for 100% savings rate
        
        # Lower expense-to-income ratio is better (contributes up to 25 points)
        score += max(0, 25 - (expense_to_income / 4))
        
        # Lower debt-to-income ratio is better (contributes up to 20 points)
        score += max(0, 20 - (debt_to_income / 5))
        
        # Emergency fund (contributes up to 15 points)
        score += min(emergency_fund * 2.5, 15)  # 6 months = 15 points
        
        # Risk indicators reduce score
        risk_penalty = sum(10 for risk in risk_indicators.values() if risk == "high")
        score = max(0, score - risk_penalty)
        
        return min(score, 100)  # Cap at 100

    def _generate_recommendations(self, savings_rate: float, expense_to_income: float, 
                                debt_to_income: float, emergency_fund: float) -> List[str]:
        """Generate personalized recommendations."""
        recommendations = []
        
        if savings_rate < 10:
            recommendations.append("Try to increase your savings rate to at least 10% of your income")
        
        if expense_to_income > 50:
            recommendations.append("Consider reducing your expenses to below 50% of your income")
        
        if debt_to_income > 36:
            recommendations.append("Focus on paying down debt to reduce your debt-to-income ratio below 36%")
        
        if emergency_fund < 3:
            recommendations.append("Build an emergency fund covering 3-6 months of expenses")
        
        if not recommendations:
            recommendations.append("Your financial health looks good! Continue with your current practices.")
        
        return recommendations

    def _calculate_savings_potential(self, optimized_budget: Dict[str, float], 
                                   current_spending: Dict[str, float]) -> float:
        """Calculate potential savings from budget optimization."""
        optimized_total = sum(optimized_budget.values())
        current_total = sum(current_spending.values())
        return current_total - optimized_total

    def _calculate_allocation_changes(self, optimized_budget: Dict[str, float], 
                                   current_spending: Dict[str, float]) -> Dict[str, float]:
        """Calculate changes needed for budget optimization."""
        changes = {}
        
        all_categories = set(optimized_budget.keys()).union(set(current_spending.keys()))
        
        for category in all_categories:
            optimized = optimized_budget.get(category, 0)
            current = current_spending.get(category, 0)
            changes[category] = optimized - current
        
        return changes

    def _identify_priority_adjustments(self, optimized_budget: Dict[str, float], 
                                    current_spending: Dict[str, float]) -> List[Dict[str, Any]]:
        """Identify priority adjustments for budget optimization."""
        adjustments = []
        
        for category in optimized_budget.keys():
            optimized = optimized_budget[category]
            current = current_spending.get(category, 0)
            
            change_amount = optimized - current
            change_percentage = (change_amount / current * 100) if current != 0 else 0
            
            if abs(change_percentage) > 10:  # Only significant changes
                adjustment = {
                    "category": category,
                    "current_amount": current,
                    "recommended_amount": optimized,
                    "change_amount": change_amount,
                    "change_percentage": change_percentage,
                    "adjustment_type": "reduce" if change_amount < 0 else "increase"
                }
                adjustments.append(adjustment)
        
        # Sort by absolute percentage change
        adjustments.sort(key=lambda x: abs(x['change_percentage']), reverse=True)
        return adjustments

    def _calculate_goal_probability(self, forecast_values: List[float], goal_amount: float) -> float:
        """Calculate probability of meeting savings goal."""
        if not forecast_values:
            return 0.0
        
        # Simple calculation based on whether the projected amount meets the goal
        projected_amount = forecast_values[-1] if forecast_values else 0
        
        if projected_amount >= goal_amount:
            # Higher confidence if projected amount significantly exceeds goal
            excess_ratio = projected_amount / goal_amount
            if excess_ratio >= 1.5:
                return 0.95
            elif excess_ratio >= 1.2:
                return 0.85
            else:
                return 0.75
        else:
            # Lower confidence if projected amount is below goal
            shortfall_ratio = projected_amount / goal_amount
            if shortfall_ratio >= 0.9:
                return 0.6
            elif shortfall_ratio >= 0.7:
                return 0.4
            elif shortfall_ratio >= 0.5:
                return 0.2
            else:
                return 0.1