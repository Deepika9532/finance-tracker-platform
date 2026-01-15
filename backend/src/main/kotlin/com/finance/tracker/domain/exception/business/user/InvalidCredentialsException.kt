package com.financetracker.exception.user

import com.financetracker.exception.DomainException

/**
 * Thrown when provided credentials are invalid during authentication
 */
class InvalidCredentialsException(
    message: String = "Invalid email or password",
    code: String = "INVALID_CREDENTIALS"
) : DomainException(message, code) {
    
    companion object {
        fun forEmail(email: String): InvalidCredentialsException {
            return InvalidCredentialsException(
                message = "Invalid credentials for email: $email",
                details = mapOf("email" to email)
            )
        }
    }
}