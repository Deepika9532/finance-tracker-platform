package com.finance.tracker.infrastructure.persistence.repository

import com.finance.tracker.infrastructure.persistence.entity.PredictionEntity
import com.finance.tracker.infrastructure.persistence.entity.PredictionEntity.PredictionType
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID
import com.finance.tracker.infrastructure.persistence.entity.UserEntity

@Repository
interface PredictionJpaRepository : JpaRepository<PredictionEntity, UUID> {
    
    fun findByUser(user: UserEntity, pageable: Pageable): Page<PredictionEntity>
    
    fun findByUserAndPredictionType(user: UserEntity, predictionType: PredictionType): List<PredictionEntity>
    
    fun findByCategory(categoryId: UUID): List<PredictionEntity>
    
    @Query("SELECT p FROM PredictionEntity p WHERE p.user = :user " +
           "AND p.predictionType = :predictionType " +
           "AND p.predictionDate >= :startDate")
    fun findByUserAndTypeAndDateAfter(
        @Param("user") user: UserEntity,
        @Param("predictionType") predictionType: PredictionType,
        @Param("startDate") startDate: Instant
    ): List<PredictionEntity>
    
    @Query("SELECT p FROM PredictionEntity p WHERE p.user = :user " +
           "AND p.category.id = :categoryId " +
           "AND p.predictionType = :predictionType " +
           "ORDER BY p.predictionDate DESC")
    fun findLatestByCategoryAndType(
        @Param("user") user: UserEntity,
        @Param("categoryId") categoryId: UUID,
        @Param("predictionType") predictionType: PredictionType,
        pageable: Pageable
    ): Page<PredictionEntity>
    
    @Query("SELECT p FROM PredictionEntity p WHERE p.user = :user " +
           "AND p.targetPeriodStart <= :currentDate " +
           "AND p.targetPeriodEnd >= :currentDate")
    fun findByUserAndCurrentPeriod(
        @Param("user") user: UserEntity,
        @Param("currentDate") currentDate: Instant
    ): List<PredictionEntity>
    
    @Query("SELECT p FROM PredictionEntity p WHERE p.user = :user " +
           "AND p.predictionType = :predictionType " +
           "AND p.confidenceScore >= :minConfidence " +
           "ORDER BY p.confidenceScore DESC")
    fun findHighConfidencePredictions(
        @Param("user") user: UserEntity,
        @Param("predictionType") predictionType: PredictionType,
        @Param("minConfidence") minConfidence: BigDecimal
    ): List<PredictionEntity>
    
    @Query("SELECT p FROM PredictionEntity p WHERE p.user = :user " +
           "AND p.predictionDate BETWEEN :startDate AND :endDate")
    fun findByUserAndPredictionDateBetween(
        @Param("user") user: UserEntity,
        @Param("startDate") startDate: Instant,
        @Param("endDate") endDate: Instant
    ): List<PredictionEntity>
    
    @Query("SELECT p FROM PredictionEntity p WHERE p.user = :user " +
           "ORDER BY p.predictionDate DESC")
    fun findLatestPredictionsByUser(
        @Param("user") user: UserEntity,
        pageable: Pageable
    ): Page<PredictionEntity>
    
    @Query("SELECT AVG(p.confidenceScore) FROM PredictionEntity p " +
           "WHERE p.user = :user AND p.predictionType = :predictionType")
    fun getAverageConfidenceByUserAndType(
        @Param("user") user: UserEntity,
        @Param("predictionType") predictionType: PredictionType
    ): BigDecimal?
    
    @Query("SELECT COUNT(p) FROM PredictionEntity p WHERE p.user = :user " +
           "AND p.predictionDate >= :startDate")
    fun countByUserAndDateAfter(
        @Param("user") user: UserEntity,
        @Param("startDate") startDate: Instant
    ): Long
    
    @Query("SELECT p.predictionType, COUNT(p) FROM PredictionEntity p " +
           "WHERE p.user = :user GROUP BY p.predictionType")
    fun countByUserGroupedByType(@Param("user") user: UserEntity): List<Array<Any>>
    
    @Query("SELECT p FROM PredictionEntity p WHERE p.user = :user " +
           "AND p.category.id = :categoryId " +
           "ORDER BY p.predictionDate DESC")
    fun findByCategoryOrderByDateDesc(
        @Param("user") user: UserEntity,
        @Param("categoryId") categoryId: UUID,
        pageable: Pageable
    ): Page<PredictionEntity>
}