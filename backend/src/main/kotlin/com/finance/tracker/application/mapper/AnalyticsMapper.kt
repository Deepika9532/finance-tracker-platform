// src/main/kotlin/com/finance/tracker/application/mapper/AnalyticsMapper.kt
package com.finance.tracker.application.mapper

import com.finance.tracker.api.dto.response.analytics.*
import com.finance.tracker.domain.entities.Transaction
import com.finance.tracker.domain.entities.Budget
import com.finance.tracker.domain.entities.SavingsGoal
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import java.util.*

@Component
class AnalyticsMapper {

    fun toAnalyticsResponse(
        transactions: List<Transaction>,
        budgets: List<Budget>,
        savingsGoals: List<SavingsGoal>,
        startDate: LocalDate,
        endDate: LocalDate,
        includeBenchmarks: Boolean = false,
        includeRecommendations: Boolean = true
    ): AnalyticsResponse {
        val period = AnalyticsPeriod(startDate, endDate, determinePeriodType(startDate, endDate))
        
        val financialSummary = calculateFinancialSummary(transactions)
        val spendingInsights = calculateSpendingInsights(transactions, startDate, endDate)
        val incomeInsights = calculateIncomeInsights(transactions)
        val savingsInsights = calculateSavingsInsights(transactions, savingsGoals)
        val trends = calculateTrends(transactions, startDate, endDate)
        
        val benchmarks = if (includeBenchmarks) {
            calculateBenchmarks(financialSummary, transactions.size)
        } else null
        
        val recommendations = if (includeRecommendations) {
            generateAnalyticsRecommendations(
                financialSummary, 
                spendingInsights, 
                savingsInsights, 
                budgets
            )
        } else emptyList()
        
        return AnalyticsResponse(
            period = period,
            financialSummary = financialSummary,
            spendingInsights = spendingInsights,
            incomeInsights = incomeInsights,
            savingsInsights = savingsInsights,
            trends = trends,
            benchmarks = benchmarks,
            recommendations = recommendations
        )
    }

    fun toMonthlySummaryResponse(
        monthlyData: Map<YearMonth, List<Transaction>>,
        overallData: Map<String, Any>
    ): MonthlySummaryResponse {
        val summaries = monthlyData.map { (month, transactions) ->
            val income = transactions.filter { it.type == "INCOME" }.sumOf { it.amount }
            val expense = transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
            val savings = income.subtract(expense)
            val savingsRate = MapperUtils.calculateSavingsRate(income, expense)
            
            val largestExpense = transactions
                .filter { it.type == "EXPENSE" }
                .maxByOrNull { it.amount }
                ?.let { transaction ->
                    ExpenseItem(
                        date = transaction.transactionDate,
                        amount = transaction.amount,
                        category = transaction.category.name,
                        description = transaction.description ?: ""
                    )
                }
            
            val largestIncome = transactions
                .filter { it.type == "INCOME" }
                .maxByOrNull { it.amount }
                ?.let { transaction ->
                    IncomeItem(
                        date = transaction.transactionDate,
                        amount = transaction.amount,
                        source = transaction.category.name,
                        description = transaction.description ?: ""
                    )
                }
            
            val categoryBreakdown = transactions
                .groupBy { it.category }
                .mapValues { (_, categoryTransactions) ->
                    val amount = categoryTransactions.sumOf { it.amount }
                    val averageDaily = amount.divide(
                        BigDecimal(month.lengthOfMonth()), 
                        2, 
                        java.math.RoundingMode.HALF_UP
                    )
                    
                    CategoryMonthly(
                        categoryId = categoryTransactions.first().category.id.toString(),
                        categoryName = categoryTransactions.first().category.name,
                        amount = amount,
                        percentage = 0.0, // Would need total
                        averageDaily = averageDaily,
                        transactionCount = categoryTransactions.size
                    )
                }
            
            MonthSummary(
                month = month,
                income = income,
                expense = expense,
                savings = savings,
                savingsRate = savingsRate,
                transactionCount = transactions.size,
                averageTransaction = if (transactions.isNotEmpty()) {
                    transactions.sumOf { it.amount }.divide(
                        BigDecimal(transactions.size), 
                        2, 
                        java.math.RoundingMode.HALF_UP
                    )
                } else BigDecimal.ZERO,
                largestExpense = largestExpense,
                largestIncome = largestIncome,
                categoryBreakdown = categoryBreakdown
            )
        }.sortedByDescending { it.month }
        
        val overall = overallData.let {
            OverallSummary(
                totalMonths = it["totalMonths"] as Int,
                averageMonthlyIncome = it["averageMonthlyIncome"] as BigDecimal,
                averageMonthlyExpense = it["averageMonthlyExpense"] as BigDecimal,
                averageMonthlySavings = it["averageMonthlySavings"] as BigDecimal,
                averageSavingsRate = it["averageSavingsRate"] as Double,
                totalIncome = it["totalIncome"] as BigDecimal,
                totalExpense = it["totalExpense"] as BigDecimal,
                totalSavings = it["totalSavings"] as BigDecimal,
                bestMonth = it["bestMonth"] as? YearMonth,
                worstMonth = it["worstMonth"] as? YearMonth
            )
        }
        
        val trends = MonthlyTrends(
            incomeTrend = calculateTrendDirection(summaries.map { it.income }),
            expenseTrend = calculateTrendDirection(summaries.map { it.expense }),
            savingsTrend = calculateTrendDirection(summaries.map { it.savings }),
            incomeVolatility = calculateVolatility(summaries.map { it.income.toDouble() }),
            expenseVolatility = calculateVolatility(summaries.map { it.expense.toDouble() })
        )
        
        val comparisons = calculateMonthlyComparisons(summaries)
        
        return MonthlySummaryResponse(
            summaries = summaries,
            overall = overall,
            trends = trends,
            comparisons = comparisons
        )
    }

