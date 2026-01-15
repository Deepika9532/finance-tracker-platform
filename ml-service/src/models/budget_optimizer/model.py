"""Budget optimizer model for Finance Tracker Platform."""

from typing import Any, Dict, List, Optional, Union
from datetime import datetime
import numpy as np
import pandas as pd
from sklearn.linear_model import LinearRegression
from sklearn.ensemble import RandomForestRegressor
from scipy.optimize import minimize
import warnings

from models.base_model import BaseModel
from config import get_logger

logger = get_logger(__name__)


class BudgetOptimizer(BaseModel):
    """Model to optimize budget allocation across categories to maximize savings."""
    
    def __init__(self, model_config: Optional[Dict[str, Any]] = None):
        """Initialize budget optimizer.
        
        Args:
            model_config: Configuration for the model
        """
        super().__init__(model_config)
        
        # Set default config
        default_config = {
            "model_type": "linear_regression",  # Options: linear_regression, random_forest
            "n_estimators": 100,
            "max_depth": 10,
            "random_state": 42,
            "optimization_algorithm": "scipy",  # Options: scipy, custom_gradient
            "savings_target": 0.2,  # Target savings rate (20%)
            "categories": [
                "groceries", "dining", "transportation", "shopping", 
                "utilities", "entertainment", "healthcare", "education",
                "travel", "personal_care", "other"
            ],
            "feature_names": [
                "income", "savings_rate", "groceries_ratio", "dining_ratio", 
                "transportation_ratio", "shopping_ratio", "utilities_ratio",
                "entertainment_ratio", "healthcare_ratio", "education_ratio",
                "travel_ratio", "personal_care_ratio", "other_ratio"
            ]
        }
        
        if model_config:
            default_config.update(model_config)
        
        self.model_config = default_config
        
        # Initialize the underlying model based on config
        self._init_model()
        
        # Optimization parameters
        self.savings_target = self.model_config.get("savings_target", 0.2)
        self.categories = self.model_config.get("categories", [])
        
        logger.info("BudgetOptimizer initialized")
    
    def _init_model(self):
        """Initialize the underlying ML model based on configuration."""
        model_type = self.model_config.get("model_type", "linear_regression")
        
        if model_type == "linear_regression":
            self.model = LinearRegression()
        elif model_type == "random_forest":
            self.model = RandomForestRegressor(
                n_estimators=self.model_config.get("n_estimators", 100),
                max_depth=self.model_config.get("max_depth", 10),
                random_state=self.model_config.get("random_state", 42),
                n_jobs=-1
            )
        else:
            raise ValueError(f"Unsupported model type: {model_type}")
    
    def train(self, X: Union[np.ndarray, pd.DataFrame], y: Union[np.ndarray, pd.Series], **kwargs) -> Dict[str, Any]:
        """Train the budget optimization model.
        
        Args:
            X: Training features (budget allocations and financial data)
            y: Training targets (savings rates achieved)
            **kwargs: Additional training parameters
            
        Returns:
            Dictionary with training metrics
        """
        try:
            # Validate features
            if not self.validate_features(X):
                raise ValueError("Feature validation failed")
            
            # Preprocess features
            X_processed = self.preprocess_features(X)
            
            # Train the model
            self.model.fit(X_processed, y)
            
            # Update training status
            self.is_trained = True
            self.last_trained_at = datetime.now()
            
            # Calculate training metrics
            y_pred = self.model.predict(X_processed)
            mse = np.mean((y - y_pred) ** 2)
            mae = np.mean(np.abs(y - y_pred))
            r2 = self.model.score(X_processed, y)
            
            self.training_metrics = {
                "mse": float(mse),
                "mae": float(mae),
                "r2": float(r2),
                "training_samples": len(y),
                "training_date": self.last_trained_at.isoformat()
            }
            
            logger.info(f"BudgetOptimizer trained with MSE: {mse:.4f}, R²: {r2:.4f}")
            return self.training_metrics
            
        except Exception as e:
            logger.error(f"Error training BudgetOptimizer: {str(e)}")
            raise
    
    def predict(self, X: Union[np.ndarray, pd.DataFrame], **kwargs) -> Union[np.ndarray, pd.Series]:
        """Predict optimal budget allocations.
        
        Args:
            X: Input features for budget optimization
            **kwargs: Additional prediction parameters
            
        Returns:
            Predicted optimal budget allocations
        """
        try:
            if not self.is_trained:
                raise ValueError("Model must be trained before making predictions")
            
            # Validate features
            if not self.validate_features(X):
                raise ValueError("Feature validation failed")
            
            # Preprocess features
            X_processed = self.preprocess_features(X)
            
            # Make predictions
            predictions = self.model.predict(X_processed)
            
            logger.info(f"Made budget optimization predictions for {len(predictions)} samples")
            return predictions
            
        except Exception as e:
            logger.error(f"Error making predictions with BudgetOptimizer: {str(e)}")
            raise
    
    def optimize_budget(
        self, 
        income: float, 
        current_allocations: Dict[str, float], 
        constraints: Optional[Dict[str, Any]] = None
    ) -> Dict[str, Any]:
        """Optimize budget allocation given income and constraints.
        
        Args:
            income: Monthly income
            current_allocations: Current budget allocations by category
            constraints: Additional constraints for optimization
            
        Returns:
            Dictionary with optimized budget allocation
        """
        try:
            if not self.is_trained:
                raise ValueError("Model must be trained before optimization")
            
            # Prepare optimization constraints
            total_income = income
            category_constraints = constraints or {}
            
            # Define objective function to maximize savings
            def objective(allocation_ratios):
                # Calculate total spending
                total_spending = sum(allocation_ratios)
                savings_rate = (total_income - total_income * total_spending) / total_income
                
                # Objective: maximize savings (negative for minimization)
                return -savings_rate
            
            # Define constraints
            constraints_list = []
            
            # Budget constraint: allocations should not exceed income
            def budget_constraint(allocation_ratios):
                return total_income - sum(allocation_ratios * total_income)
            
            constraints_list.append({'type': 'ineq', 'fun': budget_constraint})
            
            # Category-specific constraints
            for i, category in enumerate(self.categories):
                if category in category_constraints:
                    min_val = category_constraints[category].get('min', 0)
                    max_val = category_constraints[category].get('max', float('inf'))
                    
                    def category_min_constraint(allocation_ratios, idx=i, min_val=min_val):
                        return allocation_ratios[idx] - min_val
                    
                    def category_max_constraint(allocation_ratios, idx=i, max_val=max_val):
                        return max_val - allocation_ratios[idx]
                    
                    constraints_list.append({'type': 'ineq', 'fun': category_min_constraint})
                    constraints_list.append({'type': 'ineq', 'fun': category_max_constraint})
            
            # Initial guess (current allocation ratios)
            initial_ratios = np.array([
                current_allocations.get(cat, 0.1) / total_income for cat in self.categories
            ])
            
            # Bounds for each category (0 to 1, representing ratio of income)
            bounds = [(0, 1) for _ in self.categories]
            
            # Perform optimization
            result = minimize(
                objective,
                initial_ratios,
                method='SLSQP',
                bounds=bounds,
                constraints=constraints_list
            )
            
            if not result.success:
                logger.warning(f"Optimization did not converge: {result.message}")
            
            # Convert optimized ratios back to dollar amounts
            optimized_allocations = result.x * total_income
            optimized_dict = dict(zip(self.categories, optimized_allocations))
            
            # Calculate resulting savings
            total_spending = sum(optimized_allocations)
            savings = total_income - total_spending
            savings_rate = savings / total_income if total_income > 0 else 0
            
            optimization_result = {
                "income": total_income,
                "optimized_allocations": optimized_dict,
                "total_spending": float(total_spending),
                "savings": float(savings),
                "savings_rate": float(savings_rate),
                "optimization_success": bool(result.success),
                "optimization_message": result.message,
                "optimization_iterations": result.nit
            }
            
            logger.info(f"Budget optimization completed - Savings rate: {savings_rate:.2%}")
            return optimization_result
            
        except Exception as e:
            logger.error(f"Error optimizing budget: {str(e)}")
            raise
    
    def evaluate(self, X: Union[np.ndarray, pd.DataFrame], y: Union[np.ndarray, pd.Series], **kwargs) -> Dict[str, Any]:
        """Evaluate the budget optimization model.
        
        Args:
            X: Evaluation features
            y: True savings rates
            **kwargs: Additional evaluation parameters
            
        Returns:
            Dictionary with evaluation metrics
        """
        try:
            # Make predictions
            y_pred = self.predict(X)
            
            # Calculate metrics
            mse = np.mean((y - y_pred) ** 2)
            mae = np.mean(np.abs(y - y_pred))
            r2 = self.model.score(self.preprocess_features(X), y)
            
            evaluation_metrics = {
                "mse": float(mse),
                "mae": float(mae),
                "r2": float(r2),
                "evaluation_samples": len(y),
                "evaluated_at": datetime.now().isoformat()
            }
            
            logger.info(f"BudgetOptimizer evaluation - MSE: {mse:.4f}, R²: {r2:.4f}")
            return evaluation_metrics
            
        except Exception as e:
            logger.error(f"Error evaluating BudgetOptimizer: {str(e)}")
            raise
    
    def suggest_budget_improvements(
        self, 
        current_budget: Dict[str, float], 
        income: float
    ) -> Dict[str, Any]:
        """Suggest improvements to current budget allocation.
        
        Args:
            current_budget: Current budget allocation by category
            income: Monthly income
            
        Returns:
            Dictionary with suggested improvements
        """
        suggestions = []
        
        # Calculate current spending ratios
        total_spending = sum(current_budget.values())
        current_ratios = {cat: current_budget.get(cat, 0) / income for cat in self.categories}
        
        # Identify categories that might be optimized
        for category in self.categories:
            current_ratio = current_ratios.get(category, 0)
            
            # Placeholder logic - in a real implementation, this would use
            # model predictions about optimal allocations
            if category in ['dining', 'entertainment', 'shopping']:
                if current_ratio > 0.15:  # More than 15% on discretionary spending
                    suggested_reduction = (current_ratio - 0.12) * income  # Reduce to 12%
                    if suggested_reduction > 0:
                        suggestions.append({
                            "category": category,
                            "current_amount": current_budget.get(category, 0),
                            "suggested_action": "reduce",
                            "suggested_amount": current_budget.get(category, 0) - suggested_reduction,
                            "potential_savings": suggested_reduction,
                            "rationale": f"Reduce {category} spending to free up funds for savings"
                        })
            elif category in ['utilities', 'groceries']:
                if current_ratio > 0.25:  # More than 25% on necessities
                    suggestions.append({
                        "category": category,
                        "current_amount": current_budget.get(category, 0),
                        "suggested_action": "review",
                        "suggested_amount": current_budget.get(category, 0),
                        "potential_savings": 0,
                        "rationale": f"Consider reviewing {category} expenses for potential savings"
                    })
        
        # Calculate impact of suggestions
        total_potential_savings = sum(suggestion["potential_savings"] for suggestion in suggestions)
        new_savings_rate = ((income - total_spending + total_potential_savings) / income) if income > 0 else 0
        current_savings_rate = ((income - total_spending) / income) if income > 0 else 0
        
        improvement_suggestions = {
            "current_savings_rate": current_savings_rate,
            "projected_savings_rate": new_savings_rate,
            "potential_savings_increase": new_savings_rate - current_savings_rate,
            "total_potential_savings": total_potential_savings,
            "suggestions": suggestions,
            "suggestions_generated_at": datetime.now().isoformat()
        }
        
        return improvement_suggestions
    
    def get_optimal_allocation_for_target(
        self, 
        income: float, 
        target_savings_rate: float
    ) -> Dict[str, Any]:
        """Calculate optimal allocation to achieve a target savings rate.
        
        Args:
            income: Monthly income
            target_savings_rate: Desired savings rate
            
        Returns:
            Dictionary with optimal allocation to reach target
        """
        if target_savings_rate >= 1.0:
            raise ValueError("Target savings rate cannot be 100% or more")
        
        # Calculate available spending
        available_spending = income * (1 - target_savings_rate)
        
        # Distribute available spending across categories
        # Using a simple proportional allocation based on typical spending patterns
        category_weights = {
            "groceries": 0.12,
            "dining": 0.06,
            "transportation": 0.10,
            "shopping": 0.08,
            "utilities": 0.08,
            "entertainment": 0.05,
            "healthcare": 0.05,
            "education": 0.03,
            "travel": 0.03,
            "personal_care": 0.03,
            "other": 0.02
        }
        
        # Normalize weights to sum to 1
        total_weight = sum(category_weights.values())
        normalized_weights = {k: v/total_weight for k, v in category_weights.items()}
        
        # Calculate allocations
        allocations = {}
        for category in self.categories:
            weight = normalized_weights.get(category, 0.01)  # Default small allocation
            allocations[category] = available_spending * weight
        
        result = {
            "income": income,
            "target_savings_rate": target_savings_rate,
            "achieved_savings_rate": target_savings_rate,
            "total_spending": available_spending,
            "category_allocations": allocations,
            "savings_amount": income * target_savings_rate,
            "calculated_at": datetime.now().isoformat()
        }
        
        return result