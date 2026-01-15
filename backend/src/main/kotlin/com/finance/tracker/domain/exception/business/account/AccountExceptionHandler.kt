package com.financetracker.exception.handler

import com.financetracker.exception.account.*
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler

@ControllerAdvice
class AccountExceptionHandler {
    
    @ExceptionHandler(AccountNotFoundException::class)
    fun handleAccountNotFound(ex: AccountNotFoundException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse.fromDomainException(ex))
    }
    
    @ExceptionHandler(InvalidAccountTypeException::class)
    fun handleInvalidAccountType(ex: InvalidAccountTypeException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse.fromDomainException(ex))
    }
}