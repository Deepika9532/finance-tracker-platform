package com.example.port.`in`.transaction

import com.example.domain.Transaction
import com.example.domain.TransactionType
import com.example.repositories.TransactionRepository
import com.example.repositories.UserRepository
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDateTime

interface GetTransactionsUseCase {
    fun getTransactions(query: GetTransactionsQuery): GetTransactionsResult
    fun getTransactionById(transactionId: Long, userId: Long): GetTransactionResult
    fun getTransactionsSummary(userId: Long, startDate: LocalDateTime?, endDate: LocalDateTime?): TransactionsSummary
}

@Component
class GetTransactionsUseCaseImpl(
    private val transactionRepository: TransactionRepository,
    private val userRepository: UserRepository
) : GetTransactionsUseCase {
    
    @Transactional(readOnly = true)
    override fun getTransactions(query: GetTransactionsQuery): GetTransactionsResult {
        // Verify user exists
        if (!userRepository.existsById(query.userId)) {
            return GetTransactionsResult.Failure("User not found")
        }
        
        // Build filter criteria
        val transactions = when {
            query.type != null && query.categoryId != null && query.startDate != null && query.endDate != null -> {
                transactionRepository.findByUserIdAndTypeAndCategoryIdAndTransactionDateBetween(
                    query.userId,
                    query.type,
                    query.categoryId,
                    query.startDate,
                    query.endDate,
                    query.limit,
                    query.offset
                )
            }
            query.type != null && query.startDate != null && query.endDate != null -> {
                transactionRepository.findByUserIdAndTypeAndTransactionDateBetween(
                    query.userId,
                    query.type,
                    query.startDate,
                    query.endDate,
                    query.limit,
                    query.offset
                )
            }
            query.categoryId != null && query.startDate != null && query.endDate != null -> {
                transactionRepository.findByUserIdAndCategoryIdAndTransactionDateBetween(
                    query.userId,
                    query.categoryId,
                    query.startDate,
                    query.endDate,
                    query.limit,
                    query.offset
                )
            }
            query.startDate != null && query.endDate != null -> {
                transactionRepository.findByUserIdAndTransactionDateBetween(
                    query.userId,
                    query.startDate,
                    query.endDate,
                    query.limit,
                    query.offset
                )
            }
            query.type != null -> {
                transactionRepository.findByUserIdAndType(
                    query.userId,
                    query.type,
                    query.limit,
                    query.offset
                )
            }
            query.categoryId != null -> {
                transactionRepository.findByUserIdAndCategoryId(
                    query.userId,
                    query.categoryId,
                    query.limit,
                    query.offset
                )
            }
            else -> {
                transactionRepository.findByUserId(
                    query.userId,
                    query.limit,
                    query.offset
                )
            }
        }
        
        val total = transactionRepository.countByUserId(query.userId)
        
        return GetTransactionsResult.Success(
            transactions = transactions,
            total = total,
            hasMore = (query.offset + transactions.size) < total
        )
    }
    
    @Transactional(readOnly = true)
    override fun getTransactionById(transactionId: Long, userId: Long): GetTransactionResult {
        val transaction = transactionRepository.findById(transactionId).orElse(null)
            ?: return GetTransactionResult.Failure("Transaction not found")
        
        if (transaction.userId != userId) {
            return GetTransactionResult.Failure("You don't have permission to view this transaction")
        }
        
        return GetTransactionResult.Success(transaction)
    }
    
    @Transactional(readOnly = true)
    override fun getTransactionsSummary(
        userId: Long,
        startDate: LocalDateTime?,
        endDate: LocalDateTime?
    ): TransactionsSummary {
        val start = startDate ?: LocalDateTime.now().minusMonths(1)
        val end = endDate ?: LocalDateTime.now()
        
        val transactions = transactionRepository.findByUserIdAndTransactionDateBetween(
            userId,
            start,
            end,
            limit = 10000,
            offset = 0
        )
        
        val totalIncome = transactions
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount }
        
        val totalExpense = transactions
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }
        
        val netAmount = totalIncome - totalExpense
        
        val categoryBreakdown = transactions
            .groupBy { it.categoryId }
            .mapValues { (_, txns) -> txns.sumOf { it.amount } }
        
        val typeBreakdown = transactions
            .groupBy { it.type }
            .mapValues { (_, txns) -> txns.sumOf { it.amount } }
        
        val averageTransactionAmount = if (transactions.isNotEmpty()) {
            transactions.sumOf { it.amount } / BigDecimal(transactions.size)
        } else {
            BigDecimal.ZERO
        }
        
        return TransactionsSummary(
            totalTransactions = transactions.size,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            netAmount = netAmount,
            averageTransactionAmount = averageTransactionAmount,
            categoryBreakdown = categoryBreakdown,
            typeBreakdown = typeBreakdown,
            startDate = start,
            endDate = end
        )
    }
}

data class GetTransactionsQuery(
    val userId: Long,
    val type: TransactionType? = null,
    val categoryId: Long? = null,
    val startDate: LocalDateTime? = null,
    val endDate: LocalDateTime? = null,
    val limit: Int = 50,
    val offset: Int = 0
)

sealed class GetTransactionsResult {
    data class Success(
        val transactions: List<Transaction>,
        val total: Int,
        val hasMore: Boolean
    ) : GetTransactionsResult()
    
    data class Failure(val message: String) : GetTransactionsResult()
}

sealed class GetTransactionResult {
    data class Success(val transaction: Transaction) : GetTransactionResult()
    data class Failure(val message: String) : GetTransactionResult()
}

data class TransactionsSummary(
    val totalTransactions: Int,
    val totalIncome: BigDecimal,
    val totalExpense: BigDecimal,
    val netAmount: BigDecimal,
    val averageTransactionAmount: BigDecimal,
    val categoryBreakdown: Map<Long?, BigDecimal>,
    val typeBreakdown: Map<TransactionType, BigDecimal>,
    val startDate: LocalDateTime,
    val endDate: LocalDateTime
)