// src/main/kotlin/com/finance/tracker/api/validation/validators/TransactionTypeValidator.kt
package com.finance.tracker.api.validation.validators

import com.finance.tracker.api.validation.annotations.ValidTransactionType
import com.finance.tracker.api.validation.annotations.ValidIncomeAmount
import com.finance.tracker.api.validation.annotations.ValidExpenseAmount
import com.finance.tracker.api.validation.annotations.ValidSplitTransaction
import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext
import java.math.BigDecimal
import java.util.regex.Pattern

class TransactionTypeValidator : ConstraintValidator<ValidTransactionType, String> {
    
    private lateinit var annotation: ValidTransactionType
    private val allowedTypes = mutableSetOf<String>()
    
    override fun initialize(constraintAnnotation: ValidTransactionType) {
        this.annotation = constraintAnnotation
        
        // Initialize allowed types
        if (annotation.allowedTypes.isNotEmpty()) {
            allowedTypes.addAll(
                if (annotation.caseSensitive) {
                    annotation.allowedTypes.toList()
                } else {
                    annotation.allowedTypes.map { it.uppercase() }
                }
            )
        } else {
            // Default allowed types
            allowedTypes.addAll(setOf("INCOME", "EXPENSE"))
            
            if (annotation.allowTransfer) {
                allowedTypes.add("TRANSFER")
            }
            if (annotation.allowAdjustment) {
                allowedTypes.add("ADJUSTMENT")
            }
            if (annotation.allowRefund) {
                allowedTypes.add("REFUND")
            }
            if (annotation.allowSplit) {
                allowedTypes.add("SPLIT")
            }
            if (annotation.allowRecurring) {
                allowedTypes.add("RECURRING")
            }
            
            // Convert to uppercase if not case sensitive
            if (!annotation.caseSensitive) {
                allowedTypes.replaceAll { it.uppercase() }
            }
        }
    }
    
    override fun isValid(value: String?, context: ConstraintValidatorContext): Boolean {
        if (value == null) {
            return true
        }
        
        val typeToCheck = if (annotation.caseSensitive) value else value.uppercase()
        
        // Check against allowed types
        if (!allowedTypes.contains(typeToCheck)) {
            context.disableDefaultConstraintViolation()
            context.buildConstraintViolationWithTemplate(
                "Transaction type '$value' is not allowed. Allowed types: ${allowedTypes.sorted().joinToString(", ")}"
            ).addConstraintViolation()
            return false
        }
        
        // Check custom pattern if provided
        if (annotation.pattern.isNotEmpty()) {
            val pattern = Pattern.compile(annotation.pattern)
            if (!pattern.matcher(value).matches()) {
                context.disableDefaultConstraintViolation()
                context.buildConstraintViolationWithTemplate(
                    "Transaction type '$value' does not match required pattern: ${annotation.pattern}"
                ).addConstraintViolation()
                return false
            }
        }
        
        return true
    }
}

class IncomeAmountValidator : ConstraintValidator<ValidIncomeAmount, Any> {
    
    private lateinit var annotation: ValidIncomeAmount
    
    override fun initialize(constraintAnnotation: ValidIncomeAmount) {
        this.annotation = constraintAnnotation
    }
    
    override fun isValid(value: Any?, context: ConstraintValidatorContext): Boolean {
        if (value == null) {
            return true
        }
        
        val typeField = value.javaClass.getDeclaredField(annotation.typeField)
        val amountField = value.javaClass.getDeclaredField(annotation.amountField)
        
        typeField.isAccessible = true
        amountField.isAccessible = true
        
        val type = typeField.get(value) as? String
        val amount = amountField.get(value) as? BigDecimal
        
        if (type == null || amount == null) {
            return true // Let other validators handle null values
        }
        
        // Only validate for income transactions
        if (type.equals("INCOME", ignoreCase = true)) {
            if (amount <= BigDecimal.ZERO) {
                context.disableDefaultConstraintViolation()
                context.buildConstraintViolationWithTemplate(annotation.message)
                    .addPropertyNode(annotation.amountField)
                    .addConstraintViolation()
                return false
            }
        }
        
        return true
    }
}

