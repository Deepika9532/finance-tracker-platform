package com.example.financeapp.infrastructure.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource
import org.springframework.beans.factory.annotation.Value

/**
 * CORS (Cross-Origin Resource Sharing) Configuration
 * Configures which origins, methods, and headers are allowed for cross-origin requests
 */
@Configuration
class CorsConfig {
    
    @Value("\${app.cors.allowed-origins:http://localhost:3000,http://localhost:4200}")
    private lateinit var allowedOrigins: String
    
    @Value("\${app.cors.allowed-methods:GET,POST,PUT,PATCH,DELETE,OPTIONS}")
    private lateinit var allowedMethods: String
    
    @Value("\${app.cors.allowed-headers:*}")
    private lateinit var allowedHeaders: String
    
    @Value("\${app.cors.exposed-headers:Authorization,Content-Type}")
    private lateinit var exposedHeaders: String
    
    @Value("\${app.cors.allow-credentials:true}")
    private var allowCredentials: Boolean = true
    
    @Value("\${app.cors.max-age:3600}")
    private var maxAge: Long = 3600
    
    /**
     * Configure CORS settings
     */
    @Bean
    fun corsConfigurationSource(): CorsConfigurationSource {
        val configuration = CorsConfiguration()
        
        // Allow specific origins (can be configured via application.yml)
        configuration.allowedOrigins = allowedOrigins.split(",").map { it.trim() }
        
        // Allow specific HTTP methods
        configuration.allowedMethods = allowedMethods.split(",").map { it.trim() }
        
        // Allow specific headers
        if (allowedHeaders == "*") {
            configuration.addAllowedHeader("*")
        } else {
            configuration.allowedHeaders = allowedHeaders.split(",").map { it.trim() }
        }
        
        // Expose specific headers to the client
        configuration.exposedHeaders = exposedHeaders.split(",").map { it.trim() }
        
        // Allow credentials (cookies, authorization headers)
        configuration.allowCredentials = allowCredentials
        
        // Cache preflight response for specified duration
        configuration.maxAge = maxAge
        
        val source = UrlBasedCorsConfigurationSource()
        source.registerCorsConfiguration("/**", configuration)
        
        return source
    }
}