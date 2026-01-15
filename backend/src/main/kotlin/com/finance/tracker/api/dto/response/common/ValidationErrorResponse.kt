// src/main/kotlin/com/finance/tracker/api/dto/response/common/ValidationErrorResponse.kt
package com.finance.tracker.api.dto.response.common

import org.springframework.http.HttpStatus

data class ValidationErrorResponse(
    val success: Boolean = false,
    val message: String = "Validation failed",
    val status: Int = HttpStatus.BAD_REQUEST.value(),
    val errors: List<FieldError>,
    val timestamp: Long = System.currentTimeMillis()
) {
    companion object {
        fun fromFieldErrors(errors: List<FieldError>): ValidationErrorResponse {
            return ValidationErrorResponse(errors = errors)
        }
    }
}

data class FieldError(
    val field: String,
    val message: String,
    val rejectedValue: Any? = null,
    val code: String? = null
)