"""Forecasting algorithms for savings prediction."""

import numpy as np
import pandas as pd
from typing import Dict, List, Tuple, Optional

from config import get_logger

logger = get_logger(__name__)


def calculate_savings_rate(
    income: pd.Series,
    expenses: pd.Series
) -> pd.Series:
    """Calculate savings rate over time.
    
    Args:
        income: Income series
        expenses: Expense series
        
    Returns:
        Savings rate series
    """
    savings = income - expenses
    savings_rate = (savings / income * 100).replace([np.inf, -np.inf], 0)
    return savings_rate


def forecast_simple_average(
    historical_savings: pd.Series,
    periods: int = 12
) -> pd.DataFrame:
    """Forecast using simple moving average.
    
    Args:
        historical_savings: Historical savings data
        periods: Number of periods to forecast
        
    Returns:
        DataFrame with forecasted values
    """
    # Calculate average and standard deviation
    mean_savings = historical_savings.mean()
    std_savings = historical_savings.std()
    
    # Create forecast dates
    last_date = historical_savings.index[-1]
    forecast_dates = pd.date_range(
        start=last_date + pd.DateOffset(months=1),
        periods=periods,
        freq='M'
    )
    
    # Create forecast DataFrame
    forecast_df = pd.DataFrame({
        'date': forecast_dates,
        'forecast': mean_savings,
        'lower_bound': mean_savings - 2 * std_savings,
        'upper_bound': mean_savings + 2 * std_savings
    })
    
    return forecast_df


def forecast_exponential_smoothing(
    historical_savings: pd.Series,
    periods: int = 12,
    alpha: float = 0.3
) -> pd.DataFrame:
    """Forecast using exponential smoothing.
    
    Args:
        historical_savings: Historical savings data
        periods: Number of periods to forecast
        alpha: Smoothing parameter
        
    Returns:
        DataFrame with forecasted values
    """
    from statsmodels.tsa.holtwinters import ExponentialSmoothing
    
    # Fit model
    model = ExponentialSmoothing(
        historical_savings,
        trend='add',
        seasonal=None
    )
    fitted_model = model.fit(smoothing_level=alpha)
    
    # Forecast
    forecast = fitted_model.forecast(steps=periods)
    
    # Create forecast dates
    last_date = historical_savings.index[-1]
    forecast_dates = pd.date_range(
        start=last_date + pd.DateOffset(months=1),
        periods=periods,
        freq='M'
    )
    
    # Calculate confidence intervals (simplified)
    std_error = historical_savings.std()
    lower_bound = forecast - 2 * std_error
    upper_bound = forecast + 2 * std_error
    
    forecast_df = pd.DataFrame({
        'date': forecast_dates,
        'forecast': forecast.values,
        'lower_bound': lower_bound.values,
        'upper_bound': upper_bound.values
    })
    
    return forecast_df


def calculate_time_to_goal(
    current_savings: float,
    monthly_savings_rate: float,
    goal_amount: float
) -> Dict[str, float]:
    """Calculate time needed to reach savings goal.
    
    Args:
        current_savings: Current savings amount
        monthly_savings_rate: Monthly savings amount
        goal_amount: Target savings goal
        
    Returns:
        Dict with time to goal analysis
    """
    if monthly_savings_rate <= 0:
        return {
            'months_to_goal': float('inf'),
            'years_to_goal': float('inf'),
            'achievable': False
        }
    
    remaining = goal_amount - current_savings
    if remaining <= 0:
        return {
            'months_to_goal': 0,
            'years_to_goal': 0,
            'achievable': True
        }
    
    months = remaining / monthly_savings_rate
    
    return {
        'months_to_goal': round(months, 1),
        'years_to_goal': round(months / 12, 1),
        'achievable': True
    }


def calculate_emergency_fund_status(
    current_savings: float,
    monthly_expenses: float,
    target_months: int = 6
) -> Dict[str, any]:
    """Calculate emergency fund status.
    
    Args:
        current_savings: Current savings
        monthly_expenses: Average monthly expenses
        target_months: Target months of expenses
        
    Returns:
        Dict with emergency fund analysis
    """
    target_amount = monthly_expenses * target_months
    current_months = current_savings / monthly_expenses if monthly_expenses > 0 else 0
    completion_pct = (current_savings / target_amount * 100) if target_amount > 0 else 0
    
    return {
        'current_amount': current_savings,
        'target_amount': target_amount,
        'current_months_covered': round(current_months, 1),
        'target_months': target_months,
        'completion_percentage': round(completion_pct, 1),
        'remaining_needed': max(0, target_amount - current_savings),
        'is_complete': current_savings >= target_amount
    }


def project_savings_scenarios(
    current_savings: float,
    monthly_income: float,
    monthly_expenses: float,
    periods: int = 12,
    scenarios: List[Dict[str, float]] = None
) -> Dict[str, pd.DataFrame]:
    """Project savings under different scenarios.
    
    Args:
        current_savings: Current savings
        monthly_income: Monthly income
        monthly_expenses: Monthly expenses
        periods: Number of periods to project
        scenarios: List of scenario parameters
        
    Returns:
        Dict of scenario projections
    """
    if scenarios is None:
        # Default scenarios
        scenarios = [
            {'name': 'conservative', 'income_growth': 0.00, 'expense_reduction': 0.00},
            {'name': 'moderate', 'income_growth': 0.03, 'expense_reduction': 0.10},
            {'name': 'aggressive', 'income_growth': 0.05, 'expense_reduction': 0.20}
        ]
    
    projections = {}
    
    for scenario in scenarios:
        name = scenario['name']
        income_growth = scenario['income_growth']
        expense_reduction = scenario['expense_reduction']
        
        # Initialize arrays
        savings = np.zeros(periods + 1)
        income_arr = np.zeros(periods + 1)
        expenses_arr = np.zeros(periods + 1)
        
        savings[0] = current_savings
        income_arr[0] = monthly_income
        expenses_arr[0] = monthly_expenses * (1 - expense_reduction)
        
        # Project forward
        for t in range(1, periods + 1):
            income_arr[t] = income_arr[t-1] * (1 + income_growth / 12)
            expenses_arr[t] = expenses_arr[t-1]
            savings[t] = savings[t-1] + (income_arr[t] - expenses_arr[t])
        
        # Create DataFrame
        projections[name] = pd.DataFrame({
            'period': range(periods + 1),
            'savings': savings,
            'income': income_arr,
            'expenses': expenses_arr,
            'monthly_saved': income_arr - expenses_arr
        })
    
    return projections