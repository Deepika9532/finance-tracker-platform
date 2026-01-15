package com.finance.tracker.infrastructure.persistence.entity

import jakarta.persistence.*
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.time.Instant
import java.util.UUID

@Entity
@Table(
    name = "users",
    indexes = [
        Index(name = "idx_user_email", columnList = "email", unique = true)
    ]
)
@EntityListeners(AuditingEntityListener::class)
data class UserEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,
    
    @Column(nullable = false, unique = true, length = 100)
    val email: String,
    
    @Column(nullable = false)
    val passwordHash: String,
    
    @Column(nullable = false, unique = true, length = 50)
    val username: String,
    
    @Column(name = "first_name", nullable = false, length = 50)
    val firstName: String,
    
    @Column(name = "last_name", nullable = false, length = 50)
    val lastName: String,
    
    @Column(name = "phone_number", length = 20)
    val phoneNumber: String? = null,
    
    @Column(name = "is_active", nullable = false)
    val isActive: Boolean = true,
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    val role: UserRole = UserRole.USER,
    
    @Column(name = "currency", nullable = false, length = 3)
    val currency: String = "USD",
    
    @Column(name = "monthly_income", nullable = false)
    val monthlyIncome: Double = 0.0,
    
    @Column(name = "is_active", nullable = false)
    val isActive: Boolean = true,
    
    @Column(name = "last_login_at")
    val lastLoginAt: Instant? = null,
    
    @Column(name = "email_verified", nullable = false)
    val emailVerified: Boolean = false,
    
    @Column(name = "verification_token", length = 255)
    val verificationToken: String? = null,
    
    @Column(name = "reset_token", length = 255)
    val resetToken: String? = null,
    
    @Column(name = "reset_token_expires_at")
    val resetTokenExpiresAt: Instant? = null,
    
    @Column(name = "failed_login_attempts", nullable = false)
    val failedLoginAttempts: Int = 0,
    
    @Column(name = "locked_until")
    val lockedUntil: Instant? = null,
    
    @Column(name = "timezone", length = 50)
    val timezone: String = "UTC",
    
    @Column(name = "locale", length = 10)
    val locale: String = "en_US",
    
    @Column(name = "profile_picture_url", length = 500)
    val profilePictureUrl: String? = null,
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
    
    @OneToMany(mappedBy = "user", cascade = [CascadeType.ALL], orphanRemoval = true)
    val transactions: MutableList<TransactionEntity> = mutableListOf(),
    
    @OneToMany(mappedBy = "user", cascade = [CascadeType.ALL], orphanRemoval = true)
    val categories: MutableList<CategoryEntity> = mutableListOf(),
    
    @OneToMany(mappedBy = "user", cascade = [CascadeType.ALL], orphanRemoval = true)
    val budgets: MutableList<BudgetEntity> = mutableListOf()
)

enum class UserRole {
    USER,
    ADMIN
}