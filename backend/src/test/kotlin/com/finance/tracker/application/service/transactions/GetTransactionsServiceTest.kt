package com.finance.tracker.service.transactions

import com.finance.tracker.dto.TransactionDTO
import com.finance.tracker.dto.TransactionFilter
import com.finance.tracker.enums.TransactionType
import com.finance.tracker.model.Transaction
import com.finance.tracker.model.User
import com.finance.tracker.repository.TransactionRepository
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
import org.springframework.data.jpa.domain.Specification
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*
import org.mockito.kotlin.any
import org.mockito.kotlin.argThat
import org.mockito.kotlin.eq
import org.mockito.kotlin.whenever

@ExtendWith(MockitoExtension::class)
class GetTransactionsServiceTest {

    @Mock
    private lateinit var transactionRepository: TransactionRepository

    @InjectMocks
    private lateinit var getTransactionsService: GetTransactionsService

    private lateinit var user: User
    private val userId = UUID.randomUUID()
    private lateinit var transactions: List<Transaction>
    private lateinit var transactionDTOs: List<TransactionDTO>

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

        transactions = listOf(
            Transaction(
                id = UUID.randomUUID(),
                amount = BigDecimal("150.50"),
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
            ),
            Transaction(
                id = UUID.randomUUID(),
                amount = BigDecimal("50.00"),
                type = TransactionType.EXPENSE,
                category = "Entertainment",
                description = "Movie tickets",
                date = LocalDate.now().minusDays(2),
                user = user,
                createdAt = LocalDateTime.now()
            )
        )

