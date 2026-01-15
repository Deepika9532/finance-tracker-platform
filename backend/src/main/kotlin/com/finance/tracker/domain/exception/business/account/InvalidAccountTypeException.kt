package com.financetracker.exception.account

import com.financetracker.exception.DomainException

/**
 * Thrown when an invalid account type is provided or account type operation is not allowed
 */
class InvalidAccountTypeException(
    message: String,
    code: String = "INVALID_ACCOUNT_TYPE",
    details: Map<String, Any>? = null
) : DomainException(message, code, details) {
    
    companion object {
        fun invalidType(providedType: String, allowedTypes: List<String>): InvalidAccountTypeException {
            return InvalidAccountTypeException(
                message = "Invalid account type: '$providedType'. Allowed types: ${allowedTypes.joinToString(", ")}",
                code = "INVALID_ACCOUNT_TYPE",
                details = mapOf(
                    "providedType" to providedType,
                    "allowedTypes" to allowedTypes,
                    "suggestion" to "Use one of the supported account types"
                )
            )
        }
        
        fun operationNotAllowed(
            accountId: String,
            accountType: String,
            operation: String,
            reason: String
        ): InvalidAccountTypeException {
            return InvalidAccountTypeException(
                message = "Operation '$operation' not allowed for account type '$accountType'. Reason: $reason",
                code = "ACCOUNT_OPERATION_NOT_ALLOWED",
                details = mapOf(
                    "accountId" to accountId,
                    "accountType" to accountType,
                    "operation" to operation,
                    "reason" to reason,
                    "suggestion" to "Check account type constraints before performing this operation"
                )
            )
        }
        
        fun typeMismatch(
            sourceAccountType: String,
            targetAccountType: String,
            operation: String
        ): InvalidAccountTypeException {
            return InvalidAccountTypeException(
                message = "Cannot perform '$operation' between '$sourceAccountType' and '$targetAccountType' accounts",
                code = "ACCOUNT_TYPE_MISMATCH",
                details = mapOf(
                    "sourceAccountType" to sourceAccountType,
                    "targetAccountType" to targetAccountType,
                    "operation" to operation,
                    "suggestion" to "Ensure both accounts support the requested operation"
                )
            )
        }
        
        fun conversionNotAllowed(
            currentType: String,
            targetType: String,
            reason: String
        ): InvalidAccountTypeException {
            return InvalidAccountTypeException(
                message = "Cannot convert account from '$currentType' to '$targetType'. Reason: $reason",
                code = "ACCOUNT_CONVERSION_NOT_ALLOWED",
                details = mapOf(
                    "currentType" to currentType,
                    "targetType" to targetType,
                    "reason" to reason,
                    "suggestion" to "Create a new account with the desired type instead"
                )
            )
        }
        
        fun unsupportedFeature(
            accountType: String,
            feature: String
        ): InvalidAccountTypeException {
            return InvalidAccountTypeException(
                message = "Feature '$feature' is not supported for account type '$accountType'",
                code = "UNSUPPORTED_ACCOUNT_FEATURE",
                details = mapOf(
                    "accountType" to accountType,
                    "feature" to feature,
                    "suggestion" to "Upgrade to a different account type to access this feature"
                )
            )
        }
        
        fun invalidCurrencyForType(
            accountType: String,
            currencyCode: String
        ): InvalidAccountTypeException {
            return InvalidAccountTypeException(
                message = "Currency '$currencyCode' is not supported for account type '$accountType'",
                code = "INVALID_CURRENCY_FOR_ACCOUNT_TYPE",
                details = mapOf(
                    "accountType" to accountType,
                    "currencyCode" to currencyCode,
                    "suggestion" to "Check allowed currencies for this account type"
                )
            )
        }
        
        fun minimumBalanceViolation(
            accountId: String,
            accountType: String,
            currentBalance: java.math.BigDecimal,
            requiredMinimum: java.math.BigDecimal
        ): InvalidAccountTypeException {
            return InvalidAccountTypeException(
                message = "Account type '$accountType' requires minimum balance of $requiredMinimum. " +
                         "Current balance: $currentBalance",
                code = "MINIMUM_BALANCE_VIOLATION",
                details = mapOf(
                    "accountId" to accountId,
                    "accountType" to accountType,
                    "currentBalance" to currentBalance,
                    "requiredMinimum" to requiredMinimum,
                    "deficit" to requiredMinimum.subtract(currentBalance),
                    "suggestion" to "Add funds to meet the minimum balance requirement"
                )
            )
        }
        
        fun maximumBalanceExceeded(
            accountId: String,
            accountType: String,
            currentBalance: java.math.BigDecimal,
            maximumAllowed: java.math.BigDecimal
        ): InvalidAccountTypeException {
            return InvalidAccountTypeException(
                message = "Account type '$accountType' has maximum balance limit of $maximumAllowed. " +
                         "Current balance: $currentBalance",
                code = "MAXIMUM_BALANCE_EXCEEDED",
                details = mapOf(
                    "accountId" to accountId,
                    "accountType" to accountType,
                    "currentBalance" to currentBalance,
                    "maximumAllowed" to maximumAllowed,
                    "exceededBy" to currentBalance.subtract(maximumAllowed),
                    "suggestion" to "Withdraw funds or upgrade to a different account type"
                )
            )
        }
    }
}