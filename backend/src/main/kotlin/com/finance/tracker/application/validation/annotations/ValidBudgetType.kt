// src/main/kotlin/com/finance/tracker/api/validation/annotations/ValidBudgetType.kt
package com.finance.tracker.api.validation.annotations

import com.finance.tracker.api.validation.validators.BudgetTypeValidator
import jakarta.validation.Constraint
import jakarta.validation.Payload
import kotlin.reflect.KClass

/**
 * Validates budget types and constraints
 */
@Target(
    AnnotationTarget.FIELD,
    AnnotationTarget.PROPERTY_GETTER,
    AnnotationTarget.PROPERTY_SETTER,
    AnnotationTarget.VALUE_PARAMETER,
    AnnotationTarget.ANNOTATION_CLASS
)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [BudgetTypeValidator::class])
@MustBeDocumented
annotation class ValidBudgetType(
    val message: String = "Invalid budget type",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
    
    /**
     * Allowed budget types
     */
    val allowedTypes: Array<String> = ["MONTHLY", "WEEKLY", "QUARTERLY", "YEARLY", "CUSTOM"],
    
    /**
     * Whether to allow zero-amount budgets
     */
    val allowZeroAmount: Boolean = false,
    
    /**
     * Whether to allow negative amounts
     */
    val allowNegativeAmount: Boolean = false,
    
    /**
     * Maximum number of budgets per category per period
     */
    val maxBudgetsPerCategory: Int = 1,
    
    /**
     * Whether to validate recurring budgets
     */
    val validateRecurring: Boolean = true
)

/**
 * Validates that budget amounts are reasonable
 */
@Target(
    AnnotationTarget.FIELD,
    AnnotationTarget.PROPERTY_GETTER,
    AnnotationTarget.PROPERTY_SETTER,
    AnnotationTarget.VALUE_PARAMETER
)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [BudgetAmountValidator::class])
annotation class ValidBudgetAmount(
    val message: String = "Invalid budget amount",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
    
    /**
     * Minimum allowed amount
     */
    val min: Double = 0.0,
    
    /**
     * Maximum allowed amount
     */
    val max: Double = 1_000_000_000.0,
    
    /**
     * Whether to validate against income
     */
    val validateAgainstIncome: Boolean = true,
    
    /**
     * Maximum percentage of income that can be allocated to a single category
     */
    val maxPercentageOfIncome: Double = 100.0,
    
    /**
     * Whether to validate against historical spending
     */
    val validateAgainstHistory: Boolean = false,
    
    /**
     * Maximum deviation from historical average (percentage)
     */
    val maxDeviationFromAverage: Double = 50.0
)

/**
 * Validates budget period constraints
 */
@Target(AnnotationTarget.TYPE)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [BudgetPeriodValidator::class])
annotation class ValidBudgetPeriod(
    val message: String = "Invalid budget period",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
    
    /**
     * Name of the month field
     */
    val monthField: String = "month",
    
    /**
     * Name of the year field
     */
    val yearField: String = "year",
    
    /**
     * Whether to allow past periods
     */
    val allowPast: Boolean = false,
    
    /**
     * Maximum months in the future
     */
    val maxMonthsFuture: Int = 12,
    
    /**
     * Whether to validate month range
     */
    val validateMonthRange: Boolean = true,
    
    /**
     * Whether to validate year range
     */
    val validateYearRange: Boolean = true
)

/**
 * Validates budget notification thresholds
 */
@Target(
    AnnotationTarget.FIELD,
    AnnotationTarget.PROPERTY_GETTER,
    AnnotationTarget.PROPERTY_SETTER,
    AnnotationTarget.VALUE_PARAMETER
)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [BudgetThresholdValidator::class])
annotation class ValidBudgetThreshold(
    val message: String = "Invalid budget notification threshold",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
    
    /**
     * Minimum threshold percentage
     */
    val min: Int = 0,
    
    /**
     * Maximum threshold percentage
     */
    val max: Int = 100,
    
    /**
     * Default threshold if not specified
     */
    val defaultValue: Int = 80,
    
    /**
     * Whether to allow multiple thresholds
     */
    val allowMultipleThresholds: Boolean = false,
    
    /**
     * Step size for threshold values
     */
    val step: Int = 5
)