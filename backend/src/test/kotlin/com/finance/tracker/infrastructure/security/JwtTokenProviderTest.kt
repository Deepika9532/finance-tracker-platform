package com.finance.tracker.infrastructure.security

import com.finance.tracker.model.User
import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.SignatureAlgorithm
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.test.util.ReflectionTestUtils
import java.time.LocalDateTime
import java.util.*

@ExtendWith(MockitoExtension::class)
class JwtTokenProviderTest {

    private lateinit var jwtTokenProvider: JwtTokenProvider
    private val secretKey = "test-secret-key-that-is-very-long-for-security-purposes"
    private val accessTokenExpiration = 86400000L // 24 hours
    private val refreshTokenExpiration = 604800000L // 7 days

    @BeforeEach
    fun setUp() {
        jwtTokenProvider = JwtTokenProvider()
        ReflectionTestUtils.setField(jwtTokenProvider, "secretKey", secretKey)
        ReflectionTestUtils.setField(jwtTokenProvider, "accessTokenExpiration", accessTokenExpiration)
        ReflectionTestUtils.setField(jwtTokenProvider, "refreshTokenExpiration", refreshTokenExpiration)
    }

    @Test
    fun `generateAccessToken should create valid token`() {
        // Given
        val user = User(
            id = UUID.randomUUID(),
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )

        // When
        val token = jwtTokenProvider.generateAccessToken(user)

        // Then
        assertNotNull(token)
        assertTrue(token.isNotBlank())
        
        // Verify token can be parsed
        val claims = Jwts.parser()
            .setSigningKey(secretKey)
            .parseClaimsJws(token)
            .body
            
        assertEquals(user.id.toString(), claims.subject)
        assertEquals(user.email, claims["email"])
        assertEquals(user.name, claims["name"])
    }

    @Test
    fun `generateRefreshToken should create valid token`() {
        // Given
        val user = User(
            id = UUID.randomUUID(),
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )

        // When
        val token = jwtTokenProvider.generateRefreshToken(user)

        // Then
        assertNotNull(token)
        assertTrue(token.isNotBlank())
        
        // Verify token can be parsed
        val claims = Jwts.parser()
            .setSigningKey(secretKey)
            .parseClaimsJws(token)
            .body
            
        assertEquals(user.id.toString(), claims.subject)
        assertEquals("REFRESH", claims["type"])
    }

    @Test
    fun `getUserIdFromToken should extract user ID`() {
        // Given
        val userId = UUID.randomUUID()
        val user = User(
            id = userId,
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )
        
        val token = jwtTokenProvider.generateAccessToken(user)

        // When
        val extractedId = jwtTokenProvider.getUserIdFromToken(token)

        // Then
        assertEquals(userId, extractedId)
    }

    @Test
    fun `getEmailFromToken should extract email`() {
        // Given
        val user = User(
            id = UUID.randomUUID(),
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )
        
        val token = jwtTokenProvider.generateAccessToken(user)

        // When
        val email = jwtTokenProvider.getEmailFromToken(token)

        // Then
        assertEquals("test@example.com", email)
    }

    @Test
    fun `getNameFromToken should extract name`() {
        // Given
        val user = User(
            id = UUID.randomUUID(),
            email = "test@example.com",
            passwordHash = "encoded",
            name = "John Doe",
            createdAt = LocalDateTime.now(),
            isActive = true
        )
        
        val token = jwtTokenProvider.generateAccessToken(user)

        // When
        val name = jwtTokenProvider.getNameFromToken(token)

        // Then
        assertEquals("John Doe", name)
    }

    @Test
    fun `validateToken should return true for valid token`() {
        // Given
        val user = User(
            id = UUID.randomUUID(),
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )
        
        val token = jwtTokenProvider.generateAccessToken(user)

        // When
        val isValid = jwtTokenProvider.validateToken(token)

        // Then
        assertTrue(isValid)
    }

    @Test
    fun `validateToken should return false for invalid token`() {
        // Given
        val invalidToken = "invalid.token.string"

        // When
        val isValid = jwtTokenProvider.validateToken(invalidToken)

        // Then
        assertFalse(isValid)
    }

    @Test
    fun `validateToken should return false for expired token`() {
        // Given
        val user = User(
            id = UUID.randomUUID(),
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )
        
        // Create expired token by setting negative expiration
        ReflectionTestUtils.setField(jwtTokenProvider, "accessTokenExpiration", -1000L)
        val expiredToken = jwtTokenProvider.generateAccessToken(user)
        ReflectionTestUtils.setField(jwtTokenProvider, "accessTokenExpiration", accessTokenExpiration)

        // When
        val isValid = jwtTokenProvider.validateToken(expiredToken)

        // Then
        assertFalse(isValid)
    }

