package com.financetracker.exception.handler

import com.financetracker.exception.prediction.*
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler

@ControllerAdvice
class PredictionExceptionHandler {
    
    @ExceptionHandler(PredictionNotFoundException::class)
    fun handlePredictionNotFound(ex: PredictionNotFoundException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse.fromDomainException(ex))
    }
    
    @ExceptionHandler(PredictionGenerationException::class)
    fun handlePredictionGeneration(ex: PredictionGenerationException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ErrorResponse.fromDomainException(ex))
    }
    
    @ExceptionHandler(InsufficientDataException::class)
    fun handleInsufficientData(ex: InsufficientDataException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse.fromDomainException(ex))
    }
}