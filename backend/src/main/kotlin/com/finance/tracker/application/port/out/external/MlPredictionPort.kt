package com.example.port.out.external

import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * Output port for Machine Learning Prediction service operations
 * This interface defines the contract for ML-powered predictions
 * Implementation will be in the infrastructure layer
 */
interface MlPredictionPort {
    
    // Prediction generation
    fun generatePrediction(request: PredictionGenerationRequest): PredictionGenerationResult
    fun generateBulkPredictions(requests: List<PredictionGenerationRequest>): List<PredictionGenerationResult>
    
    // Financial predictions
    fun predictFutureExpenses(request: ExpensePredictionRequest): ExpensePredictionResult
    fun predictBudgetUtilization(request: BudgetUtilizationPredictionRequest): BudgetUtilizationPredictionResult
    fun predictCategorySpending(request: CategorySpendingPredictionRequest): CategorySpendingPredictionResult
    fun detectSpendingAnomalies(request: AnomalyDetectionRequest): AnomalyDetectionResult
    
    // Trend analysis
    fun analyzeSpendingTrends(request: TrendAnalysisRequest): TrendAnalysisResult
    fun forecastBudgetNeeds(request: BudgetForecastRequest): BudgetForecastResult
    fun predictMonthlyExpenses(request: MonthlyExpenseForecastRequest): MonthlyExpenseForecastResult
    
    // Recommendation engine
    fun generateBudgetRecommendations(request: BudgetRecommendationRequest): BudgetRecommendationResult
    fun suggestCategoryOptimization(request: CategoryOptimizationRequest): CategoryOptimizationResult
    fun recommendSavingsGoals(request: SavingsGoalRequest): SavingsGoalResult
    
    // Pattern recognition
    fun identifySpendingPatterns(request: PatternRecognitionRequest): PatternRecognitionResult
    fun detectRecurringTransactions(request: RecurringDetectionRequest): RecurringDetectionResult
    fun categorizeTransaction(request: TransactionCategorizationRequest): TransactionCategorizationResult
    
    // Model management
    fun trainModel(request: ModelTrainingRequest): ModelTrainingResult
    fun evaluateModel(request: ModelEvaluationRequest): ModelEvaluationResult
    fun updateModelWithFeedback(request: FeedbackUpdateRequest): FeedbackUpdateResult
    
    // Analytics
    fun calculatePredictionAccuracy(request: AccuracyCalculationRequest): AccuracyCalculationResult
    fun generateInsights(request: InsightGenerationRequest): InsightGenerationResult
    fun predictUserBehavior(request: BehaviorPredictionRequest): BehaviorPredictionResult
}

// Prediction generation
data class PredictionGenerationRequest(
    val userId: Long,
    val context: String,
    val category: String,
    val timeframe: String,
    val historicalData: Map<String, Any>? = null,
    val userPreferences: Map<String, Any>? = null
)

sealed class PredictionGenerationResult {
    data class Success(
        val description: String,
        val outcome: String,
        val confidence: Double,
        val reasoning: String,
        val factors: List<String>,
        val metadata: Map<String, Any>
    ) : PredictionGenerationResult()
    
    data class Failure(val error: String) : PredictionGenerationResult()
}

// Financial predictions
data class ExpensePredictionRequest(
    val userId: Long,
    val categoryId: Long?,
    val historicalMonths: Int = 6,
    val forecastMonths: Int = 3
)

data class ExpensePredictionResult(
    val predictions: List<MonthlyPrediction>,
    val confidence: Double,
    val trend: String, // INCREASING, DECREASING, STABLE
    val factors: List<String>
)

data class MonthlyPrediction(
    val month: String,
    val predictedAmount: BigDecimal,
    val lowerBound: BigDecimal,
    val upperBound: BigDecimal,
    val confidence: Double
)

data class BudgetUtilizationPredictionRequest(
    val userId: Long,
    val budgetId: Long,
    val currentSpending: BigDecimal,
    val daysElapsed: Int,
    val daysRemaining: Int
)

data class BudgetUtilizationPredictionResult(
    val predictedFinalSpending: BigDecimal,
    val predictedUtilizationRate: Double,
    val willExceedBudget: Boolean,
    val recommendedDailySpending: BigDecimal,
    val confidence: Double
)

