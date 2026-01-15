import pandas as pd
import numpy as np
from datetime import datetime, timedelta
from typing import Union, List, Tuple, Optional
from dateutil.parser import parse
import calendar


def parse_date(date_input: Union[str, datetime, pd.Timestamp]) -> datetime:
    """Parse various date formats into a datetime object.
    
    Args:
        date_input: Date input in various formats (string, datetime, pd.Timestamp)
        
    Returns:
        Parsed datetime object
    """
    if isinstance(date_input, datetime):
        return date_input
    elif isinstance(date_input, pd.Timestamp):
        return date_input.to_pydatetime()
    elif isinstance(date_input, str):
        return parse(date_input)
    else:
        raise ValueError(f"Unsupported date format: {type(date_input)}")


def format_date_range(start_date: Union[str, datetime], 
                     end_date: Union[str, datetime], 
                     format_str: str = "%Y-%m-%d") -> List[str]:
    """Generate a list of dates between start and end date.
    
    Args:
        start_date: Start date
        end_date: End date
        format_str: Output date format
        
    Returns:
        List of formatted date strings
    """
    start_dt = parse_date(start_date)
    end_dt = parse_date(end_date)
    
    date_list = []
    current_date = start_dt
    
    while current_date <= end_dt:
        date_list.append(current_date.strftime(format_str))
        current_date += timedelta(days=1)
    
    return date_list


def get_time_features(timestamp: Union[datetime, pd.Timestamp, str]) -> dict:
    """Extract time-based features from a timestamp.
    
    Args:
        timestamp: Input timestamp
        
    Returns:
        Dictionary of time-based features
    """
    dt = parse_date(timestamp)
    
    # Extract basic time features
    features = {
        'year': dt.year,
        'month': dt.month,
        'day': dt.day,
        'hour': dt.hour,
        'minute': dt.minute,
        'second': dt.second,
        'weekday': dt.weekday(),  # Monday is 0, Sunday is 6
        'day_of_year': dt.timetuple().tm_yday,
        'week_of_year': dt.isocalendar()[1],
        'quarter': (dt.month - 1) // 3 + 1,
        'is_weekend': int(dt.weekday() >= 5),  # Saturday/Sunday
        'is_month_start': int(dt.day == 1),
        'is_month_end': int(dt.day == calendar.monthrange(dt.year, dt.month)[1]),
        'is_quarter_start': int((dt.month % 3 == 1) and (dt.day == 1)),
        'is_quarter_end': int(((dt.month % 3 == 0) and (dt.day == calendar.monthrange(dt.year, dt.month)[1]))),
        'is_year_start': int((dt.month == 1) and (dt.day == 1)),
        'is_year_end': int((dt.month == 12) and (dt.day == 31)),
    }
    
    # Cyclical encoding for periodic features
    features['month_sin'] = np.sin(2 * np.pi * dt.month / 12)
    features['month_cos'] = np.cos(2 * np.pi * dt.month / 12)
    features['day_sin'] = np.sin(2 * np.pi * dt.day / 31)
    features['day_cos'] = np.cos(2 * np.pi * dt.day / 31)
    features['weekday_sin'] = np.sin(2 * np.pi * dt.weekday() / 7)
    features['weekday_cos'] = np.cos(2 * np.pi * dt.weekday() / 7)
    features['hour_sin'] = np.sin(2 * np.pi * dt.hour / 24)
    features['hour_cos'] = np.cos(2 * np.pi * dt.hour / 24)
    
    return features


