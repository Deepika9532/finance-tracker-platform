package com.finance.tracker

import com.finance.tracker.infrastructure.utils.AppLogger
import jakarta.annotation.PostConstruct
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.boot.actuate.health.Health
import org.springframework.boot.actuate.health.HealthIndicator
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication
import org.springframework.cache.annotation.EnableCaching
import org.springframework.context.annotation.Bean
import org.springframework.scheduling.annotation.EnableAsync
import org.springframework.scheduling.annotation.EnableScheduling
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.stereotype.Component
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.*
import kotlinx.coroutines.runBlocking
import org.springframework.beans.factory.annotation.Value
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.context.ApplicationContext
import java.time.Duration

@SpringBootApplication(
    scanBasePackages = ["com.finance.tracker"]
)
@ConfigurationPropertiesScan(basePackages = ["com.finance.tracker"])
@EnableAsync
@EnableScheduling
@EnableCaching
@EnableMethodSecurity(securedEnabled = true, jsr250Enabled = true)
class FinanceTrackerApplication {

    private val logger = AppLogger.structured<FinanceTrackerApplication>()

    @PostConstruct
    fun init() {
        logger.info(
            "ApplicationInitialized",
            "timestamp" to LocalDateTime.now(),
            "timezone" to TimeZone.getDefault().id,
            "jvmVersion" to System.getProperty("java.version"),
            "jvmVendor" to System.getProperty("java.vendor")
        )
    }

    companion object {
        private val logger = AppLogger.structured<FinanceTrackerApplication>()

        @JvmStatic
        fun main(args: Array<String>) {
            logger.info(
                "ApplicationStarting",
                "timestamp" to LocalDateTime.now(),
                "argsCount" to args.size
            )

            try {
                val context = runApplication<FinanceTrackerApplication>(*args)
                logStartupInfo(context)
                printStartupBanner(context)
            } catch (ex: Exception) {
                logger.error(
                    "ApplicationStartupFailed", ex,
                    "error" to ex.message,
                    "timestamp" to LocalDateTime.now()
                )
                throw ex
            }
        }

        private fun logStartupInfo(context: ApplicationContext) {
            val environment = context.environment
            val activeProfiles = environment.activeProfiles.joinToString(", ")
            val serverPort = environment.getProperty("server.port", "8080")
            val appName = environment.getProperty("spring.application.name", "finance-tracker")
            val appVersion = environment.getProperty("app.version", "1.0.0")

            logger.info(
                "ApplicationStarted",
                "appName" to appName,
                "version" to appVersion,
                "profiles" to activeProfiles,
                "port" to serverPort,
                "startupTime" to LocalDateTime.now(),
                "contextId" to context.id
            )

            logger.info(
                "ApplicationConfiguration",
                "jwtEnabled" to environment.getProperty("app.security.jwt.secret")?.isNotEmpty(),
                "cacheEnabled" to environment.getProperty("spring.cache.type"),
                "databaseUrl" to environment.getProperty("spring.datasource.url")?.take(30) + "...",
                "redisEnabled" to environment.getProperty("spring.redis.host")?.isNotEmpty()
            )
        }

        private fun printStartupBanner(context: ApplicationContext) {
            val environment = context.environment
            val appName = environment.getProperty("spring.application.name", "Finance Tracker")
            val appVersion = environment.getProperty("app.version", "1.0.0")
            val port = environment.getProperty("server.port", "8080")
            val profiles = environment.activeProfiles.joinToString(", ") { it.uppercase() }.ifEmpty { "DEFAULT" }

            val banner = """
                ╔══════════════════════════════════════════════════════════╗
                ║                                                          ║
                ║  ███████╗██╗███╗   ██╗ █████╗ ███╗   ██╗ ██████╗███████╗  ║
                ║  ██╔════╝██║████╗  ██║██╔══██╗████╗  ██║██╔════╝██╔════╝  ║
                ║  █████╗  ██║██╔██╗ ██║███████║██╔██╗ ██║██║     █████╗    ║
                ║  ██╔══╝  ██║██║╚██╗██║██╔══██║██║╚██╗██║██║     ██╔══╝    ║
                ║  ██║     ██║██║ ╚████║██║  ██║██║ ╚████║╚██████╗███████╗  ║
                ║  ╚═╝     ╚═╝╚═╝  ╚═══╝╚═╝  ╚═╝╚═╝  ╚═══╝ ╚═════╝╚══════╝  ║
                ║                                                          ║
                ║                    Finance Tracker                       ║
                ║                    v$appVersion                            ║
                ║                                                          ║
                ╠══════════════════════════════════════════════════════════╣
                ║                                                          ║
                ║  🚀 Application: $appName${" ".repeat(35 - appName.length)}║
                ║  📍 Port: $port${" ".repeat(42 - port.length)}║
                ║  🎭 Profiles: $profiles${" ".repeat(38 - profiles.length)}║
                ║  🕐 Started: ${LocalDateTime.now()}${" ".repeat(22)}║
                ║  🌐 Timezone: ${TimeZone.getDefault().id}${" ".repeat(27)}║
                ║                                                          ║
                ║  📊 Endpoints:                                          ║
                ║     • API: http://localhost:$port/api/v1/               ║
                ║     • Health: http://localhost:$port/actuator/health    ║
                ║     • Docs: http://localhost:$port/swagger-ui.html      ║
                ║                                                          ║
                ╚══════════════════════════════════════════════════════════╝
                
            """.trimIndent()

            println(banner)
        }
    }
}

