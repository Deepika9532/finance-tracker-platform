package com.financetracker.exception

import com.fasterxml.jackson.annotation.JsonInclude
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Standard API error response format for all exceptions
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
data class ApiError(
    /**
     * Application-specific error code
     */
    val code: String,
    
    /**
     * Human-readable error message
     */
    val message: String,
    
    /**
     * When the error occurred (ISO 8601 format)
     */
    val timestamp: Instant,
    
    /**
     * HTTP status code
     */
    val status: Int? = null,
    
    /**
     * API endpoint path where the error occurred
     */
    val path: String? = null,
    
    /**
     * Additional error details for debugging
     */
    val details: Map<String, Any>? = null,
    
    /**
     * Sub-errors for validation failures (e.g., field-level errors)
     */
    val subErrors: List<ApiSubError>? = null
) {
    /**
     * Formats the timestamp as ISO 8601 string
     */
    val timestampFormatted: String
        get() = DateTimeFormatter.ISO_INSTANT
            .withZone(ZoneId.of("UTC"))
            .format(timestamp)
    
    companion object {
        /**
         * Creates an ApiError from a DomainException
         */
        fun fromDomainException(
            ex: DomainException,
            status: Int? = null,
            path: String? = null
        ): ApiError {
            return ApiError(
                code = ex.code,
                message = ex.message ?: "An error occurred",
                timestamp = ex.timestamp,
                status = status,
                path = path,
                details = ex.details,
                subErrors = null
            )
        }
        
        /**
         * Creates an ApiError for validation failures with field-level errors
         */
        fun validationError(
            message: String,
            subErrors: List<ApiSubError>,
            path: String? = null
        ): ApiError {
            return ApiError(
                code = "VALIDATION_FAILED",
                message = message,
                timestamp = Instant.now(),
                status = 400,
                path = path,
                details = mapOf("errorType" to "VALIDATION"),
                subErrors = subErrors
            )
        }
        
        /**
         * Creates an ApiError for system/internal errors
         */
        fun internalError(
            message: String = "Internal server error",
            errorId: String? = null,
            path: String? = null
        ): ApiError {
            val details = mutableMapOf<String, Any>()
            errorId?.let { details["errorId"] = it }
            
            return ApiError(
                code = "INTERNAL_SERVER_ERROR",
                message = message,
                timestamp = Instant.now(),
                status = 500,
                path = path,
                details = if (details.isNotEmpty()) details else null
            )
        }
        
        /**
         * Creates an ApiError for not found errors
         */
        fun notFound(
            resource: String,
            identifier: String,
            path: String? = null
        ): ApiError {
            return ApiError(
                code = "RESOURCE_NOT_FOUND",
                message = "$resource with identifier '$identifier' not found",
                timestamp = Instant.now(),
                status = 404,
                path = path,
                details = mapOf(
                    "resource" to resource,
                    "identifier" to identifier
                )
            )
        }
        
        /**
         * Creates an ApiError for unauthorized access
         */
        fun unauthorized(
            message: String = "Authentication required",
            path: String? = null
        ): ApiError {
            return ApiError(
                code = "UNAUTHORIZED",
                message = message,
                timestamp = Instant.now(),
                status = 401,
                path = path,
                details = mapOf("suggestion" to "Provide valid authentication credentials")
            )
        }
        
        /**
         * Creates an ApiError for forbidden access
         */
        fun forbidden(
            message: String = "Insufficient permissions",
            path: String? = null,
            requiredRole: String? = null,
            requiredPermission: String? = null
        ): ApiError {
            val details = mutableMapOf<String, Any>()
            requiredRole?.let { details["requiredRole"] = it }
            requiredPermission?.let { details["requiredPermission"] = it }
            
            return ApiError(
                code = "FORBIDDEN",
                message = message,
                timestamp = Instant.now(),
                status = 403,
                path = path,
                details = if (details.isNotEmpty()) details else null
            )
        }
        
        /**
         * Creates an ApiError for rate limiting
         */
        fun rateLimitExceeded(
            limit: Int,
            period: String,
            retryAfter: Long? = null,
            path: String? = null
        ): ApiError {
            val details = mutableMapOf<String, Any>(
                "limit" to limit,
                "period" to period
            )
            retryAfter?.let { details["retryAfterSeconds"] = it }
            
            return ApiError(
                code = "RATE_LIMIT_EXCEEDED",
                message = "Rate limit exceeded. Limit: $limit requests per $period",
                timestamp = Instant.now(),
                status = 429,
                path = path,
                details = details
            )
        }
    }
    
    /**
     * Builder pattern for constructing ApiError with fluent API
     */
    data class Builder(
        private var code: String = "UNKNOWN_ERROR",
        private var message: String = "An error occurred",
        private var timestamp: Instant = Instant.now(),
        private var status: Int? = null,
        private var path: String? = null,
        private var details: MutableMap<String, Any> = mutableMapOf(),
        private var subErrors: MutableList<ApiSubError> = mutableListOf()
    ) {
        fun code(code: String) = apply { this.code = code }
        fun message(message: String) = apply { this.message = message }
        fun timestamp(timestamp: Instant) = apply { this.timestamp = timestamp }
        fun status(status: Int) = apply { this.status = status }
        fun path(path: String) = apply { this.path = path }
        fun detail(key: String, value: Any) = apply { this.details[key] = value }
        fun details(details: Map<String, Any>) = apply { this.details.putAll(details) }
        fun subError(subError: ApiSubError) = apply { this.subErrors.add(subError) }
        fun subErrors(subErrors: List<ApiSubError>) = apply { this.subErrors.addAll(subErrors) }
        
        fun build(): ApiError {
            return ApiError(
                code = code,
                message = message,
                timestamp = timestamp,
                status = status,
                path = path,
                details = if (details.isNotEmpty()) details else null,
                subErrors = if (subErrors.isNotEmpty()) subErrors else null
            )
        }
    }
}

