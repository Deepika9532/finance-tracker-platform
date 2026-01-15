package com.financetracker.exception.handler

import com.financetracker.exception.savings.*
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler

@ControllerAdvice
class SavingsExceptionHandler {
    
    @ExceptionHandler(SavingsGoalNotFoundException::class)
    fun handleSavingsGoalNotFound(ex: SavingsGoalNotFoundException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse.fromDomainException(ex))
    }
    
    @ExceptionHandler(InvalidSavingsGoalException::class)
    fun handleInvalidSavingsGoal(ex: InvalidSavingsGoalException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse.fromDomainException(ex))
    }
    
    @ExceptionHandler(GoalAlreadyAchievedException::class)
    fun handleGoalAlreadyAchieved(ex: GoalAlreadyAchievedException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(ErrorResponse.fromDomainException(ex))
    }
}