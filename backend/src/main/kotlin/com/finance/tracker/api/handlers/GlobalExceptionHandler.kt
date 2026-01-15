// src/main/kotlin/com/finance/tracker/api/handlers/GlobalExceptionHandler.kt
package com.finance.tracker.api.handlers

import com.finance.tracker.api.dto.response.common.ErrorResponse
import com.finance.tracker.api.dto.response.common.ValidationErrorResponse
import com.finance.tracker.api.dto.response.common.FieldError
import com.finance.tracker.core.exceptions.*
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.ConstraintViolationException
import org.slf4j.LoggerFactory
import org.springframework.context.support.DefaultMessageSourceResolvable
import org.springframework.dao.DataAccessException
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authentication.InsufficientAuthenticationException
import org.springframework.security.core.AuthenticationException
import org.springframework.validation.BindException
import org.springframework.validation.FieldError as SpringFieldError
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.context.request.WebRequest
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.multipart.MaxUploadSizeExceededException
import org.springframework.web.servlet.NoHandlerFoundException
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import java.time.Instant
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

@RestControllerAdvice
class GlobalExceptionHandler : ResponseEntityExceptionHandler() {

    private val log = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    /**
     * Handle validation errors from @Valid annotations
     */
    override fun handleMethodArgumentNotValid(
        ex: MethodArgumentNotValidException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest
    ): ResponseEntity<Any> {
        log.warn("Validation failed: ${ex.message}")

        val errors = ex.bindingResult.allErrors.mapNotNull { error ->
            when (error) {
                is SpringFieldError -> FieldError(
                    field = error.field,
                    message = error.defaultMessage ?: "Invalid value",
                    rejectedValue = error.rejectedValue,
                    code = error.code
                )
                else -> FieldError(
                    field = (error.arguments?.get(0) as? DefaultMessageSourceResolvable)?.defaultMessage ?: "field",
                    message = error.defaultMessage ?: "Invalid value",
                    code = error.code
                )
            }
        }

        val errorResponse = ValidationErrorResponse.fromFieldErrors(errors)
        return ResponseEntity(errorResponse, HttpStatus.BAD_REQUEST)
    }

    /**
     * Handle validation errors from @Validated annotations
     */
    @ExceptionHandler(ConstraintViolationException::class)
    fun handleConstraintViolation(
        ex: ConstraintViolationException,
        request: HttpServletRequest
    ): ResponseEntity<ValidationErrorResponse> {
        log.warn("Constraint violation: ${ex.message}")

        val errors = ex.constraintViolations.map { violation ->
            FieldError(
                field = violation.propertyPath.toString(),
                message = violation.message,
                rejectedValue = violation.invalidValue,
                code = violation.constraintDescriptor.annotation.annotationClass.simpleName
            )
        }

        val errorResponse = ValidationErrorResponse.fromFieldErrors(errors)
        return ResponseEntity(errorResponse, HttpStatus.BAD_REQUEST)
    }

    /**
     * Handle custom business exceptions
     */
    @ExceptionHandler(BusinessException::class)
    fun handleBusinessException(
        ex: BusinessException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.warn("Business exception occurred: ${ex.message}", ex)

        val errorResponse = ErrorResponse.fromException(
            message = ex.message ?: "A business error occurred",
            status = ex.status ?: HttpStatus.BAD_REQUEST,
            error = ex.errorCode?.name,
            path = request.requestURI,
            details = ex.details
        )

        return ResponseEntity(errorResponse, ex.status ?: HttpStatus.BAD_REQUEST)
    }

    /**
     * Handle authentication failures
     */
    @ExceptionHandler(AuthenticationException::class)
    fun handleAuthenticationException(
        ex: AuthenticationException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.warn("Authentication failed: ${ex.message}")

        val message = when (ex) {
            is BadCredentialsException -> "Invalid email/username or password"
            is InsufficientAuthenticationException -> "Authentication required"
            else -> "Authentication failed"
        }

        val errorResponse = ErrorResponse.fromException(
            message = message,
            status = HttpStatus.UNAUTHORIZED,
            error = "AUTHENTICATION_FAILED",
            path = request.requestURI
        )

        return ResponseEntity(errorResponse, HttpStatus.UNAUTHORIZED)
    }

    /**
     * Handle authorization failures
     */
    @ExceptionHandler(AccessDeniedException::class)
    fun handleAccessDeniedException(
        ex: AccessDeniedException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.warn("Access denied: ${ex.message}")

        val errorResponse = ErrorResponse.fromException(
            message = "You don't have permission to access this resource",
            status = HttpStatus.FORBIDDEN,
            error = "ACCESS_DENIED",
            path = request.requestURI
        )

        return ResponseEntity(errorResponse, HttpStatus.FORBIDDEN)
    }

