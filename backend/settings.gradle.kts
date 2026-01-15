// settings.gradle.kts

pluginManagement {
    // Define versions directly inside pluginManagement
    val springBootVersion = "3.2.0"
    val kotlinVersion = "1.9.20"
    val flywayVersion = "9.22.3"

    plugins {
        kotlin("jvm") version kotlinVersion
        kotlin("plugin.spring") version kotlinVersion
        kotlin("plugin.jpa") version kotlinVersion
        kotlin("kapt") version kotlinVersion
        id("org.springframework.boot") version springBootVersion
        id("io.spring.dependency-management") version "1.1.4"
        id("org.flywaydb.flyway") version flywayVersion
    }
}

rootProject.name = "finance-tracker"

// Define versions in 'extra' for use in version catalog and build scripts
extra.set("springBootVersion", "3.2.0")
extra.set("kotlinVersion", "1.9.20")
extra.set("flywayVersion", "9.22.3")

// Create convenient variables for accessing versions
val springBootVersion: String by extra
val kotlinVersion: String by extra
val flywayVersion: String by extra

include(
    "app",
    "domain",
    "infrastructure:repository",
    "infrastructure:security",
    "application",
    "api"
)

dependencyResolutionManagement {
    versionCatalogs {
        create("libs") {
            // Versions
            version("springBoot", springBootVersion)
            version("kotlin", kotlinVersion)
            version("flyway", flywayVersion)

            // Spring Boot
            library("spring-boot-starter-web", "org.springframework.boot", "spring-boot-starter-web").versionRef("springBoot")
            library("spring-boot-starter-data-jpa", "org.springframework.boot", "spring-boot-starter-data-jpa").versionRef("springBoot")
            library("spring-boot-starter-security", "org.springframework.boot", "spring-boot-starter-security").versionRef("springBoot")
            library("spring-boot-starter-validation", "org.springframework.boot", "spring-boot-starter-validation").versionRef("springBoot")
            library("spring-boot-starter-actuator", "org.springframework.boot", "spring-boot-starter-actuator").versionRef("springBoot")
            library("spring-boot-starter-test", "org.springframework.boot", "spring-boot-starter-test").versionRef("springBoot")
            library("spring-boot-starter-mail", "org.springframework.boot", "spring-boot-starter-mail").versionRef("springBoot")
            library("spring-boot-starter-data-redis", "org.springframework.boot", "spring-boot-starter-data-redis").versionRef("springBoot")

            // Database
            library("postgresql", "org.postgresql", "postgresql").version("42.6.0")
            library("flyway-core", "org.flywaydb", "flyway-core").versionRef("flyway")
            library("h2", "com.h2database", "h2").version("2.2.224")

            // Security
            library("jjwt-api", "io.jsonwebtoken", "jjwt-api").version("0.12.3")
            library("jjwt-impl", "io.jsonwebtoken", "jjwt-impl").version("0.12.3")
            library("jjwt-jackson", "io.jsonwebtoken", "jjwt-jackson").version("0.12.3")
            library("bcrypt", "at.favre.lib", "bcrypt").version("0.10.2")

            // Kotlin
            library("kotlin-reflect", "org.jetbrains.kotlin", "kotlin-reflect").versionRef("kotlin")
            library("kotlin-stdlib-jdk8", "org.jetbrains.kotlin", "kotlin-stdlib-jdk8").versionRef("kotlin")

            // Logging
            library("logback-classic", "ch.qos.logback", "logback-classic").version("1.4.11")
            library("logstash-logback-encoder", "net.logstash.logback", "logstash-logback-encoder").version("7.4")

            // API Documentation
            library("springdoc-openapi-starter-webmvc-ui", "org.springdoc", "springdoc-openapi-starter-webmvc-ui").version("2.2.0")

            // Testing
            library("mockito-kotlin", "org.mockito.kotlin", "mockito-kotlin").version("5.1.0")
            library("testcontainers-postgresql", "org.testcontainers", "postgresql").version("1.19.3")
            library("testcontainers-junit-jupiter", "org.testcontainers", "junit-jupiter").version("1.19.3")
            library("wiremock", "com.github.tomakehurst", "wiremock-jre8").version("2.35.0")

            // Utilities
            library("mapstruct", "org.mapstruct", "mapstruct").version("1.5.5.Final")
            library("mapstruct-processor", "org.mapstruct", "mapstruct-processor").version("1.5.5.Final")
            library("apache-commons-lang3", "org.apache.commons", "commons-lang3").version("3.14.0")
            library("guava", "com.google.guava", "guava").version("32.1.3-jre")

            // Email
            library("jakarta-mail", "com.sun.mail", "jakarta.mail").version("2.0.1")

            // Cache
            library("lettuce-core", "io.lettuce", "lettuce-core").version("6.3.0.RELEASE")

            // Messaging
            library("spring-kafka", "org.springframework.kafka", "spring-kafka").version("3.1.0")
            library("kafka-clients", "org.apache.kafka", "kafka-clients").version("3.6.0")

            // Monitoring
            library("micrometer-registry-prometheus", "io.micrometer", "micrometer-registry-prometheus").version("1.12.0")
            library("opentelemetry-api", "io.opentelemetry", "opentelemetry-api").version("1.32.0")

            // File Handling
            library("apache-poi", "org.apache.poi", "poi-ooxml").version("5.2.4")
            library("itext7-core", "com.itextpdf", "itext7-core").version("7.2.5")

            // ML/AI
            library("tensorflow-core-api", "org.tensorflow", "tensorflow-core-api").version("0.5.0")
            library("opencv", "org.openpnp", "opencv").version("4.8.1-1")

            // Bundles
            bundle("spring-web", listOf("spring-boot-starter-web", "spring-boot-starter-validation"))
            bundle("spring-data", listOf("spring-boot-starter-data-jpa", "postgresql", "flyway-core"))
            bundle("spring-security", listOf("spring-boot-starter-security", "jjwt-api", "jjwt-impl", "jjwt-jackson", "bcrypt"))
            bundle("testing", listOf("spring-boot-starter-test", "mockito-kotlin", "testcontainers-postgresql", "testcontainers-junit-jupiter"))
            bundle("monitoring", listOf("spring-boot-starter-actuator", "micrometer-registry-prometheus"))
            bundle("api-docs", listOf("springdoc-openapi-starter-webmvc-ui"))
            bundle("messaging", listOf("spring-kafka", "kafka-clients"))

            // Plugins
            plugin("spring-boot", "org.springframework.boot").versionRef("springBoot")
            plugin("dependency-management", "io.spring.dependency-management").version("1.1.4")
            plugin("kotlin-spring", "org.jetbrains.kotlin.plugin.spring").versionRef("kotlin")
            plugin("kotlin-jpa", "org.jetbrains.kotlin.plugin.jpa").versionRef("kotlin")
            plugin("flyway", "org.flywaydb.flyway").versionRef("flyway")
        }
    }
}