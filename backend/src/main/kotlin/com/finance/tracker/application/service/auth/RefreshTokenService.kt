// src/main/kotlin/com/finance/tracker/core/service/auth/RefreshTokenService.kt
package com.finance.tracker.core.service.auth

import com.finance.tracker.api.dto.request.auth.RefreshTokenRequest
import com.finance.tracker.api.dto.response.auth.JwtTokenResponse
import com.finance.tracker.api.dto.response.auth.UserResponse
import com.finance.tracker.api.mapper.UserMapper
import com.finance.tracker.core.exceptions.BusinessException
import com.finance.tracker.core.exceptions.ValidationException
import com.finance.tracker.domain.entities.RefreshToken
import com.finance.tracker.domain.entities.User
import com.finance.tracker.domain.repositories.RefreshTokenRepository
import com.finance.tracker.domain.repositories.UserRepository
import com.finance.tracker.api.validation.utils.ValidationUtils
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.*

@Service
class RefreshTokenService(
    private val refreshTokenRepository: RefreshTokenRepository,
    private val userRepository: UserRepository,
    private val jwtTokenService: JwtTokenService,
    private val auditService: AuditService? = null,
    private val userMapper: UserMapper = UserMapper()
) {

    private val log = LoggerFactory.getLogger(RefreshTokenService::class.java)
    
    companion object {
        private const val REFRESH_TOKEN_EXPIRY_DAYS = 30L
        private const val MAX_ACTIVE_TOKENS_PER_USER = 5
    }

    @Transactional
    fun refreshTokens(request: RefreshTokenRequest): Pair<UserResponse, JwtTokenResponse> {
        log.info("Processing token refresh request")

        // Validate request
        validateRefreshRequest(request)

        // Extract user ID from refresh token
        val userId = extractUserIdFromRefreshToken(request.refreshToken)
            ?: throw BusinessException("Invalid refresh token")

        // Find user
        val user = userRepository.findById(userId)
            .orElseThrow { BusinessException("User not found") }

        // Check if account is active
        checkAccountStatus(user)

        // Validate refresh token
        val refreshToken = validateRefreshToken(request.refreshToken, user)
            ?: throw BusinessException("Invalid or expired refresh token")

        // Invalidate old refresh token
        invalidateRefreshToken(refreshToken)

        // Generate new tokens
        val newTokens = generateNewTokens(user)

        // Store new refresh token
        storeRefreshToken(newTokens.refreshToken, user)

        // Log refresh event
        logTokenRefresh(user, refreshToken)

        log.info("Tokens refreshed successfully for user: {}", user.id)

        return Pair(userMapper.toResponse(user), newTokens)
    }

    @Transactional
    fun refreshTokensWithDeviceInfo(
        request: RefreshTokenRequest,
        deviceInfo: Map<String, String> = emptyMap()
    ): Pair<UserResponse, JwtTokenResponse> {
        val (userResponse, tokens) = refreshTokens(request)
        
        // Update device information
        auditService?.logEvent(
            userId = userResponse.id,
            action = "TOKEN_REFRESHED_WITH_DEVICE",
            entityType = "USER",
            entityId = userResponse.id.toString(),
            details = deviceInfo
        )
        
        return Pair(userResponse, tokens)
    }

    @Transactional
    fun createRefreshToken(user: User, rememberMe: Boolean = false): RefreshToken {
        log.debug("Creating refresh token for user: {}", user.id)

        val token = jwtTokenService.generateRefreshToken(user, rememberMe)
        
        val refreshToken = RefreshToken(
            id = UUID.randomUUID(),
            token = token,
            userId = user.id!!,
            expiresAt = LocalDateTime.now().plusDays(REFRESH_TOKEN_EXPIRY_DAYS),
            isRevoked = false,
            createdAt = LocalDateTime.now(),
            lastUsedAt = LocalDateTime.now()
        )

        // Clean up old tokens if user has too many
        cleanupOldTokens(user.id!!)

        return refreshTokenRepository.save(refreshToken)
    }

    @Transactional
    fun revokeRefreshToken(token: String): Boolean {
        log.info("Revoking refresh token")

        return try {
            val refreshToken = refreshTokenRepository.findByToken(token)
            if (refreshToken != null) {
                refreshToken.isRevoked = true
                refreshTokenRepository.save(refreshToken)
                
                auditService?.logEvent(
                    userId = refreshToken.userId,
                    action = "REFRESH_TOKEN_REVOKED",
                    entityType = "TOKEN",
                    entityId = refreshToken.id.toString(),
                    details = mapOf("revokedAt" to LocalDateTime.now().toString())
                )
                
                true
            } else {
                false
            }
        } catch (e: Exception) {
            log.error("Failed to revoke refresh token: {}", e.message)
            false
        }
    }

    @Transactional
    fun revokeAllUserTokens(userId: String): Int {
        log.info("Revoking all refresh tokens for user: {}", userId)

        val tokens = refreshTokenRepository.findByUserIdAndIsRevokedFalse(UUID.fromString(userId))
        if (tokens.isEmpty()) {
            return 0
        }

        tokens.forEach { token ->
            token.isRevoked = true
            token.revokedAt = LocalDateTime.now()
        }

        refreshTokenRepository.saveAll(tokens)

        auditService?.logEvent(
            userId = UUID.fromString(userId),
            action = "ALL_REFRESH_TOKENS_REVOKED",
            entityType = "USER",
            entityId = userId,
            details = mapOf(
                "revokedCount" to tokens.size,
                "revokedAt" to LocalDateTime.now().toString()
            )
        )

        log.info("Revoked {} refresh tokens for user: {}", tokens.size, userId)
        return tokens.size
    }

    @Transactional
    fun validateAndRefreshAccessToken(refreshToken: String): String? {
        log.debug("Validating and refreshing access token")

        return try {
            val userId = extractUserIdFromRefreshToken(refreshToken)
                ?: return null

            val user = userRepository.findById(userId)
                .orElse(null) ?: return null

            val tokenEntity = validateRefreshToken(refreshToken, user)
                ?: return null

            // Update last used timestamp
            tokenEntity.lastUsedAt = LocalDateTime.now()
            refreshTokenRepository.save(tokenEntity)

            // Generate new access token
            jwtTokenService.generateAccessToken(user)
        } catch (e: Exception) {
            log.error("Failed to refresh access token: {}", e.message)
            null
        }
    }

    fun getActiveTokens(userId: String): List<Map<String, Any>> {
        val tokens = refreshTokenRepository.findByUserIdAndIsRevokedFalse(UUID.fromString(userId))
        
        return tokens.map { token ->
            mapOf(
                "id" to token.id.toString(),
                "createdAt" to token.createdAt,
                "lastUsedAt" to token.lastUsedAt,
                "expiresAt" to token.expiresAt,
                "isExpired" to token.expiresAt.isBefore(LocalDateTime.now()),
                "deviceInfo" to token.deviceInfo ?: emptyMap()
            )
        }
    }

    fun checkTokenValidity(token: String): Map<String, Any> {
        return try {
            val userId = extractUserIdFromRefreshToken(token)
            val isValid = userId != null && 
                refreshTokenRepository.existsByTokenAndIsRevokedFalseAndExpiresAtAfter(
                    token, LocalDateTime.now()
                )
            
            mapOf(
                "isValid" to isValid,
                "userId" to userId?.toString(),
                "checkedAt" to LocalDateTime.now().toString()
            )
        } catch (e: Exception) {
            mapOf(
                "isValid" to false,
                "error" to e.message,
                "checkedAt" to LocalDateTime.now().toString()
            )
        }
    }

    private fun validateRefreshRequest(request: RefreshTokenRequest) {
        val errors = mutableListOf<String>()

        if (request.refreshToken.isBlank()) {
            errors.add("Refresh token is required")
        }

        if (errors.isNotEmpty()) {
            throw ValidationException(
                message = "Refresh token validation failed",
                details = errors.associateWith { listOf(it) }
            )
        }
    }

    private fun extractUserIdFromRefreshToken(token: String): UUID? {
        return try {
            jwtTokenService.extractUserIdFromToken(token)
        } catch (e: Exception) {
            log.warn("Failed to extract user ID from refresh token: {}", e.message)
            null
        }
    }

    private fun checkAccountStatus(user: User) {
        if (user.isActive == false) {
            throw BusinessException("Account is deactivated")
        }

        if (user.isEmailVerified == false) {
            throw BusinessException("Email not verified")
        }
    }

    private fun validateRefreshToken(token: String, user: User): RefreshToken? {
        return try {
            val refreshToken = refreshTokenRepository.findByToken(token)
            
            if (refreshToken == null) {
                log.warn("Refresh token not found in database")
                return null
            }

            if (refreshToken.isRevoked) {
                log.warn("Refresh token has been revoked")
                return null
            }

            if (refreshToken.expiresAt.isBefore(LocalDateTime.now())) {
                log.warn("Refresh token has expired")
                return null
            }

            if (refreshToken.userId != user.id) {
                log.warn("Refresh token does not belong to user")
                return null
            }

            refreshToken
        } catch (e: Exception) {
            log.error("Error validating refresh token: {}", e.message)
            null
        }
    }

    private fun invalidateRefreshToken(refreshToken: RefreshToken) {
        refreshToken.isRevoked = true
        refreshToken.revokedAt = LocalDateTime.now()
        refreshTokenRepository.save(refreshToken)
    }

    private fun generateNewTokens(user: User): JwtTokenResponse {
        return jwtTokenService.generateTokens(user)
    }

    private fun storeRefreshToken(refreshToken: String?, user: User) {
        if (refreshToken != null) {
            createRefreshToken(user)
        }
    }

    private fun logTokenRefresh(user: User, oldToken: RefreshToken) {
        auditService?.logEvent(
            userId = user.id,
            action = "TOKENS_REFRESHED",
            entityType = "USER",
            entityId = user.id.toString(),
            details = mapOf(
                "oldTokenId" to oldToken.id.toString(),
                "refreshTime" to LocalDateTime.now().toString()
            )
        )
    }

    private fun cleanupOldTokens(userId: UUID) {
        val activeTokens = refreshTokenRepository.findByUserIdAndIsRevokedFalse(userId)
        
        if (activeTokens.size >= MAX_ACTIVE_TOKENS_PER_USER) {
            // Sort by last used and remove oldest
            val sortedTokens = activeTokens.sortedBy { it.lastUsedAt }
            val tokensToRemove = sortedTokens.take(activeTokens.size - MAX_ACTIVE_TOKENS_PER_USER + 1)
            
            tokensToRemove.forEach { token ->
                token.isRevoked = true
                token.revokedAt = LocalDateTime.now()
            }
            
            refreshTokenRepository.saveAll(tokensToRemove)
            
            log.debug("Cleaned up {} old tokens for user: {}", tokensToRemove.size, userId)
        }
    }

    @Transactional
    fun cleanupExpiredTokens(): Int {
        log.info("Cleaning up expired refresh tokens")
        
        val expiredTokens = refreshTokenRepository.findExpiredTokens(LocalDateTime.now())
        if (expiredTokens.isEmpty()) {
            return 0
        }
        
        expiredTokens.forEach { token ->
            token.isRevoked = true
            token.revokedAt = LocalDateTime.now()
        }
        
        refreshTokenRepository.saveAll(expiredTokens)
        
        log.info("Cleaned up {} expired refresh tokens", expiredTokens.size)
        return expiredTokens.size
    }

    @Transactional
    fun rotateRefreshToken(oldToken: String): Pair<String, String>? {
        log.debug("Rotating refresh token")

        return try {
            val userId = extractUserIdFromRefreshToken(oldToken)
                ?: return null

            val user = userRepository.findById(userId)
                .orElse(null) ?: return null

            val tokenEntity = validateRefreshToken(oldToken, user)
                ?: return null

            // Invalidate old token
            invalidateRefreshToken(tokenEntity)

            // Generate new tokens
            val newTokens = generateNewTokens(user)

            // Store new refresh token
            storeRefreshToken(newTokens.refreshToken, user)

            Pair(newTokens.accessToken, newTokens.refreshToken ?: "")
        } catch (e: Exception) {
            log.error("Failed to rotate refresh token: {}", e.message)
            null
        }
    }

    fun getTokenStatistics(): Map<String, Any> {
        val totalTokens = refreshTokenRepository.count()
        val activeTokens = refreshTokenRepository.countByIsRevokedFalse()
        val expiredTokens = refreshTokenRepository.countExpiredTokens(LocalDateTime.now())
        
        return mapOf(
            "totalTokens" to totalTokens,
            "activeTokens" to activeTokens,
            "expiredTokens" to expiredTokens,
            "expiredPercentage" to if (totalTokens > 0) {
                (expiredTokens.toDouble() / totalTokens.toDouble()) * 100
            } else 0.0
        )
    }
}