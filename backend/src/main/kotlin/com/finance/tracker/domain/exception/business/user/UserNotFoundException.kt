package com.financetracker.exception.user

import com.financetracker.exception.DomainException

/**
 * Thrown when a user cannot be found by the provided identifier
 */
class UserNotFoundException(
    identifier: String,
    identifierType: String = "ID"
) : DomainException(
    message = "User with $identifierType '$identifier' not found",
    code = "USER_NOT_FOUND",
    details = mapOf(
        "identifier" to identifier,
        "identifierType" to identifierType
    )
) {
    constructor(email: String) : this(email, "email")
    constructor(id: Long) : this(id.toString(), "id")
    constructor(id: String) : this(id, "id")
}