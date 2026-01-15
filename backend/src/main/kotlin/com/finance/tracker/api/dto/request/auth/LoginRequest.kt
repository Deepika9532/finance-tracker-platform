package com.finance.tracker.api.dto.request.auth

data class LoginRequest(
    val emailOrUsername: String,
    val password: String,
    val rememberMe: Boolean = false
)