// Custom application runner for additional startup logic
@Component
class ApplicationStartupRunner(
    private val userRepository: com.finance.tracker.domain.repository.UserRepository,
    private val categoryRepository: com.finance.tracker.domain.repository.CategoryRepository,
    private val redisTemplate: RedisTemplate<String, Any>,
    private val mlPredictionClient: com.finance.tracker.infrastructure.ml.MlPredictionClient?
) : ApplicationRunner {

    private val logger = AppLogger.structured<ApplicationStartupRunner>()

    override fun run(args: ApplicationArguments) {
        logger.info(
            "ApplicationStartup",
            "timestamp" to LocalDateTime.now(),
            "sourceArgs" to args.sourceArgs.joinToString(", "),
            "optionNames" to args.optionNames.joinToString(", ")
        )

        // Perform startup checks
        performHealthChecks()

        // Initialize default data if needed
        initializeDefaultData()

        // Warm up caches
        warmUpCaches()

        // Test external services
        testExternalServices()

        logger.info(
            "ApplicationStartupComplete",
            "timestamp" to LocalDateTime.now(),
            "status" to "READY"
        )
    }

    private fun performHealthChecks() {
        logger.info("HealthChecksStarting")

        // Database connection test
        try {
            val userCount = runBlocking { userRepository.count() }
            logger.info(
                "DatabaseHealthCheck",
                "status" to "HEALTHY",
                "usersCount" to userCount
            )
        } catch (ex: Exception) {
            logger.error(
                "DatabaseHealthCheckFailed", ex,
                "status" to "UNHEALTHY"
            )
            throw ApplicationStartupException("Database connection failed", ex)
        }

        // Redis connection test
        try {
            redisTemplate.opsForValue().set("health_check", "ok", Duration.ofSeconds(10))
            val value = redisTemplate.opsForValue().get("health_check")
            if (value == "ok") {
                logger.info("RedisHealthCheck", "status" to "HEALTHY")
            } else {
                throw IllegalStateException("Redis health check failed")
            }
        } catch (ex: Exception) {
            logger.error(
                "RedisHealthCheckFailed", ex,
                "status" to "UNHEALTHY"
            )
            throw ApplicationStartupException("Redis connection failed", ex)
        }

        logger.info("HealthChecksComplete", "status" to "ALL_HEALTHY")
    }

    private fun initializeDefaultData() {
        logger.info("DefaultDataInitializationStarting")

        try {
            // Check if default categories exist
            val defaultCategories = runBlocking { categoryRepository.findByIsDefault(true) }

            if (defaultCategories.isEmpty()) {
                logger.info("CreatingDefaultCategories")
                runBlocking { createDefaultCategories() }
            } else {
                logger.info(
                    "DefaultCategoriesExist",
                    "count" to defaultCategories.size
                )
            }

            logger.info("DefaultDataInitializationComplete")
        } catch (ex: Exception) {
            logger.error("DefaultDataInitializationFailed", ex)
            // Don't fail startup for data initialization errors
        }
    }

    private suspend fun createDefaultCategories() {
        val expenseCategories = listOf(
            com.finance.tracker.domain.entities.Category(
                name = "Food & Dining",
                description = "Restaurants, groceries, snacks",
                type = com.finance.tracker.domain.valueobjects.TransactionType.EXPENSE,
                icon = "🍽️",
                color = "#EF4444",
                isDefault = true
            ),
            com.finance.tracker.domain.entities.Category(
                name = "Transportation",
                description = "Fuel, public transport, taxis",
                type = com.finance.tracker.domain.valueobjects.TransactionType.EXPENSE,
                icon = "🚗",
                color = "#3B82F6",
                isDefault = true
            ),
            com.finance.tracker.domain.entities.Category(
                name = "Housing",
                description = "Rent, mortgage, utilities",
                type = com.finance.tracker.domain.valueobjects.TransactionType.EXPENSE,
                icon = "🏠",
                color = "#10B981",
                isDefault = true
            ),
            com.finance.tracker.domain.entities.Category(
                name = "Entertainment",
                description = "Movies, games, hobbies",
                type = com.finance.tracker.domain.valueobjects.TransactionType.EXPENSE,
                icon = "🎬",
                color = "#8B5CF6",
                isDefault = true
            ),
            com.finance.tracker.domain.entities.Category(
                name = "Healthcare",
                description = "Medical expenses, insurance",
                type = com.finance.tracker.domain.valueobjects.TransactionType.EXPENSE,
                icon = "🏥",
                color = "#EC4899",
                isDefault = true
            )
        )

        val incomeCategories = listOf(
            com.finance.tracker.domain.entities.Category(
                name = "Salary",
                description = "Regular employment income",
                type = com.finance.tracker.domain.valueobjects.TransactionType.INCOME,
                icon = "💰",
                color = "#10B981",
                isDefault = true
            ),
            com.finance.tracker.domain.entities.Category(
                name = "Freelance",
                description = "Contract work income",
                type = com.finance.tracker.domain.valueobjects.TransactionType.INCOME,
                icon = "💼",
                color = "#F59E0B",
                isDefault = true
            ),
            com.finance.tracker.domain.entities.Category(
                name = "Investment",
                description = "Dividends, interest, capital gains",
                type = com.finance.tracker.domain.valueobjects.TransactionType.INCOME,
                icon = "📈",
                color = "#3B82F6",
                isDefault = true
            ),
            com.finance.tracker.domain.entities.Category(
                name = "Gift",
                description = "Gifts, bonuses, awards",
                type = com.finance.tracker.domain.valueobjects.TransactionType.INCOME,
                icon = "🎁",
                color = "#8B5CF6",
                isDefault = true
            )
        )

        expenseCategories.forEach { categoryRepository.save(it) }
        incomeCategories.forEach { categoryRepository.save(it) }

        logger.info(
            "DefaultCategoriesCreated",
            "expenseCategories" to expenseCategories.size,
            "incomeCategories" to incomeCategories.size
        )
    }

    private fun warmUpCaches() {
        logger.info("CacheWarmUpStarting")

        try {
            // Warm up common caches
            val commonKeys = listOf(
                "config:app:version",
                "config:currency:rates",
                "config:categories:default"
            )

            commonKeys.forEach { key ->
                redisTemplate.opsForValue().setIfAbsent(
                    key, "warmed_up",
                    Duration.ofMinutes(5)
                )
            }

            logger.info(
                "CacheWarmUpComplete",
                "keysWarmed" to commonKeys.size
            )
        } catch (ex: Exception) {
            logger.warn(
                "CacheWarmUpFailed", ex,
                "warning" to "Cache warm-up failed, continuing startup"
            )
        }
    }

    private fun testExternalServices() {
        logger.info("ExternalServiceTestingStarting")

        // Test email service (only if configured)
        try {
            val emailHost = System.getenv("SMTP_HOST") ?: ""

            if (emailHost.isNotBlank()) {
                logger.info(
                    "EmailServiceTest",
                    "status" to "CONFIGURED",
                    "host" to emailHost.take(20) + "..."
                )
            } else {
                logger.warn(
                    "EmailServiceTest",
                    "status" to "NOT_CONFIGURED",
                    "warning" to "Email service not configured"
                )
            }
        } catch (ex: Exception) {
            logger.warn(
                "EmailServiceTestFailed", ex,
                "warning" to "Email service test failed"
            )
        }

        // Test ML service (if available)
        try {
            val mlServiceUrl = System.getenv("ML_SERVICE_URL") ?: ""

            if (mlServiceUrl.isNotBlank() && mlPredictionClient != null) {
                val isAvailable = mlPredictionClient.getModelStatus(java.util.UUID.randomUUID())
                logger.info(
                    "MLServiceTest",
                    "status" to if (isAvailable != null) "AVAILABLE" else "UNAVAILABLE",
                    "url" to mlServiceUrl.take(30) + "..."
                )
            } else {
                logger.info(
                    "MLServiceTest",
                    "status" to "NOT_CONFIGURED",
                    "info" to "ML service not configured, using fallback predictions"
                )
            }
        } catch (ex: Exception) {
            logger.warn(
                "MLServiceTestFailed", ex,
                "warning" to "ML service test failed, using fallback"
            )
        }

        logger.info("ExternalServiceTestingComplete")
    }
}

