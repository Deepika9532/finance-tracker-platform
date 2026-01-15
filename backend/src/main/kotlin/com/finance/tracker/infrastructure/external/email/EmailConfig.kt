package com.yourapp.infrastructure.external.email

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.mail.javamail.JavaMailSenderImpl
import java.util.*

@Configuration
@ConfigurationProperties(prefix = "email")
data class EmailConfig(
    var host: String = "smtp.gmail.com",
    var port: Int = 587,
    var username: String = "",
    var password: String = "",
    var from: String = "",
    var fromName: String = "MyApp",
    var replyTo: String? = null,
    var protocol: String = "smtp",
    var enableAuth: Boolean = true,
    var enableStartTls: Boolean = true,
    var enableSsl: Boolean = false,
    var debug: Boolean = false,
    var timeout: Int = 5000,
    var connectionTimeout: Int = 5000,
    var writeTimeout: Int = 5000,
    var provider: EmailProvider = EmailProvider.SMTP,
    
    // SendGrid specific
    var sendGridApiKey: String? = null,
    
    // AWS SES specific
    var awsRegion: String = "us-east-1",
    var awsAccessKeyId: String? = null,
    var awsSecretAccessKey: String? = null,
    
    // Template settings
    var templatesEnabled: Boolean = true,
    var templatesPath: String = "classpath:/templates/email/",
    
    // Retry settings
    var maxRetryAttempts: Int = 3,
    var retryDelayMillis: Long = 1000,
    
    // Rate limiting
    var enableRateLimiting: Boolean = false,
    var maxEmailsPerHour: Int = 100
) {

    @Bean
    fun javaMailSender(): JavaMailSender {
        val mailSender = JavaMailSenderImpl()
        
        mailSender.host = host
        mailSender.port = port
        mailSender.username = username
        mailSender.password = password
        mailSender.protocol = protocol

        val props: Properties = mailSender.javaMailProperties
        props["mail.smtp.auth"] = enableAuth
        props["mail.smtp.starttls.enable"] = enableStartTls
        props["mail.smtp.ssl.enable"] = enableSsl
        props["mail.debug"] = debug
        props["mail.smtp.timeout"] = timeout
        props["mail.smtp.connectiontimeout"] = connectionTimeout
        props["mail.smtp.writetimeout"] = writeTimeout
        
        // Additional properties for better reliability
        props["mail.smtp.socketFactory.fallback"] = "false"
        props["mail.smtp.quitwait"] = "false"

        return mailSender
    }

    fun getFullFromAddress(): String {
        return if (fromName.isNotBlank()) {
            "$fromName <$from>"
        } else {
            from
        }
    }
}

enum class EmailProvider {
    SMTP,
    SENDGRID,
    AWS_SES,
    MAILGUN,
    POSTMARK
}

/**
 * Email configuration for application.yml
 * 
 * Example configuration:
 * 
 * email:
 *   host: smtp.gmail.com
 *   port: 587
 *   username: ${EMAIL_USERNAME}
 *   password: ${EMAIL_PASSWORD}
 *   from: noreply@myapp.com
 *   from-name: MyApp
 *   reply-to: support@myapp.com
 *   enable-auth: true
 *   enable-start-tls: true
 *   enable-ssl: false
 *   debug: false
 *   provider: SMTP
 *   templates-enabled: true
 *   max-retry-attempts: 3
 *   retry-delay-millis: 1000
 *   enable-rate-limiting: true
 *   max-emails-per-hour: 100
 */