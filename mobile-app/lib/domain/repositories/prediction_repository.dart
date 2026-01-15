import 'package:dartz/dartz.dart';
import 'package:finance_tracker_mobile/domain/entities/prediction.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';

abstract class PredictionRepository {
  // Spending Predictions
  Future<Either<Failure, SpendingPrediction>> getSpendingPrediction({
    int? monthsAhead,
  });

  // Category Predictions
  Future<Either<Failure, CategoryPrediction>> getCategoryPredictions({
    required String categoryId,
    int? monthsAhead,
  });

  // Anomaly Detection
  Future<Either<Failure, AnomalyDetection>> getAnomalyDetection({
    DateTime? startDate,
    DateTime? endDate,
  });

  // Budget Recommendations
  Future<Either<Failure, BudgetRecommendation>> getBudgetRecommendations(
    String budgetId,
  );

  // Savings Opportunities
  Future<Either<Failure, SavingsOpportunity>> getSavingsOpportunities();

  // Prediction Insights
  Future<Either<Failure, List<PredictionInsight>>> getPredictionInsights();

  // Trend Analysis
  Future<Either<Failure, Map<String, dynamic>>> getSpendingTrendAnalysis({
    int? lookbackMonths,
    int? forecastMonths,
  });

  // Risk Assessment
  Future<Either<Failure, Map<String, dynamic>>> getFinancialRiskAssessment();

  // Goal-based Predictions
  Future<Either<Failure, Map<String, dynamic>>> predictGoalAchievement({
    required double targetAmount,
    required DateTime targetDate,
    required String goalType,
  });

  // Scenario Analysis
  Future<Either<Failure, Map<String, dynamic>>> analyzeScenario({
    required Map<String, dynamic> scenarioParameters,
  });

  // Model Training
  Future<Either<Failure, void>> trainPredictionModel();

  // Prediction Accuracy
  Future<Either<Failure, Map<String, dynamic>>> getPredictionAccuracy();

  // Custom Predictions
  Future<Either<Failure, Map<String, dynamic>>> getCustomPrediction({
    required Map<String, dynamic> parameters,
  });
}
