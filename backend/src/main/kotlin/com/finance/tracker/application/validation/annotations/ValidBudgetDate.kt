// src/main/kotlin/com/finance/tracker/api/validation/annotations/ValidBudgetDate.kt
package com.finance.tracker.api.validation.annotations

import com.finance.tracker.api.validation.validators.BudgetDateValidator
import jakarta.validation.Constraint
import jakarta.validation.Payload
import kotlin.reflect.KClass
import java.time.YearMonth

/**
 * Validates that a budget date (month/year) is valid and not in the past
 */
@Target(
    AnnotationTarget.FIELD,
    AnnotationTarget.PROPERTY_GETTER,
    AnnotationTarget.PROPERTY_SETTER,
    AnnotationTarget.VALUE_PARAMETER,
    AnnotationTarget.TYPE_PARAMETER,
    AnnotationTarget.ANNOTATION_CLASS
)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [BudgetDateValidator::class])
@MustBeDocumented
annotation class ValidBudgetDate(
    val message: String = "Invalid budget date",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
    
    /**
     * Whether to allow past dates (for historical data)
     */
    val allowPast: Boolean = false,
    
    /**
     * Maximum number of months in the future allowed
     */
    val maxMonthsFuture: Int = 12,
    
    /**
     * Minimum year allowed
     */
    val minYear: Int = 2020,
    
    /**
     * Maximum year allowed
     */
    val maxYear: Int = 2100,
    
    /**
     * Whether to validate month and year separately
     */
    val validateSeparately: Boolean = true,
    
    /**
     * Custom error message for month validation
     */
    val monthMessage: String = "Month must be between 1 and 12",
    
    /**
     * Custom error message for year validation
     */
    val yearMessage: String = "Year must be between {minYear} and {maxYear}"
)

/**
 * Annotation for validating budget date ranges
 */
@Target(
    AnnotationTarget.FIELD,
    AnnotationTarget.PROPERTY_GETTER,
    AnnotationTarget.PROPERTY_SETTER,
    AnnotationTarget.VALUE_PARAMETER
)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [BudgetDateRangeValidator::class])
annotation class ValidBudgetDateRange(
    val message: String = "Invalid budget date range",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
    
    /**
     * Maximum range in months
     */
    val maxRangeMonths: Int = 12,
    
    /**
     * Whether start date must be before end date
     */
    val startBeforeEnd: Boolean = true,
    
    /**
     * Whether dates must be in the same year
     */
    val sameYearRequired: Boolean = false
)

/**
 * Annotation for validating that a YearMonth is not in the past
 */
@Target(
    AnnotationTarget.FIELD,
    AnnotationTarget.PROPERTY_GETTER,
    AnnotationTarget.PROPERTY_SETTER,
    AnnotationTarget.VALUE_PARAMETER
)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [YearMonthNotInPastValidator::class])
annotation class YearMonthNotInPast(
    val message: String = "Date cannot be in the past",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
    
    /**
     * Number of months in the past to allow (for historical data entry)
     */
    val allowPastMonths: Int = 0,
    
    /**
     * Whether to allow the current month
     */
    val allowCurrent: Boolean = true
)