/**
 * Sub-error for field-level validation failures
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
data class ApiSubError(
    /**
     * Field name that failed validation
     */
    val field: String? = null,
    
    /**
     * Object name containing the field
     */
    val objectName: String? = null,
    
    /**
     * Rejected value
     */
    val rejectedValue: Any? = null,
    
    /**
     * Error message
     */
    val message: String,
    
    /**
     * Error code for this specific validation failure
     */
    val code: String? = null
) {
    companion object {
        /**
         * Creates a field validation sub-error
         */
        fun fieldValidation(
            field: String,
            message: String,
            rejectedValue: Any? = null,
            objectName: String? = null,
            code: String? = null
        ): ApiSubError {
            return ApiSubError(
                field = field,
                objectName = objectName,
                rejectedValue = rejectedValue,
                message = message,
                code = code
            )
        }
        
        /**
         * Creates a global validation sub-error (not tied to a specific field)
         */
        fun globalValidation(
            message: String,
            code: String? = null
        ): ApiSubError {
            return ApiSubError(
                message = message,
                code = code
            )
        }
    }
}

/**
 * Extension function to convert exceptions to ApiError with path
 */
fun DomainException.toApiError(path: String? = null): ApiError {
    val status = when (this) {
        is DomainException.Http -> this.httpStatus
        is DomainException.Validation -> 400
        is DomainException.Business -> 409 // Conflict for business rules
        is DomainException.System -> 500
        else -> 500
    }
    
    return ApiError.Builder()
        .code(this.code)
        .message(this.message ?: "An error occurred")
        .timestamp(this.timestamp)
        .status(status)
        .path(path)
        .details(this.details ?: mapOf())
        .build()
}

/**
 * Extension function to create ApiError from generic exceptions
 */
fun Exception.toApiError(
    code: String = "INTERNAL_ERROR",
    status: Int = 500,
    path: String? = null
): ApiError {
    return ApiError.Builder()
        .code(code)
        .message(this.message ?: "An unexpected error occurred")
        .timestamp(Instant.now())
        .status(status)
        .path(path)
        .detail("exceptionType", this::class.simpleName ?: "Unknown")
        .detail("cause", this.cause?.message ?: "Unknown")
        .build()
}