package com.finance.tracker.infrastructure.security

import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.SignatureAlgorithm
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.core.Authentication
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Component
import java.security.Key
import java.util.*

@Component
class JwtTokenProvider(
    @Value("\${jwt.secret:mySecretKeyThatIsAtLeast256BitsLongForHS256Algorithm}")
    private val jwtSecret: String,
    
    @Value("\${jwt.expiration:86400000}") // 24 hours in milliseconds
    private val jwtExpirationMs: Long,
    
    @Value("\${jwt.refresh.expiration:604800000}") // 7 days in milliseconds
    private val jwtRefreshExpirationMs: Long
) {
    
    private val key: Key by lazy {
        Keys.hmacShaKeyFor(jwtSecret.toByteArray())
    }
    
    /**
     * Generate JWT token from Authentication object
     */
    fun generateToken(authentication: Authentication): String {
        val userPrincipal = authentication.principal as UserDetails
        return generateTokenFromUsername(userPrincipal.username)
    }
    
    /**
     * Generate JWT token from username
     */
    fun generateTokenFromUsername(username: String): String {
        val now = Date()
        val expiryDate = Date(now.time + jwtExpirationMs)
        
        return Jwts.builder()
            .setSubject(username)
            .setIssuedAt(now)
            .setExpiration(expiryDate)
            .signWith(key, SignatureAlgorithm.HS256)
            .compact()
    }
    
    /**
     * Generate refresh token from username
     */
    fun generateRefreshToken(username: String): String {
        val now = Date()
        val expiryDate = Date(now.time + jwtRefreshExpirationMs)
        
        return Jwts.builder()
            .setSubject(username)
            .setIssuedAt(now)
            .setExpiration(expiryDate)
            .claim("type", "refresh")
            .signWith(key, SignatureAlgorithm.HS256)
            .compact()
    }
    
    /**
     * Generate token with custom expiration
     */
    fun generateTokenWithExpiration(username: String, expirationMs: Long): String {
        val now = Date()
        val expiryDate = Date(now.time + expirationMs)
        
        return Jwts.builder()
            .setSubject(username)
            .setIssuedAt(now)
            .setExpiration(expiryDate)
            .signWith(key, SignatureAlgorithm.HS256)
            .compact()
    }
    
    /**
     * Extract username from JWT token
     */
    fun getUsernameFromToken(token: String): String {
        val claims = getAllClaimsFromToken(token)
        return claims.subject
    }
    
    /**
     * Extract user ID from JWT token (if stored as claim)
     */
    fun getUserIdFromToken(token: String): UUID? {
        val claims = getAllClaimsFromToken(token)
        val userIdStr = claims["userId"] as? String
        return userIdStr?.let { UUID.fromString(it) }
    }
    
    /**
     * Get expiration date from token
     */
    fun getExpirationDateFromToken(token: String): Date {
        val claims = getAllClaimsFromToken(token)
        return claims.expiration
    }
    
    /**
     * Validate JWT token
     */
    fun validateToken(token: String): Boolean {
        return try {
            Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
            true
        } catch (ex: Exception) {
            // Log the exception in production
            when (ex) {
                is io.jsonwebtoken.security.SecurityException -> {
                    // Invalid JWT signature
                }
                is io.jsonwebtoken.MalformedJwtException -> {
                    // Invalid JWT token
                }
                is io.jsonwebtoken.ExpiredJwtException -> {
                    // Expired JWT token
                }
                is io.jsonwebtoken.UnsupportedJwtException -> {
                    // Unsupported JWT token
                }
                is IllegalArgumentException -> {
                    // JWT claims string is empty
                }
            }
            false
        }
    }
    
    /**
     * Validate token against username
     */
    fun validateToken(token: String, userDetails: UserDetails): Boolean {
        val username = getUsernameFromToken(token)
        return username == userDetails.username && !isTokenExpired(token)
    }
    
    /**
     * Check if token is expired
     */
    fun isTokenExpired(token: String): Boolean {
        val expiration = getExpirationDateFromToken(token)
        return expiration.before(Date())
    }
    
    /**
     * Check if token is a refresh token
     */
    fun isRefreshToken(token: String): Boolean {
        val claims = getAllClaimsFromToken(token)
        return claims["type"] == "refresh"
    }
    
    /**
     * Get remaining validity time in milliseconds
     */
    fun getRemainingValidityTime(token: String): Long {
        val expiration = getExpirationDateFromToken(token)
        val now = Date()
        return expiration.time - now.time
    }
    
    /**
     * Generate token with additional claims
     */
    fun generateTokenWithClaims(
        username: String,
        additionalClaims: Map<String, Any> = emptyMap()
    ): String {
        val now = Date()
        val expiryDate = Date(now.time + jwtExpirationMs)
        
        val builder = Jwts.builder()
            .setSubject(username)
            .setIssuedAt(now)
            .setExpiration(expiryDate)
        
        additionalClaims.forEach { (key, value) ->
            builder.claim(key, value)
        }
        
        return builder
            .signWith(key, SignatureAlgorithm.HS256)
            .compact()
    }
    
    /**
     * Extract a specific claim by name
     */
    fun getClaimFromToken(token: String, claimName: String): Any? {
        val claims = getAllClaimsFromToken(token)
        return claims[claimName]
    }
    
    /**
     * Extract all claims from token
     */
    private fun getAllClaimsFromToken(token: String): Claims {
        return Jwts.parserBuilder()
            .setSigningKey(key)
            .build()
            .parseClaimsJws(token)
            .body
    }
    
    /**
     * Get claim by name
     */
    fun getClaimFromToken(token: String, claimName: String): Any? {
        val claims = getAllClaimsFromToken(token)
        return claims[claimName]
    }
}