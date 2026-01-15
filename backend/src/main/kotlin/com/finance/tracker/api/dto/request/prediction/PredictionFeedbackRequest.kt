// src/main/kotlin/com/finance/tracker/api/dto/request/prediction/PredictionFeedbackRequest.kt
package com.finance.tracker.api.dto.request.prediction

import jakarta.validation.constraints.*
import java.math.BigDecimal

data class PredictionFeedbackRequest(
    @field:NotNull(message = "Actual outcome is required")
    val actualOutcome: BigDecimal,
    
    @field:Min(value = 0, message = "Confidence must be between 0 and 1")
    @field:Max(value = 1, message = "Confidence must be between 0 and 1")
    val userConfidence: Double? = null,
    
    val feedback: String? = null,
    
    @field:Pattern(
        regexp = "ACCURATE|INACCURATE|PARTIAL",
        message = "Accuracy rating must be ACCURATE, INACCURATE, or PARTIAL"
    )
    val accuracyRating: String? = null,
    
    val tags: List<String> = emptyList()
)