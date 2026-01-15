package com.example.services.user

import com.example.models.User
import com.example.repositories.UserRepository
import com.example.services.storage.StorageService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import java.time.LocalDateTime

@Service
class UpdateProfileService(
    private val userRepository: UserRepository,
    private val storageService: StorageService
) {
    
    @Transactional
    fun updateProfile(userId: Long, request: UpdateProfileRequest): User {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }
        
        // Validate request
        validateUpdateRequest(request)
        
        // Check for duplicate email if email is being changed
        request.email?.let { newEmail ->
            if (newEmail != user.email && userRepository.existsByEmail(newEmail)) {
                throw IllegalArgumentException("Email '$newEmail' is already in use")
            }
        }
        
        // Check for duplicate username if username is being changed
        request.username?.let { newUsername ->
            if (newUsername != user.username && userRepository.existsByUsername(newUsername)) {
                throw IllegalArgumentException("Username '$newUsername' is already taken")
            }
        }
        
        // Apply updates
        request.email?.let { user.email = it }
        request.username?.let { user.username = it }
        request.firstName?.let { user.firstName = it }
        request.lastName?.let { user.lastName = it }
        request.phoneNumber?.let { user.phoneNumber = it }
        request.bio?.let { user.bio = it }
        request.location?.let { user.location = it }
        request.website?.let { user.website = it }
        request.timezone?.let { user.timezone = it }
        request.language?.let { user.language = it }
        request.dateFormat?.let { user.dateFormat = it }
        request.timeFormat?.let { user.timeFormat = it }
        
        user.updatedAt = LocalDateTime.now()
        
        return userRepository.save(user)
    }
    
    @Transactional
    fun updateProfilePicture(userId: Long, file: MultipartFile): User {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }
        
        // Validate file
        validateImageFile(file)
        
        // Delete old profile picture if exists
        user.profilePictureUrl?.let { oldUrl ->
            storageService.deleteFile(oldUrl)
        }
        
        // Upload new profile picture
        val newPictureUrl = storageService.uploadFile(
            file = file,
            folder = "profile-pictures",
            userId = userId
        )
        
        user.profilePictureUrl = newPictureUrl
        user.updatedAt = LocalDateTime.now()
        
        return userRepository.save(user)
    }
    
    @Transactional
    fun removeProfilePicture(userId: Long): User {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }
        
        // Delete profile picture if exists
        user.profilePictureUrl?.let { url ->
            storageService.deleteFile(url)
        }
        
        user.profilePictureUrl = null
        user.updatedAt = LocalDateTime.now()
        
        return userRepository.save(user)
    }
    
    @Transactional
    fun updatePreferences(userId: Long, preferences: Map<String, Any>): User {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }
        
        // Merge with existing preferences
        val updatedPreferences = user.preferences.toMutableMap()
        updatedPreferences.putAll(preferences)
        
        user.preferences = updatedPreferences
        user.updatedAt = LocalDateTime.now()
        
        return userRepository.save(user)
    }
    
    @Transactional
    fun updateNotificationSettings(userId: Long, settings: NotificationSettings): User {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }
        
        user.emailNotifications = settings.emailNotifications
        user.pushNotifications = settings.pushNotifications
        user.predictionReminders = settings.predictionReminders
        user.weeklyDigest = settings.weeklyDigest
        user.marketingEmails = settings.marketingEmails
        user.updatedAt = LocalDateTime.now()
        
        return userRepository.save(user)
    }
    
    @Transactional
    fun updatePrivacySettings(userId: Long, settings: PrivacySettings): User {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }
        
        user.profileVisibility = settings.profileVisibility
        user.showEmail = settings.showEmail
        user.showPredictions = settings.showPredictions
        user.allowFollowers = settings.allowFollowers
        user.updatedAt = LocalDateTime.now()
        
        return userRepository.save(user)
    }
    
    @Transactional
    fun verifyEmail(userId: Long, verificationCode: String): User {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }
        
        if (user.emailVerified) {
            throw IllegalStateException("Email is already verified")
        }
        
        if (user.emailVerificationCode != verificationCode) {
            throw IllegalArgumentException("Invalid verification code")
        }
        
        if (user.emailVerificationExpiry?.isBefore(LocalDateTime.now()) == true) {
            throw IllegalArgumentException("Verification code has expired")
        }
        
        user.emailVerified = true
        user.emailVerificationCode = null
        user.emailVerificationExpiry = null
        user.updatedAt = LocalDateTime.now()
        
        return userRepository.save(user)
    }
    
    @Transactional
    fun requestEmailVerification(userId: Long): String {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }
        
        if (user.emailVerified) {
            throw IllegalStateException("Email is already verified")
        }
        
        // Generate verification code
        val verificationCode = generateVerificationCode()
        
        user.emailVerificationCode = verificationCode
        user.emailVerificationExpiry = LocalDateTime.now().plusHours(24)
        user.updatedAt = LocalDateTime.now()
        
        userRepository.save(user)
        
        // TODO: Send verification email
        
        return verificationCode
    }
    
    @Transactional
    fun updateLastLoginTime(userId: Long): User {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }
        
        user.lastLoginAt = LocalDateTime.now()
        
        return userRepository.save(user)
    }
    
    @Transactional
    fun deactivateAccount(userId: Long, reason: String?): User {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }
        
        user.isActive = false
        user.deactivatedAt = LocalDateTime.now()
        user.deactivationReason = reason
        user.updatedAt = LocalDateTime.now()
        
        return userRepository.save(user)
    }
    
    @Transactional
    fun reactivateAccount(userId: Long): User {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }
        
        if (user.isActive) {
            throw IllegalStateException("Account is already active")
        }
        
        user.isActive = true
        user.deactivatedAt = null
        user.deactivationReason = null
        user.updatedAt = LocalDateTime.now()
        
        return userRepository.save(user)
    }
    
    private fun validateUpdateRequest(request: UpdateProfileRequest) {
        request.email?.let { email ->
            require(email.matches(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))) {
                "Invalid email format"
            }
        }
        
        request.username?.let { username ->
            require(username.length >= 3) { "Username must be at least 3 characters" }
            require(username.length <= 50) { "Username cannot exceed 50 characters" }
            require(username.matches(Regex("^[a-zA-Z0-9_-]+$"))) {
                "Username can only contain letters, numbers, underscores, and hyphens"
            }
        }
        
        request.firstName?.let { firstName ->
            require(firstName.length <= 100) { "First name cannot exceed 100 characters" }
        }
        
        request.lastName?.let { lastName ->
            require(lastName.length <= 100) { "Last name cannot exceed 100 characters" }
        }
        
        request.bio?.let { bio ->
            require(bio.length <= 500) { "Bio cannot exceed 500 characters" }
        }
        
        request.phoneNumber?.let { phone ->
            require(phone.matches(Regex("^\\+?[1-9]\\d{1,14}$"))) {
                "Invalid phone number format"
            }
        }
        
        request.website?.let { website ->
            require(website.matches(Regex("^https?://[^\\s/$.?#].[^\\s]*$"))) {
                "Invalid website URL format"
            }
        }
    }
    
    private fun validateImageFile(file: MultipartFile) {
        val maxSize = 5 * 1024 * 1024 // 5MB
        val allowedTypes = listOf("image/jpeg", "image/png", "image/jpg", "image/webp")
        
        require(file.size <= maxSize) {
            "File size cannot exceed 5MB"
        }
        
        require(file.contentType in allowedTypes) {
            "Only JPEG, PNG, and WebP images are allowed"
        }
    }
    
    private fun generateVerificationCode(): String {
        return (100000..999999).random().toString()
    }
}

data class UpdateProfileRequest(
    val email: String? = null,
    val username: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val phoneNumber: String? = null,
    val bio: String? = null,
    val location: String? = null,
    val website: String? = null,
    val timezone: String? = null,
    val language: String? = null,
    val dateFormat: String? = null,
    val timeFormat: String? = null
)

data class NotificationSettings(
    val emailNotifications: Boolean,
    val pushNotifications: Boolean,
    val predictionReminders: Boolean,
    val weeklyDigest: Boolean,
    val marketingEmails: Boolean
)

data class PrivacySettings(
    val profileVisibility: String, // PUBLIC, FRIENDS, PRIVATE
    val showEmail: Boolean,
    val showPredictions: Boolean,
    val allowFollowers: Boolean
)