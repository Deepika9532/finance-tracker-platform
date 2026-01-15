// src/main/kotlin/com/finance/tracker/api/dto/response/dashboard/DashboardResponse.kt
package com.finance.tracker.api.dto.response.dashboard

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

data class DashboardResponse(
    val overview: DashboardOverview,
    val financialSnapshot: FinancialSnapshot,
    val recentActivity: RecentActivity,
    val budgets: BudgetsOverview,
    val savings: SavingsOverview,
    val predictions: PredictionsOverview,
    val alerts: List<DashboardAlert>,
    val charts: DashboardCharts,
    val quickActions: List<QuickAction>,
    val lastUpdated: LocalDateTime
)

data class DashboardOverview(
    val period: Period,
    val income: BigDecimal,
    val expense: BigDecimal,
    val savings: BigDecimal,
    val savingsRate: Double,
    val netWorth: BigDecimal? = null,
    val cashFlow: CashFlow,
    val financialHealth: FinancialHealthScore
)

data class Period(
    val startDate: LocalDate,
    val endDate: LocalDate,
    val label: String
)

data class CashFlow(
    val inflow: BigDecimal,
    val outflow: BigDecimal,
    val netFlow: BigDecimal,
    val trend: Double
)

data class FinancialHealthScore(
    val score: Int,
    val category: String, // EXCELLENT, GOOD, FAIR, POOR
    val breakdown: Map<String, Int>,
    val improvements: List<String>
)

data class FinancialSnapshot(
    val totalAssets: BigDecimal,
    val totalLiabilities: BigDecimal,
    val netWorth: BigDecimal,
    val emergencyFund: EmergencyFundStatus,
    val debtToIncomeRatio: Double,
    val savingsRate: Double,
    val creditScore: Int? = null
)

data class EmergencyFundStatus(
    val currentAmount: BigDecimal,
    val targetAmount: BigDecimal,
    val percentageComplete: Double,
    val monthsCovered: Double,
    val status: String // INSUFFICIENT, ADEQUATE, STRONG
)

data class RecentActivity(
    val transactions: List<RecentTransaction>,
    val budgetUpdates: List<BudgetUpdate],
    val savingsUpdates: List<SavingsUpdate],
    val systemNotifications: List<SystemNotification]
)

data class RecentTransaction(
    val id: String,
    val type: String,
    val amount: BigDecimal,
    val category: String,
    val description: String,
    val date: LocalDateTime,
    val icon: String? = null
)

data class BudgetUpdate(
    val budgetId: String,
    val category: String,
    val spent: BigDecimal,
    val budget: BigDecimal,
    val percentage: Double,
    val status: String
)

data class SavingsUpdate(
    val goalId: String,
    val goalName: String,
    val currentAmount: BigDecimal,
    val targetAmount: BigDecimal,
    val percentage: Double,
    val daysRemaining: Int
)

data class SystemNotification(
    val type: String,
    val title: String,
    val message: String,
    val timestamp: LocalDateTime,
    val isRead: Boolean
)

data class BudgetsOverview(
    val currentMonth: MonthBudget,
    val nextMonth: MonthBudget? = null,
    val progress: List<BudgetProgress],
    val alerts: List<BudgetAlert],
    val recommendations: List<BudgetRecommendation]
)

data class MonthBudget(
    val month: String,
    val totalBudget: BigDecimal,
    val totalSpent: BigDecimal,
    val remaining: BigDecimal,
    val percentageUsed: Double,
    val status: String
)

data class BudgetProgress(
    val categoryId: String,
    val categoryName: String,
    val spent: BigDecimal,
    val budget: BigDecimal,
    val percentage: Double,
    val status: String,
    val trend: Double
)

data class BudgetAlert(
    val type: String,
    val category: String,
    val message: String,
    val severity: String,
    val action: String? = null
)

data class BudgetRecommendation(
    val categoryId: String,
    val categoryName: String,
    val currentBudget: BigDecimal,
    val recommendedBudget: BigDecimal,
    val reason: String,
    val confidence: Double
)

data class SavingsOverview(
    val totalGoals: Int,
    val activeGoals: Int,
    val completedGoals: Int,
    val totalTarget: BigDecimal,
    val totalSaved: BigDecimal,
    val overallProgress: Double,
    val goals: List<GoalProgress],
    val monthlyContribution: BigDecimal
)

data class GoalProgress(
    val goalId: String,
    val name: String,
    val targetAmount: BigDecimal,
    val currentAmount: BigDecimal,
    val percentage: Double,
    val targetDate: LocalDate?,
    val daysRemaining: Int?,
    val monthlyContribution: BigDecimal,
    val isOnTrack: Boolean,
    val priority: String
)

data class PredictionsOverview(
    val spendingForecast: SpendingForecast,
    var incomeForecast: IncomeForecast,
    val anomalyDetections: List<AnomalyDetection],
    val recommendations: List<PredictionRecommendation]
)

data class SpendingForecast(
    val nextMonth: BigDecimal,
    val confidence: Double,
    val trend: String,
    val categoryBreakdown: Map<String, BigDecimal>
)

data class IncomeForecast(
    val nextMonth: BigDecimal,
    val confidence: Double,
    val sources: Map<String, BigDecimal>
)

data class AnomalyDetection(
    val type: String,
    val category: String,
    val amount: BigDecimal,
    val expectedAmount: BigDecimal,
    val deviation: Double,
    val date: LocalDate
)

data class PredictionRecommendation(
    val type: String,
    val title: String,
    val description: String,
    val priority: String,
    val action: String
)

data class DashboardAlert(
    val id: String,
    val type: String, // BUDGET, SAVINGS, TRANSACTION, SYSTEM
    val title: String,
    val message: String,
    val severity: String, // INFO, WARNING, CRITICAL
    val timestamp: LocalDateTime,
    val action: String? = null,
    val isDismissed: Boolean = false
)

data class DashboardCharts(
    val spendingByCategory: ChartData,
    val incomeVsExpense: ChartData,
    val savingsTrend: ChartData,
    val monthlyComparison: ChartData,
    val cashFlow: ChartData
)

data class ChartData(
    val type: String,
    val title: String,
    val data: Map<String, Any>,
    val options: Map<String, Any>? = null
)

data class QuickAction(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    val action: String,
    val color: String,
    val requiresConfirmation: Boolean = false
)