package com.finance.tracker.application.service.auth

import com.finance.tracker.api.dto.request.auth.ResetPasswordRequest
import com.finance.tracker.domain.repositories.UserRepository
import com.finance.tracker.domain.valueobjects.Password
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class ResetPasswordService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder
) {
    
    @Transactional
    fun execute(request: ResetPasswordRequest): String {
        // Find user by email
        val user = userRepository.findByEmail(request.email)
            ?: throw IllegalArgumentException("Invalid reset request")
        
        // Verify reset token
        if (user.passwordResetToken != request.resetToken) {
            throw IllegalArgumentException("Invalid reset token")
        }
        
        // Check if token has expired
        if (user.passwordResetTokenExpiry == null || 
            LocalDateTime.now().isAfter(user.passwordResetTokenExpiry)) {
            throw IllegalArgumentException("Reset token has expired")
        }
        
        // Validate new password (basic validation - should also use @ValidPassword)
        if (request.newPassword.length < 8) {
            throw IllegalArgumentException("Password must be at least 8 characters long")
        }
        
        // Update password and clear reset token
        user.password = Password(passwordEncoder.encode(request.newPassword))
        user.passwordResetToken = null
        user.passwordResetTokenExpiry = null
        user.updatedAt = LocalDateTime.now()
        
        userRepository.save(user)
        
        return "Password has been reset successfully"
    }
    
    @Transactional
    fun executeWithToken(token: String, newPassword: String): String {
        // Find user by reset token
        val user = userRepository.findByPasswordResetToken(token)
            ?: throw IllegalArgumentException("Invalid reset token")
        
        // Check if token has expired
        if (user.passwordResetTokenExpiry == null || 
            LocalDateTime.now().isAfter(user.passwordResetTokenExpiry)) {
            throw IllegalArgumentException("Reset token has expired")
        }
        
        // Validate new password
        if (newPassword.length < 8) {
            throw IllegalArgumentException("Password must be at least 8 characters long")
        }
        
        // Update password and clear reset token
        user.password = Password(passwordEncoder.encode(newPassword))
        user.passwordResetToken = null
        user.passwordResetTokenExpiry = null
        user.updatedAt = LocalDateTime.now()
        
        userRepository.save(user)
        
        return "Password has been reset successfully"
    }
    
    @Transactional
    fun executeByEmail(email: String, newPassword: String): String {
        // Alternative method to reset without token (admin function)
        val user = userRepository.findByEmail(email)
            ?: throw IllegalArgumentException("User not found")
        
        // Validate new password
        if (newPassword.length < 8) {
            throw IllegalArgumentException("Password must be at least 8 characters long")
        }
        
        // Update password and clear any existing reset token
        user.password = Password(passwordEncoder.encode(newPassword))
        user.passwordResetToken = null
        user.passwordResetTokenExpiry = null
        user.updatedAt = LocalDateTime.now()
        
        userRepository.save(user)
        
        return "Password has been reset successfully"
    }
}