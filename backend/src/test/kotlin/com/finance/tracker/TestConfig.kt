// test/kotlin/com/finance/tracker/TestConfig.kt
package com.finance.tracker

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder

@TestConfiguration
class TestConfig {
    
    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()
    
    @Bean
    fun testProperties(): Map<String, String> = mapOf(
        "app.jwt.secret" to "test-secret-key-that-is-very-long-for-security",
        "app.jwt.expiration" to "86400000",
        "spring.datasource.url" to "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name" to "org.h2.Driver"
    )
}