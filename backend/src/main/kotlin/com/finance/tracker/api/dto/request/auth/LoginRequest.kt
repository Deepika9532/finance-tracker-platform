// src/main/kotlin/com/finance/tracker/api/dto/request/auth/LoginRequest.kt
package com.finance.tracker.api.dto.request.auth

import jakarta.validation.constraints.NotBlank

data class LoginRequest(
    @field:NotBlank(message = "Email or username is required")
    val emailOrUsername: String,
    
    @field:NotBlank(message = "Password is required")
    val password: String,
    
    val rememberMe: Boolean = false
)