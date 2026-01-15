package com.finance.tracker.application.service.auth

import com.finance.tracker.domain.entities.User
import com.finance.tracker.domain.repositories.UserRepository
import com.finance.tracker.infrastructure.security.JwtTokenService
import org.springframework.stereotype.Service
import java.util.*

interface AuthService {
    fun validateToken(token: String): User
    fun extractUserIdFromToken(token: String): UUID?
}

@Service
class AuthServiceImpl(
    private val jwtTokenService: JwtTokenService,
    private val userRepository: UserRepository
) : AuthService {
    
    override fun validateToken(token: String): User {
        val userId = extractUserIdFromToken(token)
            ?: throw IllegalArgumentException("Invalid token")
        
        return userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found") }
    }
    
    override fun extractUserIdFromToken(token: String): UUID? {
        return try {
            jwtTokenService.extractUserIdFromToken(token)
        } catch (e: Exception) {
            null
        }
    }
}