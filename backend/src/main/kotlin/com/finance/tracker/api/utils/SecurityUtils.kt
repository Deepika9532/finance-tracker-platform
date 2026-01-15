// src/main/kotlin/com/finance/tracker/api/utils/SecurityUtils.kt
package com.finance.tracker.api.utils

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.*
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlin.random.Random

/**
 * Utility class for security operations
 */
object SecurityUtils {

    private const val AES_KEY_SIZE = 256
    private const val GCM_TAG_LENGTH = 128
    private const val SALT_LENGTH = 32
    private const val ITERATIONS = 100000
    
    private val secureRandom = SecureRandom()
    
    /**
     * Generate secure random string
     */
    fun generateRandomString(length: Int = 32): String {
        val charset = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        return (1..length)
            .map { charset.random() }
            .joinToString("")
    }
    
    /**
     * Generate secure random alphanumeric string
     */
    fun generateRandomAlphanumeric(length: Int = 32): String {
        val charset = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        return (1..length)
            .map { charset[secureRandom.nextInt(charset.length)] }
            .joinToString("")
    }
    
    /**
     * Generate secure random numeric string
     */
    fun generateRandomNumeric(length: Int = 6): String {
        val charset = "0123456789"
        return (1..length)
            .map { charset[secureRandom.nextInt(charset.length)] }
            .joinToString("")
    }
    
    /**
     * Generate UUID
     */
    fun generateUUID(): String = UUID.randomUUID().toString()
    
    /**
     * Generate secure token for password reset
     */
    fun generatePasswordResetToken(): String {
        val bytes = ByteArray(32)
        secureRandom.nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }
    
    /**
     * Generate secure token for email verification
     */
    fun generateEmailVerificationToken(): String {
        val bytes = ByteArray(48)
        secureRandom.nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }
    
    /**
     * Generate API key
     */
    fun generateApiKey(): String {
        val prefix = "ft_"
        val keyBytes = ByteArray(32)
        secureRandom.nextBytes(keyBytes)
        val encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(keyBytes)
        return prefix + encoded
    }
    
    /**
     * Generate secure session ID
     */
    fun generateSessionId(): String {
        val bytes = ByteArray(64)
        secureRandom.nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }
    
    /**
     * Hash password with salt using PBKDF2
     */
    fun hashPassword(password: String, salt: ByteArray? = null): Pair<String, String> {
        val actualSalt = salt ?: generateSalt()
        val spec = javax.crypto.spec.PBEKeySpec(
            password.toCharArray(),
            actualSalt,
            ITERATIONS,
            AES_KEY_SIZE
        )
        val factory = javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val hash = factory.generateSecret(spec).encoded
        return Pair(
            Base64.getEncoder().encodeToString(hash),
            Base64.getEncoder().encodeToString(actualSalt)
        )
    }
    
    /**
     * Verify password against stored hash and salt
     */
    fun verifyPassword(password: String, storedHash: String, storedSalt: String): Boolean {
        val salt = Base64.getDecoder().decode(storedSalt)
        val (newHash, _) = hashPassword(password, salt)
        return MessageDigest.isEqual(
            Base64.getDecoder().decode(newHash),
            Base64.getDecoder().decode(storedHash)
        )
    }
    
    /**
     * Generate cryptographic salt
     */
    fun generateSalt(): ByteArray {
        val salt = ByteArray(SALT_LENGTH)
        secureRandom.nextBytes(salt)
        return salt
    }
    
    /**
     * Encrypt data with AES-GCM
     */
    fun encrypt(data: String, key: ByteArray): Pair<ByteArray, ByteArray> {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val iv = ByteArray(12).also { secureRandom.nextBytes(it) }
        val keySpec = SecretKeySpec(key, "AES")
        val gcmSpec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
        
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, gcmSpec)
        val encrypted = cipher.doFinal(data.toByteArray())
        
