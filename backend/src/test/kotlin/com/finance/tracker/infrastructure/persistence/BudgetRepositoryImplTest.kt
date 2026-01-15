package com.finance.tracker.infrastructure.persistence

import com.finance.tracker.enums.BudgetPeriod
import com.finance.tracker.model.Budget
import com.finance.tracker.model.User
import com.finance.tracker.repository.BudgetRepository
import jakarta.persistence.EntityManager
import jakarta.persistence.TypedQuery
import jakarta.persistence.criteria.*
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

@ExtendWith(MockitoExtension::class)
class BudgetRepositoryImplTest {

    @Mock
    private lateinit var entityManager: EntityManager

    @Mock
    private lateinit var criteriaBuilder: CriteriaBuilder

    @Mock
    private lateinit var criteriaQuery: CriteriaQuery<Budget>

    @Mock
    private lateinit var typedQuery: TypedQuery<Budget>

    @Mock
    private lateinit var root: Root<Budget>

    @Mock
    private lateinit var predicate: Predicate

    @InjectMocks
    private lateinit var repositoryImpl: BudgetRepositoryImpl

    private lateinit var userId: UUID
    private lateinit var user: User
    private lateinit var budgets: List<Budget>
    private lateinit var pageable: Pageable

    @BeforeEach
    fun setUp() {
        userId = UUID.randomUUID()
        user = User(
            id = userId,
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )

        budgets = listOf(
            Budget(
                id = UUID.randomUUID(),
                name = "Monthly Groceries",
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
                name = "Weekly Entertainment",
                amount = BigDecimal("200.00"),
                period = BudgetPeriod.WEEKLY,
                category = "Entertainment",
                startDate = LocalDate.now().minusDays(3),
                endDate = LocalDate.now().plusDays(4),
                user = user,
                createdAt = LocalDateTime.now()
            )
        )

        pageable = PageRequest.of(0, 10)
    }

    @Test
    fun `findActiveBudgetsByUserId should return active budgets`() {
        // Given
        val date = LocalDate.now()
        
        `when`(entityManager.criteriaBuilder).thenReturn(criteriaBuilder)
        `when`(criteriaBuilder.createQuery(Budget::class.java)).thenReturn(criteriaQuery)
        `when`(criteriaQuery.from(Budget::class.java)).thenReturn(root)
        `when`(criteriaBuilder.equal(any<Expression<UUID>>(), eq(userId))).thenReturn(predicate)
        `when`(criteriaBuilder.lessThanOrEqualTo(any<Expression<LocalDate>>(), eq(date))).thenReturn(predicate)
        `when`(criteriaBuilder.greaterThanOrEqualTo(any<Expression<LocalDate>>(), eq(date))).thenReturn(predicate)
        `when`(criteriaBuilder.isNull(any<Expression<LocalDate>>())).thenReturn(predicate)
        `when`(criteriaBuilder.or(any(), any())).thenReturn(predicate)
        `when`(criteriaBuilder.and(any(), any(), any())).thenReturn(predicate)
        `when`(criteriaQuery.where(any())).thenReturn(criteriaQuery)
        `when`(entityManager.createQuery(criteriaQuery)).thenReturn(typedQuery)
        `when`(typedQuery.resultList).thenReturn(budgets)

        // When
        val result = repositoryImpl.findActiveBudgetsByUserId(userId, date, pageable)

        // Then
        assertNotNull(result)
        assertEquals(2, result.content.size)
        
        verify(criteriaBuilder).lessThanOrEqualTo(any<Expression<LocalDate>>(), eq(date))
        verify(criteriaBuilder).greaterThanOrEqualTo(any<Expression<LocalDate>>(), eq(date))
    }

