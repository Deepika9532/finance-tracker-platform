// src/main/kotlin/com/finance/tracker/api/dto/response/auth/JwtTokenResponse.kt
package com.finance.tracker.api.dto.response.auth

import com.fasterxml.jackson.annotation.JsonProperty
import java.time.Instant

data class JwtTokenResponse(
    @JsonProperty("access_token")
    val accessToken: String,
    
    @JsonProperty("token_type")
    val tokenType: String = "Bearer",
    
    @JsonProperty("expires_in")
    val expiresIn: Long,
    
    @JsonProperty("refresh_token")
    val refreshToken: String? = null,
    
    @JsonProperty("refresh_token_expires_in")
    val refreshTokenExpiresIn: Long? = null,
    
    val scope: String = "read write",
    
    @JsonProperty("issued_at")
    val issuedAt: Instant = Instant.now()
)