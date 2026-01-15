package com.financetracker.exception.user

import com.financetracker.exception.DomainException

/**
 * Thrown when attempting to create a user that already exists
 */
class UserAlreadyExistsException(
    identifier: String,
    identifierType: String = "email"
) : DomainException(
    message = "User with $identifierType '$identifier' already exists",
    code = "USER_ALREADY_EXISTS",
    details = mapOf(
        "identifier" to identifier,
        "identifierType" to identifierType
    )
)