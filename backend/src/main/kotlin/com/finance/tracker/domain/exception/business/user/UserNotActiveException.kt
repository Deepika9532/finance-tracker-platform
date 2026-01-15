package com.financetracker.exception.user

import com.financetracker.exception.DomainException

/**
 * Thrown when attempting to use a user account that is not active
 */
class UserNotActiveException(
    userId: String,
    status: String
) : DomainException(
    message = "User account is not active. Current status: $status",
    code = "USER_NOT_ACTIVE",
    details = mapOf(
        "userId" to userId,
        "status" to status,
        "allowedStatuses" to listOf("ACTIVE", "VERIFIED")
    )
)