package com.finance.tracker.infrastructure.persistence.repository

import com.finance.tracker.infrastructure.persistence.entity.TransactionEntity
import com.finance.tracker.infrastructure.persistence.entity.TransactionEntity.TransactionType
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID
import com.finance.tracker.infrastructure.persistence.entity.UserEntity

@Repository
interface TransactionJpaRepository : JpaRepository<TransactionEntity, UUID> {
    
    fun findByUser(user: UserEntity, pageable: Pageable): Page<TransactionEntity>
    
    fun findByUserAndTransactionType(user: UserEntity, transactionType: TransactionType, pageable: Pageable): Page<TransactionEntity>
    
    fun findByCategory(categoryId: UUID, pageable: Pageable): Page<TransactionEntity>
    
    @Query("SELECT t FROM TransactionEntity t WHERE t.user = :user " +
           "AND t.transactionDate BETWEEN :startDate AND :endDate")
    fun findByUserAndDateBetween(
        @Param("user") user: UserEntity,
        @Param("startDate") startDate: Instant,
        @Param("endDate") endDate: Instant,
        pageable: Pageable
    ): Page<TransactionEntity>
    
    @Query("SELECT t FROM TransactionEntity t WHERE t.user = :user " +
           "AND t.transactionDate BETWEEN :startDate AND :endDate " +
           "AND t.transactionType = :transactionType")
    fun findByUserAndDateBetweenAndType(
        @Param("user") user: UserEntity,
        @Param("startDate") startDate: Instant,
        @Param("endDate") endDate: Instant,
        @Param("transactionType") transactionType: TransactionType,
        pageable: Pageable
    ): Page<TransactionEntity>
    
    @Query("SELECT t FROM TransactionEntity t WHERE t.user = :user " +
           "AND t.category.id = :categoryId " +
           "AND t.transactionDate BETWEEN :startDate AND :endDate")
    fun findByUserAndCategoryIdAndDateBetween(
        @Param("user") user: UserEntity,
        @Param("categoryId") categoryId: UUID,
        @Param("startDate") startDate: Instant,
        @Param("endDate") endDate: Instant
    ): List<TransactionEntity>
    
    @Query("SELECT SUM(t.amount) FROM TransactionEntity t WHERE t.user = :user " +
           "AND t.transactionType = :transactionType " +
           "AND t.transactionDate BETWEEN :startDate AND :endDate")
    fun sumAmountByUserAndTypeAndDateBetween(
        @Param("user") user: UserEntity,
        @Param("transactionType") transactionType: TransactionType,
        @Param("startDate") startDate: Instant,
        @Param("endDate") endDate: Instant
    ): BigDecimal?
    
    @Query("SELECT SUM(t.amount) FROM TransactionEntity t WHERE t.category.id = :categoryId " +
           "AND t.transactionDate BETWEEN :startDate AND :endDate")
    fun sumAmountByCategoryIdAndDateBetween(
        @Param("categoryId") categoryId: UUID,
        @Param("startDate") startDate: Instant,
        @Param("endDate") endDate: Instant
    ): BigDecimal?
    
    @Query("SELECT t FROM TransactionEntity t WHERE t.user = :user AND t.isRecurring = true")
    fun findRecurringTransactionsByUser(@Param("user") user: UserEntity): List<TransactionEntity>
    
    @Query("SELECT t FROM TransactionEntity t WHERE t.user = :user " +
           "AND (LOWER(t.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(t.merchant) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    fun searchTransactions(@Param("user") user: UserEntity, @Param("searchTerm") searchTerm: String, pageable: Pageable): Page<TransactionEntity>
    
    @Query("SELECT COUNT(t) FROM TransactionEntity t WHERE t.user = :user " +
           "AND t.transactionDate BETWEEN :startDate AND :endDate")
    fun countByUserAndDateBetween(
        @Param("user") user: UserEntity,
        @Param("startDate") startDate: Instant,
        @Param("endDate") endDate: Instant
    ): Long
    
    @Query("SELECT t.category.id, SUM(t.amount) FROM TransactionEntity t " +
           "WHERE t.user = :user AND t.transactionType = :transactionType " +
           "AND t.transactionDate BETWEEN :startDate AND :endDate " +
           "GROUP BY t.category.id")
    fun sumAmountGroupedByCategoryAndDateBetween(
        @Param("user") user: UserEntity,
        @Param("transactionType") transactionType: TransactionType,
        @Param("startDate") startDate: Instant,
        @Param("endDate") endDate: Instant
    ): List<Array<Any>>
}