    private fun determinePeriodType(startDate: LocalDate, endDate: LocalDate): String {
        val daysBetween = ChronoUnit.DAYS.between(startDate, endDate)
        
        return when {
            daysBetween <= 1 -> "DAY"
            daysBetween <= 7 -> "WEEK"
            daysBetween <= 31 -> "MONTH"
            daysBetween <= 93 -> "QUARTER"
            daysBetween <= 365 -> "YEAR"
            else -> "CUSTOM"
        }
    }

    private fun calculateFinancialSummary(transactions: List<Transaction>): FinancialSummary {
        val income = transactions.filter { it.type == "INCOME" }.sumOf { it.amount }
        val expense = transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
        val savings = income.subtract(expense)
        val savingsRate = MapperUtils.calculateSavingsRate(income, expense)
        
        // For demo purposes, calculate average monthly (would need proper monthly grouping)
        val transactionCount = transactions.size
        val averageMonthlyIncome = income.divide(BigDecimal("3"), 2, java.math.RoundingMode.HALF_UP) // Assume 3 months
        val averageMonthlyExpense = expense.divide(BigDecimal("3"), 2, java.math.RoundingMode.HALF_UP)
        val averageMonthlySavings = savings.divide(BigDecimal("3"), 2, java.math.RoundingMode.HALF_UP)
        
        // Simplified financial health score
        val emergencyFundMonths = 3.0 // Would need actual emergency fund data
        val debtToIncomeRatio = 0.25 // Would need actual debt data
        val financialHealthScore = MapperUtils.getFinancialHealthScore(
            savingsRate, 
            emergencyFundMonths, 
            debtToIncomeRatio
        )
        
        return FinancialSummary(
            totalIncome = income,
            totalExpense = expense,
            netSavings = savings,
            savingsRate = savingsRate,
            averageMonthlyIncome = averageMonthlyIncome,
            averageMonthlyExpense = averageMonthlyExpense,
            averageMonthlySavings = averageMonthlySavings,
            financialHealthScore = financialHealthScore
        )
    }

    private fun calculateSpendingInsights(
        transactions: List<Transaction>,
        startDate: LocalDate,
        endDate: LocalDate
    ): SpendingInsights {
        val expenseTransactions = transactions.filter { it.type == "EXPENSE" }
        
        // Top spending categories
        val topSpendingCategories = expenseTransactions
            .groupBy { it.category }
            .map { (category, categoryTransactions) ->
                val amount = categoryTransactions.sumOf { it.amount }
                CategoryInsight(
                    categoryId = category.id.toString(),
                    categoryName = category.name,
                    amount = amount,
                    percentage = 0.0, // Would need total
                    averageMonthly = amount.divide(BigDecimal("3"), 2, java.math.RoundingMode.HALF_UP),
                    trend = 0.0, // Would need historical data
                    comparedToAverage = 0.0 // Would need average data
                )
            }
            .sortedByDescending { it.amount }
            .take(5)
        
        // Largest expenses
        val largestExpenses = expenseTransactions
            .sortedByDescending { it.amount }
            .take(5)
            .map { transaction ->
                ExpenseInsight(
                    transactionId = transaction.id.toString(),
                    date = transaction.transactionDate,
                    amount = transaction.amount,
                    categoryName = transaction.category.name,
                    description = transaction.description ?: "",
                    percentageOfTotal = if (expenseTransactions.isNotEmpty()) {
                        transaction.amount.divide(
                            expenseTransactions.sumOf { it.amount }, 
                            4, 
                            java.math.RoundingMode.HALF_UP
                        ).toDouble() * 100
                    } else 0.0
                )
            }
        
        // Spending patterns
        val spendingPatterns = identifySpendingPatterns(expenseTransactions)
        
        // Unusual spending
        val unusualSpending = detectUnusualSpending(expenseTransactions)
        
        // Time distribution
        val timeDistribution = calculateTimeDistribution(expenseTransactions)
        
        // Payment method distribution
        val methodDistribution = calculateMethodDistribution(expenseTransactions)
        
        return SpendingInsights(
            topSpendingCategories = topSpendingCategories,
            largestExpenses = largestExpenses,
            spendingPatterns = spendingPatterns,
            unusualSpending = unusualSpending,
            spendingByTime = timeDistribution,
            spendingByPaymentMethod = methodDistribution
        )
    }

