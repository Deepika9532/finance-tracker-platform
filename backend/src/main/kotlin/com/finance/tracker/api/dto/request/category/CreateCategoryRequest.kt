// src/main/kotlin/com/finance/tracker/api/dto/request/category/CreateCategoryRequest.kt
package com.finance.tracker.api.dto.request.category

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

data class CreateCategoryRequest(
    @field:NotBlank(message = "Name is required")
    @field:Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
    val name: String,
    
    @field:Size(max = 500, message = "Description must be less than 500 characters")
    val description: String? = null,
    
    @field:NotBlank(message = "Type is required")
    @field:Pattern(regexp = "INCOME|EXPENSE", message = "Type must be either INCOME or EXPENSE")
    val type: String,
    
    @field:Size(max = 50, message = "Icon must be less than 50 characters")
    val icon: String? = null,
    
    @field:Pattern(
        regexp = "^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})$",
        message = "Color must be a valid hex color code"
    )
    val color: String? = "#4CAF50",
    
    val isDefault: Boolean = false,
    
    @field:Size(max = 50, message = "Parent category must be less than 50 characters")
    val parentCategory: String? = null,
    
    val systemCategory: Boolean = false
)