package com.finance.tracker.application.service.transactions

import com.finance.tracker.domain.repositories.TransactionRepository
import com.finance.tracker.domain.repositories.AccountRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class DeleteTransactionService(
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository
) {
    
    @Transactional
    fun deleteTransaction(userId: Long, transactionId: Long) {
        val transaction = transactionRepository.findByIdAndUserId(transactionId, userId)
            ?: throw IllegalArgumentException("Transaction not found or doesn't belong to user")
        
        // Revert account balance
        val account = accountRepository.findByIdAndUserId(transaction.accountId, userId)
            ?: throw IllegalArgumentException("Account not found")
        
        when (transaction.type) {
            "INCOME" -> account.balance -= transaction.amount
            "EXPENSE" -> account.balance += transaction.amount
            "TRANSFER" -> account.balance += transaction.amount
        }
        
        accountRepository.save(account)
        transactionRepository.delete(transaction)
    }
    
    @Transactional
    fun deleteMultipleTransactions(userId: Long, transactionIds: List<Long>) {
        transactionIds.forEach { transactionId ->
            deleteTransaction(userId, transactionId)
        }
    }
    
    @Transactional
    fun deleteAllTransactionsForAccount(userId: Long, accountId: Long) {
        // Verify account belongs to user
        accountRepository.findByIdAndUserId(accountId, userId)
            ?: throw IllegalArgumentException("Account not found or doesn't belong to user")
        
        val transactions = transactionRepository.findAllByUserIdAndAccountId(userId, accountId)
        
        transactions.forEach { transaction ->
            deleteTransaction(userId, transaction.id!!)
        }
    }
}