    private fun identifySpendingPatterns(transactions: List<Transaction>): List<PatternInsight> {
        // Group by description patterns
        val patterns = mutableMapOf<String, MutableList<Transaction>>()
        
        transactions.forEach { transaction ->
            val key = transaction.description?.lowercase()?.take(20) ?: "unknown"
            patterns.getOrPut(key) { mutableListOf() }.add(transaction)
        }
        
        return patterns.filter { it.value.size >= 2 }.map { (pattern, patternTransactions) ->
            PatternInsight(
                patternType = determinePatternType(patternTransactions),
                description = pattern,
                frequency = "${patternTransactions.size} times",
                totalAmount = patternTransactions.sumOf { it.amount },
                transactionCount = patternTransactions.size
            )
        }
    }

    private fun determinePatternType(transactions: List<Transaction>): String {
        if (transactions.size < 2) return "IRREGULAR"
        
        val dates = transactions.map { it.transactionDate }.sorted()
        val intervals = mutableListOf<Long>()
        
        for (i in 1 until dates.size) {
            intervals.add(dates[i - 1].until(dates[i]).days)
        }
        
        val averageInterval = intervals.average()
        
        return when {
            averageInterval >= 28 -> "MONTHLY"
            averageInterval >= 14 -> "BI_WEEKLY"
            averageInterval >= 7 -> "WEEKLY"
            else -> "FREQUENT"
        }
    }

    private fun detectUnusualSpending(transactions: List<Transaction>): List<UnusualSpending> {
        if (transactions.size < 10) return emptyList()
        
        val amounts = transactions.map { it.amount.toDouble() }
        val mean = amounts.average()
        val stdDev = calculateStandardDeviation(amounts, mean)
        
        return transactions.filter { transaction ->
            val zScore = (transaction.amount.toDouble() - mean) / stdDev
            zScore.absoluteValue > 2.0
        }.map { transaction ->
            val zScore = (transaction.amount.toDouble() - mean) / stdDev
            UnusualSpending(
                date = transaction.transactionDate,
                amount = transaction.amount,
                categoryName = transaction.category.name,
                deviation = zScore,
                description = transaction.description ?: "Unusual spending"
            )
        }
    }

    private fun calculateTimeDistribution(transactions: List<Transaction>): TimeDistribution {
        val byHour = transactions.groupBy { it.transactionDate.atStartOfDay().hour }
        val byDay = transactions.groupBy { it.transactionDate.dayOfWeek }
        val byMonth = transactions.groupBy { it.transactionDate.month }
        
        val peakHour = byHour.maxByOrNull { it.value.size }?.key ?: 0
        
        return TimeDistribution(
            byHourOfDay = byHour.mapValues { (_, hourTransactions) ->
                hourTransactions.sumOf { it.amount }
            },
            byDayOfWeek = byDay.mapValues { (_, dayTransactions) ->
                dayTransactions.sumOf { it.amount }
            },
            byMonth = byMonth.mapValues { (_, monthTransactions) ->
                monthTransactions.sumOf { it.amount }
            },
            peakSpendingTime = when (peakHour) {
                in 6..11 -> "Morning"
                in 12..17 -> "Afternoon"
                in 18..23 -> "Evening"
                else -> "Night"
            }
        )
    }

    private fun calculateMethodDistribution(transactions: List<Transaction>): MethodDistribution {
        val byMethod = transactions.groupBy { it.paymentMethod ?: "Unknown" }
        val mostUsedMethod = byMethod.maxByOrNull { it.value.size }?.key ?: "Unknown"
        
        return MethodDistribution(
            byMethod = byMethod.mapValues { (_, methodTransactions) ->
                methodTransactions.sumOf { it.amount }
            },
            mostUsedMethod = mostUsedMethod,
            methodCount = byMethod.size
        )
    }

