package com.finance.tracker.api.validation.utils

object ValidationUtils {
    fun isValidEmail(email: String): Boolean {
        return try {
            val parts = email.split("@")
            if (parts.size != 2) return false
            
            val localPart = parts[0]
            val domainPart = parts[1]
            
            localPart.isNotEmpty() && 
            localPart.length <= 64 &&
            domainPart.isNotEmpty() &&
            domainPart.length <= 255 &&
            email.matches(Regex("^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$"))
        } catch (e: Exception) {
            false
        }
    }
}