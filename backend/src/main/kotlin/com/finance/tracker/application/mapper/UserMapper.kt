// src/main/kotlin/com/finance/tracker/application/mapper/UserMapper.kt
package com.finance.tracker.application.mapper

import com.finance.tracker.api.dto.request.auth.RegisterRequest
import com.finance.tracker.api.dto.request.user.UpdateProfileRequest
import com.finance.tracker.api.dto.response.auth.UserResponse
import com.finance.tracker.api.dto.response.user.ProfileResponse
import com.finance.tracker.api.dto.response.user.UserPreferences
import com.finance.tracker.api.dto.response.user.NotificationPreferences
import com.finance.tracker.api.dto.response.user.PrivacySettings
import com.finance.tracker.api.dto.response.user.DashboardPreferences
import com.finance.tracker.api.dto.response.user.UserStats
import com.finance.tracker.domain.entities.User
import org.springframework.stereotype.Component
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

@Component
class UserMapper : BaseMapper<RegisterRequest, User> {

    override fun toEntity(dto: RegisterRequest): User {
        return User(
            username = dto.username,
            email = dto.email,
            firstName = dto.firstName,
            lastName = dto.lastName,
            currency = dto.currency,
            monthlyIncome = dto.monthlyIncome
            // password will be set by service
        )
    }

    override fun toDto(entity: User): RegisterRequest {
        return RegisterRequest(
            username = entity.username,
            email = entity.email,
            password = "", // Password is not retrieved
            firstName = entity.firstName ?: "",
            lastName = entity.lastName ?: "",
            currency = entity.currency,
            monthlyIncome = entity.monthlyIncome
        )
    }

    fun toResponse(entity: User): UserResponse {
        return UserResponse(
            id = entity.id!!,
            username = entity.username,
            email = entity.email,
            firstName = entity.firstName ?: "",
            lastName = entity.lastName ?: "",
            currency = entity.currency,
            monthlyIncome = entity.monthlyIncome,
            phoneNumber = entity.phoneNumber,
            timezone = entity.timezone,
            theme = entity.theme ?: "LIGHT",
            notificationsEnabled = entity.notificationsEnabled ?: true,
            emailNotifications = entity.emailNotifications ?: true,
            pushNotifications = entity.pushNotifications ?: true,
            reportFrequency = entity.reportFrequency ?: "MONTHLY",
            bio = entity.bio,
            profilePicture = entity.profilePicture,
            isActive = entity.isActive ?: true,
            isEmailVerified = entity.isEmailVerified ?: false,
            lastLoginAt = entity.lastLoginAt,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    fun toProfileResponse(entity: User, stats: UserStats? = null): ProfileResponse {
        return ProfileResponse(
            id = entity.id!!,
            username = entity.username,
            email = entity.email,
            firstName = entity.firstName ?: "",
            lastName = entity.lastName ?: "",
            fullName = "${entity.firstName ?: ""} ${entity.lastName ?: ""}".trim(),
            currency = entity.currency,
            monthlyIncome = entity.monthlyIncome,
            phoneNumber = entity.phoneNumber,
            timezone = entity.timezone,
            profilePicture = entity.profilePicture,
            bio = entity.bio,
            preferences = UserPreferences(
                theme = entity.theme ?: "LIGHT",
                language = entity.language ?: "en",
                dateFormat = entity.dateFormat ?: "MM/dd/yyyy",
                currencyFormat = entity.currencyFormat ?: "$#,##0.00",
                notifications = NotificationPreferences(
                    emailNotifications = entity.emailNotifications ?: true,
                    pushNotifications = entity.pushNotifications ?: true,
                    budgetAlerts = entity.budgetAlerts ?: true,
                    billReminders = entity.billReminders ?: true,
                    savingsGoalUpdates = entity.savingsGoalUpdates ?: true,
                    weeklyReports = entity.weeklyReports ?: false,
                    monthlyReports = entity.monthlyReports ?: true
                ),
                privacy = PrivacySettings(
                    profileVisibility = entity.profileVisibility ?: "PRIVATE",
                    transactionVisibility = entity.transactionVisibility ?: "PRIVATE",
                    financialSummaryVisibility = entity.financialSummaryVisibility ?: "PRIVATE",
                    allowDataSharing = entity.allowDataSharing ?: false
                ),
                dashboard = DashboardPreferences(
                    defaultView = entity.defaultDashboardView ?: "OVERVIEW",
                    widgets = entity.dashboardWidgets?.split(",") ?: listOf("overview", "budgets", "transactions"),
                    refreshInterval = entity.dashboardRefreshInterval ?: 300,
                    showPredictions = entity.showPredictions ?: true,
                    showAlerts = entity.showAlerts ?: true
                )
            ),
            stats = stats,
            isEmailVerified = entity.isEmailVerified ?: false,
            isActive = entity.isActive ?: true,
            lastLoginAt = entity.lastLoginAt,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    fun toUpdateEntity(entity: User, request: UpdateProfileRequest): User {
        return entity.copy(
            firstName = request.firstName ?: entity.firstName,
            lastName = request.lastName ?: entity.lastName,
            email = request.email ?: entity.email,
            currency = request.currency ?: entity.currency,
            monthlyIncome = request.monthlyIncome ?: entity.monthlyIncome,
            phoneNumber = request.phoneNumber ?: entity.phoneNumber,
            timezone = request.timezone ?: entity.timezone,
            theme = request.theme ?: entity.theme,
            notificationsEnabled = request.notificationsEnabled ?: entity.notificationsEnabled,
            emailNotifications = request.emailNotifications ?: entity.emailNotifications,
            pushNotifications = request.pushNotifications ?: entity.pushNotifications,
            reportFrequency = request.reportFrequency ?: entity.reportFrequency,
            bio = request.bio ?: entity.bio,
            profilePicture = request.profilePicture ?: entity.profilePicture
        )
    }

    fun calculateUserStats(
        user: User,
        totalTransactions: Long = 0,
        totalIncome: Double = 0.0,
        totalExpense: Double = 0.0,
        activeBudgets: Int = 0,
        activeSavingsGoals: Int = 0,
        categoriesUsed: Int = 0,
        streakDays: Int = 0
    ): UserStats {
        val daysSinceJoin = ChronoUnit.DAYS.between(user.createdAt, LocalDateTime.now())
        val netSavings = totalIncome - totalExpense
        
        return UserStats(
            totalTransactions = totalTransactions,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            netSavings = netSavings,
            activeBudgets = activeBudgets,
            activeSavingsGoals = activeSavingsGoals,
            daysSinceJoin = daysSinceJoin,
            streakDays = streakDays,
            categoriesUsed = categoriesUsed
        )
    }
}