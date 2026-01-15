// src/main/kotlin/com/finance/tracker/api/validation/ValidationUtils.kt
package com.finance.tracker.api.validation

import jakarta.validation.ConstraintViolation
import jakarta.validation.Validation
import jakarta.validation.Validator
import java.math.BigDecimal

/**
 * Utility class for common validation operations
 */
object ValidationUtils {

    private val validator: Validator = Validation.buildDefaultValidatorFactory().validator

    /**
     * Validate an object and return constraint violations
     */
    fun <T> validate(obj: T, vararg groups: Class<*>): Set<ConstraintViolation<T>> {
        return validator.validate(obj, *groups)
    }

    /**
     * Validate an object and throw exception if invalid
     */
    fun <T> validateAndThrow(obj: T, vararg groups: Class<*>) {
        val violations = validate(obj, *groups)
        if (violations.isNotEmpty()) {
            throw ValidationException(
                message = "Validation failed",
                details = violations.associate { it.propertyPath.toString() to it.message }
            )
        }
    }

    /**
     * Check if a string is a valid email
     */
    fun isValidEmail(email: String?): Boolean {
        if (email == null) return false
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\$"
        return email.matches(emailRegex.toRegex())
    }

    /**
     * Check if a string is a valid UUID
     */
    fun isValidUUID(uuid: String?): Boolean {
        if (uuid == null) return false
        val uuidRegex = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\$"
        return uuid.matches(uuidRegex.toRegex())
    }

    /**
     * Check if a string is a valid currency code
     */
    fun isValidCurrency(currency: String?): Boolean {
        if (currency == null || currency.length != 3) return false
        return currency.matches("^[A-Z]{3}\$".toRegex())
    }

    /**
     * Check if a number is within range
     */
    fun isInRange(value: BigDecimal, min: BigDecimal, max: BigDecimal): Boolean {
        return value >= min && value <= max
    }

    /**
     * Check if a number is positive
     */
    fun isPositive(value: BigDecimal): Boolean {
        return value > BigDecimal.ZERO
    }

    /**
     * Check if a number is non-negative
     */
    fun isNonNegative(value: BigDecimal): Boolean {
        return value >= BigDecimal.ZERO
    }

    /**
     * Check if a string is not blank
     */
    fun isNotBlank(value: String?): Boolean {
        return value != null && value.isNotBlank()
    }

    /**
     * Check if a string length is within bounds
     */
    fun isLengthInRange(value: String?, min: Int, max: Int): Boolean {
        if (value == null) return false
        return value.length in min..max
    }

    /**
     * Validate percentage value (0-100)
     */
    fun isValidPercentage(value: BigDecimal): Boolean {
        return value >= BigDecimal.ZERO && value <= BigDecimal("100")
    }

    /**
     * Validate date is not in the future
     */
    fun isNotFutureDate(date: java.time.LocalDate?): Boolean {
        if (date == null) return false
        return !date.isAfter(java.time.LocalDate.now())
    }

    /**
     * Validate date is not in the past
     */
    fun isNotPastDate(date: java.time.LocalDate?): Boolean {
        if (date == null) return false
        return !date.isBefore(java.time.LocalDate.now())
    }

    /**
     * Parse and validate date string
     */
    fun parseAndValidateDate(dateStr: String, pattern: String = "yyyy-MM-dd"): java.time.LocalDate? {
        return try {
            java.time.LocalDate.parse(dateStr, java.time.format.DateTimeFormatter.ofPattern(pattern))
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Get validation error messages as a map
     */
    fun <T> getValidationErrors(obj: T, vararg groups: Class<*>): Map<String, String> {
        return validate(obj, *groups).associate { it.propertyPath.toString() to it.message }
    }

    /**
     * Check if all required fields are present
     */
    fun hasAllRequiredFields(map: Map<String, Any?>, requiredFields: List<String>): Boolean {
        return requiredFields.all { field -> map.containsKey(field) && map[field] != null }
    }

    /**
     * Validate transaction amount based on type
     */
    fun validateTransactionAmount(type: String, amount: BigDecimal): Boolean {
        return when (type.uppercase()) {
            "INCOME" -> amount > BigDecimal.ZERO
            "EXPENSE" -> amount < BigDecimal.ZERO
            else -> amount != BigDecimal.ZERO
        }
    }

    /**
     * Calculate percentage and validate
     */
    fun calculateAndValidatePercentage(part: BigDecimal, total: BigDecimal): BigDecimal? {
        if (total == BigDecimal.ZERO) return null
        val percentage = part.divide(total, 4, java.math.RoundingMode.HALF_UP) * BigDecimal("100")
        return if (isValidPercentage(percentage)) percentage else null
    }
}