    @Test
    fun `existsByUserIdAndCategoryAndPeriodAndDateRange should return true when budget exists`() {
        // Given
        val category = "Groceries"
        val period = BudgetPeriod.MONTHLY
        val startDate = LocalDate.now()
        val endDate = LocalDate.now().plusMonths(1)
        
        `when`(entityManager.criteriaBuilder).thenReturn(criteriaBuilder)
        `when`(criteriaBuilder.createQuery(Long::class.java)).thenReturn(mock(CriteriaQuery::class.java) as CriteriaQuery<Long>)
        `when`(criteriaBuilder.count(any<Expression<*>>())).thenReturn(mock(Expression::class.java) as Expression<Long>)
        `when`(criteriaBuilder.equal(any<Expression<UUID>>(), eq(userId))).thenReturn(predicate)
        `when`(criteriaBuilder.equal(any<Expression<String>>(), eq(category))).thenReturn(predicate)
        `when`(criteriaBuilder.equal(any<Expression<BudgetPeriod>>(), eq(period))).thenReturn(predicate)
        `when`(criteriaBuilder.and(any(), any(), any(), any(), any())).thenReturn(predicate)
        `when`(entityManager.createQuery(any(CriteriaQuery::class.java))).thenReturn(mock(TypedQuery::class.java) as TypedQuery<Long>)
        `when`((entityManager.createQuery(any(CriteriaQuery::class.java)) as TypedQuery<Long>).singleResult).thenReturn(1L)

        // When
        val result = repositoryImpl.existsByUserIdAndCategoryAndPeriodAndDateRange(
            userId, category, period, startDate, endDate
        )

        // Then
        assertTrue(result)
    }

    @Test
    fun `existsByUserIdAndCategoryAndPeriodAndDateRange should handle null category`() {
        // Given
        val category: String? = null
        val period = BudgetPeriod.MONTHLY
        val startDate = LocalDate.now()
        val endDate = LocalDate.now().plusMonths(1)
        
        `when`(entityManager.criteriaBuilder).thenReturn(criteriaBuilder)
        `when`(criteriaBuilder.createQuery(Long::class.java)).thenReturn(mock(CriteriaQuery::class.java) as CriteriaQuery<Long>)
        `when`(criteriaBuilder.count(any<Expression<*>>())).thenReturn(mock(Expression::class.java) as Expression<Long>)
        `when`(criteriaBuilder.equal(any<Expression<UUID>>(), eq(userId))).thenReturn(predicate)
        `when`(criteriaBuilder.isNull(any<Expression<String>>())).thenReturn(predicate)
        `when`(criteriaBuilder.equal(any<Expression<BudgetPeriod>>(), eq(period))).thenReturn(predicate)
        `when`(criteriaBuilder.and(any(), any(), any(), any(), any())).thenReturn(predicate)
        `when`(entityManager.createQuery(any(CriteriaQuery::class.java))).thenReturn(mock(TypedQuery::class.java) as TypedQuery<Long>)
        `when`((entityManager.createQuery(any(CriteriaQuery::class.java)) as TypedQuery<Long>).singleResult).thenReturn(0L)

        // When
        val result = repositoryImpl.existsByUserIdAndCategoryAndPeriodAndDateRange(
            userId, category, period, startDate, endDate
        )

        // Then
        assertFalse(result)
        
        verify(criteriaBuilder).isNull(any<Expression<String>>())
    }

    @Test
    fun `existsByUserIdAndCategoryAndPeriodAndDateRange should handle null end date`() {
        // Given
        val category = "Groceries"
        val period = BudgetPeriod.MONTHLY
        val startDate = LocalDate.now()
        val endDate: LocalDate? = null
        
        `when`(entityManager.criteriaBuilder).thenReturn(criteriaBuilder)
        `when`(criteriaBuilder.createQuery(Long::class.java)).thenReturn(mock(CriteriaQuery::class.java) as CriteriaQuery<Long>)
        `when`(criteriaBuilder.count(any<Expression<*>>())).thenReturn(mock(Expression::class.java) as Expression<Long>)
        `when`(criteriaBuilder.equal(any<Expression<UUID>>(), eq(userId))).thenReturn(predicate)
        `when`(criteriaBuilder.equal(any<Expression<String>>(), eq(category))).thenReturn(predicate)
        `when`(criteriaBuilder.equal(any<Expression<BudgetPeriod>>(), eq(period))).thenReturn(predicate)
        `when`(criteriaBuilder.isNull(any<Expression<LocalDate>>())).thenReturn(predicate)
        `when`(criteriaBuilder.and(any(), any(), any(), any(), any())).thenReturn(predicate)
        `when`(entityManager.createQuery(any(CriteriaQuery::class.java))).thenReturn(mock(TypedQuery::class.java) as TypedQuery<Long>)
        `when`((entityManager.createQuery(any(CriteriaQuery::class.java)) as TypedQuery<Long>).singleResult).thenReturn(0L)

        // When
        val result = repositoryImpl.existsByUserIdAndCategoryAndPeriodAndDateRange(
            userId, category, period, startDate, endDate
        )

        // Then
        assertFalse(result)
        
        verify(criteriaBuilder).isNull(any<Expression<LocalDate>>())
    }

