"""Budget optimization engine for Finance Tracker Platform."""

from typing import Any, Dict, List, Optional, Union
import numpy as np
import pandas as pd
from datetime import datetime
from scipy.optimize import minimize, differential_evolution
from sklearn.preprocessing import StandardScaler
from sklearn.linear_model import LinearRegression
from sklearn.ensemble import RandomForestRegressor
import warnings

from config import get_logger

logger = get_logger(__name__)


class BudgetOptimizationEngine:
    """Advanced optimization engine for budget allocation."""
    
    def __init__(self, config: Optional[Dict[str, Any]] = None):
        """Initialize budget optimization engine.
        
        Args:
            config: Configuration for the optimization engine
        """
        self.config = config or {}
        self.models = {}
        self.scalers = {}
        self.budget_history = []
        self.optimization_history = []
        self.is_fitted = False
        
        # Optimization parameters
        self.savings_target = self.config.get('savings_target', 0.2)
        self.penalty_factor = self.config.get('penalty_factor', 10.0)
        self.risk_tolerance = self.config.get('risk_tolerance', 0.5)
        
        # Initialize optimization models
        self._init_models()
        
        logger.info("BudgetOptimizationEngine initialized")
    
    def _init_models(self):
        """Initialize multiple optimization models."""
        # Regression model for predicting savings based on allocations
        self.models['regression'] = LinearRegression()
        
        # Random forest model for more complex relationships
        self.models['random_forest'] = RandomForestRegressor(
            n_estimators=self.config.get('n_estimators', 100),
            max_depth=self.config.get('max_depth', 10),
            random_state=self.config.get('random_state', 42)
        )
        
        # Initialize scalers
        self.scalers['regression'] = StandardScaler()
        self.scalers['random_forest'] = StandardScaler()
        
        logger.info(f"Initialized models: {list(self.models.keys())}")
    
    def fit(self, df: pd.DataFrame, target_column: str = 'savings_rate') -> 'BudgetOptimizationEngine':
        """Fit the optimization engine on historical budget data.
        
        Args:
            df: Dataframe with historical budget allocation and savings data
            target_column: Name of the column with savings rates
            
        Returns:
            Self for chaining
        """
        # Prepare features for modeling
        X, y = self._prepare_features_and_targets(df, target_column)
        
        # Fit each model
        for model_name, model in self.models.items():
            logger.info(f"Fitting {model_name} model")
            
            # Scale features
            X_scaled = self.scalers[model_name].fit_transform(X)
            
            # Fit the model
            model.fit(X_scaled, y)
        
        self.is_fitted = True
        logger.info(f"BudgetOptimizationEngine fitted on {len(df)} samples")
        return self
    
    def optimize_budget(
        self, 
        income: float, 
        current_allocations: Dict[str, float], 
        goals: Optional[Dict[str, Any]] = None,
        constraints: Optional[Dict[str, Any]] = None
    ) -> Dict[str, Any]:
        """Optimize budget allocation given income and goals.
        
        Args:
            income: Monthly income
            current_allocations: Current budget allocations by category
            goals: Financial goals to prioritize
            constraints: Additional constraints for optimization
            
        Returns:
            Dictionary with optimized budget allocation
        """
        if not self.is_fitted:
            raise ValueError("BudgetOptimizationEngine must be fitted before optimization")
        
        # Prepare categories
        categories = list(current_allocations.keys())
        n_categories = len(categories)
        
        # Prepare constraints
        all_constraints = self._prepare_constraints(income, categories, constraints or {})
        
        # Define objective function to maximize savings and meet goals
        def objective(allocation_ratios):
            # Calculate total spending and savings
            total_spending = np.sum(allocation_ratios) * income
            savings = income - total_spending
            savings_rate = savings / income if income > 0 else 0
            
            # Primary objective: maximize savings
            savings_objective = -savings_rate  # Negative for maximization
            
            # Secondary objectives: meet goals and constraints
            goal_penalty = 0
            if goals:
                goal_penalty = self._calculate_goal_penalty(allocation_ratios, goals, income, categories)
            
            # Constraint penalties
            constraint_penalty = self._calculate_constraint_penalty(allocation_ratios, all_constraints)
            
            # Risk adjustment based on allocation concentration
            risk_penalty = self._calculate_risk_penalty(allocation_ratios)
            
            # Combine objectives
            total_objective = (
                savings_objective + 
                self.penalty_factor * (goal_penalty + constraint_penalty) + 
                self.risk_tolerance * risk_penalty
            )
            
            return total_objective
        
        # Initial guess based on current allocation ratios
        current_totals = np.array([current_allocations[cat] for cat in categories])
        initial_ratios = current_totals / income
        initial_ratios = np.clip(initial_ratios, 0.001, 0.999)  # Avoid 0 or 1 ratios
        
        # Bounds for each category (0.001 to 0.999, representing ratio of income)
        bounds = [(0.001, 0.999) for _ in categories]
        
        # Perform optimization using differential evolution (more robust)
        result = differential_evolution(
            objective,
            bounds,
            seed=self.config.get('random_seed', 42),
            maxiter=self.config.get('max_iterations', 1000),
            popsize=self.config.get('population_size', 15)
        )
        
        if not result.success:
            logger.warning(f"Optimization did not converge: {result.message}")
        
        # Convert optimized ratios back to dollar amounts
        optimized_ratios = result.x
        optimized_allocations = dict(zip(categories, optimized_ratios * income))
        
        # Calculate resulting financials
        total_spending = sum(optimized_ratios * income)
        savings = income - total_spending
        savings_rate = savings / income if income > 0 else 0
        
        optimization_result = {
            "income": income,
            "optimized_allocations": optimized_allocations,
            "current_allocations": current_allocations,
            "total_spending": float(total_spending),
            "savings": float(savings),
            "savings_rate": float(savings_rate),
            "optimization_success": bool(result.success),
            "optimization_message": result.message,
            "optimization_iterations": result.nit,
            "optimization_method": "differential_evolution",
            "goals_considered": goals or {},
            "constraints_applied": constraints or {}
        }
        
        # Add goal achievement metrics
        if goals:
            optimization_result["goal_achievement"] = self._evaluate_goals(
                optimized_ratios, goals, income, categories
            )
        
        # Record optimization history
        self.optimization_history.append({
            "timestamp": datetime.now().isoformat(),
            "income": income,
            "savings_rate": float(savings_rate),
            "success": bool(result.success)
        })
        
        logger.info(f"Budget optimization completed - Savings rate: {savings_rate:.2%}")
        return optimization_result
    
    def _prepare_features_and_targets(self, df: pd.DataFrame, target_column: str) -> tuple:
        """Prepare features and targets for model training.
        
        Args:
            df: Input dataframe
            target_column: Name of target column
            
        Returns:
            Tuple of (features, targets)
        """
        # Identify category columns (those that likely represent budget allocations)
        category_cols = [col for col in df.columns if col.endswith('_allocation') or col.endswith('_budget')]
        
        if not category_cols:
            # If no explicit allocation columns, try to infer from common category names
            common_cats = ['groceries', 'dining', 'transportation', 'shopping', 'utilities', 
                          'entertainment', 'healthcare', 'education', 'travel', 'personal_care', 'other']
            category_cols = [col for col in common_cats if col in df.columns]
        
        if not category_cols:
            raise ValueError("No category columns found in the dataframe")
        
        # Prepare feature matrix
        X = df[category_cols].values
        y = df[target_column].values
        
        # Ensure features are ratios (divide by income if income column exists)
        if 'income' in df.columns:
            income_vals = df['income'].values.reshape(-1, 1)
            X = X / income_vals  # Convert to ratios
        
        return X, y
    
    def _prepare_constraints(
        self, 
        income: float, 
        categories: List[str], 
        constraints: Dict[str, Any]
    ) -> List[Dict[str, Any]]:
        """Prepare constraints for optimization.
        
        Args:
            income: Monthly income
            categories: List of budget categories
            constraints: User-defined constraints
            
        Returns:
            List of constraint dictionaries
        """
        all_constraints = []
        
        # Budget constraint: total allocations should not exceed income
        def budget_constraint(allocation_ratios):
            return 1.0 - np.sum(allocation_ratios)  # Must be >= 0
        
        all_constraints.append({'type': 'ineq', 'fun': budget_constraint})
        
        # Category-specific constraints
        for i, category in enumerate(categories):
            if category in constraints:
                min_ratio = constraints[category].get('min_ratio', 0)
                max_ratio = constraints[category].get('max_ratio', 1.0)
                min_amount = constraints[category].get('min_amount', 0)
                max_amount = constraints[category].get('max_amount', income)
                
                # Convert amounts to ratios if provided
                if min_amount > 0:
                    min_ratio = max(min_ratio, min_amount / income)
                if max_amount < income:
                    max_ratio = min(max_ratio, max_amount / income)
                
                def category_min_constraint(allocation_ratios, idx=i, min_val=min_ratio):
                    return allocation_ratios[idx] - min_val
                
                def category_max_constraint(allocation_ratios, idx=i, max_val=max_ratio):
                    return max_val - allocation_ratios[idx]
                
                all_constraints.append({'type': 'ineq', 'fun': category_min_constraint})
                all_constraints.append({'type': 'ineq', 'fun': category_max_constraint})
        
        return all_constraints
    
    def _calculate_goal_penalty(
        self, 
        allocation_ratios: np.ndarray, 
        goals: Dict[str, Any], 
        income: float, 
        categories: List[str]
    ) -> float:
        """Calculate penalty for not meeting goals.
        
        Args:
            allocation_ratios: Current allocation ratios
            goals: Financial goals
            income: Monthly income
            categories: Budget categories
            
        Returns:
            Penalty value
        """
        penalty = 0.0
        
        # Goal types: savings_target, debt_reduction, investment, etc.
        if 'savings_target' in goals:
            target_rate = goals['savings_target']
            current_savings_rate = 1.0 - np.sum(allocation_ratios)
            if current_savings_rate < target_rate:
                penalty += (target_rate - current_savings_rate) ** 2
        
        # Category-specific goals
        for i, category in enumerate(categories):
            if category in goals:
                goal_data = goals[category]
                allocated_amount = allocation_ratios[i] * income
                
                if 'target_amount' in goal_data:
                    target_amount = goal_data['target_amount']
                    penalty += (allocated_amount - target_amount) ** 2 / (income ** 2)
                elif 'target_ratio' in goal_data:
                    target_ratio = goal_data['target_ratio']
                    penalty += (allocation_ratios[i] - target_ratio) ** 2
        
        return penalty
    
    def _calculate_constraint_penalty(self, allocation_ratios: np.ndarray, constraints: List[Dict[str, Any]]) -> float:
        """Calculate penalty for violating constraints.
        
        Args:
            allocation_ratios: Current allocation ratios
            constraints: List of constraints
            
        Returns:
            Penalty value
        """
        penalty = 0.0
        
        for constraint in constraints:
            violation = -constraint['fun'](allocation_ratios)  # Negative because we want fun >= 0
            if violation > 0:
                penalty += violation ** 2
        
        return penalty
    
    def _calculate_risk_penalty(self, allocation_ratios: np.ndarray) -> float:
        """Calculate penalty for risky allocation concentration.
        
        Args:
            allocation_ratios: Current allocation ratios
            
        Returns:
            Risk penalty value
        """
        # Penalize concentration (allocations that are too high in one category)
        max_allocation = np.max(allocation_ratios)
        if max_allocation > 0.5:  # If any category gets more than 50%
            concentration_penalty = (max_allocation - 0.5) ** 2
        else:
            concentration_penalty = 0.0
        
        # Also penalize very uneven distributions
        entropy = -np.sum(allocation_ratios * np.log(allocation_ratios + 1e-8))
        entropy_penalty = 1.0 - (entropy / np.log(len(allocation_ratios)))  # Normalize
        
        return concentration_penalty + entropy_penalty
    
    def _evaluate_goals(
        self, 
        allocation_ratios: np.ndarray, 
        goals: Dict[str, Any], 
        income: float, 
        categories: List[str]
    ) -> Dict[str, Any]:
        """Evaluate how well the optimized allocation meets goals.
        
        Args:
            allocation_ratios: Optimized allocation ratios
            goals: Financial goals
            income: Monthly income
            categories: Budget categories
            
        Returns:
            Goal evaluation metrics
        """
        evaluation = {}
        
        if 'savings_target' in goals:
            target_rate = goals['savings_target']
            achieved_rate = 1.0 - np.sum(allocation_ratios)
            evaluation['savings_target_met'] = achieved_rate >= target_rate
            evaluation['savings_target_diff'] = achieved_rate - target_rate
        
        # Evaluate category-specific goals
        for i, category in enumerate(categories):
            if category in goals:
                goal_data = goals[category]
                allocated_amount = allocation_ratios[i] * income
                allocated_ratio = allocation_ratios[i]
                
                if 'target_amount' in goal_data:
                    target_amount = goal_data['target_amount']
                    evaluation[f'{category}_target_met'] = allocated_amount >= target_amount
                    evaluation[f'{category}_target_diff'] = allocated_amount - target_amount
                elif 'target_ratio' in goal_data:
                    target_ratio = goal_data['target_ratio']
                    evaluation[f'{category}_target_met'] = allocated_ratio >= target_ratio
                    evaluation[f'{category}_target_diff'] = allocated_ratio - target_ratio
        
        return evaluation
    
    def get_recommendation_summary(self, optimization_result: Dict[str, Any]) -> Dict[str, Any]:
        """Get a summary of the optimization recommendations.
        
        Args:
            optimization_result: Result from optimize_budget
            
        Returns:
            Recommendation summary
        """
        current_allocations = optimization_result['current_allocations']
        optimized_allocations = optimization_result['optimized_allocations']
        income = optimization_result['income']
        
        # Calculate differences
        changes = {}
        for category in current_allocations.keys():
            current = current_allocations.get(category, 0)
            optimized = optimized_allocations.get(category, 0)
            change_amount = optimized - current
            change_percent = (change_amount / current * 100) if current != 0 else 0
            
            changes[category] = {
                "current_amount": current,
                "recommended_amount": optimized,
                "change_amount": change_amount,
                "change_percentage": change_percent
            }
        
        # Identify biggest changes
        changes_sorted = sorted(changes.items(), 
                               key=lambda x: abs(x[1]['change_percentage']), 
                               reverse=True)
        biggest_changes = changes_sorted[:3]  # Top 3 changes
        
        summary = {
            "income": income,
            "current_savings_rate": optimization_result['savings_rate'],
            "recommended_changes": changes,
            "biggest_changes": {
                category: change_info for category, change_info in biggest_changes
            },
            "total_change": sum(change['change_amount'] for change in changes.values()),
            "recommendation_date": datetime.now().isoformat()
        }
        
        return summary
    
    def add_budget_history(self, budget_data: Dict[str, Any]):
        """Add budget allocation to history.
        
        Args:
            budget_data: Budget allocation data
        """
        self.budget_history.append({
            "timestamp": datetime.now().isoformat(),
            **budget_data
        })
    
    def get_optimization_insights(self) -> Dict[str, Any]:
        """Get insights from optimization history.
        
        Returns:
            Optimization insights
        """
        if not self.optimization_history:
            return {"message": "No optimization history available"}
        
        # Calculate statistics
        savings_rates = [opt['savings_rate'] for opt in self.optimization_history if 'savings_rate' in opt]
        incomes = [opt['income'] for opt in self.optimization_history if 'income' in opt]
        
        insights = {
            "total_optimizations": len(self.optimization_history),
            "avg_savings_rate": float(np.mean(savings_rates)) if savings_rates else 0,
            "max_savings_rate": float(np.max(savings_rates)) if savings_rates else 0,
            "min_savings_rate": float(np.min(savings_rates)) if savings_rates else 0,
            "avg_income": float(np.mean(incomes)) if incomes else 0,
            "last_optimization": self.optimization_history[-1] if self.optimization_history else None
        }
        
        return insights