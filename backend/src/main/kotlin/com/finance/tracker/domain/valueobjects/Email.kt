package com.finance.tracker.domain.valueobjects

import java.util.regex.Pattern

/**
 * Value object representing an email address.
 * Ensures email validity and provides email-related operations.
 */
data class Email(val value: String) {
    
    init {
        require(value.isNotBlank()) { "Email cannot be blank" }
        require(isValid(value)) { "Invalid email format: $value" }
        require(value.length <= MAX_LENGTH) { "Email is too long. Maximum length is $MAX_LENGTH characters" }
    }
    
    val localPart: String
        get() = value.substringBefore('@')
    
    val domain: String
        get() = value.substringAfter('@')
    
    val domainName: String
        get() = domain.substringBeforeLast('.')
    
    val topLevelDomain: String
        get() = domain.substringAfterLast('.')
    
    val isCommonProvider: Boolean
        get() = COMMON_PROVIDERS.any { domain.equals(it, ignoreCase = true) }
    
    val isBusinessEmail: Boolean
        get() = !isCommonProvider && !isFreeEmail
    
    val isFreeEmail: Boolean
        get() = FREE_EMAIL_PROVIDERS.any { domain.equals(it, ignoreCase = true) }
    
    /**
     * Returns a masked version of the email for privacy.
     * Example: john.doe@example.com -> j***e@example.com
     */
    fun mask(): String {
        if (localPart.length <= 2) {
            return "${localPart.first()}***@$domain"
        }
        
        val firstChar = localPart.first()
        val lastChar = localPart.last()
        val maskedLength = (localPart.length - 2).coerceAtMost(10)
        val mask = "*".repeat(maskedLength)
        
        return "$firstChar$mask$lastChar@$domain"
    }
    
    /**
     * Returns a partially masked domain.
     * Example: john.doe@example.com -> john.doe@ex***le.com
     */
    fun maskDomain(): String {
        if (domainName.length <= 2) {
            return "$localPart@${"*".repeat(domainName.length)}.$topLevelDomain"
        }
        
        val firstChar = domainName.first()
        val lastChar = domainName.last()
        val mask = "*".repeat((domainName.length - 2).coerceAtMost(5))
        
        return "$localPart@$firstChar$mask$lastChar.$topLevelDomain"
    }
    
    /**
     * Returns the email in lowercase (canonical form).
     */
    fun normalize(): Email {
        return Email(value.lowercase())
    }
    
    /**
     * Checks if this email belongs to the same domain as another email.
     */
    fun isSameDomain(other: Email): Boolean {
        return domain.equals(other.domain, ignoreCase = true)
    }
    
    /**
     * Returns the email provider/service name.
     */
    fun getProvider(): String {
        return when {
            domain.contains("gmail", ignoreCase = true) -> "Gmail"
            domain.contains("yahoo", ignoreCase = true) -> "Yahoo"
            domain.contains("outlook", ignoreCase = true) || 
            domain.contains("hotmail", ignoreCase = true) || 
            domain.contains("live", ignoreCase = true) -> "Outlook"
            domain.contains("icloud", ignoreCase = true) -> "iCloud"
            domain.contains("protonmail", ignoreCase = true) || 
            domain.contains("proton", ignoreCase = true) -> "ProtonMail"
            else -> domainName.replaceFirstChar { it.uppercase() }
        }
    }
    
    /**
     * Validates the email format against common security concerns.
     */
    fun hasSecurityConcerns(): List<String> {
        val concerns = mutableListOf<String>()
        
        // Check for suspicious patterns
        if (localPart.contains("..")) {
            concerns.add("Contains consecutive dots")
        }
        
        if (localPart.startsWith(".") || localPart.endsWith(".")) {
            concerns.add("Local part starts or ends with dot")
        }
        
        if (localPart.length > 64) {
            concerns.add("Local part exceeds 64 characters")
        }
        
        if (domain.length > 253) {
            concerns.add("Domain exceeds 253 characters")
        }
        
        // Check for common typos in popular domains
        val possibleTypo = checkForCommonTypos()
        if (possibleTypo != null) {
            concerns.add("Possible typo: Did you mean $possibleTypo?")
        }
        
        return concerns
    }
    
    private fun checkForCommonTypos(): String? {
        val typoMap = mapOf(
            "gmial.com" to "gmail.com",
            "gmai.com" to "gmail.com",
            "gnail.com" to "gmail.com",
            "yahooo.com" to "yahoo.com",
            "yaho.com" to "yahoo.com",
            "outlok.com" to "outlook.com",
            "hotmial.com" to "hotmail.com"
        )
        
        return typoMap[domain.lowercase()]
    }
    
    override fun toString(): String = value
    
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Email) return false
        // Email comparison is case-insensitive
        return value.equals(other.value, ignoreCase = true)
    }
    
    override fun hashCode(): Int {
        return value.lowercase().hashCode()
    }
    
    companion object {
        private const val MAX_LENGTH = 320 // RFC 5321
        
        // RFC 5322 compliant regex (simplified version)
        private val EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?(?:\\.[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)*$"
        )
        
        private val COMMON_PROVIDERS = listOf(
            "gmail.com",
            "yahoo.com",
            "outlook.com",
            "hotmail.com",
            "icloud.com",
            "live.com",
            "msn.com",
            "aol.com"
        )
        
        private val FREE_EMAIL_PROVIDERS = listOf(
            "gmail.com",
            "yahoo.com",
            "outlook.com",
            "hotmail.com",
            "icloud.com",
            "live.com",
            "msn.com",
            "aol.com",
            "mail.com",
            "protonmail.com",
            "zoho.com",
            "yandex.com",
            "gmx.com"
        )
        
        /**
         * Validates email format.
         */
        @JvmStatic
        fun isValid(email: String): Boolean {
            if (email.isBlank()) return false
            if (email.length > MAX_LENGTH) return false
            
            // Basic structure check
            val atCount = email.count { it == '@' }
            if (atCount != 1) return false
            
            val parts = email.split('@')
            if (parts.size != 2) return false
            
            val (localPart, domain) = parts
            if (localPart.isEmpty() || domain.isEmpty()) return false
            
            // Domain must have at least one dot
            if (!domain.contains('.')) return false
            
            // Regex validation
            return EMAIL_PATTERN.matcher(email).matches()
        }
        
        /**
         * Attempts to create an Email from a string, returning null if invalid.
         */
        @JvmStatic
        fun fromStringOrNull(value: String?): Email? {
            if (value == null) return null
            return try {
                Email(value.trim())
            } catch (e: IllegalArgumentException) {
                null
            }
        }
        
        /**
         * Creates an Email with validation disabled (for testing purposes only).
         */
        @JvmStatic
        fun unsafe(value: String): Email {
            return Email(value)
        }
    }
}

/**
 * Extension function to convert String to Email.
 */
fun String.toEmail(): Email {
    return Email(this)
}

fun String.toEmailOrNull(): Email? {
    return Email.fromStringOrNull(this)
}