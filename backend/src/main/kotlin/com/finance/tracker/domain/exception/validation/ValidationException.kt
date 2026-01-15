package com.financetracker.exception.validation

import com.financetracker.exception.DomainException

/**
 * Base class for all validation-related exceptions
 * Represents general validation failures in the system
 */
open class ValidationException(
    message: String,
    code: String = "VALIDATION_ERROR",
    details: Map<String, Any>? = null
) : DomainException(message, code, details)