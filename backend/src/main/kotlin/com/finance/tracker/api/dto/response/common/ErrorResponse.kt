// src/main/kotlin/com/finance/tracker/api/dto/response/common/ErrorResponse.kt
package com.finance.tracker.api.dto.response.common

import com.fasterxml.jackson.annotation.JsonInclude
import org.springframework.http.HttpStatus

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ErrorResponse(
    val success: Boolean = false,
    val message: String,
    val error: String? = null,
    val status: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val path: String? = null,
    val details: Map<String, Any>? = null,
    val validationErrors: List<ValidationError>? = null
) {
    companion object {
        fun fromException(
            message: String,
            status: HttpStatus,
            error: String? = null,
            path: String? = null,
            details: Map<String, Any>? = null,
            validationErrors: List<ValidationError>? = null
        ): ErrorResponse {
            return ErrorResponse(
                message = message,
                error = error,
                status = status.value(),
                path = path,
                details = details,
                validationErrors = validationErrors
            )
        }
    }
}

data class ValidationError(
    val field: String,
    val message: String,
    val rejectedValue: Any? = null
)