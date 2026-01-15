package com.finance.tracker.service.transactions

import com.finance.tracker.dto.TransactionDTO
import com.finance.tracker.enums.TransactionType
import com.finance.tracker.model.Transaction
import com.finance.tracker.model.User
import com.finance.tracker.repository.TransactionRepository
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
class AddTransactionServiceTest {

    @Mock
    private lateinit var transactionRepository: TransactionRepository

    @Mock
    private lateinit var userRepository: UserRepository

    @InjectMocks
    private lateinit var addTransactionService: AddTransactionService

    private lateinit var transactionDTO: TransactionDTO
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

        transactionDTO = TransactionDTO(
            id = null,
            amount = BigDecimal("150.50"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = "Weekly groceries",
            date = LocalDate.now(),
            userId = userId
        )
    }

    @Test
    fun `addTransaction should save transaction when user exists`() {
        // Given
        whenever(userRepository.findById(userId)).thenReturn(Optional.of(user))
        
        val savedTransaction = Transaction(
            id = UUID.randomUUID(),
            amount = transactionDTO.amount,
            type = transactionDTO.type,
            category = transactionDTO.category,
            description = transactionDTO.description,
            date = transactionDTO.date,
            user = user,
            createdAt = LocalDateTime.now()
        )

        whenever(transactionRepository.save(any(Transaction::class.java))).thenReturn(savedTransaction)

        // When
        val result = addTransactionService.addTransaction(transactionDTO)

        // Then
        assertNotNull(result)
        assertEquals(transactionDTO.amount, result.amount)
        assertEquals(transactionDTO.category, result.category)
        assertEquals(transactionDTO.description, result.description)
        assertEquals(userId, result.userId)
        
        verify(userRepository).findById(userId)
        verify(transactionRepository).save(any(Transaction::class.java))
    }

    @Test
    fun `addTransaction should throw exception when user not found`() {
        // Given
        whenever(userRepository.findById(userId)).thenReturn(Optional.empty())

        // When & Then
        assertThrows(NoSuchElementException::class.java) {
            addTransactionService.addTransaction(transactionDTO)
        }
        
        verify(userRepository).findById(userId)
        verify(transactionRepository, never()).save(any(Transaction::class.java))
    }

    @Test
    fun `addTransaction should handle income transaction`() {
        // Given
        transactionDTO = transactionDTO.copy(
            type = TransactionType.INCOME,
            amount = BigDecimal("2000.00"),
            category = "Salary",
            description = "Monthly salary"
        )

        whenever(userRepository.findById(userId)).thenReturn(Optional.of(user))
        
        val savedTransaction = Transaction(
            id = UUID.randomUUID(),
            amount = transactionDTO.amount,
            type = transactionDTO.type,
            category = transactionDTO.category,
            description = transactionDTO.description,
            date = transactionDTO.date,
            user = user,
            createdAt = LocalDateTime.now()
        )

        whenever(transactionRepository.save(any(Transaction::class.java))).thenReturn(savedTransaction)

        // When
        val result = addTransactionService.addTransaction(transactionDTO)

        // Then
        assertEquals(TransactionType.INCOME, result.type)
        assertEquals(BigDecimal("2000.00"), result.amount)
        assertEquals("Salary", result.category)
    }

    @Test
    fun `addTransaction should handle transfer transaction`() {
        // Given
        transactionDTO = transactionDTO.copy(
            type = TransactionType.TRANSFER,
            amount = BigDecimal("500.00"),
            category = "Account Transfer",
            description = "Transfer to savings"
        )

        whenever(userRepository.findById(userId)).thenReturn(Optional.of(user))
        
        whenever(transactionRepository.save(any(Transaction::class.java))).thenAnswer { invocation ->
            val transaction = invocation.getArgument<Transaction>(0)
            assertEquals(TransactionType.TRANSFER, transaction.type)
            transaction.copy(id = UUID.randomUUID())
        }

        // When
        val result = addTransactionService.addTransaction(transactionDTO)

        // Then
        assertEquals(TransactionType.TRANSFER, result.type)
    }

    @Test
    fun `addTransaction should set current timestamp`() {
        // Given
        whenever(userRepository.findById(userId)).thenReturn(Optional.of(user))
        
        val now = LocalDateTime.now()
        whenever(transactionRepository.save(any(Transaction::class.java))).thenAnswer { invocation ->
            val transaction = invocation.getArgument<Transaction>(0)
            assertNotNull(transaction.createdAt)
            transaction.copy(id = UUID.randomUUID())
        }

        // When
        val result = addTransactionService.addTransaction(transactionDTO)

        // Then
        assertNotNull(result.id)
    }

    @Test
    fun `addTransaction should handle null category`() {
        // Given
        transactionDTO = transactionDTO.copy(category = null)
        
        whenever(userRepository.findById(userId)).thenReturn(Optional.of(user))
        
        whenever(transactionRepository.save(any(Transaction::class.java))).thenAnswer { invocation ->
            val transaction = invocation.getArgument<Transaction>(0)
            assertNull(transaction.category)
            transaction.copy(id = UUID.randomUUID())
        }

        // When
        val result = addTransactionService.addTransaction(transactionDTO)

        // Then
        assertNull(result.category)
    }

    @Test
    fun `addTransaction should handle future dates`() {
        // Given
        val futureDate = LocalDate.now().plusDays(30)
        transactionDTO = transactionDTO.copy(date = futureDate)
        
        whenever(userRepository.findById(userId)).thenReturn(Optional.of(user))
        
        whenever(transactionRepository.save(any(Transaction::class.java))).thenAnswer { invocation ->
            val transaction = invocation.getArgument<Transaction>(0)
            assertEquals(futureDate, transaction.date)
            transaction.copy(id = UUID.randomUUID())
        }

        // When
        val result = addTransactionService.addTransaction(transactionDTO)

        // Then
        assertEquals(futureDate, result.date)
    }

    @Test
    fun `addTransaction should handle large amounts`() {
        // Given
        transactionDTO = transactionDTO.copy(amount = BigDecimal("999999.99"))
        
        whenever(userRepository.findById(userId)).thenReturn(Optional.of(user))
        
        whenever(transactionRepository.save(any(Transaction::class.java))).thenAnswer { invocation ->
            val transaction = invocation.getArgument<Transaction>(0)
            assertEquals(BigDecimal("999999.99"), transaction.amount)
            transaction.copy(id = UUID.randomUUID())
        }

        // When
        val result = addTransactionService.addTransaction(transactionDTO)

        // Then
        assertEquals(BigDecimal("999999.99"), result.amount)
    }
}