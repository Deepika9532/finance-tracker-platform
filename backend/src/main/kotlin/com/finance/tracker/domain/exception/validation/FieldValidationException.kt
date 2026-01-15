package com.financetracker.exception.validation

import com.financetracker.exception.DomainException

/**
 * Thrown when field-level validation fails
 */
class FieldValidationException(
    fieldName: String,
    value: Any?,
    reason: String
) : ValidationException(
    message = "Validation failed for field '$fieldName'. Reason: $reason",
    code = "FIELD_VALIDATION_ERROR",
    details = mapOf(
        "fieldName" to fieldName,
        "value" to value.toString(),
        "reason" to reason,
        "errorType" to "FIELD_VALIDATION"
    )
) {
    companion object {
        fun required(fieldName: String): FieldValidationException {
            return FieldValidationException(
                fieldName = fieldName,
                value = null,
                reason = "Field is required"
            )
        }
        
        fun tooShort(fieldName: String, value: String, minLength: Int): FieldValidationException {
            return FieldValidationException(
                fieldName = fieldName,
                value = value,
                reason = "Value must be at least $minLength characters long"
            )
        }
        
        fun tooLong(fieldName: String, value: String, maxLength: Int): FieldValidationException {
            return FieldValidationException(
                fieldName = fieldName,
                value = value,
                reason = "Value must not exceed $maxLength characters"
            )
        }
        
        fun patternMismatch(fieldName: String, value: String, pattern: String): FieldValidationException {
            return FieldValidationException(
                fieldName = fieldName,
                value = value,
                reason = "Value must match pattern: $pattern"
            )
        }
        
        fun outOfRange(fieldName: String, value: Number, min: Number, max: Number): FieldValidationException {
            return FieldValidationException(
                fieldName = fieldName,
                value = value,
                reason = "Value must be between $min and $max"
            )
        }
        
        fun invalidEnum(fieldName: String, value: String, allowedValues: List<String>): FieldValidationException {
            return FieldValidationException(
                fieldName = fieldName,
                value = value,
                reason = "Value must be one of: ${allowedValues.joinToString(", ")}"
            )
        }
        
        fun multipleErrors(fieldName: String, errors: List<String>): FieldValidationException {
            return FieldValidationException(
                fieldName = fieldName,
                value = null,
                reason = "Multiple validation errors: ${errors.joinToString("; ")}"
            ).apply {
                this.details?.plus("subErrors" to errors)
            }
        }
    }
}