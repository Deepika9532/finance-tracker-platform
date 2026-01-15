package com.example.port.`in`.auth

import com.example.domain.User
import com.example.repositories.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

interface RegisterUseCase {
    fun register(command: RegisterCommand): RegisterResult
}

@Component
class RegisterUseCaseImpl(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder
) : RegisterUseCase {
    
    @Transactional
    override fun register(command: RegisterCommand): RegisterResult {
        // Validate input
        validateRegisterCommand(command)
        
        // Check if email already exists
        if (userRepository.existsByEmail(command.email)) {
            return RegisterResult.Failure("Email is already registered")
        }
        
        // Check if username already exists
        if (userRepository.existsByUsername(command.username)) {
            return RegisterResult.Failure("Username is already taken")
        }
        
        // Create user
        val user = User(
            email = command.email,
            username = command.username,
            firstName = command.firstName,
            lastName = command.lastName,
            passwordHash = passwordEncoder.encode(command.password),
            emailVerified = false,
            isActive = true,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now(),
            preferences = emptyMap(),
            emailNotifications = true,
            pushNotifications = true,
            predictionReminders = true,
            weeklyDigest = true,
            marketingEmails = false,
            profileVisibility = "PUBLIC",
            showEmail = false,
            showPredictions = true,
            allowFollowers = true,
            twoFactorEnabled = false,
            forcePasswordChange = false
        )
        
        val savedUser = userRepository.save(user)
        
        // Generate email verification code (optional)
        // emailVerificationService.sendVerificationEmail(savedUser)
        
        return RegisterResult.Success(
            userId = savedUser.id!!,
            email = savedUser.email,
            username = savedUser.username
        )
    }
    
    private fun validateRegisterCommand(command: RegisterCommand) {
        require(command.email.isNotBlank()) { "Email is required" }
        require(command.email.matches(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))) {
            "Invalid email format"
        }
        
        require(command.username.isNotBlank()) { "Username is required" }
        require(command.username.length >= 3) { "Username must be at least 3 characters" }
        require(command.username.length <= 50) { "Username cannot exceed 50 characters" }
        require(command.username.matches(Regex("^[a-zA-Z0-9_-]+$"))) {
            "Username can only contain letters, numbers, underscores, and hyphens"
        }
        
        require(command.firstName.isNotBlank()) { "First name is required" }
        require(command.firstName.length <= 100) { "First name cannot exceed 100 characters" }
        
        require(command.password.isNotBlank()) { "Password is required" }
        require(command.password.length >= 8) { "Password must be at least 8 characters" }
        require(command.password.any { it.isUpperCase() }) {
            "Password must contain at least one uppercase letter"
        }
        require(command.password.any { it.isLowerCase() }) {
            "Password must contain at least one lowercase letter"
        }
        require(command.password.any { it.isDigit() }) {
            "Password must contain at least one number"
        }
        require(command.password.any { !it.isLetterOrDigit() }) {
            "Password must contain at least one special character"
        }
    }
}

data class RegisterCommand(
    val email: String,
    val username: String,
    val firstName: String,
    val lastName: String?,
    val password: String
)

sealed class RegisterResult {
    data class Success(
        val userId: Long,
        val email: String,
        val username: String
    ) : RegisterResult()
    
    data class Failure(val message: String) : RegisterResult()
}