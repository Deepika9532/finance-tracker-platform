package com.finance.tracker.domain.valueobjects

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.*
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Value object representing a password with security validations.
 * Note: This class handles plain passwords for validation. 
 * Actual storage should always use hashed passwords via HashedPassword.
 */
data class Password private constructor(val value: String) {
    
    init {
        require(value.isNotBlank()) { "Password cannot be blank" }
    }
    
    val length: Int
        get() = value.length
    
    val strength: PasswordStrength
        get() = calculateStrength()
    
    val hasUppercase: Boolean
        get() = value.any { it.isUpperCase() }
    
    val hasLowercase: Boolean
        get() = value.any { it.isLowerCase() }
    
    val hasDigit: Boolean
        get() = value.any { it.isDigit() }
    
    val hasSpecialChar: Boolean
        get() = value.any { !it.isLetterOrDigit() }
    
    val entropy: Double
        get() = calculateEntropy()
    
    /**
     * Validates the password against security requirements.
     */
    fun validate(requirements: PasswordRequirements = PasswordRequirements.DEFAULT): PasswordValidationResult {
        val errors = mutableListOf<String>()
        
        if (length < requirements.minLength) {
            errors.add("Password must be at least ${requirements.minLength} characters")
        }
        
        if (requirements.maxLength != null && length > requirements.maxLength) {
            errors.add("Password must not exceed ${requirements.maxLength} characters")
        }
        
        if (requirements.requireUppercase && !hasUppercase) {
            errors.add("Password must contain at least one uppercase letter")
        }
        
        if (requirements.requireLowercase && !hasLowercase) {
            errors.add("Password must contain at least one lowercase letter")
        }
        
        if (requirements.requireDigit && !hasDigit) {
            errors.add("Password must contain at least one digit")
        }
        
        if (requirements.requireSpecialChar && !hasSpecialChar) {
            errors.add("Password must contain at least one special character")
        }
        
        if (requirements.minStrength != null && strength < requirements.minStrength) {
            errors.add("Password strength is too weak. Minimum required: ${requirements.minStrength}")
        }
        
        // Check against common passwords
        if (requirements.checkCommonPasswords && isCommonPassword()) {
            errors.add("Password is too common. Please choose a more unique password")
        }
        
        // Check for sequential characters
        if (hasSequentialCharacters()) {
            errors.add("Password contains sequential characters (e.g., '123', 'abc')")
        }
        
        // Check for repeated characters
        if (hasRepeatedCharacters()) {
            errors.add("Password contains too many repeated characters")
        }
        
        return if (errors.isEmpty()) {
            PasswordValidationResult.valid()
        } else {
            PasswordValidationResult.invalid(errors)
        }
    }
    
    /**
     * Hashes the password using PBKDF2 with SHA-256.
     */
    fun hash(salt: ByteArray = generateSalt()): HashedPassword {
        val iterations = 100_000
        val keyLength = 256
        
        val spec = PBEKeySpec(value.toCharArray(), salt, iterations, keyLength)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val hash = factory.generateSecret(spec).encoded
        
        return HashedPassword(
            hash = Base64.getEncoder().encodeToString(hash),
            salt = Base64.getEncoder().encodeToString(salt),
            algorithm = "PBKDF2WithHmacSHA256",
            iterations = iterations
        )
    }
    
    /**
     * Calculates password strength.
     */
    private fun calculateStrength(): PasswordStrength {
        var score = 0
        
        // Length score
        score += when {
            length >= 16 -> 25
            length >= 12 -> 20
            length >= 8 -> 15
            else -> 5
        }
        
        // Character variety score
        if (hasUppercase) score += 15
        if (hasLowercase) score += 15
        if (hasDigit) score += 15
        if (hasSpecialChar) score += 20
        
        // Additional complexity
        val uniqueChars = value.toSet().size
        score += (uniqueChars * 2).coerceAtMost(10)
        
        // Penalties
        if (hasSequentialCharacters()) score -= 10
        if (hasRepeatedCharacters()) score -= 10
        if (isCommonPassword()) score -= 25
        
        return when {
            score >= 80 -> PasswordStrength.VERY_STRONG
            score >= 60 -> PasswordStrength.STRONG
            score >= 40 -> PasswordStrength.MODERATE
            score >= 20 -> PasswordStrength.WEAK
            else -> PasswordStrength.VERY_WEAK
        }
    }
    
    /**
     * Calculates Shannon entropy of the password.
     */
    private fun calculateEntropy(): Double {
        val frequencies = value.groupingBy { it }.eachCount()
        val length = value.length.toDouble()
        
        return frequencies.values.sumOf { count ->
            val probability = count / length
            -probability * (Math.log(probability) / Math.log(2.0))
        }
    }
    
    private fun hasSequentialCharacters(): Boolean {
        val sequences = listOf("012", "123", "234", "345", "456", "567", "678", "789",
                               "abc", "bcd", "cde", "def", "efg", "fgh", "ghi", "hij", 
                               "ijk", "jkl", "klm", "lmn", "mno", "nop", "opq", "pqr",
                               "qrs", "rst", "stu", "tuv", "uvw", "vwx", "wxy", "xyz")
        
        val lowerValue = value.lowercase()
        return sequences.any { lowerValue.contains(it) }
    }
    
    private fun hasRepeatedCharacters(): Boolean {
        return value.windowed(3).any { window ->
            window[0] == window[1] && window[1] == window[2]
        }
    }
    
