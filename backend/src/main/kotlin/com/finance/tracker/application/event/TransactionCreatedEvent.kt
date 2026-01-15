package com.finance.tracker.event

import java.time.LocalDate

/**
 * Event emitted when a new transaction is created.
 */
data class TransactionCreatedEvent(
    val transactionId: Long,
    val userId: Long,
    val amount: Double,
    val description: String,
    val date: LocalDate,
    val categoryId: Long,
    val categoryName: String,
    val transactionType: String, // "INCOME" or "EXPENSE"
    val paymentMethod: String? = null,
    val tags: List<String> = emptyList(),
    val isRecurring: Boolean = false,
    val recurrencePattern: String? = null,
    override val metadata: Map<String, Any> = emptyMap()
) : BaseDomainEvent(
    aggregateId = transactionId.toString(),
    aggregateType = "Transaction",
    eventType = "TransactionCreated",
    metadata = metadata + mapOf(
        "userId" to userId,
        "amount" to amount,
        "description" to description,
        "date" to date.toString(),
        "categoryId" to categoryId,
        "categoryName" to categoryName,
        "transactionType" to transactionType,
        "isRecurring" to isRecurring
    )
) {
    init {
        require(amount > 0) { "Amount must be positive" }
        require(description.isNotBlank()) { "Description must not be blank" }
    }
    
    val isIncome: Boolean get() = transactionType == "INCOME"
    val isExpense: Boolean get() = transactionType == "EXPENSE"
    
    fun getFormattedAmount(): String {
        return String.format("%.2f", amount)
    }
    
    fun getCategoryInfo(): Map<String, Any> {
        return mapOf(
            "categoryId" to categoryId,
            "categoryName" to categoryName
        )
    }
}

/**
 * Event emitted when a transaction is updated.
 */
data class TransactionUpdatedEvent(
    val transactionId: Long,
    val userId: Long,
    val oldAmount: Double? = null,
    val newAmount: Double? = null,
    val oldCategoryId: Long? = null,
    val newCategoryId: Long? = null,
    val oldDescription: String? = null,
    val newDescription: String? = null,
    val changes: Map<String, Pair<Any?, Any?>> = emptyMap(),
    override val metadata: Map<String, Any> = emptyMap()
) : BaseDomainEvent(
    aggregateId = transactionId.toString(),
    aggregateType = "Transaction",
    eventType = "TransactionUpdated",
    metadata = metadata + mapOf(
        "userId" to userId,
        "changes" to changes,
        "hasAmountChanged" to (oldAmount != newAmount),
        "hasCategoryChanged" to (oldCategoryId != newCategoryId)
    )
)

/**
 * Event emitted when a transaction is deleted.
 */
data class TransactionDeletedEvent(
    val transactionId: Long,
    val userId: Long,
    val amount: Double,
    val description: String,
    val categoryName: String,
    val transactionType: String,
    val reason: String? = null,
    override val metadata: Map<String, Any> = emptyMap()
) : BaseDomainEvent(
    aggregateId = transactionId.toString(),
    aggregateType = "Transaction",
    eventType = "TransactionDeleted",
    metadata = metadata + mapOf(
        "userId" to userId,
        "amount" to amount,
        "description" to description,
        "categoryName" to categoryName,
        "transactionType" to transactionType,
        "reason" to reason
    )
)

/**
 * Event emitted when a recurring transaction is processed.
 */
data class RecurringTransactionProcessedEvent(
    val originalTransactionId: Long,
    val newTransactionId: Long,
    val userId: Long,
    val amount: Double,
    val description: String,
    val date: LocalDate,
    val recurrencePattern: String,
    override val metadata: Map<String, Any> = emptyMap()
) : BaseDomainEvent(
    aggregateId = newTransactionId.toString(),
    aggregateType = "Transaction",
    eventType = "RecurringTransactionProcessed",
    metadata = metadata + mapOf(
        "originalTransactionId" to originalTransactionId,
        "userId" to userId,
        "amount" to amount,
        "description" to description,
        "date" to date.toString(),
        "recurrencePattern" to recurrencePattern
    )
)

/**
 * Event emitted when a large transaction is detected.
 */
data class LargeTransactionDetectedEvent(
    val transactionId: Long,
    val userId: Long,
    val amount: Double,
    val categoryName: String,
    val averageAmount: Double,
    val threshold: Double,
    val deviation: Double,
    override val metadata: Map<String, Any> = emptyMap()
) : BaseDomainEvent(
    aggregateId = transactionId.toString(),
    aggregateType = "Transaction",
    eventType = "LargeTransactionDetected",
    metadata = metadata + mapOf(
        "userId" to userId,
        "amount" to amount,
        "categoryName" to categoryName,
        "averageAmount" to averageAmount,
        "threshold" to threshold,
        "deviation" to deviation,
        "isAnomaly" to (amount > averageAmount * threshold)
    )
)