package com.example.services.dashboard

import com.example.models.Prediction
import com.example.models.PredictionStatus
import com.example.models.Category
import com.example.repositories.PredictionRepository
import com.example.repositories.CategoryRepository
import com.example.repositories.UserRepository
import com.example.repositories.PredictionFeedbackRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

@Service
class GetDashboardService(
    private val predictionRepository: PredictionRepository,
    private val categoryRepository: CategoryRepository,
    private val userRepository: UserRepository,
    private val feedbackRepository: PredictionFeedbackRepository
) {
    
    @Transactional(readOnly = true)
    fun getDashboard(userId: Long): Dashboard {
        // Verify user exists
        userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }
        
        val overview = getOverview(userId)
        val recentPredictions = getRecentPredictions(userId)
        val upcomingPredictions = getUpcomingPredictions(userId)
        val categoryBreakdown = getCategoryBreakdown(userId)
        val activityTimeline = getActivityTimeline(userId)
        val insights = generateInsights(userId)
        
        return Dashboard(
            overview = overview,
            recentPredictions = recentPredictions,
            upcomingPredictions = upcomingPredictions,
            categoryBreakdown = categoryBreakdown,
            activityTimeline = activityTimeline,
            insights = insights
        )
    }
    
    @Transactional(readOnly = true)
    fun getOverview(userId: Long): DashboardOverview {
        val allPredictions = predictionRepository.findByUserId(userId, limit = 10000, offset = 0)
        
        val totalPredictions = allPredictions.size
        val activePredictions = allPredictions.count { it.status == PredictionStatus.ACTIVE }
        val completedPredictions = allPredictions.count { it.status == PredictionStatus.COMPLETED }
        val pendingPredictions = allPredictions.count { it.status == PredictionStatus.PENDING }
        
        val accuratePredictions = allPredictions.count { 
            it.status == PredictionStatus.COMPLETED && it.wasAccurate == true 
        }
        
        val accuracyRate = if (completedPredictions > 0) {
            (accuratePredictions.toDouble() / completedPredictions.toDouble()) * 100
        } else {
            0.0
        }
        
        // Calculate this week's stats
        val thisWeekStart = LocalDateTime.now().minusDays(7)
        val thisWeekPredictions = allPredictions.count { it.createdAt.isAfter(thisWeekStart) }
        val thisWeekCompletions = allPredictions.count { 
            it.completedAt?.isAfter(thisWeekStart) == true 
        }
        
        // Calculate trends
        val lastWeekStart = LocalDateTime.now().minusDays(14)
        val lastWeekEnd = LocalDateTime.now().minusDays(7)
        val lastWeekPredictions = allPredictions.count { 
            it.createdAt.isAfter(lastWeekStart) && it.createdAt.isBefore(lastWeekEnd)
        }
        
        val predictionTrend = calculateTrend(lastWeekPredictions, thisWeekPredictions)
        
        // Overdue predictions
        val now = LocalDateTime.now()
        val overduePredictions = allPredictions.count { 
            it.status == PredictionStatus.ACTIVE && it.targetDate.isBefore(now)
        }
        
        return DashboardOverview(
            totalPredictions = totalPredictions,
            activePredictions = activePredictions,
            completedPredictions = completedPredictions,
            pendingPredictions = pendingPredictions,
            accuracyRate = accuracyRate,
            thisWeekPredictions = thisWeekPredictions,
            thisWeekCompletions = thisWeekCompletions,
            predictionTrend = predictionTrend,
            overduePredictions = overduePredictions
        )
    }
    
    @Transactional(readOnly = true)
    fun getRecentPredictions(userId: Long, limit: Int = 10): List<Prediction> {
        return predictionRepository.findByUserIdOrderByCreatedAtDesc(userId, limit, 0)
    }
    
    @Transactional(readOnly = true)
    fun getUpcomingPredictions(userId: Long, limit: Int = 10): List<PredictionWithTimeToTarget> {
        val now = LocalDateTime.now()
        val upcoming = predictionRepository.findByUserIdAndStatusAndTargetDateAfter(
            userId,
            PredictionStatus.ACTIVE,
            now,
            limit,
            0
        )
        
        return upcoming.map { prediction ->
            val daysUntilTarget = ChronoUnit.DAYS.between(now, prediction.targetDate)
            PredictionWithTimeToTarget(
                prediction = prediction,
                daysUntilTarget = daysUntilTarget.toInt()
            )
        }.sortedBy { it.daysUntilTarget }
    }
    
    @Transactional(readOnly = true)
    fun getCategoryBreakdown(userId: Long): List<CategoryStats> {
        val categories = categoryRepository.findByUserIdAndIsActive(userId, true)
        val allPredictions = predictionRepository.findByUserId(userId, limit = 10000, offset = 0)
        
        return categories.map { category ->
            val categoryPredictions = allPredictions.filter { it.category == category.name }
            
            val total = categoryPredictions.size
            val active = categoryPredictions.count { it.status == PredictionStatus.ACTIVE }
            val completed = categoryPredictions.count { it.status == PredictionStatus.COMPLETED }
            val accurate = categoryPredictions.count { 
                it.status == PredictionStatus.COMPLETED && it.wasAccurate == true 
            }
            
            val accuracyRate = if (completed > 0) {
                (accurate.toDouble() / completed.toDouble()) * 100
            } else {
                0.0
            }
            
            CategoryStats(
                category = category,
                totalPredictions = total,
                activePredictions = active,
                completedPredictions = completed,
                accuracyRate = accuracyRate
            )
        }.sortedByDescending { it.totalPredictions }
    }
    
    @Transactional(readOnly = true)
    fun getActivityTimeline(userId: Long, days: Int = 30): List<ActivityDay> {
        val startDate = LocalDateTime.now().minusDays(days.toLong())
        val predictions = predictionRepository.findByUserIdAndCreatedAfter(userId, startDate)
        val completions = predictionRepository.findByUserIdAndCompletedAfter(userId, startDate)
        
        val timeline = mutableListOf<ActivityDay>()
        
        for (i in 0 until days) {
            val date = LocalDateTime.now().minusDays(i.toLong()).toLocalDate()
            
            val predictionsOnDay = predictions.count { it.createdAt.toLocalDate() == date }
            val completionsOnDay = completions.count { it.completedAt?.toLocalDate() == date }
            
            timeline.add(
                ActivityDay(
                    date = date.toString(),
                    predictionsCreated = predictionsOnDay,
                    predictionsCompleted = completionsOnDay,
                    totalActivity = predictionsOnDay + completionsOnDay
                )
            )
        }
        
        return timeline.reversed()
    }
    
    @Transactional(readOnly = true)
    fun generateInsights(userId: Long): List<Insight> {
        val insights = mutableListOf<Insight>()
        val allPredictions = predictionRepository.findByUserId(userId, limit = 10000, offset = 0)
        
        // Overdue predictions insight
        val now = LocalDateTime.now()
        val overdue = allPredictions.filter { 
            it.status == PredictionStatus.ACTIVE && it.targetDate.isBefore(now)
        }
        if (overdue.isNotEmpty()) {
            insights.add(
                Insight(
                    type = "warning",
                    title = "Overdue Predictions",
                    message = "You have ${overdue.size} prediction(s) that need review",
                    action = "Review Now",
                    actionUrl = "/predictions?status=overdue"
                )
            )
        }
        
        // High accuracy insight
        val completed = allPredictions.filter { it.status == PredictionStatus.COMPLETED }
        if (completed.size >= 10) {
            val accurate = completed.count { it.wasAccurate == true }
            val accuracyRate = (accurate.toDouble() / completed.size) * 100
            
            if (accuracyRate >= 80) {
                insights.add(
                    Insight(
                        type = "success",
                        title = "Great Accuracy!",
                        message = "Your prediction accuracy is ${String.format("%.1f", accuracyRate)}%",
                        action = null,
                        actionUrl = null
                    )
                )
            }
        }
        
        // Best performing category
        val categoryBreakdown = getCategoryBreakdown(userId)
        val bestCategory = categoryBreakdown
            .filter { it.completedPredictions >= 5 }
            .maxByOrNull { it.accuracyRate }
        
        if (bestCategory != null && bestCategory.accuracyRate >= 75) {
            insights.add(
                Insight(
                    type = "info",
                    title = "Top Category",
                    message = "${bestCategory.category.name} predictions have ${String.format("%.1f", bestCategory.accuracyRate)}% accuracy",
                    action = "View Category",
                    actionUrl = "/categories/${bestCategory.category.id}"
                )
            )
        }
        
        // Pending feedback
        val needsFeedback = allPredictions.filter { 
            it.status == PredictionStatus.ACTIVE && 
            it.targetDate.isBefore(now) &&
            feedbackRepository.findByPredictionId(it.id!!).isEmpty()
        }
        if (needsFeedback.isNotEmpty()) {
            insights.add(
                Insight(
                    type = "info",
                    title = "Feedback Needed",
                    message = "${needsFeedback.size} prediction(s) are ready for feedback",
                    action = "Provide Feedback",
                    actionUrl = "/predictions?status=needs-feedback"
                )
            )
        }
        
        // Streak insight
        val recentActivity = getActivityTimeline(userId, 7)
        val activeDays = recentActivity.count { it.totalActivity > 0 }
        if (activeDays >= 5) {
            insights.add(
                Insight(
                    type = "success",
                    title = "Active Week!",
                    message = "You've been active on $activeDays out of 7 days this week",
                    action = null,
                    actionUrl = null
                )
            )
        }
        
        return insights
    }
    
    @Transactional(readOnly = true)
    fun getQuickStats(userId: Long): QuickStats {
        val overview = getOverview(userId)
        val categories = categoryRepository.countByUserId(userId)
        val user = userRepository.findById(userId).orElseThrow()
        
        val daysSinceJoined = ChronoUnit.DAYS.between(user.createdAt, LocalDateTime.now())
        
        return QuickStats(
            totalPredictions = overview.totalPredictions,
            accuracyRate = overview.accuracyRate,
            activeCategories = categories,
            daysSinceJoined = daysSinceJoined.toInt()
        )
    }
    
    @Transactional(readOnly = true)
    fun getPerformanceMetrics(userId: Long): PerformanceMetrics {
        val allPredictions = predictionRepository.findByUserId(userId, limit = 10000, offset = 0)
        val completed = allPredictions.filter { it.status == PredictionStatus.COMPLETED }
        
        val avgConfidence = allPredictions.mapNotNull { it.confidence }.average()
        
        val accurateWithHighConfidence = completed.count { 
            it.wasAccurate == true && (it.confidence ?: 0.0) >= 0.7
        }
        val inaccurateWithHighConfidence = completed.count { 
            it.wasAccurate == false && (it.confidence ?: 0.0) >= 0.7
        }
        
        val calibration = if (completed.isNotEmpty()) {
            (accurateWithHighConfidence.toDouble() / (accurateWithHighConfidence + inaccurateWithHighConfidence).coerceAtLeast(1)) * 100
        } else {
            0.0
        }
        
        return PerformanceMetrics(
            averageConfidence = avgConfidence,
            calibrationScore = calibration,
            totalCompletedPredictions = completed.size,
            highConfidencePredictions = completed.count { (it.confidence ?: 0.0) >= 0.7 }
        )
    }
    
    private fun calculateTrend(previous: Int, current: Int): String {
        return when {
            current > previous -> "up"
            current < previous -> "down"
            else -> "stable"
        }
    }
}

