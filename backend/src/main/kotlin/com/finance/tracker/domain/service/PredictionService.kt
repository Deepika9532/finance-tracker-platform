package com.example.financeapp.domain.service

import com.example.financeapp.domain.model.Transaction
import com.example.financeapp.domain.model.TransactionType
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import kotlin.math.pow
import kotlin.math.sqrt

class PredictionService @Inject constructor() {
    
    fun predictNextMonthExpenses(
        transactions: List<Transaction>,
        monthsToAnalyze: Int = 6
    ): ExpensePrediction {
        val expenses = transactions
            .filter { it.type == TransactionType.EXPENSE }
            .filter { it.date >= LocalDateTime.now().minusMonths(monthsToAnalyze.toLong()) }
        
        val monthlyExpenses = groupByMonth(expenses)
        val predictedAmount = calculateMovingAverage(monthlyExpenses)
        val trend = calculateTrend(monthlyExpenses)
        val confidence = calculateConfidence(monthlyExpenses)
        
        val adjustedPrediction = when (trend) {
            Trend.INCREASING -> predictedAmount * BigDecimal("1.05")
            Trend.DECREASING -> predictedAmount * BigDecimal("0.95")
            Trend.STABLE -> predictedAmount
        }
        
        return ExpensePrediction(
            predictedAmount = adjustedPrediction.setScale(2, RoundingMode.HALF_UP),
            confidence = confidence,
            trend = trend,
            historicalAverage = calculateAverage(monthlyExpenses),
            historicalMin = monthlyExpenses.minOrNull() ?: BigDecimal.ZERO,
            historicalMax = monthlyExpenses.maxOrNull() ?: BigDecimal.ZERO
        )
    }
    
    fun predictCategorySpending(
        transactions: List<Transaction>,
        categoryId: String,
        daysAhead: Int = 30
    ): CategoryPrediction {
        val categoryTransactions = transactions.filter { 
            it.categoryId == categoryId && it.type == TransactionType.EXPENSE 
        }
        
        if (categoryTransactions.isEmpty()) {
            return CategoryPrediction(
                categoryId = categoryId,
                predictedAmount = BigDecimal.ZERO,
                averageFrequency = 0.0,
                nextExpectedDate = null,
                confidence = 0.0
            )
        }
        
        val dailyAverage = calculateDailyAverage(categoryTransactions)
        val frequency = calculateTransactionFrequency(categoryTransactions)
        val predictedAmount = dailyAverage * BigDecimal(daysAhead)
        
        return CategoryPrediction(
            categoryId = categoryId,
            predictedAmount = predictedAmount.setScale(2, RoundingMode.HALF_UP),
            averageFrequency = frequency,
            nextExpectedDate = predictNextTransactionDate(categoryTransactions, frequency),
            confidence = calculateFrequencyConfidence(categoryTransactions)
        )
    }
    
