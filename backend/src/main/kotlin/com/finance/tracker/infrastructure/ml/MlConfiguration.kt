// src/main/kotlin/com/finance/tracker/infrastructure/ml/MlConfiguration.kt
package com.finance.tracker.infrastructure.ml

import io.netty.channel.ChannelOption
import io.netty.handler.timeout.ReadTimeoutHandler
import io.netty.handler.timeout.WriteTimeoutHandler
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.client.reactive.ReactorClientHttpConnector
import org.springframework.web.reactive.function.client.ExchangeStrategies
import org.springframework.web.reactive.function.client.WebClient
import reactor.netty.http.client.HttpClient
import reactor.netty.resources.ConnectionProvider
import java.time.Duration
import java.util.concurrent.TimeUnit

/**
 * Configuration for ML service integration
 */
@Configuration
class MlConfiguration {
    
    @Value("\${ml.service.base-url:http://localhost:5000}")
    private lateinit var mlServiceBaseUrl: String
    
    @Value("\${ml.service.connection-timeout:5000}")
    private var connectionTimeout: Int = 5000
    
    @Value("\${ml.service.read-timeout:30000}")
    private var readTimeout: Int = 30000
    
    @Value("\${ml.service.write-timeout:30000}")
    private var writeTimeout: Int = 30000
    
    @Value("\${ml.service.max-connections:100}")
    private var maxConnections: Int = 100
    
    @Value("\${ml.service.max-pending-acquires:1000}")
    private var maxPendingAcquires: Int = 1000
    
    /**
     * Configure WebClient for ML service communication
     */
    @Bean
    fun mlWebClient(): WebClient.Builder {
        // Configure connection provider
        val connectionProvider = ConnectionProvider.builder("ml-service-pool")
            .maxConnections(maxConnections)
            .pendingAcquireMaxCount(maxPendingAcquires)
            .pendingAcquireTimeout(Duration.ofMillis(connectionTimeout.toLong()))
            .maxIdleTime(Duration.ofSeconds(60))
            .maxLifeTime(Duration.ofMinutes(10))
            .build()
        
        // Configure HTTP client
        val httpClient = HttpClient.create(connectionProvider)
            .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, connectionTimeout)
            .responseTimeout(Duration.ofMillis(readTimeout.toLong()))
            .doOnConnected { conn ->
                conn.addHandlerLast(ReadTimeoutHandler(readTimeout.toLong(), TimeUnit.MILLISECONDS))
                conn.addHandlerLast(WriteTimeoutHandler(writeTimeout.toLong(), TimeUnit.MILLISECONDS))
            }
        
        // Configure exchange strategies for larger payloads
        val exchangeStrategies = ExchangeStrategies.builder()
            .codecs { configurer ->
                configurer.defaultCodecs().maxInMemorySize(16 * 1024 * 1024) // 16MB
            }
            .build()
        
        return WebClient.builder()
            .clientConnector(ReactorClientHttpConnector(httpClient))
            .exchangeStrategies(exchangeStrategies)
    }
}

/**
 * ML service properties
 */
@Configuration
class MlServiceProperties(
    @Value("\${ml.service.enabled:true}")
    val enabled: Boolean = true,
    
    @Value("\${ml.service.fallback.enabled:true}")
    val fallbackEnabled: Boolean = true,
    
    @Value("\${ml.service.retry.max-attempts:3}")
    val maxRetryAttempts: Int = 3,
    
    @Value("\${ml.service.retry.delay-ms:1000}")
    val retryDelayMs: Long = 1000,
    
    @Value("\${ml.service.cache.enabled:true}")
    val cacheEnabled: Boolean = true,
    
    @Value("\${ml.service.cache.ttl-minutes:60}")
    val cacheTtlMinutes: Long = 60,
    
    @Value("\${ml.service.batch.max-size:100}")
    val maxBatchSize: Int = 100,
    
    @Value("\${ml.service.features.anomaly-detection:true}")
    val anomalyDetectionEnabled: Boolean = true,
    
    @Value("\${ml.service.features.time-series:true}")
    val timeSeriesEnabled: Boolean = true,
    
    @Value("\${ml.service.features.custom-models:true}")
    val customModelsEnabled: Boolean = true
)

/**
 * ML service health indicator
 */
@Component
class MlServiceHealthIndicator(
    private val mlClient: MlPredictionClient,
    private val mlProperties: MlServiceProperties
) : org.springframework.boot.actuate.health.HealthIndicator {
    
    override fun health(): org.springframework.boot.actuate.health.Health {
        if (!mlProperties.enabled) {
            return org.springframework.boot.actuate.health.Health.unknown()
                .withDetail("status", "disabled")
                .build()
        }
        
        return try {
            val isHealthy = kotlinx.coroutines.runBlocking {
                mlClient.healthCheck()
            }
            
            if (isHealthy) {
                org.springframework.boot.actuate.health.Health.up()
                    .withDetail("service", "available")
                    .build()
            } else {
                org.springframework.boot.actuate.health.Health.down()
                    .withDetail("service", "unavailable")
                    .build()
            }
        } catch (e: Exception) {
            org.springframework.boot.actuate.health.Health.down()
                .withDetail("error", e.message)
                .build()
        }
    }
}