"""Configuration for Savings Forecaster model."""

from dataclasses import dataclass, field
from typing import List, Optional


@dataclass
class SavingsForecasterConfig:
    """Configuration for savings forecasting model."""
    
    # Model parameters
    model_type: str = "time_series"  # time_series, regression, lstm
    forecast_method: str = "arima"  # arima, exponential_smoothing, prophet
    
    # Forecasting parameters
    forecast_horizon: int = 12  # months
    confidence_interval: float = 0.95
    seasonality: bool = True
    trend: bool = True
    
    # Feature engineering
    use_income_features: bool = True
    use_expense_features: bool = True
    use_external_factors: bool = False  # inflation, etc.
    
    # Analysis parameters
    lookback_months: int = 12
    min_data_points: int = 6
    
    # Goals
    emergency_fund_months: int = 6
    savings_rate_target: float = 0.20  # 20%
    
    # Categories to include
    income_categories: List[str] = field(default_factory=lambda: [
        "salary",
        "bonus",
        "investment",
        "other_income"
    ])
    
    # Preprocessing
    handle_outliers: bool = True
    outlier_method: str = "iqr"  # iqr, zscore
    
    # Validation
    test_size: float = 0.2
    cv_folds: int = 5