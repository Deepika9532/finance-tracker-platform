// src/main/kotlin/com/finance/tracker/api/validation/annotations/FutureDate.kt
package com.finance.tracker.api.validation.annotations

import com.finance.tracker.api.validation.validators.FutureDateValidator
import jakarta.validation.Constraint
import jakarta.validation.Payload
import kotlin.reflect.KClass
import java.time.temporal.ChronoUnit

/**
 * Validates that a date is in the future
 */
@Target(
    AnnotationTarget.FIELD,
    AnnotationTarget.PROPERTY_GETTER,
    AnnotationTarget.PROPERTY_SETTER,
    AnnotationTarget.VALUE_PARAMETER,
    AnnotationTarget.ANNOTATION_CLASS
)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [FutureDateValidator::class])
@MustBeDocumented
annotation class FutureDate(
    val message: String = "Date must be in the future",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
    
    /**
     * Whether to include today as valid
     */
    val includeToday: Boolean = false,
    
    /**
     * Minimum days in the future required
     */
    val minDaysFuture: Int = 0,
    
    /**
     * Maximum days in the future allowed
     */
    val maxDaysFuture: Int = Int.MAX_VALUE,
    
    /**
     * Time unit for min/max calculations
     */
    val timeUnit: ChronoUnit = ChronoUnit.DAYS,
    
    /**
     * Timezone to use for date comparison
     */
    val timezone: String = "UTC"
)

/**
 * Validates that a date is in the past
 */
@Target(
    AnnotationTarget.FIELD,
    AnnotationTarget.PROPERTY_GETTER,
    AnnotationTarget.PROPERTY_SETTER,
    AnnotationTarget.VALUE_PARAMETER,
    AnnotationTarget.ANNOTATION_CLASS
)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [PastDateValidator::class])
annotation class PastDate(
    val message: String = "Date must be in the past",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
    
    /**
     * Whether to include today as valid
     */
    val includeToday: Boolean = false,
    
    /**
     * Minimum days in the past required
     */
    val minDaysPast: Int = 0,
    
    /**
     * Maximum days in the past allowed
     */
    val maxDaysPast: Int = Int.MAX_VALUE,
    
    /**
     * Time unit for min/max calculations
     */
    val timeUnit: ChronoUnit = ChronoUnit.DAYS
)

/**
 * Validates that a date is within a specific range
 */
@Target(
    AnnotationTarget.FIELD,
    AnnotationTarget.PROPERTY_GETTER,
    AnnotationTarget.PROPERTY_SETTER,
    AnnotationTarget.VALUE_PARAMETER,
    AnnotationTarget.ANNOTATION_CLASS
)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [DateRangeValidator::class])
annotation class ValidDateRange(
    val message: String = "Date must be within the specified range",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
    
    /**
     * Minimum date (in ISO format: yyyy-MM-dd)
     */
    val min: String = "",
    
    /**
     * Maximum date (in ISO format: yyyy-MM-dd)
     */
    val max: String = "",
    
    /**
     * Whether min date is inclusive
     */
    val minInclusive: Boolean = true,
    
    /**
     * Whether max date is inclusive
     */
    val maxInclusive: Boolean = true
)

/**
 * Validates that an end date is after a start date
 */
@Target(
    AnnotationTarget.TYPE,
    AnnotationTarget.ANNOTATION_CLASS
)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [DateAfterValidator::class])
annotation class DateAfter(
    val message: String = "End date must be after start date",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
    
    /**
     * Name of the start date field
     */
    val startDateField: String = "startDate",
    
    /**
     * Name of the end date field
     */
    val endDateField: String = "endDate",
    
    /**
     * Minimum days between dates
     */
    val minDaysBetween: Int = 0,
    
    /**
     * Maximum days between dates
     */
    val maxDaysBetween: Int = Int.MAX_VALUE,
    
    /**
     * Whether to allow same day
     */
    val allowSameDay: Boolean = false
)