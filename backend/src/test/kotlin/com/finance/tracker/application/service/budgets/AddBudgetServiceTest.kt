package com.finance.tracker.service.budgets

import com.finance.tracker.dto.BudgetDTO
import com.finance.tracker.enums.BudgetPeriod
import com.finance.tracker.exception.BudgetConflictException
import com.finance.tracker.model.Budget
import com.finance.tracker.model.User
import com.finance.tracker.repository.BudgetRepository
import com.finance.tracker.repository.UserRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.jupiter.MockitoExtension
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever

@ExtendWith(MockitoExtension::class)
class AddBudgetServiceTest {

    @Mock
    private lateinit var budgetRepository: BudgetRepository

    @Mock
    private lateinit var userRepository: UserRepository

    @InjectMocks
    private lateinit var addBudgetService: AddBudgetService

    private lateinit var budgetDTO: BudgetDTO
    private lateinit var user: User
    private val userId = UUID.randomUUID()

    @BeforeEach
    fun setUp() {
        user = User(
            id = userId,
            email = "test@example.com",
            passwordHash = "encodedPassword",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )

        budgetDTO = BudgetDTO(
            id = null,
            name = "Monthly Groceries",
            amount = BigDecimal("500.00"),
            period = BudgetPeriod.MONTHLY,
            category = "Groceries",
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusMonths(1),
            userId = userId
        )
    }

    @Test
    fun `addBudget should save budget when no conflicts exist`() {
        // Given
        whenever(userRepository.findById(userId)).thenReturn(Optional.of(user))
        whenever(budgetRepository.existsByUserIdAndCategoryAndPeriodAndDateRange(
            userId, budgetDTO.category, budgetDTO.period, budgetDTO.startDate, budgetDTO.endDate
        )).thenReturn(false)

        val savedBudget = Budget(
            id = UUID.randomUUID(),
            name = budgetDTO.name,
            amount = budgetDTO.amount,
            period = budgetDTO.period,
            category = budgetDTO.category,
            startDate = budgetDTO.startDate,
            endDate = budgetDTO.endDate,
            user = user,
            createdAt = LocalDateTime.now()
        )

        whenever(budgetRepository.save(any(Budget::class.java))).thenReturn(savedBudget)

        // When
        val result = addBudgetService.addBudget(budgetDTO)

        // Then
        assertNotNull(result)
        assertEquals(budgetDTO.name, result.name)
        assertEquals(budgetDTO.amount, result.amount)
        assertEquals(budgetDTO.period, result.period)
        assertEquals(budgetDTO.category, result.category)
        assertEquals(userId, result.userId)
        
        verify(userRepository).findById(userId)
        verify(budgetRepository).existsByUserIdAndCategoryAndPeriodAndDateRange(
            userId, budgetDTO.category, budgetDTO.period, budgetDTO.startDate, budgetDTO.endDate
        )
        verify(budgetRepository).save(any(Budget::class.java))
    }

    @Test
    fun `addBudget should throw exception when budget conflicts exist`() {
        // Given
        whenever(userRepository.findById(userId)).thenReturn(Optional.of(user))
        whenever(budgetRepository.existsByUserIdAndCategoryAndPeriodAndDateRange(
            userId, budgetDTO.category, budgetDTO.period, budgetDTO.startDate, budgetDTO.endDate
        )).thenReturn(true)

        // When & Then
        assertThrows(BudgetConflictException::class.java) {
            addBudgetService.addBudget(budgetDTO)
        }
        
        verify(userRepository).findById(userId)
        verify(budgetRepository).existsByUserIdAndCategoryAndPeriodAndDateRange(
            userId, budgetDTO.category, budgetDTO.period, budgetDTO.startDate, budgetDTO.endDate
        )
        verify(budgetRepository, never()).save(any(Budget::class.java))
    }

    @Test
    fun `addBudget should throw exception when user not found`() {
        // Given
        whenever(userRepository.findById(userId)).thenReturn(Optional.empty())

        // When & Then
        assertThrows(NoSuchElementException::class.java) {
            addBudgetService.addBudget(budgetDTO)
        }
        
        verify(userRepository).findById(userId)
        verify(budgetRepository, never()).existsByUserIdAndCategoryAndPeriodAndDateRange(any(), any(), any(), any(), any())
        verify(budgetRepository, never()).save(any(Budget::class.java))
    }

