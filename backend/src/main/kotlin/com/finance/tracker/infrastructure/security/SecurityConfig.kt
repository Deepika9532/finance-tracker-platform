// src/main/kotlin/com/finance/tracker/infrastructure/security/SecurityConfig.kt
package com.finance.tracker.infrastructure.security

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.dao.DaoAuthenticationProvider
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(
    prePostEnabled = true,
    securedEnabled = true,
    jsr250Enabled = true
)
class SecurityConfig(
    private val userDetailsService: UserDetailsService,
    private val jwtAuthFilter: JwtAuthFilter,
    private val passwordEncoder: PasswordEncoder
) {
    
    /**
     * Configure HTTP security
     */
    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            // Disable CSRF as we're using JWT
            .csrf { it.disable() }
            
            // Enable CORS with custom configuration
            .cors { it.configurationSource(corsConfigurationSource()) }
            
            // Configure session management - stateless for JWT
            .sessionManagement { 
                it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) 
            }
            
            // Configure authorization rules
            .authorizeHttpRequests { authorize ->
                authorize
                    // Public endpoints - no authentication required
                    .requestMatchers(
                        "/api/auth/**",
                        "/api/public/**",
                        "/actuator/health",
                        "/actuator/info",
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        "/v3/api-docs/**",
                        "/swagger-resources/**",
                        "/webjars/**",
                        "/error"
                    ).permitAll()
                    
                    // Allow OPTIONS requests for CORS preflight
                    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                    
                    // All other requests require authentication
                    .anyRequest().authenticated()
            }
            
            // Add JWT authentication filter
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter::class.java)
            
            // Configure authentication provider
            .authenticationProvider(authenticationProvider())
        
        return http.build()
    }
    
    /**
     * Configure authentication provider with custom UserDetailsService
     */
    @Bean
    fun authenticationProvider(): DaoAuthenticationProvider {
        val authProvider = DaoAuthenticationProvider()
        authProvider.setUserDetailsService(userDetailsService)
        authProvider.setPasswordEncoder(passwordEncoder)
        return authProvider
    }
    
    /**
     * Expose authentication manager as a bean
     */
    @Bean
    fun authenticationManager(authConfig: AuthenticationConfiguration): AuthenticationManager {
        return authConfig.authenticationManager
    }
    
    /**
     * Configure CORS
     */
    @Bean
    fun corsConfigurationSource(): CorsConfigurationSource {
        val configuration = CorsConfiguration()
        
        // Allow specific origins (configure based on your frontend URL)
        configuration.allowedOrigins = listOf(
            "http://localhost:3000",
            "http://localhost:4200",
            "http://localhost:8080",
            "https://yourdomain.com"
        )
        
        // Allow all HTTP methods
        configuration.allowedMethods = listOf(
            "GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"
        )
        
        // Allow all headers
        configuration.allowedHeaders = listOf("*")
        
        // Allow credentials (cookies, authorization headers)
        configuration.allowCredentials = true
        
        // Expose Authorization header to frontend
        configuration.exposedHeaders = listOf("Authorization")
        
        // Cache preflight response for 1 hour
        configuration.maxAge = 3600L
        
        val source = UrlBasedCorsConfigurationSource()
        source.registerCorsConfiguration("/**", configuration)
        return source
    }
}

/**
 * JWT Authentication Entry Point
 * Handles unauthorized access attempts
 */
@Component
class JwtAuthenticationEntryPoint : org.springframework.security.web.AuthenticationEntryPoint {
    
    override fun commence(
        request: jakarta.servlet.http.HttpServletRequest,
        response: jakarta.servlet.http.HttpServletResponse,
        authException: org.springframework.security.core.AuthenticationException
    ) {
        // Return 401 Unauthorized with JSON error response
        response.contentType = "application/json"
        response.status = jakarta.servlet.http.HttpServletResponse.SC_UNAUTHORIZED
        response.writer.write(
            """
            {
                "error": "Unauthorized",
                "message": "Authentication is required to access this resource",
                "path": "${request.servletPath}",
                "timestamp": "${java.time.Instant.now()}"
            }
            """.trimIndent()
        )
    }
}

/**
 * JWT Access Denied Handler
 * Handles access denied (403) scenarios
 */
@Component
class JwtAccessDeniedHandler : org.springframework.security.web.access.AccessDeniedHandler {
    
    override fun handle(
        request: jakarta.servlet.http.HttpServletRequest,
        response: jakarta.servlet.http.HttpServletResponse,
        accessDeniedException: org.springframework.security.access.AccessDeniedException
    ) {
        // Return 403 Forbidden with JSON error response
        response.contentType = "application/json"
        response.status = jakarta.servlet.http.HttpServletResponse.SC_FORBIDDEN
        response.writer.write(
            """
            {
                "error": "Forbidden",
                "message": "You don't have permission to access this resource",
                "path": "${request.servletPath}",
                "timestamp": "${java.time.Instant.now()}"
            }
            """.trimIndent()
        )
    }
}