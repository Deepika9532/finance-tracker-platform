// src/main/kotlin/com/finance/tracker/api/validation/annotations/ValidCurrency.kt
package com.finance.tracker.api.validation.annotations

import com.finance.tracker.api.validation.validators.CurrencyValidator
import jakarta.validation.Constraint
import jakarta.validation.Payload
import kotlin.reflect.KClass

/**
 * Validates that a currency code is a valid ISO 4217 currency code
 */
@Target(
    AnnotationTarget.FIELD,
    AnnotationTarget.PROPERTY_GETTER,
    AnnotationTarget.PROPERTY_SETTER,
    AnnotationTarget.VALUE_PARAMETER,
    AnnotationTarget.TYPE_PARAMETER,
    AnnotationTarget.ANNOTATION_CLASS
)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [CurrencyValidator::class])
@MustBeDocumented
annotation class ValidCurrency(
    val message: String = "Invalid currency code. Must be a valid ISO 4217 currency code.",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
    
    /**
     * Whether to allow cryptocurrencies
     */
    val allowCrypto: Boolean = false,
    
    /**
     * Whether to allow historical currencies
     */
    val allowHistorical: Boolean = false,
    
    /**
     * Whether to allow test currencies (XTS)
     */
    val allowTest: Boolean = false,
    
    /**
     * Specific currencies to allow (overrides other settings)
     */
    val allowedCurrencies: Array<String> = [],
    
    /**
     * Specific currencies to disallow
     */
    val disallowedCurrencies: Array<String> = []
)