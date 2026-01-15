package com.finance.tracker.infrastructure.health

import org.springframework.boot.actuate.health.Health
import org.springframework.boot.actuate.health.HealthIndicator
import org.springframework.stereotype.Component
import jakarta.persistence.EntityManager
import org.springframework.beans.factory.annotation.Autowired

@Component
class DatabaseHealthIndicator(
    @Autowired(required = false)
    private val entityManager: EntityManager? = null
) : HealthIndicator {
    
    override fun health(): Health {
        return try {
            // Test database connectivity by executing a simple query
            entityManager?.let {
                val result = it.createQuery("SELECT 1").resultList
                if (result.isNotEmpty()) {
                    Health.up()
                        .withDetail("database", "PostgreSQL is accessible")
                        .withDetail("connection", "Valid")
                        .build()
                } else {
                    Health.down()
                        .withDetail("database", "PostgreSQL query failed")
                        .build()
                }
            } ?: run {
                Health.unknown()
                    .withDetail("database", "EntityManager not available")
                    .build()
            }
        } catch (e: Exception) {
            Health.down()
                .withDetail("database", "PostgreSQL is not accessible")
                .withDetail("error", e.message)
                .build()
        }
    }
}