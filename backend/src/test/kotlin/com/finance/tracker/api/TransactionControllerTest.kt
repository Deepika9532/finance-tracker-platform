package com.finance.tracker.api

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.finance.tracker.dto.TransactionDTO
import com.finance.tracker.dto.TransactionFilter
import com.finance.tracker.dto.TransactionSummaryDTO
import com.finance.tracker.enums.TransactionType
import com.finance.tracker.service.TransactionService
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.context.junit.jupiter.SpringExtension
import org.springframework.test.web.servlet.MockMvc
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*

@ExtendWith(SpringExtension::class)
@WebMvcTest(TransactionController::class)
@WithMockUser(username = "test@example.com")
class TransactionControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockBean
    private lateinit var transactionService: TransactionService

    private val objectMapper = jacksonObjectMapper()

    @Test
    fun `createTransaction should return 201`() {
        val transactionDTO = TransactionDTO(
            id = null,
            amount = BigDecimal("150.50"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = "Weekly groceries",
            date = LocalDate.now(),
            userId = UUID.randomUUID()
        )

        val createdTransaction = transactionDTO.copy(id = UUID.randomUUID())

        whenever(transactionService.createTransaction(any(), any())).thenReturn(createdTransaction)

        mockMvc.perform(
            post("/api/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(transactionDTO))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.description").value("Weekly groceries"))
    }

    @Test
    fun `getTransaction should return 200`() {
        val transactionId = UUID.randomUUID()
        val transactionDTO = TransactionDTO(
            id = transactionId,
            amount = BigDecimal("150.50"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = "Weekly groceries",
            date = LocalDate.now(),
            userId = UUID.randomUUID()
        )

        whenever(transactionService.getTransaction(any(), any())).thenReturn(transactionDTO)

        mockMvc.perform(
            get("/api/transactions/$transactionId")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(transactionId.toString()))
            .andExpect(jsonPath("$.description").value("Weekly groceries"))
    }

    @Test
    fun `getTransactions should return 200 with filtered results`() {
        val transactions = listOf(
            TransactionDTO(
                id = UUID.randomUUID(),
                amount = BigDecimal("150.50"),
                type = TransactionType.EXPENSE,
                category = "Groceries",
                description = "Weekly groceries",
                date = LocalDate.now(),
                userId = UUID.randomUUID()
            )
        )

        val page = PageImpl(transactions, PageRequest.of(0, 10), 1)

        whenever(transactionService.getTransactions(any(), any(), any())).thenReturn(page)

        val filter = TransactionFilter(
            startDate = LocalDate.now().minusDays(30),
            endDate = LocalDate.now(),
            categories = listOf("Groceries", "Utilities"),
            minAmount = BigDecimal("0"),
            maxAmount = BigDecimal("1000")
        )

        mockMvc.perform(
            get("/api/transactions")
                .param("page", "0")
                .param("size", "10")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(filter))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.content[0].description").value("Weekly groceries"))
            .andExpect(jsonPath("$.totalElements").value(1))
    }

    @Test
    fun `updateTransaction should return 200`() {
        val transactionId = UUID.randomUUID()
        val transactionDTO = TransactionDTO(
            id = transactionId,
            amount = BigDecimal("200.00"),
            type = TransactionType.EXPENSE,
            category = "Groceries",
            description = "Updated groceries",
            date = LocalDate.now(),
            userId = UUID.randomUUID()
        )

        whenever(transactionService.updateTransaction(any(), any(), any())).thenReturn(transactionDTO)

        mockMvc.perform(
            put("/api/transactions/$transactionId")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(transactionDTO))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.description").value("Updated groceries"))
    }

    @Test
    fun `deleteTransaction should return 204`() {
        val transactionId = UUID.randomUUID()
        doNothing().whenever(transactionService).deleteTransaction(any(), any())

        mockMvc.perform(
            delete("/api/transactions/$transactionId")
        )
            .andExpect(status().isNoContent)
    }

    @Test
    fun `getSummary should return 200`() {
        val summary = TransactionSummaryDTO(
            totalIncome = BigDecimal("5000.00"),
            totalExpenses = BigDecimal("3500.00"),
            netCashFlow = BigDecimal("1500.00"),
            averageMonthlyExpense = BigDecimal("1166.67"),
            topCategories = mapOf("Rent" to BigDecimal("1200.00"), "Groceries" to BigDecimal("600.00"))
        )

        val filter = TransactionFilter(
            startDate = LocalDate.now().minusDays(90),
            endDate = LocalDate.now()
        )

        whenever(transactionService.getSummary(any(), any())).thenReturn(summary)

        mockMvc.perform(
            get("/api/transactions/summary")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(filter))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.totalIncome").value(5000.00))
            .andExpect(jsonPath("$.netCashFlow").value(1500.00))
    }

    @Test
    fun `uploadTransactions should return 200`() {
        val mockFile = org.springframework.mock.web.MockMultipartFile(
            "file",
            "transactions.csv",
            "text/csv",
            "date,amount,category,description\n2024-01-01,100.00,Groceries,Test".toByteArray()
        )

        val importResult = mapOf(
            "successful" to 10,
            "failed" to 2,
            "errors" to listOf("Line 5: Invalid date format")
        )

        whenever(transactionService.importTransactions(any(), any())).thenReturn(importResult)

        mockMvc.perform(
            multipart("/api/transactions/upload")
                .file(mockFile)
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.successful").value(10))
    }
}