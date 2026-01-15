package com.finance.tracker.domain.repository

import com.finance.tracker.domain.entities.Prediction
import com.finance.tracker.domain.entities.PredictionType
import com.finance.tracker.domain.entities.PredictionPeriod
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.util.*

/**
 * Repository interface for Prediction entity.
 * Provides data access operations for ML-generated predictions.
 */
@Repository
interface PredictionRepository : JpaRepository<Prediction, Long>, JpaSpecificationExecutor<Prediction> {
    
    // ========== Basic Queries ==========
    
    /**
     * Finds all predictions for a user.
     */
    fun findAllByUserId(userId: Long): List<Prediction>
    
    /**
     * Finds active predictions for a user.
     */
    fun findAllByUserIdAndIsActiveTrue(userId: Long): List<Prediction>
    
    /**
     * Finds predictions by type.
     */
    fun findAllByUserIdAndPredictionType(
        userId: Long,
        predictionType: PredictionType
    ): List<Prediction>
    
    /**
     * Finds predictions by period.
     */
    fun findAllByUserIdAndPredictionPeriod(
        userId: Long,
        predictionPeriod: PredictionPeriod
    ): List<Prediction>
    
    /**
     * Finds predictions by category.
     */
    fun findAllByUserIdAndCategoryId(userId: Long, categoryId: Long): List<Prediction>
    
    // ========== Date Queries ==========
    
    /**
     * Finds predictions for a specific date.
     */
    fun findAllByUserIdAndPredictionDate(
        userId: Long,
        predictionDate: LocalDate
    ): List<Prediction>
    
    /**
     * Finds predictions within a date range.
     */
    fun findAllByUserIdAndPredictionDateBetween(
        userId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ): List<Prediction>
    
    /**
     * Finds future predictions.
     */
    fun findAllByUserIdAndPredictionDateGreaterThanEqual(
        userId: Long,
        date: LocalDate
    ): List<Prediction>
    
    /**
     * Finds past predictions.
     */
    fun findAllByUserIdAndPredictionDateLessThan(
        userId: Long,
        date: LocalDate
    ): List<Prediction>
    
    // ========== Validation Status ==========
    
    /**
     * Finds validated predictions.
     */
    fun findAllByUserIdAndIsValidatedTrue(userId: Long): List<Prediction>
    
    /**
     * Finds unvalidated predictions.
     */
    fun findAllByUserIdAndIsValidatedFalse(userId: Long): List<Prediction>
    
    /**
     * Finds predictions awaiting validation (past date, not validated).
     */
    @Query("""
        SELECT p FROM Prediction p 
        WHERE p.user.id = :userId 
        AND p.isValidated = false 
        AND p.predictionDate < :currentDate
        AND p.isActive = true
        ORDER BY p.predictionDate
    """)
    fun findPredictionsAwaitingValidation(
        @Param("userId") userId: Long,
        @Param("currentDate") currentDate: LocalDate
    ): List<Prediction>
    
    // ========== Accuracy & Confidence ==========
    
    /**
     * Finds accurate predictions (accuracy >= threshold).
     */
    @Query("""
        SELECT p FROM Prediction p 
        WHERE p.user.id = :userId 
        AND p.isValidated = true
        AND p.accuracy >= :accuracyThreshold
    """)
    fun findAccuratePredictions(
        @Param("userId") userId: Long,
        @Param("accuracyThreshold") accuracyThreshold: Double
    ): List<Prediction>
    
    /**
     * Finds inaccurate predictions (accuracy < threshold).
     */
    @Query("""
        SELECT p FROM Prediction p 
        WHERE p.user.id = :userId 
        AND p.isValidated = true
        AND p.accuracy < :accuracyThreshold
    """)
    fun findInaccuratePredictions(
        @Param("userId") userId: Long,
        @Param("accuracyThreshold") accuracyThreshold: Double
    ): List<Prediction>
    
    /**
     * Finds high-confidence predictions.
     */
    @Query("""
        SELECT p FROM Prediction p 
        WHERE p.user.id = :userId 
        AND p.confidenceScore >= :confidenceThreshold
        AND p.isActive = true
    """)
    fun findHighConfidencePredictions(
        @Param("userId") userId: Long,
        @Param("confidenceThreshold") confidenceThreshold: Double
    ): List<Prediction>
    
    /**
     * Finds low-confidence predictions.
     */
    @Query("""
        SELECT p FROM Prediction p 
        WHERE p.user.id = :userId 
        AND p.confidenceScore < :confidenceThreshold
        AND p.isActive = true
    """)
    fun findLowConfidencePredictions(
        @Param("userId") userId: Long,
        @Param("confidenceThreshold") confidenceThreshold: Double
    ): List<Prediction>
    
