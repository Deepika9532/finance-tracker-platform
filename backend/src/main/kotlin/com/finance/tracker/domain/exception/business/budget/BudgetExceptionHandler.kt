package com.financetracker.exception.handler

import com.financetracker.exception.budget.*
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler

@ControllerAdvice
class BudgetExceptionHandler {
    
    @ExceptionHandler(BudgetAlreadyExistsException::class)
    fun handleBudgetAlreadyExists(ex: BudgetAlreadyExistsException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(ErrorResponse.fromDomainException(ex))
    }
    
    @ExceptionHandler(BudgetNotFoundException::class)
    fun handleBudgetNotFound(ex: BudgetNotFoundException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse.fromDomainException(ex))
    }
    
    @ExceptionHandler(BudgetExceededException::class)
    fun handleBudgetExceeded(ex: BudgetExceededException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse.fromDomainException(ex))
    }
    
    @ExceptionHandler(InvalidBudgetPeriodException::class)
    fun handleInvalidBudgetPeriod(ex: InvalidBudgetPeriodException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse.fromDomainException(ex))
    }
    
    @ExceptionHandler(BudgetCategoryMismatchException::class)
    fun handleBudgetCategoryMismatch(ex: BudgetCategoryMismatchException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse.fromDomainException(ex))
    }
    
    @ExceptionHandler(BudgetInactiveException::class)
    fun handleBudgetInactive(ex: BudgetInactiveException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse.fromDomainException(ex))
    }
}