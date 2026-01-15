// src/main/kotlin/com/finance/tracker/core/service/auth/ForgotPasswordService.kt
package com.finance.tracker.core.service.auth

import com.finance.tracker.api.dto.request.auth.ForgotPasswordRequest
import com.finance.tracker.core.exceptions.BusinessException
import com.finance.tracker.core.exceptions.ValidationException
import com.finance.tracker.domain.entities.PasswordResetToken
import com.finance.tracker.domain.entities.User
import com.finance.tracker.domain.repositories.PasswordResetTokenRepository
import com.finance.tracker.domain.repositories.UserRepository
import com.finance.tracker.api.validation.utils.ValidationUtils
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.*

@Service
class ForgotPasswordService(
    private val userRepository: UserRepository,
    private val passwordResetTokenRepository: PasswordResetTokenRepository,
    private val emailService: EmailService,
    private val auditService: AuditService? = null,
    private val rateLimitService: RateLimitService? = null
) {

    private val log = LoggerFactory.getLogger(ForgotPasswordService::class.java)
    
    companion object {
        private const val TOKEN_EXPIRY_HOURS = 24L
        private const val MAX_ATTEMPTS_PER_DAY = 5
        private const val TOKEN_LENGTH = 64
    }

    @Transactional
    fun requestPasswordReset(request: ForgotPasswordRequest): Map<String, Any> {
        log.info("Password reset request for email: {}", request.email)

        // Validate request
        validateForgotPasswordRequest(request)

        // Check rate limiting
        checkRateLimit(request.email)

        // Find user by email
        val user = userRepository.findByEmail(request.email.lowercase())
            ?: run {
                // Even if user doesn't exist, we return success for security
                log.warn("Password reset requested for non-existent email: {}", request.email)
                return mapOf(
                    "success" to true,
                    "message" to "If an account exists with this email, a reset link will be sent",
                    "email" to request.email
                )
            }

        // Check if user is allowed to reset password
        checkUserEligibility(user)

        // Generate and save reset token
        val resetToken = generateAndSaveResetToken(user)

        // Send reset email
        val emailSent = sendResetEmail(user, resetToken)

        // Log the request
        logPasswordResetRequest(user, emailSent)

        log.info("Password reset requested successfully for user: {}", user.id)

        return mapOf(
            "success" to true,
            "message" to "If an account exists with this email, a reset link will be sent",
            "email" to request.email,
            "tokenGenerated" to true,
            "emailSent" to emailSent,
            "tokenExpiresAt" to resetToken.expiresAt.toString()
        )
    }

    @Transactional
    fun requestPasswordResetWithAdditionalChecks(
        request: ForgotPasswordRequest,
        ipAddress: String? = null,
        userAgent: String? = null
    ): Map<String, Any> {
        log.info("Password reset request with additional checks for email: {}", request.email)

        // Check suspicious activity
        checkSuspiciousActivity(request.email, ipAddress)

        // Proceed with normal reset request
        val result = requestPasswordReset(request)

        // Log additional details
        auditService?.logEvent(
            action = "PASSWORD_RESET_REQUEST_WITH_CONTEXT",
            entityType = "USER",
            entityId = result["userId"]?.toString(),
            details = mapOf(
                "email" to request.email,
                "ipAddress" to ipAddress,
                "userAgent" to userAgent,
                "requestTime" to LocalDateTime.now().toString()
            )
        )

        return result
    }

    @Transactional
    fun validateResetToken(token: String): Map<String, Any> {
        log.info("Validating password reset token")

        val resetToken = passwordResetTokenRepository.findByToken(token)
            ?: throw BusinessException("Invalid or expired reset token")

        // Check if token is expired
        if (resetToken.expiresAt.isBefore(LocalDateTime.now())) {
            // Clean up expired token
            passwordResetTokenRepository.delete(resetToken)
            throw BusinessException("Reset token has expired")
        }

        // Check if token is already used
        if (resetToken.isUsed) {
            throw BusinessException("Reset token has already been used")
        }

        // Check if user still exists and is active
        val user = userRepository.findById(resetToken.userId)
            .orElseThrow { BusinessException("User not found") }

        if (user.isActive == false) {
            throw BusinessException("Account is deactivated")
        }

        return mapOf(
            "valid" to true,
            "userId" to resetToken.userId.toString(),
            "email" to user.email,
            "expiresAt" to resetToken.expiresAt,
            "tokenId" to resetToken.id.toString()
        )
    }

    @Transactional
    fun resendResetToken(email: String): Map<String, Any> {
        log.info("Resending password reset token for email: {}", email)

        // Check rate limiting
        checkRateLimit(email)

        val user = userRepository.findByEmail(email.lowercase())
            ?: throw BusinessException("User not found")

        // Check existing tokens
        val existingTokens = passwordResetTokenRepository.findByUserIdAndIsUsedFalse(user.id!!)
        
        // Invalidate existing unused tokens
        existingTokens.forEach { token ->
            token.isUsed = true
            token.updatedAt = LocalDateTime.now()
        }
        passwordResetTokenRepository.saveAll(existingTokens)

        // Generate new token
        val newToken = generateAndSaveResetToken(user)

        // Send email
        val emailSent = sendResetEmail(user, newToken)

        return mapOf(
            "success" to emailSent,
            "message" to if (emailSent) "Reset email resent successfully" else "Failed to resend reset email",
            "email" to email,
            "tokenExpiresAt" to newToken.expiresAt.toString()
        )
    }

    @Transactional
    fun cancelResetRequest(token: String): Boolean {
        log.info("Cancelling password reset request for token")

        val resetToken = passwordResetTokenRepository.findByToken(token)
            ?: return false

        resetToken.isUsed = true
        resetToken.cancelledAt = LocalDateTime.now()
        resetToken.updatedAt = LocalDateTime.now()
        
        passwordResetTokenRepository.save(resetToken)

        auditService?.logEvent(
            userId = resetToken.userId,
            action = "PASSWORD_RESET_CANCELLED",
            entityType = "USER",
            entityId = resetToken.userId.toString(),
            details = mapOf(
                "tokenId" to resetToken.id.toString(),
                "cancelledAt" to LocalDateTime.now().toString()
            )
        )

        log.info("Password reset request cancelled for token: {}", token)
        return true
    }

    fun checkResetRequestStatus(email: String): Map<String, Any> {
        val user = userRepository.findByEmail(email.lowercase())
            ?: return mapOf("hasAccount" to false)

        val activeTokens = passwordResetTokenRepository.findByUserIdAndIsUsedFalse(user.id!!)
        
        return mapOf(
            "hasAccount" to true,
            "userId" to user.id.toString(),
            "activeResetRequests" to activeTokens.size,
            "canRequestReset" to canRequestReset(email),
            "lastResetRequest" to getLastResetRequestTime(user.id),
            "accountStatus" to mapOf(
                "isActive" to user.isActive,
                "isEmailVerified" to user.isEmailVerified
            )
        )
    }

    @Transactional
    fun cleanupExpiredTokens(): Int {
        log.info("Cleaning up expired password reset tokens")
        
        val expiredTokens = passwordResetTokenRepository.findExpiredTokens(LocalDateTime.now())
        if (expiredTokens.isEmpty()) {
            return 0
        }
        
        val deletedCount = passwordResetTokenRepository.deleteAll(expiredTokens)
        
        log.info("Cleaned up {} expired password reset tokens", deletedCount)
        
        auditService?.logEvent(
            action = "EXPIRED_RESET_TOKENS_CLEANED",
            entityType = "SYSTEM",
            details = mapOf(
                "cleanedCount" to deletedCount,
                "cleanupTime" to LocalDateTime.now().toString()
            )
        )
        
        return deletedCount
    }

    @Transactional
    fun cleanupUsedTokens(): Int {
        log.info("Cleaning up used password reset tokens")
        
        val usedTokens = passwordResetTokenRepository.findUsedTokens()
        if (usedTokens.isEmpty()) {
            return 0
        }
        
        val deletedCount = passwordResetTokenRepository.deleteAll(usedTokens)
        
        log.info("Cleaned up {} used password reset tokens", deletedCount)
        return deletedCount
    }

    fun getResetStatistics(timeRange: String = "day"): Map<String, Any> {
        val startDate = when (timeRange.lowercase()) {
            "hour" -> LocalDateTime.now().minusHours(1)
            "day" -> LocalDateTime.now().minusDays(1)
            "week" -> LocalDateTime.now().minusWeeks(1)
            "month" -> LocalDateTime.now().minusMonths(1)
            else -> LocalDateTime.now().minusDays(1)
        }

        val stats = passwordResetTokenRepository.getResetStatistics(startDate)
        
        return mapOf(
            "totalRequests" to stats["total"] ?: 0,
            "successfulResets" to stats["successful"] ?: 0,
            "failedAttempts" to stats["failed"] ?: 0,
            "uniqueUsers" to stats["uniqueUsers"] ?: 0,
            "timeRange" to timeRange,
            "startDate" to startDate,
            "endDate" to LocalDateTime.now()
        )
    }

    private fun validateForgotPasswordRequest(request: ForgotPasswordRequest) {
        val errors = mutableListOf<String>()

        if (request.email.isBlank()) {
            errors.add("Email is required")
        }

        if (!ValidationUtils.isValidEmail(request.email)) {
            errors.add("Invalid email format")
        }

        if (errors.isNotEmpty()) {
            throw ValidationException(
                message = "Password reset request validation failed",
                details = errors.associateWith { listOf(it) }
            )
        }
    }

    private fun checkRateLimit(email: String) {
        val attemptsToday = passwordResetTokenRepository.countAttemptsToday(
            email = email,
            startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0)
        )

        if (attemptsToday >= MAX_ATTEMPTS_PER_DAY) {
            throw BusinessException(
                "Too many reset attempts. Please try again tomorrow.",
                details = mapOf(
                    "maxAttempts" to MAX_ATTEMPTS_PER_DAY,
                    "attemptsToday" to attemptsToday
                )
            )
        }
    }

    private fun checkSuspiciousActivity(email: String, ipAddress: String?) {
        if (ipAddress != null) {
            val recentRequests = passwordResetTokenRepository.countRecentRequestsFromIp(
                ipAddress = ipAddress,
                since = LocalDateTime.now().minusHours(1)
            )
            
            if (recentRequests > 10) {
                log.warn("Suspicious password reset activity from IP: {} for email: {}", ipAddress, email)
                
                auditService?.logEvent(
                    action = "SUSPICIOUS_RESET_ACTIVITY",
                    entityType = "SECURITY",
                    details = mapOf(
                        "ipAddress" to ipAddress,
                        "email" to email,
                        "requestCount" to recentRequests,
                        "detectedAt" to LocalDateTime.now().toString()
                    )
                )
            }
        }
    }

    private fun checkUserEligibility(user: User) {
        if (user.isActive == false) {
            throw BusinessException("Account is deactivated. Please contact support.")
        }

        if (user.isEmailVerified == false) {
            throw BusinessException(
                "Email not verified. Please verify your email before resetting password.",
                details = mapOf("requiresVerification" to true)
            )
        }
    }

    private fun generateAndSaveResetToken(user: User): PasswordResetToken {
        // Invalidate any existing unused tokens for this user
        val existingTokens = passwordResetTokenRepository.findByUserIdAndIsUsedFalse(user.id!!)
        existingTokens.forEach { token ->
            token.isUsed = true
            token.updatedAt = LocalDateTime.now()
        }
        passwordResetTokenRepository.saveAll(existingTokens)

        // Generate new token
        val token = generateSecureToken()
        
        val resetToken = PasswordResetToken(
            id = UUID.randomUUID(),
            token = token,
            userId = user.id!!,
            email = user.email,
            expiresAt = LocalDateTime.now().plusHours(TOKEN_EXPIRY_HOURS),
            isUsed = false,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )

        return passwordResetTokenRepository.save(resetToken)
    }

    private fun generateSecureToken(): String {
        val bytes = ByteArray(TOKEN_LENGTH / 2)
        Random().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun sendResetEmail(user: User, resetToken: PasswordResetToken): Boolean {
        return try {
            emailService.sendPasswordResetEmail(user, resetToken.token)
            true
        } catch (e: Exception) {
            log.error("Failed to send reset email to {}: {}", user.email, e.message)
            false
        }
    }

    private fun logPasswordResetRequest(user: User, emailSent: Boolean) {
        auditService?.logEvent(
            userId = user.id,
            action = "PASSWORD_RESET_REQUESTED",
            entityType = "USER",
            entityId = user.id.toString(),
            details = mapOf(
                "email" to user.email,
                "emailSent" to emailSent,
                "requestTime" to LocalDateTime.now().toString()
            )
        )
    }

    private fun canRequestReset(email: String): Boolean {
        val lastRequest = passwordResetTokenRepository.findLastRequestTime(email)
        if (lastRequest == null) {
            return true
        }
        
        // Allow one request per 15 minutes
        return lastRequest.isBefore(LocalDateTime.now().minusMinutes(15))
    }

    private fun getLastResetRequestTime(userId: UUID): LocalDateTime? {
        return passwordResetTokenRepository.findLastRequestTimeByUserId(userId)
    }

    @Transactional
    fun invalidateAllUserTokens(userId: String): Int {
        log.info("Invalidating all password reset tokens for user: {}", userId)

        val tokens = passwordResetTokenRepository.findByUserId(UUID.fromString(userId))
        if (tokens.isEmpty()) {
            return 0
        }

        tokens.forEach { token ->
            token.isUsed = true
            token.updatedAt = LocalDateTime.now()
        }

        passwordResetTokenRepository.saveAll(tokens)

        log.info("Invalidated {} password reset tokens for user: {}", tokens.size, userId)
        return tokens.size
    }

    fun verifyResetToken(token: String, email: String): Boolean {
        return try {
            val resetToken = passwordResetTokenRepository.findByToken(token)
            resetToken != null && 
            resetToken.email == email.lowercase() && 
            !resetToken.isUsed && 
            resetToken.expiresAt.isAfter(LocalDateTime.now())
        } catch (e: Exception) {
            log.error("Error verifying reset token: {}", e.message)
            false
        }
    }
}