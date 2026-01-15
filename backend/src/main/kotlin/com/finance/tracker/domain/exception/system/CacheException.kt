package com.financetracker.exception.system

import com.financetracker.exception.DomainException

/**
 * Thrown when cache operations fail
 */
class CacheException(
    cacheName: String,
    operation: String,
    key: String? = null,
    cause: Throwable? = null
) : SystemException(
    message = buildMessage(cacheName, operation, key),
    code = "CACHE_ERROR",
    details = buildDetails(cacheName, operation, key),
    cause = cause
) {
    companion object {
        private fun buildMessage(cacheName: String, operation: String, key: String?): String {
            return key?.let { "Cache error in '$cacheName' during $operation for key '$key'" }
                ?: "Cache error in '$cacheName' during $operation"
        }
        
        private fun buildDetails(cacheName: String, operation: String, key: String?): Map<String, Any> {
            val details = mutableMapOf<String, Any>(
                "cacheName" to cacheName,
                "operation" to operation,
                "timestamp" to System.currentTimeMillis()
            )
            
            key?.let { details["key"] = it }
            
            details["suggestion"] = "Check cache configuration and connection"
            return details
        }
        
        fun connectionFailed(cacheName: String, operation: String, cause: Throwable): CacheException {
            return CacheException(
                cacheName = cacheName,
                operation = operation,
                cause = cause
            ).apply {
                this.message = "Cache connection failed for '$cacheName' during $operation"
                this.details?.plus(
                    mapOf(
                        "errorType" to "CONNECTION_FAILED",
                        "suggestion" to "Check cache server status and network connectivity"
                    )
                )
            }
        }
        
        fun timeout(cacheName: String, operation: String, key: String, timeoutMillis: Long): CacheException {
            return CacheException(
                cacheName = cacheName,
                operation = operation,
                key = key,
                cause = null
            ).apply {
                this.message = "Cache operation timeout after ${timeoutMillis}ms in '$cacheName' during $operation for key '$key'"
                this.details?.plus(
                    mapOf(
                        "errorType" to "TIMEOUT",
                        "timeoutMillis" to timeoutMillis,
                        "suggestion" to "Optimize cache operations or increase timeout"
                    )
                )
            }
        }
        
        fun serializationError(cacheName: String, operation: String, key: String, value: Any): CacheException {
            return CacheException(
                cacheName = cacheName,
                operation = operation,
                key = key
            ).apply {
                this.message = "Serialization error in '$cacheName' during $operation for key '$key'"
                this.details?.plus(
                    mapOf(
                        "errorType" to "SERIALIZATION_ERROR",
                        "valueType" to value::class.simpleName,
                        "suggestion" to "Ensure objects are serializable and compatible with cache format"
                    )
                )
            }
        }
        
        fun deserializationError(cacheName: String, operation: String, key: String): CacheException {
            return CacheException(
                cacheName = cacheName,
                operation = operation,
                key = key
            ).apply {
                this.message = "Deserialization error in '$cacheName' during $operation for key '$key'"
                this.details?.plus(
                    mapOf(
                        "errorType" to "DESERIALIZATION_ERROR",
                        "suggestion" to "Cache data may be corrupted or format changed"
                    )
                )
            }
        }
        
        fun evictionFailed(cacheName: String, key: String): CacheException {
            return CacheException(
                cacheName = cacheName,
                operation = "EVICTION",
                key = key
            ).apply {
                this.message = "Failed to evict key '$key' from cache '$cacheName'"
                this.details?.plus(
                    mapOf(
                        "errorType" to "EVICTION_FAILED",
                        "suggestion" to "Check cache eviction policies and memory limits"
                    )
                )
            }
        }
        
        fun cacheFull(cacheName: String, maxSize: Long, currentSize: Long): CacheException {
            return CacheException(
                cacheName = cacheName,
                operation = "WRITE"
            ).apply {
                this.message = "Cache '$cacheName' is full. Max size: $maxSize, Current: $currentSize"
                this.details?.plus(
                    mapOf(
                        "errorType" to "CACHE_FULL",
                        "maxSize" to maxSize,
                        "currentSize" to currentSize,
                        "suggestion" to "Increase cache size or implement better eviction strategy"
                    )
                )
            }
        }
    }
}