data class CategorySpendingPredictionRequest(
    val userId: Long,
    val categoryId: Long,
    val predictionPeriod: String, // WEEK, MONTH, QUARTER, YEAR
    val includeSeasonality: Boolean = true
)

data class CategorySpendingPredictionResult(
    val categoryName: String,
    val predictedAmount: BigDecimal,
    val confidence: Double,
    val seasonalityFactor: Double?,
    val breakdown: List<TimePeriodPrediction>
)

data class TimePeriodPrediction(
    val period: String,
    val amount: BigDecimal,
    val confidence: Double
)

// Anomaly detection
data class AnomalyDetectionRequest(
    val userId: Long,
    val transactionId: Long?,
    val amount: BigDecimal,
    val categoryId: Long?,
    val transactionDate: LocalDateTime,
    val lookbackDays: Int = 90
)

data class AnomalyDetectionResult(
    val isAnomaly: Boolean,
    val anomalyScore: Double,
    val anomalyType: String?, // AMOUNT, FREQUENCY, TIMING, CATEGORY
    val reason: String,
    val normalRange: AmountRange,
    val recommendation: String?
)

data class AmountRange(
    val min: BigDecimal,
    val max: BigDecimal,
    val average: BigDecimal
)

// Trend analysis
data class TrendAnalysisRequest(
    val userId: Long,
    val categoryId: Long?,
    val startDate: LocalDateTime,
    val endDate: LocalDateTime,
    val granularity: String // DAILY, WEEKLY, MONTHLY
)

data class TrendAnalysisResult(
    val overallTrend: String, // INCREASING, DECREASING, STABLE, VOLATILE
    val trendStrength: Double,
    val dataPoints: List<TrendDataPoint>,
    val insights: List<String>,
    val seasonalPatterns: List<SeasonalPattern>?
)

data class TrendDataPoint(
    val date: LocalDateTime,
    val value: BigDecimal,
    val movingAverage: BigDecimal
)

data class SeasonalPattern(
    val pattern: String,
    val strength: Double,
    val description: String
)

data class BudgetForecastRequest(
    val userId: Long,
    val forecastMonths: Int = 6,
    val includeInflation: Boolean = true
)

data class BudgetForecastResult(
    val recommendations: List<BudgetForecastItem>,
    val totalRecommendedBudget: BigDecimal,
    val confidence: Double
)

data class BudgetForecastItem(
    val categoryName: String,
    val recommendedAmount: BigDecimal,
    val reasoning: String
)

data class MonthlyExpenseForecastRequest(
    val userId: Long,
    val targetMonth: String,
    val targetYear: Int
)

data class MonthlyExpenseForecastResult(
    val totalPredictedExpense: BigDecimal,
    val categoryBreakdown: List<CategoryForecast>,
    val confidence: Double,
    val comparisonToPreviousMonth: BigDecimal
)

data class CategoryForecast(
    val categoryName: String,
    val predictedAmount: BigDecimal,
    val confidence: Double
)

// Recommendations
data class BudgetRecommendationRequest(
    val userId: Long,
    val currentBudgets: List<CurrentBudgetInfo>,
    val financialGoals: List<String>?
)

data class CurrentBudgetInfo(
    val categoryId: Long,
    val categoryName: String,
    val currentAmount: BigDecimal,
    val averageSpending: BigDecimal
)

data class BudgetRecommendationResult(
    val recommendations: List<BudgetRecommendation>,
    val overallScore: Double,
    val potentialSavings: BigDecimal
)

data class BudgetRecommendation(
    val categoryName: String,
    val currentBudget: BigDecimal,
    val recommendedBudget: BigDecimal,
    val reason: String,
    val priority: String, // HIGH, MEDIUM, LOW
    val potentialSavings: BigDecimal
)

data class CategoryOptimizationRequest(
    val userId: Long,
    val optimizationGoal: String // MINIMIZE_SPENDING, BALANCE_BUDGET, MAXIMIZE_SAVINGS
)

data class CategoryOptimizationResult(
    val suggestions: List<OptimizationSuggestion>,
    val projectedSavings: BigDecimal,
    val implementationDifficulty: String // EASY, MODERATE, HARD
)

