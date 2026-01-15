import numpy as np
from typing import Union, Dict, List, Optional, Tuple
from sklearn.metrics import (
    mean_squared_error, mean_absolute_error, r2_score, 
    accuracy_score, precision_score, recall_score, f1_score,
    roc_auc_score, average_precision_score
)
from sklearn.preprocessing import label_binarize
from scipy.stats import pearsonr, spearmanr


def calculate_metrics(
    y_true: Union[np.ndarray, List], 
    y_pred: Union[np.ndarray, List],
    y_pred_proba: Optional[Union[np.ndarray, List]] = None,
    task_type: str = 'regression'
) -> Dict[str, float]:
    """Calculate appropriate metrics based on task type.
    
    Args:
        y_true: True labels/values
        y_pred: Predicted labels/values
        y_pred_proba: Predicted probabilities (for classification)
        task_type: Type of task ('regression', 'classification', 'multiclass')
        
    Returns:
        Dictionary of calculated metrics
    """
    y_true = np.array(y_true)
    y_pred = np.array(y_pred)
    
    metrics = {}
    
    if task_type == 'regression':
        metrics['mse'] = mean_squared_error(y_true, y_pred)
        metrics['mae'] = mean_absolute_error(y_true, y_pred)
        metrics['rmse'] = np.sqrt(metrics['mse'])
        metrics['r2'] = r2_score(y_true, y_pred)
        
        # Correlation coefficient
        corr, _ = pearsonr(y_true.flatten(), y_pred.flatten())
        metrics['correlation'] = corr if not np.isnan(corr) else 0.0
        
    elif task_type == 'classification':
        metrics['accuracy'] = accuracy_score(y_true, y_pred)
        metrics['precision'] = precision_score(y_true, y_pred, average='weighted', zero_division=0)
        metrics['recall'] = recall_score(y_true, y_pred, average='weighted', zero_division=0)
        metrics['f1'] = f1_score(y_true, y_pred, average='weighted', zero_division=0)
        
        if y_pred_proba is not None:
            metrics['auc_roc'] = roc_auc_score(y_true, y_pred_proba, average='weighted', multi_class='ovr')
            metrics['avg_precision'] = average_precision_score(y_true, y_pred_proba, average='weighted')
            
    elif task_type == 'multiclass':
        metrics['accuracy'] = accuracy_score(y_true, y_pred)
        metrics['precision_macro'] = precision_score(y_true, y_pred, average='macro', zero_division=0)
        metrics['precision_micro'] = precision_score(y_true, y_pred, average='micro', zero_division=0)
        metrics['recall_macro'] = recall_score(y_true, y_pred, average='macro', zero_division=0)
        metrics['recall_micro'] = recall_score(y_true, y_pred, average='micro', zero_division=0)
        metrics['f1_macro'] = f1_score(y_true, y_pred, average='macro', zero_division=0)
        metrics['f1_micro'] = f1_score(y_true, y_pred, average='micro', zero_division=0)
        
        if y_pred_proba is not None:
            metrics['auc_roc'] = roc_auc_score(y_true, y_pred_proba, average='weighted', multi_class='ovr')
            metrics['avg_precision'] = average_precision_score(y_true, y_pred_proba, average='weighted')
    
    return metrics


def precision_at_k(
    y_true: Union[np.ndarray, List], 
    y_pred_proba: Union[np.ndarray, List], 
    k: int = 10
) -> float:
    """Calculate precision at k for ranking/recommendation systems.
    
    Args:
        y_true: True labels (binary values)
        y_pred_proba: Predicted probabilities or scores
        k: Number of top items to consider
        
    Returns:
        Precision at k score
    """
    y_true = np.array(y_true)
    y_pred_proba = np.array(y_pred_proba)
    
    # Get indices of top k predictions
    top_k_indices = np.argsort(y_pred_proba)[::-1][:k]
    
    # Calculate precision at k
    top_k_labels = y_true[top_k_indices]
    precision_k = np.sum(top_k_labels) / len(top_k_labels)
    
    return precision_k


def recall_at_k(
    y_true: Union[np.ndarray, List], 
    y_pred_proba: Union[np.ndarray, List], 
    k: int = 10
) -> float:
    """Calculate recall at k for ranking/recommendation systems.
    
    Args:
        y_true: True labels (binary values)
        y_pred_proba: Predicted probabilities or scores
        k: Number of top items to consider
        
    Returns:
        Recall at k score
    """
    y_true = np.array(y_true)
    y_pred_proba = np.array(y_pred_proba)
    
    # Get indices of top k predictions
    top_k_indices = np.argsort(y_pred_proba)[::-1][:k]
    
    # Calculate recall at k
    top_k_labels = y_true[top_k_indices]
    positive_count = np.sum(y_true)
    
    if positive_count == 0:
        return 0.0
    
    recall_k = np.sum(top_k_labels) / positive_count
    
    return recall_k


def mean_average_precision(
    y_true: List[List[int]], 
    y_pred_proba: List[List[float]]
) -> float:
    """Calculate mean average precision for multiple queries/rankings.
    
    Args:
        y_true: List of true labels for each query (binary values)
        y_pred_proba: List of predicted probabilities for each query
        
    Returns:
        Mean average precision score
    """
    aps = []
    for true, pred in zip(y_true, y_pred_proba):
        ap = average_precision_score(true, pred)
        aps.append(ap if not np.isnan(ap) else 0.0)
    
    return np.mean(aps)


def ndcg_score(
    y_true: Union[np.ndarray, List], 
    y_pred_proba: Union[np.ndarray, List], 
    k: int = 10
) -> float:
    """Calculate normalized discounted cumulative gain at k.
    
    Args:
        y_true: True relevance scores
        y_pred_proba: Predicted relevance scores
        k: Number of top items to consider
        
    Returns:
        NDCG@k score
    """
    y_true = np.array(y_true)
    y_pred_proba = np.array(y_pred_proba)
    
    # Sort by predicted scores in descending order
    sorted_indices = np.argsort(y_pred_proba)[::-1]
    y_true_sorted = y_true[sorted_indices][:k]
    
    # Calculate DCG@k
    dcg = np.sum(y_true_sorted / np.log2(np.arange(2, len(y_true_sorted) + 2)))
    
    # Calculate ideal DCG@k
    y_true_sorted_ideal = np.sort(y_true)[::-1][:k]
    idcg = np.sum(y_true_sorted_ideal / np.log2(np.arange(2, len(y_true_sorted_ideal) + 2)))
    
    # Return normalized score
    return dcg / idcg if idcg > 0 else 0.0