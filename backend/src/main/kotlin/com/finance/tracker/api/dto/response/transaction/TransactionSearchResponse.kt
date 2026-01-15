// src/main/kotlin/com/finance/tracker/api/dto/response/transaction/TransactionSearchResponse.kt
package com.finance.tracker.api.dto.response.transaction

data class TransactionSearchResponse(
    val results: List<TransactionResponse>,
    val totalResults: Long,
    val page: Int,
    val pageSize: Int,
    val totalPages: Int,
    val query: String,
    val searchTime: Long,
    val facets: SearchFacets? = null,
    val suggestions: List<String> = emptyList()
)

data class SearchFacets(
    val categories: Map<String, Long>,
    val years: Map<String, Long>,
    val months: Map<String, Long>,
    val types: Map<String, Long>,
    val paymentMethods: Map<String, Long>
)