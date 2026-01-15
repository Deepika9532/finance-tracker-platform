// src/main/kotlin/com/finance/tracker/api/dto/response/common/SuccessResponse.kt
package com.finance.tracker.api.dto.response.common

import com.fasterxml.jackson.annotation.JsonInclude

@JsonInclude(JsonInclude.Include.NON_NULL)
data class SuccessResponse<T>(
    val success: Boolean = true,
    val message: String? = null,
    val data: T? = null,
    val timestamp: Long = System.currentTimeMillis()
)