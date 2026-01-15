// src/main/kotlin/com/finance/tracker/application/mapper/BaseMapper.kt
package com.finance.tracker.application.mapper

import org.springframework.data.domain.Page
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

/**
 * Base interface for all mappers in the application
 */
interface BaseMapper<D, E> {
    fun toEntity(dto: D): E
    fun toDto(entity: E): D
    fun toEntityList(dtoList: List<D>): List<E> = dtoList.map { toEntity(it) }
    fun toDtoList(entityList: List<E>): List<D> = entityList.map { toDto(it) }
}

/**
 * Utility methods for mappers
 */
object MapperUtils {

    fun formatCurrency(amount: BigDecimal, currency: String = "USD"): String {
        return when (currency) {
            "USD", "CAD", "AUD" -> "$${amount.setScale(2, java.math.RoundingMode.HALF_UP)}"
            "EUR" -> "€${amount.setScale(2, java.math.RoundingMode.HALF_UP)}"
            "GBP" -> "£${amount.setScale(2, java.math.RoundingMode.HALF_UP)}"
            "JPY" -> "¥${amount.setScale(0, java.math.RoundingMode.HALF_UP)}"
            else -> "${amount.setScale(2, java.math.RoundingMode.HALF_UP)} $currency"
        }
    }

    fun calculatePercentage(value: BigDecimal, total: BigDecimal): Double {
        return if (total.compareTo(BigDecimal.ZERO) == 0) {
            0.0
        } else {
            value.divide(total, 4, java.math.RoundingMode.HALF_UP).toDouble() * 100
        }
    }

    fun formatDate(date: LocalDate): String {
        return date.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))
    }

    fun formatDateTime(dateTime: LocalDateTime): String {
        return dateTime.format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm"))
    }

    fun generateTrendIndicator(current: BigDecimal, previous: BigDecimal): Pair<String, String> {
        val difference = current.subtract(previous)
        val percentage = if (previous.compareTo(BigDecimal.ZERO) == 0) {
            0.0
        } else {
            difference.divide(previous, 4, java.math.RoundingMode.HALF_UP).toDouble() * 100
        }

        return when {
            percentage > 5 -> Pair("UP", "text-success")
            percentage < -5 -> Pair("DOWN", "text-danger")
            else -> Pair("STABLE", "text-secondary")
        }
    }

    fun calculateSavingsRate(income: BigDecimal, expenses: BigDecimal): Double {
        return if (income.compareTo(BigDecimal.ZERO) == 0) {
            0.0
        } else {
            income.subtract(expenses).divide(income, 4, java.math.RoundingMode.HALF_UP).toDouble() * 100
        }
    }

    fun getFinancialHealthScore(
        savingsRate: Double,
        emergencyFundMonths: Double,
        debtToIncomeRatio: Double
    ): Int {
        var score = 0
        
        // Savings rate contribution (0-40 points)
        score += when {
            savingsRate >= 20 -> 40
            savingsRate >= 15 -> 30
            savingsRate >= 10 -> 20
            savingsRate >= 5 -> 10
            else -> 0
        }
        
        // Emergency fund contribution (0-30 points)
        score += when {
            emergencyFundMonths >= 6 -> 30
            emergencyFundMonths >= 3 -> 20
            emergencyFundMonths >= 1 -> 10
            else -> 0
        }
        
        // Debt-to-income ratio contribution (0-30 points)
        score += when {
            debtToIncomeRatio <= 0.20 -> 30
            debtToIncomeRatio <= 0.35 -> 20
            debtToIncomeRatio <= 0.50 -> 10
            else -> 0
        }
        
        return score
    }

    fun getHealthCategory(score: Int): String {
        return when {
            score >= 80 -> "EXCELLENT"
            score >= 60 -> "GOOD"
            score >= 40 -> "FAIR"
            else -> "POOR"
        }
    }

    fun <T> toPageResponse(page: Page<T>, mapper: (T) -> Any): Map<String, Any> {
        return mapOf(
            "content" to page.content.map(mapper),
            "page" to page.number,
            "size" to page.size,
            "totalElements" to page.totalElements,
            "totalPages" to page.totalPages,
            "hasNext" to page.hasNext(),
            "hasPrevious" to page.hasPrevious()
        )
    }

    fun generateColorFromString(str: String): String {
        val colors = listOf(
            "#FF6B6B", "#4ECDC4", "#FFD166", "#06D6A0", "#118AB2",
            "#EF476F", "#FFD166", "#06D6A0", "#073B4C", "#7209B7",
            "#3A86FF", "#FB5607", "#8338EC", "#FF006E", "#FFBE0B"
        )
        val hash = str.hashCode().absoluteValue
        return colors[hash % colors.size]
    }

    fun parseUUID(string: String?): UUID? {
        return try {
            UUID.fromString(string)
        } catch (e: IllegalArgumentException) {
            null
        }
    }

    fun formatDuration(millis: Long): String {
        return when {
            millis < 1000 -> "$millis ms"
            millis < 60000 -> "${millis / 1000} seconds"
            millis < 3600000 -> "${millis / 60000} minutes"
            else -> "${millis / 3600000} hours"
        }
    }
}