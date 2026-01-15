// src/main/kotlin/com/finance/tracker/application/mapper/TransactionMapper.kt
package com.finance.tracker.application.mapper

import com.finance.tracker.api.dto.request.transaction.AddTransactionRequest
import com.finance.tracker.api.dto.request.transaction.UpdateTransactionRequest
import com.finance.tracker.api.dto.response.transaction.*
import com.finance.tracker.domain.entities.Transaction
import com.finance.tracker.domain.entities.Category
import com.finance.tracker.domain.entities.User
import org.springframework.data.domain.Page
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@Component
class TransactionMapper : BaseMapper<AddTransactionRequest, Transaction> {

    override fun toEntity(dto: AddTransactionRequest): Transaction {
        return Transaction(
            amount = dto.amount,
            description = dto.description,
            transactionDate = dto.transactionDate,
            type = dto.type,
            paymentMethod = dto.paymentMethod,
            location = dto.location,
            isRecurring = dto.isRecurring,
            recurringFrequency = dto.recurringFrequency,
            tags = dto.tags,
            status = dto.status,
            notes = dto.notes,
            attachments = dto.attachments,
            currency = dto.currency,
            category = Category(id = dto.categoryId), // Will be populated by service
            user = User() // Will be populated by service
        )
    }

    override fun toDto(entity: Transaction): AddTransactionRequest {
        return AddTransactionRequest(
            amount = entity.amount,
            description = entity.description ?: "",
            transactionDate = entity.transactionDate,
            type = entity.type,
            categoryId = entity.category.id!!,
            paymentMethod = entity.paymentMethod,
            location = entity.location,
            isRecurring = entity.isRecurring,
            recurringFrequency = entity.recurringFrequency,
            tags = entity.tags ?: emptyList(),
            status = entity.status ?: "COMPLETED",
            notes = entity.notes,
            attachments = entity.attachments ?: emptyList(),
            currency = entity.currency ?: "USD"
        )
    }

    fun toResponse(entity: Transaction): TransactionResponse {
        return TransactionResponse(
            id = entity.id!!,
            amount = entity.amount,
            description = entity.description ?: "",
            transactionDate = entity.transactionDate,
            type = entity.type,
            category = CategoryMapper().toResponse(entity.category),
            paymentMethod = entity.paymentMethod,
            location = entity.location,
            isRecurring = entity.isRecurring,
            recurringFrequency = entity.recurringFrequency,
            tags = entity.tags ?: emptyList(),
            status = entity.status ?: "COMPLETED",
            notes = entity.notes,
            attachments = entity.attachments ?: emptyList(),
            currency = entity.currency ?: "USD",
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt,
            splitFrom = entity.splitFrom,
            splitTransactions = entity.splitTransactions ?: emptyList()
        )
    }

    fun toUpdateEntity(
        entity: Transaction,
        request: UpdateTransactionRequest,
        category: Category? = null
    ): Transaction {
        return entity.copy(
            amount = request.amount ?: entity.amount,
            description = request.description ?: entity.description,
            transactionDate = request.transactionDate ?: entity.transactionDate,
            type = request.type ?: entity.type,
            category = category ?: entity.category,
            paymentMethod = request.paymentMethod ?: entity.paymentMethod,
            location = request.location ?: entity.location,
            isRecurring = request.isRecurring ?: entity.isRecurring,
            recurringFrequency = request.recurringFrequency ?: entity.recurringFrequency,
            tags = request.tags ?: entity.tags,
            status = request.status ?: entity.status,
            notes = request.notes ?: entity.notes,
            attachments = request.attachments ?: entity.attachments
        )
    }

    fun toSummaryResponse(
        transactions: List<Transaction>,
        startDate: LocalDate,
        endDate: LocalDate
    ): TransactionSummaryResponse {
        val incomeTransactions = transactions.filter { it.type == "INCOME" }
        val expenseTransactions = transactions.filter { it.type == "EXPENSE" }
        
        val totalIncome = incomeTransactions.sumOf { it.amount }
        val totalExpense = expenseTransactions.sumOf { it.amount }
        val netAmount = totalIncome.subtract(totalExpense)
        val savingsRate = MapperUtils.calculateSavingsRate(totalIncome, totalExpense)
        
        val allAmounts = transactions.map { it.amount }
        val largestTransaction = allAmounts.maxOrNull() ?: BigDecimal.ZERO
        val smallestTransaction = allAmounts.minOrNull() ?: BigDecimal.ZERO
        
        val daysInPeriod = startDate.until(endDate).days + 1
        val averageDailySpending = totalExpense.divide(BigDecimal(daysInPeriod), 2, java.math.RoundingMode.HALF_UP)
        
        // Group by category for breakdown
        val categoryGroups = transactions.groupBy { it.category.id }
        val categoryBreakdown = categoryGroups.map { (categoryId, categoryTransactions) ->
            val category = categoryTransactions.first().category
            val amount = categoryTransactions.sumOf { it.amount }
            val percentage = MapperUtils.calculatePercentage(amount, if (category.type == "INCOME") totalIncome else totalExpense)
            
            CategorySummary(
                categoryId = categoryId.toString(),
                categoryName = category.name,
                amount = amount,
                percentage = percentage,
                type = category.type,
                transactionCount = categoryTransactions.size
            )
        }.sortedByDescending { it.amount }
        
        // Get top spending categories
        val topSpendingCategories = expenseTransactions
            .groupBy { it.category }
            .map { (category, categoryTransactions) ->
                val amount = categoryTransactions.sumOf { it.amount }
                CategorySpending(
                    categoryId = category.id.toString(),
                    categoryName = category.name,
                    amount = amount,
                    averageMonthly = amount, // Would need historical data for accurate average
                    trend = 0.0 // Would need trend calculation
                )
            }
            .sortedByDescending { it.amount }
            .take(5)
        
        return TransactionSummaryResponse(
            periodStart = startDate,
            periodEnd = endDate,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            netAmount = netAmount,
            savingsRate = savingsRate,
            averageDailySpending = averageDailySpending,
            largestTransaction = largestTransaction,
            smallestTransaction = smallestTransaction,
            transactionCount = transactions.size,
            categoryBreakdown = categoryBreakdown,
            topSpendingCategories = topSpendingCategories
        )
    }

