// src/main/kotlin/com/finance/tracker/api/dto/request/auth/RefreshTokenRequest.kt
package com.finance.tracker.api.dto.request.auth

import jakarta.validation.constraints.NotBlank

data class RefreshTokenRequest(
    @field:NotBlank(message = "Refresh token is required")
    val refreshToken: String
)