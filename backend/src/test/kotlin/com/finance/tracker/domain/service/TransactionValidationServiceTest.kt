package com.finance.tracker.domain.service

import com.finance.tracker.dto.TransactionDTO
import com.finance.tracker.enums.TransactionType
import com.finance.tracker.exception.ValidationException
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.junit.jupiter.MockitoExtension
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@ExtendWith(MockitoExtension::class)
class TransactionValidationServiceTest {

    private lateinit var validationService: TransactionValidationService

    @BeforeEach
    fun setUp() {
        validationService = TransactionValidationService()
    }

    @Test
    fun `validateCreate should pass for valid transaction`() {
        // Given
        val transactionDTO = TransactionDTO(
            id = null,
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = "Weekly groceries",
            date = LocalDate.now(),
            userId = UUID.randomUUID()
        )

        // When & Then
        assertDoesNotThrow {
            validationService.validateCreate(transactionDTO)
        }
    }

    @Test
    fun `validateCreate should throw exception when amount is zero`() {
        // Given
        val transactionDTO = TransactionDTO(
            id = null,
            amount = BigDecimal.ZERO,
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = "Weekly groceries",
            date = LocalDate.now(),
            userId = UUID.randomUUID()
        )

        // When & Then
        val exception = assertThrows(ValidationException::class.java) {
            validationService.validateCreate(transactionDTO)
        }
        
        assertEquals("Transaction amount must be greater than zero", exception.message)
    }

