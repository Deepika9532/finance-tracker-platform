package com.financeapp.domain.exception.business.authentication

import com.financeapp.domain.exception.business.BusinessException
import org.springframework.http.HttpStatus

/**
 * Exception thrown when an authentication token has expired.
 * This should trigger token refresh flow on the client side.
 *
 * @param message Detail message about the expired token
 * @param errorCode Specific error code for client handling
 */
class TokenExpiredException(
    message: String = "Authentication token has expired",
    errorCode: String = "AUTH_TOKEN_EXPIRED"
) : BusinessException(
    message = message,
    errorCode = errorCode,
    httpStatus = HttpStatus.UNAUTHORIZED
) {
    companion object {
        fun withTokenType(tokenType: String): TokenExpiredException {
            return TokenExpiredException(
                message = "$tokenType token has expired",
                errorCode = "AUTH_${tokenType.uppercase()}_EXPIRED"
            )
        }
        
        fun accessToken(): TokenExpiredException = withTokenType("Access")
        fun refreshToken(): TokenExpiredException = withTokenType("Refresh")
    }
}