    private fun calculateIncomeInsights(transactions: List<Transaction>): IncomeInsights {
        val incomeTransactions = transactions.filter { it.type == "INCOME" }
        
        // Income sources
        val incomeSources = incomeTransactions
            .groupBy { it.category }
            .map { (category, categoryTransactions) ->
                val amount = categoryTransactions.sumOf { it.amount }
                IncomeSource(
                    source = category.name,
                    amount = amount,
                    percentage = if (incomeTransactions.isNotEmpty()) {
                        amount.divide(
                            incomeTransactions.sumOf { it.amount }, 
                            4, 
                            java.math.RoundingMode.HALF_UP
                        ).toDouble() * 100
                    } else 0.0,
                    frequency = determineFrequency(categoryTransactions),
                    reliability = 0.8 // Would need historical consistency data
                )
            }
        
        // Income stability
        val incomeStability = calculateIncomeStability(incomeTransactions)
        
        // Income growth (simplified)
        val incomeGrowth = calculateIncomeGrowth(incomeTransactions)
        
        // Irregular income
        val irregularIncome = detectIrregularIncome(incomeTransactions)
        
        return IncomeInsights(
            incomeSources = incomeSources,
            incomeStability = incomeStability,
            incomeGrowth = incomeGrowth,
            irregularIncome = irregularIncome
        )
    }

    private fun calculateIncomeStability(transactions: List<Transaction>): Double {
        if (transactions.size < 3) return 0.0
        
        val amounts = transactions.map { it.amount.toDouble() }
        val mean = amounts.average()
        val stdDev = calculateStandardDeviation(amounts, mean)
        
        // Lower coefficient of variation means more stable income
        val cv = stdDev / mean
        return (1 - cv.coerceIn(0.0, 1.0))
    }

    private fun calculateIncomeGrowth(transactions: List<Transaction>): Double {
        if (transactions.size < 2) return 0.0
        
        val sortedByDate = transactions.sortedBy { it.transactionDate }
        val firstHalf = sortedByDate.take(sortedByDate.size / 2)
        val secondHalf = sortedByDate.takeLast(sortedByDate.size / 2)
        
        val firstAverage = firstHalf.sumOf { it.amount.toDouble() } / firstHalf.size
        val secondAverage = secondHalf.sumOf { it.amount.toDouble() } / secondHalf.size
        
        return if (firstAverage > 0) {
            ((secondAverage - firstAverage) / firstAverage) * 100
        } else 0.0
    }

    private fun detectIrregularIncome(transactions: List<Transaction>): List<IrregularIncome> {
        if (transactions.size < 5) return emptyList()
        
        val amounts = transactions.map { it.amount.toDouble() }
        val mean = amounts.average()
        val stdDev = calculateStandardDeviation(amounts, mean)
        
        return transactions.filter { transaction ->
            val zScore = (transaction.amount.toDouble() - mean) / stdDev
            zScore.absoluteValue > 1.5
        }.map { transaction ->
            IrregularIncome(
                date = transaction.transactionDate,
                amount = transaction.amount,
                source = transaction.category.name,
                description = transaction.description ?: "Irregular income"
            )
        }
    }

    private fun determineFrequency(transactions: List<Transaction>): String {
        if (transactions.size < 2) return "ONE_TIME"
        
        val dates = transactions.map { it.transactionDate }.sorted()
        val intervals = mutableListOf<Long>()
        
        for (i in 1 until dates.size) {
            intervals.add(dates[i - 1].until(dates[i]).days)
        }
        
        val averageInterval = intervals.average()
        
        return when {
            averageInterval >= 28 -> "MONTHLY"
            averageInterval >= 14 -> "BI_WEEKLY"
            averageInterval >= 7 -> "WEEKLY"
            else -> "IRREGULAR"
        }
    }

