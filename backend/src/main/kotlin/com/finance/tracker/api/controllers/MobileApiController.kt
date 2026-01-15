package com.finance.tracker.api.controllers

import com.finance.tracker.api.dto.request.transaction.AddTransactionRequest
import com.finance.tracker.api.dto.response.transaction.TransactionResponse
import com.finance.tracker.application.service.auth.AuthService
import com.finance.tracker.application.service.mobile.MobileSyncService
import com.finance.tracker.domain.entities.Transaction
import com.finance.tracker.domain.entities.User
import kotlinx.coroutines.runBlocking
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDate
import java.util.*

@RestController
@RequestMapping("/api/mobile")
class MobileApiController(
    private val mobileSyncService: MobileSyncService,
    private val authService: AuthService
) {
    
    @GetMapping("/transactions")
    fun getTransactions(
        @RequestHeader("Authorization") token: String,
        @RequestParam(required = false) startDate: LocalDate?,
        @RequestParam(required = false) endDate: LocalDate?
    ): ResponseEntity<List<TransactionResponse>> {
        val user = authService.validateToken(token)
        
        val transactions = mobileSyncService.getTransactionsForMobile(
            userId = user.id,
            startDate = startDate,
            endDate = endDate
        )
        
        val responses = transactions.map { 
            TransactionResponse.fromTransaction(it) 
        }
        
        return ResponseEntity.ok(responses)
    }
    
    @PostMapping("/sync")
    fun syncTransactions(
        @RequestHeader("Authorization") token: String,
        @RequestBody transactions: List<AddTransactionRequest>
    ): ResponseEntity<Map<String, Any>> {
        val user = authService.validateToken(token)
        
        // Convert AddTransactionRequest to Transaction entities
        val transactionEntities = transactions.map { req ->
            Transaction(
                id = UUID.randomUUID(),
                user = user,
                amount = req.amount,
                description = req.description,
                date = req.date,
                transactionType = req.type,
                paymentMethod = req.paymentMethod,
                notes = req.notes,
                location = req.location,
                tags = req.tags?.toMutableSet() ?: mutableSetOf(),
                isRecurring = req.isRecurring ?: false,
                isPending = req.isPending ?: false,
                isVerified = req.isVerified ?: true,
                isFlagged = req.isFlagged ?: false
            )
        }
        
        val result = runBlocking {
            mobileSyncService.syncTransactionsFromMobile(user, transactionEntities)
        }
        
        return ResponseEntity.ok(result)
    }
    
    @GetMapping("/insights")
    fun getInsights(
        @RequestHeader("Authorization") token: String
    ): ResponseEntity<Map<String, Any>> {
        val user = authService.validateToken(token)
        
        val insights = runBlocking {
            mobileSyncService.getInsightsForMobile(user.id.toString())
        }
        
        return ResponseEntity.ok(insights)
    }
    
    @GetMapping("/dashboard")
    fun getDashboardData(
        @RequestHeader("Authorization") token: String
    ): ResponseEntity<Map<String, Any>> {
        val user = authService.validateToken(token)
        
        val insights = runBlocking {
            mobileSyncService.getInsightsForMobile(user.id.toString())
        }
        
        val transactions = mobileSyncService.getTransactionsForMobile(
            userId = user.id,
            startDate = LocalDate.now().minusDays(30),
            endDate = LocalDate.now()
        )
        
        val dashboardData = mapOf(
            "insights" to insights,
            "recentTransactions" to transactions.take(10).map { TransactionResponse.fromTransaction(it) },
            "transactionCount" to transactions.size,
            "monthlyTotal" to transactions.sumOf { it.amount },
            "user" to mapOf(
                "id" to user.id,
                "email" to user.email,
                "name" to "${user.firstName} ${user.lastName}"
            )
        )
        
        return ResponseEntity.ok(dashboardData)
    }
}

// Placeholder data classes that would normally be in the DTO package
data class TransactionResponse(
    val id: UUID,
    val amount: Double,
    val description: String,
    val date: LocalDate,
    val type: String,
    val category: String? = null,
    val paymentMethod: String? = null,
    val notes: String? = null,
    val isRecurring: Boolean = false,
    val isPending: Boolean = false
) {
    companion object {
        fun fromTransaction(transaction: Transaction): TransactionResponse {
            return TransactionResponse(
                id = transaction.id,
                amount = transaction.amount,
                description = transaction.description,
                date = transaction.date,
                type = transaction.transactionType.name,
                category = transaction.category?.name,
                paymentMethod = transaction.paymentMethod,
                notes = transaction.notes,
                isRecurring = transaction.isRecurring,
                isPending = transaction.isPending
            )
        }
    }
}