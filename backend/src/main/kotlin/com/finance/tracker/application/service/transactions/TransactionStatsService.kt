package com.finance.tracker.application.service.transactions

import com.finance.tracker.api.dto.response.transaction.*
import com.finance.tracker.domain.repositories.TransactionRepository
import com.finance.tracker.domain.repositories.CategoryRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

@Service
class TransactionStatsService(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository
) {
    
    @Transactional(readOnly = true)
    fun getMonthlyStats(userId: Long, yearMonth: YearMonth): MonthlyStatsResponse {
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
        
        return MonthlyStatsResponse(
            month = yearMonth,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            netSavings = netSavings,
            transactionCount = transactions.size
        )
    }
    
    @Transactional(readOnly = true)
    fun getCategoryStats(
        userId: Long,
        startDate: LocalDate?,
        endDate: LocalDate?
    ): List<CategoryStatsResponse> {
        val transactions = transactionRepository.findByUserIdAndDateBetween(
            userId, startDate, endDate, null
        ).content
        
        val categoryMap = mutableMapOf<Long?, MutableList<BigDecimal>>()
        
        transactions.forEach { transaction ->
            categoryMap.getOrPut(transaction.categoryId) { mutableListOf() }
                .add(transaction.amount)
        }
        
        return categoryMap.map { (categoryId, amounts) ->
            val category = categoryId?.let { 
                categoryRepository.findById(it).orElse(null)
            }
            
            CategoryStatsResponse(
                categoryId = categoryId,
                categoryName = category?.name ?: "Uncategorized",
                totalAmount = amounts.sum(),
                transactionCount = amounts.size,
                percentage = calculatePercentage(amounts.sum(), transactions.sumOf { it.amount })
            )
        }.sortedByDescending { it.totalAmount }
    }
    
    @Transactional(readOnly = true)
    fun getSpendingTrends(
        userId: Long,
        months: Int = 6
    ): List<TrendDataResponse> {
        val trends = mutableListOf<TrendDataResponse>()
        val currentMonth = YearMonth.now()
        
        for (i in months - 1 downTo 0) {
            val month = currentMonth.minusMonths(i.toLong())
            val stats = getMonthlyStats(userId, month)
            
            trends.add(
                TrendDataResponse(
                    period = month.toString(),
                    income = stats.totalIncome,
                    expense = stats.totalExpense,
                    savings = stats.netSavings
                )
            )
        }
        
        return trends
    }
    
    @Transactional(readOnly = true)
    fun getTopExpenseCategories(
        userId: Long,
        startDate: LocalDate?,
        endDate: LocalDate?,
        limit: Int = 5
    ): List<CategoryStatsResponse> {
        val transactions = transactionRepository.findByUserIdAndDateBetween(
            userId, startDate, endDate, null
        ).content.filter { it.type == "EXPENSE" }
        
        val categoryMap = mutableMapOf<Long?, MutableList<BigDecimal>>()
        
        transactions.forEach { transaction ->
            categoryMap.getOrPut(transaction.categoryId) { mutableListOf() }
                .add(transaction.amount)
        }
        
        return categoryMap.map { (categoryId, amounts) ->
            val category = categoryId?.let { 
                categoryRepository.findById(it).orElse(null)
            }
            
            CategoryStatsResponse(
                categoryId = categoryId,
                categoryName = category?.name ?: "Uncategorized",
                totalAmount = amounts.sum(),
                transactionCount = amounts.size,
                percentage = calculatePercentage(amounts.sum(), transactions.sumOf { it.amount })
            )
        }.sortedByDescending { it.totalAmount }
            .take(limit)
    }
    
    @Transactional(readOnly = true)
    fun getIncomeVsExpenseStats(
        userId: Long,
        startDate: LocalDate?,
        endDate: LocalDate?
    ): IncomeExpenseStatsResponse {
        val transactions = transactionRepository.findByUserIdAndDateBetween(
            userId, startDate, endDate, null
        ).content
        
        val income = transactions.filter { it.type == "INCOME" }
        val expense = transactions.filter { it.type == "EXPENSE" }
        
        return IncomeExpenseStatsResponse(
            totalIncome = income.sumOf { it.amount },
            incomeCount = income.size,
            averageIncome = if (income.isNotEmpty()) income.sumOf { it.amount } / income.size.toBigDecimal() else BigDecimal.ZERO,
            totalExpense = expense.sumOf { it.amount },
            expenseCount = expense.size,
            averageExpense = if (expense.isNotEmpty()) expense.sumOf { it.amount } / expense.size.toBigDecimal() else BigDecimal.ZERO,
            netBalance = income.sumOf { it.amount } - expense.sumOf { it.amount }
        )
    }
    
    private fun calculatePercentage(amount: BigDecimal, total: BigDecimal): BigDecimal {
        return if (total > BigDecimal.ZERO) {
            (amount / total * BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP)
        } else {
            BigDecimal.ZERO
        }
    }
}