    private fun calculateSavingsInsights(
        transactions: List<Transaction>,
        savingsGoals: List<SavingsGoal>
    ): SavingsInsights {
        // Group by month for savings rate trend
        val monthlySavings = transactions
            .groupBy { YearMonth.from(it.transactionDate) }
            .map { (month, monthTransactions) ->
                val income = monthTransactions.filter { it.type == "INCOME" }.sumOf { it.amount }
                val expense = monthTransactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
                val savingsRate = MapperUtils.calculateSavingsRate(income, expense)
                
                SavingsRatePoint(
                    period = month.toString(),
                    savingsRate = savingsRate,
                    income = income,
                    expenses = expense
                )
            }
            .sortedBy { it.period }
        
        // Savings goals progress
        val goalsProgress = savingsGoals.map { goal ->
            GoalProgress(
                goalId = goal.id.toString(),
                goalName = goal.name,
                targetAmount = goal.targetAmount,
                currentAmount = goal.currentAmount,
                percentageComplete = if (goal.targetAmount.compareTo(BigDecimal.ZERO) > 0) {
                    goal.currentAmount.divide(goal.targetAmount, 4, java.math.RoundingMode.HALF_UP).toDouble() * 100
                } else 0.0,
                daysRemaining = goal.targetDate?.let { 
                    ChronoUnit.DAYS.between(LocalDate.now(), it).toInt()
                },
                monthlyContributionNeeded = calculateMonthlyContributionNeeded(goal),
                isOnTrack = isGoalOnTrack(goal)
            )
        }
        
        // Savings opportunities
        val savingsOpportunities = identifySavingsOpportunities(transactions)
        
        // Emergency fund status
        val emergencyFundStatus = calculateEmergencyFundStatus(transactions, savingsGoals)
        
        return SavingsInsights(
            savingsRateTrend = monthlySavings,
            savingsGoalsProgress = goalsProgress,
            potentialSavings = savingsOpportunities.sumOf { it.potentialSaving },
            savingsOpportunities = savingsOpportunities,
            emergencyFundStatus = emergencyFundStatus
        )
    }

    private fun calculateMonthlyContributionNeeded(goal: SavingsGoal): BigDecimal {
        goal.targetDate?.let { targetDate ->
            val monthsRemaining = ChronoUnit.MONTHS.between(LocalDate.now(), targetDate)
            if (monthsRemaining > 0) {
                val remainingAmount = goal.targetAmount.subtract(goal.currentAmount)
                return remainingAmount.divide(BigDecimal(monthsRemaining), 2, java.math.RoundingMode.HALF_UP)
            }
        }
        return BigDecimal.ZERO
    }

    private fun isGoalOnTrack(goal: SavingsGoal): Boolean {
        goal.targetDate?.let { targetDate ->
            val totalMonths = ChronoUnit.MONTHS.between(goal.createdAt.toLocalDate(), targetDate)
            val elapsedMonths = ChronoUnit.MONTHS.between(goal.createdAt.toLocalDate(), LocalDate.now())
            
            if (totalMonths > 0 && elapsedMonths > 0) {
                val expectedProgress = BigDecimal(elapsedMonths).divide(
                    BigDecimal(totalMonths), 
                    4, 
                    java.math.RoundingMode.HALF_UP
                )
                val actualProgress = goal.currentAmount.divide(
                    goal.targetAmount, 
                    4, 
                    java.math.RoundingMode.HALF_UP
                )
                
                return actualProgress >= expectedProgress.multiply(BigDecimal("0.9")) // 90% of expected
            }
        }
        return true
    }

    private fun identifySavingsOpportunities(transactions: List<Transaction>): List<SavingsOpportunity> {
        val expenseTransactions = transactions.filter { it.type == "EXPENSE" }
        val opportunities = mutableListOf<SavingsOpportunity>()
        
        // Identify categories with high spending
        val highSpendingCategories = expenseTransactions
            .groupBy { it.category }
            .filter { it.value.sumOf { t -> t.amount } > BigDecimal("500") }
        
        highSpendingCategories.forEach { (category, categoryTransactions) ->
            val currentSpending = categoryTransactions.sumOf { it.amount }
            val potentialSaving = currentSpending.multiply(BigDecimal("0.15")) // Assume 15% reduction
            
            opportunities.add(
                SavingsOpportunity(
                    categoryId = category.id.toString(),
                    categoryName = category.name,
                    currentSpending = currentSpending,
                    potentialSaving = potentialSaving,
                    action = "Review and reduce unnecessary expenses",
                    estimatedImpact = 15.0
                )
            )
        }
        
        return opportunities
    }

    private fun calculateEmergencyFundStatus(
        transactions: List<Transaction>,
        savingsGoals: List<SavingsGoal>
    ): EmergencyFundStatus {
        val monthlyExpense = transactions
            .filter { it.type == "EXPENSE" }
            .sumOf { it.amount }
            .divide(BigDecimal("3"), 2, java.math.RoundingMode.HALF_UP) // Assume 3 months data
        
        val recommendedAmount = monthlyExpense.multiply(BigDecimal("6")) // 6 months of expenses
        
        // Find emergency fund goal
        val emergencyGoal = savingsGoals.find { 
            it.name.contains("emergency", ignoreCase = true) || 
            it.category?.contains("emergency", ignoreCase = true) == true
        }
        
        val currentAmount = emergencyGoal?.currentAmount ?: BigDecimal.ZERO
        val percentageComplete = if (recommendedAmount.compareTo(BigDecimal.ZERO) > 0) {
            currentAmount.divide(recommendedAmount, 4, java.math.RoundingMode.HALF_UP).toDouble() * 100
        } else 0.0
        
        val monthsCovered = if (monthlyExpense.compareTo(BigDecimal.ZERO) > 0) {
            currentAmount.divide(monthlyExpense, 1, java.math.RoundingMode.HALF_UP).toDouble()
        } else 0.0
        
        val status = when {
            monthsCovered >= 6 -> "STRONG"
            monthsCovered >= 3 -> "ADEQUATE"
            else -> "INSUFFICIENT"
        }
        
        val recommendation = when (status) {
            "INSUFFICIENT" -> "Build emergency fund to cover 3-6 months of expenses"
            "ADEQUATE" -> "Consider increasing to 6+ months for added security"
            else -> "Maintain current level and focus on other financial goals"
        }
        
        return EmergencyFundStatus(
            recommendedAmount = recommendedAmount,
            currentAmount = currentAmount,
            percentageComplete = percentageComplete,
            monthsCovered = monthsCovered,
            status = status,
            recommendation = recommendation
        )
    }

