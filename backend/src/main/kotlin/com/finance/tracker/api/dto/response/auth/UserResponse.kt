// src/main/kotlin/com/finance/tracker/api/dto/response/auth/UserResponse.kt
package com.finance.tracker.api.dto.response.auth

import com.finance.tracker.domain.entities.User
import java.time.Instant
import java.util.UUID

data class UserResponse(
    val id: UUID,
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val currency: String,
    val monthlyIncome: Double? = 0.0,
    val phoneNumber: String? = null,
    val timezone: String? = null,
    val theme: String? = "LIGHT",
    val notificationsEnabled: Boolean = true,
    val emailNotifications: Boolean = true,
    val pushNotifications: Boolean = true,
    val reportFrequency: String = "MONTHLY",
    val bio: String? = null,
    val profilePicture: String? = null,
    val isActive: Boolean = true,
    val isEmailVerified: Boolean = false,
    val lastLoginAt: Instant? = null,
    val createdAt: Instant,
    val updatedAt: Instant
) {
    companion object {
        fun fromUser(user: User): UserResponse {
            return UserResponse(
                id = user.id!!,
                username = user.username,
                email = user.email,
                firstName = user.firstName ?: "",
                lastName = user.lastName ?: "",
                currency = user.currency,
                monthlyIncome = user.monthlyIncome,
                phoneNumber = user.phoneNumber,
                timezone = user.timezone,
                theme = user.theme ?: "LIGHT",
                notificationsEnabled = user.notificationsEnabled ?: true,
                emailNotifications = user.emailNotifications ?: true,
                pushNotifications = user.pushNotifications ?: true,
                reportFrequency = user.reportFrequency ?: "MONTHLY",
                bio = user.bio,
                profilePicture = user.profilePicture,
                isActive = user.isActive ?: true,
                isEmailVerified = user.isEmailVerified ?: false,
                lastLoginAt = user.lastLoginAt,
                createdAt = user.createdAt,
                updatedAt = user.updatedAt
            )
        }
    }
}