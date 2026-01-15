// src/main/kotlin/com/finance/tracker/api/dto/response/user/ProfileResponse.kt
package com.finance.tracker.api.dto.response.user

import java.time.Instant
import java.util.UUID

data class ProfileResponse(
    val id: UUID,
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val fullName: String,
    val currency: String,
    val monthlyIncome: Double?,
    val phoneNumber: String?,
    val timezone: String?,
    val profilePicture: String?,
    val bio: String?,
    val preferences: UserPreferences,
    val stats: UserStats? = null,
    val isEmailVerified: Boolean,
    val isActive: Boolean,
    val lastLoginAt: Instant?,
    val createdAt: Instant,
    val updatedAt: Instant
)

data class UserPreferences(
    val theme: String,
    val language: String,
    val dateFormat: String,
    val currencyFormat: String,
    val notifications: NotificationPreferences,
    val privacy: PrivacySettings,
    val dashboard: DashboardPreferences
)

data class NotificationPreferences(
    val emailNotifications: Boolean,
    val pushNotifications: Boolean,
    val budgetAlerts: Boolean,
    val billReminders: Boolean,
    val savingsGoalUpdates: Boolean,
    val weeklyReports: Boolean,
    val monthlyReports: Boolean
)

data class PrivacySettings(
    val profileVisibility: String, // PUBLIC, PRIVATE, FRIENDS_ONLY
    val transactionVisibility: String,
    val financialSummaryVisibility: String,
    val allowDataSharing: Boolean
)

data class DashboardPreferences(
    val defaultView: String, // OVERVIEW, TRANSACTIONS, BUDGET, ANALYTICS
    val widgets: List<String>,
    val refreshInterval: Int,
    val showPredictions: Boolean,
    val showAlerts: Boolean
)

data class UserStats(
    val totalTransactions: Long,
    val totalIncome: Double,
    val totalExpense: Double,
    val netSavings: Double,
    val activeBudgets: Int,
    val activeSavingsGoals: Int,
    val daysSinceJoin: Long,
    val streakDays: Int,
    val categoriesUsed: Int
)