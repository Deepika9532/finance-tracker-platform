package com.finance.tracker.api.controllers

import com.finance.tracker.api.models.*
import com.finance.tracker.core.services.UserService
import com.finance.tracker.core.services.AuthService
import com.finance.tracker.domain.exception.UnauthorizedException
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/users")
class UserController(
    private val userService: UserService,
    private val authService: AuthService
) {
    
    @GetMapping("/{id}")
    fun getUser(
        @RequestHeader("Authorization") token: String,
        @PathVariable id: UUID
    ): ResponseEntity<UserResponse> {
        authService.validateToken(token) // Validate token first
        val user = userService.getUserById(id)
        return ResponseEntity.ok(UserResponse.fromUser(user))
    }
    
    @PutMapping("/{id}")
    fun updateUser(
        @RequestHeader("Authorization") token: String,
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdateUserRequest
    ): ResponseEntity<UserResponse> {
        val currentUser = authService.validateToken(token)
        // Only allow users to update their own profile or admin
        if (currentUser.id != id && !currentUser.isAdmin()) {
            throw UnauthorizedException("You can only update your own profile")
        }
        val updatedUser = userService.updateUser(id, request)
        return ResponseEntity.ok(UserResponse.fromUser(updatedUser))
    }
    
    @DeleteMapping("/{id}")
    fun deleteUser(
        @RequestHeader("Authorization") token: String,
        @PathVariable id: UUID
    ): ResponseEntity<Void> {
        val currentUser = authService.validateToken(token)
        // Only allow users to delete their own account or admin
        if (currentUser.id != id && !currentUser.isAdmin()) {
            throw UnauthorizedException("You can only delete your own account")
        }
        userService.deleteUser(id)
        return ResponseEntity.noContent().build()
    }
    
    @PutMapping("/{id}/password")
    fun changePassword(
        @RequestHeader("Authorization") token: String,
        @PathVariable id: UUID,
        @Valid @RequestBody request: ChangePasswordRequest
    ): ResponseEntity<Void> {
        val currentUser = authService.validateToken(token)
        if (currentUser.id != id) {
            throw UnauthorizedException("You can only change your own password")
        }
        userService.changePassword(id, request)
        return ResponseEntity.ok().build()
    }
    
    @GetMapping("/{id}/preferences")
    fun getUserPreferences(
        @RequestHeader("Authorization") token: String,
        @PathVariable id: UUID
    ): ResponseEntity<UserPreferencesResponse> {
        authService.validateToken(token)
        val preferences = userService.getUserPreferences(id)
        return ResponseEntity.ok(preferences)
    }
    
    @PutMapping("/{id}/preferences")
    fun updateUserPreferences(
        @RequestHeader("Authorization") token: String,
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdatePreferencesRequest
    ): ResponseEntity<UserPreferencesResponse> {
        val currentUser = authService.validateToken(token)
        if (currentUser.id != id) {
            throw UnauthorizedException("You can only update your own preferences")
        }
        val updated = userService.updateUserPreferences(id, request)
        return ResponseEntity.ok(updated)
    }
    
    @GetMapping("/{id}/notifications")
    fun getUserNotifications(
        @RequestHeader("Authorization") token: String,
        @PathVariable id: UUID,
        @RequestParam(required = false, defaultValue = "false") unreadOnly: Boolean
    ): ResponseEntity<List<NotificationResponse>> {
        authService.validateToken(token)
        val notifications = userService.getNotifications(id, unreadOnly)
        return ResponseEntity.ok(notifications.map { NotificationResponse.fromNotification(it) })
    }
    
    @PutMapping("/notifications/{notificationId}/read")
    fun markNotificationAsRead(
        @RequestHeader("Authorization") token: String,
        @PathVariable notificationId: UUID
    ): ResponseEntity<Void> {
        val user = authService.validateToken(token)
        userService.markNotificationAsRead(user.id!!, notificationId)
        return ResponseEntity.ok().build()
    }
}