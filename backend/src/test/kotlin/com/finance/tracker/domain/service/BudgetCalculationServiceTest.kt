package com.finance.tracker.domain.service

import com.finance.tracker.dto.BudgetDTO
import com.finance.tracker.dto.BudgetStatusDTO
import com.finance.tracker.enums.BudgetPeriod
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.junit.jupiter.MockitoExtension
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@ExtendWith(MockitoExtension::class)
class BudgetCalculationServiceTest {

    private lateinit var calculationService: BudgetCalculationService

    @BeforeEach
    fun setUp() {
        calculationService = BudgetCalculationService()
    }

    @Test
    fun `calculatePercentageUsed should return correct percentage`() {
        // Given
        val budgetAmount = BigDecimal("500.00")
        
        // When & Then
        assertEquals(0.0, calculationService.calculatePercentageUsed(budgetAmount, BigDecimal.ZERO))
        assertEquals(50.0, calculationService.calculatePercentageUsed(budgetAmount, BigDecimal("250.00")))
        assertEquals(100.0, calculationService.calculatePercentageUsed(budgetAmount, BigDecimal("500.00")))
        assertEquals(150.0, calculationService.calculatePercentageUsed(budgetAmount, BigDecimal("750.00")))
        assertEquals(200.0, calculationService.calculatePercentageUsed(budgetAmount, BigDecimal("1000.00")))
    }

    @Test
    fun `calculatePercentageUsed should handle zero budget amount`() {
        // Given
        val budgetAmount = BigDecimal.ZERO
        
        // When & Then
        assertEquals(0.0, calculationService.calculatePercentageUsed(budgetAmount, BigDecimal.ZERO))
        assertEquals(0.0, calculationService.calculatePercentageUsed(budgetAmount, BigDecimal("100.00")))
    }

    @Test
    fun `calculateStatus should return GOOD for less than 70%`() {
        // Given
        val budgetDTO = BudgetDTO(
            id = UUID.randomUUID(),
            name = "Test Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusMonths(1),
            userId = UUID.randomUUID(),
            currentSpent = BigDecimal("300.00"), // 60%
            percentageUsed = 60.0
        )

        // When
        val result = calculationService.calculateStatus(budgetDTO)

        // Then
        assertEquals("GOOD", result)
    }

    @Test
    fun `calculateStatus should return WARNING for 70-90%`() {
        // Given
        val budgetDTO = BudgetDTO(
            id = UUID.randomUUID(),
            name = "Test Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusMonths(1),
            userId = UUID.randomUUID(),
            currentSpent = BigDecimal("400.00"), // 80%
            percentageUsed = 80.0
        )

        // When
        val result = calculationService.calculateStatus(budgetDTO)

        // Then
        assertEquals("WARNING", result)
    }

    @Test
    fun `calculateStatus should return EXCEEDED for over 90%`() {
        // Given
        val budgetDTO = BudgetDTO(
            id = UUID.randomUUID(),
            name = "Test Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusMonths(1),
            userId = UUID.randomUUID(),
            currentSpent = BigDecimal("500.00"), // 100%
            percentageUsed = 100.0
        )

        // When
        val result = calculationService.calculateStatus(budgetDTO)

        // Then
        assertEquals("EXCEEDED", result)
    }

    @Test
    fun `calculateRemainingDays should return correct days`() {
        // Given
        val startDate = LocalDate.now().minusDays(15)
        val endDate = LocalDate.now().plusDays(15)

        // When
        val result = calculationService.calculateRemainingDays(startDate, endDate)

        // Then
        assertEquals(15, result)
    }

    @Test
    fun `calculateRemainingDays should return 0 when end date is today`() {
        // Given
        val startDate = LocalDate.now().minusDays(30)
        val endDate = LocalDate.now()

        // When
        val result = calculationService.calculateRemainingDays(startDate, endDate)

        // Then
        assertEquals(0, result)
    }

    @Test
    fun `calculateRemainingDays should return negative when end date is past`() {
        // Given
        val startDate = LocalDate.now().minusDays(30)
        val endDate = LocalDate.now().minusDays(1)

        // When
        val result = calculationService.calculateRemainingDays(startDate, endDate)

        // Then
        assertEquals(-1, result)
    }

    @Test
    fun `calculateRemainingDays should return null for ongoing budget`() {
        // Given
        val startDate = LocalDate.now().minusDays(15)
        val endDate: LocalDate? = null

        // When
        val result = calculationService.calculateRemainingDays(startDate, endDate)

        // Then
        assertNull(result)
    }

    @Test
    fun `calculateDailyBudget should return correct amount`() {
        // Given
        val budgetAmount = BigDecimal("300.00")
        val startDate = LocalDate.now().minusDays(15)
        val endDate = LocalDate.now().plusDays(15)
        val totalDays = 31 // 15 + 15 + 1 (inclusive)

        // When
        val result = calculationService.calculateDailyBudget(budgetAmount, startDate, endDate)

        // Then
        val expected = budgetAmount.divide(BigDecimal(totalDays), 2, BigDecimal.ROUND_HALF_UP)
        assertEquals(expected, result)
    }

    @Test
    fun `calculateDailyBudget should handle ongoing budget`() {
        // Given
        val budgetAmount = BigDecimal("500.00")
        val startDate = LocalDate.now().minusDays(15)
        val endDate: LocalDate? = null
        val daysSoFar = 16 // 15 days passed + today

        // When
        val result = calculationService.calculateDailyBudget(budgetAmount, startDate, endDate)

        // Then
        val expected = budgetAmount.divide(BigDecimal(daysSoFar), 2, BigDecimal.ROUND_HALF_UP)
        assertEquals(expected, result)
    }

