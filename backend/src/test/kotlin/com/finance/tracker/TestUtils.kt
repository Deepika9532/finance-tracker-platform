// test/kotlin/com/finance/tracker/TestUtils.kt
package com.finance.tracker

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*
import com.finance.tracker.dto.*
import com.finance.tracker.enums.TransactionType
import com.finance.tracker.enums.BudgetPeriod

object TestUtils {
    
    fun createTransactionDTO(
        id: UUID? = null,
        amount: BigDecimal = BigDecimal("100.00"),
        type: TransactionType = TransactionType.EXPENSE,
        category: String = "Test Category",
        description: String = "Test Description",
        date: LocalDate = LocalDate.now(),
        userId: UUID = UUID.randomUUID()
    ) = TransactionDTO(
        id = id,
        amount = amount,
        type = type,
        category = category,
        description = description,
        date = date,
        userId = userId
    )
    
    fun createBudgetDTO(
        id: UUID? = null,
        name: String = "Test Budget",
        amount: BigDecimal = BigDecimal("500.00"),
        period: BudgetPeriod = BudgetPeriod.MONTHLY,
        category: String = "Test Category",
        startDate: LocalDate = LocalDate.now(),
        endDate: LocalDate = LocalDate.now().plusMonths(1),
        userId: UUID = UUID.randomUUID()
    ) = BudgetDTO(
        id = id,
        name = name,
        amount = amount,
        period = period,
        category = category,
        startDate = startDate,
        endDate = endDate,
        userId = userId
    )
    
    fun createAuthRequest(
        email: String = "test@example.com",
        password: String = "Password123!"
    ) = AuthRequest(email = email, password = password)
    
    fun createRegisterRequest(
        email: String = "test@example.com",
        password: String = "Password123!",
        name: String = "Test User"
    ) = RegisterRequest(email = email, password = password, name = name)
}