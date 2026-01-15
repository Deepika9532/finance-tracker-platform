// src/main/kotlin/com/finance/tracker/infrastructure/cache/RedisConfig.kt
package com.finance.tracker.infrastructure.cache

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import org.springframework.beans.factory.annotation.Value
import org.springframework.cache.CacheManager
import org.springframework.cache.annotation.EnableCaching
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.data.redis.cache.RedisCacheConfiguration
import org.springframework.data.redis.cache.RedisCacheManager
import org.springframework.data.redis.connection.RedisConnectionFactory
import org.springframework.data.redis.connection.RedisStandaloneConfiguration
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer
import org.springframework.data.redis.serializer.RedisSerializationContext
import org.springframework.data.redis.serializer.StringRedisSerializer
import java.time.Duration

/**
 * Redis configuration for caching
 */
@Configuration
@EnableCaching
class RedisConfig {
    
    @Value("\${spring.data.redis.host:localhost}")
    private lateinit var redisHost: String
    
    @Value("\${spring.data.redis.port:6379}")
    private var redisPort: Int = 6379
    
    @Value("\${spring.data.redis.password:}")
    private var redisPassword: String? = null
    
    @Value("\${spring.data.redis.database:0}")
    private var redisDatabase: Int = 0
    
    @Value("\${spring.data.redis.timeout:60000}")
    private var redisTimeout: Long = 60000
    
    @Value("\${spring.cache.redis.time-to-live:3600000}") // 1 hour default
    private var defaultTtl: Long = 3600000
    
    /**
     * Configure Redis connection factory
     */
    @Bean
    fun redisConnectionFactory(): LettuceConnectionFactory {
        val redisConfig = RedisStandaloneConfiguration().apply {
            hostName = redisHost
            port = redisPort
            database = redisDatabase
            if (!redisPassword.isNullOrBlank()) {
                setPassword(redisPassword!!)
            }
        }
        
        val clientConfig = LettuceClientConfiguration.builder()
            .commandTimeout(Duration.ofMillis(redisTimeout))
            .build()
        
        return LettuceConnectionFactory(redisConfig, clientConfig)
    }
    
    /**
     * Configure ObjectMapper for Redis serialization
     */
    @Bean
    fun redisObjectMapper(): ObjectMapper {
        return ObjectMapper().apply {
            registerKotlinModule()
            registerModule(JavaTimeModule())
            disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            enable(SerializationFeature.INDENT_OUTPUT)
            // Enable default typing for polymorphic types
            activateDefaultTyping(
                polymorphicTypeValidator,
                ObjectMapper.DefaultTyping.NON_FINAL
            )
        }
    }
    
    /**
     * Configure RedisTemplate for general Redis operations
     */
    @Bean
    @Primary
    fun redisTemplate(
        connectionFactory: RedisConnectionFactory,
        redisObjectMapper: ObjectMapper
    ): RedisTemplate<String, Any> {
        val template = RedisTemplate<String, Any>()
        template.connectionFactory = connectionFactory
        
        // Use String serializer for keys
        val stringSerializer = StringRedisSerializer()
        template.keySerializer = stringSerializer
        template.hashKeySerializer = stringSerializer
        
        // Use JSON serializer for values
        val jsonSerializer = GenericJackson2JsonRedisSerializer(redisObjectMapper)
        template.valueSerializer = jsonSerializer
        template.hashValueSerializer = jsonSerializer
        
        template.afterPropertiesSet()
        return template
    }
    
    /**
     * Configure Cache Manager with multiple cache configurations
     */
    @Bean
    fun cacheManager(
        connectionFactory: RedisConnectionFactory,
        redisObjectMapper: ObjectMapper
    ): CacheManager {
        val jsonSerializer = GenericJackson2JsonRedisSerializer(redisObjectMapper)
        
        // Default cache configuration
        val defaultCacheConfig = RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofMillis(defaultTtl))
            .serializeKeysWith(
                RedisSerializationContext.SerializationPair.fromSerializer(StringRedisSerializer())
            )
            .serializeValuesWith(
                RedisSerializationContext.SerializationPair.fromSerializer(jsonSerializer)
            )
            .disableCachingNullValues()
        
        // Custom cache configurations for different cache types
        val cacheConfigurations = mapOf(
            // Analytics cache - longer TTL (2 hours)
            "analytics" to defaultCacheConfig.entryTtl(Duration.ofHours(2)),
            "analytics:summary" to defaultCacheConfig.entryTtl(Duration.ofHours(2)),
            "analytics:trends" to defaultCacheConfig.entryTtl(Duration.ofHours(1)),
            
            // Transaction cache - medium TTL (30 minutes)
            "transactions" to defaultCacheConfig.entryTtl(Duration.ofMinutes(30)),
            "transactions:list" to defaultCacheConfig.entryTtl(Duration.ofMinutes(15)),
            "transactions:summary" to defaultCacheConfig.entryTtl(Duration.ofMinutes(30)),
            
            // Budget cache - longer TTL (1 hour)
            "budgets" to defaultCacheConfig.entryTtl(Duration.ofHours(1)),
            "budgets:utilization" to defaultCacheConfig.entryTtl(Duration.ofMinutes(15)),
            "budgets:summary" to defaultCacheConfig.entryTtl(Duration.ofMinutes(30)),
            
            // User cache - very long TTL (4 hours)
            "users" to defaultCacheConfig.entryTtl(Duration.ofHours(4)),
            
            // Category cache - very long TTL (4 hours, rarely changes)
            "categories" to defaultCacheConfig.entryTtl(Duration.ofHours(4)),
            
            // Prediction cache - medium TTL (1 hour)
            "predictions" to defaultCacheConfig.entryTtl(Duration.ofHours(1)),
            "predictions:accuracy" to defaultCacheConfig.entryTtl(Duration.ofMinutes(30)),
            
            // Short-lived cache for frequently changing data (5 minutes)
            "realtime" to defaultCacheConfig.entryTtl(Duration.ofMinutes(5))
        )
        
