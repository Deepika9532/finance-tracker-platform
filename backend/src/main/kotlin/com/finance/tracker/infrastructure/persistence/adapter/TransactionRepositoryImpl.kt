// src/main/kotlin/com/finance/tracker/infrastructure/persistence/adapter/TransactionRepositoryImpl.kt
package com.finance.tracker.infrastructure.persistence.adapter

import com.finance.tracker.domain.entities.Transaction
import com.finance.tracker.domain.repository.TransactionRepository
import com.finance.tracker.infrastructure.persistence.entity.TransactionEntity
import com.finance.tracker.infrastructure.persistence.entity.UserEntity
import com.finance.tracker.infrastructure.persistence.mapper.TransactionMapper
import com.finance.tracker.infrastructure.persistence.repository.TransactionJpaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Repository
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@Repository
class TransactionRepositoryImpl(
    private val transactionJpaRepository: TransactionJpaRepository,
    private val userJpaRepository: com.finance.tracker.infrastructure.persistence.repository.UserJpaRepository,
    private val transactionMapper: TransactionMapper
) : TransactionRepository {
    
    override suspend fun save(transaction: Transaction): Transaction = withContext(Dispatchers.IO) {
        val entity = transactionMapper.toEntity(transaction)
        val savedEntity = transactionJpaRepository.save(entity)
        transactionMapper.toDomain(savedEntity)
    }
    
    override suspend fun findById(id: UUID): Transaction? = withContext(Dispatchers.IO) {
        transactionJpaRepository.findById(id)
            .map { transactionMapper.toDomain(it) }
            .orElse(null)
    }
    
    override suspend fun findByUserId(userId: UUID): List<Transaction> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        transactionJpaRepository.findByUser(user)
            .map { transactionMapper.toDomain(it) }
    }
    
    override suspend fun findByUserIdAndType(
        userId: UUID,
        type: Transaction.TransactionType
    ): List<Transaction> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        val transactionType = TransactionEntity.TransactionType.valueOf(type.name)
        transactionJpaRepository.findByUserAndType(user, transactionType)
            .map { transactionMapper.toDomain(it) }
    }
    
    override suspend fun findByUserIdAndCategory(
        userId: UUID,
        categoryId: UUID
    ): List<Transaction> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        transactionJpaRepository.findByUserAndCategoryId(user, categoryId)
            .map { transactionMapper.toDomain(it) }
    }
    
    override suspend fun findByDateRange(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate
    ): List<Transaction> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        transactionJpaRepository.findByUserAndDateRange(user, startDate, endDate)
            .map { transactionMapper.toDomain(it) }
    }
    
    override suspend fun findByUserIdAndDateRange(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate,
        type: Transaction.TransactionType?
    ): List<Transaction> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        if (type != null) {
            val transactionType = TransactionEntity.TransactionType.valueOf(type.name)
            transactionJpaRepository.findByUserAndDateRangeAndType(user, startDate, endDate, transactionType)
                .map { transactionMapper.toDomain(it) }
        } else {
            transactionJpaRepository.findByUserAndDateRange(user, startDate, endDate)
                .map { transactionMapper.toDomain(it) }
        }
    }
    
    override suspend fun findRecurringTransactions(userId: UUID): List<Transaction> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        transactionJpaRepository.findByUserAndIsRecurring(user, true)
            .map { transactionMapper.toDomain(it) }
    }
    
    override suspend fun findPendingTransactions(userId: UUID): List<Transaction> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        transactionJpaRepository.findByUserAndStatus(user, TransactionEntity.TransactionStatus.PENDING)
            .map { transactionMapper.toDomain(it) }
    }
    
    override suspend fun getTotalByType(
        userId: UUID,
        type: Transaction.TransactionType,
        startDate: LocalDate,
        endDate: LocalDate
    ): BigDecimal = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        val transactionType = TransactionEntity.TransactionType.valueOf(type.name)
        transactionJpaRepository.getTotalByTypeAndDateRange(user, transactionType, startDate, endDate) 
            ?: BigDecimal.ZERO
    }
    
    override suspend fun getTotalByCategory(
        userId: UUID,
        categoryId: UUID,
        startDate: LocalDate,
        endDate: LocalDate
    ): BigDecimal = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        transactionJpaRepository.getTotalByCategoryAndDateRange(user, categoryId, startDate, endDate) 
            ?: BigDecimal.ZERO
    }
    
    override suspend fun getCategoryBreakdown(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate,
        type: Transaction.TransactionType?
    ): Map<UUID, BigDecimal> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        val breakdown = if (type != null) {
            val transactionType = TransactionEntity.TransactionType.valueOf(type.name)
            transactionJpaRepository.getCategoryBreakdownByType(user, startDate, endDate, transactionType)
        } else {
            transactionJpaRepository.getCategoryBreakdown(user, startDate, endDate)
        }
        
        breakdown.associate { row ->
            val categoryId = row[0] as UUID
            val total = (row[1] as Number).toBigDecimal()
            categoryId to total
        }
    }
    
    override suspend fun getMonthlyTrend(
        userId: UUID,
        monthsBack: Int,
        type: Transaction.TransactionType?
    ): Map<String, BigDecimal> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        val endDate = LocalDate.now()
        val startDate = endDate.minusMonths(monthsBack.toLong())
        
        val trend = if (type != null) {
            val transactionType = TransactionEntity.TransactionType.valueOf(type.name)
            transactionJpaRepository.getMonthlyTrendByType(user, startDate, endDate, transactionType)
        } else {
            transactionJpaRepository.getMonthlyTrend(user, startDate, endDate)
        }
        
        trend.associate { row ->
            val month = row[0] as String
            val total = (row[1] as Number).toBigDecimal()
            month to total
        }
    }
    
    override suspend fun update(transaction: Transaction): Transaction = withContext(Dispatchers.IO) {
        val entity = transactionMapper.toEntity(transaction)
        val updatedEntity = transactionJpaRepository.save(entity)
        transactionMapper.toDomain(updatedEntity)
    }
    
    override suspend fun delete(id: UUID): Boolean = withContext(Dispatchers.IO) {
        if (transactionJpaRepository.existsById(id)) {
            transactionJpaRepository.deleteById(id)
            true
        } else {
            false
        }
    }
    
    override suspend fun deleteAllByUserId(userId: UUID): Boolean = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        val count = transactionJpaRepository.deleteByUser(user)
        count > 0
    }
    
    override suspend fun findByMerchant(
        userId: UUID,
        merchantName: String
    ): List<Transaction> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        transactionJpaRepository.findByUserAndMerchant(user, merchantName)
            .map { transactionMapper.toDomain(it) }
    }
    
    override suspend fun searchTransactions(
        userId: UUID,
        searchTerm: String,
        startDate: LocalDate?,
        endDate: LocalDate?
    ): List<Transaction> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        if (startDate != null && endDate != null) {
            transactionJpaRepository.searchTransactionsWithDateRange(user, searchTerm, startDate, endDate)
                .map { transactionMapper.toDomain(it) }
        } else {
            transactionJpaRepository.searchTransactions(user, searchTerm)
                .map { transactionMapper.toDomain(it) }
        }
    }
    
    override suspend fun getAverageDailySpending(
        userId: UUID,
        startDate: LocalDate,
        endDate: LocalDate
    ): BigDecimal = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        transactionJpaRepository.getAverageDailySpending(user, startDate, endDate) 
            ?: BigDecimal.ZERO
    }
    
    override suspend fun findLargestTransactions(
        userId: UUID,
        limit: Int,
        type: Transaction.TransactionType?
    ): List<Transaction> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        val pageable = PageRequest.of(0, limit)
        
        val transactions = if (type != null) {
            val transactionType = TransactionEntity.TransactionType.valueOf(type.name)
            transactionJpaRepository.findLargestTransactionsByType(user, transactionType, pageable)
        } else {
            transactionJpaRepository.findLargestTransactions(user, pageable)
        }
        
        transactions.map { transactionMapper.toDomain(it) }
    }
    
    private fun getUserEntity(userId: UUID): UserEntity {
        return userJpaRepository.findById(userId)
            .orElseThrow { com.finance.tracker.domain.exception.UserNotFoundException.byId(userId.toString()) }
    }
}

