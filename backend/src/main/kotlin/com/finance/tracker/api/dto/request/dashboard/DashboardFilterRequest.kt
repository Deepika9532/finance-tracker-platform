// src/main/kotlin/com/finance/tracker/api/dto/request/dashboard/DashboardFilterRequest.kt
package com.finance.tracker.api.dto.request.dashboard

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Pattern
import java.time.LocalDate

data class DashboardFilterRequest(
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    
    @field:Pattern(
        regexp = "DAY|WEEK|MONTH|QUARTER|YEAR|ALL",
        message = "Period must be DAY, WEEK, MONTH, QUARTER, YEAR, or ALL"
    )
    val period: String = "MONTH",
    
    @field:Min(value = 1, message = "Months must be at least 1")
    @field:Max(value = 12, message = "Months must be at most 12")
    val months: Int = 6,
    
    val includePredictions: Boolean = true,
    val includeBudgets: Boolean = true,
    val includeSavings: Boolean = true,
    val includeAlerts: Boolean = true,
    val includeRecentActivity: Boolean = true,
    
    @field:Pattern(
        regexp = "USD|EUR|GBP|JPY|CAD|AUD",
        message = "Currency must be USD, EUR, GBP, JPY, CAD, or AUD"
    )
    val currency: String? = null
)