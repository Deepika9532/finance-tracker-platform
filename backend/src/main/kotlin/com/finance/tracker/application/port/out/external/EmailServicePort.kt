package com.example.port.out.external

import java.time.LocalDateTime

/**
 * Output port for Email service operations
 * This interface defines the contract for email functionality
 * Implementation will be in the infrastructure layer
 */
interface EmailServicePort {
    
    // Authentication emails
    fun sendWelcomeEmail(request: WelcomeEmailRequest): EmailResult
    fun sendEmailVerificationEmail(request: EmailVerificationRequest): EmailResult
    fun sendPasswordResetEmail(request: PasswordResetRequest): EmailResult
    fun sendPasswordChangedEmail(request: PasswordChangedRequest): EmailResult
    fun sendPasswordResetConfirmationEmail(request: PasswordResetConfirmationRequest): EmailResult
    fun sendPasswordChangedByAdminEmail(request: PasswordChangedByAdminRequest): EmailResult
    fun sendTwoFactorCodeEmail(request: TwoFactorCodeRequest): EmailResult
    
    // Prediction emails
    fun sendPredictionReminderEmail(request: PredictionReminderRequest): EmailResult
    fun sendPredictionDueEmail(request: PredictionDueRequest): EmailResult
    fun sendPredictionCompletedEmail(request: PredictionCompletedRequest): EmailResult
    fun sendPredictionAccuracyReportEmail(request: AccuracyReportRequest): EmailResult
    
    // Transaction emails
    fun sendTransactionAlertEmail(request: TransactionAlertRequest): EmailResult
    fun sendLargeTransactionNotification(request: LargeTransactionRequest): EmailResult
    fun sendMonthlyTransactionSummary(request: MonthlyTransactionSummaryRequest): EmailResult
    
    // Budget emails
    fun sendBudgetAlertEmail(request: BudgetAlertRequest): EmailResult
    fun sendBudgetExceededEmail(request: BudgetExceededRequest): EmailResult
    fun sendBudgetReportEmail(request: BudgetReportRequest): EmailResult
    fun sendBudgetRenewalReminder(request: BudgetRenewalRequest): EmailResult
    
    // Digest emails
    fun sendWeeklyDigestEmail(request: WeeklyDigestRequest): EmailResult
    fun sendMonthlyDigestEmail(request: MonthlyDigestRequest): EmailResult
    
    // Account management emails
    fun sendAccountDeactivatedEmail(request: AccountDeactivatedRequest): EmailResult
    fun sendAccountReactivatedEmail(request: AccountReactivatedRequest): EmailResult
    fun sendSecurityAlertEmail(request: SecurityAlertRequest): EmailResult
    
    // Batch operations
    fun sendBulkEmails(requests: List<EmailRequest>): BatchEmailResult
    
    // Template operations
    fun renderEmailTemplate(templateName: String, variables: Map<String, Any>): String
    
    // Utility operations
    fun validateEmail(email: String): Boolean
    fun checkEmailDeliverability(email: String): EmailDeliverabilityResult
}

// Base classes
sealed class EmailResult {
    data class Success(val messageId: String, val timestamp: LocalDateTime) : EmailResult()
    data class Failure(val error: String, val errorCode: String?) : EmailResult()
}

data class BatchEmailResult(
    val successful: List<String>, // List of message IDs
    val failed: List<FailedEmail>,
    val totalSent: Int,
    val totalFailed: Int
)

data class FailedEmail(
    val recipient: String,
    val error: String,
    val errorCode: String?
)

data class EmailDeliverabilityResult(
    val isValid: Boolean,
    val isDeliverable: Boolean,
    val reason: String?
)

// Authentication email requests
data class WelcomeEmailRequest(
    val email: String,
    val firstName: String,
    val username: String,
    val verificationLink: String? = null
) : EmailRequest

data class EmailVerificationRequest(
    val email: String,
    val firstName: String,
    val verificationCode: String,
    val verificationLink: String,
    val expiresAt: LocalDateTime
) : EmailRequest

data class PasswordResetRequest(
    val email: String,
    val firstName: String,
    val resetToken: String,
    val resetLink: String,
    val expiresAt: LocalDateTime
) : EmailRequest

data class PasswordChangedRequest(
    val email: String,
    val firstName: String,
    val changedAt: LocalDateTime,
    val ipAddress: String? = null
) : EmailRequest

