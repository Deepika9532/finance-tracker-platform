package com.finance.tracker.domain.entities

import com.finance.tracker.enums.BudgetPeriod
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.junit.jupiter.MockitoExtension
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@ExtendWith(MockitoExtension::class)
class BudgetTest {

    @Test
    fun `budget should be created with valid parameters`() {
        // Given
        val id = UUID.randomUUID()
        val name = "Monthly Groceries"
        val amount = BigDecimal("500.00")
        val period = BudgetPeriod.MONTHLY
        val category = "Groceries"
        val startDate = LocalDate.now()
        val endDate = LocalDate.now().plusMonths(1)
        val createdAt = LocalDateTime.now()

        // When
        val budget = Budget(
            id = id,
            name = name,
            amount = amount,
            period = period,
            category = category,
            startDate = startDate,
            endDate = endDate,
            user = null,
            createdAt = createdAt
        )

        // Then
        assertNotNull(budget)
        assertEquals(id, budget.id)
        assertEquals(name, budget.name)
        assertEquals(amount, budget.amount)
        assertEquals(period, budget.period)
        assertEquals(category, budget.category)
        assertEquals(startDate, budget.startDate)
        assertEquals(endDate, budget.endDate)
        assertEquals(createdAt, budget.createdAt)
    }

    @Test
    fun `budget should allow null end date for ongoing budgets`() {
        // Given & When
        val budget = Budget(
            id = UUID.randomUUID(),
            name = "Ongoing Budget",
            amount = BigDecimal("1000.00"),
            period = BudgetPeriod.MONTHLY,
            category = "General",
            startDate = LocalDate.now(),
            endDate = null,
            user = null,
            createdAt = LocalDateTime.now()
        )

        // Then
        assertNull(budget.endDate)
    }

    @Test
    fun `budget should allow null category`() {
        // Given & When
        val budget = Budget(
            id = UUID.randomUUID(),
            name = "General Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = null,
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusMonths(1),
            user = null,
            createdAt = LocalDateTime.now()
        )

        // Then
        assertNull(budget.category)
    }

    @Test
    fun `budget should have correct string representation`() {
        // Given
        val budget = Budget(
            id = UUID.fromString("123e4567-e89b-12d3-a456-426614174000"),
            name = "Monthly Groceries",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Groceries",
            startDate = LocalDate.of(2024, 1, 1),
            endDate = LocalDate.of(2024, 1, 31),
            user = null,
            createdAt = LocalDateTime.of(2024, 1, 1, 10, 30)
        )

        // When
        val result = budget.toString()

        // Then
        assertTrue(result.contains("123e4567-e89b-12d3-a456-426614174000"))
        assertTrue(result.contains("Monthly Groceries"))
        assertTrue(result.contains("500.00"))
        assertTrue(result.contains("MONTHLY"))
    }

