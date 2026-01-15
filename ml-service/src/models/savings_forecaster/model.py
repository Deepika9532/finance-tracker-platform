"""Savings Forecaster model implementation."""

import numpy as np
import pandas as pd
from typing import Any, Dict, List, Optional, Union
from pathlib import Path
from sklearn.linear_model import LinearRegression
import warnings
warnings.filterwarnings('ignore')

from models.base_model import BaseModel
from models.savings_forecaster.config import SavingsForecasterConfig
from models.savings_forecaster.forecaster import (
    calculate_savings_rate,
    forecast_simple_average,
    forecast_exponential_smoothing,
    calculate_time_to_goal,
    calculate_emergency_fund_status,
    project_savings_scenarios
)
from config import get_logger

logger = get_logger(__name__)


class SavingsForecaster(BaseModel):
    """Model for forecasting savings potential."""
    
    def __init__(
        self,
        config: Optional[SavingsForecasterConfig] = None,
        model_version: str = "1.0.0",
        model_path: Optional[Path] = None
    ):
        """Initialize Savings Forecaster.
        
        Args:
            config: Model configuration
            model_version: Model version
            model_path: Path to saved model
        """
        super().__init__(
            model_name="savings_forecaster",
            model_version=model_version,
            model_path=model_path
        )
        
        self.config = config or SavingsForecasterConfig()
        self.model = LinearRegression()
        self.historical_data = None
    
    def preprocess(
        self,
        X: Union[pd.DataFrame, Dict[str, Any]]
    ) -> pd.DataFrame:
        """Preprocess input data.
        
        Args:
            X: Raw input data
            
        Returns:
            Preprocessed DataFrame
        """
        if isinstance(X, dict):
            X = pd.DataFrame([X])
        
        df = X.copy()
        
        # Ensure date column is datetime
        if 'date' in df.columns:
            df['date'] = pd.to_datetime(df['date'])
        
        return df
    
    def train(
        self,
        X_train: Union[np.ndarray, pd.DataFrame],
        y_train: Union[np.ndarray, pd.Series] = None,
        X_val: Optional[Union[np.ndarray, pd.DataFrame]] = None,
        y_val: Optional[Union[np.ndarray, pd.Series]] = None,
        **kwargs
    ) -> Dict[str, Any]:
        """Analyze historical savings patterns.
        
        Args:
            X_train: Historical transaction/savings data
            y_train: Target savings values
            X_val: Validation data
            y_val: Validation targets
            **kwargs: Additional parameters
            
        Returns:
            Dict of analysis results
        """
        logger.info("Analyzing historical savings patterns")
        
        # Convert to DataFrame if needed
        if isinstance(X_train, np.ndarray):
            X_train = pd.DataFrame(X_train)
        
        df = self.preprocess(X_train)
        
        # Store historical data
        self.historical_data = df
        
        # Calculate basic statistics
        metrics = {
            "n_transactions": len(df),
            "date_range": {
                "start": str(df['date'].min()) if 'date' in df.columns else None,
                "end": str(df['date'].max()) if 'date' in df.columns else None
            }
        }
        
        # Update metadata
        self.update_metadata(metrics)
        
        logger.info("Historical analysis completed")
        return metrics
    
    def predict(
        self,
        X: Union[np.ndarray, pd.DataFrame, Dict[str, Any]],
        forecast_periods: int = None,
        **kwargs
    ) -> Dict[str, Any]:
        """Forecast future savings.
        
        Args:
            X: Current financial data
            forecast_periods: Number of periods to forecast
            **kwargs: Additional parameters
            
        Returns:
            Savings forecast
        """
        if forecast_periods is None:
            forecast_periods = self.config.forecast_horizon
        
        if isinstance(X, dict):
            X = pd.DataFrame([X])
        
        df = self.preprocess(X)
        
        # Calculate historical savings if income and expenses provided
        if 'income' in df.columns and 'expenses' in df.columns:
            df['savings'] = df['income'] - df['expenses']
            df['savings_rate'] = calculate_savings_rate(df['income'], df['expenses'])
            
            # Forecast savings
            forecast_df = forecast_exponential_smoothing(
                df.set_index('date')['savings'],
                periods=forecast_periods
            )
            
            return {
                'forecast': forecast_df.to_dict('records'),
                'historical_avg_savings': float(df['savings'].mean()),
                'historical_avg_savings_rate': float(df['savings_rate'].mean()),
                'forecast_total': float(forecast_df['forecast'].sum())
            }
        
        return {}
    
    def forecast_scenarios(
        self,
        current_savings: float,
        monthly_income: float,
        monthly_expenses: float,
        periods: int = None
    ) -> Dict[str, Any]:
        """Forecast savings under different scenarios.
        
        Args:
            current_savings: Current savings amount
            monthly_income: Monthly income
            monthly_expenses: Monthly expenses
            periods: Number of periods to forecast
            
        Returns:
            Dict with scenario projections
        """
        if periods is None:
            periods = self.config.forecast_horizon
        
        projections = project_savings_scenarios(
            current_savings,
            monthly_income,
            monthly_expenses,
            periods=periods
        )
        
        # Convert to dict format
        result = {}
        for scenario_name, projection_df in projections.items():
            result[scenario_name] = {
                'projection': projection_df.to_dict('records'),
                'final_savings': float(projection_df['savings'].iloc[-1]),
                'total_saved': float(projection_df['monthly_saved'].sum())
            }
        
        return result
    
    def calculate_goals(
        self,
        current_savings: float,
        monthly_savings: float,
        monthly_expenses: float,
        savings_goals: Optional[List[Dict[str, float]]] = None
    ) -> Dict[str, Any]:
        """Calculate progress toward savings goals.
        
        Args:
            current_savings: Current savings
            monthly_savings: Monthly savings amount
            monthly_expenses: Monthly expenses
            savings_goals: List of savings goals with amounts
            
        Returns:
            Dict with goals analysis
        """
        results = {}
        
        # Emergency fund analysis
        results['emergency_fund'] = calculate_emergency_fund_status(
            current_savings,
            monthly_expenses,
            target_months=self.config.emergency_fund_months
        )
        
        # Custom goals
        if savings_goals:
            results['custom_goals'] = []
            for goal in savings_goals:
                goal_analysis = calculate_time_to_goal(
                    current_savings,
                    monthly_savings,
                    goal.get('amount', 0)
                )
                goal_analysis['name'] = goal.get('name', 'Unnamed Goal')
                goal_analysis['target_amount'] = goal.get('amount', 0)
                results['custom_goals'].append(goal_analysis)
        
        return results
    
    def _calculate_metrics(
        self,
        y_true: Union[np.ndarray, pd.Series],
        y_pred: Union[np.ndarray, pd.Series]
    ) -> Dict[str, float]:
        """Calculate forecasting metrics.
        
        Args:
            y_true: True values
            y_pred: Predicted values
            
        Returns:
            Dict of metrics
        """
        from sklearn.metrics import mean_absolute_error, mean_squared_error, r2_score
        
        return {
            "mae": float(mean_absolute_error(y_true, y_pred)),
            "rmse": float(np.sqrt(mean_squared_error(y_true, y_pred))),
            "r2": float(r2_score(y_true, y_pred)),
            "mape": float(np.mean(np.abs((y_true - y_pred) / (y_true + 1e-8))) * 100)
        }