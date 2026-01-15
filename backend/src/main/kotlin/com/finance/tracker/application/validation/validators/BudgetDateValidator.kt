// src/main/kotlin/com/finance/tracker/api/validation/validators/BudgetDateValidator.kt
package com.finance.tracker.api.validation.validators

import com.finance.tracker.api.validation.annotations.ValidBudgetDate
import com.finance.tracker.api.validation.annotations.ValidBudgetDateRange
import com.finance.tracker.api.validation.annotations.YearMonthNotInPast
import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

class BudgetDateValidator : ConstraintValidator<ValidBudgetDate, Any> {
    
    private lateinit var annotation: ValidBudgetDate
    
    override fun initialize(constraintAnnotation: ValidBudgetDate) {
        this.annotation = constraintAnnotation
    }
    
    override fun isValid(value: Any?, context: ConstraintValidatorContext): Boolean {
        if (value == null) {
            return true
        }
        
        return when (value) {
            is Int -> validateMonth(value, context)
            is String -> validateDateString(value, context)
            is YearMonth -> validateYearMonth(value, context)
            is Map<*, *> -> validateDateMap(value, context)
            else -> {
                context.disableDefaultConstraintViolation()
                context.buildConstraintViolationWithTemplate("Unsupported date format")
                    .addConstraintViolation()
                false
            }
        }
    }
    
    private fun validateMonth(month: Int, context: ConstraintValidatorContext): Boolean {
        if (month !in 1..12) {
            context.disableDefaultConstraintViolation()
            context.buildConstraintViolationWithTemplate(annotation.monthMessage)
                .addConstraintViolation()
            return false
        }
        return true
    }
    
    private fun validateDateString(dateStr: String, context: ConstraintValidatorContext): Boolean {
        return try {
            val yearMonth = YearMonth.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM"))
            validateYearMonth(yearMonth, context)
        } catch (e: Exception) {
            context.disableDefaultConstraintViolation()
            context.buildConstraintViolationWithTemplate("Invalid date format. Use yyyy-MM")
                .addConstraintViolation()
            false
        }
    }
    
    private fun validateYearMonth(yearMonth: YearMonth, context: ConstraintValidatorContext): Boolean {
        val currentYearMonth = YearMonth.now()
        
        // Check year range
        if (yearMonth.year < annotation.minYear || yearMonth.year > annotation.maxYear) {
            context.disableDefaultConstraintViolation()
            context.buildConstraintViolationWithTemplate(
                "Year must be between ${annotation.minYear} and ${annotation.maxYear}"
            ).addConstraintViolation()
            return false
        }
        
        // Check if in past
        if (!annotation.allowPast && yearMonth.isBefore(currentYearMonth)) {
            context.disableDefaultConstraintViolation()
            context.buildConstraintViolationWithTemplate("Budget date cannot be in the past")
                .addConstraintViolation()
            return false
        }
        
        // Check max months in future
        val monthsFuture = currentYearMonth.until(yearMonth).toTotalMonths()
        if (monthsFuture > annotation.maxMonthsFuture) {
            context.disableDefaultConstraintViolation()
            context.buildConstraintViolationWithTemplate(
                "Budget date cannot be more than ${annotation.maxMonthsFuture} months in the future"
            ).addConstraintViolation()
            return false
        }
        
        return true
    }
    
    private fun validateDateMap(map: Map<*, *>, context: ConstraintValidatorContext): Boolean {
        val month = map["month"] as? Int
        val year = map["year"] as? Int
        
        if (month == null || year == null) {
            context.disableDefaultConstraintViolation()
            context.buildConstraintViolationWithTemplate("Month and year are required")
                .addConstraintViolation()
            return false
        }
        
        return validateYearMonth(YearMonth.of(year, month), context)
    }
}

class BudgetDateRangeValidator : ConstraintValidator<ValidBudgetDateRange, Any> {
    
    private lateinit var annotation: ValidBudgetDateRange
    
    override fun initialize(constraintAnnotation: ValidBudgetDateRange) {
        this.annotation = constraintAnnotation
    }
    
    override fun isValid(value: Any?, context: ConstraintValidatorContext): Boolean {
        if (value == null) {
            return true
        }
        
        return when (value) {
            is Map<*, *> -> validateDateRangeMap(value, context)
            else -> {
                context.disableDefaultConstraintViolation()
                context.buildConstraintViolationWithTemplate("Unsupported format for date range")
                    .addConstraintViolation()
                false
            }
        }
    }
    
    private fun validateDateRangeMap(map: Map<*, *>, context: ConstraintValidatorContext): Boolean {
        val startMonth = map["startMonth"] as? Int
        val startYear = map["startYear"] as? Int
        val endMonth = map["endMonth"] as? Int
        val endYear = map["endYear"] as? Int
        
        if (startMonth == null || startYear == null || endMonth == null || endYear == null) {
            context.disableDefaultConstraintViolation()
            context.buildConstraintViolationWithTemplate("Start and end dates are required")
                .addConstraintViolation()
            return false
        }
        
        val startDate = YearMonth.of(startYear, startMonth)
        val endDate = YearMonth.of(endYear, endMonth)
        
        // Check start before end
        if (annotation.startBeforeEnd && !startDate.isBefore(endDate)) {
            context.disableDefaultConstraintViolation()
            context.buildConstraintViolationWithTemplate("Start date must be before end date")
                .addConstraintViolation()
            return false
        }
        
        // Check same year
        if (annotation.sameYearRequired && startYear != endYear) {
            context.disableDefaultConstraintViolation()
            context.buildConstraintViolationWithTemplate("Dates must be in the same year")
                .addConstraintViolation()
            return false
        }
        
        // Check max range
        val monthsRange = startDate.until(endDate).toTotalMonths()
        if (monthsRange > annotation.maxRangeMonths) {
            context.disableDefaultConstraintViolation()
            context.buildConstraintViolationWithTemplate(
                "Date range cannot exceed ${annotation.maxRangeMonths} months"
            ).addConstraintViolation()
            return false
        }
        
        return true
    }
}

class YearMonthNotInPastValidator : ConstraintValidator<YearMonthNotInPast, YearMonth> {
    
    private lateinit var annotation: YearMonthNotInPast
    
    override fun initialize(constraintAnnotation: YearMonthNotInPast) {
        this.annotation = constraintAnnotation
    }
    
    override fun isValid(value: YearMonth?, context: ConstraintValidatorContext): Boolean {
        if (value == null) {
            return true
        }
        
        val currentYearMonth = YearMonth.now()
        
        // Allow current month
        if (annotation.allowCurrent && value == currentYearMonth) {
            return true
        }
        
        // Check if in past with allowance
        if (value.isBefore(currentYearMonth)) {
            val monthsPast = value.until(currentYearMonth).toTotalMonths()
            if (monthsPast > annotation.allowPastMonths) {
                context.disableDefaultConstraintViolation()
                context.buildConstraintViolationWithTemplate(
                    "Date cannot be more than ${annotation.allowPastMonths} months in the past"
                ).addConstraintViolation()
                return false
            }
        }
        
        return true
    }
}