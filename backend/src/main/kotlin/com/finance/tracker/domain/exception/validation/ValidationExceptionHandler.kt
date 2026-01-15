package com.financetracker.exception.handler

import com.financetracker.exception.validation.*
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler

@ControllerAdvice
class ValidationExceptionHandler {
    
    @ExceptionHandler(ValidationException::class)
    fun handleValidationException(ex: ValidationException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse.fromDomainException(ex))
    }
    
    @ExceptionHandler(FieldValidationException::class)
    fun handleFieldValidationException(ex: FieldValidationException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse.fromDomainException(ex))
    }
    
    // Other specific validation exceptions can be handled here if needed
    // They will fall back to the parent ValidationException handler
}