    @Test
    fun `calculateCurrentSpent should return sum of transactions`() {
        // Given
        val budgetId = UUID.randomUUID()
        
        `when`(entityManager.criteriaBuilder).thenReturn(criteriaBuilder)
        `when`(criteriaBuilder.createQuery(BigDecimal::class.java)).thenReturn(mock(CriteriaQuery::class.java) as CriteriaQuery<BigDecimal>)
        `when`(criteriaBuilder.sum(any<Expression<BigDecimal>>())).thenReturn(mock(Expression::class.java) as Expression<BigDecimal>)
        `when`(entityManager.createQuery(any(CriteriaQuery::class.java))).thenReturn(mock(TypedQuery::class.java) as TypedQuery<BigDecimal>)
        `when`((entityManager.createQuery(any(CriteriaQuery::class.java)) as TypedQuery<BigDecimal>).singleResult).thenReturn(BigDecimal("350.00"))

        // When
        val result = repositoryImpl.calculateCurrentSpent(budgetId)

        // Then
        assertEquals(BigDecimal("350.00"), result)
    }

    @Test
    fun `calculateCurrentSpent should return zero when no transactions`() {
        // Given
        val budgetId = UUID.randomUUID()
        
        `when`(entityManager.criteriaBuilder).thenReturn(criteriaBuilder)
        `when`(criteriaBuilder.createQuery(BigDecimal::class.java)).thenReturn(mock(CriteriaQuery::class.java) as CriteriaQuery<BigDecimal>)
        `when`(criteriaBuilder.sum(any<Expression<BigDecimal>>())).thenReturn(mock(Expression::class.java) as Expression<BigDecimal>)
        `when`(entityManager.createQuery(any(CriteriaQuery::class.java))).thenReturn(mock(TypedQuery::class.java) as TypedQuery<BigDecimal>)
        `when`((entityManager.createQuery(any(CriteriaQuery::class.java)) as TypedQuery<BigDecimal>).singleResult).thenReturn(null)

        // When
        val result = repositoryImpl.calculateCurrentSpent(budgetId)

        // Then
        assertEquals(BigDecimal.ZERO, result)
    }

    @Test
    fun `findByUserId should delegate to repository`() {
        // Given
        val budgetRepository = mock(BudgetRepository::class.java)
        repositoryImpl.budgetRepository = budgetRepository
        
        val page = PageImpl(budgets, pageable, budgets.size.toLong())
        `when`(budgetRepository.findByUserId(eq(userId), eq(pageable))).thenReturn(page)

        // When
        val result = repositoryImpl.findByUserId(userId, pageable)

        // Then
        assertNotNull(result)
        assertEquals(2, result.content.size)
        
        verify(budgetRepository).findByUserId(userId, pageable)
    }

    @Test
    fun `findByIdAndUserId should delegate to repository`() {
        // Given
        val budgetId = UUID.randomUUID()
        val budgetRepository = mock(BudgetRepository::class.java)
        repositoryImpl.budgetRepository = budgetRepository
        
        val budget = budgets[0]
        `when`(budgetRepository.findByIdAndUserId(budgetId, userId)).thenReturn(Optional.of(budget))

        // When
        val result = repositoryImpl.findByIdAndUserId(budgetId, userId)

        // Then
        assertTrue(result.isPresent)
        assertEquals(budget, result.get())
        
        verify(budgetRepository).findByIdAndUserId(budgetId, userId)
    }

