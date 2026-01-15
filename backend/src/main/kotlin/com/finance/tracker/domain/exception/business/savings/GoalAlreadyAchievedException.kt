package com.financetracker.exception.savings

import com.financetracker.exception.DomainException
import java.math.BigDecimal
import java.time.LocalDate

/**
 * Thrown when attempting to modify or contribute to an already achieved savings goal
 */
class GoalAlreadyAchievedException(
    goalId: String,
    goalName: String,
    achievedDate: LocalDate,
    targetAmount: BigDecimal,
    currentAmount: BigDecimal
) : DomainException(
    message = "Savings goal '$goalName' has already been achieved on $achievedDate",
    code = "GOAL_ALREADY_ACHIEVED",
    details = buildDetails(goalId, goalName, achievedDate, targetAmount, currentAmount)
) {
    companion object {
        private fun buildDetails(
            goalId: String,
            goalName: String,
            achievedDate: LocalDate,
            targetAmount: BigDecimal,
            currentAmount: BigDecimal
        ): Map<String, Any> {
            return mapOf(
                "goalId" to goalId,
                "goalName" to goalName,
                "achievedDate" to achievedDate.toString(),
                "targetAmount" to targetAmount,
                "currentAmount" to currentAmount,
                "excessAmount" to currentAmount.subtract(targetAmount),
                "daysSinceAchieved" to LocalDate.now().toEpochDay() - achievedDate.toEpochDay(),
                "suggestion" to "Create a new goal or archive this one",
                "allowedOperations" to listOf("VIEW", "ARCHIVE")
            )
        }
        
        fun withExcess(
            goalId: String,
            goalName: String,
            achievedDate: LocalDate,
            targetAmount: BigDecimal,
            currentAmount: BigDecimal,
            attemptedOperation: String
        ): GoalAlreadyAchievedException {
            val excess = currentAmount.subtract(targetAmount)
            return GoalAlreadyAchievedException(
                goalId = goalId,
                goalName = goalName,
                achievedDate = achievedDate,
                targetAmount = targetAmount,
                currentAmount = currentAmount
            ).apply {
                this.details?.plus(
                    mapOf(
                        "attemptedOperation" to attemptedOperation,
                        "excessAmount" to excess,
                        "reason" to "Goal has already been achieved with excess amount of $excess"
                    )
                )
            }
        }
    }
    
    companion object Operations {
        const val OPERATION_CONTRIBUTE = "CONTRIBUTE"
        const val OPERATION_UPDATE_TARGET = "UPDATE_TARGET"
        const val OPERATION_UPDATE_DATE = "UPDATE_DATE"
        const val OPERATION_DELETE = "DELETE"
    }
}