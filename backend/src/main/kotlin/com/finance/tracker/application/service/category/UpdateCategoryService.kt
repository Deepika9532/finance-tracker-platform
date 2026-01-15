package com.example.services.category

import com.example.models.Category
import com.example.models.CategoryType
import com.example.repositories.CategoryRepository
import com.example.repositories.PredictionRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class UpdateCategoryService(
    private val categoryRepository: CategoryRepository,
    private val predictionRepository: PredictionRepository
) {
    
    @Transactional
    fun updateCategory(
        categoryId: Long,
        userId: Long,
        request: UpdateCategoryRequest
    ): Category {
        val category = categoryRepository.findById(categoryId)
            .orElseThrow { IllegalArgumentException("Category not found with id: $categoryId") }
        
        // Verify ownership
        if (category.userId != userId) {
            throw IllegalAccessException("You don't have permission to update this category")
        }
        
        // Validate request
        validateUpdateRequest(request)
        
        // Check for duplicate name if name is being changed
        request.name?.let { newName ->
            if (newName != category.name && 
                categoryRepository.existsByUserIdAndName(userId, newName)) {
                throw IllegalArgumentException("Category with name '$newName' already exists")
            }
        }
        
        // Apply updates
        request.name?.let { 
            category.name = it
            category.slug = generateSlug(it)
        }
        request.description?.let { category.description = it }
        request.type?.let { category.type = it }
        request.color?.let { category.color = it }
        request.icon?.let { category.icon = it }
        request.sortOrder?.let { category.sortOrder = it }
        request.parentCategoryId?.let { category.parentCategoryId = it }
        request.metadata?.let { category.metadata = it }
        
        category.updatedAt = LocalDateTime.now()
        
        return categoryRepository.save(category)
    }
    
    @Transactional
    fun toggleCategoryStatus(categoryId: Long, userId: Long): Category {
        val category = categoryRepository.findById(categoryId)
            .orElseThrow { IllegalArgumentException("Category not found with id: $categoryId") }
        
        // Verify ownership
        if (category.userId != userId) {
            throw IllegalAccessException("You don't have permission to update this category")
        }
        
        category.isActive = !category.isActive
        category.updatedAt = LocalDateTime.now()
        
        return categoryRepository.save(category)
    }
    
    @Transactional
    fun archiveCategory(categoryId: Long, userId: Long): Category {
        val category = categoryRepository.findById(categoryId)
            .orElseThrow { IllegalArgumentException("Category not found with id: $categoryId") }
        
        // Verify ownership
        if (category.userId != userId) {
            throw IllegalAccessException("You don't have permission to archive this category")
        }
        
        // Check if category is default
        if (category.isDefault) {
            throw IllegalStateException("Cannot archive default categories")
        }
        
        category.isActive = false
        category.updatedAt = LocalDateTime.now()
        
        return categoryRepository.save(category)
    }
    
    @Transactional
    fun deleteCategory(
        categoryId: Long,
        userId: Long,
        transferToCategoryId: Long? = null
    ) {
        val category = categoryRepository.findById(categoryId)
            .orElseThrow { IllegalArgumentException("Category not found with id: $categoryId") }
        
        // Verify ownership
        if (category.userId != userId) {
            throw IllegalAccessException("You don't have permission to delete this category")
        }
        
        // Check if category is default
        if (category.isDefault) {
            throw IllegalStateException("Cannot delete default categories")
        }
        
        // Handle predictions in this category
        val predictionsCount = predictionRepository.countByCategory(category.name)
        
        if (predictionsCount > 0) {
            if (transferToCategoryId != null) {
                // Transfer predictions to another category
                val transferCategory = categoryRepository.findById(transferToCategoryId)
                    .orElseThrow { IllegalArgumentException("Transfer category not found") }
                
                if (transferCategory.userId != userId) {
                    throw IllegalAccessException("Transfer category does not belong to you")
                }
                
                predictionRepository.updateCategoryForPredictions(
                    oldCategory = category.name,
                    newCategory = transferCategory.name,
                    userId = userId
                )
            } else {
                throw IllegalStateException(
                    "Category has $predictionsCount predictions. " +
                    "Please transfer them to another category before deleting."
                )
            }
        }
        
        // Delete subcategories or handle them
        val subcategories = categoryRepository.findByParentCategoryId(categoryId)
        subcategories.forEach { subcategory ->
            subcategory.parentCategoryId = null
            categoryRepository.save(subcategory)
        }
        
        categoryRepository.delete(category)
    }
    
    @Transactional
    fun reorderCategories(userId: Long, categoryOrders: List<CategoryOrder>) {
        categoryOrders.forEach { order ->
            val category = categoryRepository.findById(order.categoryId)
                .orElseThrow { IllegalArgumentException("Category not found with id: ${order.categoryId}") }
            
            // Verify ownership
            if (category.userId != userId) {
                throw IllegalAccessException("You don't have permission to reorder this category")
            }
            
            category.sortOrder = order.sortOrder
            category.updatedAt = LocalDateTime.now()
            categoryRepository.save(category)
        }
    }
    
    @Transactional
    fun mergeCategoreis(
        sourceCategoryId: Long,
        targetCategoryId: Long,
        userId: Long
    ): Category {
        val sourceCategory = categoryRepository.findById(sourceCategoryId)
            .orElseThrow { IllegalArgumentException("Source category not found") }
        
        val targetCategory = categoryRepository.findById(targetCategoryId)
            .orElseThrow { IllegalArgumentException("Target category not found") }
        
        // Verify ownership
        if (sourceCategory.userId != userId || targetCategory.userId != userId) {
            throw IllegalAccessException("You don't have permission to merge these categories")
        }
        
        // Prevent merging default categories
        if (sourceCategory.isDefault) {
            throw IllegalStateException("Cannot merge default categories")
        }
        
        // Transfer all predictions from source to target
        predictionRepository.updateCategoryForPredictions(
            oldCategory = sourceCategory.name,
            newCategory = targetCategory.name,
            userId = userId
        )
        
        // Transfer subcategories
        val subcategories = categoryRepository.findByParentCategoryId(sourceCategoryId)
        subcategories.forEach { subcategory ->
            subcategory.parentCategoryId = targetCategoryId
            categoryRepository.save(subcategory)
        }
        
        // Delete source category
        categoryRepository.delete(sourceCategory)
        
        targetCategory.updatedAt = LocalDateTime.now()
        return categoryRepository.save(targetCategory)
    }
    
    @Transactional
    fun duplicateCategory(categoryId: Long, userId: Long, newName: String): Category {
        val originalCategory = categoryRepository.findById(categoryId)
            .orElseThrow { IllegalArgumentException("Category not found with id: $categoryId") }
        
        // Verify ownership
        if (originalCategory.userId != userId) {
            throw IllegalAccessException("You don't have permission to duplicate this category")
        }
        
        // Check for duplicate name
        if (categoryRepository.existsByUserIdAndName(userId, newName)) {
            throw IllegalArgumentException("Category with name '$newName' already exists")
        }
        
        // Create duplicate
        val duplicateCategory = Category(
            userId = userId,
            name = newName,
            slug = generateSlug(newName),
            description = originalCategory.description,
            type = originalCategory.type,
            color = originalCategory.color,
            icon = originalCategory.icon,
            isDefault = false,
            isActive = true,
            sortOrder = getNextSortOrder(userId),
            parentCategoryId = originalCategory.parentCategoryId,
            metadata = originalCategory.metadata.toMap(),
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        
        return categoryRepository.save(duplicateCategory)
    }
    
    private fun validateUpdateRequest(request: UpdateCategoryRequest) {
        request.name?.let {
            require(it.isNotBlank()) { "Category name cannot be empty" }
            require(it.length <= 100) { "Category name cannot exceed 100 characters" }
        }
        
        request.description?.let {
            require(it.length <= 500) { "Description cannot exceed 500 characters" }
        }
        
        request.color?.let {
            require(it.matches(Regex("^#[0-9A-Fa-f]{6}$"))) { 
                "Color must be a valid hex color code (e.g., #FF5733)" 
            }
        }
        
        request.sortOrder?.let {
            require(it >= 0) { "Sort order must be non-negative" }
        }
    }
    
    private fun generateSlug(name: String): String {
        return name.lowercase()
            .replace(Regex("[^a-z0-9\\s-]"), "")
            .replace(Regex("\\s+"), "-")
            .trim('-')
    }
    
    private fun getNextSortOrder(userId: Long): Int {
        val maxOrder = categoryRepository.findMaxSortOrderByUserId(userId)
        return (maxOrder ?: 0) + 1
    }
}

data class UpdateCategoryRequest(
    val name: String? = null,
    val description: String? = null,
    val type: CategoryType? = null,
    val color: String? = null,
    val icon: String? = null,
    val sortOrder: Int? = null,
    val parentCategoryId: Long? = null,
    val metadata: Map<String, Any>? = null
)

data class CategoryOrder(
    val categoryId: Long,
    val sortOrder: Int
)