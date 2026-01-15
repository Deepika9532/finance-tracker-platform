// src/main/kotlin/com/finance/tracker/application/mapper/CategoryMapper.kt
package com.finance.tracker.application.mapper

import com.finance.tracker.api.dto.request.category.CreateCategoryRequest
import com.finance.tracker.api.dto.request.category.UpdateCategoryRequest
import com.finance.tracker.api.dto.response.category.CategoryResponse
import com.finance.tracker.api.dto.response.analytics.CategorySummaryResponse
import com.finance.tracker.api.dto.response.analytics.*
import com.finance.tracker.domain.entities.Category
import com.finance.tracker.domain.entities.Transaction
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.time.LocalDate

@Component
class CategoryMapper : BaseMapper<CreateCategoryRequest, Category> {

    override fun toEntity(dto: CreateCategoryRequest): Category {
        return Category(
            name = dto.name,
            description = dto.description,
            type = dto.type,
            icon = dto.icon,
            color = dto.color,
            isDefault = dto.isDefault,
            parentCategory = dto.parentCategory,
            systemCategory = dto.systemCategory
        )
    }

    override fun toDto(entity: Category): CreateCategoryRequest {
        return CreateCategoryRequest(
            name = entity.name,
            description = entity.description,
            type = entity.type,
            icon = entity.icon,
            color = entity.color,
            isDefault = entity.isDefault,
            parentCategory = entity.parentCategory,
            systemCategory = entity.systemCategory ?: false
        )
    }

