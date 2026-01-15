package com.finance.tracker.domain.repository

import com.finance.tracker.domain.entities.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDateTime
import java.util.*

/**
 * Repository interface for User entity.
 * Provides data access operations for user management.
 */
@Repository
interface UserRepository : JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    
    // ========== Basic Queries ==========
    
    /**
     * Finds a user by email address.
     */
    fun findByEmail(email: String): Optional<User>
    
    /**
     * Finds a user by email address (case-insensitive).
     */
    fun findByEmailIgnoreCase(email: String): Optional<User>
    
    /**
     * Checks if a user exists with the given email.
     */
    fun existsByEmail(email: String): Boolean
    
    /**
     * Checks if a user exists with the given email (case-insensitive).
     */
    fun existsByEmailIgnoreCase(email: String): Boolean
    
    /**
     * Finds all active users.
     */
    fun findAllByIsActiveTrue(): List<User>
    
    /**
     * Finds all inactive users.
     */
    fun findAllByIsActiveFalse(): List<User>
    
    /**
     * Finds users by email verification status.
     */
    fun findAllByIsEmailVerified(isVerified: Boolean): List<User>
    
    // ========== Authentication & Security ==========
    
    /**
     * Finds a user by password reset token.
     */
    fun findByPasswordResetToken(token: String): Optional<User>
    
    /**
     * Finds a user by email verification token.
     */
    fun findByEmailVerificationToken(token: String): Optional<User>
    
    /**
     * Finds users with failed login attempts greater than or equal to the threshold.
     */
    fun findAllByFailedLoginAttemptsGreaterThanEqual(attempts: Int): List<User>
    
    /**
     * Finds users who haven't logged in since a specific date.
     */
    fun findAllByLastLoginAtBefore(date: LocalDateTime): List<User>
    
    /**
     * Finds users who have never logged in.
     */
    fun findAllByLastLoginAtIsNull(): List<User>
    
    // ========== Notification Settings ==========
    
    /**
     * Finds all users with notifications enabled.
     */
    fun findAllByNotificationsEnabledTrue(): List<User>
    
    /**
     * Finds all users with email notifications enabled.
     */
    fun findAllByEmailNotificationsTrue(): List<User>
    
    /**
     * Finds all users with push notifications enabled.
     */
    fun findAllByPushNotificationsTrue(): List<User>
    
    /**
     * Finds all users with monthly reports enabled.
     */
    fun findAllByMonthlyReportEnabledTrue(): List<User>
    
    /**
     * Finds all users with budget alerts enabled.
     */
    fun findAllByBudgetAlertsEnabledTrue(): List<User>
    
    // ========== Search & Filter ==========
    
    /**
     * Finds users by first name (case-insensitive).
     */
    fun findAllByFirstNameContainingIgnoreCase(firstName: String): List<User>
    
    /**
     * Finds users by last name (case-insensitive).
     */
    fun findAllByLastNameContainingIgnoreCase(lastName: String): List<User>
    
    /**
     * Finds users by currency.
     */
    fun findAllByCurrency(currency: String): List<User>
    
    /**
     * Finds users by locale.
     */
    fun findAllByLocale(locale: String): List<User>
    
    /**
     * Finds users by timezone.
     */
    fun findAllByTimezone(timezone: String): List<User>
    
    // ========== Custom Queries ==========
    
    /**
     * Finds users created within a date range.
     */
    @Query("SELECT u FROM User u WHERE u.createdAt BETWEEN :startDate AND :endDate")
    fun findUsersCreatedBetween(
        @Param("startDate") startDate: LocalDateTime,
        @Param("endDate") endDate: LocalDateTime
    ): List<User>
    
    /**
     * Finds users who joined in the last N days.
     */
    @Query("SELECT u FROM User u WHERE u.createdAt >= :sinceDate ORDER BY u.createdAt DESC")
    fun findRecentUsers(@Param("sinceDate") sinceDate: LocalDateTime): List<User>
    
    /**
     * Finds active users with budget alerts enabled.
     */
    @Query("SELECT u FROM User u WHERE u.isActive = true AND u.budgetAlertsEnabled = true")
    fun findActiveUsersWithBudgetAlerts(): List<User>
    
    /**
     * Finds users who should receive monthly reports.
     */
    @Query("""
        SELECT u FROM User u 
        WHERE u.isActive = true 
        AND u.monthlyReportEnabled = true 
        AND u.emailNotifications = true
    """)
    fun findUsersForMonthlyReport(): List<User>
    
    /**
     * Counts active users.
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.isActive = true")
    fun countActiveUsers(): Long
    
    /**
     * Counts users by email verification status.
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.isEmailVerified = :isVerified")
    fun countByEmailVerificationStatus(@Param("isVerified") isVerified: Boolean): Long
    
    /**
     * Finds users with expired password reset tokens.
     */
    @Query("""
        SELECT u FROM User u 
        WHERE u.passwordResetToken IS NOT NULL 
        AND u.passwordResetExpiry < :now
    """)
    fun findUsersWithExpiredPasswordResetTokens(@Param("now") now: LocalDateTime): List<User>
    
    /**
     * Finds users with expired email verification tokens.
     */
    @Query("""
        SELECT u FROM User u 
        WHERE u.emailVerificationToken IS NOT NULL 
        AND u.emailVerificationExpiry < :now
    """)
    fun findUsersWithExpiredEmailVerificationTokens(@Param("now") now: LocalDateTime): List<User>
    
    /**
     * Searches users by name or email.
     */
    @Query("""
        SELECT u FROM User u 
        WHERE LOWER(u.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
        OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
        OR LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
    """)
    fun searchUsers(@Param("searchTerm") searchTerm: String): List<User>
    
    /**
     * Finds users with monthly income goal set.
     */
    @Query("SELECT u FROM User u WHERE u.monthlyIncomeGoal IS NOT NULL")
    fun findUsersWithIncomeGoals(): List<User>
    
    /**
     * Finds users with monthly savings goal set.
     */
    @Query("SELECT u FROM User u WHERE u.monthlySavingsGoal IS NOT NULL")
    fun findUsersWithSavingsGoals(): List<User>
    
    /**
     * Gets user statistics.
     */
    @Query("""
        SELECT new map(
            COUNT(u) as totalUsers,
            SUM(CASE WHEN u.isActive = true THEN 1 ELSE 0 END) as activeUsers,
            SUM(CASE WHEN u.isEmailVerified = true THEN 1 ELSE 0 END) as verifiedUsers,
            SUM(CASE WHEN u.notificationsEnabled = true THEN 1 ELSE 0 END) as usersWithNotifications
        )
        FROM User u
    """)
    fun getUserStatistics(): Map<String, Long>
    
    /**
     * Finds locked accounts (5+ failed login attempts).
     */
    @Query("SELECT u FROM User u WHERE u.failedLoginAttempts >= 5 AND u.isActive = true")
    fun findLockedAccounts(): List<User>
    
    /**
     * Finds dormant users (no login in the last N days and no recent transactions).
     */
    @Query("""
        SELECT u FROM User u 
        WHERE u.isActive = true 
        AND (u.lastLoginAt IS NULL OR u.lastLoginAt < :thresholdDate)
        AND u.deletedAt IS NULL
    """)
    fun findDormantUsers(@Param("thresholdDate") thresholdDate: LocalDateTime): List<User>
    
    /**
     * Finds users scheduled for deletion (soft deleted).
     */
    @Query("SELECT u FROM User u WHERE u.deletedAt IS NOT NULL ORDER BY u.deletedAt DESC")
    fun findDeletedUsers(): List<User>
    
    /**
     * Finds users by IP address (for security monitoring).
     */
    fun findAllByLastLoginIp(ipAddress: String): List<User>
    
    /**
     * Updates user's last login information.
     */
    @Query("""
        UPDATE User u 
        SET u.lastLoginAt = :loginTime, 
            u.lastLoginIp = :ipAddress, 
            u.failedLoginAttempts = 0 
        WHERE u.id = :userId
    """)
    fun updateLastLogin(
        @Param("userId") userId: Long,
        @Param("loginTime") loginTime: LocalDateTime,
        @Param("ipAddress") ipAddress: String?
    )
    
    /**
     * Increments failed login attempts.
     */
    @Query("UPDATE User u SET u.failedLoginAttempts = u.failedLoginAttempts + 1 WHERE u.id = :userId")
    fun incrementFailedLoginAttempts(@Param("userId") userId: Long)
    
    /**
     * Resets failed login attempts.
     */
    @Query("UPDATE User u SET u.failedLoginAttempts = 0 WHERE u.id = :userId")
    fun resetFailedLoginAttempts(@Param("userId") userId: Long)
    
    /**
     * Bulk updates notification settings.
     */
    @Query("""
        UPDATE User u 
        SET u.notificationsEnabled = :enabled 
        WHERE u.id IN :userIds
    """)
    fun bulkUpdateNotificationSettings(
        @Param("userIds") userIds: List<Long>,
        @Param("enabled") enabled: Boolean
    )
}