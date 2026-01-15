package com.finance.tracker.application.service.analytics

import com.finance.tracker.api.dto.response.analytics.*
import com.finance.tracker.domain.repositories.TransactionRepository
import com.finance.tracker.domain.repositories.AccountRepository
import com.finance.tracker.domain.repositories.CategoryRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth

@Service
class GetAnalyticsService(
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository,
    private val categoryRepository: CategoryRepository
) {
    
    @Transactional(readOnly = true)
    fun getOverallAnalytics(
        userId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ): OverallAnalyticsResponse {
        val transactions = transactionRepository.findByUserIdAndDateBetween(
            userId, startDate, endDate, null
        ).content
        
        val totalIncome = transactions
            .filter { it.type == "INCOME" }
            .sumOf { it.amount }
        
        val totalExpense = transactions
            .filter { it.type == "EXPENSE" }
            .sumOf { it.amount }
        
        val netSavings = totalIncome - totalExpense
        val savingsRate = if (totalIncome > BigDecimal.ZERO) {
            (netSavings / totalIncome * BigDecimal(100)).setScale(2, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO
        }
        
        val accounts = accountRepository.findByUserId(userId)
        val totalBalance = accounts.sumOf { it.balance }
        
        val incomeTransactionCount = transactions.count { it.type == "INCOME" }
        val expenseTransactionCount = transactions.count { it.type == "EXPENSE" }
        
        val averageIncome = if (incomeTransactionCount > 0) {
            totalIncome / incomeTransactionCount.toBigDecimal()
        } else {
            BigDecimal.ZERO
        }
        
        val averageExpense = if (expenseTransactionCount > 0) {
            totalExpense / expenseTransactionCount.toBigDecimal()
        } else {
            BigDecimal.ZERO
        }
        
        return OverallAnalyticsResponse(
            startDate = startDate,
            endDate = endDate,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            netSavings = netSavings,
            savingsRate = savingsRate,
            totalBalance = totalBalance,
            transactionCount = transactions.size,
            incomeTransactionCount = incomeTransactionCount,
            expenseTransactionCount = expenseTransactionCount,
            averageIncome = averageIncome,
            averageExpense = averageExpense,
            accountCount = accounts.size
        )
    }
    
    @Transactional(readOnly = true)
    fun getYearlyComparison(userId: Long, year: Int): YearlyComparisonResponse {
        val currentYearStart = LocalDate.of(year, 1, 1)
        val currentYearEnd = LocalDate.of(year, 12, 31)
        val previousYearStart = LocalDate.of(year - 1, 1, 1)
        val previousYearEnd = LocalDate.of(year - 1, 12, 31)
        
        val currentYearStats = getOverallAnalytics(userId, currentYearStart, currentYearEnd)
        val previousYearStats = getOverallAnalytics(userId, previousYearStart, previousYearEnd)
        
        val incomeChange = if (previousYearStats.totalIncome > BigDecimal.ZERO) {
            ((currentYearStats.totalIncome - previousYearStats.totalIncome) / previousYearStats.totalIncome * BigDecimal(100))
                .setScale(2, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO
        }
        
        val expenseChange = if (previousYearStats.totalExpense > BigDecimal.ZERO) {
            ((currentYearStats.totalExpense - previousYearStats.totalExpense) / previousYearStats.totalExpense * BigDecimal(100))
                .setScale(2, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO
        }
        
        return YearlyComparisonResponse(
            currentYear = year,
            previousYear = year - 1,
            currentYearIncome = currentYearStats.totalIncome,
            previousYearIncome = previousYearStats.totalIncome,
            incomeChange = incomeChange,
            currentYearExpense = currentYearStats.totalExpense,
            previousYearExpense = previousYearStats.totalExpense,
            expenseChange = expenseChange,
            currentYearSavings = currentYearStats.netSavings,
            previousYearSavings = previousYearStats.netSavings
        )
    }
    
    @Transactional(readOnly = true)
    fun getTopExpenseCategories(
        userId: Long,
        startDate: LocalDate,
        endDate: LocalDate,
        limit: Int = 10
    ): List<CategoryBreakdownResponse> {
        val transactions = transactionRepository.findByUserIdAndDateBetween(
            userId, startDate, endDate, null
        ).content.filter { it.type == "EXPENSE" }
        
        val categoryMap = mutableMapOf<Long?, MutableList<BigDecimal>>()
        
        transactions.forEach { transaction ->
            categoryMap.getOrPut(transaction.categoryId) { mutableListOf() }
                .add(transaction.amount)
        }
        
        val total = transactions.sumOf { it.amount }
        
        return categoryMap.map { (categoryId, amounts) ->
            val category = categoryId?.let {
                categoryRepository.findById(it).orElse(null)
            }
            
            val categoryTotal = amounts.sum()
            
            CategoryBreakdownResponse(
                categoryId = categoryId,
                categoryName = category?.name ?: "Uncategorized",
                categoryColor = category?.color,
                amount = categoryTotal,
                transactionCount = amounts.size,
                percentage = if (total > BigDecimal.ZERO) {
                    (categoryTotal / total * BigDecimal(100)).setScale(2, RoundingMode.HALF_UP)
                } else {
                    BigDecimal.ZERO
                }
            )
        }.sortedByDescending { it.amount }
            .take(limit)
    }
    
    @Transactional(readOnly = true)
    fun getTopIncomeCategories(
        userId: Long,
        startDate: LocalDate,
        endDate: LocalDate,
        limit: Int = 10
    ): List<CategoryBreakdownResponse> {
        val transactions = transactionRepository.findByUserIdAndDateBetween(
            userId, startDate, endDate, null
        ).content.filter { it.type == "INCOME" }
        
        val categoryMap = mutableMapOf<Long?, MutableList<BigDecimal>>()
        
        transactions.forEach { transaction ->
            categoryMap.getOrPut(transaction.categoryId) { mutableListOf() }
                .add(transaction.amount)
        }
        
        val total = transactions.sumOf { it.amount }
        
        return categoryMap.map { (categoryId, amounts) ->
            val category = categoryId?.let {
                categoryRepository.findById(it).orElse(null)
            }
            
            val categoryTotal = amounts.sum()
            
            CategoryBreakdownResponse(
                categoryId = categoryId,
                categoryName = category?.name ?: "Uncategorized",
                categoryColor = category?.color,
                amount = categoryTotal,
                transactionCount = amounts.size,
                percentage = if (total > BigDecimal.ZERO) {
                    (categoryTotal / total * BigDecimal(100)).setScale(2, RoundingMode.HALF_UP)
                } else {
                    BigDecimal.ZERO
                }
            )
        }.sortedByDescending { it.amount }
            .take(limit)
    }
    
    @Transactional(readOnly = true)
    fun getAccountBreakdown(userId: Long): List<AccountBreakdownResponse> {
        val accounts = accountRepository.findByUserId(userId)
        val totalBalance = accounts.sumOf { it.balance }
        
        return accounts.map { account ->
            AccountBreakdownResponse(
                accountId = account.id!!,
                accountName = account.name,
                accountType = account.type,
                balance = account.balance,
                percentage = if (totalBalance > BigDecimal.ZERO) {
                    (account.balance / totalBalance * BigDecimal(100)).setScale(2, RoundingMode.HALF_UP)
                } else {
                    BigDecimal.ZERO
                }
            )
        }.sortedByDescending { it.balance }
    }
    
    @Transactional(readOnly = true)
    fun getSpendingByCategory(
        userId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ): List<CategorySpendingResponse> {
        val transactions = transactionRepository.findByUserIdAndDateBetween(
            userId, startDate, endDate, null
        ).content.filter { it.type == "EXPENSE" }
        
        val categoryMap = mutableMapOf<Long?, MutableList<BigDecimal>>()
        
        transactions.forEach { transaction ->
            categoryMap.getOrPut(transaction.categoryId) { mutableListOf() }
                .add(transaction.amount)
        }
        
        val total = transactions.sumOf { it.amount }
        
        return categoryMap.map { (categoryId, amounts) ->
            val category = categoryId?.let {
                categoryRepository.findById(it).orElse(null)
            }
            
            val categoryTotal = amounts.sum()
            
            CategorySpendingResponse(
                categoryId = categoryId.toString(),
                categoryName = category?.name ?: "Uncategorized",
                amount = categoryTotal,
                percentage = if (total > BigDecimal.ZERO) {
                    (categoryTotal / total * BigDecimal(100)).setScale(2, RoundingMode.HALF_UP).toDouble()
                } else {
                    0.0
                },
                transactionCount = amounts.size
            )
        }.sortedByDescending { it.amount }
    }
    
    @Transactional(readOnly = true)
    fun getMonthlyTrends(
        userId: Long,
        months: Int = 6
    ): MonthlyTrendsResponse {
        val monthlyData = mutableListOf<MonthlyData>()
        val currentMonth = YearMonth.now()
        
        for (i in months - 1 downTo 0) {
            val month = currentMonth.minusMonths(i.toLong())
            val startDate = month.atDay(1)
            val endDate = month.atEndOfMonth()
            
            val transactions = transactionRepository.findByUserIdAndDateBetween(
                userId, startDate, endDate, null
            ).content
            
            val income = transactions
                .filter { it.type == "INCOME" }
                .sumOf { it.amount }
            
            val expenses = transactions
                .filter { it.type == "EXPENSE" }
                .sumOf { it.amount }
            
            val savings = income - expenses
            val savingsRate = if (income > BigDecimal.ZERO) {
                (savings / income * BigDecimal(100)).setScale(2, RoundingMode.HALF_UP).toDouble()
            } else {
                0.0
            }
            
            monthlyData.add(
                MonthlyData(
                    month = "${'$'}{month.year}-${'$'}{month.monthValue.toString().padStart(2, '0')}",
                    income = income,
                    expenses = expenses,
                    savings = savings,
                    savingsRate = savingsRate
                )
            )
        }
        
        // Calculate overall trend based on the last few months
        val incomeTrend = if (monthlyData.size > 1) {
            val firstIncome = monthlyData.first().income.toDouble()
            val lastIncome = monthlyData.last().income.toDouble()
            if (firstIncome != 0.0) {
                ((lastIncome - firstIncome) / firstIncome) * 100
            } else 0.0
        } else 0.0
        
        val expenseTrend = if (monthlyData.size > 1) {
            val firstExpense = monthlyData.first().expenses.toDouble()
            val lastExpense = monthlyData.last().expenses.toDouble()
            if (firstExpense != 0.0) {
                ((lastExpense - firstExpense) / firstExpense) * 100
            } else 0.0
        } else 0.0
        
        val savingsTrend = if (monthlyData.size > 1) {
            val firstSavings = monthlyData.first().savings.toDouble()
            val lastSavings = monthlyData.last().savings.toDouble()
            if (firstSavings != 0.0) {
                ((lastSavings - firstSavings) / firstSavings) * 100
            } else 0.0
        } else 0.0
        
        val overallTrend = when {
            incomeTrend > 5 && expenseTrend < 5 -> "UP"
            incomeTrend < -5 && expenseTrend > -5 -> "DOWN"
            else -> "STABLE"
        }
        
        return MonthlyTrendsResponse(
            monthlyData = monthlyData,
            overallTrend = overallTrend,
            incomeTrend = incomeTrend,
            expenseTrend = expenseTrend,
            savingsTrend = savingsTrend
        )
    }
    
    @Transactional(readOnly = true)
    fun getIncomeVsExpense(
        userId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ): IncomeExpenseResponse {
        val transactions = transactionRepository.findByUserIdAndDateBetween(
            userId, startDate, endDate, null
        ).content
        
        val totalIncome = transactions
            .filter { it.type == "INCOME" }
            .sumOf { it.amount }
        
        val totalExpense = transactions
            .filter { it.type == "EXPENSE" }
            .sumOf { it.amount }
        
        val netSavings = totalIncome - totalExpense
        val incomeExpenseRatio = if (totalIncome > BigDecimal.ZERO) {
            (totalExpense / totalIncome * BigDecimal(100)).setScale(2, RoundingMode.HALF_UP).toDouble()
        } else {
            0.0
        }
        val savingsRate = if (totalIncome > BigDecimal.ZERO) {
            (netSavings / totalIncome * BigDecimal(100)).setScale(2, RoundingMode.HALF_UP).toDouble()
        } else {
            0.0
        }
        
        return IncomeExpenseResponse(
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            netSavings = netSavings,
            incomeExpenseRatio = incomeExpenseRatio,
            savingsRate = savingsRate,
            periodStart = startDate.toString(),
            periodEnd = endDate.toString()
        )
    }
    
    @Transactional(readOnly = true)
    fun getFinancialHealth(
        userId: Long
    ): FinancialHealthResponse {
        val transactions = transactionRepository.findByUserIdAndDateBetween(
            userId, LocalDate.now().minusMonths(12), LocalDate.now(), null
        ).content
        
        val totalIncome = transactions
            .filter { it.type == "INCOME" }
            .sumOf { it.amount }
        
        val totalExpense = transactions
            .filter { it.type == "EXPENSE" }
            .sumOf { it.amount }
        
        val netSavings = totalIncome - totalExpense
        
        val savingsRate = if (totalIncome > BigDecimal.ZERO) {
            (netSavings / totalIncome * BigDecimal(100)).setScale(2, RoundingMode.HALF_UP).toDouble()
        } else {
            0.0
        }
        
        val debtToIncomeRatio = 0.0 // Placeholder - would need to fetch debts separately
        val expenseToIncomeRatio = if (totalIncome > BigDecimal.ZERO) {
            (totalExpense / totalIncome * BigDecimal(100)).setScale(2, RoundingMode.HALF_UP).toDouble()
        } else {
            0.0
        }
        
        // Placeholder for emergency fund calculation
        val emergencyFundMonths = 0.0 
        
        val financialRatios = FinancialRatios(
            savingsRate = savingsRate,
            debtToIncomeRatio = debtToIncomeRatio,
            expenseToIncomeRatio = expenseToIncomeRatio,
            emergencyFundMonths = emergencyFundMonths
        )
        
        val healthScore = calculateHealthScore(savingsRate, expenseToIncomeRatio, debtToIncomeRatio, emergencyFundMonths)
        val healthGrade = calculateHealthGrade(healthScore)
        
        val recommendations = generateRecommendations(financialRatios)
        val insights = generateInsights(totalIncome, totalExpense, netSavings)
        
        return FinancialHealthResponse(
            healthScore = healthScore,
            healthGrade = healthGrade,
            financialRatios = financialRatios,
            recommendations = recommendations,
            insights = insights,
            periodStart = LocalDate.now().minusMonths(12).toString(),
            periodEnd = LocalDate.now().toString()
        )
    }
    
    @Transactional(readOnly = true)
    fun getSavingsRate(
        userId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ): SavingsRateResponse {
        val transactions = transactionRepository.findByUserIdAndDateBetween(
            userId, startDate, endDate, null
        ).content
        
        val totalIncome = transactions
            .filter { it.type == "INCOME" }
            .sumOf { it.amount }
        
        val totalExpense = transactions
            .filter { it.type == "EXPENSE" }
            .sumOf { it.amount }
        
        val totalSavings = totalIncome - totalExpense
        val savingsRate = if (totalIncome > BigDecimal.ZERO) {
            (totalSavings / totalIncome * BigDecimal(100)).setScale(2, RoundingMode.HALF_UP).toDouble()
        } else {
            0.0
        }
        
        return SavingsRateResponse(
            savingsRate = savingsRate,
            totalIncome = totalIncome,
            totalSavings = totalSavings,
            periodStart = startDate.toString(),
            periodEnd = endDate.toString()
        )
    }
    
    @Transactional(readOnly = true)
    fun getExpenseForecast(
        userId: Long,
        monthsAhead: Int = 3
    ): ExpenseForecastResponse {
        // Get historical expense data for the past 6 months
        val historicalStartDate = LocalDate.now().minusMonths(6)
        val historicalEndDate = LocalDate.now()
        
        val transactions = transactionRepository.findByUserIdAndDateBetween(
            userId, historicalStartDate, historicalEndDate, null
        ).content
        
        val expenseTransactions = transactions.filter { it.type == "EXPENSE" }
        
        // Group by category and calculate average monthly expense
        val categoryMap = mutableMapOf<Long?, MutableList<BigDecimal>>()
        
        expenseTransactions.forEach { transaction ->
            categoryMap.getOrPut(transaction.categoryId) { mutableListOf() }
                .add(transaction.amount)
        }
        
        val forecastedExpenses = mutableListOf<ForecastedExpense>()
        val totalHistoricalExpenses = expenseTransactions.sumOf { it.amount }
        
        categoryMap.forEach { (categoryId, amounts) ->
            val category = categoryId?.let {
                categoryRepository.findById(it).orElse(null)
            }
            
            val categoryTotal = amounts.sum()
            val monthlyAverage = categoryTotal / BigDecimal(6) // Past 6 months
            
            // Project forward assuming same pattern
            val forecastedAmount = monthlyAverage * BigDecimal(monthsAhead)
            
            val percentageOfTotal = if (totalHistoricalExpenses > BigDecimal.ZERO) {
                (categoryTotal / totalHistoricalExpenses * BigDecimal(100)).setScale(2, RoundingMode.HALF_UP).toDouble()
            } else {
                0.0
            }
            
            forecastedExpenses.add(
                ForecastedExpense(
                    categoryId = categoryId.toString(),
                    categoryName = category?.name ?: "Uncategorized",
                    forecastedAmount = forecastedAmount,
                    percentageOfTotal = percentageOfTotal
                )
            )
        }
        
        val totalForecastedAmount = forecastedExpenses.sumOf { it.forecastedAmount }
        
        return ExpenseForecastResponse(
            forecastedExpenses = forecastedExpenses.sortedByDescending { it.forecastedAmount },
            totalForecastedAmount = totalForecastedAmount,
            confidenceLevel = 0.75, // Placeholder confidence level
            periodStart = LocalDate.now().plusDays(1).toString(),
            periodEnd = LocalDate.now().plusMonths(monthsAhead).toString()
        )
    }
    
    private fun calculateHealthScore(savingsRate: Double, expenseToIncomeRatio: Double, debtToIncomeRatio: Double, emergencyFundMonths: Double): Int {
        var score = 0
        
        // Savings rate contributes up to 25 points
        score += minOf((savingsRate / 4), 25.0).toInt()
        
        // Lower expense-to-income ratio is better (contributes up to 25 points)
        score += maxOf(0, (25 - (expenseToIncomeRatio / 4))).toInt()
        
        // Lower debt-to-income ratio is better (contributes up to 20 points)
        score += maxOf(0, (20 - (debtToIncomeRatio / 5))).toInt()
        
        // Emergency fund (contributes up to 15 points)
        score += minOf(emergencyFundMonths * 2.5, 15.0).toInt() // 6 months = 15 points
        
        // Cap at 100
        return minOf(score, 100)
    }
    
    private fun calculateHealthGrade(healthScore: Int): String {
        return when (healthScore) {
            in 90..100 -> "A+"
            in 80..<90 -> "A"
            in 70..<80 -> "B"
            in 60..<70 -> "C"
            in 50..<60 -> "D"
            else -> "F"
        }
    }
    
    private fun generateRecommendations(ratios: FinancialRatios): List<String> {
        val recommendations = mutableListOf<String>()
        
        if (ratios.savingsRate < 10) {
            recommendations.add("Try to increase your savings rate to at least 10% of your income")
        }
        
        if (ratios.expenseToIncomeRatio > 50) {
            recommendations.add("Consider reducing your expenses to below 50% of your income")
        }
        
        if (ratios.debtToIncomeRatio > 36) {
            recommendations.add("Focus on paying down debt to reduce your debt-to-income ratio below 36%")
        }
        
        if (ratios.emergencyFundMonths < 3) {
            recommendations.add("Build an emergency fund covering 3-6 months of expenses")
        }
        
        if (recommendations.isEmpty()) {
            recommendations.add("Your financial health looks good! Continue with your current practices.")
        }
        
        return recommendations
    }
    
    private fun generateInsights(totalIncome: BigDecimal, totalExpense: BigDecimal, netSavings: BigDecimal): List<String> {
        val insights = mutableListOf<String>()
        
        if (netSavings > BigDecimal.ZERO) {
            insights.add("You are living below your means and saving ${'$'}${'$'}{netSavings}")
        } else {
            insights.add("You are spending more than you earn. Consider reducing expenses.")
        }
        
        return insights
    }
}