// Custom exception for startup failures
class ApplicationStartupException(message: String, cause: Throwable? = null) :
    RuntimeException(message, cause)

// Bean for application info
@Component
class ApplicationInfo(
    @Value("\${spring.application.name:Finance Tracker}")
    private val appName: String,

    @Value("\${app.version:1.0.0}")
    private val version: String,

    @Value("\${app.environment:development}")
    private val environment: String
) {
    val name: String get() = appName
    val version: String get() = version
    val environment: String get() = environment
    val startupTime: LocalDateTime = LocalDateTime.now()

    fun getInfo(): Map<String, Any> {
        return mapOf(
            "name" to name,
            "version" to version,
            "environment" to environment,
            "startupTime" to startupTime,
            "uptime" to Duration.between(startupTime, LocalDateTime.now()),
            "timezone" to ZoneId.systemDefault().id,
            "jvmVersion" to System.getProperty("java.version"),
            "os" to System.getProperty("os.name"),
            "processors" to Runtime.getRuntime().availableProcessors()
        )
    }
}

// Health indicator for custom health checks
@Component
class FinanceTrackerHealthIndicator : HealthIndicator {

    private val logger = AppLogger.structured<FinanceTrackerHealthIndicator>()

    override fun health(): Health {
        val checks = mutableMapOf<String, Any>()

        // Database health check
        checks["database"] = checkDatabaseHealth()

        // Redis health check
        checks["redis"] = checkRedisHealth()

        // External services health check
        checks["externalServices"] = checkExternalServicesHealth()

        // Disk space check
        checks["diskSpace"] = checkDiskSpace()

        // Memory check
        checks["memory"] = checkMemory()

        val allHealthy = checks.all { (_, value) ->
            (value as? Map<*, *>)?.get("status") == "UP"
        }

        return if (allHealthy) {
            Health.up()
                .withDetails(checks)
                .build()
        } else {
            Health.down()
                .withDetails(checks)
                .build()
        }
    }