    @Test
    fun `getTotalBudgetedAmount should return sum of budgets`() {
        // Given
        val date = LocalDate.now()
        
        `when`(entityManager.criteriaBuilder).thenReturn(criteriaBuilder)
        `when`(criteriaBuilder.createQuery(BigDecimal::class.java)).thenReturn(mock(CriteriaQuery::class.java) as CriteriaQuery<BigDecimal>)
        `when`(criteriaBuilder.sum(any<Expression<BigDecimal>>())).thenReturn(mock(Expression::class.java) as Expression<BigDecimal>)
        `when`(entityManager.createQuery(any(CriteriaQuery::class.java))).thenReturn(mock(TypedQuery::class.java) as TypedQuery<BigDecimal>)
        `when`((entityManager.createQuery(any(CriteriaQuery::class.java)) as TypedQuery<BigDecimal>).singleResult).thenReturn(BigDecimal("1500.00"))

        // When
        val result = repositoryImpl.getTotalBudgetedAmount(userId, date)

        // Then
        assertEquals(BigDecimal("1500.00"), result)
    }

    @Test
    fun `getTotalBudgetedAmount should return zero when no budgets`() {
        // Given
        val date = LocalDate.now()
        
        `when`(entityManager.criteriaBuilder).thenReturn(criteriaBuilder)
        `when`(criteriaBuilder.createQuery(BigDecimal::class.java)).thenReturn(mock(CriteriaQuery::class.java) as CriteriaQuery<BigDecimal>)
        `when`(criteriaBuilder.sum(any<Expression<BigDecimal>>())).thenReturn(mock(Expression::class.java) as Expression<BigDecimal>)
        `when`(entityManager.createQuery(any(CriteriaQuery::class.java))).thenReturn(mock(TypedQuery::class.java) as TypedQuery<BigDecimal>)
        `when`((entityManager.createQuery(any(CriteriaQuery::class.java)) as TypedQuery<BigDecimal>).singleResult).thenReturn(null)

        // When
        val result = repositoryImpl.getTotalBudgetedAmount(userId, date)

        // Then
        assertEquals(BigDecimal.ZERO, result)
    }

    @Test
    fun `getBudgetsByCategory should return map of category to amount`() {
        // Given
        val date = LocalDate.now()
        val queryResult = listOf(
            arrayOf("Groceries", BigDecimal("500.00")),
            arrayOf("Entertainment", BigDecimal("200.00"))
        )
        
        val typedQuery = mock(TypedQuery::class.java) as TypedQuery<Array<Any>>
        `when`(entityManager.createQuery(anyString(), eq(Array<Any>::class.java))).thenReturn(typedQuery)
        `when`(typedQuery.resultList).thenReturn(queryResult)

        // When
        val result = repositoryImpl.getBudgetsByCategory(userId, date)

        // Then
        assertNotNull(result)
        assertEquals(2, result.size)
        assertEquals(BigDecimal("500.00"), result["Groceries"])
        assertEquals(BigDecimal("200.00"), result["Entertainment"])
    }

    @Test
    fun `getBudgetTrend should return list of monthly budget totals`() {
        // Given
        val months = 6
        val queryResult = listOf(
            arrayOf("2024-01", BigDecimal("1500.00")),
            arrayOf("2024-02", BigDecimal("1600.00"))
        )
        
        val typedQuery = mock(TypedQuery::class.java) as TypedQuery<Array<Any>>
        `when`(entityManager.createQuery(anyString(), eq(Array<Any>::class.java))).thenReturn(typedQuery)
        `when`(typedQuery.resultList).thenReturn(queryResult)

        // When
        val result = repositoryImpl.getBudgetTrend(userId, months)

        // Then
        assertNotNull(result)
        assertEquals(2, result.size)
        assertEquals("2024-01", result[0].month)
        assertEquals(BigDecimal("1500.00"), result[0].amount)
    }
}