    @Test
    fun `addBudget should handle weekly budget`() {
        // Given
        budgetDTO = budgetDTO.copy(
            name = "Weekly Entertainment",
            amount = BigDecimal("100.00"),
            period = BudgetPeriod.WEEKLY,
            category = "Entertainment",
            endDate = LocalDate.now().plusWeeks(1)
        )

        whenever(userRepository.findById(userId)).thenReturn(Optional.of(user))
        whenever(budgetRepository.existsByUserIdAndCategoryAndPeriodAndDateRange(
            userId, budgetDTO.category, budgetDTO.period, budgetDTO.startDate, budgetDTO.endDate
        )).thenReturn(false)

        whenever(budgetRepository.save(any(Budget::class.java))).thenAnswer { invocation ->
            val budget = invocation.getArgument<Budget>(0)
            assertEquals(BudgetPeriod.WEEKLY, budget.period)
            budget.copy(id = UUID.randomUUID())
        }

        // When
        val result = addBudgetService.addBudget(budgetDTO)

        // Then
        assertEquals(BudgetPeriod.WEEKLY, result.period)
        assertEquals("Weekly Entertainment", result.name)
    }

    @Test
    fun `addBudget should handle yearly budget`() {
        // Given
        budgetDTO = budgetDTO.copy(
            name = "Annual Vacation",
            amount = BigDecimal("3000.00"),
            period = BudgetPeriod.YEARLY,
            category = "Travel",
            endDate = LocalDate.now().plusYears(1)
        )

        whenever(userRepository.findById(userId)).thenReturn(Optional.of(user))
        whenever(budgetRepository.existsByUserIdAndCategoryAndPeriodAndDateRange(
            any(), any(), any(), any(), any()
        )).thenReturn(false)

        whenever(budgetRepository.save(any(Budget::class.java))).thenAnswer { invocation ->
            val budget = invocation.getArgument<Budget>(0)
            assertEquals(BudgetPeriod.YEARLY, budget.period)
            assertEquals(LocalDate.now().plusYears(1), budget.endDate)
            budget.copy(id = UUID.randomUUID())
        }

        // When
        val result = addBudgetService.addBudget(budgetDTO)

        // Then
        assertEquals(BudgetPeriod.YEARLY, result.period)
        assertEquals(BigDecimal("3000.00"), result.amount)
    }

    @Test
    fun `addBudget should handle unlimited end date`() {
        // Given
        budgetDTO = budgetDTO.copy(endDate = null)

        whenever(userRepository.findById(userId)).thenReturn(Optional.of(user))
        whenever(budgetRepository.existsByUserIdAndCategoryAndPeriodAndDateRange(
            eq(userId), eq(budgetDTO.category), eq(budgetDTO.period), eq(budgetDTO.startDate), eq(null)
        )).thenReturn(false)

        whenever(budgetRepository.save(any(Budget::class.java))).thenAnswer { invocation ->
            val budget = invocation.getArgument<Budget>(0)
            assertNull(budget.endDate)
            budget.copy(id = UUID.randomUUID())
        }

        // When
        val result = addBudgetService.addBudget(budgetDTO)

        // Then
        assertNull(result.endDate)
    }

    @Test
    fun `addBudget should set current timestamp`() {
        // Given
        whenever(userRepository.findById(userId)).thenReturn(Optional.of(user))
        whenever(budgetRepository.existsByUserIdAndCategoryAndPeriodAndDateRange(any(), any(), any(), any(), any()))
            .thenReturn(false)

        val now = LocalDateTime.now()
        whenever(budgetRepository.save(any(Budget::class.java))).thenAnswer { invocation ->
            val budget = invocation.getArgument<Budget>(0)
            assertNotNull(budget.createdAt)
            budget.copy(id = UUID.randomUUID(), createdAt = now)
        }

        // When
        val result = addBudgetService.addBudget(budgetDTO)

        // Then
        assertNotNull(result.id)
        assertEquals(now, result.createdAt)
    }

    @Test
    fun `addBudget should handle null category`() {
        // Given
        budgetDTO = budgetDTO.copy(category = null)

        whenever(userRepository.findById(userId)).thenReturn(Optional.of(user))
        whenever(budgetRepository.existsByUserIdAndCategoryAndPeriodAndDateRange(
            eq(userId), eq(null), eq(budgetDTO.period), eq(budgetDTO.startDate), eq(budgetDTO.endDate)
        )).thenReturn(false)

        whenever(budgetRepository.save(any(Budget::class.java))).thenAnswer { invocation ->
            val budget = invocation.getArgument<Budget>(0)
            assertNull(budget.category)
            budget.copy(id = UUID.randomUUID())
        }

        // When
        val result = addBudgetService.addBudget(budgetDTO)

        // Then
        assertNull(result.category)
    }

    @Test
    fun `addBudget should validate date range`() {
        // Given
        budgetDTO = budgetDTO.copy(
            startDate = LocalDate.now().plusDays(1),
            endDate = LocalDate.now() // End date before start date
        )

        whenever(userRepository.findById(userId)).thenReturn(Optional.of(user))

        // When & Then
        assertThrows(IllegalArgumentException::class.java) {
            addBudgetService.addBudget(budgetDTO)
        }
        
        verify(budgetRepository, never()).existsByUserIdAndCategoryAndPeriodAndDateRange(any(), any(), any(), any(), any())
        verify(budgetRepository, never()).save(any(Budget::class.java))
    }
}