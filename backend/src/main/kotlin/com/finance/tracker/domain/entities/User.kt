package com.finance.tracker.domain.entities

import jakarta.persistence.*
import java.time.LocalDateTime

/**
 * User entity representing a user in the finance tracker system.
 */
@Entity
@Table(name = "users")
data class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    
    @Column(nullable = false, unique = true, length = 255)
    var email: String,
    
    @Column(nullable = false, length = 255)
    var passwordHash: String,
    
    @Column(nullable = false, length = 100)
    var firstName: String,
    
    @Column(nullable = false, length = 100)
    var lastName: String,
    
    @Column(length = 20)
    var phoneNumber: String? = null,
    
    @Column(nullable = false)
    var isActive: Boolean = true,
    
    @Column(nullable = false)
    var isEmailVerified: Boolean = false,
    
    @Column(length = 10)
    var currency: String = "USD",
    
    @Column(length = 50)
    var locale: String = "en_US",
    
    @Column(length = 50)
    var timezone: String = "UTC",
    
    // Notification Settings
    @Column(nullable = false)
    var notificationsEnabled: Boolean = true,
    
    @Column(nullable = false)
    var emailNotifications: Boolean = true,
    
    @Column(nullable = false)
    var pushNotifications: Boolean = false,
    
    @Column(nullable = false)
    var monthlyReportEnabled: Boolean = true,
    
    @Column(nullable = false)
    var budgetAlertsEnabled: Boolean = true,
    
    @Column(nullable = false)
    var transactionAlertsEnabled: Boolean = false,
    
    // Financial Settings
    @Column
    var monthlyIncomeGoal: Double? = null,
    
    @Column
    var monthlySavingsGoal: Double? = null,
    
    @Column(nullable = false)
    var defaultCategoryId: Long? = null,
    
    // Security
    @Column(nullable = false)
    var failedLoginAttempts: Int = 0,
    
    @Column
    var lastLoginAt: LocalDateTime? = null,
    
    @Column
    var lastLoginIp: String? = null,
    
    @Column
    var passwordResetToken: String? = null,
    
    @Column
    var passwordResetExpiry: LocalDateTime? = null,
    
    @Column
    var emailVerificationToken: String? = null,
    
    @Column
    var emailVerificationExpiry: LocalDateTime? = null,
    
    // Audit Fields
    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),
    
    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now(),
    
    @Column
    var deletedAt: LocalDateTime? = null,
    
    // Relationships
    @OneToMany(mappedBy = "user", cascade = [CascadeType.ALL], orphanRemoval = true)
    var transactions: MutableList<Transaction> = mutableListOf(),
    
    @OneToMany(mappedBy = "user", cascade = [CascadeType.ALL], orphanRemoval = true)
    var budgets: MutableList<Budget> = mutableListOf(),
    
    @OneToMany(mappedBy = "user", cascade = [CascadeType.ALL], orphanRemoval = true)
    var categories: MutableList<Category> = mutableListOf(),
    
    @OneToMany(mappedBy = "user", cascade = [CascadeType.ALL], orphanRemoval = true)
    var accounts: MutableList<Account> = mutableListOf(),
    
    @OneToMany(mappedBy = "user", cascade = [CascadeType.ALL], orphanRemoval = true)
    var savingsGoals: MutableList<SavingsGoal> = mutableListOf()
) {
    val fullName: String
        get() = "$firstName $lastName"
    
    fun isAccountLocked(): Boolean {
        return failedLoginAttempts >= 5
    }
    
    fun resetFailedLoginAttempts() {
        failedLoginAttempts = 0
    }
    
    fun incrementFailedLoginAttempts() {
        failedLoginAttempts++
    }
    
    fun updateLastLogin(ipAddress: String?) {
        lastLoginAt = LocalDateTime.now()
        lastLoginIp = ipAddress
        resetFailedLoginAttempts()
    }
    
    fun isPasswordResetTokenValid(): Boolean {
        return passwordResetToken != null && 
               passwordResetExpiry != null && 
               passwordResetExpiry!! > LocalDateTime.now()
    }
    
    fun isEmailVerificationTokenValid(): Boolean {
        return emailVerificationToken != null && 
               emailVerificationExpiry != null && 
               emailVerificationExpiry!! > LocalDateTime.now()
    }
    
    fun softDelete() {
        deletedAt = LocalDateTime.now()
        isActive = false
    }
    
    fun restore() {
        deletedAt = null
        isActive = true
    }
    
    fun isDeleted(): Boolean {
        return deletedAt != null
    }
    
    @PreUpdate
    fun onUpdate() {
        updatedAt = LocalDateTime.now()
    }
    
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is User) return false
        return id == other.id
    }
    
    override fun hashCode(): Int {
        return id.hashCode()
    }
    
    override fun toString(): String {
        return "User(id=$id, email='$email', fullName='$fullName', isActive=$isActive)"
    }
}