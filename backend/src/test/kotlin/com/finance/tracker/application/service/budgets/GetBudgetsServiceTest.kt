package com.finance.tracker.service.budgets

import com.finance.tracker.dto.BudgetDTO
import com.finance.tracker.dto.BudgetStatusDTO
import com.finance.tracker.enums.BudgetPeriod
import com.finance.tracker.model.Budget
import com.finance.tracker.model.User
import com.finance.tracker.repository.BudgetRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.whenever

@ExtendWith(MockitoExtension::class)
class GetBudgetsServiceTest {

    @Mock
    private lateinit var budgetRepository: BudgetRepository

    @InjectMocks
    private lateinit var getBudgetsService: GetBudgetsService

    private lateinit var user: User
    private val userId = UUID.randomUUID()
    private lateinit var budgets: List<Budget>
    private lateinit var budgetDTOs: List<BudgetDTO>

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

        budgets = listOf(
            Budget(
                id = UUID.randomUUID(),
                name = "Groceries Budget",
                amount = BigDecimal("500.00"),
                period = BudgetPeriod.MONTHLY,
                category = "Groceries",
                startDate = LocalDate.now().minusDays(15),
                endDate = LocalDate.now().plusDays(15),
                user = user,
                createdAt = LocalDateTime.now()
            ),
            Budget(
                id = UUID.randomUUID(),
                name = "Entertainment Budget",
                amount = BigDecimal("200.00"),
                period = BudgetPeriod.WEEKLY,
                category = "Entertainment",
                startDate = LocalDate.now().minusDays(3),
                endDate = LocalDate.now().plusDays(4),
                user = user,
                createdAt = LocalDateTime.now()
            ),
            Budget(
                id = UUID.randomUUID(),
                name = "Transportation Budget",
                amount = BigDecimal("150.00"),
                period = BudgetPeriod.MONTHLY,
                category = "Transportation",
                startDate = LocalDate.now().minusDays(10),
                endDate = null, // No end date - ongoing budget
                user = user,
                createdAt = LocalDateTime.now()
            )
        )

