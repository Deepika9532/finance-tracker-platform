package com.example.financeapp.persistence.adapter

import com.example.financeapp.domain.model.Prediction
import com.example.financeapp.domain.model.PredictionType as DomainPredictionType
import com.example.financeapp.domain.repository.PredictionRepository
import com.example.financeapp.persistence.entity.PredictionEntity
import com.example.financeapp.persistence.entity.PredictionType as EntityPredictionType
import com.example.financeapp.persistence.repository.PredictionJpaRepository
import com.example.financeapp.persistence.repository.CategoryJpaRepository
import com.example.financeapp.persistence.repository.UserJpaRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.time.LocalDateTime

@Component
class PredictionRepositoryImpl(
    private val predictionJpaRepository: PredictionJpaRepository,
    private val categoryJpaRepository: CategoryJpaRepository,
    private val userJpaRepository: UserJpaRepository
) : PredictionRepository {

    override fun save(prediction: Prediction): Prediction {
        val entity = prediction.toEntity()
        val savedEntity = predictionJpaRepository.save(entity)
        return savedEntity.toDomain()
    }

    override fun findById(id: Long): Prediction? {
        return predictionJpaRepository.findById(id)
            .map { it.toDomain() }
            .orElse(null)
    }

    override fun findByUserId(userId: Long, pageable: Pageable): Page<Prediction> {
        return predictionJpaRepository.findByUserId(userId, pageable)
            .map { it.toDomain() }
    }

    override fun findByUserIdAndPredictionType(
        userId: Long,
        predictionType: DomainPredictionType
    ): List<Prediction> {
        return predictionJpaRepository.findByUserIdAndPredictionType(
            userId,
            predictionType.toEntity()
        ).map { it.toDomain() }
    }

    override fun findByCategoryId(categoryId: Long): List<Prediction> {
        return predictionJpaRepository.findByCategoryId(categoryId).map { it.toDomain() }
    }

    override fun findByUserIdAndTypeAndDateAfter(
        userId: Long,
        predictionType: DomainPredictionType,
        startDate: LocalDateTime
    ): List<Prediction> {
        return predictionJpaRepository.findByUserIdAndTypeAndDateAfter(
            userId,
            predictionType.toEntity(),
            startDate
        ).map { it.toDomain() }
    }

    override fun findLatestByCategoryAndType(
        userId: Long,
        categoryId: Long,
        predictionType: DomainPredictionType,
        pageable: Pageable
    ): Page<Prediction> {
        return predictionJpaRepository.findLatestByCategoryAndType(
            userId,
            categoryId,
            predictionType.toEntity(),
            pageable
        ).map { it.toDomain() }
    }

    override fun findByUserIdAndCurrentPeriod(
        userId: Long,
        currentDate: LocalDateTime
    ): List<Prediction> {
        return predictionJpaRepository.findByUserIdAndCurrentPeriod(userId, currentDate)
            .map { it.toDomain() }
    }

    override fun findHighConfidencePredictions(
        userId: Long,
        predictionType: DomainPredictionType,
        minConfidence: BigDecimal
    ): List<Prediction> {
        return predictionJpaRepository.findHighConfidencePredictions(
            userId,
            predictionType.toEntity(),
            minConfidence
        ).map { it.toDomain() }
    }

    override fun findByUserIdAndPredictionDateBetween(
        userId: Long,
        startDate: LocalDateTime,
        endDate: LocalDateTime
    ): List<Prediction> {
        return predictionJpaRepository.findByUserIdAndPredictionDateBetween(
            userId,
            startDate,
            endDate
        ).map { it.toDomain() }
    }

    override fun findLatestPredictionsByUserId(
        userId: Long,
        pageable: Pageable
    ): Page<Prediction> {
        return predictionJpaRepository.findLatestPredictionsByUserId(userId, pageable)
            .map { it.toDomain() }
    }

    override fun getAverageConfidenceByUserIdAndType(
        userId: Long,
        predictionType: DomainPredictionType
    ): BigDecimal {
        return predictionJpaRepository.getAverageConfidenceByUserIdAndType(
            userId,
            predictionType.toEntity()
        ) ?: BigDecimal.ZERO
    }

    override fun countByUserIdAndDateAfter(userId: Long, startDate: LocalDateTime): Long {
        return predictionJpaRepository.countByUserIdAndDateAfter(userId, startDate)
    }

    override fun findByCategoryIdOrderByDateDesc(
        userId: Long,
        categoryId: Long,
        pageable: Pageable
    ): Page<Prediction> {
        return predictionJpaRepository.findByCategoryIdOrderByDateDesc(
            userId,
            categoryId,
            pageable
        ).map { it.toDomain() }
    }

    override fun deleteById(id: Long) {
        predictionJpaRepository.deleteById(id)
    }

    override fun delete(prediction: Prediction) {
        predictionJpaRepository.delete(prediction.toEntity())
    }

    // Mapping functions
    private fun PredictionEntity.toDomain(): Prediction {
        return Prediction(
            id = this.id,
            predictionType = this.predictionType.toDomain(),
            predictedAmount = this.predictedAmount,
            confidenceScore = this.confidenceScore,
            predictionDate = this.predictionDate,
            targetPeriodStart = this.targetPeriodStart,
            targetPeriodEnd = this.targetPeriodEnd,
            metadata = this.metadata,
            userId = this.user.id!!,
            categoryId = this.category?.id,
            createdAt = this.createdAt
        )
    }

    private fun Prediction.toEntity(): PredictionEntity {
        val user = userJpaRepository.findById(this.userId)
            .orElseThrow { IllegalArgumentException("User not found with id: ${this.userId}") }
        
        val category = this.categoryId?.let { categoryId ->
            categoryJpaRepository.findById(categoryId)
                .orElseThrow { IllegalArgumentException("Category not found with id: $categoryId") }
        }

        return PredictionEntity(
            id = this.id,
            predictionType = this.predictionType.toEntity(),
            predictedAmount = this.predictedAmount,
            confidenceScore = this.confidenceScore,
            predictionDate = this.predictionDate,
            targetPeriodStart = this.targetPeriodStart,
            targetPeriodEnd = this.targetPeriodEnd,
            metadata = this.metadata,
            user = user,
            category = category,
            createdAt = this.createdAt
        )
    }

    private fun EntityPredictionType.toDomain(): DomainPredictionType {
        return when (this) {
            EntityPredictionType.EXPENSE_FORECAST -> DomainPredictionType.EXPENSE_FORECAST
            EntityPredictionType.INCOME_FORECAST -> DomainPredictionType.INCOME_FORECAST
            EntityPredictionType.BUDGET_RISK -> DomainPredictionType.BUDGET_RISK
            EntityPredictionType.SAVINGS_PROJECTION -> DomainPredictionType.SAVINGS_PROJECTION
            EntityPredictionType.CATEGORY_SPENDING -> DomainPredictionType.CATEGORY_SPENDING
            EntityPredictionType.CASH_FLOW -> DomainPredictionType.CASH_FLOW
        }
    }

    private fun DomainPredictionType.toEntity(): EntityPredictionType {
        return when (this) {
            DomainPredictionType.EXPENSE_FORECAST -> EntityPredictionType.EXPENSE_FORECAST
            DomainPredictionType.INCOME_FORECAST -> EntityPredictionType.INCOME_FORECAST
            DomainPredictionType.BUDGET_RISK -> EntityPredictionType.BUDGET_RISK
            DomainPredictionType.SAVINGS_PROJECTION -> EntityPredictionType.SAVINGS_PROJECTION
            DomainPredictionType.CATEGORY_SPENDING -> EntityPredictionType.CATEGORY_SPENDING
            DomainPredictionType.CASH_FLOW -> EntityPredictionType.CASH_FLOW
        }
    }
}