    fun predictBudgetRisk(
        currentSpending: BigDecimal,
        budgetLimit: BigDecimal,
        daysRemaining: Int,
        historicalDailyAverage: BigDecimal
    ): BudgetRisk {
        val projectedSpending = currentSpending + (historicalDailyAverage * BigDecimal(daysRemaining))
        val overageAmount = projectedSpending - budgetLimit
        
        val riskLevel = when {
            projectedSpending >= budgetLimit * BigDecimal("1.2") -> RiskLevel.CRITICAL
            projectedSpending >= budgetLimit * BigDecimal("1.05") -> RiskLevel.HIGH
            projectedSpending >= budgetLimit -> RiskLevel.MEDIUM
            projectedSpending >= budgetLimit * BigDecimal("0.9") -> RiskLevel.LOW
            else -> RiskLevel.MINIMAL
        }
        
        val recommendedDailyLimit = if (daysRemaining > 0) {
            (budgetLimit - currentSpending).divide(BigDecimal(daysRemaining), 2, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO
        }
        
        return BudgetRisk(
            riskLevel = riskLevel,
            projectedOverage = if (overageAmount > BigDecimal.ZERO) overageAmount else BigDecimal.ZERO,
            projectedTotal = projectedSpending.setScale(2, RoundingMode.HALF_UP),
            recommendedDailyLimit = recommendedDailyLimit,
            daysUntilExceeded = calculateDaysUntilExceeded(
                currentSpending,
                budgetLimit,
                historicalDailyAverage
            )
        )
    }
    
    fun forecastSavings(
        transactions: List<Transaction>,
        monthsAhead: Int = 12
    ): SavingsForecast {
        val monthlyData = (0 until 6).map { i ->
            val endDate = LocalDateTime.now().minusMonths(i.toLong())
            val startDate = endDate.minusMonths(1)
            
            val income = transactions
                .filter { it.type == TransactionType.INCOME && it.date >= startDate && it.date < endDate }
                .sumOf { it.amount }
            
            val expenses = transactions
                .filter { it.type == TransactionType.EXPENSE && it.date >= startDate && it.date < endDate }
                .sumOf { it.amount }
            
            income - expenses
        }
        
        val averageMonthlySavings = calculateAverage(monthlyData)
        val projectedSavings = averageMonthlySavings * BigDecimal(monthsAhead)
        val variability = calculateStandardDeviation(monthlyData)
        
        return SavingsForecast(
            projectedSavings = projectedSavings.setScale(2, RoundingMode.HALF_UP),
            averageMonthlySavings = averageMonthlySavings.setScale(2, RoundingMode.HALF_UP),
            bestCaseScenario = (averageMonthlySavings + variability) * BigDecimal(monthsAhead),
            worstCaseScenario = (averageMonthlySavings - variability) * BigDecimal(monthsAhead),
            confidenceRange = variability.setScale(2, RoundingMode.HALF_UP)
        )
    }
    
    private fun groupByMonth(transactions: List<Transaction>): List<BigDecimal> {
        return transactions
            .groupBy { "${it.date.year}-${it.date.monthValue}" }
            .map { (_, txs) -> txs.sumOf { it.amount } }
    }
    
    private fun calculateMovingAverage(values: List<BigDecimal>, window: Int = 3): BigDecimal {
        if (values.isEmpty()) return BigDecimal.ZERO
        if (values.size < window) return calculateAverage(values)
        
        return calculateAverage(values.takeLast(window))
    }
    
    private fun calculateTrend(values: List<BigDecimal>): Trend {
        if (values.size < 3) return Trend.STABLE
        
        val recentAvg = calculateAverage(values.takeLast(3))
        val olderAvg = calculateAverage(values.take(3))
        
        val changePercent = if (olderAvg > BigDecimal.ZERO) {
            ((recentAvg - olderAvg).divide(olderAvg, 4, RoundingMode.HALF_UP) * BigDecimal(100))
        } else {
            BigDecimal.ZERO
        }
        
        return when {
            changePercent > BigDecimal(5) -> Trend.INCREASING
            changePercent < BigDecimal(-5) -> Trend.DECREASING
            else -> Trend.STABLE
        }
    }
    
    private fun calculateConfidence(values: List<BigDecimal>): Double {
        if (values.size < 2) return 0.5
        
        val stdDev = calculateStandardDeviation(values)
        val mean = calculateAverage(values)
        
        val coefficientOfVariation = if (mean > BigDecimal.ZERO) {
            stdDev.divide(mean, 4, RoundingMode.HALF_UP).toDouble()
        } else {
            1.0
        }
        
        return (1.0 - coefficientOfVariation.coerceIn(0.0, 1.0)).coerceIn(0.0, 1.0)
    }
    
    private fun calculateDailyAverage(transactions: List<Transaction>): BigDecimal {
        if (transactions.isEmpty()) return BigDecimal.ZERO
        
        val totalAmount = transactions.sumOf { it.amount }
        val oldestDate = transactions.minOf { it.date }
        val daysCovered = ChronoUnit.DAYS.between(oldestDate, LocalDateTime.now()).toInt() + 1
        
        return totalAmount.divide(BigDecimal(daysCovered), 2, RoundingMode.HALF_UP)
    }
    
    private fun calculateTransactionFrequency(transactions: List<Transaction>): Double {
        if (transactions.size < 2) return 0.0
        
        val sortedDates = transactions.map { it.date }.sorted()
        val intervals = sortedDates.zipWithNext { a, b ->
            ChronoUnit.DAYS.between(a, b).toDouble()
        }
        
        return if (intervals.isNotEmpty()) intervals.average() else 0.0
    }
    
    private fun predictNextTransactionDate(
        transactions: List<Transaction>,
        averageFrequency: Double
    ): LocalDateTime? {
        if (transactions.isEmpty() || averageFrequency <= 0) return null
        
        val lastTransaction = transactions.maxByOrNull { it.date }
        return lastTransaction?.date?.plusDays(averageFrequency.toLong())
    }
    
    private fun calculateFrequencyConfidence(transactions: List<Transaction>): Double {
        if (transactions.size < 3) return 0.3
        
        val sortedDates = transactions.map { it.date }.sorted()
        val intervals = sortedDates.zipWithNext { a, b ->
            ChronoUnit.DAYS.between(a, b).toDouble()
        }
        
        if (intervals.isEmpty()) return 0.3
        
        val mean = intervals.average()
        val variance = intervals.map { (it - mean).pow(2) }.average()
        val stdDev = sqrt(variance)
        val cv = if (mean > 0) stdDev / mean else 1.0
        
        return (1.0 - cv.coerceIn(0.0, 1.0)).coerceIn(0.0, 1.0)
    }
    
    private fun calculateDaysUntilExceeded(
        currentSpending: BigDecimal,
        limit: BigDecimal,
        dailyAverage: BigDecimal
    ): Int? {
        val remaining = limit - currentSpending
        
        return if (dailyAverage > BigDecimal.ZERO && remaining > BigDecimal.ZERO) {
            remaining.divide(dailyAverage, 0, RoundingMode.CEILING).toInt()
        } else {
            null
        }
    }
    
    private fun calculateAverage(values: List<BigDecimal>): BigDecimal {
        return if (values.isEmpty()) {
            BigDecimal.ZERO
        } else {
            values.reduce { acc, value -> acc + value }
                .divide(BigDecimal(values.size), 2, RoundingMode.HALF_UP)
        }
    }
    
    private fun calculateStandardDeviation(values: List<BigDecimal>): BigDecimal {
        if (values.size < 2) return BigDecimal.ZERO
        
        val mean = calculateAverage(values)
        val variance = values
            .map { (it - mean).pow(2) }
            .reduce { acc, value -> acc + value }
            .divide(BigDecimal(values.size), 4, RoundingMode.HALF_UP)
        
        return BigDecimal(sqrt(variance.toDouble()))
    }
}

data class ExpensePrediction(
    val predictedAmount: BigDecimal,
    val confidence: Double,
    val trend: Trend,
    val historicalAverage: BigDecimal,
    val historicalMin: BigDecimal,
    val historicalMax: BigDecimal
)

data class CategoryPrediction(
    val categoryId: String,
    val predictedAmount: BigDecimal,
    val averageFrequency: Double,
    val nextExpectedDate: LocalDateTime?,
    val confidence: Double
)

data class BudgetRisk(
    val riskLevel: RiskLevel,
    val projectedOverage: BigDecimal,
    val projectedTotal: BigDecimal,
    val recommendedDailyLimit: BigDecimal,
    val daysUntilExceeded: Int?
)

data class SavingsForecast(
    val projectedSavings: BigDecimal,
    val averageMonthlySavings: BigDecimal,
    val bestCaseScenario: BigDecimal,
    val worstCaseScenario: BigDecimal,
    val confidenceRange: BigDecimal
)

enum class Trend {
    INCREASING,
    STABLE,
    DECREASING
}

enum class RiskLevel {
    MINIMAL,
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}