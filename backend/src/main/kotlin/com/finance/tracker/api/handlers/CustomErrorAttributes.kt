// src/main/kotlin/com/finance/tracker/api/handlers/CustomErrorAttributes.kt
package com.finance.tracker.api.handlers

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.http.HttpServletRequest
import org.springframework.boot.web.error.ErrorAttributeOptions
import org.springframework.boot.web.error.ErrorAttributeOptions.Include
import org.springframework.boot.web.servlet.error.ErrorAttributes
import org.springframework.http.HttpStatus
import org.springframework.web.context.request.WebRequest
import java.time.Instant
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*
import org.springframework.stereotype.Component

@Component
@org.springframework.context.annotation.Primary
open class CustomErrorAttributes(
    private val objectMapper: ObjectMapper
) : ErrorAttributes {

    override fun getErrorAttributes(webRequest: WebRequest, options: ErrorAttributeOptions): MutableMap<String, Any> {
        val errorAttributes = mutableMapOf<String, Any>()
        
        // Get the original error
        val error = getError(webRequest)
        
        // Add timestamp
        errorAttributes["timestamp"] = DateTimeFormatter.ISO_DATE_TIME.format(LocalDateTime.now())
        
        // Add status
        val status = getStatus(webRequest)
        errorAttributes["status"] = status.value()
        errorAttributes["error"] = status.reasonPhrase
        
        // Add error ID for tracing
        errorAttributes["errorId"] = UUID.randomUUID().toString()
        
        // Add message
        errorAttributes["message"] = when {
            error != null -> error.message ?: "An error occurred"
            else -> "Unknown error"
        }
        
        // Add path
        val request = webRequest.getAttribute(
            "jakarta.servlet.error.request_uri",
            WebRequest.SCOPE_REQUEST
        ) as? String
        request?.let { errorAttributes["path"] = it }
        
        // Add error details if enabled
        if (options.isIncluded(Include.EXCEPTION) && error != null) {
            errorAttributes["exception"] = error.javaClass.simpleName
        }
        
        if (options.isIncluded(Include.STACK_TRACE) && error != null) {
            errorAttributes["trace"] = getStackTrace(error)
        }
        
        return errorAttributes
    }
    
    private fun getStatus(webRequest: WebRequest): HttpStatus {
        val statusCode = webRequest.getAttribute(
            "jakarta.servlet.error.status_code",
            WebRequest.SCOPE_REQUEST
        ) as? Int ?: 500
        
        return HttpStatus.valueOf(statusCode)
    }
    
    private fun getStackTrace(error: Throwable): List<String> {
        return error.stackTrace.map { it.toString() }
    }

    override fun getError(webRequest: WebRequest): Throwable? {
        return webRequest.getAttribute(
            "jakarta.servlet.error.exception",
            WebRequest.SCOPE_REQUEST
        ) as? Throwable
    }
}