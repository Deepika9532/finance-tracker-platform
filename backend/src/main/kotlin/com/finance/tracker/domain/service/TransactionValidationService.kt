package com.example.financeapp.domain.service

import com.example.financeapp.domain.model.Transaction
import java.math.BigDecimal
import javax.inject.Inject

class TransactionValidationService @Inject constructor() {
    
    fun validateTransaction(transaction: Transaction): ValidationResult {
        val errors = mutableListOf<String>()
        
        // Validate amount
        if (transaction.amount <= BigDecimal.ZERO) {
            errors.add("Amount must be greater than zero")
        }
        
        if (transaction.amount.scale() > 2) {
            errors.add("Amount cannot have more than 2 decimal places")
        }
        
        // Validate description
        if (transaction.description.isBlank()) {
            errors.add("Description cannot be empty")
        }
        
        if (transaction.description.length > 200) {
            errors.add("Description cannot exceed 200 characters")
        }
        
        // Validate category
        if (transaction.categoryId.isBlank()) {
            errors.add("Category must be selected")
        }
        
        // Validate date
        if (transaction.date.isAfter(java.time.LocalDateTime.now())) {
            errors.add("Transaction date cannot be in the future")
        }
        
        return if (errors.isEmpty()) {
            ValidationResult.Success
        } else {
            ValidationResult.Error(errors)
        }
    }
    
    fun validateBulkTransactions(transactions: List<Transaction>): BulkValidationResult {
        val results = transactions.mapIndexed { index, transaction ->
            index to validateTransaction(transaction)
        }
        
        val failures = results.filter { it.second is ValidationResult.Error }
        
        return if (failures.isEmpty()) {
            BulkValidationResult.AllValid
        } else {
            BulkValidationResult.PartiallyValid(
                validCount = results.size - failures.size,
                invalidCount = failures.size,
                failures = failures.associate { it.first to (it.second as ValidationResult.Error).errors }
            )
        }
    }
    
    fun validateAmountLimit(amount: BigDecimal, limit: BigDecimal?): Boolean {
        return limit?.let { amount <= it } ?: true
    }
    
    fun detectDuplicateTransaction(
        newTransaction: Transaction,
        existingTransactions: List<Transaction>,
        timeWindowMinutes: Long = 5
    ): DuplicateDetectionResult {
        val potentialDuplicates = existingTransactions.filter { existing ->
            existing.amount == newTransaction.amount &&
            existing.categoryId == newTransaction.categoryId &&
            existing.type == newTransaction.type &&
            java.time.Duration.between(existing.date, newTransaction.date)
                .abs()
                .toMinutes() <= timeWindowMinutes
        }
        
        return if (potentialDuplicates.isNotEmpty()) {
            DuplicateDetectionResult.PotentialDuplicate(potentialDuplicates)
        } else {
            DuplicateDetectionResult.Unique
        }
    }
}

sealed class ValidationResult {
    object Success : ValidationResult()
    data class Error(val errors: List<String>) : ValidationResult()
}

sealed class BulkValidationResult {
    object AllValid : BulkValidationResult()
    data class PartiallyValid(
        val validCount: Int,
        val invalidCount: Int,
        val failures: Map<Int, List<String>>
    ) : BulkValidationResult()
}

sealed class DuplicateDetectionResult {
    object Unique : DuplicateDetectionResult()
    data class PotentialDuplicate(val duplicates: List<Transaction>) : DuplicateDetectionResult()
}