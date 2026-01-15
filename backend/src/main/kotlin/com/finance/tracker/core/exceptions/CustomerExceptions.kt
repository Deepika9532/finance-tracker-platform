// src/main/kotlin/com/finance/tracker/core/exceptions/CustomExceptions.kt
package com.finance.tracker.core.exceptions

import org.springframework.http.HttpStatus
import java.util.UUID

/**
 * Base class for all business exceptions
 */
open class BusinessException(
    message: String? = null,
    val errorCode: ErrorCode? = null,
    val status: HttpStatus? = HttpStatus.BAD_REQUEST,
    val details: Map<String, Any>? = null
) : RuntimeException(message)

/**
 * Exception for when a resource is not found
 */
class ResourceNotFoundException(
    message: String? = "Resource not found",
    val resourceType: String? = null,
    val resourceId: Any? = null,
    details: Map<String, Any>? = null
) : BusinessException(message, ErrorCode.RESOURCE_NOT_FOUND, HttpStatus.NOT_FOUND, details)

/**
 * Exception for validation failures
 */
class ValidationException(
    message: String? = "Validation failed",
    details: Map<String, Any>? = null
) : BusinessException(message, ErrorCode.VALIDATION_FAILED, HttpStatus.BAD_REQUEST, details)

/**
 * Exception for conflicts (e.g., duplicate resources)
 */
class ConflictException(
    message: String? = "Conflict occurred",
    details: Map<String, Any>? = null
) : BusinessException(message, ErrorCode.CONFLICT, HttpStatus.CONFLICT, details)

/**
 * Exception for rate limiting
 */
class RateLimitExceededException(
    message: String? = "Rate limit exceeded",
    val limit: Int,
    val windowInSeconds: Int,
    val retryAfterSeconds: Int = 60,
    details: Map<String, Any>? = null
) : BusinessException(message, ErrorCode.RATE_LIMIT_EXCEEDED, HttpStatus.TOO_MANY_REQUESTS, details)

/**
 * Exception for payment requirements
 */
class PaymentRequiredException(
    message: String? = "Payment required",
    details: Map<String, Any>? = null
) : BusinessException(message, ErrorCode.PAYMENT_REQUIRED, HttpStatus.PAYMENT_REQUIRED, details)

/**
 * Exception when a feature is not available
 */
class FeatureNotAvailableException(
    message: String? = "Feature not available",
    details: Map<String, Any>? = null
) : BusinessException(message, ErrorCode.FEATURE_NOT_AVAILABLE, HttpStatus.FORBIDDEN, details)

/**
 * Exception for service unavailability
 */
class ServiceUnavailableException(
    message: String? = "Service is temporarily unavailable",
    val retryAfterSeconds: Int = 300,
    details: Map<String, Any>? = null
) : BusinessException(message, ErrorCode.SERVICE_UNAVAILABLE, HttpStatus.SERVICE_UNAVAILABLE, details)

/**
 * Exception for insufficient permissions
 */
class InsufficientPermissionsException(
    message: String? = "Insufficient permissions",
    val requiredPermissions: List<String>? = null,
    details: Map<String, Any>? = null
) : BusinessException(message, ErrorCode.INSUFFICIENT_PERMISSIONS, HttpStatus.FORBIDDEN, details)

/**
 * Exception for expired resources (tokens, sessions, etc.)
 */
class ExpiredResourceException(
    message: String? = "Resource has expired",
    val resourceType: String? = null,
    details: Map<String, Any>? = null
) : BusinessException(message, ErrorCode.EXPIRED_RESOURCE, HttpStatus.GONE, details)

/**
 * Exception for invalid operations
 */
class InvalidOperationException(
    message: String? = "Invalid operation",
    val operation: String? = null,
    details: Map<String, Any>? = null
) : BusinessException(message, ErrorCode.INVALID_OPERATION, HttpStatus.BAD_REQUEST, details)

/**
 * Exception for data not found in external services
 */
class ExternalServiceException(
    message: String? = "External service error",
    val serviceName: String? = null,
    val statusCode: Int? = null,
    details: Map<String, Any>? = null
) : BusinessException(message, ErrorCode.EXTERNAL_SERVICE_ERROR, HttpStatus.BAD_GATEWAY, details)

/**
 * Exception for file processing errors
 */
