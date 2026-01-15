package com.finance.tracker.infrastructure.persistence.repository

import com.finance.tracker.infrastructure.persistence.entity.UserEntity
import com.finance.tracker.infrastructure.persistence.entity.UserRole
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.Optional

@Repository
interface UserJpaRepository : JpaRepository<UserEntity, UUID> {
    
    fun findByEmail(email: String): Optional<UserEntity>
    
    fun findByUsername(username: String): UserEntity?
    
    fun existsByEmail(email: String): Boolean
    
    fun existsByUsername(username: String): Boolean
    
    fun findByIsActive(isActive: Boolean): List<UserEntity>
    
    @Query("""
        SELECT u FROM UserEntity u 
        WHERE u.lastLoginAt < :cutoffDate 
        AND u.isActive = true
    """)
    fun findInactiveUsers(@Param("cutoffDate") cutoffDate: Instant): List<UserEntity>
    
    @Query("""
        SELECT u FROM UserEntity u 
        WHERE u.emailVerified = false 
        AND u.createdAt < :cutoffDate
    """)
    fun findUnverifiedUsers(@Param("cutoffDate") cutoffDate: Instant): List<UserEntity>
    
    @Query("""
        UPDATE UserEntity u 
        SET u.lastLoginAt = :loginTime 
        WHERE u.id = :userId
    """)
    @Modifying
    fun updateLastLogin(@Param("userId") userId: UUID, @Param("loginTime") loginTime: Instant)
    
    @Query("SELECT u FROM UserEntity u WHERE u.email = :email AND u.isActive = true")
    fun findActiveUserByEmail(@Param("email") email: String): Optional<UserEntity>
    
    @Query("SELECT u FROM UserEntity u WHERE LOWER(u.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    fun searchUsers(@Param("searchTerm") searchTerm: String): List<UserEntity>
    
    @Query("SELECT COUNT(u) FROM UserEntity u WHERE u.role = :role")
    fun countByRole(@Param("role") role: UserRole): Long
}