package com.financetracker.exception.account

import com.financetracker.exception.DomainException

/**
 * Thrown when an account cannot be found by the provided identifier
 */
class AccountNotFoundException(
    accountId: String? = null,
    userId: String? = null,
    accountNumber: String? = null
) : DomainException(
    message = buildMessage(accountId, userId, accountNumber),
    code = "ACCOUNT_NOT_FOUND",
    details = buildDetails(accountId, userId, accountNumber)
) {
    companion object {
        private fun buildMessage(
            accountId: String?,
            userId: String?,
            accountNumber: String?
        ): String {
            return when {
                accountId != null && userId != null -> 
                    "Account with ID '$accountId' not found for user '$userId'"
                accountId != null -> 
                    "Account with ID '$accountId' not found"
                userId != null && accountNumber != null -> 
                    "Account '$accountNumber' not found for user '$userId'"
                accountNumber != null -> 
                    "Account with number '$accountNumber' not found"
                userId != null -> 
                    "No accounts found for user '$userId'"
                else -> "Account not found"
            }
        }
        
        private fun buildDetails(
            accountId: String?,
            userId: String?,
            accountNumber: String?
        ): Map<String, Any> {
            val details = mutableMapOf<String, Any>()
            accountId?.let { details["accountId"] = it }
            userId?.let { details["userId"] = it }
            accountNumber?.let { details["accountNumber"] = it }
            details["entityType"] = "ACCOUNT"
            return details
        }
    }
    
    constructor(accountId: Long) : this(accountId.toString())
    constructor(accountId: Long, userId: String) : this(accountId.toString(), userId)
    
    companion object Factory {
        fun byUserId(userId: String): AccountNotFoundException {
            return AccountNotFoundException(userId = userId)
        }
        
        fun byAccountNumber(userId: String, accountNumber: String): AccountNotFoundException {
            return AccountNotFoundException(
                userId = userId,
                accountNumber = accountNumber
            )
        }
    }
}