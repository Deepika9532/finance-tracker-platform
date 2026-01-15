package com.example.services.user

import com.example.models.User
import com.example.repositories.UserRepository
import com.example.repositories.PredictionRepository
import com.example.repositories.CategoryRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

@Service
class GetProfileService(
    private val userRepository: UserRepository,
    private val predictionRepository: PredictionRepository,
    private val categoryRepository: CategoryRepository
) {
    
    @Transactional(readOnly = true)
    fun getProfile(userId: Long): User {
        return userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }
    }
    
    @Transactional(readOnly = true)
    fun getProfileByUsername(username: String): User {
        return userRepository.findByUsername(username)
            ?: throw IllegalArgumentException("User not found with username: $username")
    }
    
    @Transactional(readOnly = true)
    fun getProfileByEmail(email: String): User {
        return userRepository.findByEmail(email)
            ?: throw IllegalArgumentException("User not found with email: $email")
    }
    
    @Transactional(readOnly = true)
    fun getFullProfile(userId: Long): FullProfile {
        val user = getProfile(userId)
        val stats = getUserStats(userId)
        val preferences = getUserPreferences(userId)
        val settings = getUserSettings(userId)
        
        return FullProfile(
            user = user,
            stats = stats,
            preferences = preferences,
            settings = settings
        )
    }
    
    @Transactional(readOnly = true)
    fun getUserStats(userId: Long): UserStats {
        val user = getProfile(userId)
        
        // Prediction stats
        val totalPredictions = predictionRepository.countByUserId(userId)
        val activePredictions = predictionRepository.countByUserIdAndStatus(userId, "ACTIVE")
        val completedPredictions = predictionRepository.countByUserIdAndStatus(userId, "COMPLETED")
        val accuratePredictions = predictionRepository.countByUserIdAndWasAccurate(userId, true)
        
        val accuracyRate = if (completedPredictions > 0) {
            (accuratePredictions.toDouble() / completedPredictions.toDouble()) * 100
        } else {
            0.0
        }
        
        // Category stats
        val totalCategories = categoryRepository.countByUserId(userId)
        val activeCategories = categoryRepository.countByUserIdAndIsActive(userId, true)
        
        // Activity stats
        val daysSinceJoined = ChronoUnit.DAYS.between(user.createdAt, LocalDateTime.now())
        val lastActiveDate = user.lastLoginAt ?: user.createdAt
        val daysSinceActive = ChronoUnit.DAYS.between(lastActiveDate, LocalDateTime.now())
        
        return UserStats(
            totalPredictions = totalPredictions,
            activePredictions = activePredictions,
            completedPredictions = completedPredictions,
            accuratePredictions = accuratePredictions,
            accuracyRate = accuracyRate,
            totalCategories = totalCategories,
            activeCategories = activeCategories,
            daysSinceJoined = daysSinceJoined.toInt(),
            daysSinceActive = daysSinceActive.toInt(),
            memberSince = user.createdAt,
            lastActive = lastActiveDate
        )
    }
    
    @Transactional(readOnly = true)
    fun getUserPreferences(userId: Long): UserPreferences {
        val user = getProfile(userId)
        
        return UserPreferences(
            timezone = user.timezone,
            language = user.language,
            dateFormat = user.dateFormat,
            timeFormat = user.timeFormat,
            customPreferences = user.preferences
        )
    }
    
    @Transactional(readOnly = true)
    fun getUserSettings(userId: Long): UserSettings {
        val user = getProfile(userId)
        
        return UserSettings(
            notificationSettings = NotificationSettings(
                emailNotifications = user.emailNotifications,
                pushNotifications = user.pushNotifications,
                predictionReminders = user.predictionReminders,
                weeklyDigest = user.weeklyDigest,
                marketingEmails = user.marketingEmails
            ),
            privacySettings = PrivacySettings(
                profileVisibility = user.profileVisibility,
                showEmail = user.showEmail,
                showPredictions = user.showPredictions,
                allowFollowers = user.allowFollowers
            ),
            securitySettings = SecuritySettings(
                emailVerified = user.emailVerified,
                twoFactorEnabled = user.twoFactorEnabled,
                lastPasswordChange = user.passwordChangedAt,
                forcePasswordChange = user.forcePasswordChange
            )
        )
    }
    
    @Transactional(readOnly = true)
    fun getPublicProfile(userId: Long, viewerId: Long?): PublicProfile {
        val user = getProfile(userId)
        
        // Check privacy settings
        if (user.profileVisibility == "PRIVATE" && viewerId != userId) {
            throw IllegalAccessException("This profile is private")
        }
        
        if (user.profileVisibility == "FRIENDS" && viewerId != userId) {
            // TODO: Check if viewer is a friend
            // For now, throw exception
            throw IllegalAccessException("This profile is only visible to friends")
        }
        
        val stats = if (user.showPredictions) {
            getUserStats(userId)
        } else {
            null
        }
        
        return PublicProfile(
            userId = user.id!!,
            username = user.username,
            firstName = user.firstName,
            lastName = user.lastName,
            profilePictureUrl = user.profilePictureUrl,
            bio = user.bio,
            location = user.location,
            website = user.website,
            email = if (user.showEmail) user.email else null,
            memberSince = user.createdAt,
            stats = stats
        )
    }
    
    @Transactional(readOnly = true)
    fun searchUsers(query: String, limit: Int = 20, offset: Int = 0): List<UserSearchResult> {
        if (query.isBlank() || query.length < 2) {
            return emptyList()
        }
        
        val users = userRepository.searchByUsernameOrName(query, limit, offset)
        
        return users.map { user ->
            UserSearchResult(
                userId = user.id!!,
                username = user.username,
                firstName = user.firstName,
                lastName = user.lastName,
                profilePictureUrl = user.profilePictureUrl,
                bio = user.bio
            )
        }
    }
    
    @Transactional(readOnly = true)
    fun checkUsernameAvailability(username: String): Boolean {
        return !userRepository.existsByUsername(username)
    }
    
    @Transactional(readOnly = true)
    fun checkEmailAvailability(email: String): Boolean {
        return !userRepository.existsByEmail(email)
    }
    
    @Transactional(readOnly = true)
    fun getAccountStatus(userId: Long): AccountStatus {
        val user = getProfile(userId)
        
        return AccountStatus(
            isActive = user.isActive,
            emailVerified = user.emailVerified,
            twoFactorEnabled = user.twoFactorEnabled,
            forcePasswordChange = user.forcePasswordChange,
            deactivatedAt = user.deactivatedAt,
            deactivationReason = user.deactivationReason,
            accountAge = ChronoUnit.DAYS.between(user.createdAt, LocalDateTime.now()).toInt(),
            lastPasswordChange = user.passwordChangedAt
        )
    }
    
    @Transactional(readOnly = true)
    fun getActivitySummary(userId: Long): ActivitySummary {
        val user = getProfile(userId)
        
        // Get recent activity
        val recentPredictions = predictionRepository.findByUserIdAndCreatedAfter(
            userId,
            LocalDateTime.now().minusDays(7)
        ).size
        
        val recentCompletions = predictionRepository.findByUserIdAndCompletedAfter(
            userId,
            LocalDateTime.now().minusDays(7)
        ).size
        
        return ActivitySummary(
            lastLoginAt = user.lastLoginAt,
            predictionsThisWeek = recentPredictions,
            completionsThisWeek = recentCompletions,
            totalLoginDays = calculateTotalLoginDays(userId),
            currentStreak = calculateCurrentStreak(userId),
            longestStreak = calculateLongestStreak(userId)
        )
    }
    
    private fun calculateTotalLoginDays(userId: Long): Int {
        // TODO: Implement login tracking
        // For now, return 0
        return 0
    }
    
    private fun calculateCurrentStreak(userId: Long): Int {
        // TODO: Implement streak tracking
        // For now, return 0
        return 0
    }
    
    private fun calculateLongestStreak(userId: Long): Int {
        // TODO: Implement streak tracking
        // For now, return 0
        return 0
    }
}

