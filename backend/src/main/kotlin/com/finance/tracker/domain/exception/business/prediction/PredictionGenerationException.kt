package com.financetracker.exception.prediction

import com.financetracker.exception.DomainException

/**
 * Thrown when prediction generation fails due to algorithm errors or configuration issues
 */
class PredictionGenerationException(
    message: String,
    code: String = "PREDICTION_GENERATION_FAILED",
    details: Map<String, Any>? = null
) : DomainException(message, code, details) {
    
    companion object {
        fun algorithmError(algorithm: String, error: String): PredictionGenerationException {
            return PredictionGenerationException(
                message = "Prediction algorithm '$algorithm' failed: $error",
                code = "PREDICTION_ALGORITHM_ERROR",
                details = mapOf(
                    "algorithm" to algorithm,
                    "error" to error,
                    "suggestion" to "Try using a different prediction model or adjust parameters"
                )
            )
        }
        
        fun configurationError(missingConfig: String): PredictionGenerationException {
            return PredictionGenerationException(
                message = "Missing prediction configuration: $missingConfig",
                code = "PREDICTION_CONFIGURATION_ERROR",
                details = mapOf(
                    "missingConfig" to missingConfig,
                    "suggestion" to "Check prediction service configuration"
                )
            )
        }
        
        fun modelTrainingError(modelName: String, error: String): PredictionGenerationException {
            return PredictionGenerationException(
                message = "Failed to train prediction model '$modelName': $error",
                code = "MODEL_TRAINING_ERROR",
                details = mapOf(
                    "modelName" to modelName,
                    "error" to error,
                    "suggestion" to "Retry training with different parameters or more data"
                )
            )
        }
        
        fun timeoutError(timeoutMillis: Long): PredictionGenerationException {
            return PredictionGenerationException(
                message = "Prediction generation timed out after ${timeoutMillis}ms",
                code = "PREDICTION_TIMEOUT",
                details = mapOf(
                    "timeoutMillis" to timeoutMillis,
                    "suggestion" to "Increase timeout or simplify prediction parameters"
                )
            )
        }
        
        fun invalidParameters(parameters: Map<String, Any>, reason: String): PredictionGenerationException {
            return PredictionGenerationException(
                message = "Invalid prediction parameters: $reason",
                code = "INVALID_PREDICTION_PARAMETERS",
                details = mapOf(
                    "parameters" to parameters,
                    "reason" to reason,
                    "suggestion" to "Review and adjust prediction parameters"
                )
            )
        }
    }
}