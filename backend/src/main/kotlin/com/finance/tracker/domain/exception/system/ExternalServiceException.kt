package com.financetracker.exception.system

import com.financetracker.exception.DomainException

/**
 * Thrown when an external service call fails
 */
class ExternalServiceException(
    serviceName: String,
    operation: String,
    statusCode: Int? = null,
    responseBody: String? = null,
    cause: Throwable? = null
) : SystemException(
    message = "External service '$serviceName' failed during '$operation'",
    code = "EXTERNAL_SERVICE_ERROR",
    details = buildDetails(serviceName, operation, statusCode, responseBody),
    cause = cause
) {
    companion object {
        private fun buildDetails(
            serviceName: String,
            operation: String,
            statusCode: Int?,
            responseBody: String?
        ): Map<String, Any> {
            val details = mutableMapOf<String, Any>(
                "serviceName" to serviceName,
                "operation" to operation,
                "timestamp" to System.currentTimeMillis()
            )
            
            statusCode?.let { details["statusCode"] = it }
            responseBody?.let { details["responseBody"] = it }
            
            details["suggestion"] = "Check external service status and configuration"
            return details
        }
        
        fun timeout(serviceName: String, operation: String, timeoutMillis: Long): ExternalServiceException {
            return ExternalServiceException(
                serviceName = serviceName,
                operation = operation,
                statusCode = 504
            ).apply {
                this.message = "External service '$serviceName' timed out after ${timeoutMillis}ms during '$operation'"
                this.details?.plus(
                    mapOf(
                        "timeoutMillis" to timeoutMillis,
                        "errorType" to "TIMEOUT"
                    )
                )
            }
        }
        
        fun connectionFailed(serviceName: String, operation: String, cause: Throwable): ExternalServiceException {
            return ExternalServiceException(
                serviceName = serviceName,
                operation = operation,
                cause = cause
            ).apply {
                this.message = "Connection to service '$serviceName' failed during '$operation'"
                this.details?.plus(
                    mapOf(
                        "errorType" to "CONNECTION_FAILED",
                        "cause" to cause.message
                    )
                )
            }
        }
        
        fun invalidResponse(serviceName: String, operation: String, response: String): ExternalServiceException {
            return ExternalServiceException(
                serviceName = serviceName,
                operation = operation,
                responseBody = response
            ).apply {
                this.message = "Invalid response from service '$serviceName' during '$operation'"
                this.details?.plus(
                    mapOf(
                        "errorType" to "INVALID_RESPONSE",
                        "responseLength" to response.length
                    )
                )
            }
        }
        
        fun authenticationFailed(serviceName: String, operation: String): ExternalServiceException {
            return ExternalServiceException(
                serviceName = serviceName,
                operation = operation,
                statusCode = 401
            ).apply {
                this.message = "Authentication failed for service '$serviceName' during '$operation'"
                this.details?.plus(
                    mapOf(
                        "errorType" to "AUTHENTICATION_FAILED",
                        "suggestion" to "Check API keys or credentials"
                    )
                )
            }
        }
        
        fun quotaExceeded(serviceName: String, operation: String, limit: String): ExternalServiceException {
            return ExternalServiceException(
                serviceName = serviceName,
                operation = operation,
                statusCode = 429
            ).apply {
                this.message = "Service quota exceeded for '$serviceName' during '$operation'. Limit: $limit"
                this.details?.plus(
                    mapOf(
                        "errorType" to "QUOTA_EXCEEDED",
                        "limit" to limit,
                        "suggestion" to "Upgrade service plan or reduce request frequency"
                    )
                )
            }
        }
    }
}