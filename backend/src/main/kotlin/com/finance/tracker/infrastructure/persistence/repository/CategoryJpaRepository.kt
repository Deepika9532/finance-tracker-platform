package com.finance.tracker.infrastructure.persistence.repository

import com.finance.tracker.infrastructure.persistence.entity.CategoryEntity
import com.finance.tracker.infrastructure.persistence.entity.CategoryEntity.CategoryType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.UUID
import com.finance.tracker.infrastructure.persistence.entity.UserEntity

@Repository
interface CategoryJpaRepository : JpaRepository<CategoryEntity, UUID> {
    
    fun findByUser(user: UserEntity): List<CategoryEntity>
    
    fun findByUserAndIsActive(user: UserEntity, isActive: Boolean): List<CategoryEntity>
    
    fun findByUserAndType(user: UserEntity, categoryType: CategoryType): List<CategoryEntity>
    
    fun findByUserAndParentIsNull(user: UserEntity): List<CategoryEntity>
    
    fun findByParentId(parentId: UUID): List<CategoryEntity>
    
    @Query("SELECT c FROM CategoryEntity c WHERE c.user = :user AND c.isSystem = true")
    fun findSystemCategoriesByUser(@Param("user") user: UserEntity): List<CategoryEntity>
    
    @Query("SELECT c FROM CategoryEntity c WHERE c.user = :user AND c.isSystem = false")
    fun findCustomCategoriesByUser(@Param("user") user: UserEntity): List<CategoryEntity>
    
    @Query("SELECT c FROM CategoryEntity c WHERE c.user = :user " +
           "AND c.type = :categoryType AND c.isActive = true")
    fun findActiveCategoriesByUserAndType(
        @Param("user") user: UserEntity,
        @Param("categoryType") categoryType: CategoryType
    ): List<CategoryEntity>
    
    @Query("SELECT c FROM CategoryEntity c WHERE c.user = :user " +
           "AND LOWER(c.name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    fun searchCategories(@Param("user") user: UserEntity, @Param("searchTerm") searchTerm: String): List<CategoryEntity>
    
    @Query("SELECT c FROM CategoryEntity c LEFT JOIN FETCH c.subcategories WHERE c.id = :id")
    fun findByIdWithSubcategories(@Param("id") id: UUID): CategoryEntity?
    
    @Query("SELECT c FROM CategoryEntity c LEFT JOIN FETCH c.transactions WHERE c.id = :id")
    fun findByIdWithTransactions(@Param("id") id: UUID): CategoryEntity?
    
    @Query("SELECT c FROM CategoryEntity c WHERE c.user = :user AND c.name = :name")
    fun findByUserAndName(@Param("user") user: UserEntity, @Param("name") name: String): CategoryEntity?
    
    @Query("SELECT COUNT(c) FROM CategoryEntity c WHERE c.user = :user AND c.isActive = true")
    fun countActiveCategoriesByUser(@Param("user") user: UserEntity): Long
    
    fun existsByUserAndName(user: UserEntity, name: String): Boolean
}