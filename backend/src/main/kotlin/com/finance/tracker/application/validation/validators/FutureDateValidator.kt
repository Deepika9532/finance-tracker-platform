// src/main/kotlin/com/finance/tracker/api/validation/validators/FutureDateValidator.kt
package com.finance.tracker.api.validation.validators

import com.finance.tracker.api.validation.annotations.FutureDate
import com.finance.tracker.api.validation.annotations.PastDate
import com.finance.tracker.api.validation.annotations.ValidDateRange
import com.finance.tracker.api.validation.annotations.DateAfter
import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

class FutureDateValidator : ConstraintValidator<FutureDate, LocalDate> {
    
    private lateinit var annotation: FutureDate
    
    override fun initialize(constraintAnnotation: FutureDate) {
        this.annotation = constraintAnnotation
    }
    
    override fun isValid(value: LocalDate?, context: ConstraintValidatorContext): Boolean {
        if (value == null) {
            return true
        }
        
        val today = if (annotation.includeToday) {
            LocalDate.now(ZoneId.of(annotation.timezone))
        } else {
            LocalDate.now(ZoneId.of(annotation.timezone)).plusDays(1)
        }
        
        // Check minimum days future
        val minFutureDate = today.plus(annotation.minDaysFuture.toLong(), annotation.timeUnit)
        if (value.isBefore(minFutureDate)) {
            context.disableDefaultConstraintViolation()
            context.buildConstraintViolationWithTemplate(
                "Date must be at least ${annotation.minDaysFuture} ${annotation.timeUnit.toString().lowercase()} in the future"
            ).addConstraintViolation()
            return false
        }
        
        // Check maximum days future
        if (annotation.maxDaysFuture < Int.MAX_VALUE) {
            val maxFutureDate = today.plus(annotation.maxDaysFuture.toLong(), annotation.timeUnit)
            if (value.isAfter(maxFutureDate)) {
                context.disableDefaultConstraintViolation()
                context.buildConstraintViolationWithTemplate(
                    "Date cannot be more than ${annotation.maxDaysFuture} ${annotation.timeUnit.toString().lowercase()} in the future"
                ).addConstraintViolation()
                return false
            }
        }
        
        return true
    }
}

class PastDateValidator : ConstraintValidator<PastDate, LocalDate> {
    
    private lateinit var annotation: PastDate
    
    override fun initialize(constraintAnnotation: PastDate) {
        this.annotation = constraintAnnotation
    }
    
    override fun isValid(value: LocalDate?, context: ConstraintValidatorContext): Boolean {
        if (value == null) {
            return true
        }
        
        val today = if (annotation.includeToday) {
            LocalDate.now()
        } else {
            LocalDate.now().minusDays(1)
        }
        
        // Check minimum days past
        val minPastDate = today.minus(annotation.minDaysPast.toLong(), annotation.timeUnit)
        if (value.isAfter(minPastDate)) {
            context.disableDefaultConstraintViolation()
            context.buildConstraintViolationWithTemplate(
                "Date must be at least ${annotation.minDaysPast} ${annotation.timeUnit.toString().lowercase()} in the past"
            ).addConstraintViolation()
            return false
        }
        
        // Check maximum days past
        if (annotation.maxDaysPast < Int.MAX_VALUE) {
            val maxPastDate = today.minus(annotation.maxDaysPast.toLong(), annotation.timeUnit)
            if (value.isBefore(maxPastDate)) {
                context.disableDefaultConstraintViolation()
                context.buildConstraintViolationWithTemplate(
                    "Date cannot be more than ${annotation.maxDaysPast} ${annotation.timeUnit.toString().lowercase()} in the past"
                ).addConstraintViolation()
                return false
            }
        }
        
        return true
    }
}

class DateRangeValidator : ConstraintValidator<ValidDateRange, LocalDate> {
    
    private lateinit var annotation: ValidDateRange
    
    override fun initialize(constraintAnnotation: ValidDateRange) {
        this.annotation = constraintAnnotation
    }
    
    override fun isValid(value: LocalDate?, context: ConstraintValidatorContext): Boolean {
        if (value == null) {
            return true
        }
        
        if (annotation.min.isNotEmpty()) {
            val minDate = LocalDate.parse(annotation.min)
            if (annotation.minInclusive && value.isBefore(minDate)) {
                addViolation("Date must be on or after $minDate", context)
                return false
            }
            if (!annotation.minInclusive && !value.isAfter(minDate)) {
                addViolation("Date must be after $minDate", context)
                return false
            }
        }
        
        if (annotation.max.isNotEmpty()) {
            val maxDate = LocalDate.parse(annotation.max)
            if (annotation.maxInclusive && value.isAfter(maxDate)) {
                addViolation("Date must be on or before $maxDate", context)
                return false
            }
            if (!annotation.maxInclusive && !value.isBefore(maxDate)) {
                addViolation("Date must be before $maxDate", context)
                return false
            }
        }
        
        return true
    }
    
    private fun addViolation(message: String, context: ConstraintValidatorContext) {
        context.disableDefaultConstraintViolation()
        context.buildConstraintViolationWithTemplate(message).addConstraintViolation()
    }
}

class DateAfterValidator : ConstraintValidator<DateAfter, Any> {
    
    private lateinit var annotation: DateAfter
    
    override fun initialize(constraintAnnotation: DateAfter) {
        this.annotation = constraintAnnotation
    }
    
    override fun isValid(value: Any?, context: ConstraintValidatorContext): Boolean {
        if (value == null) {
            return true
        }
        
        val startDateField = value.javaClass.getDeclaredField(annotation.startDateField)
        val endDateField = value.javaClass.getDeclaredField(annotation.endDateField)
        
        startDateField.isAccessible = true
        endDateField.isAccessible = true
        
        val startDate = startDateField.get(value) as? LocalDate
        val endDate = endDateField.get(value) as? LocalDate
        
        if (startDate == null || endDate == null) {
            return true // Let other validators handle null values
        }
        
        // Check if end date is after start date
        if (annotation.allowSameDay) {
            if (endDate.isBefore(startDate)) {
                addViolation("End date cannot be before start date", context)
                return false
            }
        } else {
            if (!endDate.isAfter(startDate)) {
                addViolation("End date must be after start date", context)
                return false
            }
        }
        
        // Check minimum days between
        val daysBetween = ChronoUnit.DAYS.between(startDate, endDate)
        if (daysBetween < annotation.minDaysBetween) {
            addViolation(
                "Dates must be at least ${annotation.minDaysBetween} days apart", 
                context
            )
            return false
        }
        
        // Check maximum days between
        if (annotation.maxDaysBetween < Int.MAX_VALUE && daysBetween > annotation.maxDaysBetween) {
            addViolation(
                "Dates cannot be more than ${annotation.maxDaysBetween} days apart", 
                context
            )
            return false
        }
        
        return true
    }
    
    private fun addViolation(message: String, context: ConstraintValidatorContext) {
        context.disableDefaultConstraintViolation()
        context.buildConstraintViolationWithTemplate(message).addConstraintViolation()
    }
}