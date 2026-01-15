package com.example.services.category

import com.example.models.Category
import com.example.models.CategoryType
import com.example.repositories.CategoryRepository
import com.example.repositories.PredictionRepository
import com.example.repositories.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class GetCategoriesService(
    private val categoryRepository: CategoryRepository,
    private val predictionRepository: PredictionRepository,
    private val userRepository: UserRepository
) {
    
    @Transactional(readOnly = true)
    fun getCategoryById(categoryId: Long, userId: Long): Category {
        val category = categoryRepository.findById(categoryId)
            .orElseThrow { IllegalArgumentException("Category not found with id: $categoryId") }
        
        // Verify ownership
        if (category.userId != userId) {
            throw IllegalAccessException("You don't have permission to view this category")
        }
        
        return category
    }
    
    @Transactional(readOnly = true)
    fun getAllCategories(userId: Long, includeInactive: Boolean = false): List<Category> {
        // Verify user exists
        userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }
        
        return if (includeInactive) {
            categoryRepository.findByUserId(userId)
        } else {
            categoryRepository.findByUserIdAndIsActive(userId, true)
        }.sortedBy { it.sortOrder }
    }
    
    @Transactional(readOnly = true)
    fun getActiveCategories(userId: Long): List<Category> {
        return categoryRepository.findByUserIdAndIsActive(userId, true)
            .sortedBy { it.sortOrder }
    }
    
    @Transactional(readOnly = true)
    fun getDefaultCategories(userId: Long): List<Category> {
        return categoryRepository.findByUserIdAndIsDefault(userId, true)
            .sortedBy { it.sortOrder }
    }
    
    @Transactional(readOnly = true)
    fun getCategoriesByType(userId: Long, type: CategoryType): List<Category> {
        return categoryRepository.findByUserIdAndType(userId, type)
            .sortedBy { it.sortOrder }
    }
    
    @Transactional(readOnly = true)
    fun getParentCategories(userId: Long): List<Category> {
        return categoryRepository.findByUserIdAndParentCategoryIdIsNull(userId)
            .sortedBy { it.sortOrder }
    }
    
    @Transactional(readOnly = true)
    fun getSubcategories(parentCategoryId: Long, userId: Long): List<Category> {
        val parentCategory = categoryRepository.findById(parentCategoryId)
            .orElseThrow { IllegalArgumentException("Parent category not found with id: $parentCategoryId") }
        
        // Verify ownership
        if (parentCategory.userId != userId) {
            throw IllegalAccessException("You don't have permission to view subcategories of this category")
        }
        
        return categoryRepository.findByParentCategoryId(parentCategoryId)
            .sortedBy { it.sortOrder }
    }
    
    @Transactional(readOnly = true)
    fun getCategoryHierarchy(userId: Long): List<CategoryNode> {
        val allCategories = categoryRepository.findByUserId(userId)
        val parentCategories = allCategories.filter { it.parentCategoryId == null }
        
        return parentCategories.map { parent ->
            buildCategoryNode(parent, allCategories)
        }.sortedBy { it.category.sortOrder }
    }
    
    @Transactional(readOnly = true)
    fun searchCategories(userId: Long, query: String): List<Category> {
        if (query.isBlank()) {
            return emptyList()
        }
        
        return categoryRepository.searchByUserIdAndNameOrDescription(userId, query)
            .sortedBy { it.sortOrder }
    }
    
    @Transactional(readOnly = true)
    fun getCategoryWithStats(categoryId: Long, userId: Long): CategoryWithStats {
        val category = getCategoryById(categoryId, userId)
        
        // Get prediction counts
        val totalPredictions = predictionRepository.countByCategoryAndUserId(category.name, userId)
        val activePredictions = predictionRepository.countByCategoryAndUserIdAndStatus(
            category.name, 
            userId, 
            "ACTIVE"
        )
        val completedPredictions = predictionRepository.countByCategoryAndUserIdAndStatus(
            category.name,
            userId,
            "COMPLETED"
        )
        
        // Get subcategory count
        val subcategoryCount = categoryRepository.countByParentCategoryId(categoryId)
        
        return CategoryWithStats(
            category = category,
            totalPredictions = totalPredictions,
            activePredictions = activePredictions,
            completedPredictions = completedPredictions,
            subcategoryCount = subcategoryCount
        )
    }
    
    @Transactional(readOnly = true)
    fun getAllCategoriesWithStats(userId: Long): List<CategoryWithStats> {
        val categories = getAllCategories(userId, includeInactive = false)
        
        return categories.map { category ->
            getCategoryWithStats(category.id!!, userId)
        }
    }
    
    @Transactional(readOnly = true)
    fun getMostUsedCategories(userId: Long, limit: Int = 10): List<CategoryUsageStats> {
        val categories = getAllCategories(userId)
        
        return categories.map { category ->
            val predictionCount = predictionRepository.countByCategoryAndUserId(category.name, userId)
            CategoryUsageStats(
                category = category,
                predictionCount = predictionCount
            )
        }
        .sortedByDescending { it.predictionCount }
        .take(limit)
    }
    
    @Transactional(readOnly = true)
    fun getCategoryByName(userId: Long, name: String): Category? {
        return categoryRepository.findByUserIdAndName(userId, name)
    }
    
    @Transactional(readOnly = true)
    fun getCategoryBySlug(userId: Long, slug: String): Category? {
        return categoryRepository.findByUserIdAndSlug(userId, slug)
    }
    
    @Transactional(readOnly = true)
    fun getUnusedCategories(userId: Long): List<Category> {
        val allCategories = getAllCategories(userId)
        
        return allCategories.filter { category ->
            predictionRepository.countByCategoryAndUserId(category.name, userId) == 0
        }
    }
    
    @Transactional(readOnly = true)
    fun getCategorySummary(userId: Long): CategorySummary {
        val allCategories = categoryRepository.findByUserId(userId)
        
        val totalCategories = allCategories.size
        val activeCategories = allCategories.count { it.isActive }
        val defaultCategories = allCategories.count { it.isDefault }
        val customCategories = allCategories.count { !it.isDefault }
        val parentCategories = allCategories.count { it.parentCategoryId == null }
        val subcategories = allCategories.count { it.parentCategoryId != null }
        
        val categoriesByType = allCategories.groupBy { it.type }
            .mapValues { it.value.size }
        
        return CategorySummary(
            totalCategories = totalCategories,
            activeCategories = activeCategories,
            inactiveCategories = totalCategories - activeCategories,
            defaultCategories = defaultCategories,
            customCategories = customCategories,
            parentCategories = parentCategories,
            subcategories = subcategories,
            categoriesByType = categoriesByType
        )
    }
    
    private fun buildCategoryNode(category: Category, allCategories: List<Category>): CategoryNode {
        val children = allCategories
            .filter { it.parentCategoryId == category.id }
            .map { child -> buildCategoryNode(child, allCategories) }
            .sortedBy { it.category.sortOrder }
        
        return CategoryNode(
            category = category,
            children = children
        )
    }
}

data class CategoryNode(
    val category: Category,
    val children: List<CategoryNode>
)

data class CategoryWithStats(
    val category: Category,
    val totalPredictions: Int,
    val activePredictions: Int,
    val completedPredictions: Int,
    val subcategoryCount: Int
)

data class CategoryUsageStats(
    val category: Category,
    val predictionCount: Int
)

data class CategorySummary(
    val totalCategories: Int,
    val activeCategories: Int,
    val inactiveCategories: Int,
    val defaultCategories: Int,
    val customCategories: Int,
    val parentCategories: Int,
    val subcategories: Int,
    val categoriesByType: Map<CategoryType, Int>
)