package com.finance.tracker.api.controllers

import com.finance.tracker.infrastructure.utils.ConnectionManager
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDateTime

@RestController
@RequestMapping("/api/v1/connection")
class ConnectionController(private val connectionManager: ConnectionManager) {

    @GetMapping("/status")
    fun getConnectionStatus(): ResponseEntity<Map<String, Any>> {
        val status = connectionManager.getAllConnectionsStatus()
        
        val response = mapOf(
            "timestamp" to LocalDateTime.now(),
            "database" to mapOf(
                "serviceName" to status["database"]?.serviceName,
                "connected" to status["database"]?.connected,
                "responseTimeMs" to status["database"]?.responseTimeMs,
                "message" to status["database"]?.message
            ),
            "redis" to mapOf(
                "serviceName" to status["redis"]?.serviceName,
                "connected" to status["redis"]?.connected,
                "responseTimeMs" to status["redis"]?.responseTimeMs,
                "message" to status["redis"]?.message
            ),
            "overallStatus" to if (status["database"]?.connected == true && status["redis"]?.connected == true) "HEALTHY" else "UNHEALTHY"
        )
        
        return ResponseEntity.ok(response)
    }

    @GetMapping("/test/database")
    fun testDatabaseConnection(): ResponseEntity<Map<String, Any>> {
        val result = connectionManager.testDatabaseConnection()
        
        val response = mapOf(
            "serviceName" to result.serviceName,
            "connected" to result.connected,
            "responseTimeMs" to result.responseTimeMs,
            "timestamp" to result.timestamp,
            "message" to result.message
        )
        
        return if (result.connected) {
            ResponseEntity.ok(response)
        } else {
            ResponseEntity.status(503).body(response)
        }
    }

    @GetMapping("/test/redis")
    fun testRedisConnection(): ResponseEntity<Map<String, Any>> {
        val result = connectionManager.testRedisConnection()
        
        val response = mapOf(
            "serviceName" to result.serviceName,
            "connected" to result.connected,
            "responseTimeMs" to result.responseTimeMs,
            "timestamp" to result.timestamp,
            "message" to result.message
        )
        
        return if (result.connected) {
            ResponseEntity.ok(response)
        } else {
            ResponseEntity.status(503).body(response)
        }
    }
}