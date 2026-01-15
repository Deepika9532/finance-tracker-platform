import 'package:dartz/dartz.dart';
import 'package:finance_tracker_mobile/domain/repositories/prediction_repository.dart';
import 'package:finance_tracker_mobile/domain/entities/prediction.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';

class GetPredictionsUseCase {

  GetPredictionsUseCase(this.repository);
  final PredictionRepository repository;

  Future<Either<Failure, Map<String, dynamic>>> execute(
      GetPredictionsParams params,
      ) async {
    // Validate parameters
    final validationResult = _validateParams(params);
    if (validationResult != null) {
      return Left(validationResult);
    }

    // Get predictions
    final results = await Future.wait([
      repository.getSpendingPrediction(monthsAhead: params.monthsAhead),
      repository.getPredictionInsights(),
      if (params.includeSavingsOpportunities)
        repository.getSavingsOpportunities(),
      if (params.includeAnomalyDetection) repository.getAnomalyDetection(),
    ]);

    // Check for any failures
    for (var result in results) {
      if (result.isLeft()) {
        return result as Either<Failure, Map<String, dynamic>>;
      }
    }

    // Extract results
    final spendingPrediction =
    (results[0] as Right).value as SpendingPrediction;
    final insights = (results[1] as Right).value as List<PredictionInsight>;
    final savingsOpportunities = params.includeSavingsOpportunities
        ? (results[2] as Right).value as SavingsOpportunity
        : null;
    final anomalyDetection = params.includeAnomalyDetection
        ? (results[3] as Right).value as AnomalyDetection
        : null;

    // Generate prediction summary
    final summary = _generatePredictionSummary(
      spendingPrediction,
      insights,
      savingsOpportunities,
      anomalyDetection,
    );

    // Prepare response
    final predictionsData = {
      'period': {
        'months_ahead': params.monthsAhead,
        'prediction_date': spendingPrediction.predictionDate.toIso8601String(),
        'prediction_period_end': spendingPrediction.predictionPeriodEnd
            .toIso8601String(),
      },
      'spending_prediction': spendingPrediction,
      'insights': insights,
      if (savingsOpportunities != null)
        'savings_opportunities': savingsOpportunities,
      if (anomalyDetection != null) 'anomaly_detection': anomalyDetection,
      'summary': summary,
      'confidence_level': spendingPrediction.confidenceLevel,
      'recommendations': _generateRecommendations(
        spendingPrediction,
        insights,
        savingsOpportunities,
      ),
    };

    return Right(predictionsData);
  }

  ValidationFailure? _validateParams(GetPredictionsParams params) {
    if (params.monthsAhead < 1 || params.monthsAhead > 12) {
      return const ValidationFailure(message: 'Months ahead must be between 1 and 12');
    }

    return null;
  }

  Map<String, dynamic> _generatePredictionSummary(
      SpendingPrediction spendingPrediction,
      List<PredictionInsight> insights,
      SavingsOpportunity? savingsOpportunities,
      AnomalyDetection? anomalyDetection,
      ) {
    final summary = <String, dynamic>{};

    // Spending summary
    summary['current_spending'] = spendingPrediction.currentSpending;
    summary['predicted_spending'] = spendingPrediction.predictedSpending;
    summary['predicted_change'] = spendingPrediction.predictedChange;
    summary['predicted_change_percentage'] =
        spendingPrediction.predictedChangePercentage;
    summary['trend'] = spendingPrediction.trend.name;

    // Risk assessment
    summary['risk_level'] = _calculateRiskLevel(
      spendingPrediction,
      insights,
      anomalyDetection,
    );

    // Savings potential
    if (savingsOpportunities != null) {
      summary['total_savings_potential'] =
          savingsOpportunities.totalPotentialSavings;
      summary['opportunity_count'] = savingsOpportunities.opportunities.length;
    }

    // Insight count by severity
    final insightCounts = <String, int>{};
    for (final insight in insights) {
      final severity = insight.severity.name;
      insightCounts[severity] = (insightCounts[severity] ?? 0) + 1;
    }
    summary['insight_counts'] = insightCounts;

    return summary;
  }

