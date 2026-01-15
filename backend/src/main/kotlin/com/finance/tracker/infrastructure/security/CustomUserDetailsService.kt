package com.finance.tracker.infrastructure.security

import com.finance.tracker.domain.user.UserRepository
import com.finance.tracker.domain.exception.ResourceNotFoundException
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CustomUserDetailsService(
    private val userRepository: UserRepository
) : UserDetailsService {

    /**
     * Load user by username (email recommended)
     */
    @Transactional(readOnly = true)
    override fun loadUserByUsername(username: String): UserDetails {
        val user = userRepository.findByEmail(username)
            ?: throw UsernameNotFoundException("User not found with email: $username")

        return UserPrincipal.from(user)
    }

    /**
     * Load user by ID (useful for JWT subject = userId)
     */
    @Transactional(readOnly = true)
    fun loadUserById(userId: Long): UserDetails {
        val user = userRepository.findById(userId)
            .orElseThrow {
                ResourceNotFoundException("User", "id", userId)
            }

        return UserPrincipal.from(user)
    }
}