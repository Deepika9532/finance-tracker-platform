package com.finance.tracker.application.service.auth

import java.util.*
import java.time.LocalDateTime

interface AuditService {
    fun logEvent(
        userId: UUID,
        action: String,
        entityType: String,
        entityId: String,
        details: Map<String, Any> = emptyMap()
    )
}