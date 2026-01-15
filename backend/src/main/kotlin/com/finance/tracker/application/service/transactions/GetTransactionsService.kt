package com.finance.tracker.application.service.transactions

import com.finance.tracker.api.dto.response.transaction.TransactionResponse
import com.finance.tracker.application.mapper.TransactionMapper
import com.finance.tracker.domain.repositories.TransactionRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
class GetTransactionsService(
    private val transactionRepository: TransactionRepository,
    private val transactionMapper: TransactionMapper
) {
    
    @Transactional(readOnly = true)
    fun getTransactionById(userId: Long, transactionId: Long): TransactionResponse {
        val transaction = transactionRepository.findByIdAndUserId(transactionId, userId)
            ?: throw IllegalArgumentException("Transaction not found or doesn't belong to user")
        
        return transactionMapper.toDto(transaction)
    }
    
    @Transactional(readOnly = true)
    fun getTransactions(
        userId: Long,
        accountId: Long? = null,
        categoryId: Long? = null,
        type: String? = null,
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        page: Int = 0,
        size: Int = 20
    ): Page<TransactionResponse> {
        val pageable = PageRequest.of(
            page,
            size,
            Sort.by(Sort.Direction.DESC, "date")
        )
        
        val transactions = when {
            accountId != null && categoryId != null -> {
                transactionRepository.findByUserIdAndAccountIdAndCategoryIdAndDateBetween(
                    userId, accountId, categoryId, startDate, endDate, pageable
                )
            }
            accountId != null -> {
                transactionRepository.findByUserIdAndAccountIdAndDateBetween(
                    userId, accountId, startDate, endDate, pageable
                )
            }
            categoryId != null -> {
                transactionRepository.findByUserIdAndCategoryIdAndDateBetween(
                    userId, categoryId, startDate, endDate, pageable
                )
            }
            type != null -> {
                transactionRepository.findByUserIdAndTypeAndDateBetween(
                    userId, type, startDate, endDate, pageable
                )
            }
            else -> {
                transactionRepository.findByUserIdAndDateBetween(
                    userId, startDate, endDate, pageable
                )
            }
        }
        
        return transactions.map { transactionMapper.toDto(it) }
    }
    
    @Transactional(readOnly = true)
    fun getRecentTransactions(
        userId: Long,
        limit: Int = 10
    ): List<TransactionResponse> {
        val pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "date"))
        val transactions = transactionRepository.findByUserId(userId, pageable)
        
        return transactions.content.map { transactionMapper.toDto(it) }
    }
}