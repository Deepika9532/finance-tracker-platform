package com.finance.tracker.infrastructure.persistence

import com.finance.tracker.dto.TransactionFilter
import com.finance.tracker.enums.TransactionType
import com.finance.tracker.model.Transaction
import com.finance.tracker.model.User
import com.finance.tracker.repository.TransactionRepository
import jakarta.persistence.EntityManager
import jakarta.persistence.TypedQuery
import jakarta.persistence.criteria.*
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.ArgumentMatchers.anyString
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.domain.Specification
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*
import org.mockito.kotlin.any
import org.mockito.kotlin.eq

@ExtendWith(MockitoExtension::class)
class TransactionRepositoryImplTest {

    @Mock
    private lateinit var entityManager: EntityManager

    @Mock
    private lateinit var criteriaBuilder: CriteriaBuilder

    @Mock
    private lateinit var criteriaQuery: CriteriaQuery<Transaction>

    @Mock
    private lateinit var typedQuery: TypedQuery<Transaction>

    @Mock
    private lateinit var root: Root<Transaction>

    @Mock
    private lateinit var predicate: Predicate

    @InjectMocks
    private lateinit var repositoryImpl: TransactionRepositoryImpl

    private lateinit var userId: UUID
    private lateinit var user: User
    private lateinit var transactions: List<Transaction>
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

        transactions = listOf(
            Transaction(
                id = UUID.randomUUID(),
                amount = BigDecimal("100.00"),
                type = TransactionType.EXPENSE,
                category = "Groceries",
                description = "Weekly groceries",
                date = LocalDate.now().minusDays(1),
                user = user,
                createdAt = LocalDateTime.now()
            ),
            Transaction(
                id = UUID.randomUUID(),
                amount = BigDecimal("2000.00"),
                type = TransactionType.INCOME,
                category = "Salary",
                description = "Monthly salary",
                date = LocalDate.now(),
                user = user,
                createdAt = LocalDateTime.now()
            )
        )

