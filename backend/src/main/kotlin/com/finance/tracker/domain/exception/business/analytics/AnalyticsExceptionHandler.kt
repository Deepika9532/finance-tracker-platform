package com.financetracker.exception.handler

import com.financetracker.exception.analytics.*
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler

@ControllerAdvice
class AnalyticsExceptionHandler {
    
    @ExceptionHandler(AnalyticsDataUnavailableException::class)
    fun handleAnalyticsDataUnavailable(ex: AnalyticsDataUnavailableException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse.fromDomainException(ex))
    }
    
    @ExceptionHandler(InvalidDateRangeException::class)
    fun handleInvalidDateRange(ex: InvalidDateRangeException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse.fromDomainException(ex))
    }
}