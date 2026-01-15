package com.finance.tracker.domain.repositories

import com.finance.tracker.domain.entities.Transaction
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.util.*

@Repository
interface TransactionRepository : JpaRepository<Transaction, UUID> {
    fun findByUserId(userId: UUID): List<Transaction>
    fun findByUserIdAndDateBetween(userId: UUID, startDate: LocalDate, endDate: LocalDate): List<Transaction>
    fun findByUserIdAndCategoryId(userId: UUID, categoryId: UUID): List<Transaction>
}