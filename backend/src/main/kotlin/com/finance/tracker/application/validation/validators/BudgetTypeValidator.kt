// src/main/kotlin/com/finance/tracker/api/validation/validators/BudgetTypeValidator.kt
package com.finance.tracker.api.validation.validators

import com.finance.tracker.api.validation.annotations.ValidBudgetType
import com.finance.tracker.api.validation.annotations.ValidBudgetAmount
import com.finance.tracker.api.validation.annotations.ValidBudgetPeriod
import com.finance.tracker.api.validation.annotations.ValidBudgetThreshold
import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext
import java.math.BigDecimal

class BudgetTypeValidator : ConstraintValidator<ValidBudgetType, String> {
    
    private lateinit var annotation: ValidBudgetType
    private val allowedTypes = mutableSetOf<String>()
    
    override fun initialize(constraintAnnotation: ValidBudgetType) {
        this.annotation = constraintAnnotation
        allowedTypes.addAll(annotation.allowedTypes)
    }
    
    override fun isValid(value: String?, context: ConstraintValidatorContext): Boolean {
        if (value == null) {
            return true
        }
        
        if (!allowedTypes.contains(value)) {
            context.disableDefaultConstraintViolation()
            context.buildConstraintViolationWithTemplate(
                "Budget type '$value' is not allowed. Allowed types: ${allowedTypes.sorted().joinToString(", ")}"
            ).addConstraintViolation()
            return false
        }
        
        return true
    }
}

class BudgetAmountValidator : ConstraintValidator<ValidBudgetAmount, BigDecimal> {
    
    private lateinit var annotation: ValidBudgetAmount
    
    override fun initialize(constraintAnnotation: ValidBudgetAmount) {
        this.annotation = constraintAnnotation
    }
    
    override fun isValid(value: BigDecimal?, context: ConstraintValidatorContext): Boolean {
        if (value == null) {
            return true
        }
        
        // Check min/max bounds
        if (value < BigDecimal.valueOf(annotation.min)) {
            context.disableDefaultConstraintViolation()
            context.buildConstraintViolationWithTemplate(
                "Budget amount must be at least ${annotation.min}"
            ).addConstraintViolation()
            return false
        }
        
        if (value > BigDecimal.valueOf(annotation.max)) {
            context.disableDefaultConstraintViolation()
            context.buildConstraintViolationWithTemplate(
                "Budget amount cannot exceed ${annotation.max}"
            ).addConstraintViolation()
            return false
        }
        
        // Check against zero
        if (!annotation.allowZeroAmount && value == BigDecimal.ZERO) {
            context.disableDefaultConstraintViolation()
            context.buildConstraintViolationWithTemplate("Budget amount cannot be zero")
                .addConstraintViolation()
            return false
        }
        
        // Check against negative
        if (!annotation.allowNegativeAmount && value < BigDecimal.ZERO) {
            context.disableDefaultConstraintViolation()
            context.buildConstraintViolationWithTemplate("Budget amount cannot be negative")
                .addConstraintViolation()
            return false
        }
        
        return true
    }
}

class BudgetPeriodValidator : ConstraintValidator<ValidBudgetPeriod, Any> {
    
    private lateinit var annotation: ValidBudgetPeriod
    
    override fun initialize(constraintAnnotation: ValidBudgetPeriod) {
        this.annotation = constraintAnnotation
    }
    
    override fun isValid(value: Any?, context: ConstraintValidatorContext): Boolean {
        if (value == null) {
            return true
        }
        
        val monthField = value.javaClass.getDeclaredField(annotation.monthField)
        val yearField = value.javaClass.getDeclaredField(annotation.yearField)
        
        monthField.isAccessible = true
        yearField.isAccessible = true
        
        val month = monthField.get(value) as? Int
        val year = yearField.get(value) as? Int
        
        if (month == null || year == null) {
            return true // Let other validators handle null values
        }
        
        // Validate month range
        if (annotation.validateMonthRange && (month < 1 || month > 12)) {
            context.disableDefaultConstraintViolation()
            context.buildConstraintViolationWithTemplate("Month must be between 1 and 12")
                .addPropertyNode(annotation.monthField)
                .addConstraintViolation()
            return false
        }
        
        // Validate year range
        if (annotation.validateYearRange && (year < 2020 || year > 2100)) {
            context.disableDefaultConstraintViolation()
            context.buildConstraintViolationWithTemplate("Year must be between 2020 and 2100")
                .addPropertyNode(annotation.yearField)
                .addConstraintViolation()
            return false
        }
        
        // Check if period is in the past
        if (!annotation.allowPast) {
            val currentYear = java.time.Year.now().value
            val currentMonth = java.time.MonthDay.now().monthValue
            
            if (year < currentYear || (year == currentYear && month < currentMonth)) {
                context.disableDefaultConstraintViolation()
                context.buildConstraintViolationWithTemplate("Budget period cannot be in the past")
                    .addConstraintViolation()
                return false
            }
        }
        
        // Check max months in future
        if (annotation.maxMonthsFuture < Int.MAX_VALUE) {
            val currentYear = java.time.Year.now().value
            val currentMonth = java.time.MonthDay.now().monthValue
            
            val currentTotalMonths = currentYear * 12 + currentMonth
            val targetTotalMonths = year * 12 + month
            
            if (targetTotalMonths - currentTotalMonths > annotation.maxMonthsFuture) {
                context.disableDefaultConstraintViolation()
                context.buildConstraintViolationWithTemplate(
                    "Budget period cannot be more than ${annotation.maxMonthsFuture} months in the future"
                ).addConstraintViolation()
                return false
            }
        }
        
        return true
    }
}

class BudgetThresholdValidator : ConstraintValidator<ValidBudgetThreshold, Int> {
    
    private lateinit var annotation: ValidBudgetThreshold
    
    override fun initialize(constraintAnnotation: ValidBudgetThreshold) {
        this.annotation = constraintAnnotation
    }
    
    override fun isValid(value: Int?, context: ConstraintValidatorContext): Boolean {
        if (value == null) {
            return true
        }
        
        // Check bounds
        if (value < annotation.min) {
            context.disableDefaultConstraintViolation()
            context.buildConstraintViolationWithTemplate(
                "Threshold must be at least ${annotation.min}%"
            ).addConstraintViolation()
            return false
        }
        
        if (value > annotation.max) {
            context.disableDefaultConstraintViolation()
            context.buildConstraintViolationWithTemplate(
                "Threshold cannot exceed ${annotation.max}%"
            ).addConstraintViolation()
            return false
        }
        
        // Check step
        if (annotation.step > 0 && value % annotation.step != 0) {
            context.disableDefaultConstraintViolation()
            context.buildConstraintViolationWithTemplate(
                "Threshold must be in increments of ${annotation.step}%"
            ).addConstraintViolation()
            return false
        }
        
        return true
    }
}