    @Test
    fun `validateCreate should throw exception when amount is negative`() {
        // Given
        val transactionDTO = TransactionDTO(
            id = null,
            amount = BigDecimal("-100.00"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = "Weekly groceries",
            date = LocalDate.now(),
            userId = UUID.randomUUID()
        )

        // When & Then
        val exception = assertThrows(ValidationException::class.java) {
            validationService.validateCreate(transactionDTO)
        }
        
        assertEquals("Transaction amount must be greater than zero", exception.message)
    }

    @Test
    fun `validateCreate should throw exception when date is in future`() {
        // Given
        val transactionDTO = TransactionDTO(
            id = null,
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = "Weekly groceries",
            date = LocalDate.now().plusDays(1),
            userId = UUID.randomUUID()
        )

        // When & Then
        val exception = assertThrows(ValidationException::class.java) {
            validationService.validateCreate(transactionDTO)
        }
        
        assertEquals("Transaction date cannot be in the future", exception.message)
    }

    @Test
    fun `validateCreate should allow future dates for income`() {
        // Given
        val transactionDTO = TransactionDTO(
            id = null,
            amount = BigDecimal("1000.00"),
            type = TransactionType.INCOME,
            category = "Salary",
            description = "Future salary",
            date = LocalDate.now().plusDays(30),
            userId = UUID.randomUUID()
        )

        // When & Then
        assertDoesNotThrow {
            validationService.validateCreate(transactionDTO)
        }
    }

    @Test
    fun `validateCreate should throw exception when description is too long`() {
        // Given
        val longDescription = "A".repeat(501)
        val transactionDTO = TransactionDTO(
            id = null,
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = longDescription,
            date = LocalDate.now(),
            userId = UUID.randomUUID()
        )

        // When & Then
        val exception = assertThrows(ValidationException::class.java) {
            validationService.validateCreate(transactionDTO)
        }
        
        assertEquals("Transaction description cannot exceed 500 characters", exception.message)
    }

    @Test
    fun `validateCreate should throw exception when category is too long`() {
        // Given
        val longCategory = "A".repeat(101)
        val transactionDTO = TransactionDTO(
            id = null,
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = longCategory,
            description = "Weekly groceries",
            date = LocalDate.now(),
            userId = UUID.randomUUID()
        )

        // When & Then
        val exception = assertThrows(ValidationException::class.java) {
            validationService.validateCreate(transactionDTO)
        }
        
        assertEquals("Transaction category cannot exceed 100 characters", exception.message)
    }

    @Test
    fun `validateUpdate should pass for valid update`() {
        // Given
        val existingTransactionDTO = TransactionDTO(
            id = UUID.randomUUID(),
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = "Weekly groceries",
            date = LocalDate.now().minusDays(1),
            userId = UUID.randomUUID()
        )

        val updateDTO = TransactionDTO(
            id = existingTransactionDTO.id,
            amount = BigDecimal("150.00"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = "Updated groceries",
            date = LocalDate.now().minusDays(1),
            userId = existingTransactionDTO.userId
        )

        // When & Then
        assertDoesNotThrow {
            validationService.validateUpdate(existingTransactionDTO, updateDTO)
        }
    }

    @Test
    fun `validateUpdate should throw exception when changing transaction type`() {
        // Given
        val existingTransactionDTO = TransactionDTO(
            id = UUID.randomUUID(),
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = "Weekly groceries",
            date = LocalDate.now().minusDays(1),
            userId = UUID.randomUUID()
        )

        val updateDTO = TransactionDTO(
            id = existingTransactionDTO.id,
            amount = BigDecimal("100.00"),
            type = TransactionType.INCOME, // Changing type
            category = "Groceries",
            description = "Weekly groceries",
            date = LocalDate.now().minusDays(1),
            userId = existingTransactionDTO.userId
        )

        // When & Then
        val exception = assertThrows(ValidationException::class.java) {
            validationService.validateUpdate(existingTransactionDTO, updateDTO)
        }
        
        assertEquals("Cannot change transaction type after creation", exception.message)
    }

    @Test
    fun `validateUpdate should throw exception when moving date to future for expense`() {
        // Given
        val existingTransactionDTO = TransactionDTO(
            id = UUID.randomUUID(),
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = "Weekly groceries",
            date = LocalDate.now().minusDays(1),
            userId = UUID.randomUUID()
        )

        val updateDTO = TransactionDTO(
            id = existingTransactionDTO.id,
            amount = BigDecimal("100.00"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = "Weekly groceries",
            date = LocalDate.now().plusDays(1), // Moving to future
            userId = existingTransactionDTO.userId
        )

        // When & Then
        val exception = assertThrows(ValidationException::class.java) {
            validationService.validateUpdate(existingTransactionDTO, updateDTO)
        }
        
        assertEquals("Expense transaction date cannot be moved to future", exception.message)
    }

    @Test
    fun `validateUpdate should allow future date for income updates`() {
        // Given
        val existingTransactionDTO = TransactionDTO(
            id = UUID.randomUUID(),
            amount = BigDecimal("1000.00"),
            type = TransactionType.INCOME,
            category = "Salary",
            description = "Monthly salary",
            date = LocalDate.now().minusDays(1),
            userId = UUID.randomUUID()
        )

        val updateDTO = TransactionDTO(
            id = existingTransactionDTO.id,
            amount = BigDecimal("1200.00"),
            type = TransactionType.INCOME,
            category = "Salary",
            description = "Monthly salary with bonus",
            date = LocalDate.now().plusDays(30), // Future date allowed for income
            userId = existingTransactionDTO.userId
        )

        // When & Then
        assertDoesNotThrow {
            validationService.validateUpdate(existingTransactionDTO, updateDTO)
        }
    }

    @Test
    fun `validateBulkImport should pass for valid transactions`() {
        // Given
        val transactions = listOf(
            TransactionDTO(
                id = null,
                amount = BigDecimal("100.00"),
                type = TransactionType.EXPENSE,
                category = "Groceries",
                description = "Item 1",
                date = LocalDate.now().minusDays(1),
                userId = UUID.randomUUID()
            ),
            TransactionDTO(
                id = null,
                amount = BigDecimal("50.00"),
                type = TransactionType.EXPENSE,
                category = "Coffee",
                description = "Item 2",
                date = LocalDate.now().minusDays(2),
                userId = UUID.randomUUID()
            )
        )

        // When & Then
        assertDoesNotThrow {
            validationService.validateBulkImport(transactions)
        }
    }

    @Test
    fun `validateBulkImport should return errors for invalid transactions`() {
        // Given
        val transactions = listOf(
            TransactionDTO(
                id = null,
                amount = BigDecimal.ZERO, // Invalid: zero amount
                type = TransactionType.EXPENSE,
                category = "Groceries",
                description = "Item 1",
                date = LocalDate.now().minusDays(1),
                userId = UUID.randomUUID()
            ),
            TransactionDTO(
                id = null,
                amount = BigDecimal("50.00"),
                type = TransactionType.EXPENSE,
                category = "A".repeat(101), // Invalid: category too long
                description = "Item 2",
                date = LocalDate.now().plusDays(1), // Invalid: future date for expense
                userId = UUID.randomUUID()
            ),
            TransactionDTO(
                id = null,
                amount = BigDecimal("30.00"), // Valid
                type = TransactionType.EXPENSE,
                category = "Valid",
                description = "Item 3",
                date = LocalDate.now().minusDays(3),
                userId = UUID.randomUUID()
            )
        )

        // When
        val result = validationService.validateBulkImport(transactions)

        // Then
        assertEquals(2, result.size)
        assertEquals(1, result[0].first) // First transaction has error
        assertTrue(result[0].second.contains("Transaction amount must be greater than zero"))
        
        assertEquals(2, result[1].first) // Second transaction has error
        assertTrue(result[1].second.contains("Transaction date cannot be in the future") ||
                   result[1].second.contains("Transaction category cannot exceed 100 characters"))
    }

    @Test
    fun `isValidAmount should return true for positive amount`() {
        assertTrue(validationService.isValidAmount(BigDecimal("100.00")))
        assertTrue(validationService.isValidAmount(BigDecimal("0.01")))
        assertTrue(validationService.isValidAmount(BigDecimal("999999.99")))
    }

    @Test
    fun `isValidAmount should return false for zero or negative`() {
        assertFalse(validationService.isValidAmount(BigDecimal.ZERO))
        assertFalse(validationService.isValidAmount(BigDecimal("-100.00")))
    }

    @Test
    fun `isValidDate should return true for past or present dates for expense`() {
        assertTrue(validationService.isValidDate(LocalDate.now().minusDays(1), TransactionType.EXPENSE))
        assertTrue(validationService.isValidDate(LocalDate.now(), TransactionType.EXPENSE))
    }

    @Test
    fun `isValidDate should return false for future dates for expense`() {
        assertFalse(validationService.isValidDate(LocalDate.now().plusDays(1), TransactionType.EXPENSE))
    }

    @Test
    fun `isValidDate should return true for any date for income`() {
        assertTrue(validationService.isValidDate(LocalDate.now().minusDays(1), TransactionType.INCOME))
        assertTrue(validationService.isValidDate(LocalDate.now(), TransactionType.INCOME))
        assertTrue(validationService.isValidDate(LocalDate.now().plusDays(30), TransactionType.INCOME))
    }

    @Test
    fun `isValidDescription should validate length`() {
        assertTrue(validationService.isValidDescription("Valid description"))
        assertTrue(validationService.isValidDescription("A".repeat(500)))
        assertFalse(validationService.isValidDescription("A".repeat(501)))
    }

    @Test
    fun `isValidCategory should validate length`() {
        assertTrue(validationService.isValidCategory("Groceries"))
        assertTrue(validationService.isValidCategory("A".repeat(100)))
        assertFalse(validationService.isValidCategory("A".repeat(101)))
        assertTrue(validationService.isValidCategory(null)) // Null category is allowed
    }
}