    // ========== Model Version Queries ==========
    
    /**
     * Finds predictions by model version.
     */
    fun findAllByUserIdAndModelVersion(userId: Long, modelVersion: String): List<Prediction>
    
    /**
     * Finds predictions by algorithm.
     */
    fun findAllByUserIdAndAlgorithm(userId: Long, algorithm: String): List<Prediction>
    
    /**
     * Gets distinct model versions used.
     */
    @Query("SELECT DISTINCT p.modelVersion FROM Prediction p WHERE p.user.id = :userId ORDER BY p.modelVersion")
    fun findDistinctModelVersions(@Param("userId") userId: Long): List<String>
    
    /**
     * Gets distinct algorithms used.
     */
    @Query("SELECT DISTINCT p.algorithm FROM Prediction p WHERE p.user.id = :userId ORDER BY p.algorithm")
    fun findDistinctAlgorithms(@Param("userId") userId: Long): List<String>
    
    // ========== Specific Prediction Types ==========
    
    /**
     * Finds latest spending forecast.
     */
    @Query("""
        SELECT p FROM Prediction p 
        WHERE p.user.id = :userId 
        AND p.predictionType = 'SPENDING_FORECAST'
        AND p.predictionPeriod = :period
        AND p.isActive = true
        ORDER BY p.createdAt DESC
    """)
    fun findLatestSpendingForecast(
        @Param("userId") userId: Long,
        @Param("period") period: PredictionPeriod
    ): Optional<Prediction>
    
    /**
     * Finds latest income forecast.
     */
    @Query("""
        SELECT p FROM Prediction p 
        WHERE p.user.id = :userId 
        AND p.predictionType = 'INCOME_FORECAST'
        AND p.predictionPeriod = :period
        AND p.isActive = true
        ORDER BY p.createdAt DESC
    """)
    fun findLatestIncomeForecast(
        @Param("userId") userId: Long,
        @Param("period") period: PredictionPeriod
    ): Optional<Prediction>
    
    /**
     * Finds category spending predictions.
     */
    @Query("""
        SELECT p FROM Prediction p 
        WHERE p.user.id = :userId 
        AND p.category.id = :categoryId
        AND p.predictionType = 'CATEGORY_SPENDING'
        AND p.predictionDate >= :startDate
        AND p.isActive = true
        ORDER BY p.predictionDate
    """)
    fun findCategorySpendingPredictions(
        @Param("userId") userId: Long,
        @Param("categoryId") categoryId: Long,
        @Param("startDate") startDate: LocalDate
    ): List<Prediction>
    
    /**
     * Finds anomaly detections.
     */
    @Query("""
        SELECT p FROM Prediction p 
        WHERE p.user.id = :userId 
        AND p.predictionType = 'ANOMALY_DETECTION'
        AND p.predictionDate >= :startDate
        AND p.isActive = true
        ORDER BY p.predictionDate DESC
    """)
    fun findAnomalyDetections(
        @Param("userId") userId: Long,
        @Param("startDate") startDate: LocalDate
    ): List<Prediction>
    
    // ========== Aggregation & Analytics ==========
    
    /**
     * Calculates average accuracy by prediction type.
     */
    @Query("""
        SELECT new map(
            p.predictionType as predictionType,
            AVG(p.accuracy) as averageAccuracy,
            COUNT(p) as predictionCount,
            MIN(p.accuracy) as minAccuracy,
            MAX(p.accuracy) as maxAccuracy
        )
        FROM Prediction p 
        WHERE p.user.id = :userId 
        AND p.isValidated = true
        GROUP BY p.predictionType
    """)
    fun getAccuracyByPredictionType(@Param("userId") userId: Long): List<Map<String, Any>>
    
    /**
     * Calculates overall prediction accuracy.
     */
    @Query("""
        SELECT AVG(p.accuracy) 
        FROM Prediction p 
        WHERE p.user.id = :userId 
        AND p.isValidated = true
    """)
    fun getOverallAccuracy(@Param("userId") userId: Long): Double?
    
    /**
     * Calculates average confidence score.
     */
    @Query("""
        SELECT AVG(p.confidenceScore) 
        FROM Prediction p 
        WHERE p.user.id = :userId 
        AND p.confidenceScore IS NOT NULL
        AND p.isActive = true
    """)
    fun getAverageConfidenceScore(@Param("userId") userId: Long): Double?
    
    /**
     * Gets prediction statistics.
     */
    @Query("""
        SELECT new map(
            COUNT(p) as totalPredictions,
            SUM(CASE WHEN p.isValidated = true THEN 1 ELSE 0 END) as validatedCount,
            SUM(CASE WHEN p.isActive = true THEN 1 ELSE 0 END) as activeCount,
            AVG(p.accuracy) as averageAccuracy,
            AVG(p.confidenceScore) as averageConfidence
        )
        FROM Prediction p 
        WHERE p.user.id = :userId
    """)
    fun getPredictionStatistics(@Param("userId") userId: Long): Map<String, Any>
    
