package com.finance.tracker.api.controllers

import com.finance.tracker.api.models.*
import com.finance.tracker.core.services.UserService
import com.finance.tracker.core.services.AuthService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val authService: AuthService,
    private val userService: UserService
) {
    
    @PostMapping("/register")
    fun register(@Valid @RequestBody request: RegisterRequest): ResponseEntity<AuthResponse> {
        val user = authService.register(request)
        val token = authService.generateToken(user)
        return ResponseEntity.ok(AuthResponse(token, user))
    }
    
    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<AuthResponse> {
        val user = authService.authenticate(request)
        val token = authService.generateToken(user)
        return ResponseEntity.ok(AuthResponse(token, user))
    }
    
    @GetMapping("/me")
    fun getCurrentUser(@RequestHeader("Authorization") token: String): ResponseEntity<UserResponse> {
        val user = authService.validateToken(token)
        return ResponseEntity.ok(UserResponse.fromUser(user))
    }
    
    @PutMapping("/profile")
    fun updateProfile(
        @RequestHeader("Authorization") token: String,
        @Valid @RequestBody request: UpdateProfileRequest
    ): ResponseEntity<UserResponse> {
        val user = authService.validateToken(token)
        val updatedUser = userService.updateUser(user.id!!, request)
        return ResponseEntity.ok(UserResponse.fromUser(updatedUser))
    }
}