    @Test
    fun `budget equals should compare by id`() {
        // Given
        val id = UUID.randomUUID()
        val budget1 = Budget(
            id = id,
            name = "Budget 1",
            amount = BigDecimal("100.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusMonths(1),
            user = null,
            createdAt = LocalDateTime.now()
        )

        val budget2 = Budget(
            id = id,
            name = "Budget 2", // Different name
            amount = BigDecimal("200.00"), // Different amount
            period = BudgetPeriod.WEEKLY, // Different period
            category = "Different", // Different category
            startDate = LocalDate.now().plusDays(1), // Different start date
            endDate = LocalDate.now().plusDays(8), // Different end date
            user = null,
            createdAt = LocalDateTime.now().plusHours(1) // Different createdAt
        )

        // When & Then
        assertEquals(budget1, budget2)
        assertEquals(budget1.hashCode(), budget2.hashCode())
    }

    @Test
    fun `budget not equals when different id`() {
        // Given
        val budget1 = Budget(
            id = UUID.randomUUID(),
            name = "Test Budget",
            amount = BigDecimal("100.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusMonths(1),
            user = null,
            createdAt = LocalDateTime.now()
        )

        val budget2 = Budget(
            id = UUID.randomUUID(), // Different ID
            name = "Test Budget",
            amount = BigDecimal("100.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusMonths(1),
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When & Then
        assertNotEquals(budget1, budget2)
    }

    @Test
    fun `budget copy should create new instance with updated fields`() {
        // Given
        val original = Budget(
            id = UUID.randomUUID(),
            name = "Original Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Groceries",
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusMonths(1),
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When
        val copy = original.copy(
            name = "Updated Budget",
            amount = BigDecimal("600.00")
        )

        // Then
        assertEquals(original.id, copy.id)
        assertEquals(original.period, copy.period)
        assertEquals(original.category, copy.category)
        assertEquals(original.startDate, copy.startDate)
        assertEquals(original.endDate, copy.endDate)
        assertEquals(original.createdAt, copy.createdAt)
        assertEquals("Updated Budget", copy.name)
        assertEquals(BigDecimal("600.00"), copy.amount)
    }

    @Test
    fun `isActive should return true for active budget`() {
        // Given
        val today = LocalDate.now()
        val budget = Budget(
            id = UUID.randomUUID(),
            name = "Active Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = today.minusDays(5),
            endDate = today.plusDays(5),
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When & Then
        assertTrue(budget.isActive(today))
    }

    @Test
    fun `isActive should return true for ongoing budget`() {
        // Given
        val today = LocalDate.now()
        val budget = Budget(
            id = UUID.randomUUID(),
            name = "Ongoing Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = today.minusDays(5),
            endDate = null,
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When & Then
        assertTrue(budget.isActive(today))
    }

    @Test
    fun `isActive should return false for future budget`() {
        // Given
        val today = LocalDate.now()
        val budget = Budget(
            id = UUID.randomUUID(),
            name = "Future Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = today.plusDays(5),
            endDate = today.plusDays(35),
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When & Then
        assertFalse(budget.isActive(today))
    }

    @Test
    fun `isActive should return false for past budget`() {
        // Given
        val today = LocalDate.now()
        val budget = Budget(
            id = UUID.randomUUID(),
            name = "Past Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = today.minusDays(35),
            endDate = today.minusDays(5),
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When & Then
        assertFalse(budget.isActive(today))
    }

    @Test
    fun `isMonthly should return true for monthly period`() {
        // Given
        val budget = Budget(
            id = UUID.randomUUID(),
            name = "Monthly Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusMonths(1),
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When & Then
        assertTrue(budget.isMonthly())
    }

    @Test
    fun `isWeekly should return true for weekly period`() {
        // Given
        val budget = Budget(
            id = UUID.randomUUID(),
            name = "Weekly Budget",
            amount = BigDecimal("200.00"),
            period = BudgetPeriod.WEEKLY,
            category = "Test",
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusWeeks(1),
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When & Then
        assertTrue(budget.isWeekly())
    }

    @Test
    fun `isYearly should return true for yearly period`() {
        // Given
        val budget = Budget(
            id = UUID.randomUUID(),
            name = "Yearly Budget",
            amount = BigDecimal("6000.00"),
            period = BudgetPeriod.YEARLY,
            category = "Test",
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusYears(1),
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When & Then
        assertTrue(budget.isYearly())
    }

    @Test
    fun `getTotalDays should return correct number of days`() {
        // Given
        val budget = Budget(
            id = UUID.randomUUID(),
            name = "Test Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = LocalDate.of(2024, 1, 1),
            endDate = LocalDate.of(2024, 1, 31),
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When & Then
        assertEquals(31, budget.getTotalDays()) // Inclusive
    }

    @Test
    fun `getTotalDays should return null for ongoing budget`() {
        // Given
        val budget = Budget(
            id = UUID.randomUUID(),
            name = "Ongoing Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = LocalDate.now(),
            endDate = null,
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When & Then
        assertNull(budget.getTotalDays())
    }

    @Test
    fun `getDaysPassed should return correct number of days`() {
        // Given
        val startDate = LocalDate.now().minusDays(15)
        val budget = Budget(
            id = UUID.randomUUID(),
            name = "Test Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = startDate,
            endDate = LocalDate.now().plusDays(15),
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When & Then
        assertEquals(16, budget.getDaysPassed()) // 15 days passed + today
    }

    @Test
    fun `getRemainingDays should return correct number of days`() {
        // Given
        val budget = Budget(
            id = UUID.randomUUID(),
            name = "Test Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = LocalDate.now().minusDays(15),
            endDate = LocalDate.now().plusDays(15),
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When & Then
        assertEquals(15, budget.getRemainingDays())
    }

    @Test
    fun `getRemainingDays should return null for ongoing budget`() {
        // Given
        val budget = Budget(
            id = UUID.randomUUID(),
            name = "Ongoing Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = LocalDate.now().minusDays(15),
            endDate = null,
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When & Then
        assertNull(budget.getRemainingDays())
    }

    @Test
    fun `getDailyBudget should return correct amount`() {
        // Given
        val budget = Budget(
            id = UUID.randomUUID(),
            name = "Test Budget",
            amount = BigDecimal("300.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = LocalDate.now().minusDays(15),
            endDate = LocalDate.now().plusDays(15),
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When
        val result = budget.getDailyBudget()

        // Then
        val expected = BigDecimal("9.68") // 300 / 31 days
        assertEquals(expected, result)
    }

    @Test
    fun `getDailyBudget should calculate based on days passed for ongoing budget`() {
        // Given
        val budget = Budget(
            id = UUID.randomUUID(),
            name = "Ongoing Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = LocalDate.now().minusDays(15),
            endDate = null,
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When
        val result = budget.getDailyBudget()

        // Then
        val daysPassed = 16 // 15 days passed + today
        val expected = BigDecimal("31.25") // 500 / 16 days
        assertEquals(expected, result)
    }

    @Test
    fun `isExceeded should return true when spent exceeds budget`() {
        // Given
        val budget = Budget(
            id = UUID.randomUUID(),
            name = "Test Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusMonths(1),
            user = null,
            createdAt = LocalDateTime.now()
        )

        val spent = BigDecimal("600.00")

        // When & Then
        assertTrue(budget.isExceeded(spent))
    }

    @Test
    fun `isExceeded should return false when spent is within budget`() {
        // Given
        val budget = Budget(
            id = UUID.randomUUID(),
            name = "Test Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusMonths(1),
            user = null,
            createdAt = LocalDateTime.now()
        )

        val spent = BigDecimal("300.00")

        // When & Then
        assertFalse(budget.isExceeded(spent))
    }

    @Test
    fun `matchesCategory should return true for matching category`() {
        // Given
        val budget = Budget(
            id = UUID.randomUUID(),
            name = "Test Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Groceries",
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusMonths(1),
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When & Then
        assertTrue(budget.matchesCategory("Groceries"))
        assertFalse(budget.matchesCategory("Entertainment"))
    }

    @Test
    fun `matchesCategory should handle null category`() {
        // Given
        val budget = Budget(
            id = UUID.randomUUID(),
            name = "Test Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = null,
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusMonths(1),
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When & Then
        assertFalse(budget.matchesCategory("Groceries"))
    }
}