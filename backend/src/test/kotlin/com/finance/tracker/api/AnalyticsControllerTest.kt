package com.finance.tracker.api

import com.finance.tracker.dto.AnalyticsDTO
import com.finance.tracker.dto.CategorySpendingDTO
import com.finance.tracker.dto.MonthlySummaryDTO
import com.finance.tracker.dto.SpendingTrendDTO
import com.finance.tracker.service.AnalyticsService
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.context.junit.jupiter.SpringExtension
import org.springframework.test.web.servlet.MockMvc
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*

@ExtendWith(SpringExtension::class)
@WebMvcTest(AnalyticsController::class)
@WithMockUser(username = "test@example.com")
class AnalyticsControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockBean
    private lateinit var analyticsService: AnalyticsService

    @Test
    fun `getSpendingByCategory should return 200`() {
        val categorySpending = listOf(
            CategorySpendingDTO("Groceries", BigDecimal("500.00"), 30.0),
            CategorySpendingDTO("Entertainment", BigDecimal("300.00"), 18.0),
            CategorySpendingDTO("Transportation", BigDecimal("200.00"), 12.0)
        )

        whenever(analyticsService.getSpendingByCategory(any(), any(), any())).thenReturn(categorySpending)

        mockMvc.perform(
            get("/api/analytics/categories")
                .param("startDate", LocalDate.now().minusMonths(1).toString())
                .param("endDate", LocalDate.now().toString())
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].category").value("Groceries"))
            .andExpect(jsonPath("$[0].percentage").value(30.0))
            .andExpect(jsonPath("$[1].amount").value(300.00))
    }

    @Test
    fun `getMonthlySummary should return 200`() {
        val monthlySummaries = listOf(
            MonthlySummaryDTO(
                month = "2024-01",
                income = BigDecimal("5000.00"),
                expenses = BigDecimal("3500.00"),
                savings = BigDecimal("1500.00"),
                savingsRate = 30.0
            ),
            MonthlySummaryDTO(
                month = "2024-02",
                income = BigDecimal("5200.00"),
                expenses = BigDecimal("3800.00"),
                savings = BigDecimal("1400.00"),
                savingsRate = 26.92
            )
        )

        whenever(analyticsService.getMonthlySummary(any(), any())).thenReturn(monthlySummaries)

        mockMvc.perform(
            get("/api/analytics/monthly")
                .param("months", "6")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].month").value("2024-01"))
            .andExpect(jsonPath("$[0].savingsRate").value(30.0))
            .andExpect(jsonPath("$[1].income").value(5200.00))
    }

    @Test
    fun `getSpendingTrend should return 200`() {
        val spendingTrend = SpendingTrendDTO(
            currentMonthSpending = BigDecimal("3500.00"),
            previousMonthSpending = BigDecimal("3200.00"),
            percentageChange = 9.38,
            trendDirection = "INCREASING",
            forecastNextMonth = BigDecimal("3700.00"),
            averageDailySpending = BigDecimal("116.67")
        )

        whenever(analyticsService.getSpendingTrend(any(), any())).thenReturn(spendingTrend)

        mockMvc.perform(
            get("/api/analytics/trend")
                .param("period", "MONTHLY")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.percentageChange").value(9.38))
            .andExpect(jsonPath("$.trendDirection").value("INCREASING"))
            .andExpect(jsonPath("$.averageDailySpending").value(116.67))
    }

    @Test
    fun `getComprehensiveAnalytics should return 200`() {
        val analytics = AnalyticsDTO(
            periodStart = LocalDate.now().minusMonths(3),
            periodEnd = LocalDate.now(),
            totalIncome = BigDecimal("15000.00"),
            totalExpenses = BigDecimal("10500.00"),
            netSavings = BigDecimal("4500.00"),
            savingsRate = 30.0,
            topSpendingCategories = listOf(
                CategorySpendingDTO("Rent", BigDecimal("3600.00"), 34.29),
                CategorySpendingDTO("Groceries", BigDecimal("1500.00"), 14.29)
            ),
            monthlyTrend = listOf(
                MonthlySummaryDTO("2024-01", BigDecimal("5000.00"), BigDecimal("3500.00"), BigDecimal("1500.00"), 30.0)
            ),
            insights = listOf(
                "Your savings rate is above average (30% vs 20% average)",
                "Consider reducing entertainment expenses"
            ),
            recommendations = listOf(
                "Set up automated transfers to savings account",
                "Review subscription services"
            )
        )

        whenever(analyticsService.getComprehensiveAnalytics(any(), any(), any())).thenReturn(analytics)

        mockMvc.perform(
            get("/api/analytics/comprehensive")
                .param("startDate", LocalDate.now().minusMonths(3).toString())
                .param("endDate", LocalDate.now().toString())
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.savingsRate").value(30.0))
            .andExpect(jsonPath("$.insights[0]").exists())
            .andExpect(jsonPath("$.recommendations[0]").exists())
    }

    @Test
    fun `generateReport should return 200`() {
        val reportId = UUID.randomUUID().toString()
        val reportUrl = "/api/reports/$reportId"

        whenever(analyticsService.generateReport(any(), any(), any(), any())).thenReturn(mapOf(
            "reportId" to reportId,
            "downloadUrl" to reportUrl,
            "generatedAt" to LocalDate.now().toString()
        ))

        mockMvc.perform(
            post("/api/analytics/report")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "startDate": "${LocalDate.now().minusMonths(1)}",
                        "endDate": "${LocalDate.now()}",
                        "reportType": "PDF",
                        "includeCharts": true
                    }
                """.trimIndent())
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.reportId").value(reportId))
            .andExpect(jsonPath("$.downloadUrl").value(reportUrl))
    }

    @Test
    fun `getPredictedSpending should return 200`() {
        val predictions = mapOf(
            "nextMonthPrediction" to BigDecimal("3650.00"),
            "confidenceScore" to 0.85,
            "topPredictedCategories" to listOf(
                mapOf("category" to "Groceries", "predictedAmount" to 550.00, "change" to 10.0),
                mapOf("category" to "Entertainment", "predictedAmount" to 320.00, "change" to -5.0)
            ),
            "riskFactors" to listOf("Upcoming holiday season", "Annual subscription renewals")
        )

        whenever(analyticsService.getPredictedSpending(any(), any())).thenReturn(predictions)

        mockMvc.perform(
            get("/api/analytics/predictions")
                .param("months", "3")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.confidenceScore").value(0.85))
            .andExpect(jsonPath("$.riskFactors[0]").value("Upcoming holiday season"))
    }

    @Test
    fun `exportAnalytics should return 200 with CSV`() {
        val csvContent = "date,category,amount,type\n2024-01-01,Groceries,100.00,EXPENSE"
        
        whenever(analyticsService.exportAnalyticsData(any(), any(), any(), any()))
            .thenReturn(csvContent.toByteArray())

        mockMvc.perform(
            get("/api/analytics/export")
                .param("startDate", LocalDate.now().minusMonths(1).toString())
                .param("endDate", LocalDate.now().toString())
                .param("format", "CSV")
        )
            .andExpect(status().isOk)
            .andExpect(header().string("Content-Type", "text/csv"))
            .andExpect(header().string("Content-Disposition", "attachment; filename=\"analytics_export.csv\""))
    }
}