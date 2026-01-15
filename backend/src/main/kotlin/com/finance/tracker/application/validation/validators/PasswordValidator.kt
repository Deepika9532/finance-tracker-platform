// src/main/kotlin/com/finance/tracker/api/validation/validators/PasswordValidator.kt
package com.finance.tracker.api.validation.validators

import com.finance.tracker.api.validation.annotations.ValidPassword
import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext
import java.util.regex.Pattern

class PasswordValidator : ConstraintValidator<ValidPassword, String> {
    
    private lateinit var annotation: ValidPassword
    private val commonPasswords = setOf(
        "password", "123456", "12345678", "1234", "qwerty", "12345", "dragon",
        "football", "monkey", "letmein", "abc123", "111111", "mustang",
        "access", "shadow", "master", "michael", "superman", "696969",
        "123123", "batman", "trustno1"
    )
    
    private val keyboardPatterns = listOf(
        "qwerty", "asdfgh", "zxcvbn", "qwertyuiop", "asdfghjkl", "zxcvbnm",
        "1234567890", "1qaz2wsx", "1q2w3e4r", "1q2w3e4r5t", "qazwsxedc"
    )
    
    override fun initialize(constraintAnnotation: ValidPassword) {
        this.annotation = constraintAnnotation
    }
    
    override fun isValid(value: String?, context: ConstraintValidatorContext): Boolean {
        if (value == null) {
            return true // Use @NotNull for null validation
        }
        
        val password = value
        val violations = mutableListOf<String>()
        
        // Length validation
        if (password.length < annotation.minLength) {
            violations.add("Password must be at least ${annotation.minLength} characters long")
        }
        if (password.length > annotation.maxLength) {
            violations.add("Password cannot exceed ${annotation.maxLength} characters")
        }
        
        // Character requirements
        if (annotation.requireUppercase && !password.any { it.isUpperCase() }) {
            violations.add("Password must contain at least one uppercase letter")
        }
        if (annotation.requireLowercase && !password.any { it.isLowerCase() }) {
            violations.add("Password must contain at least one lowercase letter")
        }
        if (annotation.requireDigit && !password.any { it.isDigit() }) {
            violations.add("Password must contain at least one digit")
        }
        if (annotation.requireSpecialChar && !password.any { !it.isLetterOrDigit() && !it.isWhitespace() }) {
            violations.add("Password must contain at least one special character")
        }
        
        // Whitespace check
        if (!annotation.allowWhitespace && password.any { it.isWhitespace() }) {
            violations.add("Password cannot contain whitespace")
        }
        
        // Common passwords check
        if (annotation.checkCommonPasswords && commonPasswords.contains(password.lowercase())) {
            violations.add("Password is too common. Choose a more unique password")
        }
        
        // Sequential characters check
        if (annotation.checkSequential && hasSequentialCharacters(password, 3)) {
            violations.add("Password contains sequential characters (e.g., abc, 123)")
        }
        
        // Repeated characters check
        if (annotation.checkRepeated && hasRepeatedCharacters(password, annotation.maxConsecutiveIdentical + 1)) {
            violations.add("Password contains too many repeated characters")
        }
        
        // Keyboard patterns check
        if (annotation.checkKeyboardPatterns && hasKeyboardPattern(password)) {
            violations.add("Password contains common keyboard patterns")
        }
        
        // Custom pattern check
        if (annotation.customPattern.isNotEmpty()) {
            val pattern = Pattern.compile(annotation.customPattern)
            if (!pattern.matcher(password).matches()) {
                violations.add("Password does not match required pattern")
            }
        }
        
        // Return result based on strict mode
        return if (annotation.strictMode) {
            violations.isEmpty()
        } else {
            // In non-strict mode, allow some violations but not all
            val criticalViolations = violations.filterNot { it.contains("sequential") || it.contains("keyboard") }
            if (criticalViolations.isNotEmpty()) {
                addViolationsToContext(criticalViolations, context)
                false
            } else {
                true
            }
        }
    }
    
    private fun hasSequentialCharacters(str: String, length: Int): Boolean {
        for (i in 0..str.length - length) {
            val substr = str.substring(i, i + length)
            if (isSequential(substr)) {
                return true
            }
        }
        return false
    }
    
    private fun isSequential(str: String): Boolean {
        val chars = str.toCharArray()
        
        // Check ascending sequence
        var ascending = true
        for (i in 1 until chars.size) {
            if (chars[i].code != chars[i - 1].code + 1) {
                ascending = false
                break
            }
        }
        
        // Check descending sequence
        var descending = true
        for (i in 1 until chars.size) {
            if (chars[i].code != chars[i - 1].code - 1) {
                descending = false
                break
            }
        }
        
        return ascending || descending
    }
    
    private fun hasRepeatedCharacters(str: String, maxRepeats: Int): Boolean {
        var currentChar = str[0]
        var count = 1
        
        for (i in 1 until str.length) {
            if (str[i] == currentChar) {
                count++
                if (count >= maxRepeats) {
                    return true
                }
            } else {
                currentChar = str[i]
                count = 1
            }
        }
        
        return false
    }
    
    private fun hasKeyboardPattern(str: String): Boolean {
        val lowerStr = str.lowercase()
        return keyboardPatterns.any { pattern ->
            lowerStr.contains(pattern) || lowerStr.contains(pattern.reversed())
        }
    }
    
    private fun addViolationsToContext(violations: List<String>, context: ConstraintValidatorContext) {
        context.disableDefaultConstraintViolation()
        violations.forEach { violation ->
            context.buildConstraintViolationWithTemplate(violation).addConstraintViolation()
        }
    }
}

class PasswordMatchValidator : ConstraintValidator<com.finance.tracker.api.validation.annotations.PasswordMatch, Any> {
    
    private lateinit var annotation: com.finance.tracker.api.validation.annotations.PasswordMatch
    
    override fun initialize(constraintAnnotation: com.finance.tracker.api.validation.annotations.PasswordMatch) {
        this.annotation = constraintAnnotation
    }
    
    override fun isValid(value: Any?, context: ConstraintValidatorContext): Boolean {
        if (value == null) {
            return true
        }
        
        val passwordField = value.javaClass.getDeclaredField(annotation.passwordField)
        val confirmPasswordField = value.javaClass.getDeclaredField(annotation.confirmPasswordField)
        
        passwordField.isAccessible = true
        confirmPasswordField.isAccessible = true
        
        val password = passwordField.get(value) as? String
        val confirmPassword = confirmPasswordField.get(value) as? String
        
        return password == confirmPassword
    }
}

class PasswordChangeValidator : ConstraintValidator<com.finance.tracker.api.validation.annotations.ValidPasswordChange, Any> {
    
    private lateinit var annotation: com.finance.tracker.api.validation.annotations.ValidPasswordChange
    
    override fun initialize(constraintAnnotation: com.finance.tracker.api.validation.annotations.ValidPasswordChange) {
        this.annotation = constraintAnnotation
    }
    
    override fun isValid(value: Any?, context: ConstraintValidatorContext): Boolean {
        if (value == null) {
            return true
        }
        
        // This would need access to the user's previous password hash
        // and password change history from the database
        // For now, return true and implement in service layer
        
        return true
    }
}