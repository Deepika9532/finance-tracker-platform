package com.financetracker.exception.system

import com.financetracker.exception.DomainException

/**
 * Base class for all system-level exceptions
 * Represents infrastructure, external service, or system failures
 */
open class SystemException(
    message: String,
    code: String = "SYSTEM_ERROR",
    details: Map<String, Any>? = null,
    cause: Throwable? = null
) : DomainException(message, code, details, cause)