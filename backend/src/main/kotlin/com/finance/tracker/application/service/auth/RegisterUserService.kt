// src/main/kotlin/com/finance/tracker/core/service/auth/RegisterUserService.kt
package com.finance.tracker.core.service.auth

import com.finance.tracker.api.dto.request.auth.RegisterRequest
import com.finance.tracker.api.dto.response.auth.UserResponse
import com.finance.tracker.api.dto.response.auth.JwtTokenResponse
import com.finance.tracker.api.mapper.UserMapper
import com.finance.tracker.core.exceptions.ConflictException
import com.finance.tracker.core.exceptions.ValidationException
import com.finance.tracker.domain.entities.User
import com.finance.tracker.domain.repositories.UserRepository
import com.finance.tracker.api.validation.utils.ValidationUtils
import org.slf4j.LoggerFactory
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.*

@Service
class RegisterUserService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtTokenService: JwtTokenService,
    private val emailVerificationService: EmailVerificationService? = null,
    private val userMapper: UserMapper = UserMapper(),
    private val auditService: AuditService? = null
) {

    private val log = LoggerFactory.getLogger(RegisterUserService::class.java)

    @Transactional
    fun register(request: RegisterRequest): UserResponse {
        log.info("Starting user registration for email: {}", request.email)

        // Validate request
        validateRegistrationRequest(request)

        // Check if user already exists
        checkExistingUser(request.email, request.username)

        // Create user entity
        val user = createUserEntity(request)

        // Save user
        val savedUser = saveUser(user)

        // Generate tokens
        val tokens = generateTokens(savedUser)

        // Send verification email
        sendVerificationEmail(savedUser)

        // Log audit event
        logAuditEvent(savedUser)

        log.info("User registered successfully: {}", savedUser.id)

        return UserResponse(
            id = savedUser.id!!,
            username = savedUser.username,
            email = savedUser.email,
            firstName = savedUser.firstName ?: "",
            lastName = savedUser.lastName ?: "",
            currency = savedUser.currency,
            monthlyIncome = savedUser.monthlyIncome,
            isActive = savedUser.isActive ?: true,
            isEmailVerified = savedUser.isEmailVerified ?: false,
            createdAt = savedUser.createdAt,
            updatedAt = savedUser.updatedAt,
            lastLoginAt = savedUser.lastLoginAt
        )
    }

    @Transactional
    fun registerWithAdditionalData(
        request: RegisterRequest,
        additionalData: Map<String, Any> = emptyMap()
    ): Pair<UserResponse, JwtTokenResponse> {
        log.info("Starting user registration with additional data for email: {}", request.email)

        // Validate request
        validateRegistrationRequest(request)

        // Check if user already exists
        checkExistingUser(request.email, request.username)

        // Create user entity with additional data
        val user = createUserEntity(request).apply {
            // Add additional data if provided
            additionalData["phoneNumber"]?.let { phoneNumber = it.toString() }
            additionalData["timezone"]?.let { timezone = it.toString() }
            additionalData["profilePicture"]?.let { profilePicture = it.toString() }
            additionalData["bio"]?.let { bio = it.toString() }
        }

        // Save user
        val savedUser = saveUser(user)

        // Generate tokens
        val tokens = generateTokens(savedUser)

        // Send verification email
        sendVerificationEmail(savedUser)

        // Log audit event
        logAuditEvent(savedUser, additionalData)

        log.info("User registered successfully with additional data: {}", savedUser.id)

        return Pair(
            userMapper.toResponse(savedUser),
            tokens
        )
    }

    @Transactional
    fun registerAdmin(request: RegisterRequest): UserResponse {
        log.info("Starting admin registration for email: {}", request.email)

        // Validate request with stricter rules for admin
        validateAdminRegistrationRequest(request)

        // Check if admin already exists
        checkExistingAdmin(request.email)

        // Create admin user
        val user = createUserEntity(request).apply {
            role = "ADMIN"
            isEmailVerified = true
            isActive = true
        }

        // Save admin
        val savedUser = saveUser(user)

        // Generate tokens
        generateTokens(savedUser)

        // Log admin creation
        log.info("Admin user registered: {}", savedUser.id)

        return userMapper.toResponse(savedUser)
    }

    @Transactional
    fun verifyRegistrationToken(token: String): Boolean {
        log.info("Verifying registration token")

        return try {
            val email = jwtTokenService.extractEmailFromToken(token)
            val user = userRepository.findByEmail(email)
                ?: throw ValidationException("User not found")

            if (user.isEmailVerified == true) {
                throw ValidationException("Email already verified")
            }

            user.isEmailVerified = true
            user.updatedAt = LocalDateTime.now()
            userRepository.save(user)

            auditService?.logEvent(
                userId = user.id,
                action = "EMAIL_VERIFIED",
                entityType = "USER",
                entityId = user.id.toString(),
                details = mapOf("verificationMethod" to "TOKEN")
            )

            log.info("Email verified successfully for user: {}", user.id)
            true
        } catch (e: Exception) {
            log.error("Failed to verify registration token: {}", e.message)
            false
        }
    }

    @Transactional
    fun resendVerificationEmail(email: String): Boolean {
        log.info("Resending verification email to: {}", email)

        val user = userRepository.findByEmail(email)
            ?: throw ValidationException("User not found")

        if (user.isEmailVerified == true) {
            throw ValidationException("Email already verified")
        }

        return sendVerificationEmail(user)
    }

    @Transactional
    fun checkUsernameAvailability(username: String): Map<String, Any> {
        val exists = userRepository.existsByUsername(username)
        val suggestions = if (exists) {
            generateUsernameSuggestions(username)
        } else {
            emptyList()
        }

        return mapOf(
            "available" to !exists,
            "suggestions" to suggestions,
            "username" to username
        )
    }

    @Transactional
    fun checkEmailAvailability(email: String): Map<String, Any> {
        val exists = userRepository.existsByEmail(email)
        return mapOf(
            "available" to !exists,
            "email" to email
        )
    }

    private fun validateRegistrationRequest(request: RegisterRequest) {
        log.debug("Validating registration request")

        val errors = mutableListOf<String>()

        // Email validation
        if (!ValidationUtils.isValidEmail(request.email)) {
            errors.add("Invalid email format")
        }

        // Username validation
        if (!ValidationUtils.isLengthInRange(request.username, 3, 50)) {
            errors.add("Username must be between 3 and 50 characters")
        }

        if (!ValidationUtils.isAlphaNumeric(request.username)) {
            errors.add("Username can only contain letters and numbers")
        }

        // Password validation
        val passwordErrors = ValidationUtils.validatePasswordStrength(request.password)
        if (passwordErrors.isNotEmpty()) {
            errors.addAll(passwordErrors)
        }

        // Name validation
        if (request.firstName.isBlank()) {
            errors.add("First name is required")
        }

        if (request.lastName.isBlank()) {
            errors.add("Last name is required")
        }

        // Currency validation
        if (!ValidationUtils.isValidCurrency(request.currency)) {
            errors.add("Invalid currency code")
        }

        // Monthly income validation
        if (request.monthlyIncome != null && request.monthlyIncome < 0) {
            errors.add("Monthly income cannot be negative")
        }

        if (errors.isNotEmpty()) {
            throw ValidationException(
                message = "Registration validation failed",
                details = errors.associateWith { listOf(it) }
            )
        }
    }

    private fun validateAdminRegistrationRequest(request: RegisterRequest) {
        validateRegistrationRequest(request)

        // Additional admin-specific validations
        val errors = mutableListOf<String>()

        // Stronger password requirements for admin
        if (ValidationUtils.calculatePasswordStrengthScore(request.password) < 80) {
            errors.add("Admin password must be stronger")
        }

        // Email domain restrictions (example)
        val allowedDomains = listOf("@company.com", "@admin.com")
        if (!allowedDomains.any { request.email.endsWith(it) }) {
            errors.add("Admin email must be from approved domain")
        }

        if (errors.isNotEmpty()) {
            throw ValidationException(
                message = "Admin registration validation failed",
                details = errors.associateWith { listOf(it) }
            )
        }
    }

    private fun checkExistingUser(email: String, username: String) {
        if (userRepository.existsByEmail(email)) {
            throw ConflictException(
                message = "Email already registered",
                details = mapOf("email" to email)
            )
        }

        if (userRepository.existsByUsername(username)) {
            throw ConflictException(
                message = "Username already taken",
                details = mapOf("username" to username)
            )
        }
    }

    private fun checkExistingAdmin(email: String) {
        val user = userRepository.findByEmail(email)
        if (user != null && user.role == "ADMIN") {
            throw ConflictException("Admin with this email already exists")
        }
    }

    private fun createUserEntity(request: RegisterRequest): User {
        return User(
            username = request.username.lowercase(),
            email = request.email.lowercase(),
            passwordHash = passwordEncoder.encode(request.password),
            firstName = request.firstName.trim(),
            lastName = request.lastName.trim(),
            currency = request.currency.uppercase(),
            monthlyIncome = request.monthlyIncome,
            role = "USER",
            isActive = true,
            isEmailVerified = false,
            emailVerificationToken = UUID.randomUUID().toString(),
            emailVerificationTokenExpiry = LocalDateTime.now().plusHours(24),
            lastLoginAt = null,
            failedLoginAttempts = 0,
            accountLockedUntil = null,
            preferences = createDefaultPreferences(),
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
    }

    private fun createDefaultPreferences(): Map<String, Any> {
        return mapOf(
            "theme" to "light",
            "language" to "en",
            "dateFormat" to "MM/dd/yyyy",
            "currencyFormat" to "$#,##0.00",
            "notifications" to mapOf(
                "email" to true,
                "push" to true,
                "budgetAlerts" to true,
                "savingsUpdates" to true
            ),
            "privacy" to mapOf(
                "profileVisibility" to "private",
                "transactionVisibility" to "private"
            ),
            "dashboard" to mapOf(
                "defaultView" to "overview",
                "refreshInterval" to 300
            )
        )
    }

    private fun saveUser(user: User): User {
        return try {
            userRepository.save(user)
        } catch (e: Exception) {
            log.error("Failed to save user: {}", e.message, e)
            throw RuntimeException("Failed to register user", e)
        }
    }

    private fun generateTokens(user: User): JwtTokenResponse {
        return jwtTokenService.generateTokens(user)
    }

    private fun sendVerificationEmail(user: User): Boolean {
        return try {
            emailVerificationService?.sendVerificationEmail(user)
            true
        } catch (e: Exception) {
            log.error("Failed to send verification email: {}", e.message)
            false
        }
    }

    private fun logAuditEvent(user: User, additionalData: Map<String, Any> = emptyMap()) {
        auditService?.logEvent(
            userId = user.id,
            action = "USER_REGISTERED",
            entityType = "USER",
            entityId = user.id.toString(),
            details = mapOf(
                "registrationMethod" to "EMAIL",
                "username" to user.username,
                "email" to user.email,
                "additionalData" to additionalData
            )
        )
    }

    private fun generateUsernameSuggestions(username: String): List<String> {
        val suggestions = mutableListOf<String>()
        
        // Add numbers
        for (i in 1..5) {
            suggestions.add("${username}$i")
        }
        
        // Add random characters
        val random = Random()
        for (i in 1..3) {
            suggestions.add("${username}_${(1000 + random.nextInt(9000))}")
        }
        
        return suggestions.take(5)
    }

    fun getRegistrationStatistics(timeRange: String = "month"): Map<String, Any> {
        val startDate = when (timeRange.lowercase()) {
            "day" -> LocalDateTime.now().minusDays(1)
            "week" -> LocalDateTime.now().minusWeeks(1)
            "month" -> LocalDateTime.now().minusMonths(1)
            "year" -> LocalDateTime.now().minusYears(1)
            else -> LocalDateTime.now().minusMonths(1)
        }

        val stats = userRepository.countRegistrationsByPeriod(startDate)
        
        return mapOf(
            "totalRegistrations" to stats["total"] ?: 0,
            "verifiedCount" to stats["verified"] ?: 0,
            "unverifiedCount" to stats["unverified"] ?: 0,
            "timeRange" to timeRange,
            "startDate" to startDate,
            "endDate" to LocalDateTime.now()
        )
    }

    @Transactional
    fun cleanupUnverifiedUsers(): Int {
        val cutoffDate = LocalDateTime.now().minusDays(7)
        val unverifiedUsers = userRepository.findUnverifiedUsersBefore(cutoffDate)
        
        if (unverifiedUsers.isEmpty()) {
            return 0
        }
        
        val deletedCount = userRepository.deleteAll(unverifiedUsers)
        
        log.info("Cleaned up {} unverified users", deletedCount)
        
        auditService?.logEvent(
            action = "UNVERIFIED_USERS_CLEANUP",
            entityType = "SYSTEM",
            details = mapOf(
                "deletedCount" to deletedCount,
                "cutoffDate" to cutoffDate.toString()
            )
        )
        
        return deletedCount
    }
}