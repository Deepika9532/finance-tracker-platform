package com.example.port.`in`.transaction

import com.example.domain.Transaction
import com.example.domain.TransactionType
import com.example.repositories.TransactionRepository
import com.example.repositories.UserRepository
import com.example.repositories.CategoryRepository
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDateTime

interface AddTransactionUseCase {
    fun addTransaction(command: AddTransactionCommand): AddTransactionResult
}

@Component
class AddTransactionUseCaseImpl(
    private val transactionRepository: TransactionRepository,
    private val userRepository: UserRepository,
    private val categoryRepository: CategoryRepository
) : AddTransactionUseCase {
    
    @Transactional
    override fun addTransaction(command: AddTransactionCommand): AddTransactionResult {
        // Verify user exists
        if (!userRepository.existsById(command.userId)) {
            return AddTransactionResult.Failure("User not found")
        }
        
        // Validate command
        try {
            validateAddTransactionCommand(command)
        } catch (e: IllegalArgumentException) {
            return AddTransactionResult.Failure(e.message ?: "Invalid transaction data")
        }
        
        // Verify category exists and belongs to user
        command.categoryId?.let { categoryId ->
            val category = categoryRepository.findById(categoryId).orElse(null)
            if (category == null) {
                return AddTransactionResult.Failure("Category not found")
            }
            if (category.userId != command.userId) {
                return AddTransactionResult.Failure("Category does not belong to user")
            }
        }
        
        // Create transaction
        val transaction = Transaction(
            userId = command.userId,
            type = command.type,
            amount = command.amount,
            categoryId = command.categoryId,
            description = command.description,
            transactionDate = command.transactionDate ?: LocalDateTime.now(),
            paymentMethod = command.paymentMethod,
            merchant = command.merchant,
            location = command.location,
            tags = command.tags ?: emptyList(),
            notes = command.notes,
            isRecurring = command.isRecurring ?: false,
            recurringFrequency = command.recurringFrequency,
            attachmentUrls = command.attachmentUrls ?: emptyList(),
            metadata = command.metadata ?: emptyMap(),
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        
        val savedTransaction = transactionRepository.save(transaction)
        
        return AddTransactionResult.Success(savedTransaction)
    }
    
    private fun validateAddTransactionCommand(command: AddTransactionCommand) {
        require(command.amount > BigDecimal.ZERO) {
            "Transaction amount must be greater than zero"
        }
        
        require(command.amount <= BigDecimal("999999999.99")) {
            "Transaction amount is too large"
        }
        
        command.description?.let {
            require(it.length <= 500) {
                "Description cannot exceed 500 characters"
            }
        }
        
        command.merchant?.let {
            require(it.length <= 200) {
                "Merchant name cannot exceed 200 characters"
            }
        }
        
        command.notes?.let {
            require(it.length <= 1000) {
                "Notes cannot exceed 1000 characters"
            }
        }
        
        command.tags?.let { tags ->
            require(tags.size <= 10) {
                "Cannot have more than 10 tags"
            }
            tags.forEach { tag ->
                require(tag.length <= 50) {
                    "Tag cannot exceed 50 characters"
                }
            }
        }
        
        if (command.isRecurring == true) {
            require(command.recurringFrequency != null) {
                "Recurring frequency is required for recurring transactions"
            }
        }
    }
}

data class AddTransactionCommand(
    val userId: Long,
    val type: TransactionType,
    val amount: BigDecimal,
    val categoryId: Long? = null,
    val description: String? = null,
    val transactionDate: LocalDateTime? = null,
    val paymentMethod: String? = null,
    val merchant: String? = null,
    val location: String? = null,
    val tags: List<String>? = null,
    val notes: String? = null,
    val isRecurring: Boolean? = false,
    val recurringFrequency: String? = null, // DAILY, WEEKLY, MONTHLY, YEARLY
    val attachmentUrls: List<String>? = null,
    val metadata: Map<String, Any>? = null
)

sealed class AddTransactionResult {
    data class Success(val transaction: Transaction) : AddTransactionResult()
    data class Failure(val message: String) : AddTransactionResult()
}