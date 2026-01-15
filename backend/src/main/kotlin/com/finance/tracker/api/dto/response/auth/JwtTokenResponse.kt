package com.finance.tracker.api.dto.response.auth

data class JwtTokenResponse(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String = "Bearer",
    val expiresIn: Long
)