class FileProcessingException(
    message: String? = "File processing error",
    val fileName: String? = null,
    val fileType: String? = null,
    details: Map<String, Any>? = null
) : BusinessException(message, ErrorCode.FILE_PROCESSING_ERROR, HttpStatus.BAD_REQUEST, details)

/**
 * Exception for import/export operations
 */
class ImportExportException(
    message: String? = "Import/export error",
    val operation: String? = null,
    val format: String? = null,
    details: Map<String, Any>? = null
) : BusinessException(message, ErrorCode.IMPORT_EXPORT_ERROR, HttpStatus.BAD_REQUEST, details)

/**
 * Error codes enumeration
 */
enum class ErrorCode {
    // Authentication & Authorization
    AUTHENTICATION_FAILED,
    ACCESS_DENIED,
    INSUFFICIENT_PERMISSIONS,
    INVALID_TOKEN,
    EXPIRED_TOKEN,
    
    // Resource Management
    RESOURCE_NOT_FOUND,
    RESOURCE_ALREADY_EXISTS,
    RESOURCE_IN_USE,
    RESOURCE_LIMIT_EXCEEDED,
    
    // Validation
    VALIDATION_FAILED,
    INVALID_INPUT,
    MISSING_REQUIRED_FIELD,
    INVALID_FORMAT,
    
    // Business Rules
    INVALID_OPERATION,
    INVALID_STATE,
    CONSTRAINT_VIOLATION,
    
    // Data & Storage
    DATA_INTEGRITY_VIOLATION,
    DATA_ACCESS_ERROR,
    DATABASE_ERROR,
    
    // External Services
    EXTERNAL_SERVICE_ERROR,
    API_RATE_LIMIT_EXCEEDED,
    SERVICE_UNAVAILABLE,
    
    // File Operations
    FILE_NOT_FOUND,
    FILE_TOO_LARGE,
    INVALID_FILE_TYPE,
    FILE_PROCESSING_ERROR,
    
    // Import/Export
    IMPORT_EXPORT_ERROR,
    IMPORT_FAILED,
    EXPORT_FAILED,
    
    // Payment & Subscription
    PAYMENT_REQUIRED,
    PAYMENT_FAILED,
    SUBSCRIPTION_EXPIRED,
    
    // System & Technical
    INTERNAL_SERVER_ERROR,
    CONFIGURATION_ERROR,
    MAINTENANCE_MODE,
    
    // Feature Management
    FEATURE_NOT_AVAILABLE,
    FEATURE_DISABLED,
    
    // Rate Limiting
    RATE_LIMIT_EXCEEDED,
    TOO_MANY_REQUESTS,
    
    // General
    CONFLICT,
    NOT_IMPLEMENTED,
    BAD_REQUEST,
    NOT_FOUND,
    FORBIDDEN,
    UNAUTHORIZED,
    METHOD_NOT_ALLOWED,
    UNSUPPORTED_MEDIA_TYPE,
    UNPROCESSABLE_ENTITY,
    PRECONDITION_FAILED,
    REQUEST_TIMEOUT,
    GONE,
    LENGTH_REQUIRED,
    PRECONDITION_REQUIRED,
    REQUEST_ENTITY_TOO_LARGE,
    REQUEST_URI_TOO_LONG,
    UNSUPPORTED_MEDIA_TYPE,
    EXPECTATION_FAILED,
    MISDIRECTED_REQUEST,
    UNPROCESSABLE_ENTITY,
    LOCKED,
    FAILED_DEPENDENCY,
    TOO_EARLY,
    UPGRADE_REQUIRED,
    PRECONDITION_REQUIRED,
    TOO_MANY_REQUESTS,
    REQUEST_HEADER_FIELDS_TOO_LARGE,
    UNAVAILABLE_FOR_LEGAL_REASONS,
    INTERNAL_SERVER_ERROR,
    NOT_IMPLEMENTED,
    BAD_GATEWAY,
    SERVICE_UNAVAILABLE,
    GATEWAY_TIMEOUT,
    HTTP_VERSION_NOT_SUPPORTED,
    VARIANT_ALSO_NEGOTIATES,
    INSUFFICIENT_STORAGE,
    LOOP_DETECTED,
    NOT_EXTENDED,
    NETWORK_AUTHENTICATION_REQUIRED
}