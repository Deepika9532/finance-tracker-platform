// src/main/kotlin/com/finance/tracker/api/dto/response/common/ApiResponse.kt
package com.finance.tracker.api.dto.response.common

import com.fasterxml.jackson.annotation.JsonInclude
import org.springframework.data.domain.Page

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ApiResponse<T>(
    val success: Boolean = true,
    val message: String? = null,
    val data: T? = null,
    val pagination: PaginationInfo? = null,
    val metadata: Map<String, Any>? = null,
    val timestamp: Long = System.currentTimeMillis()
) {
    companion object {
        fun <T> success(data: T, message: String? = null): ApiResponse<T> {
            return ApiResponse(data = data, message = message)
        }
        
        fun <T> success(message: String): ApiResponse<T> {
            return ApiResponse(message = message)
        }
        
        fun <T> fromPage(page: Page<T>): ApiResponse<List<T>> {
            return ApiResponse(
                data = page.content,
                pagination = PaginationInfo(
                    page = page.number,
                    size = page.size,
                    totalElements = page.totalElements,
                    totalPages = page.totalPages,
                    hasNext = page.hasNext(),
                    hasPrevious = page.hasPrevious()
                )
            )
        }
    }
}

data class PaginationInfo(
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int,
    val hasNext: Boolean,
    val hasPrevious: Boolean
)