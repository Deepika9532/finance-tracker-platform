package com.example.financeapp.domain.service

import com.example.financeapp.domain.model.Category
import com.example.financeapp.domain.model.Transaction
import com.example.financeapp.domain.model.TransactionType
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import javax.inject.Inject

class AnalyticsCalculationService @Inject constructor() {
    
    fun calculateFinancialSummary(
        transactions: List<Transaction>,
        startDate: LocalDateTime,
        endDate: LocalDateTime
    ): FinancialSummary {
        val periodTransactions = transactions.filter { 
            it.date >= startDate && it.date <= endDate 
        }
        
        val totalIncome = periodTransactions
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount }
        
        val totalExpenses = periodTransactions
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }
        
        val netCashFlow = totalIncome - totalExpenses
        val savingsRate = if (totalIncome > BigDecimal.ZERO) {
            (netCashFlow.divide(totalIncome, 4, RoundingMode.HALF_UP) * BigDecimal(100))
                .setScale(2, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO
        }
        
        return FinancialSummary(
            totalIncome = totalIncome,
            totalExpenses = totalExpenses,
            netCashFlow = netCashFlow,
            savingsRate = savingsRate,
            transactionCount = periodTransactions.size,
            averageTransactionAmount = calculateAverage(periodTransactions.map { it.amount }),
            largestExpense = periodTransactions
                .filter { it.type == TransactionType.EXPENSE }
                .maxByOrNull { it.amount }?.amount ?: BigDecimal.ZERO,
            largestIncome = periodTransactions
                .filter { it.type == TransactionType.INCOME }
                .maxByOrNull { it.amount }?.amount ?: BigDecimal.ZERO
        )
    }
    
    fun calculateCategoryBreakdown(
        transactions: List<Transaction>,
        categories: List<Category>,
        type: TransactionType? = null
    ): List<CategoryAnalytics> {
        val filteredTransactions = type?.let { 
            transactions.filter { it.type == type } 
        } ?: transactions
        
        val totalAmount = filteredTransactions.sumOf { it.amount }
        
        return categories.map { category ->
            val categoryTransactions = filteredTransactions.filter { it.categoryId == category.id }
            val categoryTotal = categoryTransactions.sumOf { it.amount }
            val percentage = if (totalAmount > BigDecimal.ZERO) {
                (categoryTotal.divide(totalAmount, 4, RoundingMode.HALF_UP) * BigDecimal(100))
                    .setScale(2, RoundingMode.HALF_UP)
            } else {
                BigDecimal.ZERO
            }
            
            CategoryAnalytics(
                categoryId = category.id,
                categoryName = category.name,
                totalAmount = categoryTotal,
                percentage = percentage,
                transactionCount = categoryTransactions.size,
                averageAmount = if (categoryTransactions.isNotEmpty()) {
                    categoryTotal.divide(BigDecimal(categoryTransactions.size), 2, RoundingMode.HALF_UP)
                } else {
                    BigDecimal.ZERO
                }
            )
        }.sortedByDescending { it.totalAmount }
    }
    
    fun calculateTrends(
        transactions: List<Transaction>,
        periods: Int = 6,
        periodType: PeriodType = PeriodType.MONTH
    ): TrendAnalysis {
        val periodData = mutableListOf<PeriodData>()
        val now = LocalDateTime.now()
        
        for (i in 0 until periods) {
            val periodEnd = when (periodType) {
                PeriodType.WEEK -> now.minusWeeks(i.toLong())
                PeriodType.MONTH -> now.minusMonths(i.toLong())
                PeriodType.YEAR -> now.minusYears(i.toLong())
            }
            val periodStart = when (periodType) {
                PeriodType.WEEK -> periodEnd.minusWeeks(1)
                PeriodType.MONTH -> periodEnd.minusMonths(1)
                PeriodType.YEAR -> periodEnd.minusYears(1)
            }
            
            val periodTransactions = transactions.filter {
                it.date >= periodStart && it.date < periodEnd
            }
            
            val income = periodTransactions
                .filter { it.type == TransactionType.INCOME }
                .sumOf { it.amount }
            val expenses = periodTransactions
                .filter { it.type == TransactionType.EXPENSE }
                .sumOf { it.amount }
            
            periodData.add(
                PeriodData(
                    periodLabel = formatPeriodLabel(periodStart, periodType),
                    income = income,
                    expenses = expenses,
                    netCashFlow = income - expenses
                )
            )
        }
        
        return TrendAnalysis(
            periods = periodData.reversed(),
            averageIncome = calculateAverage(periodData.map { it.income }),
            averageExpenses = calculateAverage(periodData.map { it.expenses }),
            incomeGrowthRate = calculateGrowthRate(periodData.map { it.income }),
            expenseGrowthRate = calculateGrowthRate(periodData.map { it.expenses })
        )
    }
    
    fun calculateSpendingPatterns(transactions: List<Transaction>): SpendingPatterns {
        val expenses = transactions.filter { it.type == TransactionType.EXPENSE }
        
        val byDayOfWeek = expenses.groupBy { it.date.dayOfWeek }
            .mapValues { it.value.sumOf { tx -> tx.amount } }
        
        val byHourOfDay = expenses.groupBy { it.date.hour }
            .mapValues { it.value.sumOf { tx -> tx.amount } }
        
        val mostExpensiveDay = byDayOfWeek.maxByOrNull { it.value }?.key
        val mostExpensiveHour = byHourOfDay.maxByOrNull { it.value }?.key
        
        return SpendingPatterns(
            byDayOfWeek = byDayOfWeek,
            byHourOfDay = byHourOfDay,
            mostExpensiveDay = mostExpensiveDay,
            mostExpensiveHour = mostExpensiveHour,
            averageTransactionsPerDay = calculateAverageTransactionsPerDay(expenses)
        )
    }
    
    private fun calculateAverage(amounts: List<BigDecimal>): BigDecimal {
        return if (amounts.isEmpty()) {
            BigDecimal.ZERO
        } else {
            amounts.reduce { acc, amount -> acc + amount }
                .divide(BigDecimal(amounts.size), 2, RoundingMode.HALF_UP)
        }
    }
    
    private fun calculateGrowthRate(values: List<BigDecimal>): BigDecimal {
        if (values.size < 2) return BigDecimal.ZERO
        
        val first = values.first()
        val last = values.last()
        
        return if (first > BigDecimal.ZERO) {
            ((last - first).divide(first, 4, RoundingMode.HALF_UP) * BigDecimal(100))
                .setScale(2, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO
        }
    }
    
    private fun formatPeriodLabel(date: LocalDateTime, periodType: PeriodType): String {
        return when (periodType) {
            PeriodType.WEEK -> "Week of ${date.toLocalDate()}"
            PeriodType.MONTH -> "${date.month.name} ${date.year}"
            PeriodType.YEAR -> "${date.year}"
        }
    }
    
    private fun calculateAverageTransactionsPerDay(transactions: List<Transaction>): BigDecimal {
        if (transactions.isEmpty()) return BigDecimal.ZERO
        
        val dates = transactions.map { it.date.toLocalDate() }.distinct()
        return BigDecimal(transactions.size)
            .divide(BigDecimal(dates.size), 2, RoundingMode.HALF_UP)
    }
}

