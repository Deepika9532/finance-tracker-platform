package com.finance.tracker.api.controllers

import com.finance.tracker.api.dto.response.analytics.*
import com.finance.tracker.application.service.analytics.GetAnalyticsService
import com.finance.tracker.application.service.auth.AuthService
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDate

@RestController
@RequestMapping("/api/analytics")
class AnalyticsController(
    private val analyticsService: GetAnalyticsService,
    private val authService: AuthService
) {
    
    @GetMapping("/spending-by-category")
    fun getSpendingByCategory(
        @RequestHeader("Authorization") token: String,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) startDate: LocalDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) endDate: LocalDate
    ): ResponseEntity<List<CategorySpendingResponse>> {
        val user = authService.validateToken(token)
        val spending = analyticsService.getSpendingByCategory(user.id!!, startDate, endDate)
        return ResponseEntity.ok(spending)
    }
    
    @GetMapping("/monthly-trends")
    fun getMonthlyTrends(
        @RequestHeader("Authorization") token: String,
        @RequestParam months: Int = 6
    ): ResponseEntity<MonthlyTrendsResponse> {
        val user = authService.validateToken(token)
        val trends = analyticsService.getMonthlyTrends(user.id!!, months)
        return ResponseEntity.ok(trends)
    }
    
    @GetMapping("/income-vs-expense")
    fun getIncomeVsExpense(
        @RequestHeader("Authorization") token: String,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) startDate: LocalDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) endDate: LocalDate
    ): ResponseEntity<IncomeExpenseResponse> {
        val user = authService.validateToken(token)
        val analysis = analyticsService.getIncomeVsExpense(user.id!!, startDate, endDate)
        return ResponseEntity.ok(analysis)
    }
    
    @GetMapping("/financial-health")
    fun getFinancialHealth(
        @RequestHeader("Authorization") token: String
    ): ResponseEntity<FinancialHealthResponse> {
        val user = authService.validateToken(token)
        val health = analyticsService.getFinancialHealth(user.id!!)
        return ResponseEntity.ok(health)
    }
    
    @GetMapping("/savings-rate")
    fun getSavingsRate(
        @RequestHeader("Authorization") token: String,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) startDate: LocalDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) endDate: LocalDate
    ): ResponseEntity<SavingsRateResponse> {
        val user = authService.validateToken(token)
        val rate = analyticsService.getSavingsRate(user.id!!, startDate, endDate)
        return ResponseEntity.ok(rate)
    }
    
    @GetMapping("/expense-forecast")
    fun getExpenseForecast(
        @RequestHeader("Authorization") token: String,
        @RequestParam monthsAhead: Int = 3
    ): ResponseEntity<ExpenseForecastResponse> {
        val user = authService.validateToken(token)
        val forecast = analyticsService.getExpenseForecast(user.id!!, monthsAhead)
        return ResponseEntity.ok(forecast)
    }
}