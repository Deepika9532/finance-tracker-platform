package com.finance.tracker.application.service.analytics

import com.finance.tracker.api.dto.response.analytics.MonthlySummaryResponse
import com.finance.tracker.api.dto.response.analytics.DailySummaryResponse
import com.finance.tracker.api.dto.response.analytics.MonthlyTrendResponse
import com.finance.tracker.domain.repositories.TransactionRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth

@Service
class MonthlySummaryService(
    private val transactionRepository: TransactionRepository
) {
    
    @Transactional(readOnly = true)
    fun getMonthlySummary(userId: Long, yearMonth: YearMonth): MonthlySummaryResponse {
        val startDate = yearMonth.atDay(1)
        val endDate = yearMonth.atEndOfMonth()
        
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
        
        // Calculate daily average
        val daysInMonth = yearMonth.lengthOfMonth()
        val averageDailyIncome = totalIncome / daysInMonth.toBigDecimal()
        val averageDailyExpense = totalExpense / daysInMonth.toBigDecimal()
        
        // Compare with previous month
        val previousMonth = yearMonth.minusMonths(1)
        val previousSummary = getMonthlySummary(userId, previousMonth)
        
        val incomeChange = if (previousSummary.totalIncome > BigDecimal.ZERO) {
            ((totalIncome - previousSummary.totalIncome) / previousSummary.totalIncome * BigDecimal(100))
                .setScale(2, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO
        }
        
        val expenseChange = if (previousSummary.totalExpense > BigDecimal.ZERO) {
            ((totalExpense - previousSummary.totalExpense) / previousSummary.totalExpense * BigDecimal(100))
                .setScale(2, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO
        }
        
        return MonthlySummaryResponse(
            month = yearMonth,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            netSavings = netSavings,
            savingsRate = savingsRate,
            transactionCount = transactions.size,
            incomeTransactionCount = transactions.count { it.type == "INCOME" },
            expenseTransactionCount = transactions.count { it.type == "EXPENSE" },
            averageDailyIncome = averageDailyIncome,
            averageDailyExpense = averageDailyExpense,
            incomeChange = incomeChange,
            expenseChange = expenseChange
        )
    }
    
    @Transactional(readOnly = true)
    fun getMonthlyTrend(userId: Long, months: Int = 12): List<MonthlyTrendResponse> {
        val trends = mutableListOf<MonthlyTrendResponse>()
        val currentMonth = YearMonth.now()
        
        for (i in months - 1 downTo 0) {
            val month = currentMonth.minusMonths(i.toLong())
            val summary = getMonthlySummary(userId, month)
            
            trends.add(
                MonthlyTrendResponse(
                    month = month,
                    income = summary.totalIncome,
                    expense = summary.totalExpense,
                    savings = summary.netSavings,
                    savingsRate = summary.savingsRate
                )
            )
        }
        
        return trends
    }
    
    @Transactional(readOnly = true)
    fun getDailySummary(userId: Long, date: LocalDate): DailySummaryResponse {
        val transactions = transactionRepository.findByUserIdAndDate(userId, date)
        
        val totalIncome = transactions
            .filter { it.type == "INCOME" }
            .sumOf { it.amount }
        
        val totalExpense = transactions
            .filter { it.type == "EXPENSE" }
            .sumOf { it.amount }
        
        val netAmount = totalIncome - totalExpense
        
        return DailySummaryResponse(
            date = date,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            netAmount = netAmount,
            transactionCount = transactions.size,
            incomeTransactionCount = transactions.count { it.type == "INCOME" },
            expenseTransactionCount = transactions.count { it.type == "EXPENSE" }
        )
    }
    
    @Transactional(readOnly = true)
    fun getDailySummariesForMonth(
        userId: Long,
        yearMonth: YearMonth
    ): List<DailySummaryResponse> {
        val startDate = yearMonth.atDay(1)
        val endDate = yearMonth.atEndOfMonth()
        
        val summaries = mutableListOf<DailySummaryResponse>()
        var currentDate = startDate
        
        while (!currentDate.isAfter(endDate)) {
            summaries.add(getDailySummary(userId, currentDate))
            currentDate = currentDate.plusDays(1)
        }
        
        return summaries
    }
    
    @Transactional(readOnly = true)
    fun getWeeklySummary(userId: Long, startDate: LocalDate): MonthlySummaryResponse {
        val endDate = startDate.plusDays(6)
        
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
        
        val averageDailyIncome = totalIncome / BigDecimal(7)
        val averageDailyExpense = totalExpense / BigDecimal(7)
        
        return MonthlySummaryResponse(
            month = YearMonth.from(startDate),
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            netSavings = netSavings,
            savingsRate = savingsRate,
            transactionCount = transactions.size,
            incomeTransactionCount = transactions.count { it.type == "INCOME" },
            expenseTransactionCount = transactions.count { it.type == "EXPENSE" },
            averageDailyIncome = averageDailyIncome,
            averageDailyExpense = averageDailyExpense,
            incomeChange = BigDecimal.ZERO,
            expenseChange = BigDecimal.ZERO
        )
    }
}