class ExpenseAmountValidator : ConstraintValidator<ValidExpenseAmount, Any> {
    
    private lateinit var annotation: ValidExpenseAmount
    
    override fun initialize(constraintAnnotation: ValidExpenseAmount) {
        this.annotation = constraintAnnotation
    }
    
    override fun isValid(value: Any?, context: ConstraintValidatorContext): Boolean {
        if (value == null) {
            return true
        }
        
        val typeField = value.javaClass.getDeclaredField(annotation.typeField)
        val amountField = value.javaClass.getDeclaredField(annotation.amountField)
        
        typeField.isAccessible = true
        amountField.isAccessible = true
        
        val type = typeField.get(value) as? String
        val amount = amountField.get(value) as? BigDecimal
        
        if (type == null || amount == null) {
            return true // Let other validators handle null values
        }
        
        // Only validate for expense transactions
        if (type.equals("EXPENSE", ignoreCase = true)) {
            val isValid = if (annotation.negativeAmounts) {
                amount < BigDecimal.ZERO
            } else {
                amount > BigDecimal.ZERO
            }
            
            if (!isValid) {
                context.disableDefaultConstraintViolation()
                context.buildConstraintViolationWithTemplate(annotation.message)
                    .addPropertyNode(annotation.amountField)
                    .addConstraintViolation()
                return false
            }
        }
        
        return true
    }
}

class SplitTransactionValidator : ConstraintValidator<ValidSplitTransaction, Any> {
    
    private lateinit var annotation: ValidSplitTransaction
    
    override fun initialize(constraintAnnotation: ValidSplitTransaction) {
        this.annotation = constraintAnnotation
    }
    
    override fun isValid(value: Any?, context: ConstraintValidatorContext): Boolean {
        if (value == null) {
            return true
        }
        
        val originalAmountField = value.javaClass.getDeclaredField(annotation.originalAmountField)
        val splitsField = value.javaClass.getDeclaredField(annotation.splitsField)
        
        originalAmountField.isAccessible = true
        splitsField.isAccessible = true
        
        val originalAmount = originalAmountField.get(value) as? BigDecimal
        val splits = splitsField.get(value) as? List<*>
        
        if (originalAmount == null || splits == null) {
            return true // Let other validators handle null values
        }
        
        // Calculate sum of split amounts
        var splitSum = BigDecimal.ZERO
        for (split in splits) {
            if (split != null) {
                val amountField = split.javaClass.getDeclaredField("amount")
                amountField.isAccessible = true
                val amount = amountField.get(split) as? BigDecimal
                if (amount != null) {
                    splitSum = splitSum.add(amount)
                }
            }
        }
        
        // Calculate difference
        val difference = splitSum.subtract(originalAmount).abs()
        
        // Check tolerance
        if (difference > BigDecimal.valueOf(annotation.tolerance)) {
            if (!annotation.allowPartial && splitSum < originalAmount) {
                context.disableDefaultConstraintViolation()
                context.buildConstraintViolationWithTemplate(
                    "Split transactions sum (${splitSum}) is less than original amount (${originalAmount})"
                ).addConstraintViolation()
                return false
            }
            
            if (!annotation.allowOversplit && splitSum > originalAmount) {
                context.disableDefaultConstraintViolation()
                context.buildConstraintViolationWithTemplate(
                    "Split transactions sum (${splitSum}) exceeds original amount (${originalAmount})"
                ).addConstraintViolation()
                return false
            }
            
            if (annotation.allowPartial && annotation.allowOversplit) {
                // Both partial and oversplit are allowed, so any sum is acceptable
                return true
            }
        }
        
        return true
    }
}