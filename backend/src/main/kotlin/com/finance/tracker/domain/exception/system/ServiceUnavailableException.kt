package com.financetracker.exception.system

import com.financetracker.exception.DomainException
import java.time.Duration
import java.time.Instant

/**
 * Thrown when a required service or component is unavailable
 */
class ServiceUnavailableException(
    serviceName: String,
    estimatedRecoveryTime: Duration? = null,
    cause: Throwable? = null
) : SystemException(
    message = buildMessage(serviceName, estimatedRecoveryTime),
    code = "SERVICE_UNAVAILABLE",
    details = buildDetails(serviceName, estimatedRecoveryTime),
    cause = cause
) {
    companion object {
        private fun buildMessage(serviceName: String, estimatedRecoveryTime: Duration?): String {
            val base = "Service '$serviceName' is currently unavailable"
            return estimatedRecoveryTime?.let {
                "$base. Estimated recovery in ${it.toMinutes()} minutes"
            } ?: base
        }
        
        private fun buildDetails(serviceName: String, estimatedRecoveryTime: Duration?): Map<String, Any> {
            val details = mutableMapOf<String, Any>(
                "serviceName" to serviceName,
                "timestamp" to Instant.now().toString(),
                "status" to "UNAVAILABLE"
            )
            
            estimatedRecoveryTime?.let {
                details["estimatedRecoveryTime"] = it.toString()
                details["estimatedRecoveryTimestamp"] = Instant.now().plus(it).toString()
            }
            
            details["suggestion"] = "Please try again later or contact support"
            return details
        }
        
        fun databaseUnavailable(dbName: String, cause: Throwable? = null): ServiceUnavailableException {
            return ServiceUnavailableException(
                serviceName = "Database:$dbName",
                estimatedRecoveryTime = Duration.ofMinutes(5),
                cause = cause
            )
        }
        
        fun cacheUnavailable(cacheName: String, cause: Throwable? = null): ServiceUnavailableException {
            return ServiceUnavailableException(
                serviceName = "Cache:$cacheName",
                estimatedRecoveryTime = Duration.ofMinutes(2),
                cause = cause
            )
        }
        
        fun queueUnavailable(queueName: String, cause: Throwable? = null): ServiceUnavailableException {
            return ServiceUnavailableException(
                serviceName = "Queue:$queueName",
                estimatedRecoveryTime = Duration.ofMinutes(3),
                cause = cause
            )
        }
        
        fun paymentGatewayUnavailable(gatewayName: String, cause: Throwable? = null): ServiceUnavailableException {
            return ServiceUnavailableException(
                serviceName = "PaymentGateway:$gatewayName",
                estimatedRecoveryTime = Duration.ofMinutes(10),
                cause = cause
            )
        }
        
        fun notificationServiceUnavailable(serviceName: String, cause: Throwable? = null): ServiceUnavailableException {
            return ServiceUnavailableException(
                serviceName = "NotificationService:$serviceName",
                estimatedRecoveryTime = Duration.ofMinutes(5),
                cause = cause
            )
        }
        
        fun maintenanceWindow(serviceName: String, endTime: Instant): ServiceUnavailableException {
            val duration = Duration.between(Instant.now(), endTime)
            return ServiceUnavailableException(
                serviceName = serviceName,
                estimatedRecoveryTime = duration
            ).apply {
                this.details?.plus(
                    mapOf(
                        "maintenance" to true,
                        "maintenanceEnd" to endTime.toString(),
                        "reason" to "Scheduled maintenance"
                    )
                )
            }
        }
    }
}