  String _calculateRiskLevel(
      SpendingPrediction spendingPrediction,
      List<PredictionInsight> insights,
      AnomalyDetection? anomalyDetection,
      ) {
    var riskScore = 0;

    // Spending trend risk
    if (spendingPrediction.trend == PredictionTrend.increasing &&
        spendingPrediction.predictedChangePercentage > 20) {
      riskScore += 3;
    } else if (spendingPrediction.trend == PredictionTrend.decreasing) {
      riskScore -= 1;
    }

    // High severity insights
    final highSeverityInsights = insights
        .where((i) => i.severity == InsightSeverity.high)
        .length;
    riskScore += highSeverityInsights * 2;

    // Anomaly detection
    if (anomalyDetection != null && anomalyDetection.anomalies.isNotEmpty) {
      riskScore += anomalyDetection.anomalies.length;
    }

    // Determine risk level
    if (riskScore >= 5) return 'high';
    if (riskScore >= 3) return 'medium';
    if (riskScore >= 1) return 'low';
    return 'very_low';
  }

  List<PredictionRecommendation> _generateRecommendations(
      SpendingPrediction spendingPrediction,
      List<PredictionInsight> insights,
      SavingsOpportunity? savingsOpportunities,
      ) {
    final recommendations = <PredictionRecommendation>[];

    // Spending trend recommendation
    if (spendingPrediction.trend == PredictionTrend.increasing &&
        spendingPrediction.predictedChangePercentage > 15) {
      recommendations.add(
        const PredictionRecommendation(
          type: RecommendationType.spendingControl,
          title: 'Control Spending Increase',
          description:
          'Your spending is predicted to increase significantly. '
              'Consider reviewing your budget.',
          priority: RecommendationPriority.high,
          action: 'Review and adjust your budget categories',
        ),
      );
    }

    // Savings opportunities
    if (savingsOpportunities != null &&
        savingsOpportunities.opportunities.isNotEmpty) {
      final topOpportunity = savingsOpportunities.opportunities.first;
      recommendations.add(
        PredictionRecommendation(
          type: RecommendationType.savingsOpportunity,
          title: 'Savings Opportunity',
          description:
          'You could save \$${topOpportunity.potentialSavings.toStringAsFixed(2)} '
              'by ${topOpportunity.action.toLowerCase()}',
          priority: RecommendationPriority.medium,
          action: topOpportunity.action,
        ),
      );
    }

    // Budget recommendations
    if (spendingPrediction.recommendedBudget != null) {
      recommendations.add(
        const PredictionRecommendation(
          type: RecommendationType.budgetOptimization,
          title: 'Budget Optimization',
          description:
          'Based on your spending patterns, we recommend adjusting your budget',
          priority: RecommendationPriority.medium,
          action: 'Update your budget based on recommendations',
        ),
      );
    }

    return recommendations;
  }
}

class GetPredictionsParams {

  const GetPredictionsParams({
    this.monthsAhead = 3,
    this.includeSavingsOpportunities = true,
    this.includeAnomalyDetection = true,
    this.includeCategoryPredictions = false,
  });
  final int monthsAhead;
  final bool includeSavingsOpportunities;
  final bool includeAnomalyDetection;
  final bool includeCategoryPredictions;
}

class PredictionRecommendation {

  const PredictionRecommendation({
    required this.type,
    required this.title,
    required this.description,
    required this.priority,
    required this.action,
  });
  final RecommendationType type;
  final String title;
  final String description;
  final RecommendationPriority priority;
  final String action;
}

enum RecommendationType {
  spendingControl,
  savingsOpportunity,
  budgetOptimization,
  investment,
  debtReduction,
  emergencyFund,
}

enum RecommendationPriority { low, medium, high, critical }