data class FinancialSummary(
    val totalIncome: BigDecimal,
    val totalExpenses: BigDecimal,
    val netCashFlow: BigDecimal,
    val savingsRate: BigDecimal,
    val transactionCount: Int,
    val averageTransactionAmount: BigDecimal,
    val largestExpense: BigDecimal,
    val largestIncome: BigDecimal
)

data class CategoryAnalytics(
    val categoryId: String,
    val categoryName: String,
    val totalAmount: BigDecimal,
    val percentage: BigDecimal,
    val transactionCount: Int,
    val averageAmount: BigDecimal
)

data class TrendAnalysis(
    val periods: List<PeriodData>,
    val averageIncome: BigDecimal,
    val averageExpenses: BigDecimal,
    val incomeGrowthRate: BigDecimal,
    val expenseGrowthRate: BigDecimal
)

data class PeriodData(
    val periodLabel: String,
    val income: BigDecimal,
    val expenses: BigDecimal,
    val netCashFlow: BigDecimal
)

data class SpendingPatterns(
    val byDayOfWeek: Map<java.time.DayOfWeek, BigDecimal>,
    val byHourOfDay: Map<Int, BigDecimal>,
    val mostExpensiveDay: java.time.DayOfWeek?,
    val mostExpensiveHour: Int?,
    val averageTransactionsPerDay: BigDecimal
)

enum class PeriodType {
    WEEK,
    MONTH,
    YEAR
}