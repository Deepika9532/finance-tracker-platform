package com.finance.tracker.api.controllers

import com.finance.tracker.api.models.*
import com.finance.tracker.core.services.TransactionService
import com.finance.tracker.core.services.CategoryService
import com.finance.tracker.core.services.AuthService
import jakarta.validation.Valid
import org.springframework.data.domain.Pageable
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDate
import java.util.UUID

@RestController
@RequestMapping("/api/transactions")
class TransactionController(
    private val transactionService: TransactionService,
    private val categoryService: CategoryService,
    private val authService: AuthService
) {
    
    @GetMapping
    fun getTransactions(
        @RequestHeader("Authorization") token: String,
        @RequestParam(required = false) startDate: @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate?,
        @RequestParam(required = false) endDate: @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate?,
        @RequestParam(required = false) categoryId: UUID?,
        @RequestParam(required = false) type: String?,
        pageable: Pageable
    ): ResponseEntity<PageResponse<TransactionResponse>> {
        val user = authService.validateToken(token)
        val transactions = transactionService.getTransactions(
            userId = user.id!!,
            startDate = startDate,
            endDate = endDate,
            categoryId = categoryId,
            type = type,
            pageable = pageable
        )
        return ResponseEntity.ok(PageResponse.fromPage(transactions.map { TransactionResponse.fromTransaction(it) }))
    }
    
    @GetMapping("/{id}")
    fun getTransaction(
        @RequestHeader("Authorization") token: String,
        @PathVariable id: UUID
    ): ResponseEntity<TransactionResponse> {
        val user = authService.validateToken(token)
        val transaction = transactionService.getTransaction(user.id!!, id)
        return ResponseEntity.ok(TransactionResponse.fromTransaction(transaction))
    }
    
    @PostMapping
    fun createTransaction(
        @RequestHeader("Authorization") token: String,
        @Valid @RequestBody request: CreateTransactionRequest
    ): ResponseEntity<TransactionResponse> {
        val user = authService.validateToken(token)
        val transaction = transactionService.createTransaction(user.id!!, request)
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(TransactionResponse.fromTransaction(transaction))
    }
    
    @PutMapping("/{id}")
    fun updateTransaction(
        @RequestHeader("Authorization") token: String,
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdateTransactionRequest
    ): ResponseEntity<TransactionResponse> {
        val user = authService.validateToken(token)
        val transaction = transactionService.updateTransaction(user.id!!, id, request)
        return ResponseEntity.ok(TransactionResponse.fromTransaction(transaction))
    }
    
    @DeleteMapping("/{id}")
    fun deleteTransaction(
        @RequestHeader("Authorization") token: String,
        @PathVariable id: UUID
    ): ResponseEntity<Void> {
        val user = authService.validateToken(token)
        transactionService.deleteTransaction(user.id!!, id)
        return ResponseEntity.noContent().build()
    }
    
    @GetMapping("/summary")
    fun getTransactionSummary(
        @RequestHeader("Authorization") token: String,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) startDate: LocalDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) endDate: LocalDate
    ): ResponseEntity<TransactionSummaryResponse> {
        val user = authService.validateToken(token)
        val summary = transactionService.getTransactionSummary(user.id!!, startDate, endDate)
        return ResponseEntity.ok(summary)
    }
    
    @GetMapping("/recurring")
    fun getRecurringTransactions(
        @RequestHeader("Authorization") token: String
    ): ResponseEntity<List<TransactionResponse>> {
        val user = authService.validateToken(token)
        val transactions = transactionService.getRecurringTransactions(user.id!!)
        return ResponseEntity.ok(transactions.map { TransactionResponse.fromTransaction(it) })
    }
}