data class PasswordResetConfirmationRequest(
    val email: String,
    val firstName: String,
    val resetAt: LocalDateTime
) : EmailRequest

data class PasswordChangedByAdminRequest(
    val email: String,
    val firstName: String,
    val changedAt: LocalDateTime,
    val adminName: String
) : EmailRequest

data class TwoFactorCodeRequest(
    val email: String,
    val firstName: String,
    val code: String,
    val expiresAt: LocalDateTime
) : EmailRequest

// Prediction email requests
data class PredictionReminderRequest(
    val email: String,
    val firstName: String,
    val predictionTitle: String,
    val predictionId: Long,
    val targetDate: LocalDateTime,
    val daysUntilDue: Int
) : EmailRequest

data class PredictionDueRequest(
    val email: String,
    val firstName: String,
    val predictionTitle: String,
    val predictionId: Long,
    val targetDate: LocalDateTime
) : EmailRequest

data class PredictionCompletedRequest(
    val email: String,
    val firstName: String,
    val predictionTitle: String,
    val predictionId: Long,
    val wasAccurate: Boolean,
    val completedAt: LocalDateTime
) : EmailRequest

data class AccuracyReportRequest(
    val email: String,
    val firstName: String,
    val accuracyRate: Double,
    val totalPredictions: Int,
    val accuratePredictions: Int,
    val period: String
) : EmailRequest

// Transaction email requests
data class TransactionAlertRequest(
    val email: String,
    val firstName: String,
    val transactionDescription: String,
    val amount: String,
    val transactionDate: LocalDateTime,
    val alertReason: String
) : EmailRequest

data class LargeTransactionRequest(
    val email: String,
    val firstName: String,
    val transactionDescription: String,
    val amount: String,
    val transactionDate: LocalDateTime,
    val threshold: String
) : EmailRequest

data class MonthlyTransactionSummaryRequest(
    val email: String,
    val firstName: String,
    val month: String,
    val year: Int,
    val totalIncome: String,
    val totalExpense: String,
    val netAmount: String,
    val transactionCount: Int
) : EmailRequest

// Budget email requests
data class BudgetAlertRequest(
    val email: String,
    val firstName: String,
    val budgetName: String,
    val budgetId: Long,
    val percentageUsed: Double,
    val spent: String,
    val budgetAmount: String,
    val remaining: String
) : EmailRequest

data class BudgetExceededRequest(
    val email: String,
    val firstName: String,
    val budgetName: String,
    val budgetId: Long,
    val spent: String,
    val budgetAmount: String,
    val excessAmount: String
) : EmailRequest

data class BudgetReportRequest(
    val email: String,
    val firstName: String,
    val period: String,
    val budgetsSummary: List<BudgetSummaryItem>
) : EmailRequest

data class BudgetRenewalRequest(
    val email: String,
    val firstName: String,
    val budgetName: String,
    val budgetId: Long,
    val expiresAt: LocalDateTime,
    val daysRemaining: Int
) : EmailRequest

// Digest email requests
data class WeeklyDigestRequest(
    val email: String,
    val firstName: String,
    val weekStart: LocalDateTime,
    val weekEnd: LocalDateTime,
    val predictionsCreated: Int,
    val predictionsCompleted: Int,
    val transactionsCount: Int,
    val totalSpent: String,
    val highlights: List<String>
) : EmailRequest

data class MonthlyDigestRequest(
    val email: String,
    val firstName: String,
    val month: String,
    val year: Int,
    val accuracyRate: Double,
    val totalPredictions: Int,
    val totalTransactions: Int,
    val budgetPerformance: String,
    val achievements: List<String>
) : EmailRequest

// Account management email requests
data class AccountDeactivatedRequest(
    val email: String,
    val firstName: String,
    val deactivatedAt: LocalDateTime,
    val reason: String?
) : EmailRequest

data class AccountReactivatedRequest(
    val email: String,
    val firstName: String,
    val reactivatedAt: LocalDateTime
) : EmailRequest

data class SecurityAlertRequest(
    val email: String,
    val firstName: String,
    val alertType: String,
    val alertMessage: String,
    val timestamp: LocalDateTime,
    val ipAddress: String?,
    val location: String?
) : EmailRequest

// Supporting data classes
data class BudgetSummaryItem(
    val budgetName: String,
    val spent: String,
    val budgetAmount: String,
    val percentageUsed: Double,
    val status: String
)

// Base interface for all email requests
interface EmailRequest