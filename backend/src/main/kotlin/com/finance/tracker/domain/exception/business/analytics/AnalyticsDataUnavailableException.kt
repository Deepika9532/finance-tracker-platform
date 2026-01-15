package com.financetracker.exception.analytics

import com.financetracker.exception.DomainException
import java.time.LocalDate

/**
 * Thrown when analytics data is unavailable or cannot be processed
 */
class AnalyticsDataUnavailableException(
    message: String,
    code: String = "ANALYTICS_DATA_UNAVAILABLE",
    details: Map<String, Any>? = null
) : DomainException(message, code, details) {
    
    companion object {
        fun noTransactionsForPeriod(
            userId: String,
            startDate: LocalDate,
            endDate: LocalDate
        ): AnalyticsDataUnavailableException {
            return AnalyticsDataUnavailableException(
                message = "No transaction data available for the period $startDate to $endDate",
                code = "NO_TRANSACTION_DATA",
                details = mapOf(
                    "userId" to userId,
                    "startDate" to startDate.toString(),
                    "endDate" to endDate.toString(),
                    "periodLength" to endDate.toEpochDay() - startDate.toEpochDay(),
                    "suggestion" to "Add transactions for this period to generate analytics"
                )
            )
        }
        
        fun categoryDataUnavailable(
            userId: String,
            categoryId: String? = null,
            categoryName: String? = null
        ): AnalyticsDataUnavailableException {
            val categoryInfo = categoryName?.let { "category '$categoryName'" } ?: "specified category"
            return AnalyticsDataUnavailableException(
                message = "Analytics data unavailable for $categoryInfo",
                code = "CATEGORY_DATA_UNAVAILABLE",
                details = buildCategoryDetails(userId, categoryId, categoryName)
            )
        }
        
        fun comparisonDataUnavailable(
            userId: String,
            currentPeriod: Pair<LocalDate, LocalDate>,
            previousPeriod: Pair<LocalDate, LocalDate>
        ): AnalyticsDataUnavailableException {
            return AnalyticsDataUnavailableException(
                message = "Insufficient data for period comparison",
                code = "COMPARISON_DATA_UNAVAILABLE",
                details = mapOf(
                    "userId" to userId,
                    "currentPeriodStart" to currentPeriod.first.toString(),
                    "currentPeriodEnd" to currentPeriod.second.toString(),
                    "previousPeriodStart" to previousPeriod.first.toString(),
                    "previousPeriodEnd" to previousPeriod.second.toString(),
                    "suggestion" to "Ensure both periods have sufficient transaction data"
                )
            )
        }
        
        fun reportGenerationFailed(
            reportType: String,
            reason: String
        ): AnalyticsDataUnavailableException {
            return AnalyticsDataUnavailableException(
                message = "Failed to generate $reportType report: $reason",
                code = "REPORT_GENERATION_FAILED",
                details = mapOf(
                    "reportType" to reportType,
                    "reason" to reason,
                    "suggestion" to "Try again with different parameters or contact support"
                )
            )
        }
        
        fun dataProcessingError(
            process: String,
            error: String
        ): AnalyticsDataUnavailableException {
            return AnalyticsDataUnavailableException(
                message = "Data processing error during $process: $error",
                code = "DATA_PROCESSING_ERROR",
                details = mapOf(
                    "process" to process,
                    "error" to error,
                    "suggestion" to "Data may be corrupted, try refreshing or contact support"
                )
            )
        }
        
        fun cacheMiss(
            cacheKey: String,
            reportType: String
        ): AnalyticsDataUnavailableException {
            return AnalyticsDataUnavailableException(
                message = "Analytics data not available in cache",
                code = "ANALYTICS_CACHE_MISS",
                details = mapOf(
                    "cacheKey" to cacheKey,
                    "reportType" to reportType,
                    "suggestion" to "Regenerate the analytics report"
                )
            )
        }
        
        private fun buildCategoryDetails(
            userId: String,
            categoryId: String?,
            categoryName: String?
        ): Map<String, Any> {
            val details = mutableMapOf<String, Any>(
                "userId" to userId
            )
            categoryId?.let { details["categoryId"] = it }
            categoryName?.let { details["categoryName"] = it }
            details["suggestion"] = "Ensure category has transactions for the selected period"
            return details
        }
    }
}