    @Test
    fun `validateToken should return false for token with wrong signature`() {
        // Given
        val user = User(
            id = UUID.randomUUID(),
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )
        
        val token = jwtTokenProvider.generateAccessToken(user)
        
        // Create another provider with different secret key
        val otherProvider = JwtTokenProvider()
        ReflectionTestUtils.setField(otherProvider, "secretKey", "different-secret-key")

        // When
        val isValid = otherProvider.validateToken(token)

        // Then
        assertFalse(isValid)
    }

    @Test
    fun `getClaimsFromToken should extract all claims`() {
        // Given
        val user = User(
            id = UUID.randomUUID(),
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )
        
        val token = jwtTokenProvider.generateAccessToken(user)

        // When
        val claims = jwtTokenProvider.getClaimsFromToken(token)

        // Then
        assertNotNull(claims)
        assertEquals(user.id.toString(), claims.subject)
        assertEquals(user.email, claims["email"])
        assertEquals(user.name, claims["name"])
        assertEquals("ACCESS", claims["type"])
    }

    @Test
    fun `getTokenType should extract token type`() {
        // Given
        val user = User(
            id = UUID.randomUUID(),
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )
        
        val accessToken = jwtTokenProvider.generateAccessToken(user)
        val refreshToken = jwtTokenProvider.generateRefreshToken(user)

        // When
        val accessType = jwtTokenProvider.getTokenType(accessToken)
        val refreshType = jwtTokenProvider.getTokenType(refreshToken)

        // Then
        assertEquals("ACCESS", accessType)
        assertEquals("REFRESH", refreshType)
    }

    @Test
    fun `isRefreshToken should return true for refresh tokens`() {
        // Given
        val user = User(
            id = UUID.randomUUID(),
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )
        
        val refreshToken = jwtTokenProvider.generateRefreshToken(user)

        // When
        val isRefresh = jwtTokenProvider.isRefreshToken(refreshToken)

        // Then
        assertTrue(isRefresh)
    }

    @Test
    fun `isRefreshToken should return false for access tokens`() {
        // Given
        val user = User(
            id = UUID.randomUUID(),
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )
        
        val accessToken = jwtTokenProvider.generateAccessToken(user)

        // When
        val isRefresh = jwtTokenProvider.isRefreshToken(accessToken)

        // Then
        assertFalse(isRefresh)
    }

    @Test
    fun `getExpirationDateFromToken should return future date`() {
        // Given
        val user = User(
            id = UUID.randomUUID(),
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )
        
        val token = jwtTokenProvider.generateAccessToken(user)

        // When
        val expirationDate = jwtTokenProvider.getExpirationDateFromToken(token)

        // Then
        assertNotNull(expirationDate)
        assertTrue(expirationDate.after(Date()))
    }

    @Test
    fun `generateToken should include custom claims`() {
        // Given
        val userId = UUID.randomUUID()
        val email = "test@example.com"
        val name = "Test User"
        val type = "CUSTOM"
        val expiration = 3600000L // 1 hour

        // When
        val token = jwtTokenProvider.generateToken(userId, email, name, type, expiration)

        // Then
        assertNotNull(token)
        
        val claims = jwtTokenProvider.getClaimsFromToken(token)
        assertEquals(userId.toString(), claims.subject)
        assertEquals(email, claims["email"])
        assertEquals(name, claims["name"])
        assertEquals(type, claims["type"])
    }

    @Test
    fun `generateToken should handle null name`() {
        // Given
        val userId = UUID.randomUUID()
        val email = "test@example.com"
        val name: String? = null
        val type = "ACCESS"
        val expiration = 3600000L

        // When
        val token = jwtTokenProvider.generateToken(userId, email, name, type, expiration)

        // Then
        assertNotNull(token)
        
        val claims = jwtTokenProvider.getClaimsFromToken(token)
        assertEquals(userId.toString(), claims.subject)
        assertEquals(email, claims["email"])
        assertNull(claims["name"])
    }

    @Test
    fun `getRemainingValidity should return positive for valid token`() {
        // Given
        val user = User(
            id = UUID.randomUUID(),
            email = "test@example.com",
            passwordHash = "encoded",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )
        
        val token = jwtTokenProvider.generateAccessToken(user)

        // When
        val remaining = jwtTokenProvider.getRemainingValidity(token)

        // Then
        assertTrue(remaining > 0)
    }

    @Test
    fun `createBlacklistKey should return formatted key`() {
        // Given
        val token = "test.token.value"

        // When
        val blacklistKey = jwtTokenProvider.createBlacklistKey(token)

        // Then
        assertEquals("jwt:blacklist:test.token.value", blacklistKey)
    }
}