    private fun isCommonPassword(): Boolean {
        val lowerValue = value.lowercase()
        return COMMON_PASSWORDS.contains(lowerValue) || 
               lowerValue.matches(Regex("^(password|pass|admin|user|test|qwerty).*"))
    }
    
    /**
     * Never expose the password in toString
     */
    override fun toString(): String = "Password(***)"
    
    companion object {
        private const val DEFAULT_SALT_LENGTH = 32
        
        private val COMMON_PASSWORDS = setOf(
            "password", "123456", "12345678", "qwerty", "abc123", "monkey",
            "1234567", "letmein", "trustno1", "dragon", "baseball", "iloveyou",
            "master", "sunshine", "ashley", "bailey", "passw0rd", "shadow",
            "123123", "654321", "superman", "qazwsx", "michael", "football"
        )
        
        /**
         * Creates a Password from a plain string.
         */
        @JvmStatic
        fun of(value: String): Password {
            return Password(value)
        }
        
        /**
         * Creates a Password from a plain string or returns null if blank.
         */
        @JvmStatic
        fun ofOrNull(value: String?): Password? {
            if (value.isNullOrBlank()) return null
            return try {
                Password(value)
            } catch (e: IllegalArgumentException) {
                null
            }
        }
        
        /**
         * Generates a cryptographically secure random salt.
         */
        @JvmStatic
        fun generateSalt(length: Int = DEFAULT_SALT_LENGTH): ByteArray {
            val salt = ByteArray(length)
            SecureRandom().nextBytes(salt)
            return salt
        }
        
        /**
         * Generates a random secure password.
         */
        @JvmStatic
        fun generate(
            length: Int = 16,
            includeUppercase: Boolean = true,
            includeLowercase: Boolean = true,
            includeDigits: Boolean = true,
            includeSpecial: Boolean = true
        ): Password {
            require(length >= 8) { "Password length must be at least 8 characters" }
            
            val uppercase = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
            val lowercase = "abcdefghijklmnopqrstuvwxyz"
            val digits = "0123456789"
            val special = "!@#$%^&*()_+-=[]{}|;:,.<>?"
            
            val charPool = buildString {
                if (includeUppercase) append(uppercase)
                if (includeLowercase) append(lowercase)
                if (includeDigits) append(digits)
                if (includeSpecial) append(special)
            }
            
            require(charPool.isNotEmpty()) { "At least one character type must be included" }
            
            val random = SecureRandom()
            val password = (1..length)
                .map { charPool[random.nextInt(charPool.length)] }
                .joinToString("")
            
            return Password(password)
        }
    }
}

/**
 * Represents a hashed password with metadata.
 */
data class HashedPassword(
    val hash: String,
    val salt: String,
    val algorithm: String = "PBKDF2WithHmacSHA256",
    val iterations: Int = 100_000
) {
    /**
     * Verifies if a plain password matches this hash.
     */
    fun verify(plainPassword: Password): Boolean {
        val saltBytes = Base64.getDecoder().decode(salt)
        val hashedAttempt = plainPassword.hash(saltBytes)
        
        return hash == hashedAttempt.hash
    }
    
    override fun toString(): String {
        return "HashedPassword(algorithm=$algorithm, iterations=$iterations)"
    }
}

/**
 * Password validation requirements.
 */
data class PasswordRequirements(
    val minLength: Int = 8,
    val maxLength: Int? = 128,
    val requireUppercase: Boolean = true,
    val requireLowercase: Boolean = true,
    val requireDigit: Boolean = true,
    val requireSpecialChar: Boolean = true,
    val minStrength: PasswordStrength? = PasswordStrength.MODERATE,
    val checkCommonPasswords: Boolean = true
) {
    companion object {
        val DEFAULT = PasswordRequirements()
        val RELAXED = PasswordRequirements(
            minLength = 6,
            requireUppercase = false,
            requireSpecialChar = false,
            minStrength = PasswordStrength.WEAK,
            checkCommonPasswords = false
        )
        val STRICT = PasswordRequirements(
            minLength = 12,
            requireUppercase = true,
            requireLowercase = true,
            requireDigit = true,
            requireSpecialChar = true,
            minStrength = PasswordStrength.STRONG,
            checkCommonPasswords = true
        )
    }
}

/**
 * Password strength levels.
 */
enum class PasswordStrength {
    VERY_WEAK,
    WEAK,
    MODERATE,
    STRONG,
    VERY_STRONG;
    
    val description: String
        get() = when (this) {
            VERY_WEAK -> "Very Weak - Not Recommended"
            WEAK -> "Weak - Consider Strengthening"
            MODERATE -> "Moderate - Acceptable"
            STRONG -> "Strong - Good"
            VERY_STRONG -> "Very Strong - Excellent"
        }
}

/**
 * Result of password validation.
 */
data class PasswordValidationResult(
    val isValid: Boolean,
    val errors: List<String> = emptyList()
) {
    val errorMessage: String
        get() = errors.joinToString("; ")
    
    companion object {
        fun valid() = PasswordValidationResult(true)
        fun invalid(errors: List<String>) = PasswordValidationResult(false, errors)
        fun invalid(error: String) = PasswordValidationResult(false, listOf(error))
    }
}

/**
 * Extension functions
 */
fun String.toPassword(): Password = Password.of(this)
fun String.toPasswordOrNull(): Password? = Password.ofOrNull(this)