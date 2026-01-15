package com.example.port.out.persistence

import com.example.domain.User
import java.time.LocalDateTime

/**
 * Output port for User persistence operations
 * This interface defines the contract for data persistence
 * Implementation will be in the infrastructure layer
 */
interface UserRepositoryPort {
    
    // Create/Update operations
    fun save(user: User): User
    fun saveAll(users: List<User>): List<User>
    fun update(user: User): User
    fun delete(userId: Long)
    fun deleteAll(userIds: List<Long>)
    
    // Find operations
    fun findById(userId: Long): User?
    fun findByEmail(email: String): User?
    fun findByUsername(username: String): User?
    fun findAll(limit: Int = 100, offset: Int = 0): List<User>
    fun findByIds(userIds: List<Long>): List<User>
    
    // Search operations
    fun searchByUsernameOrName(query: String, limit: Int = 20, offset: Int = 0): List<User>
    fun searchByEmail(query: String, limit: Int = 20, offset: Int = 0): List<User>
    
    // Filter operations
    fun findByIsActive(isActive: Boolean, limit: Int = 100, offset: Int = 0): List<User>
    fun findByEmailVerified(emailVerified: Boolean, limit: Int = 100, offset: Int = 0): List<User>
    fun findByCreatedAtBetween(startDate: LocalDateTime, endDate: LocalDateTime): List<User>
    fun findByLastLoginAtBefore(date: LocalDateTime): List<User>
    fun findByDeactivatedAtAfter(date: LocalDateTime): List<User>
    
    // Existence checks
    fun existsById(userId: Long): Boolean
    fun existsByEmail(email: String): Boolean
    fun existsByUsername(username: String): Boolean
    
    // Count operations
    fun count(): Long
    fun countByIsActive(isActive: Boolean): Long
    fun countByEmailVerified(emailVerified: Boolean): Long
    fun countByCreatedAtAfter(date: LocalDateTime): Long
    
    // Verification operations
    fun findByPasswordResetTokenNotNull(): List<User>
    fun findByEmailVerificationCodeNotNull(): List<User>
    
    // Batch operations
    fun updateLastLoginTimes(userIds: List<Long>, loginTime: LocalDateTime): Int
    fun deactivateUsers(userIds: List<Long>, reason: String?): Int
    fun activateUsers(userIds: List<Long>): Int
    
    // Statistics
    fun getUserStats(userId: Long): UserStatsProjection
    fun getActiveUsersCount(since: LocalDateTime): Long
    fun getNewUsersCount(since: LocalDateTime): Long
    
    // Complex queries
    fun findUsersWithInactivePredictions(daysSinceLastActivity: Int): List<User>
    fun findUsersNeedingNotification(notificationType: String): List<User>
    fun findTopUsersByAccuracy(limit: Int = 10): List<UserWithAccuracy>
}

data class UserStatsProjection(
    val userId: Long,
    val totalPredictions: Int,
    val completedPredictions: Int,
    val accuracyRate: Double,
    val activeDays: Int
)

data class UserWithAccuracy(
    val user: User,
    val accuracyRate: Double,
    val totalPredictions: Int
)