    private fun calculateTrends(
        transactions: List<Transaction>,
        startDate: LocalDate,
        endDate: LocalDate
    ): AnalyticsTrends {
        // Simplified trend calculations
        val incomeTrend = calculateTrendData(transactions.filter { it.type == "INCOME" })
        val expenseTrend = calculateTrendData(transactions.filter { it.type == "EXPENSE" })
        val savingsTrend = calculateTrendDataForSavings(transactions)
        
        // Category trends
        val categoryTrends = mutableMapOf<String, TrendData>()
        transactions.groupBy { it.category }.forEach { (category, categoryTransactions) ->
            categoryTrends[category.name] = calculateTrendData(categoryTransactions)
        }
        
        return AnalyticsTrends(
            incomeTrend = incomeTrend,
            expenseTrend = expenseTrend,
            savingsTrend = savingsTrend,
            categoryTrends = categoryTrends,
            seasonalPatterns = emptyList(), // Would need seasonal analysis
            forecast = ForecastData() // Would need forecasting
        )
    }

    private fun calculateTrendData(transactions: List<Transaction>): TrendData {
        if (transactions.size < 4) {
            return TrendData("STABLE", 0.0, 0.0, false)
        }
        
        // Split into halves for comparison
        val sorted = transactions.sortedBy { it.transactionDate }
        val firstHalf = sorted.take(sorted.size / 2)
        val secondHalf = sorted.takeLast(sorted.size / 2)
        
        val firstAverage = firstHalf.sumOf { it.amount.toDouble() } / firstHalf.size
        val secondAverage = secondHalf.sumOf { it.amount.toDouble() } / secondHalf.size
        
        val percentageChange = if (firstAverage > 0) {
            ((secondAverage - firstAverage) / firstAverage) * 100
        } else 0.0
        
        val direction = when {
            percentageChange > 5 -> "UP"
            percentageChange < -5 -> "DOWN"
            else -> "STABLE"
        }
        
        val strength = percentageChange.absoluteValue / 20.0 // Normalize to 0-1
        
        return TrendData(
            direction = direction,
            strength = strength.coerceIn(0.0, 1.0),
            percentageChange = percentageChange,
            isStatisticallySignificant = transactions.size >= 10
        )
    }

    private fun calculateTrendDataForSavings(transactions: List<Transaction>): TrendData {
        // Group by month for savings calculation
        val monthlySavings = transactions
            .groupBy { YearMonth.from(it.transactionDate) }
            .map { (_, monthTransactions) ->
                val income = monthTransactions.filter { it.type == "INCOME" }.sumOf { it.amount }
                val expense = monthTransactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
                income.subtract(expense)
            }
        
        if (monthlySavings.size < 2) {
            return TrendData("STABLE", 0.0, 0.0, false)
        }
        
        val firstHalf = monthlySavings.take(monthlySavings.size / 2)
        val secondHalf = monthlySavings.takeLast(monthlySavings.size / 2)
        
        val firstAverage = firstHalf.sumOf { it.toDouble() } / firstHalf.size
        val secondAverage = secondHalf.sumOf { it.toDouble() } / secondHalf.size
        
        val percentageChange = if (firstAverage.absoluteValue > 0) {
            ((secondAverage - firstAverage) / firstAverage.absoluteValue) * 100
        } else 0.0
        
        val direction = when {
            percentageChange > 10 -> "UP"
            percentageChange < -10 -> "DOWN"
            else -> "STABLE"
        }
        
        return TrendData(
            direction = direction,
            strength = percentageChange.absoluteValue / 30.0,
            percentageChange = percentageChange,
            isStatisticallySignificant = monthlySavings.size >= 6
        )
    }