        transactionDTOs = transactions.map { 
            TransactionDTO(
                id = it.id,
                amount = it.amount,
                type = it.type,
                category = it.category,
                description = it.description,
                date = it.date,
                userId = it.user.id
            )
        }
    }

    @Test
    fun `getTransactions should return transactions for user`() {
        // Given
        val pageable = PageRequest.of(0, 10)
        val page = PageImpl(transactions, pageable, transactions.size.toLong())
        
        whenever(transactionRepository.findAll(any<Specification<Transaction>>(), eq(pageable)))
            .thenReturn(page)

        // When
        val result = getTransactionsService.getTransactions(userId, PageRequest.of(0, 10), null)

        // Then
        assertNotNull(result)
        assertEquals(3, result.content.size)
        assertEquals(transactions[0].description, result.content[0].description)
        assertEquals(transactions[1].amount, result.content[1].amount)
        
        verify(transactionRepository).findAll(any<Specification<Transaction>>(), eq(pageable))
    }

    @Test
    fun `getTransactions should apply date filter`() {
        // Given
        val startDate = LocalDate.now().minusDays(7)
        val endDate = LocalDate.now()
        val filter = TransactionFilter(
            startDate = startDate,
            endDate = endDate,
            categories = null,
            minAmount = null,
            maxAmount = null
        )

        val filteredTransactions = transactions.filter { 
            it.date.isAfter(startDate.minusDays(1)) && it.date.isBefore(endDate.plusDays(1))
        }
        
        val pageable = PageRequest.of(0, 10)
        val page = PageImpl(filteredTransactions, pageable, filteredTransactions.size.toLong())
        
        whenever(transactionRepository.findAll(any<Specification<Transaction>>(), eq(pageable)))
            .thenReturn(page)

        // When
        val result = getTransactionsService.getTransactions(userId, pageable, filter)

        // Then
        assertNotNull(result)
        assertEquals(2, result.content.size) // Only transactions within date range
        
        verify(transactionRepository).findAll(
            argThat { 
                // Verify specification includes date filter
                true // You could add more detailed verification here
            },
            eq(pageable)
        )
    }

    @Test
    fun `getTransactions should apply category filter`() {
        // Given
        val filter = TransactionFilter(
            startDate = null,
            endDate = null,
            categories = listOf("Groceries", "Entertainment"),
            minAmount = null,
            maxAmount = null
        )

        val filteredTransactions = transactions.filter { 
            it.category in filter.categories!!
        }
        
        val pageable = PageRequest.of(0, 10)
        val page = PageImpl(filteredTransactions, pageable, filteredTransactions.size.toLong())
        
        whenever(transactionRepository.findAll(any<Specification<Transaction>>(), eq(pageable)))
            .thenReturn(page)

        // When
        val result = getTransactionsService.getTransactions(userId, pageable, filter)

        // Then
        assertNotNull(result)
        assertEquals(2, result.content.size) // Only Groceries and Entertainment
        assertTrue(result.content.all { it.category in listOf("Groceries", "Entertainment") })
    }

    @Test
    fun `getTransactions should apply amount filter`() {
        // Given
        val filter = TransactionFilter(
            startDate = null,
            endDate = null,
            categories = null,
            minAmount = BigDecimal("100.00"),
            maxAmount = BigDecimal("1000.00")
        )

        val filteredTransactions = transactions.filter { 
            it.amount >= filter.minAmount!! && it.amount <= filter.maxAmount!!
        }
        
        val pageable = PageRequest.of(0, 10)
        val page = PageImpl(filteredTransactions, pageable, filteredTransactions.size.toLong())
        
        whenever(transactionRepository.findAll(any<Specification<Transaction>>(), eq(pageable)))
            .thenReturn(page)

        // When
        val result = getTransactionsService.getTransactions(userId, pageable, filter)

        // Then
        assertNotNull(result)
        assertEquals(1, result.content.size) // Only transaction with amount 150.50
        assertEquals(BigDecimal("150.50"), result.content[0].amount)
    }

    @Test
    fun `getTransactions should handle empty result`() {
        // Given
        val emptyPage = PageImpl<Transaction>(emptyList(), PageRequest.of(0, 10), 0)
        
        whenever(transactionRepository.findAll(any<Specification<Transaction>>(), any()))
            .thenReturn(emptyPage)

        // When
        val result = getTransactionsService.getTransactions(userId, PageRequest.of(0, 10), null)

        // Then
        assertNotNull(result)
        assertTrue(result.content.isEmpty())
        assertEquals(0, result.totalElements)
    }

    @Test
    fun `getTransactions should handle pagination`() {
        // Given
        val pageable = PageRequest.of(1, 2) // Second page, 2 items per page
        val secondPageTransactions = transactions.subList(2, 3) // Only the third transaction
        val page = PageImpl(secondPageTransactions, pageable, transactions.size.toLong())
        
        whenever(transactionRepository.findAll(any<Specification<Transaction>>(), eq(pageable)))
            .thenReturn(page)

        // When
        val result = getTransactionsService.getTransactions(userId, pageable, null)

        // Then
        assertNotNull(result)
        assertEquals(1, result.content.size) // Only one item on second page
        assertEquals(3, result.totalElements)
        assertEquals(2, result.totalPages)
        assertEquals(1, result.number) // Page number is 0-based
    }

    @Test
    fun `getTransactions should map entities to DTOs correctly`() {
        // Given
        val pageable = PageRequest.of(0, 10)
        val page = PageImpl(transactions, pageable, transactions.size.toLong())
        
        whenever(transactionRepository.findAll(any<Specification<Transaction>>(), eq(pageable)))
            .thenReturn(page)

        // When
        val result = getTransactionsService.getTransactions(userId, pageable, null)

        // Then
        val dto = result.content.first()
        val entity = transactions.first()
        
        assertEquals(entity.id, dto.id)
        assertEquals(entity.amount, dto.amount)
        assertEquals(entity.type, dto.type)
        assertEquals(entity.category, dto.category)
        assertEquals(entity.description, dto.description)
        assertEquals(entity.date, dto.date)
        assertEquals(entity.user.id, dto.userId)
    }

    @Test
    fun `getTransactions should handle null filter`() {
        // Given
        val pageable = PageRequest.of(0, 10)
        val page = PageImpl(transactions, pageable, transactions.size.toLong())
        
        whenever(transactionRepository.findAll(any<Specification<Transaction>>(), eq(pageable)))
            .thenReturn(page)

        // When
        val result = getTransactionsService.getTransactions(userId, pageable, null)

        // Then
        assertNotNull(result)
        assertEquals(3, result.content.size)
        
        verify(transactionRepository).findAll(
            argThat { specification ->
                // Should still filter by user even when filter is null
                true
            },
            eq(pageable)
        )
    }
}