    @Test
    fun `calculateProjectedSpending should project based on daily average`() {
        // Given
        val currentSpent = BigDecimal("150.00")
        val daysPassed = 10
        val totalDays = 30

        // When
        val result = calculationService.calculateProjectedSpending(currentSpent, daysPassed, totalDays)

        // Then
        val dailyAverage = currentSpent.divide(BigDecimal(daysPassed), 2, BigDecimal.ROUND_HALF_UP)
        val projected = dailyAverage.multiply(BigDecimal(totalDays))
        assertEquals(projected, result)
    }

    @Test
    fun `calculateProjectedSpending should handle zero days passed`() {
        // Given
        val currentSpent = BigDecimal.ZERO
        val daysPassed = 0
        val totalDays = 30

        // When
        val result = calculationService.calculateProjectedSpending(currentSpent, daysPassed, totalDays)

        // Then
        assertEquals(BigDecimal.ZERO, result)
    }

    @Test
    fun `calculateBudgetStatus should return complete status DTO`() {
        // Given
        val budgetDTO = BudgetDTO(
            id = UUID.randomUUID(),
            name = "Monthly Groceries",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Groceries",
            startDate = LocalDate.now().minusDays(15),
            endDate = LocalDate.now().plusDays(15),
            userId = UUID.randomUUID(),
            currentSpent = BigDecimal("300.00"),
            percentageUsed = 60.0
        )

        // When
        val result = calculationService.calculateBudgetStatus(budgetDTO)

        // Then
        assertNotNull(result)
        assertEquals(budgetDTO.id, result.id)
        assertEquals(budgetDTO.name, result.name)
        assertEquals(budgetDTO.amount, result.budgeted)
        assertEquals(budgetDTO.currentSpent, result.spent)
        assertEquals(60.0, result.percentage)
        assertEquals("GOOD", result.status)
        assertEquals(15, result.remainingDays)
        assertEquals(BigDecimal("16.13"), result.dailyBudget) // 500 / 31 days
        assertEquals(BigDecimal("600.00"), result.projectedSpending) // 300 * 30 / 15
    }

    @Test
    fun `isBudgetActive should return true for active budget`() {
        // Given
        val today = LocalDate.now()
        val activeBudget = BudgetDTO(
            id = UUID.randomUUID(),
            name = "Active Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = today.minusDays(5),
            endDate = today.plusDays(5),
            userId = UUID.randomUUID()
        )

        // When
        val result = calculationService.isBudgetActive(activeBudget, today)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isBudgetActive should return true for ongoing budget`() {
        // Given
        val today = LocalDate.now()
        val ongoingBudget = BudgetDTO(
            id = UUID.randomUUID(),
            name = "Ongoing Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = today.minusDays(5),
            endDate = null,
            userId = UUID.randomUUID()
        )

        // When
        val result = calculationService.isBudgetActive(ongoingBudget, today)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isBudgetActive should return false for future budget`() {
        // Given
        val today = LocalDate.now()
        val futureBudget = BudgetDTO(
            id = UUID.randomUUID(),
            name = "Future Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = today.plusDays(5),
            endDate = today.plusDays(35),
            userId = UUID.randomUUID()
        )

        // When
        val result = calculationService.isBudgetActive(futureBudget, today)

        // Then
        assertFalse(result)
    }

    @Test
    fun `isBudgetActive should return false for past budget`() {
        // Given
        val today = LocalDate.now()
        val pastBudget = BudgetDTO(
            id = UUID.randomUUID(),
            name = "Past Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = today.minusDays(35),
            endDate = today.minusDays(5),
            userId = UUID.randomUUID()
        )

        // When
        val result = calculationService.isBudgetActive(pastBudget, today)

        // Then
        assertFalse(result)
    }

    @Test
    fun `calculateSavingsAmount should return correct savings`() {
        // Given
        val budgetAmount = BigDecimal("500.00")
        val spent = BigDecimal("300.00")

        // When
        val result = calculationService.calculateSavingsAmount(budgetAmount, spent)

        // Then
        assertEquals(BigDecimal("200.00"), result)
    }

    @Test
    fun `calculateSavingsAmount should return zero for overspent`() {
        // Given
        val budgetAmount = BigDecimal("500.00")
        val spent = BigDecimal("600.00")

        // When
        val result = calculationService.calculateSavingsAmount(budgetAmount, spent)

        // Then
        assertEquals(BigDecimal.ZERO, result)
    }

    @Test
    fun `calculateBudgetEfficiency should return efficiency percentage`() {
        // Given
        val budgetAmount = BigDecimal("500.00")
        val spent = BigDecimal("300.00")

        // When
        val result = calculationService.calculateBudgetEfficiency(budgetAmount, spent)

        // Then
        assertEquals(60.0, result) // 300/500 * 100
    }

    @Test
    fun `calculateBudgetEfficiency should cap at 100%`() {
        // Given
        val budgetAmount = BigDecimal("500.00")
        val spent = BigDecimal("600.00")

        // When
        val result = calculationService.calculateBudgetEfficiency(budgetAmount, spent)

        // Then
        assertEquals(100.0, result) // Capped at 100%
    }
}