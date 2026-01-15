package com.financeapp.domain.exception.business.authentication

import com.financeapp.domain.exception.business.BusinessException
import org.springframework.http.HttpStatus
import java.time.Instant

/**
 * Exception thrown when a user session has expired.
 * This is typically used for session-based authentication where the session
 * has timed out due to inactivity or exceeded maximum session duration.
 *
 * @param message Detail message about the expired session
 * @param errorCode Specific error code for client handling
 * @param sessionId Optional session identifier for logging purposes
 * @param expirationTime When the session expired
 */
class SessionExpiredException(
    message: String = "User session has expired",
    errorCode: String = "AUTH_SESSION_EXPIRED",
    val sessionId: String? = null,
    val expirationTime: Instant? = null
) : BusinessException(
    message = message,
    errorCode = errorCode,
    httpStatus = HttpStatus.UNAUTHORIZED
) {
    companion object {
        fun dueToInactivity(
            sessionId: String? = null,
            inactivityDuration: Long? = null
        ): SessionExpiredException {
            val msg = buildString {
                append("Session expired due to inactivity")
                inactivityDuration?.let { append(" after $it minutes") }
            }
            return SessionExpiredException(
                message = msg,
                errorCode = "AUTH_SESSION_INACTIVE",
                sessionId = sessionId,
                expirationTime = Instant.now()
            )
        }
        
        fun dueToTimeout(
            sessionId: String? = null,
            maxDuration: Long? = null
        ): SessionExpiredException {
            val msg = buildString {
                append("Session expired due to maximum duration")
                maxDuration?.let { append(" of $it hours") }
            }
            return SessionExpiredException(
                message = msg,
                errorCode = "AUTH_SESSION_TIMEOUT",
                sessionId = sessionId,
                expirationTime = Instant.now()
            )
        }
        
        fun invalidated(sessionId: String? = null): SessionExpiredException {
            return SessionExpiredException(
                message = "Session has been invalidated",
                errorCode = "AUTH_SESSION_INVALIDATED",
                sessionId = sessionId
            )
        }
    }
    
    override fun toString(): String {
        return buildString {
            append(super.toString())
            sessionId?.let { append(", sessionId=$it") }
            expirationTime?.let { append(", expirationTime=$it") }
        }
    }
}
