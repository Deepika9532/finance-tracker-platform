package com.financetracker.exception

import java.time.Instant

/**
 * Base class for all domain-specific exceptions in the application.
 * All business logic exceptions should extend this class.
 */
sealed class DomainException(
    message: String,
    val code: String,
    val details: Map<String, Any>? = null,
    cause: Throwable? = null
) : RuntimeException(message, cause) {
    
    val timestamp: Instant = Instant.now()
    
    /**
     * HTTP-specific domain exceptions
     */
    abstract class Http(
        message: String,
        code: String,
        val httpStatus: Int,
        details: Map<String, Any>? = null,
        cause: Throwable? = null
    ) : DomainException(message, code, details, cause)
    
    /**
     * Business-specific domain exceptions
     */
    abstract class Business(
        message: String,
        code: String,
        details: Map<String, Any>? = null,
        cause: Throwable? = null
    ) : DomainException(message, code, details, cause)
    
    /**
     * Validation-specific domain exceptions
     */
    abstract class Validation(
        message: String,
        code: String,
        details: Map<String, Any>? = null,
        cause: Throwable? = null
    ) : DomainException(message, code, details, cause)
    
    /**
     * System-specific domain exceptions
     */
    abstract class System(
        message: String,
        code: String,
        details: Map<String, Any>? = null,
        cause: Throwable? = null
    ) : DomainException(message, code, details, cause)
    
    companion object {
        /**
         * Creates a detailed map with exception information
         */
        fun createDetails(
            entity: String? = null,
            entityId: String? = null,
            field: String? = null,
            value: Any? = null,
            additionalDetails: Map<String, Any>? = null
        ): Map<String, Any> {
            val details = mutableMapOf<String, Any>()
            
            entity?.let { details["entity"] = it }
            entityId?.let { details["entityId"] = it }
            field?.let { details["field"] = it }
            value?.let { details["value"] = it.toString() }
            
            additionalDetails?.forEach { (key, value) ->
                details[key] = value
            }
            
            return details
        }
        
        /**
         * Helper method to build consistent error messages
         */
        fun buildMessage(
            entity: String,
            operation: String,
            reason: String
        ): String {
            return "$operation failed for $entity. Reason: $reason"
        }
    }
    
    /**
     * Converts this domain exception to an ApiError response
     */
    fun toApiError(): ApiError {
        return ApiError(
            code = this.code,
            message = this.message,
            timestamp = this.timestamp,
            details = this.details,
            path = null // Will be set by exception handler
        )
    }
}