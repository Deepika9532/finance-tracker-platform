package com.example.financeapp.infrastructure.config

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.jpa.repository.config.EnableJpaAuditing
import org.springframework.data.jpa.repository.config.EnableJpaRepositories
import org.springframework.orm.jpa.JpaTransactionManager
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.annotation.EnableTransactionManagement
import javax.sql.DataSource

/**
 * Database Configuration
 * Configures data source, JPA, and transaction management
 */
@Configuration
@EnableJpaRepositories(basePackages = ["com.example.financeapp.data.repository"])
@EnableJpaAuditing
@EnableTransactionManagement
class DatabaseConfig {
    
    @Value("\${spring.datasource.url}")
    private lateinit var dbUrl: String
    
    @Value("\${spring.datasource.username}")
    private lateinit var dbUsername: String
    
    @Value("\${spring.datasource.password}")
    private lateinit var dbPassword: String
    
    @Value("\${spring.datasource.driver-class-name}")
    private lateinit var driverClassName: String
    
    @Value("\${spring.jpa.hibernate.ddl-auto:update}")
    private lateinit var ddlAuto: String
    
    @Value("\${spring.jpa.show-sql:false}")
    private var showSql: Boolean = false
    
    @Value("\${spring.jpa.properties.hibernate.format_sql:false}")
    private var formatSql: Boolean = false
    
    @Value("\${spring.datasource.hikari.maximum-pool-size:10}")
    private var maximumPoolSize: Int = 10
    
    @Value("\${spring.datasource.hikari.minimum-idle:5}")
    private var minimumIdle: Int = 5
    
    @Value("\${spring.datasource.hikari.connection-timeout:30000}")
    private var connectionTimeout: Long = 30000
    
    @Value("\${spring.datasource.hikari.idle-timeout:600000}")
    private var idleTimeout: Long = 600000
    
    @Value("\${spring.datasource.hikari.max-lifetime:1800000}")
    private var maxLifetime: Long = 1800000
    
    /**
     * Configure HikariCP data source
     */
    @Bean
    fun dataSource(): DataSource {
        val hikariConfig = HikariConfig().apply {
            jdbcUrl = dbUrl
            username = dbUsername
            password = dbPassword
            driverClassName = this@DatabaseConfig.driverClassName
            
            // Connection pool settings
            maximumPoolSize = this@DatabaseConfig.maximumPoolSize
            minimumIdle = this@DatabaseConfig.minimumIdle
            connectionTimeout = this@DatabaseConfig.connectionTimeout
            idleTimeout = this@DatabaseConfig.idleTimeout
            maxLifetime = this@DatabaseConfig.maxLifetime
            
            // Performance settings
            isAutoCommit = true
            connectionTestQuery = "SELECT 1"
            poolName = "FinanceAppHikariPool"
            
            // Additional properties
            addDataSourceProperty("cachePrepStmts", "true")
            addDataSourceProperty("prepStmtCacheSize", "250")
            addDataSourceProperty("prepStmtCacheSqlLimit", "2048")
            addDataSourceProperty("useServerPrepStmts", "true")
        }
        
        return HikariDataSource(hikariConfig)
    }
    
    /**
     * Configure JPA Entity Manager Factory
     */
    @Bean
    fun entityManagerFactory(): LocalContainerEntityManagerFactoryBean {
        val vendorAdapter = HibernateJpaVendorAdapter()
        
        val factory = LocalContainerEntityManagerFactoryBean()
        factory.dataSource = dataSource()
        factory.setPackagesToScan("com.example.financeapp.data.entity")
        factory.jpaVendorAdapter = vendorAdapter
        factory.setJpaPropertyMap(hibernateProperties())
        
        return factory
    }
    
    /**
     * Configure Hibernate properties
     */
    private fun hibernateProperties(): Map<String, Any> {
        return mapOf(
            "hibernate.hbm2ddl.auto" to ddlAuto,
            "hibernate.show_sql" to showSql,
            "hibernate.format_sql" to formatSql,
            "hibernate.dialect" to "org.hibernate.dialect.PostgreSQLDialect",
            "hibernate.default_schema" to "public",
            "hibernate.jdbc.batch_size" to 20,
            "hibernate.order_inserts" to true,
            "hibernate.order_updates" to true,
            "hibernate.jdbc.batch_versioned_data" to true,
            "hibernate.connection.provider_disables_autocommit" to true,
            "hibernate.query.in_clause_parameter_padding" to true,
            "hibernate.query.fail_on_pagination_over_collection_fetch" to true,
            "hibernate.query.plan_cache_max_size" to 2048,
            "hibernate.query.plan_parameter_metadata_max_size" to 128
        )
    }
    
    /**
     * Configure transaction manager
     */
    @Bean
    fun transactionManager(): PlatformTransactionManager {
        val transactionManager = JpaTransactionManager()
        transactionManager.entityManagerFactory = entityManagerFactory().`object`
        return transactionManager
    }
}