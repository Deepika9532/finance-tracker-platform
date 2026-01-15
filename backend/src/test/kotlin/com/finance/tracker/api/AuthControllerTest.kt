package com.finance.tracker.api

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.finance.tracker.dto.AuthRequest
import com.finance.tracker.dto.AuthResponse
import com.finance.tracker.dto.RegisterRequest
import com.finance.tracker.exception.UserAlreadyExistsException
import com.finance.tracker.service.AuthService
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.MediaType
import org.springframework.test.context.junit.jupiter.SpringExtension
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*

@ExtendWith(SpringExtension::class)
@WebMvcTest(AuthController::class)
class AuthControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockBean
    private lateinit var authService: AuthService

    private val objectMapper = jacksonObjectMapper()

    @Test
    fun `register should return 201 when registration is successful`() {
        val registerRequest = RegisterRequest(
            email = "test@example.com",
            password = "Password123!",
            name = "Test User"
        )

        val authResponse = AuthResponse(
            accessToken = "access-token",
            refreshToken = "refresh-token",
            expiresIn = 86400000L
        )

        whenever(authService.register(any())).thenReturn(authResponse)

        mockMvc.perform(
            post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.accessToken").value("access-token"))
            .andExpect(jsonPath("$.refreshToken").value("refresh-token"))
    }

    @Test
    fun `register should return 400 when user already exists`() {
        val registerRequest = RegisterRequest(
            email = "existing@example.com",
            password = "Password123!",
            name = "Existing User"
        )

        whenever(authService.register(any())).thenThrow(UserAlreadyExistsException("User already exists"))

        mockMvc.perform(
            post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest))
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.message").value("User already exists"))
    }

    @Test
    fun `login should return 200 when credentials are valid`() {
        val authRequest = AuthRequest(
            email = "test@example.com",
            password = "Password123!"
        )

        val authResponse = AuthResponse(
            accessToken = "access-token",
            refreshToken = "refresh-token",
            expiresIn = 86400000L
        )

        whenever(authService.authenticate(any())).thenReturn(authResponse)

        mockMvc.perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(authRequest))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.accessToken").value("access-token"))
    }

    @Test
    fun `login should return 401 when credentials are invalid`() {
        val authRequest = AuthRequest(
            email = "wrong@example.com",
            password = "WrongPassword123!"
        )

        whenever(authService.authenticate(any()))
            .thenThrow(org.springframework.security.authentication.BadCredentialsException("Invalid credentials"))

        mockMvc.perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(authRequest))
        )
            .andExpect(status().isUnauthorized)
    }

    @Test
    fun `refresh token should return 200 when token is valid`() {
        val refreshRequest = mapOf("refreshToken" to "valid-refresh-token")
        val authResponse = AuthResponse(
            accessToken = "new-access-token",
            refreshToken = "new-refresh-token",
            expiresIn = 86400000L
        )

        whenever(authService.refreshToken(any())).thenReturn(authResponse)

        mockMvc.perform(
            post("/api/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(refreshRequest))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.accessToken").value("new-access-token"))
    }

    @Test
    fun `logout should return 200`() {
        doNothing().whenever(authService).logout(any())

        mockMvc.perform(
            post("/api/auth/logout")
                .header("Authorization", "Bearer valid-token")
        )
            .andExpect(status().isOk)
    }
}