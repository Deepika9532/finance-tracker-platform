package com.finance.tracker.infrastructure.persistence.adapter

import com.finance.tracker.domain.entities.Category
import com.finance.tracker.domain.repository.CategoryRepository
import com.finance.tracker.infrastructure.persistence.entity.CategoryEntity
import com.finance.tracker.infrastructure.persistence.entity.UserEntity
import com.finance.tracker.infrastructure.persistence.mapper.CategoryMapper
import com.finance.tracker.infrastructure.persistence.repository.CategoryJpaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.springframework.stereotype.Repository
import java.util.*

@Repository
class CategoryRepositoryImpl(
    private val categoryJpaRepository: CategoryJpaRepository,
    private val userJpaRepository: com.finance.tracker.infrastructure.persistence.repository.UserJpaRepository,
    private val categoryMapper: CategoryMapper
) : CategoryRepository {
    
    override suspend fun save(category: Category): Category = withContext(Dispatchers.IO) {
        val entity = categoryMapper.toEntity(category)
        val savedEntity = categoryJpaRepository.save(entity)
        categoryMapper.toDomain(savedEntity)
    }
    
    override suspend fun findById(id: UUID): Category? = withContext(Dispatchers.IO) {
        categoryJpaRepository.findById(id)
            .map { categoryMapper.toDomain(it) }
            .orElse(null)
    }
    
    override suspend fun findByUserId(userId: UUID): List<Category> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        categoryJpaRepository.findByUser(user)
            .map { categoryMapper.toDomain(it) }
    }
    
    override suspend fun findByUserIdAndType(
        userId: UUID,
        type: Category.CategoryType
    ): List<Category> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        val categoryType = CategoryEntity.CategoryType.valueOf(type.name)
        categoryJpaRepository.findByUserAndType(user, categoryType)
            .map { categoryMapper.toDomain(it) }
    }
    
    override suspend fun findByUserIdAndName(
        userId: UUID,
        name: String
    ): Category? = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        categoryJpaRepository.findByUserAndName(user, name)
            ?.let { categoryMapper.toDomain(it) }
    }
    
    override suspend fun findByParentCategory(
        userId: UUID,
        parentCategoryId: UUID
    ): List<Category> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        val parentCategory = categoryJpaRepository.findById(parentCategoryId)
            .orElseThrow { com.finance.tracker.domain.exception.CategoryNotFoundException.byId(parentCategoryId.toString()) }
        
        categoryJpaRepository.findByUserAndParentCategory(user, parentCategory)
            .map { categoryMapper.toDomain(it) }
    }
    
    override suspend fun findRootCategories(userId: UUID): List<Category> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        categoryJpaRepository.findByUserAndParentCategoryIsNull(user)
            .map { categoryMapper.toDomain(it) }
    }
    
    override suspend fun findActiveCategories(userId: UUID): List<Category> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        categoryJpaRepository.findByUserAndIsActive(user, true)
            .map { categoryMapper.toDomain(it) }
    }
    
    override suspend fun findSystemCategories(): List<Category> = withContext(Dispatchers.IO) {
        categoryJpaRepository.findByIsSystem(true)
            .map { categoryMapper.toDomain(it) }
    }
    
    override suspend fun findCustomCategories(userId: UUID): List<Category> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        categoryJpaRepository.findByUserAndIsSystem(user, false)
            .map { categoryMapper.toDomain(it) }
    }
    
    override suspend fun existsByUserIdAndName(
        userId: UUID,
        name: String
    ): Boolean = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        categoryJpaRepository.existsByUserAndName(user, name)
    }
    
    override suspend fun getCategoryHierarchy(
        userId: UUID,
        rootCategoryId: UUID?
    ): List<Category> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        
        if (rootCategoryId != null) {
            val rootCategory = categoryJpaRepository.findById(rootCategoryId)
                .orElseThrow { com.finance.tracker.domain.exception.CategoryNotFoundException.byId(rootCategoryId.toString()) }
            
            categoryJpaRepository.findCategoryHierarchy(user, rootCategory)
                .map { categoryMapper.toDomain(it) }
        } else {
            categoryJpaRepository.findByUserAndParentCategoryIsNull(user)
                .map { categoryMapper.toDomain(it) }
        }
    }
    
    override suspend fun getCategoryWithChildren(
        userId: UUID,
        categoryId: UUID
    ): Category? = withContext(Dispatchers.IO) {
        val category = findById(categoryId) ?: return@withContext null
        
        if (category.userId != userId) {
            throw com.finance.tracker.domain.exception.UnauthorizedException("User does not have access to this category")
        }
        
        val children = findByParentCategory(userId, categoryId)
        category.copy(children = children)
    }
    
    override suspend fun searchCategories(
        userId: UUID,
        searchTerm: String
    ): List<Category> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        categoryJpaRepository.searchCategories(user, searchTerm)
            .map { categoryMapper.toDomain(it) }
    }
    
    override suspend fun getMostUsedCategories(
        userId: UUID,
        limit: Int
    ): List<Category> = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        val categoryIds = categoryJpaRepository.getMostUsedCategories(user, limit)
        
        categoryIds.mapNotNull { id ->
            categoryJpaRepository.findById(id as UUID).orElse(null)
        }.map { categoryMapper.toDomain(it) }
    }
    
    override suspend fun update(category: Category): Category = withContext(Dispatchers.IO) {
        val entity = categoryMapper.toEntity(category)
        val updatedEntity = categoryJpaRepository.save(entity)
        categoryMapper.toDomain(updatedEntity)
    }
    
    override suspend fun delete(id: UUID): Boolean = withContext(Dispatchers.IO) {
        if (categoryJpaRepository.existsById(id)) {
            categoryJpaRepository.deleteById(id)
            true
        } else {
            false
        }
    }
    
    override suspend fun deleteAllByUserId(userId: UUID): Boolean = withContext(Dispatchers.IO) {
        val user = getUserEntity(userId)
        val count = categoryJpaRepository.deleteByUserAndIsSystem(user, false)
        count > 0
    }
    
    override suspend fun deactivateCategory(categoryId: UUID): Boolean = withContext(Dispatchers.IO) {
        val category = categoryJpaRepository.findById(categoryId).orElse(null)
        if (category != null) {
            category.isActive = false
            category.updatedAt = java.time.Instant.now()
            categoryJpaRepository.save(category)
            true
        } else {
            false
        }
    }
    
    override suspend fun activateCategory(categoryId: UUID): Boolean = withContext(Dispatchers.IO) {
        val category = categoryJpaRepository.findById(categoryId).orElse(null)
        if (category != null) {
            category.isActive = true
            category.updatedAt = java.time.Instant.now()
            categoryJpaRepository.save(category)
            true
        } else {
            false
        }
    }
    
    override suspend fun updateCategoryIcon(
        categoryId: UUID,
        iconName: String
    ): Boolean = withContext(Dispatchers.IO) {
        val category = categoryJpaRepository.findById(categoryId).orElse(null)
        if (category != null) {
            category.icon = iconName
            category.updatedAt = java.time.Instant.now()
            categoryJpaRepository.save(category)
            true
        } else {
            false
        }
    }
    
    override suspend fun updateCategoryColor(
        categoryId: UUID,
        color: String
    ): Boolean = withContext(Dispatchers.IO) {
        val category = categoryJpaRepository.findById(categoryId).orElse(null)
        if (category != null) {
            category.color = color
            category.updatedAt = java.time.Instant.now()
            categoryJpaRepository.save(category)
            true
        } else {
            false
        }
    }
    
    override suspend fun moveCategoryToParent(
        categoryId: UUID,
        newParentId: UUID?
    ): Boolean = withContext(Dispatchers.IO) {
        val category = categoryJpaRepository.findById(categoryId).orElse(null)
        if (category != null) {
            val newParent = newParentId?.let { 
                categoryJpaRepository.findById(it).orElse(null) 
            }
            category.parentCategory = newParent
            category.updatedAt = java.time.Instant.now()
            categoryJpaRepository.save(category)
            true
        } else {
            false
        }
    }
    
    private fun getUserEntity(userId: UUID): UserEntity {
        return userJpaRepository.findById(userId)
            .orElseThrow { com.finance.tracker.domain.exception.UserNotFoundException.byId(userId.toString()) }
    }
}

