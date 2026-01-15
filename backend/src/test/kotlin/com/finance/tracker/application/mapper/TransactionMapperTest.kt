package com.finance.tracker.mapper

import com.finance.tracker.dto.TransactionDTO
import com.finance.tracker.enums.TransactionType
import com.finance.tracker.model.Transaction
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
class TransactionMapperTest {

    private val transactionMapper = TransactionMapperImpl()

    @Test
    fun `toDTO should map transaction entity to DTO correctly`() {
        // Given
        val userId = UUID.randomUUID()
        val transactionId = UUID.randomUUID()
        val createdAt = LocalDateTime.now()
        
        val user = User(
            id = userId,
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = createdAt,
            isActive = true
        )
        
        val transaction = Transaction(
            id = transactionId,
            amount = BigDecimal("150.50"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = "Weekly groceries",
            date = LocalDate.now(),
            user = user,
            createdAt = createdAt
        )

        // When
        val result = transactionMapper.toDTO(transaction)

        // Then
        assertNotNull(result)
        assertEquals(transactionId, result.id)
        assertEquals(BigDecimal("150.50"), result.amount)
        assertEquals(TransactionType.EXPENSE, result.type)
        assertEquals("Groceries", result.category)
        assertEquals("Weekly groceries", result.description)
        assertEquals(LocalDate.now(), result.date)
        assertEquals(userId, result.userId)
    }

    @Test
    fun `toEntity should map transaction DTO to entity correctly`() {
        // Given
        val userId = UUID.randomUUID()
        val transactionId = UUID.randomUUID()
        
        val transactionDTO = TransactionDTO(
            id = transactionId,
            amount = BigDecimal("200.00"),
            type = TransactionType.INCOME,
            category = "Salary",
            description = "Monthly salary",
            date = LocalDate.now(),
            userId = userId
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
        val result = transactionMapper.toEntity(transactionDTO, user)

        // Then
        assertNotNull(result)
        assertEquals(transactionId, result.id)
        assertEquals(BigDecimal("200.00"), result.amount)
        assertEquals(TransactionType.INCOME, result.type)
        assertEquals("Salary", result.category)
        assertEquals("Monthly salary", result.description)
        assertEquals(LocalDate.now(), result.date)
        assertEquals(user, result.user)
        assertNotNull(result.createdAt)
    }

    @Test
    fun `toEntity should generate new UUID when DTO id is null`() {
        // Given
        val transactionDTO = TransactionDTO(
            id = null,
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = "Test",
            description = "Test",
            date = LocalDate.now(),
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
        val result = transactionMapper.toEntity(transactionDTO, user)

        // Then
        assertNotNull(result.id)
        assertNotEquals(UUID(0, 0), result.id) // Not default UUID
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
        
        val transaction = Transaction(
            id = UUID.randomUUID(),
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = null,
            description = "Test transaction",
            date = LocalDate.now(),
            user = user,
            createdAt = LocalDateTime.now()
        )

        // When
        val result = transactionMapper.toDTO(transaction)

        // Then
        assertNull(result.category)
    }

    @Test
    fun `toEntity should handle null category in DTO`() {
        // Given
        val transactionDTO = TransactionDTO(
            id = UUID.randomUUID(),
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = null,
            description = "Test",
            date = LocalDate.now(),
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
        val result = transactionMapper.toEntity(transactionDTO, user)

        // Then
        assertNull(result.category)
    }

    @Test
    fun `toDTO should handle null description`() {
        // Given
        val user = User(
            id = UUID.randomUUID(),
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )
        
        val transaction = Transaction(
            id = UUID.randomUUID(),
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = "Test",
            description = null,
            date = LocalDate.now(),
            user = user,
            createdAt = LocalDateTime.now()
        )

        // When
        val result = transactionMapper.toDTO(transaction)

        // Then
        assertNull(result.description)
    }

    @Test
    fun `updateEntityFromDTO should update entity fields correctly`() {
        // Given
        val existingTransaction = Transaction(
            id = UUID.randomUUID(),
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = "Old Category",
            description = "Old Description",
            date = LocalDate.now().minusDays(1),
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

        val updateDTO = TransactionDTO(
            id = existingTransaction.id,
            amount = BigDecimal("200.00"),
            type = TransactionType.INCOME,
            category = "New Category",
            description = "New Description",
            date = LocalDate.now(),
            userId = existingTransaction.user.id
        )

        // When
        val result = transactionMapper.updateEntityFromDTO(existingTransaction, updateDTO)

        // Then
        assertEquals(existingTransaction.id, result.id)
        assertEquals(BigDecimal("200.00"), result.amount)
        assertEquals(TransactionType.INCOME, result.type)
        assertEquals("New Category", result.category)
        assertEquals("New Description", result.description)
        assertEquals(LocalDate.now(), result.date)
        assertEquals(existingTransaction.user, result.user)
        assertEquals(existingTransaction.createdAt, result.createdAt)
    }

    @Test
    fun `updateEntityFromDTO should not change id or user`() {
        // Given
        val originalId = UUID.randomUUID()
        val originalUser = User(
            id = UUID.randomUUID(),
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )
        
        val existingTransaction = Transaction(
            id = originalId,
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = "Test",
            description = "Test",
            date = LocalDate.now(),
            user = originalUser,
            createdAt = LocalDateTime.now()
        )

        val updateDTO = TransactionDTO(
            id = UUID.randomUUID(), // Different ID should be ignored
            amount = BigDecimal("200.00"),
            type = TransactionType.INCOME,
            category = "Updated",
            description = "Updated",
            date = LocalDate.now(),
            userId = UUID.randomUUID() // Different user ID should be ignored
        )

        // When
        val result = transactionMapper.updateEntityFromDTO(existingTransaction, updateDTO)

        // Then
        assertEquals(originalId, result.id)
        assertEquals(originalUser, result.user)
    }

    @Test
    fun `toDTOList should map list of entities correctly`() {
        // Given
        val user = User(
            id = UUID.randomUUID(),
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )
        
        val transactions = listOf(
            Transaction(
                id = UUID.randomUUID(),
                amount = BigDecimal("100.00"),
                type = TransactionType.EXPENSE,
                category = "Groceries",
                description = "Item 1",
                date = LocalDate.now(),
                user = user,
                createdAt = LocalDateTime.now()
            ),
            Transaction(
                id = UUID.randomUUID(),
                amount = BigDecimal("200.00"),
                type = TransactionType.INCOME,
                category = "Salary",
                description = "Item 2",
                date = LocalDate.now(),
                user = user,
                createdAt = LocalDateTime.now()
            )
        )

        // When
        val result = transactionMapper.toDTOList(transactions)

        // Then
        assertEquals(2, result.size)
        assertEquals("Groceries", result[0].category)
        assertEquals("Salary", result[1].category)
        assertEquals(BigDecimal("100.00"), result[0].amount)
        assertEquals(BigDecimal("200.00"), result[1].amount)
    }

    @Test
    fun `toEntityList should map list of DTOs correctly`() {
        // Given
        val userId = UUID.randomUUID()
        val user = User(
            id = userId,
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )
        
        val transactionDTOs = listOf(
            TransactionDTO(
                id = UUID.randomUUID(),
                amount = BigDecimal("50.00"),
                type = TransactionType.EXPENSE,
                category = "Coffee",
                description = "Morning coffee",
                date = LocalDate.now(),
                userId = userId
            ),
            TransactionDTO(
                id = UUID.randomUUID(),
                amount = BigDecimal("30.00"),
                type = TransactionType.EXPENSE,
                category = "Lunch",
                description = "Work lunch",
                date = LocalDate.now(),
                userId = userId
            )
        )

        // When
        val result = transactionMapper.toEntityList(transactionDTOs, user)

        // Then
        assertEquals(2, result.size)
        assertEquals("Coffee", result[0].category)
        assertEquals("Lunch", result[1].category)
        assertEquals(user, result[0].user)
        assertEquals(user, result[1].user)
        assertNotNull(result[0].createdAt)
        assertNotNull(result[1].createdAt)
    }
}