package com.finance.tracker.infrastructure.config

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.data.jpa.repository.config.EnableJpaRepositories
import javax.sql.DataSource

@Configuration
@EnableJpaRepositories
class DatabaseConfig {

    @Value("\${spring.datasource.url:#{systemEnvironment['SPRING_DATASOURCE_URL'] ?: 'jdbc:postgresql://localhost:5432/finance_tracker'}}")
    private lateinit var dbUrl: String

    @Value("\${spring.datasource.username:#{systemEnvironment['SPRING_DATASOURCE_USERNAME'] ?: 'postgres'}}")
    private lateinit var dbUsername: String

    @Value("\${spring.datasource.password:#{systemEnvironment['SPRING_DATASOURCE_PASSWORD'] ?: 'postgres'}}")
    private lateinit var dbPassword: String

    @Bean
    @Primary
    fun dataSource(): DataSource {
        val config = HikariConfig().apply {
            jdbcUrl = dbUrl
            username = dbUsername
            password = dbPassword
            driverClassName = "org.postgresql.Driver"
            
            // Pool settings
            maximumPoolSize = 20
            minimumIdle = 5
            idleTimeout = 300000
            maxLifetime = 1200000
            connectionTimeout = 30000
            
            // Validation settings
            connectionTestQuery = "SELECT 1"
            validationTimeout = 5000
            
            // Performance settings
            leakDetectionThreshold = 60000
            poolName = "finance-tracker-db-pool"
        }
        
        return HikariDataSource(config)
    }
}