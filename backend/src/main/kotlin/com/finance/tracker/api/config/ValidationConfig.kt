// src/main/kotlin/com/finance/tracker/api/config/ValidationConfig.kt
package com.finance.tracker.api.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.validation.beanvalidation.MethodValidationPostProcessor

@Configuration
class ValidationConfig {

    /**
     * Enable method-level validation
     */
    @Bean
    fun methodValidationPostProcessor(): MethodValidationPostProcessor {
        val processor = MethodValidationPostProcessor()
        processor.setProxyTargetClass(true)
        return processor
    }

    /**
     * Custom validator for additional validation logic
     */
    @Bean
    fun customValidator(): jakarta.validation.Validator {
        return jakarta.validation.Validation.buildDefaultValidatorFactory().validator
    }
}