    /**
     * Handle resource not found exceptions
     */
    @ExceptionHandler(ResourceNotFoundException::class)
    fun handleResourceNotFoundException(
        ex: ResourceNotFoundException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.warn("Resource not found: ${ex.message}")

        val errorResponse = ErrorResponse.fromException(
            message = ex.message ?: "Resource not found",
            status = HttpStatus.NOT_FOUND,
            error = "RESOURCE_NOT_FOUND",
            path = request.requestURI,
            details = mapOf(
                "resourceType" to ex.resourceType,
                "resourceId" to ex.resourceId
            )
        )

        return ResponseEntity(errorResponse, HttpStatus.NOT_FOUND)
    }

    /**
     * Handle validation exceptions
     */
    @ExceptionHandler(ValidationException::class)
    fun handleValidationException(
        ex: ValidationException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.warn("Validation exception: ${ex.message}")

        val errorResponse = ErrorResponse.fromException(
            message = ex.message ?: "Validation failed",
            status = HttpStatus.BAD_REQUEST,
            error = "VALIDATION_FAILED",
            path = request.requestURI,
            details = ex.details
        )

        return ResponseEntity(errorResponse, HttpStatus.BAD_REQUEST)
    }

    /**
     * Handle conflict exceptions (duplicate resources, etc.)
     */
    @ExceptionHandler(ConflictException::class)
    fun handleConflictException(
        ex: ConflictException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.warn("Conflict: ${ex.message}")

        val errorResponse = ErrorResponse.fromException(
            message = ex.message ?: "Conflict occurred",
            status = HttpStatus.CONFLICT,
            error = "CONFLICT",
            path = request.requestURI,
            details = ex.details
        )

        return ResponseEntity(errorResponse, HttpStatus.CONFLICT)
    }

    /**
     * Handle file upload size limit exceptions
     */
    @ExceptionHandler(MaxUploadSizeExceededException::class)
    fun handleMaxUploadSizeExceededException(
        ex: MaxUploadSizeExceededException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.warn("File upload size exceeded: ${ex.message}")

        val errorResponse = ErrorResponse.fromException(
            message = "File size exceeds the maximum allowed limit",
            status = HttpStatus.PAYLOAD_TOO_LARGE,
            error = "FILE_TOO_LARGE",
            path = request.requestURI,
            details = mapOf("maxSize" to (ex.maxUploadSize ?: "unknown"))
        )

        return ResponseEntity(errorResponse, HttpStatus.PAYLOAD_TOO_LARGE)
    }

    /**
     * Handle type mismatch exceptions
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun handleMethodArgumentTypeMismatch(
        ex: MethodArgumentTypeMismatchException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.warn("Type mismatch: ${ex.message}")

        val requiredType = ex.requiredType?.simpleName ?: "unknown"
        val errorResponse = ErrorResponse.fromException(
            message = "Invalid value for parameter '${ex.name}'. Expected type: $requiredType",
            status = HttpStatus.BAD_REQUEST,
            error = "TYPE_MISMATCH",
            path = request.requestURI,
            details = mapOf(
                "parameter" to ex.name,
                "value" to ex.value?.toString(),
                "requiredType" to requiredType
            )
        )

        return ResponseEntity(errorResponse, HttpStatus.BAD_REQUEST)
    }

    /**
     * Handle JSON parsing errors
     */
    override fun handleHttpMessageNotReadable(
        ex: HttpMessageNotReadableException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest
    ): ResponseEntity<Any> {
        log.warn("Invalid JSON: ${ex.message}")

        val rootCause = ex.mostSpecificCause
        val message = when {
            rootCause.message?.contains("java.util.Date") == true -> "Invalid date format"
            rootCause.message?.contains("UUID") == true -> "Invalid UUID format"
            rootCause.message?.contains("BigDecimal") == true -> "Invalid number format"
            else -> "Malformed JSON request"
        }

        val errorResponse = ErrorResponse.fromException(
            message = message,
            status = HttpStatus.BAD_REQUEST,
            error = "INVALID_JSON",
            path = request.getDescription(false).removePrefix("uri=")
        )

        return ResponseEntity(errorResponse, HttpStatus.BAD_REQUEST)
    }

