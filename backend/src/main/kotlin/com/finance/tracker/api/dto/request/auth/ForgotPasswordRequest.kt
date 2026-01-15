// src/main/kotlin/com/finance/tracker/api/dto/request/auth/ForgotPasswordRequest.kt
package com.finance.tracker.api.dto.request.auth

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank

data class ForgotPasswordRequest(
    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Email should be valid")
    val email: String
)