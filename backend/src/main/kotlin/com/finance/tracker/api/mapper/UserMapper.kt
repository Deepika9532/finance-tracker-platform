package com.finance.tracker.api.mapper

import com.finance.tracker.api.dto.response.auth.UserResponse
import com.finance.tracker.domain.entities.User

class UserMapper {
    fun toResponse(user: User): UserResponse {
        return UserResponse(
            id = user.id,
            email = user.email,
            firstName = user.firstName,
            lastName = user.lastName,
            isActive = user.isActive,
            isEmailVerified = user.isEmailVerified,
            createdAt = user.createdAt,
            lastLoginAt = user.lastLoginAt
        )
    }
    
    companion object {
        fun from(user: User): UserResponse {
            return UserMapper().toResponse(user)
        }
    }
}