    fun toListResponse(page: Page<Transaction>): TransactionListResponse {
        val summary = TransactionSummary(
            totalIncome = page.content
                .filter { it.type == "INCOME" }
                .sumOf { it.amount.toDouble() },
            totalExpense = page.content
                .filter { it.type == "EXPENSE" }
                .sumOf { it.amount.toDouble() },
            netAmount = page.content
                .sumOf { if (it.type == "INCOME") it.amount.toDouble() else -it.amount.toDouble() },
            averageTransaction = page.content
                .map { it.amount.toDouble() }
                .average()
        )
        
        return TransactionListResponse(
            transactions = page.content.map { toResponse(it) },
            totalItems = page.totalElements,
            totalPages = page.totalPages,
            currentPage = page.number,
            pageSize = page.size,
            hasNext = page.hasNext(),
            hasPrevious = page.hasPrevious(),
            summary = summary
        )
    }

    fun toCategoryBreakdownResponse(
        transactions: List<Transaction>,
        startDate: LocalDate,
        endDate: LocalDate
    ): CategoryBreakdownResponse {
        val categoryGroups = transactions.groupBy { it.category }
        val totalAmount = transactions.sumOf { it.amount }
        
        val categories = categoryGroups.map { (category, categoryTransactions) ->
            val amount = categoryTransactions.sumOf { it.amount }
            val percentage = MapperUtils.calculatePercentage(amount, totalAmount)
            val averageTransaction = amount.divide(
                BigDecimal(categoryTransactions.size), 
                2, 
                java.math.RoundingMode.HALF_UP
            )
            
            CategoryBreakdown(
                categoryId = category.id.toString(),
                categoryName = category.name,
                type = category.type,
                amount = amount,
                percentage = percentage,
                transactionCount = categoryTransactions.size,
                averageTransaction = averageTransaction,
                icon = category.icon,
                color = category.color
            )
        }.sortedByDescending { it.amount }
        
        val averagePerCategory = if (categories.isNotEmpty()) {
            totalAmount.divide(BigDecimal(categories.size), 2, java.math.RoundingMode.HALF_UP)
        } else BigDecimal.ZERO
        
        return CategoryBreakdownResponse(
            periodStart = startDate,
            periodEnd = endDate,
            categories = categories,
            totalAmount = totalAmount,
            averagePerCategory = averagePerCategory,
            categoryCount = categories.size
        )
    }

