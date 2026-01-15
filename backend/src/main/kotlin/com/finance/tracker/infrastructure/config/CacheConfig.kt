package com.example.financeapp.infrastructure.config

import org.springframework.cache.CacheManager
import org.springframework.cache.annotation.EnableCaching
import org.springframework.cache.concurrent.ConcurrentMapCache
import org.springframework.cache.support.SimpleCacheManager
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.beans.factory.annotation.Value
import java.time.Duration

/**
 * Cache Configuration
 * Configures caching strategy for the application
 */
@Configuration
@EnableCaching
class CacheConfig {
    
    @Value("\${app.cache.enabled:true}")
    private var cacheEnabled: Boolean = true
    
    companion object {
        // Cache names
        const val USERS_CACHE = "users"
        const val CATEGORIES_CACHE = "categories"
        const val BUDGETS_CACHE = "budgets"
        const val TRANSACTIONS_CACHE = "transactions"
        const val ANALYTICS_CACHE = "analytics"
    }
    
    /**
     * Configure cache manager
     * Using SimpleCacheManager with ConcurrentMapCache for simplicity
     * For production, consider using Redis or Caffeine
     */
    @Bean
    fun cacheManager(): CacheManager {
        val cacheManager = SimpleCacheManager()
        
        if (cacheEnabled) {
            cacheManager.setCaches(
                listOf(
                    ConcurrentMapCache(USERS_CACHE),
                    ConcurrentMapCache(CATEGORIES_CACHE),
                    ConcurrentMapCache(BUDGETS_CACHE),
                    ConcurrentMapCache(TRANSACTIONS_CACHE),
                    ConcurrentMapCache(ANALYTICS_CACHE)
                )
            )
        } else {
            cacheManager.setCaches(emptyList())
        }
        
        return cacheManager
    }
}

/**
 * Redis Cache Configuration (Optional - Uncomment to use Redis)
 * Requires: spring-boot-starter-data-redis dependency
 */
/*
@Configuration
@EnableCaching
class RedisCacheConfig {
    
    @Value("\${spring.redis.host:localhost}")
    private lateinit var redisHost: String
    
    @Value("\${spring.redis.port:6379}")
    private var redisPort: Int = 6379
    
    @Value("\${spring.redis.password:}")
    private lateinit var redisPassword: String
    
    @Value("\${spring.cache.redis.time-to-live:3600000}")
    private var ttl: Long = 3600000 // 1 hour
    
    @Bean
    fun redisConnectionFactory(): RedisConnectionFactory {
        val config = RedisStandaloneConfiguration().apply {
            hostName = redisHost
            port = redisPort
            if (redisPassword.isNotBlank()) {
                setPassword(redisPassword)
            }
        }
        
        return LettuceConnectionFactory(config)
    }
    
    @Bean
    fun cacheManager(redisConnectionFactory: RedisConnectionFactory): CacheManager {
        val config = RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofMillis(ttl))
            .serializeKeysWith(
                RedisSerializationContext.SerializationPair.fromSerializer(
                    StringRedisSerializer()
                )
            )
            .serializeValuesWith(
                RedisSerializationContext.SerializationPair.fromSerializer(
                    GenericJackson2JsonRedisSerializer()
                )
            )
            .disableCachingNullValues()
        
        val cacheConfigurations = mapOf(
            CacheConfig.USERS_CACHE to config.entryTtl(Duration.ofMinutes(30)),
            CacheConfig.CATEGORIES_CACHE to config.entryTtl(Duration.ofHours(1)),
            CacheConfig.BUDGETS_CACHE to config.entryTtl(Duration.ofMinutes(15)),
            CacheConfig.TRANSACTIONS_CACHE to config.entryTtl(Duration.ofMinutes(10)),
            CacheConfig.ANALYTICS_CACHE to config.entryTtl(Duration.ofMinutes(5))
        )
        
        return RedisCacheManager.builder(redisConnectionFactory)
            .cacheDefaults(config)
            .withInitialCacheConfigurations(cacheConfigurations)
            .build()
    }
    
    @Bean
    fun redisTemplate(redisConnectionFactory: RedisConnectionFactory): RedisTemplate<String, Any> {
        val template = RedisTemplate<String, Any>()
        template.connectionFactory = redisConnectionFactory
        template.keySerializer = StringRedisSerializer()
        template.valueSerializer = GenericJackson2JsonRedisSerializer()
        template.hashKeySerializer = StringRedisSerializer()
        template.hashValueSerializer = GenericJackson2JsonRedisSerializer()
        template.afterPropertiesSet()
        return template
    }
}
*/

/**
 * Caffeine Cache Configuration (Optional - Uncomment to use Caffeine)
 * Requires: spring-boot-starter-cache and caffeine dependencies
 */
/*
@Configuration
@EnableCaching
class CaffeineCacheConfig {
    
    @Bean
    fun cacheManager(): CacheManager {
        val cacheManager = CaffeineCacheManager()
        cacheManager.setCacheNames(
            listOf(
                CacheConfig.USERS_CACHE,
                CacheConfig.CATEGORIES_CACHE,
                CacheConfig.BUDGETS_CACHE,
                CacheConfig.TRANSACTIONS_CACHE,
                CacheConfig.ANALYTICS_CACHE
            )
        )
        cacheManager.setCaffeine(caffeineCacheBuilder())
        return cacheManager
    }
    
    private fun caffeineCacheBuilder(): Caffeine<Any, Any> {
        return Caffeine.newBuilder()
            .initialCapacity(100)
            .maximumSize(1000)
            .expireAfterWrite(Duration.ofMinutes(30))
            .recordStats()
    }
}
*/