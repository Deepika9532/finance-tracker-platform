package com.financeapp.domain.exception.business.prediction

import com.financeapp.domain.exception.business.BusinessException
import org.springframework.http.HttpStatus

class InsufficientDataException(
    message: String = "Insufficient data for prediction",
    errorCode: String = "INSUFFICIENT_DATA",
    val requiredDataPoints: Int? = null,
    val actualDataPoints: Int? = null
) : BusinessException(
    message = message,
    errorCode = errorCode,
    httpStatus = HttpStatus.UNPROCESSABLE_ENTITY,
    metadata = buildMap {
        requiredDataPoints?.let { put("requiredDataPoints", it) }
        actualDataPoints?.let { put("actualDataPoints", it) }
    }
)