    fun toStatsResponse(
        transactions: List<Transaction>,
        startDate: LocalDate,
        endDate: LocalDate
    ): TransactionStatsResponse {
        val incomeTransactions = transactions.filter { it.type == "INCOME" }
        val expenseTransactions = transactions.filter { it.type == "EXPENSE" }
        
        // Total stats
        val totalStats = TotalStats(
            totalTransactions = transactions.size,
            totalIncome = incomeTransactions.sumOf { it.amount },
            totalExpense = expenseTransactions.sumOf { it.amount },
            netAmount = incomeTransactions.sumOf { it.amount }.subtract(expenseTransactions.sumOf { it.amount }),
            averageTransaction = if (transactions.isNotEmpty()) {
                transactions.sumOf { it.amount }.divide(BigDecimal(transactions.size), 2, java.math.RoundingMode.HALF_UP)
            } else BigDecimal.ZERO,
            medianTransaction = calculateMedian(transactions.map { it.amount })
        )
        
        // Daily stats
        val transactionsByDay = transactions.groupBy { it.transactionDate.dayOfWeek }
        val dailyStats = DailyStats(
            averageDailyTransactions = transactions.size.toDouble() / startDate.until(endDate).days,
            busiestDay = transactionsByDay.maxByOrNull { it.value.size }?.let { (day, dayTransactions) ->
                DayStats(
                    day = day.toString(),
                    transactionCount = dayTransactions.size,
                    amount = dayTransactions.sumOf { it.amount }
                )
            } ?: DayStats("N/A", 0, BigDecimal.ZERO),
            slowestDay = transactionsByDay.minByOrNull { it.value.size }?.let { (day, dayTransactions) ->
                DayStats(
                    day = day.toString(),
                    transactionCount = dayTransactions.size,
                    amount = dayTransactions.sumOf { it.amount }
                )
            } ?: DayStats("N/A", 0, BigDecimal.ZERO),
            dailyAverageSpending = expenseTransactions.sumOf { it.amount }
                .divide(BigDecimal(startDate.until(endDate).days), 2, java.math.RoundingMode.HALF_UP)
        )
        
        // Category stats
        val expenseByCategory = expenseTransactions.groupBy { it.category }
        val incomeByCategory = incomeTransactions.groupBy { it.category }
        
        val categoryStats = CategoryStats(
            topSpendingCategory = expenseByCategory.maxByOrNull { it.value.sumOf { t -> t.amount } }?.let { (category, categoryTransactions) ->
                CategoryStat(
                    categoryId = category.id.toString(),
                    categoryName = category.name,
                    amount = categoryTransactions.sumOf { it.amount },
                    percentage = MapperUtils.calculatePercentage(
                        categoryTransactions.sumOf { it.amount },
                        expenseTransactions.sumOf { it.amount }
                    )
                )
            } ?: CategoryStat("", "", BigDecimal.ZERO, 0.0),
            topIncomeCategory = incomeByCategory.maxByOrNull { it.value.sumOf { t -> t.amount } }?.let { (category, categoryTransactions) ->
                CategoryStat(
                    categoryId = category.id.toString(),
                    categoryName = category.name,
                    amount = categoryTransactions.sumOf { it.amount },
                    percentage = MapperUtils.calculatePercentage(
                        categoryTransactions.sumOf { it.amount },
                        incomeTransactions.sumOf { it.amount }
                    )
                )
            } ?: CategoryStat("", "", BigDecimal.ZERO, 0.0),
            categoryCount = (expenseByCategory.keys + incomeByCategory.keys).size,
            uncategorizedCount = transactions.count { it.category.name == "Uncategorized" }
        )
        
        // Payment method stats
        val paymentMethods = transactions.groupBy { it.paymentMethod ?: "Unknown" }
        val paymentMethodStats = PaymentMethodStats(
            methods = paymentMethods.map { (method, methodTransactions) ->
                MethodStat(
                    method = method,
                    count = methodTransactions.size,
                    amount = methodTransactions.sumOf { it.amount },
                    percentage = MapperUtils.calculatePercentage(
                        methodTransactions.sumOf { it.amount },
                        transactions.sumOf { it.amount }
                    )
                )
            },
            mostUsedMethod = paymentMethods.maxByOrNull { it.value.size }?.key ?: "Unknown",
            methodCount = paymentMethods.size
        )
        
        // Location stats
        val locations = transactions.groupBy { it.location ?: "Unknown" }
        val locationStats = LocationStats(
            locations = locations.map { (location, locationTransactions) ->
                LocationStat(
                    location = location,
                    count = locationTransactions.size,
                    amount = locationTransactions.sumOf { it.amount }
                )
            }.sortedByDescending { it.count },
            mostFrequentLocation = locations.maxByOrNull { it.value.size }?.key ?: "Unknown",
            locationCount = locations.size
        )
        
        // Time stats
        val timeStats = TimeStats(
            morningTransactions = transactions.count { it.transactionDate.atStartOfDay().hour in 6..11 },
            afternoonTransactions = transactions.count { it.transactionDate.atStartOfDay().hour in 12..17 },
            eveningTransactions = transactions.count { it.transactionDate.atStartOfDay().hour in 18..23 },
            nightTransactions = transactions.count { it.transactionDate.atStartOfDay().hour in 0..5 },
            peakHour = transactions.groupBy { it.transactionDate.atStartOfDay().hour }
                .maxByOrNull { it.value.size }?.key ?: 0,
            averageTransactionTime = "N/A" // Would need time data
        )
        
        return TransactionStatsResponse(
            periodStart = startDate,
            periodEnd = endDate,
            totalStats = totalStats,
            dailyStats = dailyStats,
            categoryStats = categoryStats,
            paymentMethodStats = paymentMethodStats,
            locationStats = locationStats,
            timeStats = timeStats
        )
    }

    private fun calculateMedian(amounts: List<BigDecimal>): BigDecimal {
        if (amounts.isEmpty()) return BigDecimal.ZERO
        
        val sorted = amounts.sorted()
        val middle = sorted.size / 2
        
        return if (sorted.size % 2 == 0) {
            sorted[middle - 1].add(sorted[middle]).divide(BigDecimal(2), 2, java.math.RoundingMode.HALF_UP)
        } else {
            sorted[middle]
        }
    }
}