package com.financetracker.exception.savings

import com.financetracker.exception.DomainException
import java.time.LocalDate

/**
 * Thrown when a savings goal cannot be found by the provided identifier
 */
class SavingsGoalNotFoundException(
    goalId: String? = null,
    userId: String? = null,
    goalName: String? = null
) : DomainException(
    message = buildMessage(goalId, userId, goalName),
    code = "SAVINGS_GOAL_NOT_FOUND",
    details = buildDetails(goalId, userId, goalName)
) {
    companion object {
        private fun buildMessage(
            goalId: String?,
            userId: String?,
            goalName: String?
        ): String {
            return when {
                goalId != null && userId != null -> 
                    "Savings goal with ID '$goalId' not found for user '$userId'"
                goalId != null -> 
                    "Savings goal with ID '$goalId' not found"
                userId != null && goalName != null -> 
                    "Savings goal '$goalName' not found for user '$userId'"
                userId != null -> 
                    "No savings goals found for user '$userId'"
                goalName != null -> 
                    "Savings goal '$goalName' not found"
                else -> "Savings goal not found"
            }
        }
        
        private fun buildDetails(
            goalId: String?,
            userId: String?,
            goalName: String?
        ): Map<String, Any> {
            val details = mutableMapOf<String, Any>()
            goalId?.let { details["goalId"] = it }
            userId?.let { details["userId"] = it }
            goalName?.let { details["goalName"] = it }
            details["entityType"] = "SAVINGS_GOAL"
            return details
        }
    }
    
    constructor(goalId: Long) : this(goalId.toString())
    constructor(goalId: Long, userId: String) : this(goalId.toString(), userId)
    
    companion object Factory {
        fun byUserId(userId: String): SavingsGoalNotFoundException {
            return SavingsGoalNotFoundException(userId = userId)
        }
        
        fun byGoalName(userId: String, goalName: String): SavingsGoalNotFoundException {
            return SavingsGoalNotFoundException(
                userId = userId,
                goalName = goalName
            )
        }
    }
}