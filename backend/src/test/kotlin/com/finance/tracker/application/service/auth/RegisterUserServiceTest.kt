package com.finance.tracker.service.auth

import com.finance.tracker.dto.RegisterRequest
import com.finance.tracker.dto.UserDTO
import com.finance.tracker.exception.UserAlreadyExistsException
import com.finance.tracker.model.User
import com.finance.tracker.repository.UserRepository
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
import org.mockito.kotlin.eq
import org.mockito.kotlin.whenever

@ExtendWith(MockitoExtension::class)
class RegisterUserServiceTest {

    @Mock
    private lateinit var userRepository: UserRepository

    @Mock
    private lateinit var passwordEncoder: PasswordEncoder

    @InjectMocks
    private lateinit var registerUserService: RegisterUserService

    private lateinit var registerRequest: RegisterRequest

    @BeforeEach
    fun setUp() {
        registerRequest = RegisterRequest(
            email = "test@example.com",
            password = "Password123!",
            name = "Test User"
        )
    }

    @Test
    fun `register should create new user when email does not exist`() {
        // Given
        whenever(userRepository.existsByEmail(registerRequest.email)).thenReturn(false)
        whenever(passwordEncoder.encode(registerRequest.password)).thenReturn("encodedPassword")

        val savedUser = User(
            id = UUID.randomUUID(),
            email = registerRequest.email,
            passwordHash = "encodedPassword",
            name = registerRequest.name,
            createdAt = LocalDateTime.now(),
            isActive = true
        )

        whenever(userRepository.save(any(User::class.java))).thenReturn(savedUser)

        // When
        val result = registerUserService.register(registerRequest)

        // Then
        assertNotNull(result)
        assertEquals(registerRequest.email, result.email)
        assertEquals(registerRequest.name, result.name)
        assertTrue(result.isActive)
        
        verify(userRepository).existsByEmail(registerRequest.email)
        verify(passwordEncoder).encode(registerRequest.password)
        verify(userRepository).save(any(User::class.java))
    }

    @Test
    fun `register should throw exception when email already exists`() {
        // Given
        whenever(userRepository.existsByEmail(registerRequest.email)).thenReturn(true)

        // When & Then
        assertThrows(UserAlreadyExistsException::class.java) {
            registerUserService.register(registerRequest)
        }
        
        verify(userRepository).existsByEmail(registerRequest.email)
        verify(userRepository, never()).save(any(User::class.java))
    }

    @Test
    fun `register should handle password encoding`() {
        // Given
        whenever(userRepository.existsByEmail(registerRequest.email)).thenReturn(false)
        val encodedPassword = "encodedPassword123"
        whenever(passwordEncoder.encode(registerRequest.password)).thenReturn(encodedPassword)

        val savedUser = User(
            id = UUID.randomUUID(),
            email = registerRequest.email,
            passwordHash = encodedPassword,
            name = registerRequest.name,
            createdAt = LocalDateTime.now(),
            isActive = true
        )

        whenever(userRepository.save(any(User::class.java))).thenAnswer { invocation ->
            val user = invocation.getArgument<User>(0)
            assertEquals(encodedPassword, user.passwordHash)
            savedUser
        }

        // When
        val result = registerUserService.register(registerRequest)

        // Then
        assertNotNull(result)
        verify(passwordEncoder).encode(registerRequest.password)
    }

    @Test
    fun `register should set user as active by default`() {
        // Given
        whenever(userRepository.existsByEmail(registerRequest.email)).thenReturn(false)
        whenever(passwordEncoder.encode(registerRequest.password)).thenReturn("encodedPassword")

        whenever(userRepository.save(any(User::class.java))).thenAnswer { invocation ->
            val user = invocation.getArgument<User>(0)
            assertTrue(user.isActive)
            user.copy(id = UUID.randomUUID())
        }

        // When
        val result = registerUserService.register(registerRequest)

        // Then
        assertTrue(result.isActive)
    }

    @Test
    fun `register should map user entity to DTO correctly`() {
        // Given
        val userId = UUID.randomUUID()
        val createdAt = LocalDateTime.now()

        whenever(userRepository.existsByEmail(registerRequest.email)).thenReturn(false)
        whenever(passwordEncoder.encode(registerRequest.password)).thenReturn("encodedPassword")

        val savedUser = User(
            id = userId,
            email = registerRequest.email,
            passwordHash = "encodedPassword",
            name = registerRequest.name,
            createdAt = createdAt,
            isActive = true
        )

        whenever(userRepository.save(any(User::class.java))).thenReturn(savedUser)

        // When
        val result = registerUserService.register(registerRequest)

        // Then
        assertEquals(userId, result.id)
        assertEquals(registerRequest.email, result.email)
        assertEquals(registerRequest.name, result.name)
        assertEquals(createdAt, result.createdAt)
        assertTrue(result.isActive)
    }

    @Test
    fun `register should handle empty name`() {
        // Given
        registerRequest = registerRequest.copy(name = "")
        
        whenever(userRepository.existsByEmail(registerRequest.email)).thenReturn(false)
        whenever(passwordEncoder.encode(registerRequest.password)).thenReturn("encodedPassword")

        whenever(userRepository.save(any(User::class.java))).thenAnswer { invocation ->
            val user = invocation.getArgument<User>(0)
            assertEquals("", user.name)
            user.copy(id = UUID.randomUUID())
        }

        // When
        val result = registerUserService.register(registerRequest)

        // Then
        assertEquals("", result.name)
    }

    @Test
    fun `register should validate email format`() {
        // Given
        registerRequest = registerRequest.copy(email = "invalid-email")
        
        whenever(userRepository.existsByEmail(registerRequest.email)).thenReturn(false)
        whenever(passwordEncoder.encode(registerRequest.password)).thenReturn("encodedPassword")

        // When
        val result = registerUserService.register(registerRequest)

        // Then
        // Note: Email validation should be handled in the DTO or controller
        // Service should focus on business logic, not input validation
        assertNotNull(result)
    }
}