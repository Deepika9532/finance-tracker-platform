package com.financetracker.exception.system

import com.financetracker.exception.DomainException
import java.time.Duration
import java.time.Instant

/**
 * Thrown when rate limit is exceeded for a service or API
 */
class RateLimitExceededException(
    resource: String,
    limit: Int,
    period: Duration,
    retryAfter: Duration? = null
) : SystemException(
    message = buildMessage(resource, limit, period, retryAfter),
    code = "RATE_LIMIT_EXCEEDED",
    details = buildDetails(resource, limit, period, retryAfter)
) {
    companion object {
        private fun buildMessage(
            resource: String,
            limit: Int,
            period: Duration,
            retryAfter: Duration?
        ): String {
            val base = "Rate limit exceeded for '$resource'. Limit: $limit requests per ${formatDuration(period)}"
            return retryAfter?.let {
                "$base. Retry after ${formatDuration(it)}"
            } ?: base
        }
        
        private fun buildDetails(
            resource: String,
            limit: Int,
            period: Duration,
            retryAfter: Duration?
        ): Map<String, Any> {
            val details = mutableMapOf<String, Any>(
                "resource" to resource,
                "limit" to limit,
                "periodSeconds" to period.seconds,
                "timestamp" to Instant.now().toString(),
                "suggestion" to "Reduce request frequency or implement exponential backoff"
            )
            
            retryAfter?.let {
                details["retryAfterSeconds"] = it.seconds
                details["retryAfterTimestamp"] = Instant.now().plus(it).toString()
            }
            
            return details
        }
        
        private fun formatDuration(duration: Duration): String {
            return when {
                duration.toHours() > 0 -> "${duration.toHours()} hours"
                duration.toMinutes() > 0 -> "${duration.toMinutes()} minutes"
                else -> "${duration.seconds} seconds"
            }
        }
        
        fun apiRateLimit(
            endpoint: String,
            limit: Int,
            period: Duration,
            retryAfter: Duration? = null
        ): RateLimitExceededException {
            return RateLimitExceededException(
                resource = "API:$endpoint",
                limit = limit,
                period = period,
                retryAfter = retryAfter
            )
        }
        
        fun ipRateLimit(
            ipAddress: String,
            limit: Int,
            period: Duration,
            retryAfter: Duration? = null
        ): RateLimitExceededException {
            return RateLimitExceededException(
                resource = "IP:$ipAddress",
                limit = limit,
                period = period,
                retryAfter = retryAfter
            ).apply {
                this.details?.plus("ipAddress" to ipAddress)
            }
        }
        
        fun userRateLimit(
            userId: String,
            limit: Int,
            period: Duration,
            retryAfter: Duration? = null
        ): RateLimitExceededException {
            return RateLimitExceededException(
                resource = "User:$userId",
                limit = limit,
                period = period,
                retryAfter = retryAfter
            ).apply {
                this.details?.plus("userId" to userId)
            }
        }
        
        fun concurrentRequests(
            resource: String,
            maxConcurrent: Int,
            current: Int
        ): RateLimitExceededException {
            return RateLimitExceededException(
                resource = resource,
                limit = maxConcurrent,
                period = Duration.ofSeconds(1)
            ).apply {
                this.message = "Concurrent request limit exceeded for '$resource'. Max: $maxConcurrent, Current: $current"
                this.details?.plus(
                    mapOf(
                        "maxConcurrent" to maxConcurrent,
                        "currentConcurrent" to current,
                        "errorType" to "CONCURRENT_LIMIT_EXCEEDED"
                    )
                )
            }
        }
        
        fun dailyLimit(resource: String, limit: Int, used: Int): RateLimitExceededException {
            return RateLimitExceededException(
                resource = resource,
                limit = limit,
                period = Duration.ofDays(1)
            ).apply {
                this.message = "Daily limit exceeded for '$resource'. Limit: $limit, Used: $used"
                this.details?.plus(
                    mapOf(
                        "dailyLimit" to limit,
                        "usedToday" to used,
                        "remaining" to (limit - used),
                        "errorType" to "DAILY_LIMIT_EXCEEDED"
                    )
                )
            }
        }
    }
}