    /**
     * Handle data integrity violations (unique constraints, foreign key violations)
     */
    @ExceptionHandler(DataIntegrityViolationException::class)
    fun handleDataIntegrityViolation(
        ex: DataIntegrityViolationException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.error("Data integrity violation: ${ex.message}", ex)

        val rootCause = ex.mostSpecificCause.message?.lowercase(Locale.getDefault()) ?: ""
        val message = when {
            rootCause.contains("unique constraint") || rootCause.contains("duplicate key") ->
                "A resource with the same identifier already exists"
            rootCause.contains("foreign key constraint") ->
                "Cannot perform operation due to related records"
            rootCause.contains("not-null constraint") ->
                "Required field cannot be null"
            else -> "Database constraint violation"
        }

        val errorResponse = ErrorResponse.fromException(
            message = message,
            status = HttpStatus.CONFLICT,
            error = "DATA_INTEGRITY_VIOLATION",
            path = request.requestURI
        )

        return ResponseEntity(errorResponse, HttpStatus.CONFLICT)
    }

    /**
     * Handle general data access exceptions
     */
    @ExceptionHandler(DataAccessException::class)
    fun handleDataAccessException(
        ex: DataAccessException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.error("Data access error: ${ex.message}", ex)

        val errorResponse = ErrorResponse.fromException(
            message = "An error occurred while accessing data",
            status = HttpStatus.INTERNAL_SERVER_ERROR,
            error = "DATA_ACCESS_ERROR",
            path = request.requestURI
        )

        return ResponseEntity(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR)
    }

    /**
     * Handle 404 errors for undefined endpoints
     */
    override fun handleNoHandlerFoundException(
        ex: NoHandlerFoundException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest
    ): ResponseEntity<Any> {
        log.warn("Endpoint not found: ${ex.requestURL}")

        val errorResponse = ErrorResponse.fromException(
            message = "The requested endpoint was not found",
            status = HttpStatus.NOT_FOUND,
            error = "ENDPOINT_NOT_FOUND",
            path = ex.requestURL
        )

        return ResponseEntity(errorResponse, HttpStatus.NOT_FOUND)
    }

    /**
     * Handle illegal argument exceptions
     */
    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgumentException(
        ex: IllegalArgumentException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.warn("Illegal argument: ${ex.message}")

        val errorResponse = ErrorResponse.fromException(
            message = ex.message ?: "Invalid argument provided",
            status = HttpStatus.BAD_REQUEST,
            error = "INVALID_ARGUMENT",
            path = request.requestURI
        )

        return ResponseEntity(errorResponse, HttpStatus.BAD_REQUEST)
    }

    /**
     * Handle illegal state exceptions
     */
    @ExceptionHandler(IllegalStateException::class)
    fun handleIllegalStateException(
        ex: IllegalStateException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.warn("Illegal state: ${ex.message}")

        val errorResponse = ErrorResponse.fromException(
            message = ex.message ?: "Invalid operation in current state",
            status = HttpStatus.BAD_REQUEST,
            error = "INVALID_STATE",
            path = request.requestURI
        )

        return ResponseEntity(errorResponse, HttpStatus.BAD_REQUEST)
    }

    /**
     * Handle rate limiting exceptions
     */
    @ExceptionHandler(RateLimitExceededException::class)
    fun handleRateLimitExceededException(
        ex: RateLimitExceededException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.warn("Rate limit exceeded: ${ex.message}")

        val errorResponse = ErrorResponse.fromException(
            message = "Rate limit exceeded. Please try again later.",
            status = HttpStatus.TOO_MANY_REQUESTS,
            error = "RATE_LIMIT_EXCEEDED",
            path = request.requestURI,
            details = mapOf(
                "retryAfter" to ex.retryAfterSeconds,
                "limit" to ex.limit,
                "window" to ex.windowInSeconds
            )
        )

        val headers = HttpHeaders()
        headers.set("Retry-After", ex.retryAfterSeconds.toString())

        return ResponseEntity(errorResponse, headers, HttpStatus.TOO_MANY_REQUESTS)
    }

    /**
     * Handle payment required exceptions
     */
    @ExceptionHandler(PaymentRequiredException::class)
    fun handlePaymentRequiredException(
        ex: PaymentRequiredException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.warn("Payment required: ${ex.message}")

        val errorResponse = ErrorResponse.fromException(
            message = ex.message ?: "Payment required to access this feature",
            status = HttpStatus.PAYMENT_REQUIRED,
            error = "PAYMENT_REQUIRED",
            path = request.requestURI,
            details = ex.details
        )

        return ResponseEntity(errorResponse, HttpStatus.PAYMENT_REQUIRED)
    }