        budgetDTOs = budgets.map { 
            BudgetDTO(
                id = it.id,
                name = it.name,
                amount = it.amount,
                period = it.period,
                category = it.category,
                startDate = it.startDate,
                endDate = it.endDate,
                userId = it.user.id,
                createdAt = it.createdAt,
                currentSpent = BigDecimal.ZERO,
                percentageUsed = 0.0
            )
        }
    }

    @Test
    fun `getBudgets should return budgets for user`() {
        // Given
        val pageable = PageRequest.of(0, 10)
        val page = PageImpl(budgets, pageable, budgets.size.toLong())
        
        whenever(budgetRepository.findByUserId(eq(userId), any<Pageable>())).thenReturn(page)

        // When
        val result = getBudgetsService.getBudgets(userId, pageable)

        // Then
        assertNotNull(result)
        assertEquals(3, result.content.size)
        
        verify(budgetRepository).findByUserId(eq(userId), eq(pageable))
    }

    @Test
    fun `getBudgets should calculate current spending for budgets`() {
        // Given
        val groceryBudget = budgets[0]
        val currentSpent = BigDecimal("350.00")
        val percentageUsed = 70.0
        
        whenever(budgetRepository.findByUserId(eq(userId), any<Pageable>()))
            .thenReturn(PageImpl(listOf(groceryBudget)))
        whenever(budgetRepository.calculateCurrentSpent(groceryBudget.id)).thenReturn(currentSpent)

        // When
        val result = getBudgetsService.getBudgets(userId, PageRequest.of(0, 10))

        // Then
        assertNotNull(result)
        val budgetDTO = result.content.first()
        
        assertEquals(currentSpent, budgetDTO.currentSpent)
        assertEquals(percentageUsed, budgetDTO.percentageUsed)
        
        verify(budgetRepository).calculateCurrentSpent(groceryBudget.id)
    }

    @Test
    fun `getBudgets should handle budgets with no end date`() {
        // Given
        val ongoingBudget = budgets[2] // Transportation budget with no end date
        
        whenever(budgetRepository.findByUserId(eq(userId), any<Pageable>()))
            .thenReturn(PageImpl(listOf(ongoingBudget)))
        whenever(budgetRepository.calculateCurrentSpent(ongoingBudget.id)).thenReturn(BigDecimal("75.00"))

        // When
        val result = getBudgetsService.getBudgets(userId, PageRequest.of(0, 10))

        // Then
        assertNotNull(result)
        val budgetDTO = result.content.first()
        
        assertNull(budgetDTO.endDate)
        assertEquals(BigDecimal("75.00"), budgetDTO.currentSpent)
        assertEquals(50.0, budgetDTO.percentageUsed) // 75/150 = 50%
    }

    @Test
    fun `getBudgets should handle empty result`() {
        // Given
        val emptyPage = PageImpl<Budget>(emptyList(), PageRequest.of(0, 10), 0)
        
        whenever(budgetRepository.findByUserId(eq(userId), any<Pageable>())).thenReturn(emptyPage)

        // When
        val result = getBudgetsService.getBudgets(userId, PageRequest.of(0, 10))

        // Then
        assertNotNull(result)
        assertTrue(result.content.isEmpty())
        assertEquals(0, result.totalElements)
        
        verify(budgetRepository, never()).calculateCurrentSpent(any())
    }

    @Test
    fun `getBudgets should handle pagination correctly`() {
        // Given
        val pageable = PageRequest.of(0, 2) // First page, 2 items per page
        val firstPageBudgets = budgets.take(2)
        val page = PageImpl(firstPageBudgets, pageable, budgets.size.toLong())
        
        whenever(budgetRepository.findByUserId(eq(userId), eq(pageable))).thenReturn(page)
        whenever(budgetRepository.calculateCurrentSpent(any())).thenReturn(BigDecimal.ZERO)

        // When
        val result = getBudgetsService.getBudgets(userId, pageable)

        // Then
        assertNotNull(result)
        assertEquals(2, result.content.size)
        assertEquals(3, result.totalElements)
        assertEquals(2, result.totalPages)
        assertEquals(0, result.number)
        
        verify(budgetRepository, times(2)).calculateCurrentSpent(any())
    }

    @Test
    fun `getBudgets should handle budgets with zero spending`() {
        // Given
        val zeroSpendingBudget = budgets[0]
        
        whenever(budgetRepository.findByUserId(eq(userId), any<Pageable>()))
            .thenReturn(PageImpl(listOf(zeroSpendingBudget)))
        whenever(budgetRepository.calculateCurrentSpent(zeroSpendingBudget.id)).thenReturn(BigDecimal.ZERO)

        // When
        val result = getBudgetsService.getBudgets(userId, PageRequest.of(0, 10))

        // Then
        assertNotNull(result)
        val budgetDTO = result.content.first()
        
        assertEquals(BigDecimal.ZERO, budgetDTO.currentSpent)
        assertEquals(0.0, budgetDTO.percentageUsed)
    }

    @Test
    fun `getBudgets should handle budgets exceeded 100 percent`() {
        // Given
        val exceededBudget = budgets[0]
        val currentSpent = BigDecimal("600.00") // Exceeds budget of 500.00
        
        whenever(budgetRepository.findByUserId(eq(userId), any<Pageable>()))
            .thenReturn(PageImpl(listOf(exceededBudget)))
        whenever(budgetRepository.calculateCurrentSpent(exceededBudget.id)).thenReturn(currentSpent)

        // When
        val result = getBudgetsService.getBudgets(userId, PageRequest.of(0, 10))

        // Then
        assertNotNull(result)
        val budgetDTO = result.content.first()
        
        assertEquals(currentSpent, budgetDTO.currentSpent)
        assertEquals(120.0, budgetDTO.percentageUsed) // 600/500 = 120%
    }

    @Test
    fun `getBudgets should map entities to DTOs correctly`() {
        // Given
        val budget = budgets[0]
        
        whenever(budgetRepository.findByUserId(eq(userId), any<Pageable>()))
            .thenReturn(PageImpl(listOf(budget)))
        whenever(budgetRepository.calculateCurrentSpent(budget.id)).thenReturn(BigDecimal("350.00"))

        // When
        val result = getBudgetsService.getBudgets(userId, PageRequest.of(0, 10))

        // Then
        val dto = result.content.first()
        
        assertEquals(budget.id, dto.id)
        assertEquals(budget.name, dto.name)
        assertEquals(budget.amount, dto.amount)
        assertEquals(budget.period, dto.period)
        assertEquals(budget.category, dto.category)
        assertEquals(budget.startDate, dto.startDate)
        assertEquals(budget.endDate, dto.endDate)
        assertEquals(budget.user.id, dto.userId)
        assertEquals(budget.createdAt, dto.createdAt)
        assertEquals(BigDecimal("350.00"), dto.currentSpent)
        assertEquals(70.0, dto.percentageUsed)
    }

    @Test
    fun `getActiveBudgets should return only active budgets`() {
        // Given
        val activeDate = LocalDate.now()
        val activeBudgets = budgets.filter { 
            (it.endDate == null || it.endDate.isAfter(activeDate.minusDays(1))) &&
            it.startDate.isBefore(activeDate.plusDays(1))
        }
        
        whenever(budgetRepository.findActiveBudgetsByUserId(eq(userId), eq(activeDate), any<Pageable>()))
            .thenReturn(PageImpl(activeBudgets))
        whenever(budgetRepository.calculateCurrentSpent(any())).thenReturn(BigDecimal.ZERO)

        // When
        val result = getBudgetsService.getActiveBudgets(userId, activeDate, PageRequest.of(0, 10))

        // Then
        assertNotNull(result)
        assertEquals(3, result.content.size) // All budgets are active
        
        verify(budgetRepository).findActiveBudgetsByUserId(eq(userId), eq(activeDate), any<Pageable>())
    }

    @Test
    fun `getBudgetStatus should return budget with status`() {
        // Given
        val budgetId = budgets[0].id
        val currentSpent = BigDecimal("450.00")
        
        whenever(budgetRepository.findByIdAndUserId(budgetId, userId)).thenReturn(Optional.of(budgets[0]))
        whenever(budgetRepository.calculateCurrentSpent(budgetId)).thenReturn(currentSpent)

        // When
        val result = getBudgetsService.getBudgetStatus(userId, budgetId)

        // Then
        assertNotNull(result)
        assertEquals(budgetId, result.id)
        assertEquals(currentSpent, result.currentSpent)
        assertEquals(90.0, result.percentageUsed)
        
        val expectedStatus = when (result.percentageUsed) {
            in 0.0..70.0 -> "GOOD"
            in 70.0..90.0 -> "WARNING"
            else -> "EXCEEDED"
        }
        
        assertEquals(expectedStatus, result.status)
    }
}