        pageable = PageRequest.of(0, 10)
    }

    @Test
    fun `findByUserIdWithFilter should return transactions with user filter`() {
        // Given
        `when`(entityManager.criteriaBuilder).thenReturn(criteriaBuilder)
        `when`(criteriaBuilder.createQuery(Transaction::class.java)).thenReturn(criteriaQuery)
        `when`(criteriaQuery.from(Transaction::class.java)).thenReturn(root)
        `when`(criteriaBuilder.equal(any<Expression<UUID>>(), eq(userId))).thenReturn(predicate)
        `when`(criteriaQuery.where(predicate)).thenReturn(criteriaQuery)
        `when`(entityManager.createQuery(criteriaQuery)).thenReturn(typedQuery)
        `when`(typedQuery.resultList).thenReturn(transactions)

        // When
        val result = repositoryImpl.findByUserIdWithFilter(userId, null)

        // Then
        assertNotNull(result)
        assertEquals(2, result.size)
        
        verify(entityManager).createQuery(criteriaQuery)
        verify(criteriaBuilder).equal(any<Expression<UUID>>(), eq(userId))
    }

    @Test
    fun `findByUserIdWithFilter should apply date filter`() {
        // Given
        val filter = TransactionFilter(
            startDate = LocalDate.now().minusDays(7),
            endDate = LocalDate.now(),
            categories = null,
            minAmount = null,
            maxAmount = null
        )

        `when`(entityManager.criteriaBuilder).thenReturn(criteriaBuilder)
        `when`(criteriaBuilder.createQuery(Transaction::class.java)).thenReturn(criteriaQuery)
        `when`(criteriaQuery.from(Transaction::class.java)).thenReturn(root)
        `when`(criteriaBuilder.equal(any<Expression<UUID>>(), eq(userId))).thenReturn(predicate)
        `when`(criteriaBuilder.between(any<Expression<LocalDate>>(), any(), any())).thenReturn(predicate)
        `when`(criteriaBuilder.and(any(), any())).thenReturn(predicate)
        `when`(criteriaQuery.where(predicate)).thenReturn(criteriaQuery)
        `when`(entityManager.createQuery(criteriaQuery)).thenReturn(typedQuery)
        `when`(typedQuery.resultList).thenReturn(listOf(transactions[0]))

        // When
        val result = repositoryImpl.findByUserIdWithFilter(userId, filter)

        // Then
        assertNotNull(result)
        assertEquals(1, result.size)
        
        verify(criteriaBuilder).between(any<Expression<LocalDate>>(), eq(filter.startDate), eq(filter.endDate))
    }

    @Test
    fun `findByUserIdWithFilter should apply category filter`() {
        // Given
        val filter = TransactionFilter(
            startDate = null,
            endDate = null,
            categories = listOf("Groceries", "Entertainment"),
            minAmount = null,
            maxAmount = null
        )

        `when`(entityManager.criteriaBuilder).thenReturn(criteriaBuilder)
        `when`(criteriaBuilder.createQuery(Transaction::class.java)).thenReturn(criteriaQuery)
        `when`(criteriaQuery.from(Transaction::class.java)).thenReturn(root)
        `when`(criteriaBuilder.equal(any<Expression<UUID>>(), eq(userId))).thenReturn(predicate)
        `when`(criteriaBuilder.`in`(any<Expression<String>>())).thenReturn(mock(CriteriaBuilder.In::class.java))
        `when`(criteriaBuilder.and(any(), any())).thenReturn(predicate)
        `when`(criteriaQuery.where(predicate)).thenReturn(criteriaQuery)
        `when`(entityManager.createQuery(criteriaQuery)).thenReturn(typedQuery)
        `when`(typedQuery.resultList).thenReturn(listOf(transactions[0]))

        // When
        val result = repositoryImpl.findByUserIdWithFilter(userId, filter)

        // Then
        assertNotNull(result)
        assertEquals(1, result.size)
        
        verify(criteriaBuilder).`in`(any<Expression<String>>())
    }

    @Test
    fun `findByUserIdWithFilter should apply amount filter`() {
        // Given
        val filter = TransactionFilter(
            startDate = null,
            endDate = null,
            categories = null,
            minAmount = BigDecimal("50.00"),
            maxAmount = BigDecimal("150.00")
        )

        `when`(entityManager.criteriaBuilder).thenReturn(criteriaBuilder)
        `when`(criteriaBuilder.createQuery(Transaction::class.java)).thenReturn(criteriaQuery)
        `when`(criteriaQuery.from(Transaction::class.java)).thenReturn(root)
        `when`(criteriaBuilder.equal(any<Expression<UUID>>(), eq(userId))).thenReturn(predicate)
        `when`(criteriaBuilder.between(any<Expression<BigDecimal>>(), any(), any())).thenReturn(predicate)
        `when`(criteriaBuilder.and(any(), any())).thenReturn(predicate)
        `when`(criteriaQuery.where(predicate)).thenReturn(criteriaQuery)
        `when`(entityManager.createQuery(criteriaQuery)).thenReturn(typedQuery)
        `when`(typedQuery.resultList).thenReturn(listOf(transactions[0]))

        // When
        val result = repositoryImpl.findByUserIdWithFilter(userId, filter)

        // Then
        assertNotNull(result)
        assertEquals(1, result.size)
        
        verify(criteriaBuilder).between(any<Expression<BigDecimal>>(), eq(filter.minAmount), eq(filter.maxAmount))
    }

    @Test
    fun `calculateTotalAmountByTypeAndPeriod should return correct sum`() {
        // Given
        val startDate = LocalDate.now().minusMonths(1)
        val endDate = LocalDate.now()
        
        `when`(entityManager.criteriaBuilder).thenReturn(criteriaBuilder)
        `when`(criteriaBuilder.createQuery(BigDecimal::class.java)).thenReturn(mock(CriteriaQuery::class.java) as CriteriaQuery<BigDecimal>)
        `when`(criteriaBuilder.sum(any<Expression<BigDecimal>>())).thenReturn(mock(Expression::class.java) as Expression<BigDecimal>)
        `when`(entityManager.createQuery(any(CriteriaQuery::class.java))).thenReturn(mock(TypedQuery::class.java) as TypedQuery<BigDecimal>)
        `when`((entityManager.createQuery(any(CriteriaQuery::class.java)) as TypedQuery<BigDecimal>).singleResult).thenReturn(BigDecimal("1500.00"))

        // When
        val result = repositoryImpl.calculateTotalAmountByTypeAndPeriod(
            userId, TransactionType.EXPENSE, startDate, endDate
        )

        // Then
        assertEquals(BigDecimal("1500.00"), result)
    }

    @Test
    fun `calculateTotalAmountByTypeAndPeriod should return zero when no results`() {
        // Given
        val startDate = LocalDate.now().minusMonths(1)
        val endDate = LocalDate.now()
        
        `when`(entityManager.criteriaBuilder).thenReturn(criteriaBuilder)
        `when`(criteriaBuilder.createQuery(BigDecimal::class.java)).thenReturn(mock(CriteriaQuery::class.java) as CriteriaQuery<BigDecimal>)
        `when`(criteriaBuilder.sum(any<Expression<BigDecimal>>())).thenReturn(mock(Expression::class.java) as Expression<BigDecimal>)
        `when`(entityManager.createQuery(any(CriteriaQuery::class.java))).thenReturn(mock(TypedQuery::class.java) as TypedQuery<BigDecimal>)
        `when`((entityManager.createQuery(any(CriteriaQuery::class.java)) as TypedQuery<BigDecimal>).singleResult).thenReturn(null)

        // When
        val result = repositoryImpl.calculateTotalAmountByTypeAndPeriod(
            userId, TransactionType.EXPENSE, startDate, endDate
        )

        // Then
        assertEquals(BigDecimal.ZERO, result)
    }

    @Test
    fun `findBySpecification should return page of transactions`() {
        // Given
        val specification = mock(Specification::class.java) as Specification<Transaction>
        val page = PageImpl(transactions, pageable, transactions.size.toLong())
        
        val transactionRepository = mock(TransactionRepository::class.java)
        repositoryImpl.transactionRepository = transactionRepository
        
        `when`(transactionRepository.findAll(eq(specification), eq(pageable))).thenReturn(page)

        // When
        val result = repositoryImpl.findBySpecification(specification, pageable)

        // Then
        assertNotNull(result)
        assertEquals(2, result.content.size)
        assertEquals(transactions.size.toLong(), result.totalElements)
        
        verify(transactionRepository).findAll(specification, pageable)
    }

    @Test
    fun `getCategorySpending should return map of category to amount`() {
        // Given
        val startDate = LocalDate.now().minusMonths(1)
        val endDate = LocalDate.now()
        
        val queryResult = listOf(
            arrayOf("Groceries", BigDecimal("500.00")),
            arrayOf("Entertainment", BigDecimal("300.00"))
        )
        
        val typedQuery = mock(TypedQuery::class.java) as TypedQuery<Array<Any>>
        `when`(entityManager.createQuery(anyString(), eq(Array<Any>::class.java))).thenReturn(typedQuery)
        `when`(typedQuery.resultList).thenReturn(queryResult)

        // When
        val result = repositoryImpl.getCategorySpending(userId, startDate, endDate)

        // Then
        assertNotNull(result)
        assertEquals(2, result.size)
        assertEquals(BigDecimal("500.00"), result["Groceries"])
        assertEquals(BigDecimal("300.00"), result["Entertainment"])
        
        verify(entityManager).createQuery(anyString(), eq(Array<Any>::class.java))
    }

    @Test
    fun `getMonthlySummary should return list of monthly totals`() {
        // Given
        val months = 6
        val queryResult = listOf(
            arrayOf("2024-01", BigDecimal("500.00"), BigDecimal("300.00")),
            arrayOf("2024-02", BigDecimal("520.00"), BigDecimal("350.00"))
        )
        
        val typedQuery = mock(TypedQuery::class.java) as TypedQuery<Array<Any>>
        `when`(entityManager.createQuery(anyString(), eq(Array<Any>::class.java))).thenReturn(typedQuery)
        `when`(typedQuery.resultList).thenReturn(queryResult)

        // When
        val result = repositoryImpl.getMonthlySummary(userId, months)

        // Then
        assertNotNull(result)
        assertEquals(2, result.size)
        assertEquals("2024-01", result[0].month)
        assertEquals(BigDecimal("500.00"), result[0].income)
        assertEquals(BigDecimal("300.00"), result[0].expenses)
    }

    @Test
    fun `countByUserIdAndPeriod should return correct count`() {
        // Given
        val startDate = LocalDate.now().minusMonths(1)
        val endDate = LocalDate.now()
        
        `when`(entityManager.criteriaBuilder).thenReturn(criteriaBuilder)
        `when`(criteriaBuilder.createQuery(Long::class.java)).thenReturn(mock(CriteriaQuery::class.java) as CriteriaQuery<Long>)
        `when`(criteriaBuilder.count(any<Expression<*>>())).thenReturn(mock(Expression::class.java) as Expression<Long>)
        `when`(entityManager.createQuery(any(CriteriaQuery::class.java))).thenReturn(mock(TypedQuery::class.java) as TypedQuery<Long>)
        `when`((entityManager.createQuery(any(CriteriaQuery::class.java)) as TypedQuery<Long>).singleResult).thenReturn(5L)

        // When
        val result = repositoryImpl.countByUserIdAndPeriod(userId, startDate, endDate)

        // Then
        assertEquals(5L, result)
    }
}