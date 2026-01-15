package com.finance.tracker.core.exceptions

class ValidationException(
    message: String = "Validation failed",
    val details: Map<String, List<String>>? = null
) : BusinessException(message, details as Map<String, Any>?)