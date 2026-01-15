// src/main/kotlin/com/finance/tracker/api/dto/response/common/GenericResponse.kt
package com.finance.tracker.api.dto.response.common

import com.fasterxml.jackson.annotation.JsonInclude

@JsonInclude(JsonInclude.Include.NON_NULL)
data class GenericResponse(
    val success: Boolean,
    val message: String,
    val code: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val data: Map<String, Any>? = null
)