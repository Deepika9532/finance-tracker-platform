package com.finance.tracker.application.service.transactions

import com.finance.tracker.api.dto.request.transaction.AddTransactionRequest
import com.finance.tracker.api.dto.response.transaction.TransactionResponse
import com.finance.tracker.application.mapper.TransactionMapper
import com.finance.tracker.domain.entities.Transaction
import com.finance.tracker.domain.repositories.TransactionRepository
import com.finance.tracker.domain.repositories.CategoryRepository
import com.finance.tracker.domain.repositories.AccountRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class AddTransactionService(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val accountRepository: AccountRepository,
    private val transactionMapper: TransactionMapper
) {
    
    @Transactional
    fun addTransaction(userId: Long, request: AddTransactionRequest): TransactionResponse {
        // Validate account belongs to user
        val account = accountRepository.findByIdAndUserId(request.accountId, userId)
            ?: throw IllegalArgumentException("Account not found or doesn't belong to user")
        
        // Validate category if provided
        val category = request.categoryId?.let { categoryId ->
            categoryRepository.findByIdAndUserId(categoryId, userId)
                ?: throw IllegalArgumentException("Category not found or doesn't belong to user")
        }
        
        // Create transaction
        val transaction = Transaction(
            userId = userId,
            accountId = request.accountId,
            categoryId = request.categoryId,
            type = request.type,
            amount = request.amount,
            description = request.description,
            notes = request.notes,
            date = request.date,
            tags = request.tags ?: emptyList(),
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        
        // Update account balance
        when (request.type) {
            "INCOME" -> account.balance += request.amount
            "EXPENSE" -> account.balance -= request.amount
            "TRANSFER" -> {
                // Handle transfer logic if needed
                account.balance -= request.amount
            }
        }
        
        accountRepository.save(account)
        val savedTransaction = transactionRepository.save(transaction)
        
        return transactionMapper.toDto(savedTransaction)
    }
}