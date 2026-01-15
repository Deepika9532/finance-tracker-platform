package com.finance.tracker.api.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.validation.beanvalidation.MethodValidationPostProcessor

@Configuration
class ValidationConfig {

    /**
     * Enable method-level validation with support for proxy target classes
     * This allows validation on controller method parameters with @Valid, @NotNull, etc.
     */
    @Bean
    fun methodValidationPostProcessor(): MethodValidationPostProcessor {
        val processor = MethodValidationPostProcessor()
        processor.setProxyTargetClass(true)
        return processor
    }

    /**
     * Provides a custom Validator bean for programmatic validation
     * This can be injected where manual validation is needed
     */
    @Bean
    fun customValidator(): jakarta.validation.Validator {
        return jakarta.validation.Validation
            .buildDefaultValidatorFactory()
            .validator
    }
}