    private fun calculateBenchmarks(
        financialSummary: FinancialSummary,
        transactionCount: Int
    ): Benchmarks {
        // Simplified benchmark calculations
        val peerComparison = PeerComparison(
            ageGroup = "25-34",
            incomeRange = "$50k-$75k",
            location = "United States",
            comparison = mapOf(
                "savingsRate" to ComparisonMetric(
                    userValue = BigDecimal.valueOf(financialSummary.savingsRate),
                    peerAverage = BigDecimal.valueOf(15.0),
                    percentile = 65.0,
                    interpretation = "Above average"
                ),
                "monthlyExpense" to ComparisonMetric(
                    userValue = financialSummary.averageMonthlyExpense,
                    peerAverage = BigDecimal.valueOf(2500.0),
                    percentile = 50.0,
                    interpretation = "Average"
                )
            )
        )
        
        val industryAverages = IndustryAverages(
            savingsRate = 15.0,
            housingCostPercentage = 30.0,
            transportationCostPercentage = 15.0,
            foodCostPercentage = 12.0,
            entertainmentCostPercentage = 8.0
        )
        
        val healthScore = HealthScore(
            score = financialSummary.financialHealthScore,
            category = MapperUtils.getHealthCategory(financialSummary.financialHealthScore),
            breakdown = mapOf(
                "savings" to 40,
                "emergencyFund" to 30,
                "debt" to 30
            ),
            improvements = when (financialSummary.financialHealthScore) {
                in 0..39 -> listOf("Increase savings rate", "Build emergency fund", "Reduce debt")
                in 40..59 -> listOf("Aim for 20% savings rate", "Diversify investments")
                else -> listOf("Maintain good habits", "Consider advanced investments")
            }
        )
        
        return Benchmarks(
            peerComparison = peerComparison,
            industryAverages = industryAverages,
            financialHealthScore = healthScore
        )
    }

    private fun generateAnalyticsRecommendations(
        financialSummary: FinancialSummary,
        spendingInsights: SpendingInsights,
        savingsInsights: SavingsInsights,
        budgets: List<Budget>
    ): List<AnalyticsRecommendation> {
        val recommendations = mutableListOf<AnalyticsRecommendation>()
        
        // Savings rate recommendation
        if (financialSummary.savingsRate < 20.0) {
            recommendations.add(
                AnalyticsRecommendation(
                    id = UUID.randomUUID().toString(),
                    category = "SAVINGS",
                    title = "Increase Savings Rate",
                    description = "Your savings rate of ${"%.1f".format(financialSummary.savingsRate)}% is below the recommended 20%",
                    action = "Review top spending categories for reduction opportunities",
                    priority = "HIGH",
                    estimatedImpact = financialSummary.averageMonthlyIncome
                        .multiply(BigDecimal("0.2"))
                        .subtract(financialSummary.averageMonthlySavings),
                    implementationDifficulty = "MODERATE",
                    timeline = "1-3 months"
                )
            )
        }
        
        // Emergency fund recommendation
        if (savingsInsights.emergencyFundStatus.status == "INSUFFICIENT") {
            recommendations.add(
                AnalyticsRecommendation(
                    id = UUID.randomUUID().toString(),
                    category = "SAVINGS",
                    title = "Build Emergency Fund",
                    description = "Your emergency fund covers ${"%.1f".format(savingsInsights.emergencyFundStatus.monthsCovered)} months of expenses (recommended: 3-6 months)",
                    action = "Set up automatic transfers to emergency savings",
                    priority = "HIGH",
                    estimatedImpact = savingsInsights.emergencyFundStatus.recommendedAmount
                        .subtract(savingsInsights.emergencyFundStatus.currentAmount),
                    implementationDifficulty = "EASY",
                    timeline = "3-6 months"
                )
            )
        }
        
        // Top spending category recommendation
        spendingInsights.topSpendingCategories.firstOrNull()?.let { topCategory ->
            recommendations.add(
                AnalyticsRecommendation(
                    id = UUID.randomUUID().toString(),
                    category = "SPENDING",
                    title = "Review ${topCategory.categoryName} Spending",
                    description = "${topCategory.categoryName} is your largest spending category at ${MapperUtils.formatCurrency(topCategory.amount)}",
                    action = "Analyze transactions in this category for reduction opportunities",
                    priority = "MEDIUM",
                    estimatedImpact = topCategory.amount.multiply(BigDecimal("0.1")),
                    implementationDifficulty = "EASY",
                    timeline = "1 month"
                )
            )
        }
        
        // Budget alignment recommendation
        if (budgets.isNotEmpty()) {
            val overBudgetCategories = budgets.filter { budget ->
                spendingInsights.topSpendingCategories.any { 
                    it.categoryId == budget.category.id.toString() && 
                    it.amount > budget.amount 
                }
            }
            
            if (overBudgetCategories.isNotEmpty()) {
                recommendations.add(
                    AnalyticsRecommendation(
                        id = UUID.randomUUID().toString(),
                        category = "BUDGET",
                        title = "Adjust Budgets",
                        description = "${overBudgetCategories.size} category budgets are being exceeded",
                        action = "Review and adjust budgets based on actual spending patterns",
                        priority = "MEDIUM",
                        estimatedImpact = overBudgetCategories.sumOf { budget ->
                            spendingInsights.topSpendingCategories
                                .find { it.categoryId == budget.category.id.toString() }
                                ?.amount?.subtract(budget.amount) ?: BigDecimal.ZERO
                        },
                        implementationDifficulty = "EASY",
                        timeline = "Immediate"
                    )
                )
            }
        }
        
        return recommendations.take(5) // Limit to top 5 recommendations
    }

