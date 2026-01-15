// src/main/kotlin/com/finance/tracker/api/validation/annotations/ValidPassword.kt
package com.finance.tracker.api.validation.annotations

import com.finance.tracker.api.validation.validators.PasswordValidator
import jakarta.validation.Constraint
import jakarta.validation.Payload
import kotlin.reflect.KClass

/**
 * Validates password strength and security requirements
 */
@Target(
    AnnotationTarget.FIELD,
    AnnotationTarget.PROPERTY_GETTER,
    AnnotationTarget.PROPERTY_SETTER,
    AnnotationTarget.VALUE_PARAMETER,
    AnnotationTarget.ANNOTATION_CLASS
)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [PasswordValidator::class])
@MustBeDocumented
annotation class ValidPassword(
    val message: String = "Invalid password",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
    
    /**
     * Minimum password length
     */
    val minLength: Int = 8,
    
    /**
     * Maximum password length
     */
    val maxLength: Int = 128,
    
    /**
     * Whether to require at least one uppercase letter
     */
    val requireUppercase: Boolean = true,
    
    /**
     * Whether to require at least one lowercase letter
     */
    val requireLowercase: Boolean = true,
    
    /**
     * Whether to require at least one digit
     */
    val requireDigit: Boolean = true,
    
    /**
     * Whether to require at least one special character
     */
    val requireSpecialChar: Boolean = true,
    
    /**
     * Whether to allow whitespace
     */
    val allowWhitespace: Boolean = false,
    
    /**
     * Whether to check against common passwords
     */
    val checkCommonPasswords: Boolean = true,
    
    /**
     * Whether to check for sequential characters
     */
    val checkSequential: Boolean = true,
    
    /**
     * Whether to check for repeated characters
     */
    val checkRepeated: Boolean = true,
    
    /**
     * Maximum allowed consecutive identical characters
     */
    val maxConsecutiveIdentical: Int = 2,
    
    /**
     * Whether to check for keyboard patterns
     */
    val checkKeyboardPatterns: Boolean = true,
    
    /**
     * Custom regex pattern for additional validation
     */
    val customPattern: String = "",
    
    /**
     * Whether to validate in strict mode (all rules must pass)
     */
    val strictMode: Boolean = false
)

/**
 * Annotation for validating that two password fields match
 */
@Target(
    AnnotationTarget.TYPE,
    AnnotationTarget.ANNOTATION_CLASS
)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [PasswordMatchValidator::class])
annotation class PasswordMatch(
    val message: String = "Passwords do not match",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
    
    /**
     * Name of the password field
     */
    val passwordField: String = "password",
    
    /**
     * Name of the confirm password field
     */
    val confirmPasswordField: String = "confirmPassword"
)

/**
 * Annotation for validating password change requests
 */
@Target(AnnotationTarget.TYPE)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [PasswordChangeValidator::class])
annotation class ValidPasswordChange(
    val message: String = "Invalid password change request",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
    
    /**
     * Whether to check that new password is different from old
     */
    val requireDifferent: Boolean = true,
    
    /**
     * Minimum time between password changes in hours
     */
    val minChangeIntervalHours: Int = 24
)