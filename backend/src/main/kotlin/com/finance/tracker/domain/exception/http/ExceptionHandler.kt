package com.financetracker.exception.handler

import com.financetracker.exception.DomainException
import com.financetracker.exception.http.HttpException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {
    
    @ExceptionHandler(HttpException::class)
    fun handleHttpException(ex: HttpException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(ex.httpStatus)
            .body(ErrorResponse(
                message = ex.message,
                code = ex.code,
                status = ex.httpStatus
            ))
    }
    
    @ExceptionHandler(DomainException::class)
    fun handleDomainException(ex: DomainException): ResponseEntity<ErrorResponse> {
        val status = when (ex) {
            is DomainException.Http -> ex.httpStatus
            else -> HttpStatus.INTERNAL_SERVER_ERROR
        }
        
        return ResponseEntity
            .status(status)
            .body(ErrorResponse(
                message = ex.message,
                code = ex.code,
                status = status.value()
            ))
    }
}

data class ErrorResponse(
    val message: String?,
    val code: String?,
    val status: Int
)