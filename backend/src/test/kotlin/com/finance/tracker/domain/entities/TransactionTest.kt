package com.finance.tracker.domain.entities

import com.finance.tracker.enums.TransactionType
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.junit.jupiter.MockitoExtension
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@ExtendWith(MockitoExtension::class)
class TransactionTest {

    @Test
    fun `transaction should be created with valid parameters`() {
        // Given
        val id = UUID.randomUUID()
        val amount = BigDecimal("100.00")
        val type = TransactionType.EXPENSE
        val category = "Groceries"
        val description = "Weekly groceries"
        val date = LocalDate.now()
        val createdAt = LocalDateTime.now()

        // When
        val transaction = Transaction(
            id = id,
            amount = amount,
            type = type,
            category = category,
            description = description,
            date = date,
            user = null, // User would be set in repository
            createdAt = createdAt
        )

        // Then
        assertNotNull(transaction)
        assertEquals(id, transaction.id)
        assertEquals(amount, transaction.amount)
        assertEquals(type, transaction.type)
        assertEquals(category, transaction.category)
        assertEquals(description, transaction.description)
        assertEquals(date, transaction.date)
        assertEquals(createdAt, transaction.createdAt)
    }

    @Test
    fun `transaction should allow null category`() {
        // Given & When
        val transaction = Transaction(
            id = UUID.randomUUID(),
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = null,
            description = "Miscellaneous",
            date = LocalDate.now(),
            user = null,
            createdAt = LocalDateTime.now()
        )

        // Then
        assertNull(transaction.category)
    }

    @Test
    fun `transaction should allow null description`() {
        // Given & When
        val transaction = Transaction(
            id = UUID.randomUUID(),
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = null,
            date = LocalDate.now(),
            user = null,
            createdAt = LocalDateTime.now()
        )

        // Then
        assertNull(transaction.description)
    }