def time_since_last_event(event_dates: List[Union[str, datetime]], 
                        reference_date: Union[str, datetime] = None) -> List[float]:
    """Calculate time since last event for each date in the list.
    
    Args:
        event_dates: List of event dates
        reference_date: Reference date (defaults to current date)
        
    Returns:
        List of days since last event for each date
    """
    if reference_date is None:
        reference_date = datetime.now()
    else:
        reference_date = parse_date(reference_date)
    
    parsed_dates = [parse_date(d) for d in event_dates]
    
    # Calculate time differences
    time_diffs = []
    for i, current_date in enumerate(parsed_dates):
        if i == 0:
            # For the first date, calculate from reference date
            time_diff = abs((reference_date - current_date).days)
        else:
            # For subsequent dates, calculate from previous event
            time_diff = abs((parsed_dates[i-1] - current_date).days)
        
        time_diffs.append(time_diff)
    
    return time_diffs


def aggregate_by_time_period(df: pd.DataFrame, 
                           date_column: str, 
                           aggregation_column: str, 
                           period: str = 'M') -> pd.DataFrame:
    """Aggregate data by time period.
    
    Args:
        df: Input DataFrame
        date_column: Name of the date column
        aggregation_column: Name of the column to aggregate
        period: Time period ('D' for daily, 'W' for weekly, 'M' for monthly, 'Q' for quarterly, 'Y' for yearly)
        
    Returns:
        Aggregated DataFrame
    """
    # Ensure the date column is datetime type
    df[date_column] = pd.to_datetime(df[date_column])
    
    # Set date column as index for resampling
    temp_df = df.set_index(date_column)
    
    # Perform aggregation based on period
    aggregated = temp_df[aggregation_column].resample(period).agg(['mean', 'sum', 'count', 'std']).reset_index()
    
    # Rename columns for clarity
    aggregated.columns = [date_column, f'{aggregation_column}_mean', f'{aggregation_column}_sum', 
                          f'{aggregation_column}_count', f'{aggregation_column}_std']
    
    return aggregated


def detect_seasonality(data: Union[pd.Series, List], 
                      date_index: Union[pd.DatetimeIndex, List] = None,
                      max_period: int = 365) -> dict:
    """Detect seasonality in time series data.
    
    Args:
        data: Time series data
        date_index: Date index for the data
        max_period: Maximum period to check for seasonality
        
    Returns:
        Dictionary containing detected seasonal periods and strengths
    """
    if isinstance(data, list):
        data = pd.Series(data)
    
    if date_index is not None:
        data.index = pd.to_datetime(date_index)
    
    # Detrend the data
    detrended = data - data.rolling(window=7, center=True).mean()
    
    # Calculate autocorrelation for different lags
    autocorr = {}
    for lag in range(1, min(max_period, len(data)//2)):
        corr = detrended.corr(detrended.shift(lag))
        if not np.isnan(corr):
            autocorr[lag] = corr
    
    # Find peaks in autocorrelation
    seasonal_periods = {}
    if autocorr:
        # Sort by correlation strength
        sorted_corr = sorted(autocorr.items(), key=lambda x: x[1], reverse=True)
        # Take top 5 periods
        for period, strength in sorted_corr[:5]:
            if strength > 0.1:  # Only consider significant correlations
                seasonal_periods[period] = strength
    
    return seasonal_periods


def is_business_day(date: Union[str, datetime]) -> bool:
    """Check if a given date is a business day (Monday-Friday).
    
    Args:
        date: Date to check
        
    Returns:
        True if business day, False otherwise
    """
    dt = parse_date(date)
    return dt.weekday() < 5  # Monday to Friday


def get_business_days_between(start_date: Union[str, datetime], 
                            end_date: Union[str, datetime]) -> int:
    """Count business days between two dates.
    
    Args:
        start_date: Start date
        end_date: End date
        
    Returns:
        Number of business days between the dates
    """
    start_dt = parse_date(start_date)
    end_dt = parse_date(end_date)
    
    # Swap if start date is after end date
    if start_dt > end_dt:
        start_dt, end_dt = end_dt, start_dt
    
    # Count business days
    business_days = 0
    current_date = start_dt
    
    while current_date <= end_dt:
        if is_business_day(current_date):
            business_days += 1
        current_date += timedelta(days=1)
    
    return business_days