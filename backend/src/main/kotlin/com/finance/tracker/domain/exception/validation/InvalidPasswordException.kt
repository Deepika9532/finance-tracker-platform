package com.financetracker.exception.validation

import com.financetracker.exception.DomainException

/**
 * Thrown when password validation fails
 */
class InvalidPasswordException(
    reason: String,
    requirements: Map<String, Any>? = null
) : ValidationException(
    message = "Invalid password. $reason",
    code = "INVALID_PASSWORD",
    details = buildDetails(reason, requirements)
) {
    companion object {
        private fun buildDetails(
            reason: String,
            requirements: Map<String, Any>?
        ): Map<String, Any> {
            val details = mutableMapOf<String, Any>(
                "reason" to reason,
                "suggestion" to "Use a stronger password with mixed characters"
            )
            requirements?.forEach { (key, value) -> details[key] = value }
            return details
        }
        
        fun tooShort(minLength: Int): InvalidPasswordException {
            return InvalidPasswordException(
                reason = "Password must be at least $minLength characters long",
                requirements = mapOf(
                    "minLength" to minLength,
                    "validationRule" to "password.length >= $minLength"
                )
            )
        }
        
        fun tooLong(maxLength: Int): InvalidPasswordException {
            return InvalidPasswordException(
                reason = "Password must not exceed $maxLength characters",
                requirements = mapOf("maxLength" to maxLength)
            )
        }
        
        fun missingUppercase(): InvalidPasswordException {
            return InvalidPasswordException(
                reason = "Password must contain at least one uppercase letter",
                requirements = mapOf("requiresUppercase" to true)
            )
        }
        
        fun missingLowercase(): InvalidPasswordException {
            return InvalidPasswordException(
                reason = "Password must contain at least one lowercase letter",
                requirements = mapOf("requiresLowercase" to true)
            )
        }
        
        fun missingDigit(): InvalidPasswordException {
            return InvalidPasswordException(
                reason = "Password must contain at least one digit",
                requirements = mapOf("requiresDigit" to true)
            )
        }
        
        fun missingSpecialCharacter(): InvalidPasswordException {
            return InvalidPasswordException(
                reason = "Password must contain at least one special character",
                requirements = mapOf("requiresSpecialChar" to true)
            )
        }
        
        fun commonPassword(): InvalidPasswordException {
            return InvalidPasswordException(
                reason = "Password is too common or easily guessable",
                requirements = mapOf("requiresUncommon" to true)
            )
        }
        
        fun containsPersonalInfo(field: String): InvalidPasswordException {
            return InvalidPasswordException(
                reason = "Password cannot contain personal information: $field",
                requirements = mapOf("disallowedContent" to field)
            )
        }
        
        fun sequentialCharacters(): InvalidPasswordException {
            return InvalidPasswordException(
                reason = "Password cannot contain sequential characters (e.g., 123, abc)",
                requirements = mapOf("disallowsSequential" to true)
            )
        }
        
        fun repeatedCharacters(): InvalidPasswordException {
            return InvalidPasswordException(
                reason = "Password cannot contain repeated characters (e.g., aaa, 111)",
                requirements = mapOf("disallowsRepeated" to true)
            )
        }
        
        fun multipleViolations(violations: List<String>): InvalidPasswordException {
            return InvalidPasswordException(
                reason = "Multiple password violations: ${violations.joinToString("; ")}",
                requirements = mapOf("violations" to violations)
            )
        }
    }
}