data class OptimizationSuggestion(
    val categoryName: String,
    val suggestion: String,
    val expectedImpact: BigDecimal,
    val confidence: Double
)

data class SavingsGoalRequest(
    val userId: Long,
    val targetAmount: BigDecimal,
    val timeframeMonths: Int,
    val currentSavingsRate: BigDecimal?
)

data class SavingsGoalResult(
    val isAchievable: Boolean,
    val recommendedMonthlySavings: BigDecimal,
    val adjustments: List<SavingsAdjustment>,
    val projectedCompletion: LocalDateTime?
)

data class SavingsAdjustment(
    val categoryName: String,
    val suggestedReduction: BigDecimal,
    val impact: String
)

// Pattern recognition
data class PatternRecognitionRequest(
    val userId: Long,
    val analysisMonths: Int = 6
)

data class PatternRecognitionResult(
    val patterns: List<SpendingPattern>,
    val insights: List<String>
)

data class SpendingPattern(
    val patternType: String,
    val description: String,
    val frequency: String,
    val averageAmount: BigDecimal,
    val categories: List<String>
)

data class RecurringDetectionRequest(
    val userId: Long,
    val minOccurrences: Int = 2,
    val toleranceDays: Int = 3
)

data class RecurringDetectionResult(
    val recurringTransactions: List<RecurringTransaction>,
    val suggestions: List<String>
)

data class RecurringTransaction(
    val description: String,
    val amount: BigDecimal,
    val frequency: String,
    val nextExpectedDate: LocalDateTime,
    val confidence: Double
)

data class TransactionCategorizationRequest(
    val userId: Long,
    val transactionDescription: String,
    val amount: BigDecimal,
    val merchant: String?
)

data class TransactionCategorizationResult(
    val suggestedCategoryId: Long,
    val suggestedCategoryName: String,
    val confidence: Double,
    val alternativeCategories: List<CategorySuggestion>
)

data class CategorySuggestion(
    val categoryId: Long,
    val categoryName: String,
    val confidence: Double
)

// Model management
data class ModelTrainingRequest(
    val userId: Long,
    val modelType: String,
    val trainingData: Map<String, Any>,
    val hyperparameters: Map<String, Any>?
)

data class ModelTrainingResult(
    val modelId: String,
    val accuracy: Double,
    val trainingTime: Long,
    val metrics: Map<String, Double>
)

data class ModelEvaluationRequest(
    val modelId: String,
    val testData: Map<String, Any>
)

data class ModelEvaluationResult(
    val accuracy: Double,
    val precision: Double,
    val recall: Double,
    val f1Score: Double,
    val metrics: Map<String, Double>
)

data class FeedbackUpdateRequest(
    val userId: Long,
    val predictionId: Long,
    val wasAccurate: Boolean,
    val actualOutcome: String,
    val feedbackData: Map<String, Any>
)

data class FeedbackUpdateResult(
    val updated: Boolean,
    val newAccuracy: Double,
    val improvementSuggestions: List<String>
)

// Analytics
data class AccuracyCalculationRequest(
    val userId: Long,
    val predictionIds: List<Long>
)

data class AccuracyCalculationResult(
    val overallAccuracy: Double,
    val accuracyByCategory: Map<String, Double>,
    val calibrationScore: Double
)

data class InsightGenerationRequest(
    val userId: Long,
    val analysisDepth: String // BASIC, DETAILED, COMPREHENSIVE
)

data class InsightGenerationResult(
    val insights: List<Insight>,
    val score: Double
)

data class Insight(
    val type: String,
    val title: String,
    val description: String,
    val actionable: Boolean,
    val priority: String,
    val suggestedAction: String?
)

data class BehaviorPredictionRequest(
    val userId: Long,
    val predictionHorizon: Int = 30 // days
)

data class BehaviorPredictionResult(
    val likelyBehaviors: List<PredictedBehavior>,
    val riskFactors: List<String>,
    val opportunities: List<String>
)

data class PredictedBehavior(
    val behavior: String,
    val probability: Double,
    val expectedDate: LocalDateTime?,
    val impact: String
)