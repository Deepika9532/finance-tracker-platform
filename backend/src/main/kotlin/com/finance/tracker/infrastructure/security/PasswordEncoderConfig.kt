// src/main/kotlin/com/finance/tracker/infrastructure/security/PasswordEncoderConfig.kt
package com.finance.tracker.infrastructure.security

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.DelegatingPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder
import org.springframework.security.crypto.scrypt.SCryptPasswordEncoder

@Configuration
class PasswordEncoderConfig {
    
    /**
     * Configure BCrypt password encoder as the default
     * BCrypt is a strong, adaptive password hashing function
     */
    @Bean
    fun passwordEncoder(): PasswordEncoder {
        // Use BCrypt with strength 12 (default is 10)
        // Higher strength = more secure but slower
        return BCryptPasswordEncoder(12)
    }
    
    /**
     * Alternative: Configure a delegating password encoder that supports multiple encoding types
     * This is useful for legacy systems or migration scenarios
     */
    @Bean("delegatingPasswordEncoder")
    fun delegatingPasswordEncoder(): PasswordEncoder {
        val encodingId = "bcrypt"
        val encoders = mutableMapOf<String, PasswordEncoder>()
        
        // BCrypt encoder (recommended)
        encoders["bcrypt"] = BCryptPasswordEncoder(12)
        
        // Pbkdf2 encoder (alternative)
        encoders["pbkdf2"] = Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8()
        
        // SCrypt encoder (memory-hard, resistant to hardware attacks)
        encoders["scrypt"] = SCryptPasswordEncoder.defaultsForSpringSecurity_v5_8()
        
        return DelegatingPasswordEncoder(encodingId, encoders)
    }
}

/**
 * Password validation utility
 */
object PasswordValidator {
    
    private const val MIN_LENGTH = 8
    private const val MAX_LENGTH = 128
    
    /**
     * Validate password strength
     */
    fun validatePassword(password: String): PasswordValidationResult {
        val errors = mutableListOf<String>()
        
        // Check length
        if (password.length < MIN_LENGTH) {
            errors.add("Password must be at least $MIN_LENGTH characters long")
        }
        
        if (password.length > MAX_LENGTH) {
            errors.add("Password must not exceed $MAX_LENGTH characters")
        }
        
        // Check for uppercase letter
        if (!password.any { it.isUpperCase() }) {
            errors.add("Password must contain at least one uppercase letter")
        }
        
        // Check for lowercase letter
        if (!password.any { it.isLowerCase() }) {
            errors.add("Password must contain at least one lowercase letter")
        }
        
        // Check for digit
        if (!password.any { it.isDigit() }) {
            errors.add("Password must contain at least one digit")
        }
        
        // Check for special character
        if (!password.any { !it.isLetterOrDigit() }) {
            errors.add("Password must contain at least one special character")
        }
        
        // Check for common weak passwords
        if (isCommonPassword(password)) {
            errors.add("Password is too common. Please choose a more unique password")
        }
        
        return PasswordValidationResult(
            isValid = errors.isEmpty(),
            errors = errors,
            strength = calculatePasswordStrength(password)
        )
    }
    
    /**
     * Calculate password strength (0-100)
     */
    private fun calculatePasswordStrength(password: String): Int {
        var strength = 0
        
        // Length score (up to 40 points)
        strength += minOf(password.length * 2, 40)
        
        // Variety score (up to 60 points)
        if (password.any { it.isUpperCase() }) strength += 10
        if (password.any { it.isLowerCase() }) strength += 10
        if (password.any { it.isDigit() }) strength += 15
        if (password.any { !it.isLetterOrDigit() }) strength += 15
        
        // Bonus for high variety
        val uniqueChars = password.toSet().size
        strength += minOf(uniqueChars, 10)
        
        return minOf(strength, 100)
    }
    
    /**
     * Check if password is in common password list
     */
    private fun isCommonPassword(password: String): Boolean {
        val commonPasswords = setOf(
            "password", "123456", "12345678", "qwerty", "abc123",
            "monkey", "1234567", "letmein", "trustno1", "dragon",
            "baseball", "iloveyou", "master", "sunshine", "ashley",
            "bailey", "passw0rd", "shadow", "123123", "654321",
            "superman", "qazwsx", "michael", "football"
        )
        
        return commonPasswords.contains(password.lowercase())
    }
    
    /**
     * Generate password strength description
     */
    fun getPasswordStrengthDescription(strength: Int): String {
        return when {
            strength < 30 -> "Weak"
            strength < 60 -> "Fair"
            strength < 80 -> "Good"
            else -> "Strong"
        }
    }
}

/**
 * Password validation result
 */
data class PasswordValidationResult(
    val isValid: Boolean,
    val errors: List<String>,
    val strength: Int
) {
    val strengthDescription: String
        get() = PasswordValidator.getPasswordStrengthDescription(strength)
}