    /**
     * Handle feature not available exceptions
     */
    @ExceptionHandler(FeatureNotAvailableException::class)
    fun handleFeatureNotAvailableException(
        ex: FeatureNotAvailableException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.warn("Feature not available: ${ex.message}")

        val errorResponse = ErrorResponse.fromException(
            message = ex.message ?: "This feature is not available",
            status = HttpStatus.FORBIDDEN,
            error = "FEATURE_NOT_AVAILABLE",
            path = request.requestURI,
            details = ex.details
        )

        return ResponseEntity(errorResponse, HttpStatus.FORBIDDEN)
    }

    /**
     * Handle service unavailable exceptions
     */
    @ExceptionHandler(ServiceUnavailableException::class)
    fun handleServiceUnavailableException(
        ex: ServiceUnavailableException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.error("Service unavailable: ${ex.message}", ex)

        val errorResponse = ErrorResponse.fromException(
            message = ex.message ?: "Service is temporarily unavailable",
            status = HttpStatus.SERVICE_UNAVAILABLE,
            error = "SERVICE_UNAVAILABLE",
            path = request.requestURI,
            details = mapOf("retryAfter" to ex.retryAfterSeconds)
        )

        val headers = HttpHeaders()
        if (ex.retryAfterSeconds > 0) {
            headers.set("Retry-After", ex.retryAfterSeconds.toString())
        }

        return ResponseEntity(errorResponse, headers, HttpStatus.SERVICE_UNAVAILABLE)
    }

    /**
     * Handle general runtime exceptions (catch-all for unhandled runtime exceptions)
     */
    @ExceptionHandler(RuntimeException::class)
    fun handleRuntimeException(
        ex: RuntimeException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.error("Unexpected runtime error: ${ex.message}", ex)

        val errorResponse = ErrorResponse.fromException(
            message = "An unexpected error occurred",
            status = HttpStatus.INTERNAL_SERVER_ERROR,
            error = "INTERNAL_SERVER_ERROR",
            path = request.requestURI
        )

        return ResponseEntity(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR)
    }

    /**
     * Handle all other exceptions (ultimate catch-all)
     */
    @ExceptionHandler(Exception::class)
    fun handleGeneralException(
        ex: Exception,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        log.error("Unhandled exception: ${ex.message}", ex)

        val errorId = UUID.randomUUID().toString()
        val timestamp = DateTimeFormatter.ISO_DATE_TIME.format(LocalDateTime.now())

        val errorResponse = ErrorResponse.fromException(
            message = "An unexpected error occurred. Error ID: $errorId",
            status = HttpStatus.INTERNAL_SERVER_ERROR,
            error = "UNEXPECTED_ERROR",
            path = request.requestURI,
            details = mapOf(
                "errorId" to errorId,
                "timestamp" to timestamp
            )
        )

        // Log full error details for debugging (in production, this might go to a monitoring system)
        log.error("Error ID: $errorId, Path: ${request.requestURI}, Exception: ${ex.javaClass.name}, Message: ${ex.message}")

        return ResponseEntity(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR)
    }

    /**
     * Custom method to handle Spring's BindException
     */
    override fun handleBindException(
        ex: BindException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest
    ): ResponseEntity<Any> {
        log.warn("Bind exception: ${ex.message}")

        val errors = ex.bindingResult.allErrors.mapNotNull { error ->
            when (error) {
                is SpringFieldError -> FieldError(
                    field = error.field,
                    message = error.defaultMessage ?: "Invalid value",
                    rejectedValue = error.rejectedValue,
                    code = error.code
                )
                else -> null
            }
        }

        val errorResponse = ValidationErrorResponse.fromFieldErrors(errors)
        return ResponseEntity(errorResponse, HttpStatus.BAD_REQUEST)
    }

    /**
     * Custom method to add security headers to error responses
     */
    override fun handleExceptionInternal(
        ex: Exception,
        body: Any?,
        headers: HttpHeaders,
        statusCode: HttpStatusCode,
        request: WebRequest
    ): ResponseEntity<Any> {
        // Add security headers to all error responses
        val newHeaders = HttpHeaders()
        newHeaders.addAll(headers)
        newHeaders.set("X-Content-Type-Options", "nosniff")
        newHeaders.set("X-Frame-Options", "DENY")
        newHeaders.set("X-XSS-Protection", "1; mode=block")
        
        return super.handleExceptionInternal(ex, body, newHeaders, statusCode, request)
    }
}