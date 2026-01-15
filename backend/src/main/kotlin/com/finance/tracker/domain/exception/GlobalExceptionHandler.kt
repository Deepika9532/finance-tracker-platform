package com.financetracker.exception.handler

import com.financetracker.exception.*
import com.financetracker.exception.validation.*
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.validation.FieldError
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.context.request.WebRequest
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import javax.servlet.http.HttpServletRequest

@ControllerAdvice
class GlobalExceptionHandler {
    
    private val logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)
    
    @ExceptionHandler(DomainException::class)
    fun handleDomainException(
        ex: DomainException,
        request: HttpServletRequest
    ): ResponseEntity<ApiError> {
        logger.warn("Domain exception occurred: ${ex.code} - ${ex.message}", ex)
        
        val apiError = ex.toApiError(request.requestURI)
        val status = when (ex) {
            is DomainException.Http -> HttpStatus.valueOf(ex.httpStatus)
            is DomainException.Validation -> HttpStatus.BAD_REQUEST
            is DomainException.Business -> HttpStatus.CONFLICT
            is DomainException.System -> HttpStatus.INTERNAL_SERVER_ERROR
            else -> HttpStatus.INTERNAL_SERVER_ERROR
        }
        
        return ResponseEntity(apiError, status)
    }
    
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationExceptions(
        ex: MethodArgumentNotValidException,
        request: HttpServletRequest
    ): ResponseEntity<ApiError> {
        logger.debug("Validation exception: ${ex.message}")
        
        val subErrors = ex.bindingResult.allErrors.mapNotNull { error ->
            when (error) {
                is FieldError -> ApiSubError.fieldValidation(
                    field = error.field,
                    message = error.defaultMessage ?: "Invalid value",
                    rejectedValue = error.rejectedValue,
                    objectName = error.objectName,
                    code = error.code
                )
                else -> ApiSubError.globalValidation(
                    message = error.defaultMessage ?: "Validation error",
                    code = error.code
                )
            }
        }
        
        val apiError = ApiError.validationError(
            message = "Validation failed for one or more fields",
            subErrors = subErrors,
            path = request.requestURI
        )
        
        return ResponseEntity(apiError, HttpStatus.BAD_REQUEST)
    }
    
    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleHttpMessageNotReadable(
        ex: HttpMessageNotReadableException,
        request: HttpServletRequest
    ): ResponseEntity<ApiError> {
        logger.debug("Malformed JSON request: ${ex.message}")
        
        val apiError = ApiError.Builder()
            .code("MALFORMED_JSON_REQUEST")
            .message("Request body is not valid JSON")
            .status(HttpStatus.BAD_REQUEST.value())
            .path(request.requestURI)
            .detail("cause", ex.cause?.message ?: "Unknown parsing error")
            .build()
        
        return ResponseEntity(apiError, HttpStatus.BAD_REQUEST)
    }
    
    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun handleMethodArgumentTypeMismatch(
        ex: MethodArgumentTypeMismatchException,
        request: HttpServletRequest
    ): ResponseEntity<ApiError> {
        logger.debug("Type mismatch exception: ${ex.message}")
        
        val apiError = ApiError.Builder()
            .code("TYPE_MISMATCH")
            .message("Invalid parameter type for '${ex.name}'. Expected: ${ex.requiredType?.simpleName}")
            .status(HttpStatus.BAD_REQUEST.value())
            .path(request.requestURI)
            .detail("parameter", ex.name)
            .detail("value", ex.value.toString())
            .detail("expectedType", ex.requiredType?.simpleName ?: "Unknown")
            .build()
        
        return ResponseEntity(apiError, HttpStatus.BAD_REQUEST)
    }
    
    @ExceptionHandler(Exception::class)
    fun handleGenericException(
        ex: Exception,
        request: HttpServletRequest
    ): ResponseEntity<ApiError> {
        logger.error("Unhandled exception occurred", ex)
        
        val apiError = ex.toApiError(
            code = "INTERNAL_SERVER_ERROR",
            status = HttpStatus.INTERNAL_SERVER_ERROR.value(),
            path = request.requestURI
        )
        
        return ResponseEntity(apiError, HttpStatus.INTERNAL_SERVER_ERROR)
    }
}