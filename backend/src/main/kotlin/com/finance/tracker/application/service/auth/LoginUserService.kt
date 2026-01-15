package com.finance.tracker.application.service.auth

import com.finance.tracker.api.dto.request.auth.LoginRequest
import com.finance.tracker.api.dto.response.auth.JwtTokenResponse
import com.finance.tracker.api.dto.response.auth.UserResponse
import com.finance.tracker.api.mapper.UserMapper
import com.finance.tracker.core.exceptions.BusinessException
import com.finance.tracker.core.exceptions.ValidationException
import com.finance.tracker.domain.entities.User
import com.finance.tracker.domain.repositories.UserRepository
import com.finance.tracker.api.validation.utils.ValidationUtils
import org.slf4j.LoggerFactory
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class LoginUserService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtTokenProvider: JwtTokenProvider,
    private val auditService: AuditService? = null,
    private val loginAttemptService: LoginAttemptService? = null,
    private val userMapper: UserMapper = UserMapper()
) {

    private val log = LoggerFactory.getLogger(LoginUserService::class.java)
    
    companion object {
        private const val MAX_FAILED_ATTEMPTS = 5
        private const val LOCKOUT_DURATION_MINUTES = 15
    }

    @Transactional
    fun login(request: LoginRequest): Pair<UserResponse, JwtTokenResponse> {
        log.info("Login attempt for identifier: {}", request.emailOrUsername)

        // Validate request
        validateLoginRequest(request)

        // Find user by email or username
        val user = findUserByIdentifier(request.emailOrUsername)
            ?: throw BusinessException("Invalid credentials")

        // Check if account is locked
        checkAccountLock(user)

        // Check if account is active
        checkAccountStatus(user)

        // Verify password
        val passwordValid = verifyPassword(request.password, user.passwordHash)

        if (!passwordValid) {
            handleFailedLogin(user)
            throw BusinessException("Invalid credentials")
        }

        // Reset failed login attempts
        resetFailedLoginAttempts(user)

        // Update last login
        updateLastLogin(user)

        // Generate tokens
        val tokens = generateTokens(user, request.rememberMe)

        // Log successful login
        logSuccessfulLogin(user)

        log.info("User logged in successfully: {}", user.id)

        return Pair(userMapper.toResponse(user), tokens)
    }

    @Transactional
    fun loginWithDeviceInfo(
        request: LoginRequest,
        deviceInfo: Map<String, String> = emptyMap()
    ): Pair<UserResponse, JwtTokenResponse> {
        val (userResponse, tokens) = login(request)
        
        // Store device information
        loginAttemptService?.recordDeviceLogin(
            userId = userResponse.id,
            deviceInfo = deviceInfo,
            loginTime = LocalDateTime.now()
        )
        
        return Pair(userResponse, tokens)
    }

    @Transactional
    fun validateLoginSession(token: String): UserResponse {
        return try {
            val userId = jwtTokenProvider.getUserIdFromToken(token)
            val user = userRepository.findById(userId)
                .orElseThrow { BusinessException("User not found") }
            
            // Check if account is still active
            checkAccountStatus(user)
            
            userMapper.toResponse(user)
        } catch (e: Exception) {
            throw BusinessException("Invalid or expired session")
        }
    }

    @Transactional
    fun logout(userId: String, token: String? = null): Boolean {
        log.info("Logging out user: {}", userId)

        try {
            // Invalidate token if provided
            token?.let {
                // TODO: Implement token invalidation in JwtTokenProvider
            }

            // Log logout event
            auditService?.logEvent(
                userId = UUID.fromString(userId),
                action = "USER_LOGOUT",
                entityType = "USER",
                entityId = userId,
                details = mapOf("logoutTime" to LocalDateTime.now().toString())
            )

            log.info("User logged out successfully: {}", userId)
            return true
        } catch (e: Exception) {
            log.error("Failed to logout user: {}", e.message)
            return false
        }
    }

    @Transactional
    fun logoutAllDevices(userId: String): Boolean {
        log.info("Logging out all devices for user: {}", userId)

        try {
            // Invalidate all user tokens
            // TODO: Implement invalidateAllUserTokens in JwtTokenProvider

            // Log event
            auditService?.logEvent(
                userId = UUID.fromString(userId),
                action = "LOGOUT_ALL_DEVICES",
                entityType = "USER",
                entityId = userId,
                details = mapOf("logoutTime" to LocalDateTime.now().toString())
            )

            log.info("All devices logged out for user: {}", userId)
            return true
        } catch (e: Exception) {
            log.error("Failed to logout all devices: {}", e.message)
            return false
        }
    }

    fun checkLoginStatus(userId: String): Map<String, Any> {
        val user = userRepository.findById(UUID.fromString(userId))
            .orElseThrow { BusinessException("User not found") }

        val activeSessions = loginAttemptService?.getActiveSessions(userId) ?: emptyList()

        return mapOf(
            "isLoggedIn" to true,
            "user" to userMapper.toResponse(user),
            "activeSessions" to activeSessions.size,
            "lastLogin" to user.lastLoginAt,
            "accountStatus" to mapOf(
                "isActive" to user.isActive,
                "isLocked" to isAccountLocked(user),
                "isEmailVerified" to user.isEmailVerified
            )
        )
    }

    fun getLoginHistory(userId: String, limit: Int = 10): List<Map<String, Any>> {
        return loginAttemptService?.getLoginHistory(userId, limit) ?: emptyList()
    }

    private fun validateLoginRequest(request: LoginRequest) {
        val errors = mutableListOf<String>()

        if (request.emailOrUsername.isBlank()) {
            errors.add("Email or username is required")
        }

        if (request.password.isBlank()) {
            errors.add("Password is required")
        }

        if (errors.isNotEmpty()) {
            throw ValidationException(
                message = "Login validation failed",
                details = errors.associateWith { listOf(it) }
            )
        }
    }

    private fun findUserByIdentifier(identifier: String): User? {
        return if (ValidationUtils.isValidEmail(identifier)) {
            userRepository.findByEmail(identifier.lowercase())
        } else {
            userRepository.findByUsername(identifier.lowercase())
        }
    }

    private fun checkAccountLock(user: User) {
        if (isAccountLocked(user)) {
            val lockTime = user.accountLockedUntil
            if (lockTime != null && lockTime.isAfter(LocalDateTime.now())) {
                val minutesRemaining = java.time.Duration.between(LocalDateTime.now(), lockTime).toMinutes()
                throw BusinessException(
                    "Account is locked. Try again in $minutesRemaining minutes",
                    details = mapOf(
                        "lockedUntil" to lockTime.toString(),
                        "minutesRemaining" to minutesRemaining
                    )
                )
            } else {
                // Lock has expired, reset it
                user.accountLockedUntil = null
                user.failedLoginAttempts = 0
                userRepository.save(user)
            }
        }
    }

    private fun isAccountLocked(user: User): Boolean {
        return user.accountLockedUntil?.let { it.isAfter(LocalDateTime.now()) } ?: false
    }

    private fun checkAccountStatus(user: User) {
        if (user.isActive == false) {
            throw BusinessException("Account is deactivated. Please contact support.")
        }

        if (user.isEmailVerified == false) {
            throw BusinessException(
                "Email not verified. Please verify your email to login.",
                details = mapOf("requiresVerification" to true)
            )
        }
    }

    private fun verifyPassword(inputPassword: String, storedHash: String): Boolean {
        return passwordEncoder.matches(inputPassword, storedHash)
    }

    private fun handleFailedLogin(user: User) {
        val newFailedAttempts = (user.failedLoginAttempts ?: 0) + 1
        user.failedLoginAttempts = newFailedAttempts

        if (newFailedAttempts >= MAX_FAILED_ATTEMPTS) {
            user.accountLockedUntil = LocalDateTime.now().plusMinutes(LOCKOUT_DURATION_MINUTES.toLong())
            log.warn("Account locked for user: {} due to too many failed attempts", user.id)
            
            auditService?.logEvent(
                userId = user.id,
                action = "ACCOUNT_LOCKED",
                entityType = "USER",
                entityId = user.id.toString(),
                details = mapOf(
                    "failedAttempts" to newFailedAttempts,
                    "lockedUntil" to user.accountLockedUntil.toString(),
                    "reason" to "TOO_MANY_FAILED_LOGIN_ATTEMPTS"
                )
            )
        }

        userRepository.save(user)

        // Log failed attempt
        auditService?.logEvent(
            userId = user.id,
            action = "LOGIN_FAILED",
            entityType = "USER",
            entityId = user.id.toString(),
            details = mapOf(
                "failedAttempts" to newFailedAttempts,
                "maxAttempts" to MAX_FAILED_ATTEMPTS
            )
        )
    }

    private fun resetFailedLoginAttempts(user: User) {
        if (user.failedLoginAttempts ?: 0 > 0) {
            user.failedLoginAttempts = 0
            user.accountLockedUntil = null
            userRepository.save(user)
        }
    }

    private fun updateLastLogin(user: User) {
        user.lastLoginAt = LocalDateTime.now()
        userRepository.save(user)
    }

    private fun generateTokens(user: User, rememberMe: Boolean): JwtTokenResponse {
        // Generate JWT tokens using the provider
        val accessToken = jwtTokenProvider.generateTokenWithClaims(
            user.email,
            mapOf("userId" to user.id.toString(), "role" to "USER")
        )
        
        val refreshToken = jwtTokenProvider.generateRefreshToken(user.email)
        
        return JwtTokenResponse(
            accessToken = accessToken,
            refreshToken = refreshToken,
            tokenType = "Bearer",
            expiresIn = jwtTokenProvider.getRemainingValidityTime(accessToken)
        )
    }

    private fun logSuccessfulLogin(user: User) {
        auditService?.logEvent(
            userId = user.id,
            action = "LOGIN_SUCCESSFUL",
            entityType = "USER",
            entityId = user.id.toString(),
            details = mapOf(
                "loginTime" to LocalDateTime.now().toString(),
                "loginMethod" to "EMAIL_PASSWORD"
            )
        )
    }

    @Transactional
    fun unlockAccount(userId: String, adminUserId: String? = null): Boolean {
        log.info("Unlocking account for user: {}", userId)

        val user = userRepository.findById(UUID.fromString(userId))
            .orElseThrow { BusinessException("User not found") }

        user.accountLockedUntil = null
        user.failedLoginAttempts = 0
        userRepository.save(user)

        auditService?.logEvent(
            userId = user.id,
            action = "ACCOUNT_UNLOCKED",
            entityType = "USER",
            entityId = userId,
            details = mapOf(
                "unlockedBy" to adminUserId ?: "SYSTEM",
                "unlockTime" to LocalDateTime.now().toString()
            )
        )

        log.info("Account unlocked for user: {}", userId)
        return true
    }

    @Transactional
    fun resetFailedAttempts(userId: String): Boolean {
        val user = userRepository.findById(UUID.fromString(userId))
            .orElseThrow { BusinessException("User not found") }

        user.failedLoginAttempts = 0
        user.accountLockedUntil = null
        userRepository.save(user)

        return true
    }

    fun getLoginStatistics(timeRange: String = "day"): Map<String, Any> {
        val startDate = when (timeRange.lowercase()) {
            "hour" -> LocalDateTime.now().minusHours(1)
            "day" -> LocalDateTime.now().minusDays(1)
            "week" -> LocalDateTime.now().minusWeeks(1)
            "month" -> LocalDateTime.now().minusMonths(1)
            else -> LocalDateTime.now().minusDays(1)
        }

        val stats = loginAttemptService?.getLoginStatistics(startDate) ?: emptyMap()

        return mapOf(
            "totalLogins" to stats["successful"] ?: 0,
            "failedLogins" to stats["failed"] ?: 0,
            "uniqueUsers" to stats["uniqueUsers"] ?: 0,
            "timeRange" to timeRange,
            "startDate" to startDate,
            "endDate" to LocalDateTime.now()
        )
    }

    @Transactional
    fun cleanupOldLoginAttempts(daysToKeep: Int = 30): Int {
        val cutoffDate = LocalDateTime.now().minusDays(daysToKeep.toLong())
        return loginAttemptService?.cleanupOldLoginAttempts(cutoffDate) ?: 0
    }
}