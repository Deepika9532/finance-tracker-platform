// src/main/kotlin/com/finance/tracker/api/dto/response/analytics/AnalyticsResponse.kt
package com.finance.tracker.api.dto.response.analytics

import java.math.BigDecimal
import java.time.LocalDate

data class AnalyticsResponse(
    val period: AnalyticsPeriod,
    val financialSummary: FinancialSummary,
    val spendingInsights: SpendingInsights,
    val incomeInsights: IncomeInsights,
    val savingsInsights: SavingsInsights,
    val trends: AnalyticsTrends,
    val benchmarks: Benchmarks? = null,
    val recommendations: List<AnalyticsRecommendation>
)

data class AnalyticsPeriod(
    val startDate: LocalDate,
    val endDate: LocalDate,
    val periodType: String // MONTHLY, QUARTERLY, YEARLY, CUSTOM
)

data class FinancialSummary(
    val totalIncome: BigDecimal,
    val totalExpense: BigDecimal,
    val netSavings: BigDecimal,
    val savingsRate: Double,
    val averageMonthlyIncome: BigDecimal,
    val averageMonthlyExpense: BigDecimal,
    val averageMonthlySavings: BigDecimal,
    val financialHealthScore: Int
)

data class SpendingInsights(
    val topSpendingCategories: List<CategoryInsight>,
    val largestExpenses: List<ExpenseInsight>,
    val spendingPatterns: List<PatternInsight>,
    val unusualSpending: List<UnusualSpending>,
    val spendingByTime: TimeDistribution,
    val spendingByPaymentMethod: MethodDistribution
)

data class CategoryInsight(
    val categoryId: String,
    val categoryName: String,
    val amount: BigDecimal,
    val percentage: Double,
    val averageMonthly: BigDecimal,
    val trend: Double,
    val comparedToAverage: Double
)

data class ExpenseInsight(
    val transactionId: String,
    val date: LocalDate,
    val amount: BigDecimal,
    val categoryName: String,
    val description: String,
    val percentageOfTotal: Double
)

data class PatternInsight(
    val patternType: String,
    val description: String,
    val frequency: String,
    val totalAmount: BigDecimal,
    val transactionCount: Int
)

data class UnusualSpending(
    val date: LocalDate,
    val amount: BigDecimal,
    val categoryName: String,
    val deviation: Double,
    val description: String
)

data class TimeDistribution(
    val byHourOfDay: Map<Int, BigDecimal>,
    val byDayOfWeek: Map<String, BigDecimal>,
    val byMonth: Map<String, BigDecimal>,
    val peakSpendingTime: String
)

data class MethodDistribution(
    val byMethod: Map<String, BigDecimal>,
    val mostUsedMethod: String,
    val methodCount: Int
)

data class IncomeInsights(
    val incomeSources: List<IncomeSource>,
    val incomeStability: Double,
    val incomeGrowth: Double,
    val irregularIncome: List<IrregularIncome>
)

data class IncomeSource(
    val source: String,
    val amount: BigDecimal,
    val percentage: Double,
    val frequency: String,
    val reliability: Double
)

data class IrregularIncome(
    val date: LocalDate,
    val amount: BigDecimal,
    val source: String,
    val description: String
)

data class SavingsInsights(
    val savingsRateTrend: List<SavingsRatePoint>,
    val savingsGoalsProgress: List<GoalProgress>,
    val potentialSavings: BigDecimal,
    val savingsOpportunities: List<SavingsOpportunity>,
    val emergencyFundStatus: EmergencyFundStatus
)

data class SavingsRatePoint(
    val period: String,
    val savingsRate: Double,
    val income: BigDecimal,
    val expenses: BigDecimal
)

data class GoalProgress(
    val goalId: String,
    val goalName: String,
    val targetAmount: BigDecimal,
    val currentAmount: BigDecimal,
    val percentageComplete: Double,
    val daysRemaining: Int,
    val monthlyContributionNeeded: BigDecimal,
    val isOnTrack: Boolean
)

data class SavingsOpportunity(
    val categoryId: String,
    val categoryName: String,
    val currentSpending: BigDecimal,
    val potentialSaving: BigDecimal,
    val action: String,
    val estimatedImpact: Double
)

data class EmergencyFundStatus(
    val recommendedAmount: BigDecimal,
    val currentAmount: BigDecimal,
    val percentageComplete: Double,
    val monthsCovered: Double,
    val status: String, // INSUFFICIENT, ADEQUATE, STRONG
    val recommendation: String
)

data class AnalyticsTrends(
    val incomeTrend: TrendData,
    val expenseTrend: TrendData,
    val savingsTrend: TrendData,
    val categoryTrends: Map<String, TrendData>,
    val seasonalPatterns: List<SeasonalPattern>,
    val forecast: ForecastData
)

data class TrendData(
    val direction: String, // UP, DOWN, STABLE
    val strength: Double,
    val percentageChange: Double,
    val isStatisticallySignificant: Boolean
)

data class Benchmarks(
    val peerComparison: PeerComparison,
    val industryAverages: IndustryAverages,
    val financialHealthScore: HealthScore
)

data class PeerComparison(
    val ageGroup: String,
    val incomeRange: String,
    val location: String,
    val comparison: Map<String, ComparisonMetric>
)

data class ComparisonMetric(
    val userValue: BigDecimal,
    val peerAverage: BigDecimal,
    val percentile: Double,
    val interpretation: String
)

data class IndustryAverages(
    val savingsRate: Double,
    val housingCostPercentage: Double,
    val transportationCostPercentage: Double,
    val foodCostPercentage: Double,
    val entertainmentCostPercentage: Double
)

data class HealthScore(
    val score: Int,
    val category: String, // EXCELLENT, GOOD, FAIR, POOR
    val breakdown: Map<String, Int>,
    val improvements: List<String>
)

data class AnalyticsRecommendation(
    val id: String,
    val category: String, // SAVINGS, SPENDING, INVESTING, DEBT
    val title: String,
    val description: String,
    val action: String,
    val priority: String, // HIGH, MEDIUM, LOW
    val estimatedImpact: BigDecimal,
    val implementationDifficulty: String, // EASY, MODERATE, DIFFICULT
    val timeline: String
)