        return Pair(iv, encrypted)
    }
    
    /**
     * Decrypt data with AES-GCM
     */
    fun decrypt(iv: ByteArray, encrypted: ByteArray, key: ByteArray): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val keySpec = SecretKeySpec(key, "AES")
        val gcmSpec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
        
        cipher.init(Cipher.DECRYPT_MODE, keySpec, gcmSpec)
        val decrypted = cipher.doFinal(encrypted)
        
        return String(decrypted)
    }
    
    /**
     * Generate encryption key from password
     */
    fun generateKeyFromPassword(password: String, salt: ByteArray): ByteArray {
        val spec = javax.crypto.spec.PBEKeySpec(
            password.toCharArray(),
            salt,
            ITERATIONS,
            AES_KEY_SIZE
        )
        val factory = javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return factory.generateSecret(spec).encoded
    }
    
    /**
     * Calculate hash for data integrity check
     */
    fun calculateHash(data: String, algorithm: String = "SHA-256"): String {
        val digest = MessageDigest.getInstance(algorithm)
        val hash = digest.digest(data.toByteArray())
        return bytesToHex(hash)
    }
    
    /**
     * Calculate HMAC for message authentication
     */
    fun calculateHMAC(data: String, key: ByteArray, algorithm: String = "HmacSHA256"): String {
        val mac = javax.crypto.Mac.getInstance(algorithm)
        mac.init(SecretKeySpec(key, algorithm))
        val result = mac.doFinal(data.toByteArray())
        return bytesToHex(result)
    }
    
    /**
     * Mask sensitive data (like credit card numbers)
     */
    fun maskSensitiveData(data: String, visibleChars: Int = 4): String {
        if (data.length <= visibleChars * 2) {
            return "*".repeat(data.length)
        }
        
        val maskedLength = data.length - (visibleChars * 2)
        val firstVisible = data.substring(0, visibleChars)
        val lastVisible = data.substring(data.length - visibleChars)
        
        return "$firstVisible${"*".repeat(maskedLength)}$lastVisible"
    }
    
    /**
     * Mask email address
     */
    fun maskEmail(email: String): String {
        val parts = email.split("@")
        if (parts.size != 2) return email
        
        val localPart = parts[0]
        val domain = parts[1]
        
        val maskedLocal = when {
            localPart.length <= 2 -> "**"
            else -> "${localPart.first()}${"*".repeat(localPart.length - 2)}${localPart.last()}"
        }
        
        return "$maskedLocal@$domain"
    }
    
    /**
     * Check if password meets security requirements
     */
    fun isPasswordSecure(password: String): Boolean {
        if (password.length < 8) return false
        if (!password.any { it.isDigit() }) return false
        if (!password.any { it.isLowerCase() }) return false
        if (!password.any { it.isUpperCase() }) return false
        if (!password.any { !it.isLetterOrDigit() }) return false
        
        // Check for common patterns
        val commonPatterns = listOf(
            "123456", "password", "qwerty", "admin", "welcome"
        )
        if (commonPatterns.any { password.lowercase().contains(it) }) return false
        
        return true
    }
    
    /**
     * Calculate password strength score (0-100)
     */
    fun calculatePasswordStrength(password: String): Int {
        var score = 0
        
        // Length
        score += when {
            password.length >= 12 -> 25
            password.length >= 8 -> 15
            else -> 0
        }
        
        // Character variety
        if (password.any { it.isDigit() }) score += 15
        if (password.any { it.isLowerCase() }) score += 15
        if (password.any { it.isUpperCase() }) score += 15
        if (password.any { !it.isLetterOrDigit() }) score += 20
        
        // Deductions for patterns
        if (password.length <= 6) score -= 10
        if (password.all { it.isLetter() }) score -= 10
        if (password.all { it.isDigit() }) score -= 10
        
        return score.coerceIn(0, 100)
    }
    
    /**
     * Generate secure verification code
     */
    fun generateVerificationCode(length: Int = 6): String {
        val min = 10.0.pow(length - 1).toInt()
        val max = 10.0.pow(length).toInt() - 1
        return (min..max).random().toString().padStart(length, '0')
    }
    
    /**
     * Generate secure recovery code
     */
    fun generateRecoveryCode(): String {
        val bytes = ByteArray(10)
        secureRandom.nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }
    
    /**
     * Generate secure transaction ID
     */
    fun generateTransactionId(): String {
        val timestamp = System.currentTimeMillis()
        val random = Random.nextLong()
        val combined = "$timestamp$random"
        
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(combined.toByteArray())
        
        return "txn_${bytesToHex(hash).substring(0, 16)}"
    }
    
    /**
     * Generate secure budget ID
     */
    fun generateBudgetId(): String {
        val timestamp = System.currentTimeMillis()
        val random = Random.nextLong()
        val combined = "$timestamp$random"
        
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(combined.toByteArray())
        
        return "budget_${bytesToHex(hash).substring(0, 16)}"
    }
    
    /**
     * Sanitize input to prevent XSS
     */
    fun sanitizeInput(input: String): String {
        return input
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#x27;")
            .replace("/", "&#x2F;")
            .replace("\\", "&#x5C;")
            .replace("`", "&#x60;")
    }
    
    /**
     * Validate URL to prevent SSRF
     */
    fun isValidUrl(url: String): Boolean {
        return try {
            val uri = java.net.URI(url)
            val scheme = uri.scheme
            val host = uri.host
            
            scheme != null && host != null &&
            (scheme == "http" || scheme == "https") &&
            !host.equals("localhost", ignoreCase = true) &&
            !host.startsWith("127.") &&
            !host.startsWith("192.168.") &&
            !host.startsWith("10.") &&
            !host.startsWith("172.") &&
            host != "::1"
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Convert bytes to hex string
     */
    private fun bytesToHex(bytes: ByteArray): String {
        val hexChars = CharArray(bytes.size * 2)
        for (i in bytes.indices) {
            val v = bytes[i].toInt() and 0xFF
            hexChars[i * 2] = "0123456789abcdef"[v ushr 4]
            hexChars[i * 2 + 1] = "0123456789abcdef"[v and 0x0F]
        }
        return String(hexChars)
    }
    
    /**
     * Generate secure file name
     */
    fun generateSecureFileName(originalName: String): String {
        val extension = originalName.substringAfterLast('.', "")
        val baseName = originalName.substringBeforeLast('.', originalName)
        val timestamp = System.currentTimeMillis()
        val random = generateRandomString(8)
        val hash = calculateHash("$baseName$timestamp$random").substring(0, 16)
        
        return if (extension.isNotEmpty()) {
            "${hash}_${timestamp}_$random.$extension"
        } else {
            "${hash}_${timestamp}_$random"
        }
    }
    
    /**
     * Generate CSRF token
     */
    fun generateCsrfToken(): String {
        val bytes = ByteArray(32)
        secureRandom.nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }
    
    /**
     * Generate secure nonce for CSP
     */
    fun generateCspNonce(): String {
        val bytes = ByteArray(16)
        secureRandom.nextBytes(bytes)
        return Base64.getEncoder().encodeToString(bytes)
    }
}