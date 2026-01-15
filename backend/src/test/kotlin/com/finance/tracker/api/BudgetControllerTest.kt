package com.finance.tracker.api

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.finance.tracker.dto.BudgetDTO
import com.finance.tracker.dto.BudgetOverviewDTO
import com.finance.tracker.enums.BudgetPeriod
import com.finance.tracker.service.BudgetService
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.context.junit.jupiter.SpringExtension
import org.springframework.test.web.servlet.MockMvc
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import java.util.*
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*

@ExtendWith(SpringExtension::class)
@WebMvcTest(BudgetController::class)
@WithMockUser(username = "test@example.com")
class BudgetControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockBean
    private lateinit var budgetService: BudgetService

    private val objectMapper = jacksonObjectMapper()

    @Test
    fun `createBudget should return 201`() {
        val budgetDTO = BudgetDTO(
            id = null,
            name = "Monthly Groceries",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Groceries",
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusMonths(1),
            userId = UUID.randomUUID()
        )

        val createdBudget = budgetDTO.copy(id = UUID.randomUUID())

        whenever(budgetService.createBudget(any(), any())).thenReturn(createdBudget)

        mockMvc.perform(
            post("/api/budgets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(budgetDTO))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.name").value("Monthly Groceries"))
    }

    @Test
    fun `getBudgets should return 200`() {
        val budgets = listOf(
            BudgetDTO(
                id = UUID.randomUUID(),
                name = "Groceries Budget",
                amount = BigDecimal("500.00"),
                period = BudgetPeriod.MONTHLY,
                category = "Groceries",
                startDate = LocalDate.now(),
                endDate = LocalDate.now().plusMonths(1),
                userId = UUID.randomUUID(),
                currentSpent = BigDecimal("350.00"),
                percentageUsed = 70.0
            )
        )

        val page = PageImpl(budgets, PageRequest.of(0, 10), 1)

        whenever(budgetService.getBudgets(any(), any())).thenReturn(page)

        mockMvc.perform(
            get("/api/budgets")
                .param("page", "0")
                .param("size", "10")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.content[0].name").value("Groceries Budget"))
            .andExpect(jsonPath("$.content[0].percentageUsed").value(70.0))
    }

    @Test
    fun `getBudget should return 200`() {
        val budgetId = UUID.randomUUID()
        val budgetDTO = BudgetDTO(
            id = budgetId,
            name = "Detailed Budget",
            amount = BigDecimal("1000.00"),
            period = BudgetPeriod.MONTHLY,
            category = "General",
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusMonths(1),
            userId = UUID.randomUUID(),
            currentSpent = BigDecimal("750.00"),
            percentageUsed = 75.0
        )

        whenever(budgetService.getBudget(any(), any())).thenReturn(budgetDTO)

        mockMvc.perform(
            get("/api/budgets/$budgetId")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(budgetId.toString()))
            .andExpect(jsonPath("$.percentageUsed").value(75.0))
    }

    @Test
    fun `updateBudget should return 200`() {
        val budgetId = UUID.randomUUID()
        val budgetDTO = BudgetDTO(
            id = budgetId,
            name = "Updated Budget",
            amount = BigDecimal("1200.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Groceries",
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusMonths(1),
            userId = UUID.randomUUID()
        )

        whenever(budgetService.updateBudget(any(), any(), any())).thenReturn(budgetDTO)

        mockMvc.perform(
            put("/api/budgets/$budgetId")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(budgetDTO))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.amount").value(1200.00))
    }

    @Test
    fun `deleteBudget should return 204`() {
        val budgetId = UUID.randomUUID()
        doNothing().whenever(budgetService).deleteBudget(any(), any())

        mockMvc.perform(
            delete("/api/budgets/$budgetId")
        )
            .andExpect(status().isNoContent)
    }

    @Test
    fun `getBudgetOverview should return 200`() {
        val overview = BudgetOverviewDTO(
            totalBudgeted = BigDecimal("3000.00"),
            totalSpent = BigDecimal("2200.00"),
            remaining = BigDecimal("800.00"),
            overallUsagePercentage = 73.33,
            budgets = listOf(
                BudgetOverviewDTO.BudgetStatus(
                    budgetId = UUID.randomUUID(),
                    name = "Groceries",
                    budgeted = BigDecimal("500.00"),
                    spent = BigDecimal("450.00"),
                    percentage = 90.0,
                    status = "WARNING"
                )
            ),
            alerts = listOf("Groceries budget is at 90%")
        )

        whenever(budgetService.getOverview(any(), any())).thenReturn(overview)

        mockMvc.perform(
            get("/api/budgets/overview")
                .param("month", YearMonth.now().toString())
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.totalBudgeted").value(3000.00))
            .andExpect(jsonPath("$.alerts[0]").value("Groceries budget is at 90%"))
    }

    @Test
    fun `checkBudgetStatus should return 200`() {
        val budgetId = UUID.randomUUID()
        val status = mapOf(
            "budgetId" to budgetId.toString(),
            "status" to "WARNING",
            "percentageUsed" to 85.0,
            "remaining" to 75.00,
            "message" to "Budget is at 85% usage"
        )

        whenever(budgetService.checkBudgetStatus(any(), any())).thenReturn(status)

        mockMvc.perform(
            get("/api/budgets/$budgetId/status")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("WARNING"))
            .andExpect(jsonPath("$.percentageUsed").value(85.0))
    }

    @Test
    fun `generateBudgetInsights should return 200`() {
        val insights = mapOf(
            "suggestedBudgets" to listOf(
                mapOf("category" to "Entertainment", "suggestedAmount" to 200.00, "reason" to "Historical spending pattern")
            ),
            "optimizationTips" to listOf("Consider reducing dining out expenses"),
            "forecast" to mapOf("nextMonthExpense" to 3200.00, "trend" to "INCREASING")
        )

        whenever(budgetService.generateInsights(any(), any())).thenReturn(insights)

        mockMvc.perform(
            get("/api/budgets/insights")
                .param("months", "6")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.optimizationTips[0]").value("Consider reducing dining out expenses"))
    }
}