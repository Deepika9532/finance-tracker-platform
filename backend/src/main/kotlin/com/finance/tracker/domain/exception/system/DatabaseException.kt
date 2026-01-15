package com.financetracker.exception.system

import com.financetracker.exception.DomainException
import java.sql.SQLException

/**
 * Thrown when database operations fail
 */
class DatabaseException(
    operation: String,
    entity: String? = null,
    sqlState: String? = null,
    cause: Throwable? = null
) : SystemException(
    message = buildMessage(operation, entity),
    code = "DATABASE_ERROR",
    details = buildDetails(operation, entity, sqlState),
    cause = cause
) {
    companion object {
        private fun buildMessage(operation: String, entity: String?): String {
            return entity?.let { "Database error during $operation on $entity" }
                ?: "Database error during $operation"
        }
        
        private fun buildDetails(operation: String, entity: String?, sqlState: String?): Map<String, Any> {
            val details = mutableMapOf<String, Any>(
                "operation" to operation,
                "timestamp" to System.currentTimeMillis()
            )
            
            entity?.let { details["entity"] = it }
            sqlState?.let { details["sqlState"] = it }
            
            details["suggestion"] = "Check database connection and query syntax"
            return details
        }
        
        fun constraintViolation(
            operation: String,
            entity: String,
            constraintName: String,
            cause: SQLException
        ): DatabaseException {
            return DatabaseException(
                operation = operation,
                entity = entity,
                sqlState = cause.sqlState,
                cause = cause
            ).apply {
                this.message = "Database constraint violation '$constraintName' during $operation on $entity"
                this.details?.plus(
                    mapOf(
                        "constraintName" to constraintName,
                        "errorType" to "CONSTRAINT_VIOLATION",
                        "suggestion" to "Check unique constraints and foreign key relationships"
                    )
                )
            }
        }
        
        fun deadlockDetected(
            operation: String,
            entity: String,
            cause: SQLException
        ): DatabaseException {
            return DatabaseException(
                operation = operation,
                entity = entity,
                sqlState = cause.sqlState,
                cause = cause
            ).apply {
                this.message = "Database deadlock detected during $operation on $entity"
                this.details?.plus(
                    mapOf(
                        "errorType" to "DEADLOCK",
                        "suggestion" to "Retry the operation with exponential backoff"
                    )
                )
            }
        }
        
        fun connectionFailed(
            operation: String,
            cause: SQLException
        ): DatabaseException {
            return DatabaseException(
                operation = operation,
                sqlState = cause.sqlState,
                cause = cause
            ).apply {
                this.message = "Database connection failed during $operation"
                this.details?.plus(
                    mapOf(
                        "errorType" to "CONNECTION_FAILED",
                        "suggestion" to "Check database server status and connection pool settings"
                    )
                )
            }
        }
        
        fun timeout(
            operation: String,
            entity: String,
            timeoutSeconds: Int,
            cause: SQLException
        ): DatabaseException {
            return DatabaseException(
                operation = operation,
                entity = entity,
                sqlState = cause.sqlState,
                cause = cause
            ).apply {
                this.message = "Database operation timeout after ${timeoutSeconds}s during $operation on $entity"
                this.details?.plus(
                    mapOf(
                        "errorType" to "TIMEOUT",
                        "timeoutSeconds" to timeoutSeconds,
                        "suggestion" to "Optimize query or increase timeout settings"
                    )
                )
            }
        }
        
        fun dataIntegrity(
            operation: String,
            entity: String,
            cause: SQLException
        ): DatabaseException {
            return DatabaseException(
                operation = operation,
                entity = entity,
                sqlState = cause.sqlState,
                cause = cause
            ).apply {
                this.message = "Data integrity violation during $operation on $entity"
                this.details?.plus(
                    mapOf(
                        "errorType" to "DATA_INTEGRITY",
                        "suggestion" to "Check data consistency and referential integrity"
                    )
                )
            }
        }
        
        fun transactionFailed(
            operation: String,
            cause: SQLException
        ): DatabaseException {
            return DatabaseException(
                operation = operation,
                sqlState = cause.sqlState,
                cause = cause
            ).apply {
                this.message = "Transaction failed during $operation"
                this.details?.plus(
                    mapOf(
                        "errorType" to "TRANSACTION_FAILED",
                        "suggestion" to "Ensure all operations in transaction are valid"
                    )
                )
            }
        }
    }
}