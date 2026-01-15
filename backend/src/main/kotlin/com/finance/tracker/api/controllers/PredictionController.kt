package com.finance.tracker.api.controllers

import com.finance.tracker.api.models.*
import com.finance.tracker.core.services.PredictionService
import com.finance.tracker.core.services.AuthService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/predictions")
class PredictionController(
    private val predictionService: PredictionService,
    private val authService: AuthService
) {
    
    @GetMapping("/spending")
    fun getSpendingPredictions(
        @RequestHeader("Authorization") token: String,
        @RequestParam monthsAhead: Int = 3
    ): ResponseEntity<List<SpendingPredictionResponse>> {
        val user = authService.validateToken(token)
        val predictions = predictionService.getSpendingPredictions(user.id!!, monthsAhead)
        return ResponseEntity.ok(predictions)
    }
    
    @PostMapping("/generate-budget")
    fun generateRecommendedBudget(
        @RequestHeader("Authorization") token: String,
        @Valid @RequestBody request: GenerateBudgetRequest
    ): ResponseEntity<RecommendedBudgetResponse> {
        val user = authService.validateToken(token)
        val recommendations = predictionService.generateRecommendedBudget(user.id!!, request)
        return ResponseEntity.ok(recommendations)
    }
    
    @GetMapping("/anomalies")
    fun detectAnomalies(
        @RequestHeader("Authorization") token: String,
        @RequestParam threshold: Double = 2.0
    ): ResponseEntity<List<AnomalyDetectionResponse>> {
        val user = authService.validateToken(token)
        val anomalies = predictionService.detectAnomalies(user.id!!, threshold)
        return ResponseEntity.ok(anomalies)
    }
    
    @GetMapping("/savings-goals")
    fun predictSavingsGoals(
        @RequestHeader("Authorization") token: String,
        @RequestParam targetDate: String
    ): ResponseEntity<SavingsPredictionResponse> {
        val user = authService.validateToken(token)
        val prediction = predictionService.predictSavingsGoals(user.id!!, targetDate)
        return ResponseEntity.ok(prediction)
    }
    
    @GetMapping("/{id}")
    fun getPrediction(
        @RequestHeader("Authorization") token: String,
        @PathVariable id: Long
    ): ResponseEntity<PredictionResponse> {
        val user = authService.validateToken(token)
        val prediction = predictionService.getPrediction(user.id!!, id)
        return ResponseEntity.ok(PredictionResponse.fromPrediction(prediction))
    }
    
    @PutMapping("/{id}/feedback")
    fun provideFeedback(
        @RequestHeader("Authorization") token: String,
        @PathVariable id: Long,
        @Valid @RequestBody request: PredictionFeedbackRequest
    ): ResponseEntity<PredictionResponse> {
        val user = authService.validateToken(token)
        val updated = predictionService.provideFeedback(user.id!!, id, request)
        return ResponseEntity.ok(PredictionResponse.fromPrediction(updated))
    }
    
    @GetMapping("/accuracy")
    fun getPredictionAccuracy(
        @RequestHeader("Authorization") token: String
    ): ResponseEntity<PredictionAccuracyResponse> {
        val user = authService.validateToken(token)
        val accuracy = predictionService.getPredictionAccuracy(user.id!!)
        return ResponseEntity.ok(accuracy)
    }
}