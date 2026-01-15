// src/main/kotlin/com/finance/tracker/api/dto/request/category/UpdateCategoryRequest.kt
package com.finance.tracker.api.dto.request.category

import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

data class UpdateCategoryRequest(
    @field:Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
    val name: String? = null,
    
    @field:Size(max = 500, message = "Description must be less than 500 characters")
    val description: String? = null,
    
    @field:Pattern(regexp = "INCOME|EXPENSE", message = "Type must be either INCOME or EXPENSE")
    val type: String? = null,
    
    @field:Size(max = 50, message = "Icon must be less than 50 characters")
    val icon: String? = null,
    
    @field:Pattern(
        regexp = "^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})$",
        message = "Color must be a valid hex color code"
    )
    val color: String? = null
)