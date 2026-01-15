// src/main/kotlin/com/finance/tracker/api/validation/utils/ValidationUtils.kt
package com.finance.tracker.api.validation.utils

import com.finance.tracker.api.validation.ValidationGroups
import com.finance.tracker.api.validation.ValidationGroupUtils
import com.finance.tracker.core.exceptions.ValidationException
import jakarta.validation.ConstraintViolation
import jakarta.validation.Validation
import jakarta.validation.Validator
import org.springframework.validation.BindingResult
import org.springframework.validation.FieldError
import org.springframework.validation.ObjectError
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.*
import kotlin.reflect.KClass

/**
 * Comprehensive validation utility class for Finance Tracker application
 */
object ValidationUtils {

    private val validator: Validator = Validation.buildDefaultValidatorFactory().validator
    
    // Constants for validation
    private const val EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    private const val URL_REGEX = "^(https?://)?([\\da-z.-]+)\\.([a-z.]{2,6})([/\\w .-]*)*/?$"
    private const val PHONE_REGEX = "^[+]?[0-9]{10,15}$"
    private const val UUID_REGEX = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"
    private const val CURRENCY_REGEX = "^[A-Z]{3}$"
    private const val HEX_COLOR_REGEX = "^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})$"
    private const val ALPHA_NUMERIC_REGEX = "^[a-zA-Z0-9]*$"
    private const val ALPHA_NUMERIC_WITH_SPACES_REGEX = "^[a-zA-Z0-9 ]*$"
    
    // Date formats
    private val DATE_FORMATS = listOf(
        "yyyy-MM-dd",
        "dd/MM/yyyy",
        "MM/dd/yyyy",
        "yyyy.MM.dd",
        "dd-MM-yyyy",
        "MM-dd-yyyy"
    )
    
