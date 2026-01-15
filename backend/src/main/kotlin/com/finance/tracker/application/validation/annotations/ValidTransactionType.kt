// src/main/kotlin/com/finance/tracker/api/validation/annotations/ValidTransactionType.kt
package com.finance.tracker.api.validation.annotations

import com.finance.tracker.api.validation.validators.TransactionTypeValidator
import jakarta.validation.Constraint
import jakarta.validation.Payload
import kotlin.reflect.KClass

/**
 * Validates transaction types (INCOME, EXPENSE, TRANSFER, etc.)
 */
@Target(
    AnnotationTarget.FIELD,
    AnnotationTarget.PROPERTY_GETTER,
    AnnotationTarget.PROPERTY_SETTER,
    AnnotationTarget.VALUE_PARAMETER,
    AnnotationTarget.ANNOTATION_CLASS
)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [TransactionTypeValidator::class])
@MustBeDocumented
annotation class ValidTransactionType(
    val message: String = "Invalid transaction type",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
    
    /**
     * Allowed transaction types
     */
    val allowedTypes: Array<String> = ["INCOME", "EXPENSE"],
    
    /**
     * Whether to allow transfers
     */
    val allowTransfer: Boolean = false,
    
    /**
     * Whether to allow adjustments
     */
    val allowAdjustment: Boolean = false,
    
    /**
     * Whether to allow refunds
     */
    val allowRefund: Boolean = false,
    
    /**
     * Whether to allow splits
     */
    val allowSplit: Boolean = true,
    
    /**
     * Whether to allow recurring transactions
     */
    val allowRecurring: Boolean = true,
    
    /**
     * Whether to validate case-sensitively
     */
    val caseSensitive: Boolean = false,
    
    /**
     * Custom validation logic via regex
     */
    val pattern: String = ""
)

/**
 * Validates that income transactions have positive amounts
 */
@Target(AnnotationTarget.TYPE)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [IncomeAmountValidator::class])
annotation class ValidIncomeAmount(
    val message: String = "Income transactions must have positive amounts",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
    
    /**
     * Name of the type field
     */
    val typeField: String = "type",
    
    /**
     * Name of the amount field
     */
    val amountField: String = "amount"
)

/**
 * Validates that expense transactions have negative amounts (or positive depending on convention)
 */
@Target(AnnotationTarget.TYPE)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [ExpenseAmountValidator::class])
annotation class ValidExpenseAmount(
    val message: String = "Expense transactions must have negative amounts",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
    
    /**
     * Name of the type field
     */
    val typeField: String = "type",
    
    /**
     * Name of the amount field
     */
    val amountField: String = "amount",
    
    /**
     * Whether expense amounts should be negative (true) or positive (false)
     */
    val negativeAmounts: Boolean = true
)

/**
 * Validates that split transactions sum to the original amount
 */
@Target(AnnotationTarget.TYPE)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [SplitTransactionValidator::class])
annotation class ValidSplitTransaction(
    val message: String = "Split transactions must sum to the original amount",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
    
    /**
     * Name of the original amount field
     */
    val originalAmountField: String = "originalAmount",
    
    /**
     * Name of the splits field
     */
    val splitsField: String = "splits",
    
    /**
     * Allowed tolerance for rounding errors
     */
    val tolerance: Double = 0.01,
    
    /**
     * Whether to allow partial splits (sum less than original)
     */
    val allowPartial: Boolean = false,
    
    /**
     * Whether to allow oversplits (sum greater than original)
     */
    val allowOversplit: Boolean = false
)