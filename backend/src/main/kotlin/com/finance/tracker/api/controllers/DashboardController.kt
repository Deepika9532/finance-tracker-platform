package com.finance.tracker.api.controllers

import com.finance.tracker.api.models.*
import com.finance.tracker.core.services.DashboardService
import com.finance.tracker.core.services.AuthService
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDate

@RestController
@RequestMapping("/api/dashboard")
class DashboardController(
    private val dashboardService: DashboardService,
    private val authService: AuthService
) {
    
    @GetMapping("/overview")
    fun getDashboardOverview(
        @RequestHeader("Authorization") token: String,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) startDate: LocalDate?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) endDate: LocalDate?
    ): ResponseEntity<DashboardOverviewResponse> {
        val user = authService.validateToken(token)
        val overview = dashboardService.getDashboardOverview(user.id!!, startDate, endDate)
        return ResponseEntity.ok(overview)
    }
    
    @GetMapping("/recent-activity")
    fun getRecentActivity(
        @RequestHeader("Authorization") token: String,
        @RequestParam(required = false, defaultValue = "10") limit: Int
    ): ResponseEntity<List<RecentActivityResponse>> {
        val user = authService.validateToken(token)
        val activities = dashboardService.getRecentActivity(user.id!!, limit)
        return ResponseEntity.ok(activities)
    }
    
    @GetMapping("/financial-snapshot")
    fun getFinancialSnapshot(
        @RequestHeader("Authorization") token: String
    ): ResponseEntity<FinancialSnapshotResponse> {
        val user = authService.validateToken(token)
        val snapshot = dashboardService.getFinancialSnapshot(user.id!!)
        return ResponseEntity.ok(snapshot)
    }
    
    @GetMapping("/upcoming-bills")
    fun getUpcomingBills(
        @RequestHeader("Authorization") token: String,
        @RequestParam(required = false, defaultValue = "30") daysAhead: Int
    ): ResponseEntity<List<UpcomingBillResponse>> {
        val user = authService.validateToken(token)
        val bills = dashboardService.getUpcomingBills(user.id!!, daysAhead)
        return ResponseEntity.ok(bills)
    }
    
    @GetMapping("/budget-status")
    fun getBudgetStatus(
        @RequestHeader("Authorization") token: String,
        @RequestParam month: Int,
        @RequestParam year: Int
    ): ResponseEntity<BudgetStatusResponse> {
        val user = authService.validateToken(token)
        val status = dashboardService.getBudgetStatus(user.id!!, month, year)
        return ResponseEntity.ok(status)
    }
    
    @GetMapping("/savings-progress")
    fun getSavingsProgress(
        @RequestHeader("Authorization") token: String
    ): ResponseEntity<List<SavingsProgressResponse>> {
        val user = authService.validateToken(token)
        val progress = dashboardService.getSavingsProgress(user.id!!)
        return ResponseEntity.ok(progress)
    }
    
    @GetMapping("/alerts")
    fun getAlerts(
        @RequestHeader("Authorization") token: String,
        @RequestParam(required = false, defaultValue = "false") unreadOnly: Boolean
    ): ResponseEntity<List<AlertResponse>> {
        val user = authService.validateToken(token)
        val alerts = dashboardService.getAlerts(user.id!!, unreadOnly)
        return ResponseEntity.ok(alerts.map { AlertResponse.fromAlert(it) })
    }
    
    @GetMapping("/monthly-comparison")
    fun getMonthlyComparison(
        @RequestHeader("Authorization") token: String
    ): ResponseEntity<MonthlyComparisonResponse> {
        val user = authService.validateToken(token)
        val comparison = dashboardService.getMonthlyComparison(user.id!!)
        return ResponseEntity.ok(comparison)
    }
}