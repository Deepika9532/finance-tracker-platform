package com.finance.tracker.infrastructure.utils

import org.springframework.data.redis.core.RedisTemplate
import org.springframework.stereotype.Component
import jakarta.persistence.EntityManager
import org.springframework.beans.factory.annotation.Autowired
import java.time.LocalDateTime
import java.time.Duration

/**
 * Utility class to manage database and Redis connections
 */
@Component
class ConnectionManager(
    @Autowired(required = false)
    private val entityManager: EntityManager? = null,
    
    @Autowired(required = false)
    private val redisTemplate: RedisTemplate<String, Any>? = null
) {
    
    /**
     * Test database connection
     */
    fun testDatabaseConnection(): ConnectionResult {
        val startTime = System.currentTimeMillis()
        
        return try {
            entityManager?.let {
                val result = it.createQuery("SELECT 1").resultList
                val endTime = System.currentTimeMillis()
                
                if (result.isNotEmpty()) {
                    ConnectionResult(
                        serviceName = "PostgreSQL",
                        connected = true,
                        responseTimeMs = (endTime - startTime).toInt(),
                        timestamp = LocalDateTime.now(),
                        message = "Successfully connected to PostgreSQL database"
                    )
                } else {
                    ConnectionResult(
                        serviceName = "PostgreSQL",
                        connected = false,
                        responseTimeMs = (endTime - startTime).toInt(),
                        timestamp = LocalDateTime.now(),
                        message = "Query returned empty result"
                    )
                }
            } ?: ConnectionResult(
                serviceName = "PostgreSQL",
                connected = false,
                responseTimeMs = -1,
                timestamp = LocalDateTime.now(),
                message = "EntityManager not available"
            )
        } catch (e: Exception) {
            val endTime = System.currentTimeMillis()
            ConnectionResult(
                serviceName = "PostgreSQL",
                connected = false,
                responseTimeMs = (endTime - startTime).toInt(),
                timestamp = LocalDateTime.now(),
                message = e.message ?: "Unknown error occurred"
            )
        }
    }
    
    /**
     * Test Redis connection
     */
    fun testRedisConnection(): ConnectionResult {
        val startTime = System.currentTimeMillis()
        
        return try {
            redisTemplate?.let {
                val testKey = "connection_test:${System.currentTimeMillis()}"
                val testValue = "connected_${System.currentTimeMillis()}"
                
                // Test set operation
                it.opsForValue().set(testKey, testValue, Duration.ofSeconds(5))
                
                // Test get operation
                val retrievedValue = it.opsForValue().get(testKey)
                
                val endTime = System.currentTimeMillis()
                
                if (retrievedValue == testValue) {
                    ConnectionResult(
                        serviceName = "Redis",
                        connected = true,
                        responseTimeMs = (endTime - startTime).toInt(),
                        timestamp = LocalDateTime.now(),
                        message = "Successfully connected to Redis"
                    )
                } else {
                    ConnectionResult(
                        serviceName = "Redis",
                        connected = false,
                        responseTimeMs = (endTime - startTime).toInt(),
                        timestamp = LocalDateTime.now(),
                        message = "Redis set/get mismatch"
                    )
                }
            } ?: ConnectionResult(
                serviceName = "Redis",
                connected = false,
                responseTimeMs = -1,
                timestamp = LocalDateTime.now(),
                message = "RedisTemplate not available"
            )
        } catch (e: Exception) {
            val endTime = System.currentTimeMillis()
            ConnectionResult(
                serviceName = "Redis",
                connected = false,
                responseTimeMs = (endTime - startTime).toInt(),
                timestamp = LocalDateTime.now(),
                message = e.message ?: "Unknown error occurred"
            )
        }
    }
    
    /**
     * Get connection status for both database and Redis
     */
    fun getAllConnectionsStatus(): Map<String, ConnectionResult> {
        return mapOf(
            "database" to testDatabaseConnection(),
            "redis" to testRedisConnection()
        )
    }
    
    /**
     * Result class for connection testing
     */
    data class ConnectionResult(
        val serviceName: String,
        val connected: Boolean,
        val responseTimeMs: Int,
        val timestamp: LocalDateTime,
        val message: String
    )
}