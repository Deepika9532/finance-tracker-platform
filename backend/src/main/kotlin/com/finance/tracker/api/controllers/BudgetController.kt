package com.finance.tracker.api.controllers

import com.finance.tracker.api.models.*
import com.finance.tracker.core.services.BudgetService
import com.finance.tracker.core.services.AuthService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.YearMonth
import java.util.UUID

@RestController
@RequestMapping("/api/budgets")
class BudgetController(
    private val budgetService: BudgetService,
    private val authService: AuthService
) {
    
    @GetMapping
    fun getBudgets(
        @RequestHeader("Authorization") token: String,
        @RequestParam(required = false) month: Int?,
        @RequestParam(required = false) year: Int?
    ): ResponseEntity<List<BudgetResponse>> {
        val user = authService.validateToken(token)
        val budgets = budgetService.getBudgets(user.id!!, month, year)
        return ResponseEntity.ok(budgets.map { BudgetResponse.fromBudget(it) })
    }
    
    @GetMapping("/{id}")
    fun getBudget(
        @RequestHeader("Authorization") token: String,
        @PathVariable id: UUID
    ): ResponseEntity<BudgetResponse> {
        val user = authService.validateToken(token)
        val budget = budgetService.getBudget(user.id!!, id)
        return ResponseEntity.ok(BudgetResponse.fromBudget(budget))
    }
    
    @PostMapping
    fun createBudget(
        @RequestHeader("Authorization") token: String,
        @Valid @RequestBody request: CreateBudgetRequest
    ): ResponseEntity<BudgetResponse> {
        val user = authService.validateToken(token)
        val budget = budgetService.createBudget(user.id!!, request)
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(BudgetResponse.fromBudget(budget))
    }
    
    @PutMapping("/{id}")
    fun updateBudget(
        @RequestHeader("Authorization") token: String,
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdateBudgetRequest
    ): ResponseEntity<BudgetResponse> {
        val user = authService.validateToken(token)
        val budget = budgetService.updateBudget(user.id!!, id, request)
        return ResponseEntity.ok(BudgetResponse.fromBudget(budget))
    }
    
    @DeleteMapping("/{id}")
    fun deleteBudget(
        @RequestHeader("Authorization") token: String,
        @PathVariable id: UUID
    ): ResponseEntity<Void> {
        val user = authService.validateToken(token)
        budgetService.deleteBudget(user.id!!, id)
        return ResponseEntity.noContent().build()
    }
    
    @GetMapping("/analysis")
    fun getBudgetAnalysis(
        @RequestHeader("Authorization") token: String,
        @RequestParam month: Int,
        @RequestParam year: Int
    ): ResponseEntity<List<BudgetAnalysisResponse>> {
        val user = authService.validateToken(token)
        val analysis = budgetService.getBudgetAnalysis(user.id!!, month, year)
        return ResponseEntity.ok(analysis)
    }
    
    @PostMapping("/copy")
    fun copyBudgetToNextMonth(
        @RequestHeader("Authorization") token: String,
        @RequestParam fromMonth: Int,
        @RequestParam fromYear: Int
    ): ResponseEntity<List<BudgetResponse>> {
        val user = authService.validateToken(token)
        val budgets = budgetService.copyBudgetsToNextMonth(user.id!!, fromMonth, fromYear)
        return ResponseEntity.ok(budgets.map { BudgetResponse.fromBudget(it) })
    }
}