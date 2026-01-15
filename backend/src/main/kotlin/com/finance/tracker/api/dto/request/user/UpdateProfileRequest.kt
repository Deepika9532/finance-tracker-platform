// src/main/kotlin/com/finance/tracker/api/dto/request/user/UpdateProfileRequest.kt
package com.finance.tracker.api.dto.request.user

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

data class UpdateProfileRequest(
    @field:Size(max = 50, message = "First name must be less than 50 characters")
    val firstName: String? = null,
    
    @field:Size(max = 50, message = "Last name must be less than 50 characters")
    val lastName: String? = null,
    
    @field:Email(message = "Email should be valid")
    @field:Size(max = 100, message = "Email must be less than 100 characters")
    val email: String? = null,
    
    @field:Size(min = 3, max = 3, message = "Currency must be 3 characters")
    val currency: String? = null,
    
    val monthlyIncome: Double? = null,
    
    @field:Size(max = 20, message = "Phone number must be less than 20 characters")
    val phoneNumber: String? = null,
    
    @field:Size(max = 100, message = "Timezone must be less than 100 characters")
    val timezone: String? = null,
    
    @field:Pattern(
        regexp = "LIGHT|DARK|SYSTEM",
        message = "Theme must be LIGHT, DARK, or SYSTEM"
    )
    val theme: String? = null,
    
    val notificationsEnabled: Boolean? = null,
    val emailNotifications: Boolean? = null,
    val pushNotifications: Boolean? = null,
    
    @field:Pattern(
        regexp = "WEEKLY|MONTHLY|QUARTERLY",
        message = "Report frequency must be WEEKLY, MONTHLY, or QUARTERLY"
    )
    val reportFrequency: String? = null,
    
    @field:Size(max = 500, message = "Bio must be less than 500 characters")
    val bio: String? = null,
    
    val profilePicture: String? = null
)