data class FullProfile(
    val user: User,
    val stats: UserStats,
    val preferences: UserPreferences,
    val settings: UserSettings
)

data class UserStats(
    val totalPredictions: Int,
    val activePredictions: Int,
    val completedPredictions: Int,
    val accuratePredictions: Int,
    val accuracyRate: Double,
    val totalCategories: Int,
    val activeCategories: Int,
    val daysSinceJoined: Int,
    val daysSinceActive: Int,
    val memberSince: LocalDateTime,
    val lastActive: LocalDateTime
)

data class UserPreferences(
    val timezone: String?,
    val language: String?,
    val dateFormat: String?,
    val timeFormat: String?,
    val customPreferences: Map<String, Any>
)

data class UserSettings(
    val notificationSettings: NotificationSettings,
    val privacySettings: PrivacySettings,
    val securitySettings: SecuritySettings
)

data class SecuritySettings(
    val emailVerified: Boolean,
    val twoFactorEnabled: Boolean,
    val lastPasswordChange: LocalDateTime?,
    val forcePasswordChange: Boolean
)

data class PublicProfile(
    val userId: Long,
    val username: String,
    val firstName: String,
    val lastName: String?,
    val profilePictureUrl: String?,
    val bio: String?,
    val location: String?,
    val website: String?,
    val email: String?,
    val memberSince: LocalDateTime,
    val stats: UserStats?
)

data class UserSearchResult(
    val userId: Long,
    val username: String,
    val firstName: String,
    val lastName: String?,
    val profilePictureUrl: String?,
    val bio: String?
)

data class AccountStatus(
    val isActive: Boolean,
    val emailVerified: Boolean,
    val twoFactorEnabled: Boolean,
    val forcePasswordChange: Boolean,
    val deactivatedAt: LocalDateTime?,
    val deactivationReason: String?,
    val accountAge: Int,
    val lastPasswordChange: LocalDateTime?
)

data class ActivitySummary(
    val lastLoginAt: LocalDateTime?,
    val predictionsThisWeek: Int,
    val completionsThisWeek: Int,
    val totalLoginDays: Int,
    val currentStreak: Int,
    val longestStreak: Int
)