    @Test
    fun `transaction should have correct string representation`() {
        // Given
        val transaction = Transaction(
            id = UUID.fromString("123e4567-e89b-12d3-a456-426614174000"),
            amount = BigDecimal("150.50"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = "Weekly shopping",
            date = LocalDate.of(2024, 1, 15),
            user = null,
            createdAt = LocalDateTime.of(2024, 1, 15, 10, 30)
        )

        // When
        val result = transaction.toString()

        // Then
        assertTrue(result.contains("123e4567-e89b-12d3-a456-426614174000"))
        assertTrue(result.contains("150.50"))
        assertTrue(result.contains("EXPENSE"))
        assertTrue(result.contains("Groceries"))
    }

    @Test
    fun `transaction equals should compare by id`() {
        // Given
        val id = UUID.randomUUID()
        val transaction1 = Transaction(
            id = id,
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = "Test",
            date = LocalDate.now(),
            user = null,
            createdAt = LocalDateTime.now()
        )

        val transaction2 = Transaction(
            id = id,
            amount = BigDecimal("200.00"), // Different amount
            type = TransactionType.INCOME, // Different type
            category = "Salary", // Different category
            description = "Different",
            date = LocalDate.now().plusDays(1), // Different date
            user = null,
            createdAt = LocalDateTime.now().plusHours(1) // Different createdAt
        )

        // When & Then
        assertEquals(transaction1, transaction2)
        assertEquals(transaction1.hashCode(), transaction2.hashCode())
    }

    @Test
    fun `transaction not equals when different id`() {
        // Given
        val transaction1 = Transaction(
            id = UUID.randomUUID(),
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = "Test",
            date = LocalDate.now(),
            user = null,
            createdAt = LocalDateTime.now()
        )

        val transaction2 = Transaction(
            id = UUID.randomUUID(), // Different ID
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = "Test",
            date = LocalDate.now(),
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When & Then
        assertNotEquals(transaction1, transaction2)
    }

    @Test
    fun `transaction copy should create new instance with updated fields`() {
        // Given
        val original = Transaction(
            id = UUID.randomUUID(),
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = "Original",
            date = LocalDate.now(),
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When
        val copy = original.copy(
            amount = BigDecimal("150.00"),
            description = "Updated"
        )

        // Then
        assertEquals(original.id, copy.id)
        assertEquals(original.type, copy.type)
        assertEquals(original.category, copy.category)
        assertEquals(original.date, copy.date)
        assertEquals(original.createdAt, copy.createdAt)
        assertEquals(BigDecimal("150.00"), copy.amount)
        assertEquals("Updated", copy.description)
    }

    @Test
    fun `isExpense should return true for expense type`() {
        // Given
        val expenseTransaction = Transaction(
            id = UUID.randomUUID(),
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = "Test",
            date = LocalDate.now(),
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When & Then
        assertTrue(expenseTransaction.isExpense())
    }

    @Test
    fun `isExpense should return false for income type`() {
        // Given
        val incomeTransaction = Transaction(
            id = UUID.randomUUID(),
            amount = BigDecimal("1000.00"),
            type = TransactionType.INCOME,
            category = "Salary",
            description = "Test",
            date = LocalDate.now(),
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When & Then
        assertFalse(incomeTransaction.isExpense())
    }

    @Test
    fun `isIncome should return true for income type`() {
        // Given
        val incomeTransaction = Transaction(
            id = UUID.randomUUID(),
            amount = BigDecimal("1000.00"),
            type = TransactionType.INCOME,
            category = "Salary",
            description = "Test",
            date = LocalDate.now(),
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When & Then
        assertTrue(incomeTransaction.isIncome())
    }

    @Test
    fun `isIncome should return false for expense type`() {
        // Given
        val expenseTransaction = Transaction(
            id = UUID.randomUUID(),
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = "Test",
            date = LocalDate.now(),
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When & Then
        assertFalse(expenseTransaction.isIncome())
    }

    @Test
    fun `isTransfer should return true for transfer type`() {
        // Given
        val transferTransaction = Transaction(
            id = UUID.randomUUID(),
            amount = BigDecimal("500.00"),
            type = TransactionType.TRANSFER,
            category = "Account Transfer",
            description = "To savings",
            date = LocalDate.now(),
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When & Then
        assertTrue(transferTransaction.isTransfer())
    }

    @Test
    fun `isSameMonth should return true for same month and year`() {
        // Given
        val transaction = Transaction(
            id = UUID.randomUUID(),
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = "Test",
            date = LocalDate.of(2024, 1, 15),
            user = null,
            createdAt = LocalDateTime.now()
        )

        val sameMonth = LocalDate.of(2024, 1, 31)
        val differentMonth = LocalDate.of(2024, 2, 1)
        val differentYear = LocalDate.of(2023, 1, 15)

        // When & Then
        assertTrue(transaction.isSameMonth(sameMonth))
        assertFalse(transaction.isSameMonth(differentMonth))
        assertFalse(transaction.isSameMonth(differentYear))
    }

    @Test
    fun `isWithinDateRange should return true for date within range`() {
        // Given
        val transaction = Transaction(
            id = UUID.randomUUID(),
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = "Test",
            date = LocalDate.of(2024, 1, 15),
            user = null,
            createdAt = LocalDateTime.now()
        )

        val startDate = LocalDate.of(2024, 1, 1)
        val endDate = LocalDate.of(2024, 1, 31)

        // When & Then
        assertTrue(transaction.isWithinDateRange(startDate, endDate))
    }

    @Test
    fun `isWithinDateRange should return false for date outside range`() {
        // Given
        val transaction = Transaction(
            id = UUID.randomUUID(),
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = "Test",
            date = LocalDate.of(2024, 2, 1),
            user = null,
            createdAt = LocalDateTime.now()
        )

        val startDate = LocalDate.of(2024, 1, 1)
        val endDate = LocalDate.of(2024, 1, 31)

        // When & Then
        assertFalse(transaction.isWithinDateRange(startDate, endDate))
    }

    @Test
    fun `isWithinDateRange should handle inclusive boundaries`() {
        // Given
        val transaction = Transaction(
            id = UUID.randomUUID(),
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = "Test",
            date = LocalDate.of(2024, 1, 1), // Same as start date
            user = null,
            createdAt = LocalDateTime.now()
        )

        val startDate = LocalDate.of(2024, 1, 1)
        val endDate = LocalDate.of(2024, 1, 31)

        // When & Then
        assertTrue(transaction.isWithinDateRange(startDate, endDate))
    }

    @Test
    fun `matchesCategory should return true for matching category`() {
        // Given
        val transaction = Transaction(
            id = UUID.randomUUID(),
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = "Test",
            date = LocalDate.now(),
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When & Then
        assertTrue(transaction.matchesCategory("Groceries"))
        assertFalse(transaction.matchesCategory("Entertainment"))
    }

    @Test
    fun `matchesCategory should handle null category`() {
        // Given
        val transaction = Transaction(
            id = UUID.randomUUID(),
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = null,
            description = "Test",
            date = LocalDate.now(),
            user = null,
            createdAt = LocalDateTime.now()
        )

        // When & Then
        assertFalse(transaction.matchesCategory("Groceries"))
    }
}