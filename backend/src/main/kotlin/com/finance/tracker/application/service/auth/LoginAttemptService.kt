package com.finance.tracker.application.service.auth

import java.time.LocalDateTime
import java.util.*

interface LoginAttemptService {
    fun recordDeviceLogin(
        userId: UUID,
        deviceInfo: Map<String, String>,
        loginTime: LocalDateTime
    )
    
    fun getActiveSessions(userId: String): List<Map<String, Any>>
    
    fun getLoginHistory(userId: String, limit: Int): List<Map<String, Any>>
    
    fun getLoginStatistics(startDate: LocalDateTime): Map<String, Any>
    
    fun cleanupOldLoginAttempts(cutoffDate: LocalDateTime): Int
}