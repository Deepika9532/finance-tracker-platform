package com.finance.tracker.api.controllers

import com.finance.tracker.api.models.*
import com.finance.tracker.core.services.CategoryService
import com.finance.tracker.core.services.AuthService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/categories")
class CategoryController(
    private val categoryService: CategoryService,
    private val authService: AuthService
) {
    
    @GetMapping
    fun getCategories(
        @RequestHeader("Authorization") token: String,
        @RequestParam(required = false) type: String?,
        @RequestParam(required = false, defaultValue = "true") includeDefault: Boolean
    ): ResponseEntity<List<CategoryResponse>> {
        val user = authService.validateToken(token)
        val categories = categoryService.getCategories(user.id!!, type, includeDefault)
        return ResponseEntity.ok(categories.map { CategoryResponse.fromCategory(it) })
    }
    
    @GetMapping("/default")
    fun getDefaultCategories(): ResponseEntity<List<CategoryResponse>> {
        val categories = categoryService.getDefaultCategories()
        return ResponseEntity.ok(categories.map { CategoryResponse.fromCategory(it) })
    }
    
    @PostMapping
    fun createCategory(
        @RequestHeader("Authorization") token: String,
        @Valid @RequestBody request: CreateCategoryRequest
    ): ResponseEntity<CategoryResponse> {
        val user = authService.validateToken(token)
        val category = categoryService.createCategory(user.id!!, request)
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(CategoryResponse.fromCategory(category))
    }
    
    @PutMapping("/{id}")
    fun updateCategory(
        @RequestHeader("Authorization") token: String,
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdateCategoryRequest
    ): ResponseEntity<CategoryResponse> {
        val user = authService.validateToken(token)
        val category = categoryService.updateCategory(user.id!!, id, request)
        return ResponseEntity.ok(CategoryResponse.fromCategory(category))
    }
    
    @DeleteMapping("/{id}")
    fun deleteCategory(
        @RequestHeader("Authorization") token: String,
        @PathVariable id: UUID
    ): ResponseEntity<Void> {
        val user = authService.validateToken(token)
        categoryService.deleteCategory(user.id!!, id)
        return ResponseEntity.noContent().build()
    }
    
    @GetMapping("/stats")
    fun getCategoryStats(
        @RequestHeader("Authorization") token: String,
        @RequestParam months: Int = 6
    ): ResponseEntity<List<CategoryStatsResponse>> {
        val user = authService.validateToken(token)
        val stats = categoryService.getCategoryStats(user.id!!, months)
        return ResponseEntity.ok(stats)
    }
}