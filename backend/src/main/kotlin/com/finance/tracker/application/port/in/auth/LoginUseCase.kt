package com.example.port.`in`.auth

import com.example.domain.User
import com.example.repositories.UserRepository
import com.example.security.JwtTokenProvider
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

interface LoginUseCase {
    fun login(command: LoginCommand): LoginResult
}

@Component
class LoginUseCaseImpl(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtTokenProvider: JwtTokenProvider
) : LoginUseCase {
    
    @Transactional
    override fun login(command: LoginCommand): LoginResult {
        // Validate input
        validateLoginCommand(command)
        
        // Find user by email or username
        val user = findUserByEmailOrUsername(command.emailOrUsername)
            ?: return LoginResult.Failure("Invalid credentials")
        
        // Check if account is active
        if (!user.isActive) {
            return LoginResult.Failure("Account is deactivated")
        }
        
        // Verify password
        if (!passwordEncoder.matches(command.password, user.passwordHash)) {
            return LoginResult.Failure("Invalid credentials")
        }
        
        // Check if password change is forced
        if (user.forcePasswordChange) {
            return LoginResult.PasswordChangeRequired(
                userId = user.id!!,
                message = "You must change your password before continuing"
            )
        }
        
        // Check if 2FA is enabled
        if (user.twoFactorEnabled) {
            // Generate and send 2FA code
            // For now, return requiring 2FA
            return LoginResult.TwoFactorRequired(
                userId = user.id!!,
                message = "Two-factor authentication required"
            )
        }
        
        // Update last login time
        user.lastLoginAt = LocalDateTime.now()
        userRepository.save(user)
        
        // Generate JWT token
        val token = jwtTokenProvider.generateToken(user.id!!, user.email, user.username)
        val refreshToken = jwtTokenProvider.generateRefreshToken(user.id!!)
        
        return LoginResult.Success(
            userId = user.id!!,
            email = user.email,
            username = user.username,
            token = token,
            refreshToken = refreshToken,
            expiresIn = jwtTokenProvider.getExpirationTime()
        )
    }
    
    private fun validateLoginCommand(command: LoginCommand) {
        require(command.emailOrUsername.isNotBlank()) { "Email or username is required" }
        require(command.password.isNotBlank()) { "Password is required" }
    }
    
    private fun findUserByEmailOrUsername(emailOrUsername: String): User? {
        return if (emailOrUsername.contains("@")) {
            userRepository.findByEmail(emailOrUsername)
        } else {
            userRepository.findByUsername(emailOrUsername)
        }
    }
}

data class LoginCommand(
    val emailOrUsername: String,
    val password: String,
    val rememberMe: Boolean = false
)

sealed class LoginResult {
    data class Success(
        val userId: Long,
        val email: String,
        val username: String,
        val token: String,
        val refreshToken: String,
        val expiresIn: Long
    ) : LoginResult()
    
    data class Failure(val message: String) : LoginResult()
    
    data class TwoFactorRequired(
        val userId: Long,
        val message: String
    ) : LoginResult()
    
    data class PasswordChangeRequired(
        val userId: Long,
        val message: String
    ) : LoginResult()
}