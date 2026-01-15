package com.finance.tracker.infrastructure.health

import org.springframework.boot.actuate.health.Health
import org.springframework.boot.actuate.health.HealthIndicator
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.stereotype.Component
import org.springframework.beans.factory.annotation.Autowired
import java.time.Duration

@Component
class RedisHealthIndicator(
    @Autowired(required = false)
    private val redisTemplate: RedisTemplate<String, Any>? = null
) : HealthIndicator {
    
    override fun health(): Health {
        return try {
            redisTemplate?.let {
                // Test Redis connectivity by setting and getting a value
                val testKey = "health_check:${System.currentTimeMillis()}"
                val testValue = "healthy"
                
                // Set a value with TTL
                it.opsForValue().set(testKey, testValue, Duration.ofSeconds(10))
                
                // Get the value back
                val retrievedValue = it.opsForValue().get(testKey)
                
                if (retrievedValue == testValue) {
                    Health.up()
                        .withDetail("redis", "Redis is accessible")
                        .withDetail("connection", "Valid")
                        .withDetail("response_time_ms", "OK")
                        .build()
                } else {
                    Health.down()
                        .withDetail("redis", "Redis set/get operation failed")
                        .build()
                }
            } ?: run {
                Health.unknown()
                    .withDetail("redis", "RedisTemplate not available")
                    .build()
            }
        } catch (e: Exception) {
            Health.down()
                .withDetail("redis", "Redis is not accessible")
                .withDetail("error", e.message)
                .build()
        }
    }
}