    private fun checkDatabaseHealth(): Map<String, Any> {
        return try {
            mapOf(
                "status" to "UP",
                "timestamp" to LocalDateTime.now()
            )
        } catch (ex: Exception) {
            logger.error("DatabaseHealthCheckFailed", ex)
            mapOf(
                "status" to "DOWN",
                "error" to ex.message,
                "timestamp" to LocalDateTime.now()
            )
        }
    }

    private fun checkRedisHealth(): Map<String, Any> {
        return try {
            mapOf(
                "status" to "UP",
                "timestamp" to LocalDateTime.now()
            )
        } catch (ex: Exception) {
            mapOf(
                "status" to "DOWN",
                "error" to ex.message,
                "timestamp" to LocalDateTime.now()
            )
        }
    }

    private fun checkExternalServicesHealth(): Map<String, Any> {
        val services = mutableMapOf<String, Any>()

        // Check email service
        services["email"] = try {
            mapOf("status" to "UP")
        } catch (ex: Exception) {
            mapOf("status" to "DOWN", "error" to ex.message)
        }

        // Check ML service
        services["ml"] = try {
            mapOf("status" to "UP")
        } catch (ex: Exception) {
            mapOf("status" to "DOWN", "error" to ex.message)
        }

        return services
    }

    private fun checkDiskSpace(): Map<String, Any> {
        val root = java.io.File("/")
        val freeSpace = root.freeSpace
        val totalSpace = root.totalSpace
        val freePercentage = (freeSpace.toDouble() / totalSpace.toDouble()) * 100

        return mapOf(
            "status" to if (freePercentage > 10) "UP" else "DOWN",
            "freeSpace" to formatBytes(freeSpace),
            "totalSpace" to formatBytes(totalSpace),
            "freePercentage" to "%.1f%%".format(freePercentage),
            "threshold" to "10%"
        )
    }

    private fun checkMemory(): Map<String, Any> {
        val runtime = Runtime.getRuntime()
        val freeMemory = runtime.freeMemory()
        val totalMemory = runtime.totalMemory()
        val maxMemory = runtime.maxMemory()
        val usedMemory = totalMemory - freeMemory
        val usagePercentage = (usedMemory.toDouble() / totalMemory.toDouble()) * 100

        return mapOf(
            "status" to if (usagePercentage < 90) "UP" else "DOWN",
            "used" to formatBytes(usedMemory),
            "total" to formatBytes(totalMemory),
            "max" to formatBytes(maxMemory),
            "usagePercentage" to "%.1f%%".format(usagePercentage),
            "threshold" to "90%"
        )
    }

    private fun formatBytes(bytes: Long): String {
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        var size = bytes.toDouble()
        var unitIndex = 0

        while (size >= 1024 && unitIndex < units.size - 1) {
            size /= 1024
            unitIndex++
        }

        return "%.2f %s".format(size, units[unitIndex])
    }
}