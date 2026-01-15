// src/main/kotlin/com/finance/tracker/infrastructure/security/SecurityUtils.kt
package com.finance.tracker.infrastructure.security

import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetails
import java.util.*

/**
 * Extended user details interface
 */
interface UserDetailsWithInfo : UserDetails {
    val userId: UUID?
    val email: String?
    
    fun getFullName(): String?
}

/**
 * Utility class for security operations
 */
object SecurityUtils {
    
    /**
     * Get the current authentication object
     */
    fun getAuthentication(): Authentication? {
        return SecurityContextHolder.getContext().authentication
    }
    
    /**
     * Get the current authenticated username
     */
    fun getCurrentUsername(): String? {
        val authentication = getAuthentication()
        return when (val principal = authentication?.principal) {
            is UserDetails -> principal.username
            is String -> principal
            else -> null
        }
    }
    
    /**
     * Get the current authenticated user details
     */
    fun getCurrentUserDetails(): UserDetails? {
        val authentication = getAuthentication()
        return authentication?.principal as? UserDetails
    }
    
    /**
     * Get the current user's extended details
     */
    fun getCurrentUserDetailsWithInfo(): UserDetailsWithInfo? {
        val authentication = getAuthentication()
        return authentication?.principal as? UserDetailsWithInfo
    }
    
    /**
     * Get the current user ID
     */
    fun getCurrentUserId(): UUID? {
        return getCurrentUserDetailsWithInfo()?.userId
    }
    
    /**
     * Check if user is authenticated
     */
    fun isAuthenticated(): Boolean {
        val authentication = getAuthentication()
        return authentication != null && 
               authentication.isAuthenticated && 
               authentication.principal !is String // "anonymousUser"
    }
    
    /**
     * Check if current user has a specific role
     */
    fun hasRole(role: String): Boolean {
        val authentication = getAuthentication() ?: return false
        val roleToCheck = if (role.startsWith("ROLE_")) role else "ROLE_$role"
        return authentication.authorities?.any { it.authority == roleToCheck } ?: false
    }
    
    /**
     * Check if current user has any of the specified roles
     */
    fun hasAnyRole(vararg roles: String): Boolean {
        return roles.any { hasRole(it) }
    }
    
    /**
     * Check if current user has all of the specified roles
     */
    fun hasAllRoles(vararg roles: String): Boolean {
        return roles.all { hasRole(it) }
    }
    
    /**
     * Check if current user has a specific authority
     */
    fun hasAuthority(authority: String): Boolean {
        val authentication = getAuthentication() ?: return false
        return authentication.authorities?.any { it.authority == authority } ?: false
    }
    
    /**
     * Get all authorities of current user
     */
    fun getCurrentUserAuthorities(): Set<String> {
        val authentication = getAuthentication() ?: return emptySet()
        return authentication.authorities?.map { it.authority }?.toSet() ?: emptySet()
    }
    
    /**
     * Clear the security context
     */
    fun clearContext() {
        SecurityContextHolder.clearContext()
    }
    
    /**
     * Check if the current user is the owner of a resource
     */
    fun isResourceOwner(resourceUserId: UUID?): Boolean {
        val currentUserId = getCurrentUserId()
        return currentUserId != null && currentUserId == resourceUserId
    }
    
    /**
     * Verify resource ownership or throw exception
     */
    fun verifyResourceOwnership(resourceUserId: UUID?) {
        if (!isResourceOwner(resourceUserId)) {
            throw com.finance.tracker.domain.exception.UnauthorizedException(
                "You don't have permission to access this resource"
            )
        }
    }
    
    /**
     * Get user email from current authentication
     */
    fun getCurrentUserEmail(): String? {
        return getCurrentUserDetailsWithInfo()?.email
    }
    
    /**
     * Get user full name from current authentication
     */
    fun getCurrentUserFullName(): String? {
        return getCurrentUserDetailsWithInfo()?.getFullName()
    }
}

/**
 * Extension function to get current user ID safely
 */
fun Authentication?.getCurrentUserId(): UUID? {
    return (this?.principal as? UserDetailsWithInfo)?.userId
}

/**
 * Extension function to get current username safely
 */
fun Authentication?.getCurrentUsername(): String? {
    return when (val principal = this?.principal) {
        is UserDetails -> principal.username
        is String -> principal
        else -> null
    }
}