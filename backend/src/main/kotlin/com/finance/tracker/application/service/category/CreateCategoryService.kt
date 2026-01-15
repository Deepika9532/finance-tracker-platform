package com.example.services.category

import com.example.models.Category
import com.example.models.CategoryType
import com.example.repositories.CategoryRepository
import com.example.repositories.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class CreateCategoryService(
    private val categoryRepository: CategoryRepository,
    private val userRepository: UserRepository
) {
    
    @Transactional
    fun createCategory(request: CreateCategoryRequest, userId: Long): Category {
        // Verify user exists
        userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }
        
        // Validate request
        validateCategoryRequest(request)
        
        // Check for duplicate category name for this user
        if (categoryRepository.existsByUserIdAndName(userId, request.name)) {
            throw IllegalArgumentException("Category with name '${request.name}' already exists")
        }
        
        // Generate slug from name
        val slug = generateSlug(request.name)
        
        // Create category entity
        val category = Category(
            userId = userId,
            name = request.name,
            slug = slug,
            description = request.description,
            type = request.type,
            color = request.color ?: generateDefaultColor(),
            icon = request.icon,
            isDefault = request.isDefault ?: false,
            isActive = true,
            sortOrder = request.sortOrder ?: getNextSortOrder(userId),
            parentCategoryId = request.parentCategoryId,
            metadata = request.metadata ?: emptyMap(),
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        
        return categoryRepository.save(category)
    }
    
    @Transactional
    fun createBulkCategories(requests: List<CreateCategoryRequest>, userId: Long): List<Category> {
        // Verify user exists
        userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }
        
        if (requests.size > 100) {
            throw IllegalArgumentException("Cannot create more than 100 categories at once")
        }
        
        // Validate all requests first
        requests.forEach { validateCategoryRequest(it) }
        
        // Check for duplicate names
        val names = requests.map { it.name }
        val duplicates = names.groupingBy { it }.eachCount().filter { it.value > 1 }
        if (duplicates.isNotEmpty()) {
            throw IllegalArgumentException("Duplicate category names found: ${duplicates.keys}")
        }
        
        // Check existing categories
        val existingNames = categoryRepository.findByUserIdAndNameIn(userId, names)
            .map { it.name }
        if (existingNames.isNotEmpty()) {
            throw IllegalArgumentException("Categories already exist: $existingNames")
        }
        
        return requests.map { request ->
            createCategory(request, userId)
        }
    }
    
    @Transactional
    fun createDefaultCategories(userId: Long): List<Category> {
        // Verify user exists
        userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }
        
        // Check if user already has default categories
        val existingDefaults = categoryRepository.findByUserIdAndIsDefault(userId, true)
        if (existingDefaults.isNotEmpty()) {
            throw IllegalStateException("User already has default categories")
        }
        
        val defaultCategories = listOf(
            CreateCategoryRequest(
                name = "Technology",
                description = "Technology and innovation predictions",
                type = CategoryType.GENERAL,
                color = "#3B82F6",
                icon = "💻",
                isDefault = true
            ),
            CreateCategoryRequest(
                name = "Business",
                description = "Business and market predictions",
                type = CategoryType.GENERAL,
                color = "#10B981",
                icon = "💼",
                isDefault = true
            ),
            CreateCategoryRequest(
                name = "Personal",
                description = "Personal goals and predictions",
                type = CategoryType.PERSONAL,
                color = "#8B5CF6",
                icon = "👤",
                isDefault = true
            ),
            CreateCategoryRequest(
                name = "Finance",
                description = "Financial and investment predictions",
                type = CategoryType.FINANCIAL,
                color = "#F59E0B",
                icon = "💰",
                isDefault = true
            ),
            CreateCategoryRequest(
                name = "Health",
                description = "Health and wellness predictions",
                type = CategoryType.HEALTH,
                color = "#EF4444",
                icon = "❤️",
                isDefault = true
            ),
            CreateCategoryRequest(
                name = "Other",
                description = "Miscellaneous predictions",
                type = CategoryType.GENERAL,
                color = "#6B7280",
                icon = "📌",
                isDefault = true
            )
        )
        
        return createBulkCategories(defaultCategories, userId)
    }
    
    @Transactional
    fun createSubcategory(
        parentCategoryId: Long,
        request: CreateCategoryRequest,
        userId: Long
    ): Category {
        // Verify parent category exists and belongs to user
        val parentCategory = categoryRepository.findById(parentCategoryId)
            .orElseThrow { IllegalArgumentException("Parent category not found with id: $parentCategoryId") }
        
        if (parentCategory.userId != userId) {
            throw IllegalAccessException("You don't have permission to add subcategories to this category")
        }
        
        // Create subcategory with parent reference
        val subcategoryRequest = request.copy(parentCategoryId = parentCategoryId)
        return createCategory(subcategoryRequest, userId)
    }
    
    private fun validateCategoryRequest(request: CreateCategoryRequest) {
        require(request.name.isNotBlank()) { "Category name cannot be empty" }
        require(request.name.length <= 100) { "Category name cannot exceed 100 characters" }
        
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
    
    private fun generateDefaultColor(): String {
        val colors = listOf(
            "#3B82F6", "#10B981", "#8B5CF6", "#F59E0B", 
            "#EF4444", "#EC4899", "#6366F1", "#14B8A6"
        )
        return colors.random()
    }
    
    private fun getNextSortOrder(userId: Long): Int {
        val maxOrder = categoryRepository.findMaxSortOrderByUserId(userId)
        return (maxOrder ?: 0) + 1
    }
}

data class CreateCategoryRequest(
    val name: String,
    val description: String? = null,
    val type: CategoryType,
    val color: String? = null,
    val icon: String? = null,
    val isDefault: Boolean? = false,
    val sortOrder: Int? = null,
    val parentCategoryId: Long? = null,
    val metadata: Map<String, Any>? = null
)