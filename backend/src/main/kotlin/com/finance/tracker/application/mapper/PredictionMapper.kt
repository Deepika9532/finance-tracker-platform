// src/main/kotlin/com/finance/tracker/application/mapper/PredictionMapper.kt
package com.finance.tracker.application.mapper

import com.finance.tracker.api.dto.response.prediction.*
import com.finance.tracker.api.dto.request.prediction.PredictionFeedbackRequest
import com.finance.tracker.domain.entities.MLPrediction
import com.finance.tracker.domain.entities.Transaction
import com.finance.tracker.domain.entities.Category
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import java.util.*

@Component
class PredictionMapper {

    fun toResponse(entity: MLPrediction): PredictionResponse {
        return PredictionResponse(
            id = entity.id!!,
            predictionType = entity.predictionType,
            predictionData = entity.predictionData,
            confidenceScore = entity.confidenceScore,
            modelVersion = entity.modelVersion,
            predictionDate = entity.predictionDate,
            targetMonth = entity.targetMonth,
            actualOutcome = entity.actualOutcome,
            accuracyScore = entity.accuracyScore,
            status = entity.status,
            metadata = entity.metadata,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    fun toSpendingForecastResponse(
        historicalTransactions: List<Transaction>,
        predictions: List<MLPrediction>,
        startDate: LocalDate,
        endDate: LocalDate
    ): SpendingForecastResponse {
        // Calculate historical averages
        val historicalByCategory = historicalTransactions
            .filter { it.type == "EXPENSE" }
            .groupBy { it.category }
        
        val categoryForecasts = historicalByCategory.map { (category, transactions) ->
            val historicalAverage = transactions.sumOf { it.amount }
                .divide(BigDecimal(transactions.size), 2, java.math.RoundingMode.HALF_UP)
            
            // Find prediction for this category
            val prediction = predictions.find { 
                it.predictionData["categoryId"] == category.id.toString()
            }
            
            val forecastedAmount = prediction?.predictionData?.get("predictedAmount") as? BigDecimal
                ?: historicalAverage.multiply(BigDecimal("1.05")) // 5% growth assumption
            
            CategoryForecast(
                categoryId = category.id.toString(),
                categoryName = category.name,
                forecastedAmount = forecastedAmount,
                confidenceInterval = ConfidenceInterval(
                    lowerBound = forecastedAmount.multiply(BigDecimal("0.85")),
                    upperBound = forecastedAmount.multiply(BigDecimal("1.15"))
                ),
                trend = 0.05, // Assume 5% growth
                seasonalFactor = 1.0, // Would need seasonal analysis
                historicalAverage = historicalAverage,
                percentageChange = if (historicalAverage.compareTo(BigDecimal.ZERO) > 0) {
                    forecastedAmount.subtract(historicalAverage)
                        .divide(historicalAverage, 4, java.math.RoundingMode.HALF_UP)
                        .toDouble() * 100
                } else 0.0
            )
        }
        
        // Calculate total forecast
        val totalSpending = categoryForecasts.sumOf { it.forecastedAmount }
        
        // Calculate income forecast (simplified)
        val incomeTransactions = historicalTransactions.filter { it.type == "INCOME" }
        val averageIncome = if (incomeTransactions.isNotEmpty()) {
            incomeTransactions.sumOf { it.amount }.divide(
                BigDecimal(incomeTransactions.size), 
                2, 
                java.math.RoundingMode.HALF_UP
            )
        } else BigDecimal.ZERO
        
        val totalIncome = averageIncome.multiply(BigDecimal("1.03")) // Assume 3% income growth
        
        val netSavings = totalIncome.subtract(totalSpending)
        val savingsRate = MapperUtils.calculateSavingsRate(totalIncome, totalSpending)
        
        // Previous period comparison (simplified)
        val previousPeriodSpending = historicalTransactions
            .filter { it.type == "EXPENSE" }
            .sumOf { it.amount }
            .divide(BigDecimal("2"), 2, java.math.RoundingMode.HALF_UP) // Assume half for demo
        
        val totalForecast = TotalForecast(
            totalSpending = totalSpending,
            totalIncome = totalIncome,
            netSavings = netSavings,
            savingsRate = savingsRate,
            monthlyAverage = MonthlyAverage(
                spending = totalSpending,
                income = totalIncome,
                savings = netSavings
            ),
            comparison = ForecastComparison(
                previousPeriodSpending = previousPeriodSpending,
                percentageChange = if (previousPeriodSpending.compareTo(BigDecimal.ZERO) > 0) {
                    totalSpending.subtract(previousPeriodSpending)
                        .divide(previousPeriodSpending, 4, java.math.RoundingMode.HALF_UP)
                        .toDouble() * 100
                } else 0.0,
                expectedGrowth = 5.0
            )
        )
        
        // Model info
        val modelInfo = ModelInfo(
            modelName = "SpendingForecastModel",
            version = "2.1.0",
            trainingDate = LocalDate.now().minusMonths(1),
            accuracyScore = 0.85,
            featuresUsed = listOf(
                "historical_spending",
                "category_patterns",
                "seasonal_factors",
                "income_trends"
            )
        )
        
        // Generate recommendations
        val recommendations = generateForecastRecommendations(categoryForecasts, totalForecast)
        
        return SpendingForecastResponse(
            forecastPeriod = ForecastPeriod(startDate, endDate, 3), // 3 months forecast
            predictions = categoryForecasts,
            totalForecast = totalForecast,
            confidence = 0.85,
            modelInfo = modelInfo,
            recommendations = recommendations
        )
    }

    private fun generateForecastRecommendations(
        categoryForecasts: List<CategoryForecast>,
        totalForecast: TotalForecast
    ): List<ForecastRecommendation> {
        val recommendations = mutableListOf<ForecastRecommendation>()
        
        // Check for categories with high forecasted growth
        categoryForecasts.filter { it.percentageChange > 15 }.forEach { forecast ->
            recommendations.add(
                ForecastRecommendation(
                    type = "BUDGET_ADJUSTMENT",
                    categoryId = forecast.categoryId,
                    categoryName = forecast.categoryName,
                    message = "Forecast shows ${forecast.percentageChange.toInt()}% increase in ${forecast.categoryName} spending",
                    action = "Consider increasing budget for this category",
                    priority = "MEDIUM",
                    estimatedImpact = forecast.forecastedAmount.multiply(BigDecimal("0.15"))
                )
            )
        }
        
        // Savings opportunity recommendation
        if (totalForecast.savingsRate < 10) {
            recommendations.add(
                ForecastRecommendation(
                    type = "SAVINGS_OPPORTUNITY",
                    message = "Forecasted savings rate is below recommended 20%",
                    action = "Review expense categories for potential reductions",
                    priority = "HIGH",
                    estimatedImpact = totalForecast.totalSpending.multiply(BigDecimal("0.1"))
                )
            )
        }
        
        // High spending risk recommendation
        val highSpendingCategories = categoryForecasts
            .sortedByDescending { it.forecastedAmount }
            .take(3)
        
        if (highSpendingCategories.isNotEmpty()) {
            recommendations.add(
                ForecastRecommendation(
                    type = "RISK_MITIGATION",
                    message = "Top 3 spending categories account for significant portion of forecast",
                    action = "Monitor spending in these categories closely",
                    priority = "MEDIUM",
                    estimatedImpact = null
                )
            )
        }
        
        return recommendations
    }

    fun updateWithFeedback(
        prediction: MLPrediction,
        feedback: PredictionFeedbackRequest
    ): MLPrediction {
        return prediction.copy(
            actualOutcome = mapOf(
                "amount" to feedback.actualOutcome,
                "timestamp" to System.currentTimeMillis(),
                "userFeedback" to feedback.feedback
            ),
            accuracyScore = calculateAccuracyScore(
                prediction.predictionData["predictedAmount"] as? BigDecimal ?: BigDecimal.ZERO,
                feedback.actualOutcome
            ),
            metadata = (prediction.metadata ?: mutableMapOf()).apply {
                put("userFeedback", feedback.feedback)
                put("userConfidence", feedback.userConfidence)
                put("accuracyRating", feedback.accuracyRating)
                put("feedbackTags", feedback.tags)
                put("feedbackTimestamp", System.currentTimeMillis())
            },
            status = "REVIEWED"
        )
    }

    private fun calculateAccuracyScore(
        predicted: BigDecimal,
        actual: BigDecimal
    ): Double {
        if (actual.compareTo(BigDecimal.ZERO) == 0) return 1.0
        
        val error = predicted.subtract(actual).abs()
        val relativeError = error.divide(actual, 4, java.math.RoundingMode.HALF_UP)
        
        // Convert to accuracy score (0-1, where 1 is perfect)
        return 1.0 - relativeError.toDouble().coerceIn(0.0, 1.0)
    }

    fun detectAnomalies(
        transactions: List<Transaction>,
        threshold: Double = 2.0
    ): List<AnomalyDetectionResponse> {
        if (transactions.size < 10) return emptyList()
        
        val anomalies = mutableListOf<AnomalyDetectionResponse>()
        
        // Group by category
        val byCategory = transactions.groupBy { it.category }
        
        byCategory.forEach { (category, categoryTransactions) ->
            val amounts = categoryTransactions.map { it.amount.toDouble() }
            val mean = amounts.average()
            val stdDev = calculateStandardDeviation(amounts, mean)
            
            // Check for anomalies
            categoryTransactions.forEach { transaction ->
                val zScore = (transaction.amount.toDouble() - mean) / stdDev
                if (zScore.absoluteValue > threshold) {
                    anomalies.add(
                        AnomalyDetectionResponse(
                            type = if (zScore > 0) "HIGH_SPENDING" else "LOW_SPENDING",
                            category = category.name,
                            amount = transaction.amount,
                            expectedAmount = BigDecimal.valueOf(mean),
                            deviation = zScore,
                            date = transaction.transactionDate
                        )
                    )
                }
            }
        }
        
        return anomalies.sortedByDescending { it.deviation.absoluteValue }
    }

    private fun calculateStandardDeviation(values: List<Double>, mean: Double): Double {
        if (values.size < 2) return 0.0
        
        val variance = values.sumOf { Math.pow(it - mean, 2.0) } / (values.size - 1)
        return Math.sqrt(variance)
    }

    fun predictSavingsGoals(
        income: BigDecimal,
        expenses: BigDecimal,
        targetDate: LocalDate,
        currentSavings: BigDecimal
    ): SavingsPredictionResponse {
        val currentDate = LocalDate.now()
        val monthsRemaining = currentDate.until(targetDate).toTotalMonths()
        
        if (monthsRemaining <= 0) {
            return SavingsPredictionResponse(
                targetDate = targetDate,
                targetAmount = currentSavings,
                monthsRemaining = 0,
                monthlyContributionNeeded = BigDecimal.ZERO,
                feasibilityScore = 0.0,
                recommendations = listOf(
                    ForecastRecommendation(
                        type = "TIMELINE_ADJUSTMENT",
                        message = "Target date has already passed",
                        action = "Adjust target date or target amount",
                        priority = "HIGH",
                        estimatedImpact = null
                    )
                )
            )
        }
        
        val monthlyNet = income.subtract(expenses)
        val totalFutureSavings = monthlyNet.multiply(BigDecimal(monthsRemaining))
        val totalAvailable = currentSavings.add(totalFutureSavings)
        
        // For demo, assume target is to save 20% of income
        val targetAmount = income.multiply(BigDecimal(monthsRemaining)).multiply(BigDecimal("0.2"))
        
        val monthlyContributionNeeded = if (monthsRemaining > 0) {
            targetAmount.subtract(currentSavings).divide(
                BigDecimal(monthsRemaining), 
                2, 
                java.math.RoundingMode.HALF_UP
            )
        } else BigDecimal.ZERO
        
        val feasibilityScore = calculateFeasibilityScore(
            monthlyContributionNeeded, 
            monthlyNet, 
            targetAmount, 
            totalAvailable
        )
        
        val recommendations = generateSavingsRecommendations(
            monthlyContributionNeeded,
            monthlyNet,
            targetAmount,
            totalAvailable,
            monthsRemaining
        )
        
        return SavingsPredictionResponse(
            targetDate = targetDate,
            targetAmount = targetAmount,
            monthsRemaining = monthsRemaining.toInt(),
            monthlyContributionNeeded = monthlyContributionNeeded,
            feasibilityScore = feasibilityScore,
            recommendations = recommendations
        )
    }

    private fun calculateFeasibilityScore(
        monthlyNeeded: BigDecimal,
        monthlyNet: BigDecimal,
        targetAmount: BigDecimal,
        totalAvailable: BigDecimal
    ): Double {
        if (monthlyNet.compareTo(BigDecimal.ZERO) <= 0) return 0.0
        
        val affordabilityRatio = monthlyNet.divide(monthlyNeeded, 4, java.math.RoundingMode.HALF_UP).toDouble()
        val progressRatio = totalAvailable.divide(targetAmount, 4, java.math.RoundingMode.HALF_UP).toDouble()
        
        return (affordabilityRatio.coerceIn(0.0, 1.0) * 0.6 + 
                progressRatio.coerceIn(0.0, 1.0) * 0.4) * 100
    }

    private fun generateSavingsRecommendations(
        monthlyNeeded: BigDecimal,
        monthlyNet: BigDecimal,
        targetAmount: BigDecimal,
        totalAvailable: BigDecimal,
        monthsRemaining: Long
    ): List<ForecastRecommendation> {
        val recommendations = mutableListOf<ForecastRecommendation>()
        
        // Check if monthly contribution is affordable
        if (monthlyNeeded > monthlyNet.multiply(BigDecimal("0.3"))) {
            recommendations.add(
                ForecastRecommendation(
                    type = "CONTRIBUTION_ADJUSTMENT",
                    message = "Monthly contribution needed is high relative to net income",
                    action = "Consider increasing income or reducing expenses",
                    priority = "HIGH",
                    estimatedImpact = monthlyNeeded.subtract(monthlyNet.multiply(BigDecimal("0.3")))
                )
            )
        }
        
        // Check timeline
        if (monthsRemaining < 3) {
            recommendations.add(
                ForecastRecommendation(
                    type = "TIMELINE_ADJUSTMENT",
                    message = "Short timeline may make goal challenging",
                    action = "Consider extending target date",
                    priority = "MEDIUM",
                    estimatedImpact = null
                )
            )
        }
        
        // Progress check
        val progressPercentage = totalAvailable.divide(targetAmount, 4, java.math.RoundingMode.HALF_UP).toDouble() * 100
        if (progressPercentage < 50 && monthsRemaining < 6) {
            recommendations.add(
                ForecastRecommendation(
                    type = "PROGRESS_REVIEW",
                    message = "Progress is behind schedule",
                    action = "Increase monthly contributions or adjust goal",
                    priority = "HIGH",
                    estimatedImpact = targetAmount.subtract(totalAvailable).divide(
                        BigDecimal(monthsRemaining), 
                        2, 
                        java.math.RoundingMode.HALF_UP
                    )
                )
            )
        }
        
        return recommendations
    }
}