package com.finance.tracker.mapper

import com.finance.tracker.dto.BudgetDTO
import com.finance.tracker.enums.BudgetPeriod
import com.finance.tracker.model.Budget
import com.finance.tracker.model.User
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.junit.jupiter.MockitoExtension
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@ExtendWith(MockitoExtension::class)
class BudgetMapperTest {

    private val budgetMapper = BudgetMapperImpl()

    @Test
    fun `toDTO should map budget entity to DTO correctly`() {
        // Given
        val userId = UUID.randomUUID()
        val budgetId = UUID.randomUUID()
        val createdAt = LocalDateTime.now()
        
        val user = User(
            id = userId,
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = createdAt,
            isActive = true
        )
        
        val budget = Budget(
            id = budgetId,
            name = "Monthly Groceries",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Groceries",
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusMonths(1),
            user = user,
            createdAt = createdAt
        )

        // When
        val result = budgetMapper.toDTO(budget)

        // Then
        assertNotNull(result)
        assertEquals(budgetId, result.id)
        assertEquals("Monthly Groceries", result.name)
        assertEquals(BigDecimal("500.00"), result.amount)
        assertEquals(BudgetPeriod.MONTHLY, result.period)
        assertEquals("Groceries", result.category)
        assertEquals(LocalDate.now(), result.startDate)
        assertEquals(LocalDate.now().plusMonths(1), result.endDate)
        assertEquals(userId, result.userId)
        assertEquals(createdAt, result.createdAt)
        assertEquals(BigDecimal.ZERO, result.currentSpent)
        assertEquals(0.0, result.percentageUsed)
    }

    @Test
    fun `toEntity should map budget DTO to entity correctly`() {
        // Given
        val userId = UUID.randomUUID()
        val budgetId = UUID.randomUUID()
        
        val budgetDTO = BudgetDTO(
            id = budgetId,
            name = "Entertainment Budget",
            amount = BigDecimal("200.00"),
            period = BudgetPeriod.WEEKLY,
            category = "Entertainment",
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusWeeks(1),
            userId = userId,
            createdAt = LocalDateTime.now(),
            currentSpent = BigDecimal("50.00"),
            percentageUsed = 25.0
        )

        val user = User(
            id = userId,
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )

        // When
        val result = budgetMapper.toEntity(budgetDTO, user)

        // Then
        assertNotNull(result)
        assertEquals(budgetId, result.id)
        assertEquals("Entertainment Budget", result.name)
        assertEquals(BigDecimal("200.00"), result.amount)
        assertEquals(BudgetPeriod.WEEKLY, result.period)
        assertEquals("Entertainment", result.category)
        assertEquals(LocalDate.now(), result.startDate)
        assertEquals(LocalDate.now().plusWeeks(1), result.endDate)
        assertEquals(user, result.user)
        assertNotNull(result.createdAt)
    }

