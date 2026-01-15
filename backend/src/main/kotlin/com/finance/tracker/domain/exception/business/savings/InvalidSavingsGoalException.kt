package com.financetracker.exception.savings

import com.financetracker.exception.DomainException
import java.math.BigDecimal
import java.time.LocalDate

/**
 * Thrown when a savings goal is invalid or violates business rules
 */
class InvalidSavingsGoalException(
    message: String,
    code: String = "INVALID_SAVINGS_GOAL",
    details: Map<String, Any>? = null
) : DomainException(message, code, details) {
    
    companion object {
        fun invalidTargetAmount(targetAmount: BigDecimal): InvalidSavingsGoalException {
            return InvalidSavingsGoalException(
                message = "Invalid target amount: $targetAmount. Must be greater than zero.",
                code = "INVALID_TARGET_AMOUNT",
                details = mapOf(
                    "targetAmount" to targetAmount,
                    "validationRule" to "targetAmount > 0"
                )
            )
        }
        
        fun invalidCurrentAmount(currentAmount: BigDecimal, targetAmount: BigDecimal): InvalidSavingsGoalException {
            return InvalidSavingsGoalException(
                message = "Current amount ($currentAmount) cannot exceed target amount ($targetAmount)",
                code = "INVALID_CURRENT_AMOUNT",
                details = mapOf(
                    "currentAmount" to currentAmount,
                    "targetAmount" to targetAmount,
                    "excess" to currentAmount.subtract(targetAmount),
                    "validationRule" to "currentAmount <= targetAmount"
                )
            )
        }
        
        fun invalidTargetDate(targetDate: LocalDate, reason: String): InvalidSavingsGoalException {
            return InvalidSavingsGoalException(
                message = "Invalid target date: $targetDate. Reason: $reason",
                code = "INVALID_TARGET_DATE",
                details = mapOf(
                    "targetDate" to targetDate.toString(),
                    "currentDate" to LocalDate.now().toString(),
                    "reason" to reason,
                    "validationRule" to "targetDate > currentDate"
                )
            )
        }
        
        fun dateInPast(targetDate: LocalDate): InvalidSavingsGoalException {
            return invalidTargetDate(
                targetDate = targetDate,
                reason = "Target date cannot be in the past"
            )
        }
        
        fun dateTooFar(targetDate: LocalDate, maxYears: Int): InvalidSavingsGoalException {
            val maxAllowedDate = LocalDate.now().plusYears(maxYears.toLong())
            return InvalidSavingsGoalException(
                message = "Target date ($targetDate) cannot be more than $maxYears years in the future. Maximum: $maxAllowedDate",
                code = "TARGET_DATE_TOO_FAR",
                details = mapOf(
                    "targetDate" to targetDate.toString(),
                    "maxAllowedDate" to maxAllowedDate.toString(),
                    "maxYears" to maxYears,
                    "validationRule" to "targetDate <= currentDate + $maxYears years"
                )
            )
        }
        
        fun insufficientMonthlyContribution(
            targetAmount: BigDecimal,
            targetDate: LocalDate,
            currentAmount: BigDecimal
        ): InvalidSavingsGoalException {
            val monthsRemaining = calculateMonthsBetween(LocalDate.now(), targetDate)
            val totalNeeded = targetAmount.subtract(currentAmount)
            val requiredMonthly = totalNeeded.divide(BigDecimal(monthsRemaining), 2, java.math.RoundingMode.HALF_UP)
            
            return InvalidSavingsGoalException(
                message = "Monthly contribution too low. Required at least $requiredMonthly per month to reach target",
                code = "INSUFFICIENT_MONTHLY_CONTRIBUTION",
                details = mapOf(
                    "targetAmount" to targetAmount,
                    "currentAmount" to currentAmount,
                    "targetDate" to targetDate.toString(),
                    "monthsRemaining" to monthsRemaining,
                    "totalNeeded" to totalNeeded,
                    "requiredMonthly" to requiredMonthly,
                    "validationRule" to "monthlyContribution >= requiredMonthly"
                )
            )
        }
        
        fun duplicateGoalName(userId: String, goalName: String): InvalidSavingsGoalException {
            return InvalidSavingsGoalException(
                message = "Savings goal with name '$goalName' already exists for user '$userId'",
                code = "DUPLICATE_GOAL_NAME",
                details = mapOf(
                    "userId" to userId,
                    "goalName" to goalName,
                    "suggestion" to "Use a different goal name"
                )
            )
        }
        
        fun invalidContributionAmount(amount: BigDecimal): InvalidSavingsGoalException {
            return InvalidSavingsGoalException(
                message = "Invalid contribution amount: $amount. Must be positive.",
                code = "INVALID_CONTRIBUTION_AMOUNT",
                details = mapOf(
                    "amount" to amount,
                    "validationRule" to "amount > 0"
                )
            )
        }
        
        fun exceedsTargetAmount(
            goalId: String,
            currentAmount: BigDecimal,
            targetAmount: BigDecimal,
            contribution: BigDecimal
        ): InvalidSavingsGoalException {
            val newAmount = currentAmount.add(contribution)
            return InvalidSavingsGoalException(
                message = "Contribution would exceed target amount. Current: $currentAmount, Target: $targetAmount, Contribution: $contribution",
                code = "CONTRIBUTION_EXCEEDS_TARGET",
                details = mapOf(
                    "goalId" to goalId,
                    "currentAmount" to currentAmount,
                    "targetAmount" to targetAmount,
                    "contribution" to contribution,
                    "newAmount" to newAmount,
                    "excess" to newAmount.subtract(targetAmount),
                    "validationRule" to "currentAmount + contribution <= targetAmount"
                )
            )
        }
        
        private fun calculateMonthsBetween(start: LocalDate, end: LocalDate): Int {
            return ((end.year - start.year) * 12) + (end.monthValue - start.monthValue)
        }
    }
}