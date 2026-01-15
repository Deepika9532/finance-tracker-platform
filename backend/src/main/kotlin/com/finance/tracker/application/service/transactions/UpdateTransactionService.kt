package com.finance.tracker.application.service.transactions

import com.finance.tracker.api.dto.request.transaction.UpdateTransactionRequest
import com.finance.tracker.api.dto.response.transaction.TransactionResponse
import com.finance.tracker.application.mapper.TransactionMapper
import com.finance.tracker.domain.repositories.TransactionRepository
import com.finance.tracker.domain.repositories.CategoryRepository
import com.finance.tracker.domain.repositories.AccountRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class UpdateTransactionService(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val accountRepository: AccountRepository,
    private val transactionMapper: TransactionMapper
) {
    
    @Transactional
    fun updateTransaction(
        userId: Long,
        transactionId: Long,
        request: UpdateTransactionRequest
    ): TransactionResponse {
        // Find existing transaction
        val transaction = transactionRepository.findByIdAndUserId(transactionId, userId)
            ?: throw IllegalArgumentException("Transaction not found or doesn't belong to user")
        
        val oldAmount = transaction.amount
        val oldType = transaction.type
        val oldAccountId = transaction.accountId
        
        // Validate new account if changed
        val newAccount = if (request.accountId != null && request.accountId != oldAccountId) {
            accountRepository.findByIdAndUserId(request.accountId, userId)
                ?: throw IllegalArgumentException("Account not found or doesn't belong to user")
        } else {
            accountRepository.findByIdAndUserId(oldAccountId, userId)!!
        }
        
        // Validate category if provided
        request.categoryId?.let { categoryId ->
            categoryRepository.findByIdAndUserId(categoryId, userId)
                ?: throw IllegalArgumentException("Category not found or doesn't belong to user")
        }
        
        // Revert old account balance
        val oldAccount = accountRepository.findByIdAndUserId(oldAccountId, userId)!!
        when (oldType) {
            "INCOME" -> oldAccount.balance -= oldAmount
            "EXPENSE" -> oldAccount.balance += oldAmount
            "TRANSFER" -> oldAccount.balance += oldAmount
        }
        
        // Update transaction
        request.accountId?.let { transaction.accountId = it }
        request.categoryId?.let { transaction.categoryId = it }
        request.type?.let { transaction.type = it }
        request.amount?.let { transaction.amount = it }
        request.description?.let { transaction.description = it }
        request.notes?.let { transaction.notes = it }
        request.date?.let { transaction.date = it }
        request.tags?.let { transaction.tags = it }
        transaction.updatedAt = LocalDateTime.now()
        
        // Apply new account balance
        when (transaction.type) {
            "INCOME" -> newAccount.balance += transaction.amount
            "EXPENSE" -> newAccount.balance -= transaction.amount
            "TRANSFER" -> newAccount.balance -= transaction.amount
        }
        
        if (oldAccountId != transaction.accountId) {
            accountRepository.save(oldAccount)
        }
        accountRepository.save(newAccount)
        
        val updatedTransaction = transactionRepository.save(transaction)
        
        return transactionMapper.toDto(updatedTransaction)
    }
}