// src/main/kotlin/com/finance/tracker/api/dto/request/transaction/TransactionSearchRequest.kt
package com.finance.tracker.api.dto.request.transaction

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class TransactionSearchRequest(
    @field:NotBlank(message = "Search query is required")
    @field:Size(min = 2, max = 100, message = "Search query must be between 2 and 100 characters")
    val query: String,
    
    val searchInDescription: Boolean = true,
    val searchInNotes: Boolean = true,
    val searchInTags: Boolean = true,
    val searchInLocation: Boolean = true,
    
    @field:Min(value = 0, message = "Page must be greater than or equal to 0")
    val page: Int = 0,
    
    @field:Min(value = 1, message = "Size must be greater than or equal to 1")
    @field:Max(value = 50, message = "Size must be less than or equal to 50")
    val size: Int = 20
)