// src/main/kotlin/com/finance/tracker/api/dto/request/analytics/AnalyticsRequest.kt
package com.finance.tracker.api.dto.request.analytics

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Pattern
import java.time.LocalDate

data class AnalyticsRequest(
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    
    @field:Pattern(
        regexp = "DAY|WEEK|MONTH|QUARTER|YEAR|CUSTOM|ALL",
        message = "Period must be DAY, WEEK, MONTH, QUARTER, YEAR, CUSTOM, or ALL"
    )
    val period: String = "MONTH",
    
    @field:Min(value = 1, message = "Months must be at least 1")
    @field:Max(value = 24, message = "Months must be at most 24")
    val months: Int = 6,
    
    val includeBenchmarks: Boolean = false,
    val includeRecommendations: Boolean = true,
    val categoryId: String? = null,
    
    @field:Pattern(
        regexp = "BASIC|DETAILED|COMPREHENSIVE",
        message = "Detail level must be BASIC, DETAILED, or COMPREHENSIVE"
    )
    val detailLevel: String = "BASIC"
)