    /**
     * Gets accuracy trend over time.
     */
    @Query("""
        SELECT new map(
            FUNCTION('YEAR', p.predictionDate) as year,
            FUNCTION('MONTH', p.predictionDate) as month,
            AVG(p.accuracy) as averageAccuracy,
            COUNT(p) as predictionCount
        )
        FROM Prediction p 
        WHERE p.user.id = :userId 
        AND p.isValidated = true
        GROUP BY FUNCTION('YEAR', p.predictionDate), FUNCTION('MONTH', p.predictionDate)
        ORDER BY FUNCTION('YEAR', p.predictionDate), FUNCTION('MONTH', p.predictionDate)
    """)
    fun getAccuracyTrend(@Param("userId") userId: Long): List<Map<String, Any>>
    
    /**
     * Compares model performance.
     */
    @Query("""
        SELECT new map(
            p.modelVersion as modelVersion,
            p.algorithm as algorithm,
            AVG(p.accuracy) as averageAccuracy,
            AVG(p.confidenceScore) as averageConfidence,
            COUNT(p) as predictionCount
        )
        FROM Prediction p 
        WHERE p.user.id = :userId 
        AND p.isValidated = true
        GROUP BY p.modelVersion, p.algorithm
        ORDER BY AVG(p.accuracy) DESC
    """)
    fun compareModelPerformance(@Param("userId") userId: Long): List<Map<String, Any>>
    
    // ========== Recent & Historical ==========
    
    /**
     * Finds recent predictions.
     */
    @Query("""
        SELECT p FROM Prediction p 
        WHERE p.user.id = :userId 
        AND p.isActive = true
        ORDER BY p.createdAt DESC
    """)
    fun findRecentPredictions(@Param("userId") userId: Long): List<Prediction>
    
    /**
     * Finds predictions created after a date.
     */
    fun findAllByUserIdAndCreatedAtGreaterThanEqual(
        userId: Long,
        createdAt: java.time.LocalDateTime
    ): List<Prediction>
    
    // ========== Statistics ==========
    
    /**
     * Counts predictions by user.
     */
    fun countByUserId(userId: Long): Long
    
    /**
     * Counts active predictions.
     */
    fun countByUserIdAndIsActiveTrue(userId: Long): Long
    
    /**
     * Counts validated predictions.
     */
    fun countByUserIdAndIsValidatedTrue(userId: Long): Long
    
    /**
     * Counts predictions by type.
     */
    fun countByUserIdAndPredictionType(userId: Long, predictionType: PredictionType): Long
    
    /**
     * Gets prediction count by period.
     */
    @Query("""
        SELECT new map(
            p.predictionPeriod as period,
            COUNT(p) as count
        )
        FROM Prediction p 
        WHERE p.user.id = :userId 
        AND p.isActive = true
        GROUP BY p.predictionPeriod
    """)
    fun countByPeriod(@Param("userId") userId: Long): List<Map<String, Any>>
    
    // ========== Cleanup & Maintenance ==========
    
    /**
     * Finds old inactive predictions for cleanup.
     */
    @Query("""
        SELECT p FROM Prediction p 
        WHERE p.user.id = :userId 
        AND p.isActive = false
        AND p.createdAt < :thresholdDate
    """)
    fun findOldInactivePredictions(
        @Param("userId") userId: Long,
        @Param("thresholdDate") thresholdDate: java.time.LocalDateTime
    ): List<Prediction>
    
    /**
     * Finds duplicate predictions (same user, type, category, and date).
     */
    @Query("""
        SELECT p FROM Prediction p 
        WHERE p.user.id = :userId 
        AND p.predictionType = :type
        AND p.predictionDate = :date
        AND (:categoryId IS NULL OR p.category.id = :categoryId)
        ORDER BY p.createdAt DESC
    """)
    fun findDuplicatePredictions(
        @Param("userId") userId: Long,
        @Param("type") type: PredictionType,
        @Param("date") date: LocalDate,
        @Param("categoryId") categoryId: Long?
    ): List<Prediction>
    
    /**
     * Deactivates old predictions.
     */
    @Query("""
        UPDATE Prediction p 
        SET p.isActive = false 
        WHERE p.user.id = :userId 
        AND p.predictionDate < :thresholdDate
        AND p.isActive = true
    """)
    fun deactivateOldPredictions(
        @Param("userId") userId: Long,
        @Param("thresholdDate") thresholdDate: LocalDate
    )
}