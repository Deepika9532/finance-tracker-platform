package com.finance.tracker.application.service.transactions

import com.finance.tracker.api.dto.request.transaction.SplitTransactionRequest
import com.finance.tracker.api.dto.response.transaction.TransactionResponse
import com.finance.tracker.application.mapper.TransactionMapper
import com.finance.tracker.domain.entities.Transaction
import com.finance.tracker.domain.repositories.TransactionRepository
import com.finance.tracker.domain.repositories.CategoryRepository
import com.finance.tracker.domain.repositories.AccountRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDateTime

@Service
class SplitTransactionService(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val accountRepository: AccountRepository,
    private val transactionMapper: TransactionMapper
) {
    
    @Transactional
    fun splitTransaction(
        userId: Long,
        transactionId: Long,
        request: SplitTransactionRequest
    ): List<TransactionResponse> {
        val originalTransaction = transactionRepository.findByIdAndUserId(transactionId, userId)
            ?: throw IllegalArgumentException("Transaction not found or doesn't belong to user")
        
        // Validate split amounts sum to original amount
        val totalSplitAmount = request.splits.sumOf { it.amount }
        if (totalSplitAmount != originalTransaction.amount) {
            throw IllegalArgumentException(
                "Split amounts ($totalSplitAmount) must equal original amount (${originalTransaction.amount})"
            )
        }
        
        // Validate all categories belong to user
        request.splits.forEach { split ->
            split.categoryId?.let { categoryId ->
                categoryRepository.findByIdAndUserId(categoryId, userId)
                    ?: throw IllegalArgumentException("Category $categoryId not found or doesn't belong to user")
            }
        }
        
        val splitTransactions = mutableListOf<Transaction>()
        
        // Create split transactions
        request.splits.forEachIndexed { index, split ->
            val splitTransaction = Transaction(
                userId = userId,
                accountId = originalTransaction.accountId,
                categoryId = split.categoryId,
                type = originalTransaction.type,
                amount = split.amount,
                description = split.description ?: "${originalTransaction.description} (Split ${index + 1})",
                notes = split.notes,
                date = originalTransaction.date,
                tags = originalTransaction.tags + "split",
                parentTransactionId = originalTransaction.id,
                createdAt = LocalDateTime.now(),
                updatedAt = LocalDateTime.now()
            )
            
            splitTransactions.add(splitTransaction)
        }
        
        // Save all split transactions
        val savedSplitTransactions = transactionRepository.saveAll(splitTransactions)
        
        // Mark original transaction as split (soft delete or flag)
        originalTransaction.isSplit = true
        originalTransaction.updatedAt = LocalDateTime.now()
        transactionRepository.save(originalTransaction)
        
        return savedSplitTransactions.map { transactionMapper.toDto(it) }
    }
    
    @Transactional
    fun mergeSplitTransactions(
        userId: Long,
        parentTransactionId: Long
    ): TransactionResponse {
        val parentTransaction = transactionRepository.findByIdAndUserId(parentTransactionId, userId)
            ?: throw IllegalArgumentException("Parent transaction not found or doesn't belong to user")
        
        if (!parentTransaction.isSplit) {
            throw IllegalArgumentException("Transaction is not split")
        }
        
        // Find all split transactions
        val splitTransactions = transactionRepository.findAllByParentTransactionId(parentTransactionId)
        
        // Delete split transactions
        transactionRepository.deleteAll(splitTransactions)
        
        // Restore parent transaction
        parentTransaction.isSplit = false
        parentTransaction.updatedAt = LocalDateTime.now()
        val restoredTransaction = transactionRepository.save(parentTransaction)
        
        return transactionMapper.toDto(restoredTransaction)
    }
}