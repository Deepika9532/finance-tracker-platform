package com.financetracker.exception.validation

import com.financetracker.exception.DomainException

/**
 * Thrown when email validation fails
 */
class InvalidEmailException(
    email: String,
    reason: String
) : ValidationException(
    message = "Invalid email address: $email. Reason: $reason",
    code = "INVALID_EMAIL",
    details = buildDetails(email, reason)
) {
    companion object {
        private fun buildDetails(email: String, reason: String): Map<String, Any> {
            return mapOf(
                "email" to email,
                "reason" to reason,
                "validationRule" to "RFC 5322 email format",
                "suggestion" to "Enter a valid email address (e.g., user@example.com)"
            )
        }
        
        fun format(email: String): InvalidEmailException {
            return InvalidEmailException(
                email = email,
                reason = "Invalid email format"
            )
        }
        
        fun domain(email: String, domain: String): InvalidEmailException {
            return InvalidEmailException(
                email = email,
                reason = "Invalid domain: $domain"
            )
        }
        
        fun disposable(email: String): InvalidEmailException {
            return InvalidEmailException(
                email = email,
                reason = "Disposable email addresses are not allowed"
            )
        }
        
        fun blacklisted(email: String): InvalidEmailException {
            return InvalidEmailException(
                email = email,
                reason = "Email address is blacklisted"
            )
        }
        
        fun tooLong(email: String, maxLength: Int): InvalidEmailException {
            return InvalidEmailException(
                email = email,
                reason = "Email address exceeds maximum length of $maxLength characters"
            )
        }
        
        fun missingAtSymbol(email: String): InvalidEmailException {
            return InvalidEmailException(
                email = email,
                reason = "Missing '@' symbol"
            )
        }
        
        fun missingDomain(email: String): InvalidEmailException {
            return InvalidEmailException(
                email = email,
                reason = "Missing domain part"
            )
        }
        
        fun missingLocalPart(email: String): InvalidEmailException {
            return InvalidEmailException(
                email = email,
                reason = "Missing local part (before @)"
            )
        }
    }
}