    private fun calculateVolatility(values: List<Double>): Double {
        if (values.size < 2) return 0.0
        
        val mean = values.average()
        val variance = values.sumOf { Math.pow(it - mean, 2.0) } / (values.size - 1)
        return Math.sqrt(variance) / mean.absoluteValue // Coefficient of variation
    }

    private fun calculateTrendDirection(values: List<BigDecimal>): String {
        if (values.size < 3) return "STABLE"
        
        val firstThird = values.take(values.size / 3).sumOf { it.toDouble() } / (values.size / 3)
        val lastThird = values.takeLast(values.size / 3).sumOf { it.toDouble() } / (values.size / 3)
        
        val change = ((lastThird - firstThird) / firstThird.absoluteValue) * 100
        
        return when {
            change > 10 -> "UP"
            change < -10 -> "DOWN"
            else -> "STABLE"
        }
    }

    private fun calculateMonthlyComparisons(summaries: List<MonthSummary>): MonthlyComparisons {
        val monthOverMonth = mutableListOf<MonthComparison>()
        val yearOverYear = mutableListOf<YearComparison>()
        val seasonalComparisons = mutableListOf<SeasonalComparison>()
        
        // Month-over-month comparisons
        for (i in 1 until summaries.size) {
            val current = summaries[i - 1]
            val previous = summaries[i]
            
            monthOverMonth.add(
                MonthComparison(
                    month = current.month,
                    previousMonth = previous.month,
                    incomeChange = calculatePercentageChange(current.income, previous.income),
                    expenseChange = calculatePercentageChange(current.expense, previous.expense),
                    savingsChange = calculatePercentageChange(current.savings, previous.savings)
                )
            )
        }
        
        // Year-over-year comparisons (simplified)
        val groupedByYear = summaries.groupBy { it.month.year }
        groupedByYear.forEach { (year, yearSummaries) ->
            val previousYear = year - 1
            val previousYearSummaries = groupedByYear[previousYear]
            
            previousYearSummaries?.let {
                val currentYearAvg = yearSummaries.let { 
                    Triple(
                        it.sumOf { s -> s.income } / it.size,
                        it.sumOf { s -> s.expense } / it.size,
                        it.sumOf { s -> s.savings } / it.size
                    )
                }
                
                val previousYearAvg = it.let { 
                    Triple(
                        it.sumOf { s -> s.income } / it.size,
                        it.sumOf { s -> s.expense } / it.size,
                        it.sumOf { s -> s.savings } / it.size
                    )
                }
                
                yearOverYear.add(
                    YearComparison(
                        year = year,
                        previousYear = previousYear,
                        incomeChange = calculatePercentageChange(currentYearAvg.first, previousYearAvg.first),
                        expenseChange = calculatePercentageChange(currentYearAvg.second, previousYearAvg.second),
                        savingsChange = calculatePercentageChange(currentYearAvg.third, previousYearAvg.third)
                    )
                )
            }
        }
        
        return MonthlyComparisons(
            monthOverMonth = monthOverMonth,
            yearOverYear = yearOverYear,
            seasonalComparisons = seasonalComparisons
        )
    }

    private fun calculatePercentageChange(current: BigDecimal, previous: BigDecimal): Double {
        return if (previous.compareTo(BigDecimal.ZERO) != 0) {
            current.subtract(previous)
                .divide(previous, 4, java.math.RoundingMode.HALF_UP)
                .toDouble() * 100
        } else 0.0
    }

    private fun calculateStandardDeviation(values: List<Double>, mean: Double): Double {
        if (values.size < 2) return 0.0
        val variance = values.sumOf { Math.pow(it - mean, 2.0) } / (values.size - 1)
        return Math.sqrt(variance)
    }
}