// Mapper for Category
@Component
class CategoryMapper(
    private val userJpaRepository: com.finance.tracker.infrastructure.persistence.repository.UserJpaRepository,
    private val categoryJpaRepository: com.finance.tracker.infrastructure.persistence.repository.CategoryJpaRepository
) {
    
    fun toDomain(entity: CategoryEntity): Category {
        return Category(
            id = entity.id,
            userId = entity.user?.id,
            name = entity.name,
            description = entity.description,
            type = Category.CategoryType.valueOf(entity.type.name),
            icon = entity.icon,
            color = entity.color,
            parentCategoryId = entity.parentCategory?.id,
            isSystem = entity.isSystem,
            isActive = entity.isActive,
            sortOrder = entity.sortOrder,
            budgetAlertEnabled = entity.budgetAlertEnabled,
            children = emptyList(), // Children are loaded separately if needed
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }
    
    fun toEntity(category: Category): CategoryEntity {
        val user = category.userId?.let { 
            userJpaRepository.findById(it)
                .orElseThrow { com.finance.tracker.domain.exception.UserNotFoundException.byId(it.toString()) }
        }
        
        val parentCategory = category.parentCategoryId?.let {
            categoryJpaRepository.findById(it)
                .orElseThrow { com.finance.tracker.domain.exception.CategoryNotFoundException.byId(it.toString()) }
        }
        
        return CategoryEntity(
            id = category.id,
            user = user,
            name = category.name,
            description = category.description,
            type = CategoryEntity.CategoryType.valueOf(category.type.name),
            icon = category.icon,
            color = category.color,
            parentCategory = parentCategory,
            isSystem = category.isSystem,
            isActive = category.isActive,
            sortOrder = category.sortOrder,
            budgetAlertEnabled = category.budgetAlertEnabled,
            createdAt = category.createdAt,
            updatedAt = category.updatedAt
        )
    }
}