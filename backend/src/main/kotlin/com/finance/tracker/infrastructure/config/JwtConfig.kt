package com.example.financeapp.infrastructure.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration
import org.springframework.stereotype.Component

/**
 * JWT Configuration Properties
 * Loads JWT settings from application.yml
 */
@Configuration
@ConfigurationProperties(prefix = "app.jwt")
data class JwtConfig(
    var secret: String = "your-secret-key-change-this-in-production-make-it-at-least-256-bits",
    var expiration: Long = 86400000, // 24 hours in milliseconds
    var refreshExpiration: Long = 604800000, // 7 days in milliseconds
    var issuer: String = "finance-app",
    var tokenPrefix: String = "Bearer ",
    var headerName: String = "Authorization"
)

/**
 * JWT Authentication Filter
 * Filters incoming requests to validate JWT tokens
 */
@Component
class JwtAuthenticationFilter(
    private val jwtService: JwtService,
    private val userDetailsService: org.springframework.security.core.userdetails.UserDetailsService
) : org.springframework.web.filter.OncePerRequestFilter() {
    
    override fun doFilterInternal(
        request: jakarta.servlet.http.HttpServletRequest,
        response: jakarta.servlet.http.HttpServletResponse,
        filterChain: jakarta.servlet.FilterChain
    ) {
        val authHeader = request.getHeader("Authorization")
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response)
            return
        }
        
        try {
            val jwt = authHeader.substring(7)
            val userEmail = jwtService.extractUsername(jwt)
            
            if (userEmail != null && org.springframework.security.core.context.SecurityContextHolder.getContext().authentication == null) {
                val userDetails = userDetailsService.loadUserByUsername(userEmail)
                
                if (jwtService.isTokenValid(jwt, userDetails)) {
                    val authToken = org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.authorities
                    )
                    authToken.details = org.springframework.security.web.authentication.WebAuthenticationDetailsSource()
                        .buildDetails(request)
                    org.springframework.security.core.context.SecurityContextHolder.getContext().authentication = authToken
                }
            }
        } catch (e: Exception) {
            // Log the exception
            logger.error("Cannot set user authentication: ${e.message}")
        }
        
        filterChain.doFilter(request, response)
    }
}

/**
 * JWT Service
 * Handles JWT token generation, validation, and extraction
 */
@Component
class JwtService(
    private val jwtConfig: JwtConfig
) {
    
    fun extractUsername(token: String): String? {
        return extractClaim(token) { it.subject }
    }
    
    fun <T> extractClaim(token: String, claimsResolver: (io.jsonwebtoken.Claims) -> T): T {
        val claims = extractAllClaims(token)
        return claimsResolver(claims)
    }
    
    fun generateToken(userDetails: org.springframework.security.core.userdetails.UserDetails): String {
        return generateToken(HashMap(), userDetails)
    }
    
    fun generateToken(
        extraClaims: Map<String, Any>,
        userDetails: org.springframework.security.core.userdetails.UserDetails
    ): String {
        return buildToken(extraClaims, userDetails, jwtConfig.expiration)
    }
    
    fun generateRefreshToken(userDetails: org.springframework.security.core.userdetails.UserDetails): String {
        return buildToken(HashMap(), userDetails, jwtConfig.refreshExpiration)
    }
    
    private fun buildToken(
        extraClaims: Map<String, Any>,
        userDetails: org.springframework.security.core.userdetails.UserDetails,
        expiration: Long
    ): String {
        return io.jsonwebtoken.Jwts
            .builder()
            .setClaims(extraClaims)
            .setSubject(userDetails.username)
            .setIssuer(jwtConfig.issuer)
            .setIssuedAt(java.util.Date(System.currentTimeMillis()))
            .setExpiration(java.util.Date(System.currentTimeMillis() + expiration))
            .signWith(getSignInKey(), io.jsonwebtoken.SignatureAlgorithm.HS256)
            .compact()
    }
    
    fun isTokenValid(token: String, userDetails: org.springframework.security.core.userdetails.UserDetails): Boolean {
        val username = extractUsername(token)
        return (username == userDetails.username) && !isTokenExpired(token)
    }
    
    private fun isTokenExpired(token: String): Boolean {
        return extractExpiration(token).before(java.util.Date())
    }
    
    private fun extractExpiration(token: String): java.util.Date {
        return extractClaim(token) { it.expiration }
    }
    
    private fun extractAllClaims(token: String): io.jsonwebtoken.Claims {
        return io.jsonwebtoken.Jwts
            .parserBuilder()
            .setSigningKey(getSignInKey())
            .build()
            .parseClaimsJws(token)
            .body
    }
    
    private fun getSignInKey(): java.security.Key {
        val keyBytes = java.util.Base64.getDecoder().decode(jwtConfig.secret)
        return io.jsonwebtoken.security.Keys.hmacShaKeyFor(keyBytes)
    }
}