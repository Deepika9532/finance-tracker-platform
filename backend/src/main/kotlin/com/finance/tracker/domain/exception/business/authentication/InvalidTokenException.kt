package com.financeapp.domain.exception.business.authentication

import com.financeapp.domain.exception.business.BusinessException
import org.springframework.http.HttpStatus

/**
 * Exception thrown when an authentication token is invalid or malformed.
 * This includes cases where the token signature is invalid, token format is incorrect,
 * or token claims are invalid.
 *
 * @param message Detail message about why the token is invalid
 * @param errorCode Specific error code for client handling
 * @param cause The underlying cause of the invalid token
 */
class InvalidTokenException(
    message: String = "Invalid authentication token",
    errorCode: String = "AUTH_INVALID_TOKEN",
    cause: Throwable? = null
) : BusinessException(
    message = message,
    errorCode = errorCode,
    httpStatus = HttpStatus.UNAUTHORIZED,
    cause = cause
) {
    companion object {
        fun malformed(details: String? = null): InvalidTokenException {
            return InvalidTokenException(
                message = "Token is malformed${details?.let { ": $it" } ?: ""}",
                errorCode = "AUTH_TOKEN_MALFORMED"
            )
        }
        
        fun signatureInvalid(): InvalidTokenException {
            return InvalidTokenException(
                message = "Token signature verification failed",
                errorCode = "AUTH_TOKEN_SIGNATURE_INVALID"
            )
        }
        
        fun claimsInvalid(reason: String): InvalidTokenException {
            return InvalidTokenException(
                message = "Token claims are invalid: $reason",
                errorCode = "AUTH_TOKEN_CLAIMS_INVALID"
            )
        }
        
        fun notYetValid(): InvalidTokenException {
            return InvalidTokenException(
                message = "Token is not yet valid",
                errorCode = "AUTH_TOKEN_NOT_YET_VALID"
            )
        }
    }
}