        return RedisCacheManager.builder(connectionFactory)
            .cacheDefaults(defaultCacheConfig)
            .withInitialCacheConfigurations(cacheConfigurations)
            .transactionAware()
            .build()
    }
}

/**
 * Cache key generator for consistent key naming
 */
@Component
class CacheKeyGenerator {
    
    /**
     * Generate cache key for user-specific data
     */
    fun userKey(userId: UUID, suffix: String = ""): String {
        return if (suffix.isNotBlank()) {
            "user:${userId}:$suffix"
        } else {
            "user:${userId}"
        }
    }
    
    /**
     * Generate cache key for transaction data
     */
    fun transactionKey(userId: UUID, transactionId: UUID): String {
        return "transaction:${userId}:${transactionId}"
    }
    
    /**
     * Generate cache key for transaction list
     */
    fun transactionListKey(userId: UUID, params: Map<String, Any> = emptyMap()): String {
        val paramString = params.entries
            .sortedBy { it.key }
            .joinToString(":") { "${it.key}=${it.value}" }
        
        return if (paramString.isNotBlank()) {
            "transactions:${userId}:$paramString"
        } else {
            "transactions:${userId}:all"
        }
    }
    
    /**
     * Generate cache key for budget data
     */
    fun budgetKey(userId: UUID, budgetId: UUID): String {
        return "budget:${userId}:${budgetId}"
    }
    
    /**
     * Generate cache key for budget utilization
     */
    fun budgetUtilizationKey(userId: UUID, budgetId: UUID): String {
        return "budget:utilization:${userId}:${budgetId}"
    }
    
    /**
     * Generate cache key for analytics data
     */
    fun analyticsKey(userId: UUID, analysisType: String, params: Map<String, Any> = emptyMap()): String {
        val paramString = params.entries
            .sortedBy { it.key }
            .joinToString(":") { "${it.key}=${it.value}" }
        
        return if (paramString.isNotBlank()) {
            "analytics:${userId}:${analysisType}:$paramString"
        } else {
            "analytics:${userId}:${analysisType}"
        }
    }
    
    /**
     * Generate pattern for cache key deletion
     */
    fun userPattern(userId: UUID): String {
        return "user:${userId}:*"
    }
    
    /**
     * Generate pattern for transaction cache deletion
     */
    fun transactionPattern(userId: UUID): String {
        return "transaction*:${userId}:*"
    }
    
    /**
     * Generate pattern for budget cache deletion
     */
    fun budgetPattern(userId: UUID): String {
        return "budget*:${userId}:*"
    }
    
    /**
     * Generate pattern for analytics cache deletion
     */
    fun analyticsPattern(userId: UUID): String {
        return "analytics:${userId}:*"
    }
}

/**
 * Cache statistics for monitoring
 */
@Component
class CacheStatistics(
    private val cacheManager: CacheManager
) {
    
    private val logger = org.slf4j.LoggerFactory.getLogger(CacheStatistics::class.java)
    
    /**
     * Get cache statistics for all caches
     */
    fun getAllCacheStats(): Map<String, CacheStats> {
        return cacheManager.cacheNames.associateWith { cacheName ->
            getCacheStats(cacheName)
        }
    }
    
    /**
     * Get statistics for a specific cache
     */
    fun getCacheStats(cacheName: String): CacheStats {
        val cache = cacheManager.getCache(cacheName)
        
        return if (cache != null) {
            try {
                val nativeCache = cache.nativeCache as org.springframework.data.redis.cache.RedisCache
                // You can implement more detailed stats here if needed
                CacheStats(
                    name = cacheName,
                    size = 0, // Redis doesn't easily provide size
                    hitRate = 0.0 // Would need custom implementation
                )
            } catch (e: Exception) {
                logger.warn("Could not get stats for cache: $cacheName", e)
                CacheStats(name = cacheName, size = 0, hitRate = 0.0)
            }
        } else {
            CacheStats(name = cacheName, size = 0, hitRate = 0.0)
        }
    }
    
    /**
     * Clear all caches
     */
    fun clearAllCaches() {
        cacheManager.cacheNames.forEach { cacheName ->
            cacheManager.getCache(cacheName)?.clear()
        }
        logger.info("Cleared all caches")
    }
    
    /**
     * Clear specific cache
     */
    fun clearCache(cacheName: String) {
        cacheManager.getCache(cacheName)?.clear()
        logger.info("Cleared cache: $cacheName")
    }
}

/**
 * Cache statistics data class
 */
data class CacheStats(
    val name: String,
    val size: Long,
    val hitRate: Double
)