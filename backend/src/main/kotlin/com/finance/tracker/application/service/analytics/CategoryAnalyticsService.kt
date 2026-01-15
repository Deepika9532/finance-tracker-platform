package com.finance.tracker.application.service.analytics

import com.finance.tracker.api.dto.response.analytics.CategoryAnalyticsResponse
import com.finance.tracker.api.dto.response.analytics.CategoryTrendResponse
import com.finance.tracker.api.dto.response.analytics.CategoryComparisonResponse
import com.finance.tracker.domain.repositories.TransactionRepository
import com.finance.tracker.domain.repositories.CategoryRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth

@Service
class CategoryAnalyticsService(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository
) {
    
    @Transactional(readOnly = true)
    fun getCategoryAnalytics(
        userId: Long,
        categoryId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ): CategoryAnalyticsResponse {
        val category = categoryRepository.findByIdAndUserId(categoryId, userId)
            ?: throw IllegalArgumentException("Category not found or doesn't belong to user")
        
        val transactions = transactionRepository.findByUserIdAndCategoryIdAndDateBetween(
            userId, categoryId, startDate, endDate, null
        ).content
        
        val totalAmount = transactions.sumOf { it.amount }
        val transactionCount = transactions.size
        
        val averageAmount = if (transactionCount > 0) {
            totalAmount / transactionCount.toBigDecimal()
        } else {
            BigDecimal.ZERO
        }
        
        // Calculate monthly average
        val monthsBetween = java.time.Period.between(
            startDate.withDayOfMonth(1),
            endDate.withDayOfMonth(1)
        ).toTotalMonths() + 1
        
        val monthlyAverage = if (monthsBetween > 0) {
            totalAmount / monthsBetween.toBigDecimal()
        } else {
            BigDecimal.ZERO
        }
        
        // Get all transactions for percentage calculation
        val allTransactions = transactionRepository.findByUserIdAndDateBetween(
            userId, startDate, endDate, null
        ).content.filter { it.type == category.type }
        
        val totalForType = allTransactions.sumOf { it.amount }
        
        val percentageOfTotal = if (totalForType > BigDecimal.ZERO) {
            (totalAmount / totalForType * BigDecimal(100)).setScale(2, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO
        }
        
        // Find highest and lowest transaction
        val highestTransaction = transactions.maxByOrNull { it.amount }
        val lowestTransaction = transactions.minByOrNull { it.amount }
        
        return CategoryAnalyticsResponse(
            categoryId = categoryId,
            categoryName = category.name,
            categoryType = category.type,
            startDate = startDate,
            endDate = endDate,
            totalAmount = totalAmount,
            transactionCount = transactionCount,
            averageAmount = averageAmount,
            monthlyAverage = monthlyAverage,
            percentageOfTotal = percentageOfTotal,
            highestAmount = highestTransaction?.amount ?: BigDecimal.ZERO,
            lowestAmount = lowestTransaction?.amount ?: BigDecimal.ZERO
        )
    }
    
    @Transactional(readOnly = true)
    fun getCategoryTrend(
        userId: Long,
        categoryId: Long,
        months: Int = 12
    ): List<CategoryTrendResponse> {
        val category = categoryRepository.findByIdAndUserId(categoryId, userId)
            ?: throw IllegalArgumentException("Category not found or doesn't belong to user")
        
        val trends = mutableListOf<CategoryTrendResponse>()
        val currentMonth = YearMonth.now()
        
        for (i in months - 1 downTo 0) {
            val month = currentMonth.minusMonths(i.toLong())
            val startDate = month.atDay(1)
            val endDate = month.atEndOfMonth()
            
            val transactions = transactionRepository.findByUserIdAndCategoryIdAndDateBetween(
                userId, categoryId, startDate, endDate, null
            ).content
            
            val amount = transactions.sumOf { it.amount }
            
            trends.add(
                CategoryTrendResponse(
                    month = month,
                    categoryName = category.name,
                    amount = amount,
                    transactionCount = transactions.size
                )
            )
        }
        
        return trends
    }
    
    @Transactional(readOnly = true)
    fun compareCategoriesForPeriod(
        userId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ): List<CategoryComparisonResponse> {
        val transactions = transactionRepository.findByUserIdAndDateBetween(
            userId, startDate, endDate, null
        ).content
        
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
            val monthsBetween = java.time.Period.between(
                startDate.withDayOfMonth(1),
                endDate.withDayOfMonth(1)
            ).toTotalMonths() + 1
            
            CategoryComparisonResponse(
                categoryId = categoryId,
                categoryName = category?.name ?: "Uncategorized",
                categoryType = category?.type ?: "EXPENSE",
                totalAmount = categoryTotal,
                transactionCount = amounts.size,
                averageAmount = if (amounts.isNotEmpty()) {
                    categoryTotal / amounts.size.toBigDecimal()
                } else {
                    BigDecimal.ZERO
                },
                monthlyAverage = if (monthsBetween > 0) {
                    categoryTotal / monthsBetween.toBigDecimal()
                } else {
                    BigDecimal.ZERO
                },
                percentageOfTotal = if (total > BigDecimal.ZERO) {
                    (categoryTotal / total * BigDecimal(100)).setScale(2, RoundingMode.HALF_UP)
                } else {
                    BigDecimal.ZERO
                }
            )
        }.sortedByDescending { it.totalAmount }
    }
    
    @Transactional(readOnly = true)
    fun getCategoryMonthOverMonthGrowth(
        userId: Long,
        categoryId: Long,
        months: Int = 6
    ): List<BigDecimal> {
        val trends = getCategoryTrend(userId, categoryId, months)
        val growthRates = mutableListOf<BigDecimal>()
        
        for (i in 1 until trends.size) {
            val previousAmount = trends[i - 1].amount
            val currentAmount = trends[i].amount
            
            val growthRate = if (previousAmount > BigDecimal.ZERO) {
                ((currentAmount - previousAmount) / previousAmount * BigDecimal(100))
                    .setScale(2, RoundingMode.HALF_UP)
            } else {
                BigDecimal.ZERO
            }
            
            growthRates.add(growthRate)
        }
        
        return growthRates
    }
    
    @Transactional(readOnly = true)
    fun getTopSpendingDaysForCategory(
        userId: Long,
        categoryId: Long,
        startDate: LocalDate,
        endDate: LocalDate,
        limit: Int = 10
    ): List<Pair<LocalDate, BigDecimal>> {
        val transactions = transactionRepository.findByUserIdAndCategoryIdAndDateBetween(
            userId, categoryId, startDate, endDate, null
        ).content
        
        val dailyTotals = transactions.groupBy { it.date }
            .map { (date, trans) -> date to trans.sumOf { it.amount } }
            .sortedByDescending { it.second }
            .take(limit)
        
        return dailyTotals
    }
}