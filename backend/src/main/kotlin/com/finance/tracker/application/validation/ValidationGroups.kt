// src/main/kotlin/com/finance/tracker/api/validation/ValidationGroups.kt
package com.finance.tracker.api.validation

import jakarta.validation.groups.Default

/**
 * Validation groups for different scenarios
 */
interface ValidationGroups {

    /**
     * Base validation group - applies to all validations
     */
    interface Base : Default

    /**
     * Validation group for create operations
     */
    interface Create : Base

    /**
     * Validation group for update operations
     */
    interface Update : Base

    /**
     * Validation group for patch operations (partial updates)
     */
    interface Patch : Update

    /**
     * Validation group for delete operations
     */
    interface Delete : Base

    /**
     * Validation group for bulk operations
     */
    interface Bulk : Base

    /**
     * Validation group for import operations
     */
    interface Import : Bulk

    /**
     * Validation group for export operations
     */
    interface Export : Base

    /**
     * Validation group for user registration
     */
    interface Registration : Create {
        interface Step1 : Registration
        interface Step2 : Registration
        interface Complete : Registration
    }

    /**
     * Validation group for authentication
     */
    interface Authentication : Base

    /**
     * Validation group for password operations
     */
    interface Password : Base {
        interface Change : Password
        interface Reset : Password
        interface Forgot : Password
    }

    /**
     * Validation group for transaction operations
     */
    interface Transaction : Base {
        interface Create : Transaction
        interface Update : Transaction
        interface Split : Transaction
        interface BulkCreate : Transaction
        interface Import : Transaction
    }

    /**
     * Validation group for budget operations
     */
    interface Budget : Base {
        interface Create : Budget
        interface Update : Budget
        interface Monthly : Budget
        interface Copy : Budget
    }

    /**
     * Validation group for category operations
     */
    interface Category : Base {
        interface Create : Category
        interface Update : Category
        interface System : Category
        interface User : Category
    }

    /**
     * Validation group for savings goals operations
     */
    interface SavingsGoal : Base {
        interface Create : SavingsGoal
        interface Update : SavingsGoal
        interface Progress : SavingsGoal
    }

    /**
     * Validation group for analytics operations
     */
    interface Analytics : Base {
        interface Spending : Analytics
        interface Income : Analytics
        interface Savings : Analytics
        interface Trends : Analytics
    }

    /**
     * Validation group for prediction operations
     */
    interface Prediction : Base {
        interface Spending : Prediction
        interface Budget : Prediction
        interface Anomaly : Prediction
        interface Feedback : Prediction
    }

    /**
     * Validation group for dashboard operations
     */
    interface Dashboard : Base {
        interface Overview : Dashboard
        interface Insights : Dashboard
        interface Custom : Dashboard
    }

    /**
     * Validation group for user profile operations
     */
    interface Profile : Base {
        interface Update : Profile
        interface Preferences : Profile
        interface Security : Profile
    }

    /**
     * Validation group for file operations
     */
    interface File : Base {
        interface Upload : File
        interface Import : File
        interface Export : File
    }

    /**
     * Validation group for search operations
     */
    interface Search : Base {
        interface Transaction : Search
        interface Budget : Search
        interface Category : Search
    }

    /**
     * Validation group for filter operations
     */
    interface Filter : Base {
        interface Date : Filter
        interface Amount : Filter
        interface Category : Filter
        interface Type : Filter
    }

    /**
     * Validation group for report operations
     */
    interface Report : Base {
        interface Generate : Report
        interface Schedule : Report
        interface Export : Report
    }

    /**
     * Validation group for notification operations
     */
    interface Notification : Base {
        interface Create : Notification
        interface Update : Notification
        interface Send : Notification
    }
}

/**
 * Utility class for validation groups
 */
object ValidationGroupUtils {

    /**
     * Get validation groups for a specific operation type
     */
    fun getGroupsForOperation(operation: String): Array<Class<*>> {
        return when (operation.lowercase()) {
            "create" -> arrayOf(ValidationGroups.Create::class.java)
            "update" -> arrayOf(ValidationGroups.Update::class.java)
            "patch" -> arrayOf(ValidationGroups.Patch::class.java)
            "delete" -> arrayOf(ValidationGroups.Delete::class.java)
            "bulk" -> arrayOf(ValidationGroups.Bulk::class.java)
            "import" -> arrayOf(ValidationGroups.Import::class.java)
            "export" -> arrayOf(ValidationGroups.Export::class.java)
            "register" -> arrayOf(ValidationGroups.Registration::class.java)
            "authenticate" -> arrayOf(ValidationGroups.Authentication::class.java)
            "changepassword" -> arrayOf(ValidationGroups.Password.Change::class.java)
            else -> arrayOf(ValidationGroups.Base::class.java)
        }
    }

    /**
     * Check if a group is part of another group hierarchy
     */
    fun isGroupInHierarchy(group: Class<*>, targetGroup: Class<*>): Boolean {
        return group.interfaces.contains(targetGroup) ||
                group.interfaces.any { isGroupInHierarchy(it, targetGroup) }
    }

    /**
     * Get all validation groups for a class
     */
    fun getAllValidationGroups(entityClass: Class<*>): Set<Class<*>> {
        val groups = mutableSetOf<Class<*>>()
        
        // Add default group
        groups.add(ValidationGroups.Base::class.java)
        
        // Add entity-specific groups based on naming conventions
        when {
            entityClass.simpleName.contains("Transaction", ignoreCase = true) -> {
                groups.add(ValidationGroups.Transaction::class.java)
            }
            entityClass.simpleName.contains("Budget", ignoreCase = true) -> {
                groups.add(ValidationGroups.Budget::class.java)
            }
            entityClass.simpleName.contains("Category", ignoreCase = true) -> {
                groups.add(ValidationGroups.Category::class.java)
            }
            entityClass.simpleName.contains("User", ignoreCase = true) -> {
                groups.add(ValidationGroups.Profile::class.java)
            }
            entityClass.simpleName.contains("Savings", ignoreCase = true) -> {
                groups.add(ValidationGroups.SavingsGoal::class.java)
            }
        }
        
        return groups
    }

    /**
     * Validate based on operation type
     */
    fun validateForOperation(
        value: Any,
        operation: String,
        validator: jakarta.validation.Validator
    ): Set<jakarta.validation.ConstraintViolation<Any>> {
        val groups = getGroupsForOperation(operation)
        return validator.validate(value, *groups)
    }
}