    @Test
    fun `toEntity should generate new UUID when DTO id is null`() {
        // Given
        val budgetDTO = BudgetDTO(
            id = null,
            name = "Test Budget",
            amount = BigDecimal("100.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusMonths(1),
            userId = UUID.randomUUID()
        )

        val user = User(
            id = UUID.randomUUID(),
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )

        // When
        val result = budgetMapper.toEntity(budgetDTO, user)

        // Then
        assertNotNull(result.id)
        assertNotEquals(UUID(0, 0), result.id)
    }

    @Test
    fun `toDTO should handle null end date`() {
        // Given
        val user = User(
            id = UUID.randomUUID(),
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )
        
        val budget = Budget(
            id = UUID.randomUUID(),
            name = "Ongoing Budget",
            amount = BigDecimal("1000.00"),
            period = BudgetPeriod.MONTHLY,
            category = "General",
            startDate = LocalDate.now(),
            endDate = null,
            user = user,
            createdAt = LocalDateTime.now()
        )

        // When
        val result = budgetMapper.toDTO(budget)

        // Then
        assertNull(result.endDate)
    }

    @Test
    fun `toEntity should handle null end date in DTO`() {
        // Given
        val budgetDTO = BudgetDTO(
            id = UUID.randomUUID(),
            name = "Ongoing Budget",
            amount = BigDecimal("1000.00"),
            period = BudgetPeriod.MONTHLY,
            category = "General",
            startDate = LocalDate.now(),
            endDate = null,
            userId = UUID.randomUUID()
        )

        val user = User(
            id = UUID.randomUUID(),
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )

        // When
        val result = budgetMapper.toEntity(budgetDTO, user)

        // Then
        assertNull(result.endDate)
    }

    @Test
    fun `toDTO should handle null category`() {
        // Given
        val user = User(
            id = UUID.randomUUID(),
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )
        
        val budget = Budget(
            id = UUID.randomUUID(),
            name = "General Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = null,
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusMonths(1),
            user = user,
            createdAt = LocalDateTime.now()
        )

        // When
        val result = budgetMapper.toDTO(budget)

        // Then
        assertNull(result.category)
    }

    @Test
    fun `updateEntityFromDTO should update entity fields correctly`() {
        // Given
        val existingBudget = Budget(
            id = UUID.randomUUID(),
            name = "Old Budget",
            amount = BigDecimal("300.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Old Category",
            startDate = LocalDate.now().minusMonths(1),
            endDate = LocalDate.now(),
            user = User(
                id = UUID.randomUUID(),
                email = "test@example.com",
                passwordHash = "encoded",
                name = "Test User",
                createdAt = LocalDateTime.now(),
                isActive = true
            ),
            createdAt = LocalDateTime.now()
        )

        val updateDTO = BudgetDTO(
            id = existingBudget.id,
            name = "Updated Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.WEEKLY,
            category = "New Category",
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusWeeks(2),
            userId = existingBudget.user.id
        )

        // When
        val result = budgetMapper.updateEntityFromDTO(existingBudget, updateDTO)

        // Then
        assertEquals(existingBudget.id, result.id)
        assertEquals("Updated Budget", result.name)
        assertEquals(BigDecimal("500.00"), result.amount)
        assertEquals(BudgetPeriod.WEEKLY, result.period)
        assertEquals("New Category", result.category)
        assertEquals(LocalDate.now(), result.startDate)
        assertEquals(LocalDate.now().plusWeeks(2), result.endDate)
        assertEquals(existingBudget.user, result.user)
        assertEquals(existingBudget.createdAt, result.createdAt)
    }

    @Test
    fun `toDTO should include current spending when provided`() {
        // Given
        val user = User(
            id = UUID.randomUUID(),
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )
        
        val budget = Budget(
            id = UUID.randomUUID(),
            name = "Test Budget",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusMonths(1),
            user = user,
            createdAt = LocalDateTime.now()
        )

        val currentSpent = BigDecimal("250.00")
        val percentageUsed = 50.0

        // When
        val result = budgetMapper.toDTO(budget, currentSpent)

        // Then
        assertEquals(currentSpent, result.currentSpent)
        assertEquals(percentageUsed, result.percentageUsed)
    }

    @Test
    fun `toDTO should calculate percentage correctly`() {
        // Given
        val user = User(
            id = UUID.randomUUID(),
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )
        
        val budget = Budget(
            id = UUID.randomUUID(),
            name = "Test Budget",
            amount = BigDecimal("400.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Test",
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusMonths(1),
            user = user,
            createdAt = LocalDateTime.now()
        )

        // Test 75% usage
        val result1 = budgetMapper.toDTO(budget, BigDecimal("300.00"))
        assertEquals(75.0, result1.percentageUsed)

        // Test 100% usage
        val result2 = budgetMapper.toDTO(budget, BigDecimal("400.00"))
        assertEquals(100.0, result2.percentageUsed)

        // Test >100% usage
        val result3 = budgetMapper.toDTO(budget, BigDecimal("500.00"))
        assertEquals(125.0, result3.percentageUsed)

        // Test 0% usage
        val result4 = budgetMapper.toDTO(budget, BigDecimal.ZERO)
        assertEquals(0.0, result4.percentageUsed)
    }

    @Test
    fun `toDTOList should map list of entities with spending`() {
        // Given
        val user = User(
            id = UUID.randomUUID(),
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )
        
        val budgets = listOf(
            Budget(
                id = UUID.randomUUID(),
                name = "Budget 1",
                amount = BigDecimal("100.00"),
                period = BudgetPeriod.MONTHLY,
                category = "Cat1",
                startDate = LocalDate.now(),
                endDate = LocalDate.now().plusMonths(1),
                user = user,
                createdAt = LocalDateTime.now()
            ),
            Budget(
                id = UUID.randomUUID(),
                name = "Budget 2",
                amount = BigDecimal("200.00"),
                period = BudgetPeriod.WEEKLY,
                category = "Cat2",
                startDate = LocalDate.now(),
                endDate = LocalDate.now().plusWeeks(1),
                user = user,
                createdAt = LocalDateTime.now()
            )
        )

        val spendingMap = mapOf(
            budgets[0].id to BigDecimal("50.00"),
            budgets[1].id to BigDecimal("100.00")
        )

        // When
        val result = budgetMapper.toDTOList(budgets, spendingMap)

        // Then
        assertEquals(2, result.size)
        assertEquals(50.0, result[0].percentageUsed) // 50/100 = 50%
        assertEquals(50.0, result[1].percentageUsed) // 100/200 = 50%
        assertEquals(BigDecimal("50.00"), result[0].currentSpent)
        assertEquals(BigDecimal("100.00"), result[1].currentSpent)
    }
}