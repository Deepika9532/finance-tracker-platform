package com.finance.tracker.infrastructure.ml

import com.fasterxml.jackson.databind.ObjectMapper
import com.finance.tracker.dto.MlPredictionRequest
import com.finance.tracker.dto.MlPredictionResponse
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.web.reactive.function.client.WebClient
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

class MlPredictionClientTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var mlPredictionClient: MlPredictionClient
    private lateinit var objectMapper: ObjectMapper

    @BeforeEach
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()
        
        objectMapper = ObjectMapper()
        
        val webClient = WebClient.builder()
            .baseUrl(mockWebServer.url("/").toString())
            .build()
            
        mlPredictionClient = MlPredictionClient(
            webClient = webClient,
            mlServiceUrl = mockWebServer.url("/").toString(),
            mlServiceEnabled = true,
            predictionTimeout = 5000L
        )
    }

    @AfterEach
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `predictSpending should return predictions when service responds successfully`() {
        // Given
        val userId = UUID.randomUUID()
        val request = MlPredictionRequest(
            userId = userId,
            historicalMonths = 6,
            predictionMonths = 3
        )

        val expectedResponse = MlPredictionResponse(
            userId = userId,
            predictions = mapOf(
                "Groceries" to BigDecimal("550.00"),
                "Entertainment" to BigDecimal("320.00")
            ),
            confidenceScores = mapOf(
                "Groceries" to 0.85,
                "Entertainment" to 0.75
            ),
            nextMonthTotal = BigDecimal("870.00"),
            overallConfidence = 0.80,
            generatedAt = LocalDate.now()
        )

        val mockResponse = MockResponse()
            .setResponseCode(200)
            .setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .setBody(objectMapper.writeValueAsString(expectedResponse))

        mockWebServer.enqueue(mockResponse)

        // When
        val result = mlPredictionClient.predictSpending(request)

        // Then
        assertNotNull(result)
        assertEquals(userId, result.userId)
        assertEquals(2, result.predictions.size)
        assertEquals(BigDecimal("550.00"), result.predictions["Groceries"])
        assertEquals(0.80, result.overallConfidence)
    }

    @Test
    fun `predictSpending should throw exception when service returns error`() {
        // Given
        val request = MlPredictionRequest(
            userId = UUID.randomUUID(),
            historicalMonths = 6,
            predictionMonths = 3
        )

        val mockResponse = MockResponse()
            .setResponseCode(500)
            .setBody("Internal Server Error")

        mockWebServer.enqueue(mockResponse)

        // When & Then
        assertThrows(RuntimeException::class.java) {
            mlPredictionClient.predictSpending(request)
        }
    }

    @Test
    fun `predictSpending should return null when service is disabled`() {
        // Given
        val disabledClient = MlPredictionClient(
            webClient = WebClient.builder().build(),
            mlServiceUrl = "",
            mlServiceEnabled = false,
            predictionTimeout = 5000L
        )

        val request = MlPredictionRequest(
            userId = UUID.randomUUID(),
            historicalMonths = 6,
            predictionMonths = 3
        )

        // When
        val result = disabledClient.predictSpending(request)

        // Then
        assertNull(result)
    }

    @Test
    fun `predictSpending should handle timeout gracefully`() {
        // Given
        val request = MlPredictionRequest(
            userId = UUID.randomUUID(),
            historicalMonths = 6,
            predictionMonths = 3
        )

        val mockResponse = MockResponse()
            .setResponseCode(200)
            .setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .setBody("{}")
            .throttleBody(1, 10, java.util.concurrent.TimeUnit.SECONDS) // Slow response

        mockWebServer.enqueue(mockResponse)

        // Create client with short timeout
        val shortTimeoutClient = MlPredictionClient(
            webClient = WebClient.builder()
                .baseUrl(mockWebServer.url("/").toString())
                .build(),
            mlServiceUrl = mockWebServer.url("/").toString(),
            mlServiceEnabled = true,
            predictionTimeout = 100L // Very short timeout
        )

        // When & Then
        assertThrows(RuntimeException::class.java) {
            shortTimeoutClient.predictSpending(request)
        }
    }

    @Test
    fun `predictSpending should include request body correctly`() {
        // Given
        val userId = UUID.randomUUID()
        val request = MlPredictionRequest(
            userId = userId,
            historicalMonths = 12,
            predictionMonths = 6,
            includeCategories = listOf("Groceries", "Entertainment", "Transportation"),
            excludeCategories = listOf("One-time")
        )

        val expectedResponse = MlPredictionResponse(
            userId = userId,
            predictions = emptyMap(),
            confidenceScores = emptyMap(),
            nextMonthTotal = BigDecimal.ZERO,
            overallConfidence = 0.0,
            generatedAt = LocalDate.now()
        )

        val mockResponse = MockResponse()
            .setResponseCode(200)
            .setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .setBody(objectMapper.writeValueAsString(expectedResponse))

        mockWebServer.enqueue(mockResponse)

        // When
        val result = mlPredictionClient.predictSpending(request)

        // Then
        assertNotNull(result)
        
        // Verify request body was sent correctly
        val recordedRequest = mockWebServer.takeRequest()
        val requestBody = recordedRequest.body.readUtf8()
        val parsedRequest = objectMapper.readValue(requestBody, MlPredictionRequest::class.java)
        
        assertEquals(userId, parsedRequest.userId)
        assertEquals(12, parsedRequest.historicalMonths)
        assertEquals(6, parsedRequest.predictionMonths)
        assertEquals(listOf("Groceries", "Entertainment", "Transportation"), parsedRequest.includeCategories)
        assertEquals(listOf("One-time"), parsedRequest.excludeCategories)
    }

    @Test
    fun `predictSpending should handle empty predictions`() {
        // Given
        val userId = UUID.randomUUID()
        val request = MlPredictionRequest(
            userId = userId,
            historicalMonths = 6,
            predictionMonths = 3
        )

        val expectedResponse = MlPredictionResponse(
            userId = userId,
            predictions = emptyMap(),
            confidenceScores = emptyMap(),
            nextMonthTotal = BigDecimal.ZERO,
            overallConfidence = 0.0,
            generatedAt = LocalDate.now()
        )

        val mockResponse = MockResponse()
            .setResponseCode(200)
            .setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .setBody(objectMapper.writeValueAsString(expectedResponse))

        mockWebServer.enqueue(mockResponse)

        // When
        val result = mlPredictionClient.predictSpending(request)

        // Then
        assertNotNull(result)
        assertTrue(result.predictions.isEmpty())
        assertEquals(BigDecimal.ZERO, result.nextMonthTotal)
        assertEquals(0.0, result.overallConfidence)
    }

    @Test
    fun `predictSpending should handle malformed JSON response`() {
        // Given
        val request = MlPredictionRequest(
            userId = UUID.randomUUID(),
            historicalMonths = 6,
            predictionMonths = 3
        )

        val mockResponse = MockResponse()
            .setResponseCode(200)
            .setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .setBody("{ invalid json }")

        mockWebServer.enqueue(mockResponse)

        // When & Then
        assertThrows(RuntimeException::class.java) {
            mlPredictionClient.predictSpending(request)
        }
    }

    @Test
    fun `predictSpending should include authentication headers when configured`() {
        // Given
        val authenticatedClient = MlPredictionClient(
            webClient = WebClient.builder()
                .baseUrl(mockWebServer.url("/").toString())
                .defaultHeader("Authorization", "Bearer ml-api-key")
                .build(),
            mlServiceUrl = mockWebServer.url("/").toString(),
            mlServiceEnabled = true,
            predictionTimeout = 5000L
        )

        val request = MlPredictionRequest(
            userId = UUID.randomUUID(),
            historicalMonths = 6,
            predictionMonths = 3
        )

        val expectedResponse = MlPredictionResponse(
            userId = request.userId,
            predictions = emptyMap(),
            confidenceScores = emptyMap(),
            nextMonthTotal = BigDecimal.ZERO,
            overallConfidence = 0.0,
            generatedAt = LocalDate.now()
        )

        val mockResponse = MockResponse()
            .setResponseCode(200)
            .setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .setBody(objectMapper.writeValueAsString(expectedResponse))

        mockWebServer.enqueue(mockResponse)

        // When
        val result = authenticatedClient.predictSpending(request)

        // Then
        assertNotNull(result)
        
        // Verify authentication header was sent
        val recordedRequest = mockWebServer.takeRequest()
        assertEquals("Bearer ml-api-key", recordedRequest.headers["Authorization"])
    }

    @Test
    fun `predictSpending should retry on network failure when retry enabled`() {
        // Given
        val clientWithRetry = MlPredictionClient(
            webClient = WebClient.builder()
                .baseUrl(mockWebServer.url("/").toString())
                .build(),
            mlServiceUrl = mockWebServer.url("/").toString(),
            mlServiceEnabled = true,
            predictionTimeout = 5000L,
            maxRetries = 3
        )

        val request = MlPredictionRequest(
            userId = UUID.randomUUID(),
            historicalMonths = 6,
            predictionMonths = 3
        )

        // First two requests fail, third succeeds
        mockWebServer.enqueue(MockResponse().setResponseCode(500))
        mockWebServer.enqueue(MockResponse().setResponseCode(500))
        
        val expectedResponse = MlPredictionResponse(
            userId = request.userId,
            predictions = mapOf("Test" to BigDecimal("100.00")),
            confidenceScores = mapOf("Test" to 0.8),
            nextMonthTotal = BigDecimal("100.00"),
            overallConfidence = 0.8,
            generatedAt = LocalDate.now()
        )
        
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .setBody(objectMapper.writeValueAsString(expectedResponse))
        )

        // When
        val result = clientWithRetry.predictSpending(request)

        // Then
        assertNotNull(result)
        assertEquals(1, result.predictions.size)
        
        // Verify 3 requests were made
        assertEquals(3, mockWebServer.requestCount)
    }

    @Test
    fun `predictSpending should cache responses when cache enabled`() {
        // Given
        val userId = UUID.randomUUID()
        val request = MlPredictionRequest(
            userId = userId,
            historicalMonths = 6,
            predictionMonths = 3
        )

        val expectedResponse = MlPredictionResponse(
            userId = userId,
            predictions = mapOf("Cached" to BigDecimal("100.00")),
            confidenceScores = mapOf("Cached" to 0.9),
            nextMonthTotal = BigDecimal("100.00"),
            overallConfidence = 0.9,
            generatedAt = LocalDate.now()
        )

        val mockResponse = MockResponse()
            .setResponseCode(200)
            .setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .setBody(objectMapper.writeValueAsString(expectedResponse))

        // Enqueue response only once
        mockWebServer.enqueue(mockResponse)

        // When - call twice
        val result1 = mlPredictionClient.predictSpending(request)
        val result2 = mlPredictionClient.predictSpending(request)

        // Then - second call should hit cache (only one request)
        assertNotNull(result1)
        assertNotNull(result2)
        assertEquals(1, mockWebServer.requestCount) // Only one actual request
        
        // Note: This test assumes caching is implemented in the client
        // In real implementation, you'd verify caching behavior
    }
}