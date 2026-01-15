package com.finance.tracker.service.auth

import com.finance.tracker.dto.AuthRequest
import com.finance.tracker.dto.AuthResponse
import com.finance.tracker.exception.InvalidCredentialsException
import com.finance.tracker.model.User
import com.finance.tracker.repository.UserRepository
import com.finance.tracker.security.JwtTokenProvider
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.security.crypto.password.PasswordEncoder
import java.time.LocalDateTime
import java.util.*
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever

@ExtendWith(MockitoExtension::class)
class LoginUserServiceTest {

    @Mock
    private lateinit var userRepository: UserRepository

    @Mock
    private lateinit var passwordEncoder: PasswordEncoder

    @Mock
    private lateinit var jwtTokenProvider: JwtTokenProvider

    @InjectMocks
    private lateinit var loginUserService: LoginUserService

    private lateinit var authRequest: AuthRequest
    private lateinit var user: User

    @BeforeEach
    fun setUp() {
        authRequest = AuthRequest(
            email = "test@example.com",
            password = "Password123!"
        )

        user = User(
            id = UUID.randomUUID(),
            email = authRequest.email,
            passwordHash = "encodedPassword",
            name = "Test User",
            createdAt = LocalDateTime.now(),
            isActive = true
        )
    }

    @Test
    fun `authenticate should return tokens when credentials are valid`() {
        // Given
        whenever(userRepository.findByEmail(authRequest.email)).thenReturn(Optional.of(user))
        whenever(passwordEncoder.matches(authRequest.password, user.passwordHash)).thenReturn(true)
        whenever(jwtTokenProvider.generateAccessToken(user)).thenReturn("access-token")
        whenever(jwtTokenProvider.generateRefreshToken(user)).thenReturn("refresh-token")

        // When
        val result = loginUserService.authenticate(authRequest)

        // Then
        assertNotNull(result)
        assertEquals("access-token", result.accessToken)
        assertEquals("refresh-token", result.refreshToken)
        assertTrue(result.expiresIn > 0)
        
        verify(userRepository).findByEmail(authRequest.email)
        verify(passwordEncoder).matches(authRequest.password, user.passwordHash)
        verify(jwtTokenProvider).generateAccessToken(user)
        verify(jwtTokenProvider).generateRefreshToken(user)
    }

    @Test
    fun `authenticate should throw exception when user not found`() {
        // Given
        whenever(userRepository.findByEmail(authRequest.email)).thenReturn(Optional.empty())

        // When & Then
        assertThrows(InvalidCredentialsException::class.java) {
            loginUserService.authenticate(authRequest)
        }
        
        verify(userRepository).findByEmail(authRequest.email)
        verify(passwordEncoder, never()).matches(any(), any())
        verify(jwtTokenProvider, never()).generateAccessToken(any())
    }

    @Test
    fun `authenticate should throw exception when password is incorrect`() {
        // Given
        whenever(userRepository.findByEmail(authRequest.email)).thenReturn(Optional.of(user))
        whenever(passwordEncoder.matches(authRequest.password, user.passwordHash)).thenReturn(false)

        // When & Then
        assertThrows(InvalidCredentialsException::class.java) {
            loginUserService.authenticate(authRequest)
        }
        
        verify(userRepository).findByEmail(authRequest.email)
        verify(passwordEncoder).matches(authRequest.password, user.passwordHash)
        verify(jwtTokenProvider, never()).generateAccessToken(any())
    }

    @Test
    fun `authenticate should throw exception when user is inactive`() {
        // Given
        val inactiveUser = user.copy(isActive = false)
        whenever(userRepository.findByEmail(authRequest.email)).thenReturn(Optional.of(inactiveUser))

        // When & Then
        assertThrows(InvalidCredentialsException::class.java) {
            loginUserService.authenticate(authRequest)
        }
        
        verify(userRepository).findByEmail(authRequest.email)
        verify(passwordEncoder, never()).matches(any(), any())
    }

    @Test
    fun `authenticate should handle case insensitive email`() {
        // Given
        val uppercaseEmail = authRequest.email.toUpperCase()
        authRequest = authRequest.copy(email = uppercaseEmail)
        
        whenever(userRepository.findByEmail(authRequest.email)).thenReturn(Optional.of(user))
        whenever(passwordEncoder.matches(authRequest.password, user.passwordHash)).thenReturn(true)
        whenever(jwtTokenProvider.generateAccessToken(user)).thenReturn("access-token")
        whenever(jwtTokenProvider.generateRefreshToken(user)).thenReturn("refresh-token")

        // When
        val result = loginUserService.authenticate(authRequest)

        // Then
        assertNotNull(result)
        verify(userRepository).findByEmail(authRequest.email)
    }

    @Test
    fun `authenticate should include user info in token claims`() {
        // Given
        whenever(userRepository.findByEmail(authRequest.email)).thenReturn(Optional.of(user))
        whenever(passwordEncoder.matches(authRequest.password, user.passwordHash)).thenReturn(true)
        
        whenever(jwtTokenProvider.generateAccessToken(user)).thenAnswer { 
            val userArg = it.getArgument<User>(0)
            assertEquals(user.id, userArg.id)
            assertEquals(user.email, userArg.email)
            "access-token"
        }

        // When
        val result = loginUserService.authenticate(authRequest)

        // Then
        assertNotNull(result)
        verify(jwtTokenProvider).generateAccessToken(user)
    }

    @Test
    fun `authenticate should handle special characters in password`() {
        // Given
        authRequest = authRequest.copy(password = "P@ssw0rd!@#")
        user = user.copy(passwordHash = "encodedSpecialPassword")
        
        whenever(userRepository.findByEmail(authRequest.email)).thenReturn(Optional.of(user))
        whenever(passwordEncoder.matches(authRequest.password, user.passwordHash)).thenReturn(true)
        whenever(jwtTokenProvider.generateAccessToken(user)).thenReturn("access-token")

        // When
        val result = loginUserService.authenticate(authRequest)

        // Then
        assertNotNull(result)
        verify(passwordEncoder).matches(authRequest.password, user.passwordHash)
    }

    @Test
    fun `authenticate should set appropriate token expiration`() {
        // Given
        whenever(userRepository.findByEmail(authRequest.email)).thenReturn(Optional.of(user))
        whenever(passwordEncoder.matches(authRequest.password, user.passwordHash)).thenReturn(true)
        whenever(jwtTokenProvider.generateAccessToken(user)).thenReturn("access-token")
        whenever(jwtTokenProvider.generateRefreshToken(user)).thenReturn("refresh-token")

        // When
        val result = loginUserService.authenticate(authRequest)

        // Then
        assertTrue(result.expiresIn > 0)
        // Typically 24 hours in milliseconds = 86400000
        assertEquals(86400000L, result.expiresIn)
    }
}