data class Dashboard(
    val overview: DashboardOverview,
    val recentPredictions: List<Prediction>,
    val upcomingPredictions: List<PredictionWithTimeToTarget>,
    val categoryBreakdown: List<CategoryStats>,
    val activityTimeline: List<ActivityDay>,
    val insights: List<Insight>
)

data class DashboardOverview(
    val totalPredictions: Int,
    val activePredictions: Int,
    val completedPredictions: Int,
    val pendingPredictions: Int,
    val accuracyRate: Double,
    val thisWeekPredictions: Int,
    val thisWeekCompletions: Int,
    val predictionTrend: String,
    val overduePredictions: Int
)

data class PredictionWithTimeToTarget(
    val prediction: Prediction,
    val daysUntilTarget: Int
)

data class CategoryStats(
    val category: Category,
    val totalPredictions: Int,
    val activePredictions: Int,
    val completedPredictions: Int,
    val accuracyRate: Double
)

data class ActivityDay(
    val date: String,
    val predictionsCreated: Int,
    val predictionsCompleted: Int,
    val totalActivity: Int
)

data class Insight(
    val type: String, // success, warning, info, error
    val title: String,
    val message: String,
    val action: String?,
    val actionUrl: String?
)

data class QuickStats(
    val totalPredictions: Int,
    val accuracyRate: Double,
    val activeCategories: Int,
    val daysSinceJoined: Int
)

data class PerformanceMetrics(
    val averageConfidence: Double,
    val calibrationScore: Double,
    val totalCompletedPredictions: Int,
    val highConfidencePredictions: Int
)