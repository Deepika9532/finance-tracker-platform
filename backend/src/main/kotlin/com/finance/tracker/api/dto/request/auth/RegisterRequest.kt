// src/main/kotlin/com/finance/tracker/api/dto/request/auth/RegisterRequest.kt
package com.finance.tracker.api.dto.request.auth

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

data class RegisterRequest(
    @field:NotBlank(message = "Username is required")
    @field:Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    val username: String,
    
    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Email should be valid")
    @field:Size(max = 100, message = "Email must be less than 100 characters")
    val email: String,
    
    @field:NotBlank(message = "Password is required")
    @field:Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    @field:Pattern(
        regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}$",
        message = "Password must contain at least one digit, one lowercase, one uppercase, one special character and no whitespace"
    )
    val password: String,
    
    @field:NotBlank(message = "First name is required")
    @field:Size(max = 50, message = "First name must be less than 50 characters")
    val firstName: String,
    
    @field:NotBlank(message = "Last name is required")
    @field:Size(max = 50, message = "Last name must be less than 50 characters")
    val lastName: String,
    
    @field:Size(min = 3, max = 3, message = "Currency must be 3 characters")
    val currency: String = "USD",
    
    val monthlyIncome: Double? = 0.0
)