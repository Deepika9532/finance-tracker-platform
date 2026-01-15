package com.example.financeapp.infrastructure.config

import org.springframework.context.annotation.Configuration
import org.springframework.format.FormatterRegistry
import org.springframework.http.converter.HttpMessageConverter
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.fasterxml.jackson.module.kotlin.KotlinModule
import org.springframework.context.annotation.Bean
import org.springframework.web.servlet.config.annotation.ContentNegotiationConfigurer
import org.springframework.http.MediaType

/**
 * Web MVC Configuration
 * Configures Spring MVC settings, message converters, and formatters
 */
@Configuration
class WebConfig : WebMvcConfigurer {
    
    /**
     * Configure ObjectMapper for JSON serialization/deserialization
     */
    @Bean
    fun objectMapper(): ObjectMapper {
        return ObjectMapper().apply {
            // Register Kotlin module for Kotlin-specific features
            registerModule(KotlinModule.Builder().build())
            
            // Register Java Time module for LocalDateTime, LocalDate, etc.
            registerModule(JavaTimeModule())
            
            // Disable writing dates as timestamps (use ISO-8601 format instead)
            disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            
            // Don't fail on unknown properties
            configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            
            // Pretty print JSON in development
            enable(SerializationFeature.INDENT_OUTPUT)
        }
    }
    
    /**
     * Configure message converters for HTTP requests/responses
     */
    override fun configureMessageConverters(converters: MutableList<HttpMessageConverter<*>>) {
        val jsonConverter = MappingJackson2HttpMessageConverter(objectMapper())
        converters.add(jsonConverter)
    }
    
    /**
     * Configure content negotiation
     */
    override fun configureContentNegotiation(configurer: ContentNegotiationConfigurer) {
        configurer
            .defaultContentType(MediaType.APPLICATION_JSON)
            .favorParameter(false)
            .ignoreAcceptHeader(false)
    }
    
    /**
     * Add custom formatters and converters
     */
    override fun addFormatters(registry: FormatterRegistry) {
        // Add custom formatters here if needed
        // Example: registry.addFormatter(CustomDateFormatter())
    }
}