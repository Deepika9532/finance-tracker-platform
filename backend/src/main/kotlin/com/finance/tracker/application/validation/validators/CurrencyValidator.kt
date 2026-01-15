// src/main/kotlin/com/finance/tracker/api/validation/validators/CurrencyValidator.kt
package com.finance.tracker.api.validation.validators

import com.finance.tracker.api.validation.annotations.ValidCurrency
import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext
import java.util.Currency

class CurrencyValidator : ConstraintValidator<ValidCurrency, String> {
    
    private lateinit var annotation: ValidCurrency
    private val validCurrencies = mutableSetOf<String>()
    private val disallowedCurrencies = mutableSetOf<String>()
    private val cryptocurrencies = setOf("BTC", "ETH", "XRP", "LTC", "BCH", "ADA", "DOT", "LINK", "XLM", "DOGE")
    private val testCurrencies = setOf("XTS")
    
    override fun initialize(constraintAnnotation: ValidCurrency) {
        this.annotation = constraintAnnotation
        
        // Initialize from allowed currencies if specified
        if (annotation.allowedCurrencies.isNotEmpty()) {
            validCurrencies.addAll(annotation.allowedCurrencies.map { it.uppercase() })
            return
        }
        
        // Otherwise, build from ISO 4217 currencies
        validCurrencies.addAll(Currency.getAvailableCurrencies().map { it.currencyCode })
        
        // Add cryptocurrencies if allowed
        if (annotation.allowCrypto) {
            validCurrencies.addAll(cryptocurrencies)
        }
        
        // Add test currencies if allowed
        if (annotation.allowTest) {
            validCurrencies.addAll(testCurrencies)
        }
        
        // Add historical currencies if allowed (sample list)
        if (annotation.allowHistorical) {
            validCurrencies.addAll(setOf("ADP", "ATS", "BEF", "CYP", "DEM", "EEK", "ESP", "FIM", "FRF", "GRD",
                "IEP", "ITL", "LTL", "LUF", "LVL", "MTL", "NLG", "PTE", "SIT", "SKK", "SML", "VAL"))
        }
        
        // Remove disallowed currencies
        if (annotation.disallowedCurrencies.isNotEmpty()) {
            disallowedCurrencies.addAll(annotation.disallowedCurrencies.map { it.uppercase() })
            validCurrencies.removeAll(disallowedCurrencies)
        }
    }
    
    override fun isValid(value: String?, context: ConstraintValidatorContext): Boolean {
        if (value == null) {
            return true // Use @NotNull for null validation
        }
        
        val currencyCode = value.uppercase()
        
        // Check if currency is in valid set
        if (!validCurrencies.contains(currencyCode)) {
            context.disableDefaultConstraintViolation()
            context.buildConstraintViolationWithTemplate(
                "Currency '$value' is not valid. Valid currencies are: ${validCurrencies.sorted().joinToString(", ")}"
            ).addConstraintViolation()
            return false
        }
        
        return true
    }
}