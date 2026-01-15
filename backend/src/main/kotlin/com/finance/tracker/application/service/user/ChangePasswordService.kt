package com.example.services.user

import com.example.models.User
import com.example.repositories.UserRepository
import com.example.services.email.EmailService
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.*

@Service
class ChangePasswordService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val emailService: EmailService
) {
    
    @Transactional
    fun changePassword(userId: Long, request: ChangePasswordRequest): User {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }
        
        // Verify current password
        if (!passwordEncoder.matches(request.currentPassword, user.passwordHash)) {
            throw IllegalArgumentException("Current password is incorrect")
        }
        
        // Validate new password
        validatePassword(request.newPassword)
        
        // Check if new password is different from current
        if (passwordEncoder.matches(request.newPassword, user.passwordHash)) {
            throw IllegalArgumentException("New password must be different from current password")
        }
        
        // Check password history (optional - prevent reusing recent passwords)
        if (isPasswordInHistory(user, request.newPassword)) {
            throw IllegalArgumentException("Cannot reuse a recently used password")
        }
        
        // Hash and save new password
        val newPasswordHash = passwordEncoder.encode(request.newPassword)
        user.passwordHash = newPasswordHash
        user.passwordChangedAt = LocalDateTime.now()
        user.updatedAt = LocalDateTime.now()
        
        // Add old password to history
        addPasswordToHistory(user)
        
        val updatedUser = userRepository.save(user)
        
        // Send confirmation email
        emailService.sendPasswordChangedEmail(user.email, user.firstName)
        
        return updatedUser
    }
    
    @Transactional
    fun requestPasswordReset(email: String): String {
        val user = userRepository.findByEmail(email)
            ?: throw IllegalArgumentException("No user found with email: $email")
        
        if (!user.isActive) {
            throw IllegalStateException("Account is deactivated")
        }
        
        // Generate reset token
        val resetToken = UUID.randomUUID().toString()
        val resetTokenHash = passwordEncoder.encode(resetToken)
        
        user.passwordResetToken = resetTokenHash
        user.passwordResetExpiry = LocalDateTime.now().plusHours(1)
        user.updatedAt = LocalDateTime.now()
        
        userRepository.save(user)
        
        // Send reset email
        emailService.sendPasswordResetEmail(
            email = user.email,
            name = user.firstName,
            resetToken = resetToken
        )
        
        return resetToken
    }
    
    @Transactional
    fun resetPassword(token: String, newPassword: String): User {
        // Find user by token
        val user = userRepository.findByPasswordResetTokenNotNull()
            .firstOrNull { user ->
                passwordEncoder.matches(token, user.passwordResetToken)
            } ?: throw IllegalArgumentException("Invalid or expired reset token")
        
        // Check if token is expired
        if (user.passwordResetExpiry?.isBefore(LocalDateTime.now()) == true) {
            throw IllegalArgumentException("Reset token has expired")
        }
        
        // Validate new password
        validatePassword(newPassword)
        
        // Check if new password is different from current
        if (passwordEncoder.matches(newPassword, user.passwordHash)) {
            throw IllegalArgumentException("New password must be different from current password")
        }
        
        // Check password history
        if (isPasswordInHistory(user, newPassword)) {
            throw IllegalArgumentException("Cannot reuse a recently used password")
        }
        
        // Hash and save new password
        val newPasswordHash = passwordEncoder.encode(newPassword)
        user.passwordHash = newPasswordHash
        user.passwordChangedAt = LocalDateTime.now()
        user.passwordResetToken = null
        user.passwordResetExpiry = null
        user.updatedAt = LocalDateTime.now()
        
        // Add old password to history
        addPasswordToHistory(user)
        
        val updatedUser = userRepository.save(user)
        
        // Send confirmation email
        emailService.sendPasswordResetConfirmationEmail(user.email, user.firstName)
        
        return updatedUser
    }
    
    @Transactional
    fun verifyResetToken(token: String): Boolean {
        val user = userRepository.findByPasswordResetTokenNotNull()
            .firstOrNull { user ->
                passwordEncoder.matches(token, user.passwordResetToken)
            } ?: return false
        
        return user.passwordResetExpiry?.isAfter(LocalDateTime.now()) == true
    }
    
    @Transactional
    fun forcePasswordChange(userId: Long, adminUserId: Long, newPassword: String): User {
        // Verify admin permissions (implement your own authorization logic)
        // For now, just proceed with the change
        
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }
        
        // Validate new password
        validatePassword(newPassword)
        
        // Hash and save new password
        val newPasswordHash = passwordEncoder.encode(newPassword)
        user.passwordHash = newPasswordHash
        user.passwordChangedAt = LocalDateTime.now()
        user.forcePasswordChange = true // Flag to force user to change password on next login
        user.updatedAt = LocalDateTime.now()
        
        val updatedUser = userRepository.save(user)
        
        // Send notification email
        emailService.sendPasswordChangedByAdminEmail(user.email, user.firstName)
        
        return updatedUser
    }
    
    @Transactional
    fun clearForcePasswordChangeFlag(userId: Long): User {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }
        
        user.forcePasswordChange = false
        user.updatedAt = LocalDateTime.now()
        
        return userRepository.save(user)
    }
    
    @Transactional
    fun checkPasswordStrength(password: String): PasswordStrength {
        var score = 0
        val feedback = mutableListOf<String>()
        
        // Length check
        when {
            password.length < 8 -> {
                feedback.add("Password should be at least 8 characters long")
            }
            password.length >= 12 -> {
                score += 2
            }
            password.length >= 8 -> {
                score += 1
            }
        }
        
        // Uppercase check
        if (password.any { it.isUpperCase() }) {
            score += 1
        } else {
            feedback.add("Add uppercase letters")
        }
        
        // Lowercase check
        if (password.any { it.isLowerCase() }) {
            score += 1
        } else {
            feedback.add("Add lowercase letters")
        }
        
        // Digit check
        if (password.any { it.isDigit() }) {
            score += 1
        } else {
            feedback.add("Add numbers")
        }
        
        // Special character check
        if (password.any { !it.isLetterOrDigit() }) {
            score += 1
        } else {
            feedback.add("Add special characters")
        }
        
        // Common password check
        if (isCommonPassword(password)) {
            score = 0
            feedback.add("This is a commonly used password")
        }
        
        val strength = when (score) {
            0, 1, 2 -> "WEAK"
            3, 4 -> "MODERATE"
            5, 6 -> "STRONG"
            else -> "VERY_STRONG"
        }
        
        return PasswordStrength(
            strength = strength,
            score = score,
            feedback = feedback
        )
    }
    
    private fun validatePassword(password: String) {
        require(password.length >= 8) {
            "Password must be at least 8 characters long"
        }
        
        require(password.length <= 128) {
            "Password cannot exceed 128 characters"
        }
        
        require(password.any { it.isUpperCase() }) {
            "Password must contain at least one uppercase letter"
        }
        
        require(password.any { it.isLowerCase() }) {
            "Password must contain at least one lowercase letter"
        }
        
        require(password.any { it.isDigit() }) {
            "Password must contain at least one number"
        }
        
        require(password.any { !it.isLetterOrDigit() }) {
            "Password must contain at least one special character"
        }
        
        if (isCommonPassword(password)) {
            throw IllegalArgumentException("This password is too common. Please choose a more unique password")
        }
    }
    
    private fun isCommonPassword(password: String): Boolean {
        val commonPasswords = setOf(
            "password", "12345678", "password1", "qwerty123", "abc123456",
            "password123", "12345678910", "welcome123", "admin123", "letmein123"
        )
        
        return commonPasswords.contains(password.lowercase())
    }
    
    private fun isPasswordInHistory(user: User, newPassword: String): Boolean {
        // Check last 5 passwords in history
        val passwordHistory = user.passwordHistory ?: emptyList()
        
        return passwordHistory.take(5).any { historicalHash ->
            passwordEncoder.matches(newPassword, historicalHash)
        }
    }
    
    private fun addPasswordToHistory(user: User) {
        val currentHistory = user.passwordHistory?.toMutableList() ?: mutableListOf()
        
        // Add current password to history
        currentHistory.add(0, user.passwordHash)
        
        // Keep only last 5 passwords
        user.passwordHistory = currentHistory.take(5)
    }
}

data class ChangePasswordRequest(
    val currentPassword: String,
    val newPassword: String
)

data class PasswordStrength(
    val strength: String, // WEAK, MODERATE, STRONG, VERY_STRONG
    val score: Int,
    val feedback: List<String>
)