package com.example.financeapp.infrastructure.config

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Contact
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.info.License
import io.swagger.v3.oas.models.security.SecurityRequirement
import io.swagger.v3.oas.models.security.SecurityScheme
import io.swagger.v3.oas.models.servers.Server
import io.swagger.v3.oas.models.Components
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * OpenAPI/Swagger Configuration
 * Configures API documentation with Swagger UI
 */
@Configuration
class OpenApiConfig {
    
    @Value("\${app.name:Finance App}")
    private lateinit var appName: String
    
    @Value("\${app.version:1.0.0}")
    private lateinit var appVersion: String
    
    @Value("\${app.description:Personal Finance Management API}")
    private lateinit var appDescription: String
    
    @Value("\${app.api.base-url:http://localhost:8080}")
    private lateinit var baseUrl: String
    
    @Bean
    fun openAPI(): OpenAPI {
        return OpenAPI()
            .info(apiInfo())
            .servers(listOf(serverConfiguration()))
            .components(securitySchemeConfiguration())
            .addSecurityItem(SecurityRequirement().addList("bearer-jwt"))
    }
    
    /**
     * Configure API information
     */
    private fun apiInfo(): Info {
        return Info()
            .title(appName)
            .description(appDescription)
            .version(appVersion)
            .contact(
                Contact()
                    .name("Finance App Team")
                    .email("support@financeapp.com")
                    .url("https://financeapp.com")
            )
            .license(
                License()
                    .name("MIT License")
                    .url("https://opensource.org/licenses/MIT")
            )
    }
    
    /**
     * Configure server information
     */
    private fun serverConfiguration(): Server {
        return Server()
            .url(baseUrl)
            .description("Finance App API Server")
    }
    
    /**
     * Configure security scheme for JWT authentication
     */
    private fun securitySchemeConfiguration(): Components {
        return Components()
            .addSecuritySchemes(
                "bearer-jwt",
                SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
                    .`in`(SecurityScheme.In.HEADER)
                    .name("Authorization")
                    .description("JWT Authorization header using the Bearer scheme. Example: \"Authorization: Bearer {token}\"")
            )
    }
}