    fun toResponse(entity: Category): CategoryResponse {
        return CategoryResponse(
            id = entity.id!!,
            name = entity.name,
            description = entity.description,
            type = entity.type,
            icon = entity.icon,
            color = entity.color,
            isDefault = entity.isDefault,
            parentCategory = entity.parentCategory,
            systemCategory = entity.systemCategory ?: false,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    fun toUpdateEntity(entity: Category, request: UpdateCategoryRequest): Category {
        return entity.copy(
            name = request.name ?: entity.name,
            description = request.description ?: entity.description,
            type = request.type ?: entity.type,
            icon = request.icon ?: entity.icon,
            color = request.color ?: entity.color
        )
    }

    fun toSummaryResponse(
        category: Category,
        transactions: List<Transaction>,
        startDate: LocalDate,
        endDate: LocalDate,
        peerAverage: BigDecimal? = null
    ): CategorySummaryResponse {
        // Summary calculations
        val totalAmount = transactions.sumOf { it.amount }
        val transactionCount = transactions.size
        val averageTransaction = if (transactionCount > 0) {
            totalAmount.divide(BigDecimal(transactionCount), 2, java.math.RoundingMode.HALF_UP)
        } else BigDecimal.ZERO
        
        val amounts = transactions.map { it.amount }.sorted()
        val medianTransaction = if (amounts.isNotEmpty()) {
            val middle = amounts.size / 2
            if (amounts.size % 2 == 0) {
                amounts[middle - 1].add(amounts[middle]).divide(BigDecimal(2), 2, java.math.RoundingMode.HALF_UP)
            } else {
                amounts[middle]
            }
        } else BigDecimal.ZERO
        
        val largestTransaction = transactions.maxByOrNull { it.amount }
        val smallestTransaction = transactions.minByOrNull { it.amount }
        
        val periodDays = startDate.until(endDate).days + 1
        val dailyAverage = totalAmount.divide(BigDecimal(periodDays), 2, java.math.RoundingMode.HALF_UP)
        
        // Calculate frequency (days between transactions)
        val transactionDates = transactions.map { it.transactionDate }.sorted()
        val averageDaysBetween = if (transactionDates.size > 1) {
            val totalDays = transactionDates.first().until(transactionDates.last()).days
            totalDays.toDouble() / (transactionDates.size - 1)
        } else 0.0
        
        val frequency = when {
            averageDaysBetween < 1 -> "DAILY"
            averageDaysBetween < 8 -> "WEEKLY"
            averageDaysBetween < 31 -> "MONTHLY"
            else -> "OCCASIONAL"
        }
        
        val summary = CategorySummary(
            totalAmount = totalAmount,
            transactionCount = transactionCount,
            averageTransaction = averageTransaction,
            medianTransaction = medianTransaction,
            largestTransaction = largestTransaction?.let {
                TransactionDetail(
                    date = it.transactionDate,
                    amount = it.amount,
                    description = it.description ?: ""
                )
            },
            smallestTransaction = smallestTransaction?.let {
                TransactionDetail(
                    date = it.transactionDate,
                    amount = it.amount,
                    description = it.description ?: ""
                )
            },
            frequency = frequency,
            dailyAverage = dailyAverage,
            percentageOfTotal = 0.0 // Would need total of all categories
        )
        
        // Trends calculation (simplified)
        val trend = Trend(
            direction = "STABLE",
            percentageChange = 0.0,
            strength = 0.0,
            isSignificant = false
        )
        
        val trends = CategoryTrends(
            amountTrend = trend,
            frequencyTrend = trend,
            averageTransactionTrend = trend,
            seasonalPatterns = emptyList(), // Would need historical analysis
            forecast = Forecast(
                nextMonth = totalAmount, // Simplified
                confidenceInterval = ConfidenceInterval(
                    lowerBound = totalAmount.multiply(BigDecimal("0.8")),
                    upperBound = totalAmount.multiply(BigDecimal("1.2"))
                ),
                accuracyScore = 0.7
            )
        )
        
        // Recent transactions
        val recentTransactions = transactions
            .sortedByDescending { it.transactionDate }
            .take(10)
            .map { transaction ->
                CategoryTransaction(
                    date = transaction.transactionDate,
                    amount = transaction.amount,
                    description = transaction.description ?: "",
                    paymentMethod = transaction.paymentMethod,
                    location = transaction.location
                )
            }
        
        // Identify recurring transactions
        val recurringTransactions = identifyRecurringTransactions(transactions)
        
        // Typical amounts
        val typicalAmounts = calculateTypicalAmounts(transactions)
        
        val categoryTransactions = CategoryTransactions(
            recentTransactions = recentTransactions,
            recurringTransactions = recurringTransactions,
            typicalAmounts = typicalAmounts
        )
        
        // Benchmarks
        val benchmarks = peerAverage?.let {
            val percentageDifference = if (it.compareTo(BigDecimal.ZERO) > 0) {
                totalAmount.subtract(it).divide(it, 4, java.math.RoundingMode.HALF_UP).toDouble() * 100
            } else 0.0
            
            CategoryBenchmarks(
                personalAverage = totalAmount,
                peerAverage = it,
                percentageDifference = percentageDifference,
                percentile = calculatePercentile(totalAmount, it), // Simplified
                recommendation = if (percentageDifference > 20) {
                    "Consider reducing spending in this category"
                } else null
            )
        }
        
        // Recommendations
        val recommendations = generateCategoryRecommendations(category, transactions)
        
        return CategorySummaryResponse(
            categoryId = category.id.toString(),
            categoryName = category.name,
            type = category.type,
            period = Period(startDate, endDate),
            summary = summary,
            trends = trends,
            transactions = categoryTransactions,
            benchmarks = benchmarks,
            recommendations = recommendations
        )
    }

    private fun identifyRecurringTransactions(transactions: List<Transaction>): List<RecurringTransaction> {
        // Group by description pattern and amount
        val patterns = mutableMapOf<String, MutableList<Transaction>>()
        
        transactions.forEach { transaction ->
            val key = "${transaction.description?.lowercase()}-${transaction.amount}"
            patterns.getOrPut(key) { mutableListOf() }.add(transaction)
        }
        
        return patterns.filter { it.value.size >= 3 }.map { (_, patternTransactions) ->
            val sortedDates = patternTransactions.map { it.transactionDate }.sorted()
            val firstTransaction = patternTransactions.first()
            
            // Calculate average days between transactions
            val dateDifferences = sortedDates.zipWithNext { a, b -> a.until(b).days }
            val averageDays = if (dateDifferences.isNotEmpty()) {
                dateDifferences.average()
            } else 0.0
            
            val pattern = when {
                averageDays >= 28 -> "MONTHLY"
                averageDays >= 14 -> "BI_WEEKLY"
                averageDays >= 7 -> "WEEKLY"
                else -> "IRREGULAR"
            }
            
            RecurringTransaction(
                pattern = pattern,
                averageAmount = patternTransactions.map { it.amount }.average().toBigDecimal(),
                lastDate = sortedDates.last(),
                nextExpectedDate = if (pattern != "IRREGULAR") {
                    sortedDates.last().plusDays(averageDays.toLong())
                } else null,
                confidence = 0.8 // Based on consistency
            )
        }
    }

    private fun calculateTypicalAmounts(transactions: List<Transaction>): List<TypicalAmount> {
        if (transactions.isEmpty()) return emptyList()
        
        val amounts = transactions.map { it.amount.toDouble() }
        val min = amounts.min()
        val max = amounts.max()
        val range = max - min
        
        // Create 5 ranges
        val ranges = mutableListOf<Pair<Double, Double>>()
        val step = range / 5
        
        for (i in 0..4) {
            val start = min + (step * i)
            val end = if (i == 4) max else start + step
            ranges.add(start to end)
        }
        
        return ranges.map { (start, end) ->
            val count = amounts.count { it in start..end }
            TypicalAmount(
                amountRange = "$${start.toInt()}-$${end.toInt()}",
                frequency = count,
                percentage = (count.toDouble() / amounts.size) * 100
            )
        }
    }

    private fun calculatePercentile(personalAmount: BigDecimal, peerAverage: BigDecimal): Double {
        return if (peerAverage.compareTo(BigDecimal.ZERO) > 0) {
            val ratio = personalAmount.divide(peerAverage, 4, java.math.RoundingMode.HALF_UP).toDouble()
            when {
                ratio < 0.5 -> 25.0
                ratio < 0.75 -> 50.0
                ratio < 1.0 -> 75.0
                else -> 90.0
            }
        } else 50.0
    }

    private fun generateCategoryRecommendations(
        category: Category,
        transactions: List<Transaction>
    ): List<CategoryRecommendation> {
        val recommendations = mutableListOf<CategoryRecommendation>()
        
        if (category.type == "EXPENSE") {
            val totalAmount = transactions.sumOf { it.amount }
            val transactionCount = transactions.size
            
            // Check for high frequency
            if (transactionCount > 10) {
                recommendations.add(
                    CategoryRecommendation(
                        type = "SPENDING_REDUCTION",
                        message = "High transaction frequency in this category",
                        action = "Consider consolidating purchases or setting a weekly limit",
                        priority = "MEDIUM",
                        estimatedImpact = totalAmount.multiply(BigDecimal("0.2"))
                    )
                )
            }
            
            // Check for large individual transactions
            val largeTransactions = transactions.filter { it.amount > BigDecimal("100") }
            if (largeTransactions.isNotEmpty()) {
                recommendations.add(
                    CategoryRecommendation(
                        type = "CATEGORY_REVIEW",
                        message = "Multiple large transactions detected",
                        action = "Review recent large purchases in this category",
                        priority = "HIGH",
                        estimatedImpact = largeTransactions.sumOf { it.amount }
                    )
                )
            }
        }
        
        return recommendations
    }
}