    private val DATE_TIME_FORMATS = listOf(
        "yyyy-MM-dd HH:mm:ss",
        "yyyy-MM-dd'T'HH:mm:ss",
        "dd/MM/yyyy HH:mm:ss",
        "MM/dd/yyyy HH:mm:ss"
    )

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
                details = violations.associate { 
                    it.propertyPath.toString() to it.message 
                }
            )
        }
    }

    /**
     * Validate an object for a specific operation
     */
    fun <T> validateForOperation(
        obj: T,
        operation: String,
        validator: Validator = this.validator
    ): Set<ConstraintViolation<T>> {
        val groups = ValidationGroupUtils.getGroupsForOperation(operation)
        return validator.validate(obj, *groups)
    }

    /**
     * Validate and collect errors from BindingResult
     */
    fun collectValidationErrors(bindingResult: BindingResult): Map<String, List<String>> {
        val errors = mutableMapOf<String, MutableList<String>>()
        
        // Collect field errors
        bindingResult.fieldErrors.forEach { fieldError ->
            errors.getOrPut(fieldError.field) { mutableListOf() }
                .add(fieldError.defaultMessage ?: "Invalid value")
        }
        
        // Collect global errors
        bindingResult.globalErrors.forEach { globalError ->
            errors.getOrPut("global") { mutableListOf() }
                .add(globalError.defaultMessage ?: "Validation error")
        }
        
        return errors
    }

    /**
     * Convert ConstraintViolations to map of errors
     */
    fun <T> violationsToMap(violations: Set<ConstraintViolation<T>>): Map<String, List<String>> {
        val errors = mutableMapOf<String, MutableList<String>>()
        
        violations.forEach { violation ->
            val field = violation.propertyPath.toString()
            errors.getOrPut(field) { mutableListOf() }
                .add(violation.message)
        }
        
        return errors
    }

    /**
     * Check if email is valid
     */
    fun isValidEmail(email: String?): Boolean {
        if (email.isNullOrBlank()) return false
        return email.matches(EMAIL_REGEX.toRegex())
    }

    /**
     * Check if URL is valid
     */
    fun isValidUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        return url.matches(URL_REGEX.toRegex())
    }

    /**
     * Check if phone number is valid
     */
    fun isValidPhone(phone: String?): Boolean {
        if (phone.isNullOrBlank()) return false
        return phone.replace("\\s".toRegex(), "").matches(PHONE_REGEX.toRegex())
    }

    /**
     * Check if string is valid UUID
     */
    fun isValidUUID(uuid: String?): Boolean {
        if (uuid.isNullOrBlank()) return false
        return uuid.matches(UUID_REGEX.toRegex())
    }

    /**
     * Check if currency code is valid (ISO 4217)
     */
    fun isValidCurrency(currency: String?): Boolean {
        if (currency.isNullOrBlank() || currency.length != 3) return false
        return currency.matches(CURRENCY_REGEX.toRegex())
    }

    /**
     * Check if hex color is valid
     */
    fun isValidHexColor(color: String?): Boolean {
        if (color.isNullOrBlank()) return false
        return color.matches(HEX_COLOR_REGEX.toRegex())
    }

    /**
     * Check if string is alphanumeric
     */
    fun isAlphaNumeric(str: String?): Boolean {
        if (str.isNullOrBlank()) return false
        return str.matches(ALPHA_NUMERIC_REGEX.toRegex())
    }

    /**
     * Check if string is alphanumeric with spaces
     */
    fun isAlphaNumericWithSpaces(str: String?): Boolean {
        if (str.isNullOrBlank()) return false
        return str.matches(ALPHA_NUMERIC_WITH_SPACES_REGEX.toRegex())
    }

    /**
     * Check if date string is valid
     */
    fun isValidDate(dateStr: String?, format: String? = null): Boolean {
        if (dateStr.isNullOrBlank()) return false
        
        return if (format != null) {
            try {
                LocalDate.parse(dateStr, DateTimeFormatter.ofPattern(format))
                true
            } catch (e: DateTimeParseException) {
                false
            }
        } else {
            DATE_FORMATS.any { format ->
                try {
                    LocalDate.parse(dateStr, DateTimeFormatter.ofPattern(format))
                    true
                } catch (e: DateTimeParseException) {
                    false
                }
            }
        }
    }

    /**
     * Check if date-time string is valid
     */
    fun isValidDateTime(dateTimeStr: String?, format: String? = null): Boolean {
        if (dateTimeStr.isNullOrBlank()) return false
        
        return if (format != null) {
            try {
                LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ofPattern(format))
                true
            } catch (e: DateTimeParseException) {
                false
            }
        } else {
            DATE_TIME_FORMATS.any { format ->
                try {
                    LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ofPattern(format))
                    true
                } catch (e: DateTimeParseException) {
                    false
                }
            }
        }
    }

    /**
     * Parse date string with multiple format attempts
     */
    fun parseDate(dateStr: String?): LocalDate? {
        if (dateStr.isNullOrBlank()) return null
        
        DATE_FORMATS.forEach { format ->
            try {
                return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern(format))
            } catch (e: DateTimeParseException) {
                // Try next format
            }
        }
        
        return null
    }

    /**
     * Parse date-time string with multiple format attempts
     */
    fun parseDateTime(dateTimeStr: String?): LocalDateTime? {
        if (dateTimeStr.isNullOrBlank()) return null
        
        DATE_TIME_FORMATS.forEach { format ->
            try {
                return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ofPattern(format))
            } catch (e: DateTimeParseException) {
                // Try next format
            }
        }
        
        return null
    }

    /**
     * Check if number is within range
     */
    fun isInRange(value: BigDecimal, min: BigDecimal, max: BigDecimal): Boolean {
        return value >= min && value <= max
    }

    /**
     * Check if integer is within range
     */
    fun isInRange(value: Int, min: Int, max: Int): Boolean {
        return value in min..max
    }

    /**
     * Check if long is within range
     */
    fun isInRange(value: Long, min: Long, max: Long): Boolean {
        return value in min..max
    }

    /**
     * Check if double is within range
     */
    fun isInRange(value: Double, min: Double, max: Double): Boolean {
        return value in min..max
    }

    /**
     * Check if number is positive
     */
    fun isPositive(value: BigDecimal): Boolean {
        return value > BigDecimal.ZERO
    }

    /**
     * Check if number is non-negative
     */
    fun isNonNegative(value: BigDecimal): Boolean {
        return value >= BigDecimal.ZERO
    }

    /**
     * Check if number is negative
     */
    fun isNegative(value: BigDecimal): Boolean {
        return value < BigDecimal.ZERO
    }

    /**
     * Check if string is not blank
     */
    fun isNotBlank(value: String?): Boolean {
        return value != null && value.isNotBlank()
    }

    /**
     * Check if string length is within bounds
     */
    fun isLengthInRange(value: String?, min: Int, max: Int): Boolean {
        if (value == null) return false
        return value.length in min..max
    }

    /**
     * Check if collection is not empty
     */
    fun isNotEmpty(collection: Collection<*>?): Boolean {
        return !collection.isNullOrEmpty()
    }

    /**
     * Check if array is not empty
     */
    fun isNotEmpty(array: Array<*>?): Boolean {
        return array != null && array.isNotEmpty()
    }

    /**
     * Validate percentage value (0-100)
     */
    fun isValidPercentage(value: BigDecimal): Boolean {
        return value >= BigDecimal.ZERO && value <= BigDecimal("100")
    }

    /**
     * Validate percentage value with custom bounds
     */
    fun isValidPercentage(value: BigDecimal, min: BigDecimal, max: BigDecimal): Boolean {
        return value >= min && value <= max
    }

    /**
     * Validate date is not in the future
     */
    fun isNotFutureDate(date: LocalDate?): Boolean {
        if (date == null) return false
        return !date.isAfter(LocalDate.now())
    }

    /**
     * Validate date is not in the past
     */
    fun isNotPastDate(date: LocalDate?): Boolean {
        if (date == null) return false
        return !date.isBefore(LocalDate.now())
    }

    /**
     * Validate date is within allowed range
     */
    fun isDateInAllowedRange(date: LocalDate?, minDaysPast: Int = 365, maxDaysFuture: Int = 365): Boolean {
        if (date == null) return false
        
        val today = LocalDate.now()
        val minDate = today.minusDays(minDaysPast.toLong())
        val maxDate = today.plusDays(maxDaysFuture.toLong())
        
        return !date.isBefore(minDate) && !date.isAfter(maxDate)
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
        val percentage = part.divide(total, 8, java.math.RoundingMode.HALF_UP) * BigDecimal("100")
        return if (isValidPercentage(percentage)) percentage else null
    }

    /**
     * Validate that start date is before end date
     */
    fun validateDateRange(startDate: LocalDate?, endDate: LocalDate?): Boolean {
        if (startDate == null || endDate == null) return true
        return !startDate.isAfter(endDate)
    }

    /**
     * Validate that start date-time is before end date-time
     */
    fun validateDateTimeRange(startDateTime: LocalDateTime?, endDateTime: LocalDateTime?): Boolean {
        if (startDateTime == null || endDateTime == null) return true
        return !startDateTime.isAfter(endDateTime)
    }

    /**
     * Validate password strength
     */
    fun validatePasswordStrength(password: String): List<String> {
        val errors = mutableListOf<String>()
        
        if (password.length < 8) {
            errors.add("Password must be at least 8 characters long")
        }
        
        if (!password.any { it.isDigit() }) {
            errors.add("Password must contain at least one digit")
        }
        
        if (!password.any { it.isLowerCase() }) {
            errors.add("Password must contain at least one lowercase letter")
        }
        
        if (!password.any { it.isUpperCase() }) {
            errors.add("Password must contain at least one uppercase letter")
        }
        
        if (!password.any { !it.isLetterOrDigit() }) {
            errors.add("Password must contain at least one special character")
        }
        
        return errors
    }

    /**
     * Calculate password strength score (0-100)
     */
    fun calculatePasswordStrengthScore(password: String): Int {
        var score = 0
        
        // Length score (max 25)
        score += when {
            password.length >= 16 -> 25
            password.length >= 12 -> 20
            password.length >= 8 -> 15
            else -> 0
        }
        
        // Character variety score (max 50)
        if (password.any { it.isDigit() }) score += 10
        if (password.any { it.isLowerCase() }) score += 10
        if (password.any { it.isUpperCase() }) score += 10
        if (password.any { !it.isLetterOrDigit() }) score += 20
        
        // Pattern deduction
        if (password.length <= 6) score -= 10
        if (password.all { it.isLetter() }) score -= 10
        if (password.all { it.isDigit() }) score -= 10
        
        // Common password check
        val commonPasswords = setOf(
            "password", "123456", "12345678", "1234", "qwerty", "12345",
            "letmein", "welcome", "admin", "password1"
        )
        if (commonPasswords.contains(password.lowercase())) {
            score = 0
        }
        
        return score.coerceIn(0, 100)
    }

    /**
     * Validate credit card number (Luhn algorithm)
     */
    fun isValidCreditCardNumber(cardNumber: String): Boolean {
        val cleanNumber = cardNumber.replace("\\s".toRegex(), "")
        
        if (cleanNumber.length !in 13..19) return false
        if (!cleanNumber.all { it.isDigit() }) return false
        
        var sum = 0
        var alternate = false
        
        for (i in cleanNumber.length - 1 downTo 0) {
            var n = cleanNumber[i].digitToInt()
            
            if (alternate) {
                n *= 2
                if (n > 9) {
                    n -= 9
                }
            }
            
            sum += n
            alternate = !alternate
        }
        
        return sum % 10 == 0
    }

    /**
     * Validate IBAN (International Bank Account Number)
     */
    fun isValidIBAN(iban: String): Boolean {
        val cleanIban = iban.replace("\\s".toRegex(), "").uppercase()
        
        if (cleanIban.length !in 15..34) return false
        
        // Move first 4 characters to end
        val rearranged = cleanIban.substring(4) + cleanIban.substring(0, 4)
        
        // Convert letters to numbers (A=10, B=11, ..., Z=35)
        val numeric = StringBuilder()
        for (char in rearranged) {
            when {
                char.isDigit() -> numeric.append(char)
                char.isLetter() -> {
                    val value = char.code - 'A'.code + 10
                    numeric.append(value)
                }
                else -> return false
            }
        }
        
        // Check modulo 97
        val bigNum = java.math.BigInteger(numeric.toString())
        return bigNum.mod(java.math.BigInteger.valueOf(97)).toInt() == 1
    }

    /**
     * Validate BIC (Bank Identifier Code)
     */
    fun isValidBIC(bic: String): Boolean {
        val cleanBic = bic.replace("\\s".toRegex(), "").uppercase()
        
        // BIC is 8 or 11 characters
        if (cleanBic.length != 8 && cleanBic.length != 11) return false
        
        // First 4 characters: bank code (letters)
        if (!cleanBic.substring(0, 4).all { it.isLetter() }) return false
        
        // Next 2 characters: country code (letters)
        if (!cleanBic.substring(4, 6).all { it.isLetter() }) return false
        
        // Next 2 characters: location code (letters/digits)
        if (!cleanBic.substring(6, 8).all { it.isLetterOrDigit() }) return false
        
        // Optional 3 characters: branch code (letters/digits)
        if (cleanBic.length == 11 && !cleanBic.substring(8, 11).all { it.isLetterOrDigit() }) {
            return false
        }
        
        return true
    }

    /**
     * Validate VAT number (simplified EU VAT validation)
     */
    fun isValidVAT(vatNumber: String): Boolean {
        val cleanVat = vatNumber.replace("\\s".toRegex(), "").uppercase()
        
        // Basic format check for EU VAT numbers
        val vatRegex = "^[A-Z]{2}[0-9A-Z]+$".toRegex()
        if (!cleanVat.matches(vatRegex)) return false
        
        // Country code should be valid EU country
        val countryCode = cleanVat.substring(0, 2)
        val euCountries = setOf(
            "AT", "BE", "BG", "CY", "CZ", "DE", "DK", "EE", "EL", "ES",
            "FI", "FR", "GB", "GR", "HR", "HU", "IE", "IT", "LT", "LU",
            "LV", "MT", "NL", "PL", "PT", "RO", "SE", "SI", "SK"
        )
        
        return countryCode in euCountries
    }

    /**
     * Validate file extension
     */
    fun isValidFileExtension(
        fileName: String,
        allowedExtensions: Set<String> = setOf("jpg", "jpeg", "png", "pdf", "doc", "docx", "xls", "xlsx", "csv")
    ): Boolean {
        if (fileName.isBlank()) return false
        
        val extension = fileName.substringAfterLast('.', "").lowercase()
        return extension in allowedExtensions
    }

    /**
     * Validate file size
     */
    fun isValidFileSize(fileSize: Long, maxSizeBytes: Long = 10 * 1024 * 1024): Boolean {
        return fileSize <= maxSizeBytes
    }

    /**
     * Validate MIME type
     */
    fun isValidMimeType(
        mimeType: String,
        allowedTypes: Set<String> = setOf(
            "image/jpeg", "image/png", "image/gif",
            "application/pdf", "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "text/csv"
        )
    ): Boolean {
        return mimeType in allowedTypes
    }

    /**
     * Validate that all required fields are present in a map
     */
    fun hasAllRequiredFields(
        data: Map<String, Any?>,
        requiredFields: List<String>
    ): Pair<Boolean, List<String>> {
        val missingFields = requiredFields.filter { field ->
            !data.containsKey(field) || data[field] == null ||
            (data[field] is String && (data[field] as String).isBlank())
        }
        
        return Pair(missingFields.isEmpty(), missingFields)
    }

    /**
     * Validate that no extra fields are present (strict validation)
     */
    fun hasNoExtraFields(
        data: Map<String, Any?>,
        allowedFields: Set<String>
    ): Pair<Boolean, List<String>> {
        val extraFields = data.keys.filter { it !in allowedFields }
        return Pair(extraFields.isEmpty(), extraFields)
    }

    /**
     * Validate enum value
     */
    fun isValidEnumValue(value: String?, enumClass: KClass<out Enum<*>>): Boolean {
        if (value.isNullOrBlank()) return false
        
        return enumClass.java.enumConstants.any { it.name.equals(value, ignoreCase = true) }
    }

    /**
     * Validate list contains only allowed values
     */
    fun isValidListValues(values: List<String>?, allowedValues: Set<String>): Boolean {
        if (values.isNullOrEmpty()) return true
        return values.all { it in allowedValues }
    }

    /**
     * Validate that list has unique values
     */
    fun hasUniqueValues(values: List<Any>?): Boolean {
        if (values.isNullOrEmpty()) return true
        return values.size == values.toSet().size
    }

    /**
     * Validate that map keys are unique (case-insensitive)
     */
    fun hasUniqueKeysCaseInsensitive(map: Map<String, Any>?): Boolean {
        if (map.isNullOrEmpty()) return true
        
        val lowerCaseKeys = map.keys.map { it.lowercase() }
        return lowerCaseKeys.size == lowerCaseKeys.toSet().size
    }

    /**
     * Validate JSON string
     */
    fun isValidJson(jsonString: String?): Boolean {
        if (jsonString.isNullOrBlank()) return false
        
        return try {
            com.fasterxml.jackson.databind.ObjectMapper().readTree(jsonString)
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Validate base64 string
     */
    fun isValidBase64(base64String: String?): Boolean {
        if (base64String.isNullOrBlank()) return false
        
        return try {
            Base64.getDecoder().decode(base64String)
            true
        } catch (e: IllegalArgumentException) {
            false
        }
    }

    /**
     * Validate coordinate (latitude/longitude)
     */
    fun isValidCoordinate(value: Double?, type: String): Boolean {
        if (value == null) return false
        
        return when (type.lowercase()) {
            "latitude" -> value in -90.0..90.0
            "longitude" -> value in -180.0..180.0
            else -> false
        }
    }

    /**
     * Validate timezone
     */
    fun isValidTimezone(timezone: String?): Boolean {
        if (timezone.isNullOrBlank()) return false
        
        return try {
            java.util.TimeZone.getTimeZone(timezone)
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Validate locale
     */
    fun isValidLocale(locale: String?): Boolean {
        if (locale.isNullOrBlank()) return false
        
        return try {
            Locale.forLanguageTag(locale.replace("_", "-"))
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Validate ISBN (International Standard Book Number)
     */
    fun isValidISBN(isbn: String): Boolean {
        val cleanIsbn = isbn.replace("-", "").replace(" ", "")
        
        return when (cleanIsbn.length) {
            10 -> isValidISBN10(cleanIsbn)
            13 -> isValidISBN13(cleanIsbn)
            else -> false
        }
    }
    
    private fun isValidISBN10(isbn: String): Boolean {
        if (isbn.length != 10) return false
        
        var sum = 0
        for (i in 0..9) {
            val char = isbn[i]
            val digit = when (char) {
                'X', 'x' -> 10
                in '0'..'9' -> char.digitToInt()
                else -> return false
            }
            sum += digit * (10 - i)
        }
        
        return sum % 11 == 0
    }
    
    private fun isValidISBN13(isbn: String): Boolean {
        if (isbn.length != 13) return false
        if (!isbn.all { it.isDigit() }) return false
        
        var sum = 0
        for (i in 0..12) {
            val digit = isbn[i].digitToInt()
            sum += digit * if (i % 2 == 0) 1 else 3
        }
        
        return sum % 10 == 0
    }

    /**
     * Validate budget constraints
     */
    fun validateBudgetConstraints(
        amount: BigDecimal,
        categoryCount: Int,
        totalBudget: BigDecimal,
        userIncome: BigDecimal?
    ): List<String> {
        val errors = mutableListOf<String>()
        
        // Check individual budget amount
        if (amount <= BigDecimal.ZERO) {
            errors.add("Budget amount must be greater than zero")
        }
        
        if (amount > BigDecimal.valueOf(1_000_000_000)) {
            errors.add("Budget amount cannot exceed 1,000,000,000")
        }
        
        // Check total number of budgets
        if (categoryCount > 50) {
            errors.add("Cannot have more than 50 budgets per month")
        }
        
        // Check total budget against income (if income is provided)
        userIncome?.let { income ->
            if (totalBudget > income * BigDecimal("2")) {
                errors.add("Total budget cannot exceed twice your monthly income")
            }
        }
        
        return errors
    }

    /**
     * Validate transaction constraints
     */
    fun validateTransactionConstraints(
        amount: BigDecimal,
        dailyTransactions: Int,
        dailyTotal: BigDecimal,
        monthlyTotal: BigDecimal
    ): List<String> {
        val errors = mutableListOf<String>()
        
        // Check transaction amount
        if (amount.abs() <= BigDecimal.ZERO) {
            errors.add("Transaction amount cannot be zero")
        }
        
        if (amount.abs() > BigDecimal.valueOf(1_000_000)) {
            errors.add("Transaction amount cannot exceed 1,000,000")
        }
        
        // Check daily transaction count
        if (dailyTransactions > 100) {
            errors.add("Daily transaction limit exceeded (max 100)")
        }
        
        // Check daily total
        if (dailyTotal.abs() > BigDecimal.valueOf(100_000)) {
            errors.add("Daily transaction total limit exceeded (max 100,000)")
        }
        
        // Check monthly total
        if (monthlyTotal.abs() > BigDecimal.valueOf(1_000_000)) {
            errors.add("Monthly transaction total limit exceeded (max 1,000,000)")
        }
        
        return errors
    }

    /**
     * Validate savings goal constraints
     */
    fun validateSavingsGoalConstraints(
        targetAmount: BigDecimal,
        currentAmount: BigDecimal,
        targetDate: LocalDate?,
        priority: Int
    ): List<String> {
        val errors = mutableListOf<String>()
        
        // Check target amount
        if (targetAmount <= BigDecimal.ZERO) {
            errors.add("Target amount must be greater than zero")
        }
        
        // Check current amount
        if (currentAmount < BigDecimal.ZERO) {
            errors.add("Current amount cannot be negative")
        }
        
        if (currentAmount > targetAmount) {
            errors.add("Current amount cannot exceed target amount")
        }
        
        // Check target date
        targetDate?.let { date ->
            if (date.isBefore(LocalDate.now())) {
                errors.add("Target date cannot be in the past")
            }
            
            if (date.isAfter(LocalDate.now().plusYears(10))) {
                errors.add("Target date cannot be more than 10 years in the future")
            }
        }
        
        // Check priority
        if (priority !in 1..5) {
            errors.add("Priority must be between 1 and 5")
        }
        
        return errors
    }

    /**
     * Generate validation error message
     */
    fun generateErrorMessage(field: String, error: String, value: Any? = null): String {
        return if (value != null) {
            "Validation failed for field '$field': $error (value: $value)"
        } else {
            "Validation failed for field '$field': $error"
        }
    }

    /**
     * Create validation summary
     */
    fun createValidationSummary(errors: Map<String, List<String>>): String {
        if (errors.isEmpty()) return "No validation errors"
        
        val summary = StringBuilder("Validation Summary:\n")
        errors.forEach { (field, fieldErrors) ->
            summary.append("  $field:\n")
            fieldErrors.forEach { error ->
                summary.append("    - $error\n")
            }
        }
        
        return summary.toString()
    }

    /**
     * Log validation errors
     */
    fun logValidationErrors(
        errors: Map<String, List<String>>,
        logger: org.slf4j.Logger,
        context: String = "Validation"
    ) {
        if (errors.isNotEmpty()) {
            val errorCount = errors.values.sumOf { it.size }
            logger.warn("$context failed with $errorCount error(s)")
            
            errors.forEach { (field, fieldErrors) ->
                fieldErrors.forEach { error ->
                    logger.debug("$context error - $field: $error")
                }
            }
        }
    }

    /**
     * Get validation groups for entity type and operation
     */
    fun getValidationGroups(entityType: String, operation: String): Array<Class<*>> {
        val baseGroups = when (entityType.lowercase()) {
            "transaction" -> arrayOf(ValidationGroups.Transaction::class.java)
            "budget" -> arrayOf(ValidationGroups.Budget::class.java)
            "category" -> arrayOf(ValidationGroups.Category::class.java)
            "user" -> arrayOf(ValidationGroups.Profile::class.java)
            "savingsgoal" -> arrayOf(ValidationGroups.SavingsGoal::class.java)
            else -> arrayOf(ValidationGroups.Base::class.java)
        }
        
        val operationGroups = when (operation.lowercase()) {
            "create" -> arrayOf(ValidationGroups.Create::class.java)
            "update" -> arrayOf(ValidationGroups.Update::class.java)
            "delete" -> arrayOf(ValidationGroups.Delete::class.java)
            else -> emptyArray()
        }
        
        return baseGroups + operationGroups
    }
}