// Mapper for Transaction
@Component
class TransactionMapper(
    private val categoryMapper: CategoryMapper
) {
    
    fun toDomain(entity: TransactionEntity): Transaction {
        return Transaction(
            id = entity.id,
            userId = entity.user.id,
            type = Transaction.TransactionType.valueOf(entity.type.name),
            category = entity.category?.let { categoryMapper.toDomain(it) },
            amount = com.finance.tracker.domain.valueobjects.Money(entity.amount),
            description = entity.description,
            merchant = entity.merchant,
            transactionDate = entity.transactionDate,
            isRecurring = entity.isRecurring,
            recurringFrequency = entity.recurringFrequency?.let { 
                Transaction.RecurringFrequency.valueOf(it.name) 
            },
            status = Transaction.TransactionStatus.valueOf(entity.status.name),
            notes = entity.notes,
            tags = parseTagsFromJson(entity.tagsJson),
            attachmentUrls = parseAttachmentsFromJson(entity.attachmentsJson),
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }
    
    fun toEntity(transaction: Transaction): TransactionEntity {
        val user = userJpaRepository.findById(transaction.userId)
            .orElseThrow { com.finance.tracker.domain.exception.UserNotFoundException.byId(transaction.userId.toString()) }
        
        val category = transaction.category?.let {
            categoryJpaRepository.findById(it.id)
                .orElseThrow { com.finance.tracker.domain.exception.CategoryNotFoundException.byId(it.id.toString()) }
        }
        
        return TransactionEntity(
            id = transaction.id,
            user = user,
            type = TransactionEntity.TransactionType.valueOf(transaction.type.name),
            category = category,
            amount = transaction.amount.value,
            description = transaction.description,
            merchant = transaction.merchant,
            transactionDate = transaction.transactionDate,
            isRecurring = transaction.isRecurring,
            recurringFrequency = transaction.recurringFrequency?.let { 
                TransactionEntity.RecurringFrequency.valueOf(it.name) 
            },
            status = TransactionEntity.TransactionStatus.valueOf(transaction.status.name),
            notes = transaction.notes,
            tagsJson = serializeTagsToJson(transaction.tags),
            attachmentsJson = serializeAttachmentsToJson(transaction.attachmentUrls),
            createdAt = transaction.createdAt,
            updatedAt = transaction.updatedAt
        )
    }
    
    private fun parseTagsFromJson(json: String?): List<String> {
        return if (json != null) {
            com.fasterxml.jackson.databind.ObjectMapper().readValue(json, List::class.java) as List<String>
        } else {
            emptyList()
        }
    }
    
    private fun serializeTagsToJson(tags: List<String>): String? {
        return if (tags.isNotEmpty()) {
            com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(tags)
        } else {
            null
        }
    }
    
    private fun parseAttachmentsFromJson(json: String?): List<String> {
        return if (json != null) {
            com.fasterxml.jackson.databind.ObjectMapper().readValue(json, List::class.java) as List<String>
        } else {
            emptyList()
        }
    }
    
    private fun serializeAttachmentsToJson(attachments: List<String>): String? {
        return if (attachments.isNotEmpty()) {
            com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(attachments)
        } else {
            null
        }
    }
    
    @Autowired
    private lateinit var userJpaRepository: com.finance.tracker.infrastructure.persistence.repository.UserJpaRepository
    
    @Autowired
    private lateinit var categoryJpaRepository: com.finance.tracker.infrastructure.persistence.repository.CategoryJpaRepository
}