package com.financetracker.exception.handler

import com.financetracker.exception.transaction.*
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler

@ControllerAdvice
class TransactionExceptionHandler {
    
    @ExceptionHandler(TransactionNotFoundException::class)
    fun handleTransactionNotFound(ex: TransactionNotFoundException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse.fromDomainException(ex))
    }
    
    @ExceptionHandler(InsufficientFundsException::class)
    fun handleInsufficientFunds(ex: InsufficientFundsException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse.fromDomainException(ex))
    }
    
    @ExceptionHandler(InvalidTransactionException::class)
    fun handleInvalidTransaction(ex: InvalidTransactionException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse.fromDomainException(ex))
    }
    
    @ExceptionHandler(DuplicateTransactionException::class)
    fun handleDuplicateTransaction(ex: DuplicateTransactionException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(ErrorResponse.fromDomainException(ex))
    }
    
    @ExceptionHandler(TransactionCategoryMismatchException::class)
    fun handleCategoryMismatch(ex: TransactionCategoryMismatchException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse.fromDomainException(ex))
    }
    
    @ExceptionHandler(RecurringTransactionException::class)
    fun handleRecurringTransaction(ex: RecurringTransactionException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse.fromDomainException(ex))
    }
}