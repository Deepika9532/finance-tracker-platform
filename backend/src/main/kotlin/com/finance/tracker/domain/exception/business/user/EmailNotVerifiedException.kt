package com.financetracker.exception.user

import com.financetracker.exception.DomainException

/**
 * Thrown when a user attempts to access a feature that requires email verification
 */
class EmailNotVerifiedException(
    email: String
) : DomainException(
    message = "Email '$email' is not verified. Please verify your email address.",
    code = "EMAIL_NOT_VERIFIED",
    details = mapOf(
        "email" to email,
        "requiresVerification" to true,
        "verificationType" to "EMAIL"
    )
) {
    constructor(userId: String, email: String) : this(email) {
        // You could enhance this with more details if needed
    }
}