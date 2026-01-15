package com.finance.tracker.core.exceptions

open class BusinessException(
    message: String = "Business operation failed",
    val details: Map<String, Any>? = null
) : RuntimeException(message)