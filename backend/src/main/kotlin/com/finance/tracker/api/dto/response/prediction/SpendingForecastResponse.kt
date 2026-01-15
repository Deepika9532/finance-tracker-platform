// src/main/kotlin/com/finance/tracker/api/dto/response/prediction/SpendingForecastResponse.kt
package com.finance.tracker.api.dto.response.prediction

import java.math.BigDecimal
import java.time.LocalDate

data class SpendingForecastResponse(
    val forecastPeriod: ForecastPeriod,
    val predictions: List<CategoryForecast>,
    val totalForecast: TotalForecast,
    val confidence: Double,
    val modelInfo: ModelInfo,
    val recommendations: List<ForecastRecommendation>
)

data class ForecastPeriod(
    val startDate: LocalDate,
    val endDate: LocalDate,
    val numberOfMonths: Int
)

data class CategoryForecast(
    val categoryId: String,
    val categoryName: String,
    val forecastedAmount: BigDecimal,
    val confidenceInterval: ConfidenceInterval,
    val trend: Double,
    val seasonalFactor: Double? = null,
    val historicalAverage: BigDecimal,
    val percentageChange: Double
)

data class TotalForecast(
    val totalSpending: BigDecimal,
    val totalIncome: BigDecimal,
    val netSavings: BigDecimal,
    val savingsRate: Double,
    val monthlyAverage: MonthlyAverage,
    val comparison: ForecastComparison
)

data class MonthlyAverage(
    val spending: BigDecimal,
    val income: BigDecimal,
    val savings: BigDecimal
)

data class ForecastComparison(
    val previousPeriodSpending: BigDecimal,
    val percentageChange: Double,
    val expectedGrowth: Double
)

data class ModelInfo(
    val modelName: String,
    val version: String,
    val trainingDate: LocalDate,
    val accuracyScore: Double,
    val featuresUsed: List<String>
)

data class ForecastRecommendation(
    val type: String, // BUDGET_ADJUSTMENT, SAVINGS_OPPORTUNITY, RISK_MITIGATION
    val categoryId: String? = null,
    val categoryName: String? = null,
    val message: String,
    val action: String,
    val priority: String, // HIGH, MEDIUM, LOW
    val estimatedImpact: BigDecimal? = null
)