// test/kotlin/com/finance/tracker/service/ServiceTestUtils.kt
package com.finance.tracker.service

import com.finance.tracker.dto.*
import com.finance.tracker.enums.TransactionType
import com.finance.tracker.enums.BudgetPeriod
import com.finance.tracker.model.*
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

object ServiceTestUtils {
    
    // User utilities
    fun createTestUser(
        id: UUID = UUID.randomUUID(),
        email: String = "test@example.com",
        name: String = "Test User"
    ): User {
        return User(
            id = id,
            email = email,
            passwordHash = "encodedPassword123",
            name = name,
            createdAt = LocalDateTime.now(),
            isActive = true
        )
    }
    
    // Transaction utilities
    fun createTestTransaction(
        user: User,
        amount: BigDecimal = BigDecimal("100.00"),
        type: TransactionType = TransactionType.EXPENSE,
        category: String = "Test Category"
    ): Transaction {
        return Transaction(
            id = UUID.randomUUID(),
            amount = amount,
            type = type,
            category = category,
            description = "Test transaction",
            date = LocalDate.now(),
            user = user,
            createdAt = LocalDateTime.now()
        )
    }
    
    // Budget utilities
    fun createTestBudget(
        user: User,
        amount: BigDecimal = BigDecimal("500.00"),
        period: BudgetPeriod = BudgetPeriod.MONTHLY,
        category: String = "Test Category"
    ): Budget {
        return Budget(
            id = UUID.randomUUID(),
            name = "Test Budget",
            amount = amount,
            period = period,
            category = category,
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusMonths(1),
            user = user,
            createdAt = LocalDateTime.now()
        )
    }
    
    // DTO utilities
    fun createTransactionDTO(
        userId: UUID,
        amount: BigDecimal = BigDecimal("100.00"),
        type: TransactionType = TransactionType.EXPENSE
    ): TransactionDTO {
        return TransactionDTO(
            id = null,
            amount = amount,
            type = type,
            category = "Test Category",
            description = "Test Description",
            date = LocalDate.now(),
            userId = userId
        )
    }
    
    fun createBudgetDTO(
        userId: UUID,
        amount: BigDecimal = BigDecimal("500.00"),
        period: BudgetPeriod = BudgetPeriod.MONTHLY
    ): BudgetDTO {
        return BudgetDTO(
            id = null,
            name = "Test Budget",
            amount = amount,
            period = period,
            category = "Test Category",
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusMonths(1),
            userId = userId
        )
    }
}