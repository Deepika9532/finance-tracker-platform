import 'package:equatable/equatable.dart';

class SpendingPrediction extends Equatable {

  const SpendingPrediction({
    required this.currentSpending,
    required this.predictedSpending,
    required this.confidenceLevel,
    required this.monthlyPredictions,
    required this.categoryPredictions,
    required this.predictionDate,
    required this.predictionPeriodEnd,
    this.recommendedBudget,
  });

  factory SpendingPrediction.fromJson(Map<String, dynamic> json) {
    return SpendingPrediction(
      currentSpending: (json['current_spending'] as num).toDouble(),
      predictedSpending: (json['predicted_spending'] as num).toDouble(),
      confidenceLevel: (json['confidence_level'] as num).toDouble(),
      monthlyPredictions: (json['monthly_predictions'] as List)
          .map((e) => MonthlyPrediction.fromJson(e as Map<String, dynamic>))
          .toList(),
      categoryPredictions: (json['category_predictions'] as List)
          .map((e) => CategoryPrediction.fromJson(e as Map<String, dynamic>))
          .toList(),
      predictionDate: DateTime.parse(json['prediction_date'] as String),
      predictionPeriodEnd: DateTime.parse(
        json['prediction_period_end'] as String,
      ),
      recommendedBudget: json['recommended_budget'] != null
          ? BudgetRecommendation.fromJson(
              json['recommended_budget'] as Map<String, dynamic>,
            )
          : null,
    );
  }
  final double currentSpending;
  final double predictedSpending;
  final double confidenceLevel;
  final List<MonthlyPrediction> monthlyPredictions;
  final List<CategoryPrediction> categoryPredictions;
  final DateTime predictionDate;
  final DateTime predictionPeriodEnd;
  final BudgetRecommendation? recommendedBudget;

  double get predictedChange {
    return predictedSpending - currentSpending;
  }

  double get predictedChangePercentage {
    return currentSpending > 0 ? (predictedChange / currentSpending) * 100 : 0;
  }

  PredictionTrend get trend {
    if (predictedChangePercentage > 5) {
      return PredictionTrend.increasing;
    } else if (predictedChangePercentage < -5) {
      return PredictionTrend.decreasing;
    } else {
      return PredictionTrend.stable;
    }
  }

  @override
  List<Object?> get props => [
    currentSpending,
    predictedSpending,
    confidenceLevel,
    monthlyPredictions,
    categoryPredictions,
    predictionDate,
    predictionPeriodEnd,
    recommendedBudget,
  ];
}

class MonthlyPrediction extends Equatable {

  const MonthlyPrediction({
    required this.month,
    required this.predictedAmount,
    required this.lowerBound,
    required this.upperBound,
  });

  factory MonthlyPrediction.fromJson(Map<String, dynamic> json) {
    return MonthlyPrediction(
      month: DateTime.parse(json['month'] as String),
      predictedAmount: (json['predicted_amount'] as num).toDouble(),
      lowerBound: (json['lower_bound'] as num).toDouble(),
      upperBound: (json['upper_bound'] as num).toDouble(),
    );
  }
  final DateTime month;
  final double predictedAmount;
  final double lowerBound;
  final double upperBound;

  @override
  List<Object?> get props => [month, predictedAmount, lowerBound, upperBound];
}

class CategoryPrediction extends Equatable {

  const CategoryPrediction({
    required this.categoryId,
    required this.categoryName,
    required this.currentSpending,
    required this.predictedSpending,
    required this.confidenceLevel,
    required this.trend,
  });

  factory CategoryPrediction.fromJson(Map<String, dynamic> json) {
    return CategoryPrediction(
      categoryId: json['category_id'] as String,
      categoryName: json['category_name'] as String,
      currentSpending: (json['current_spending'] as num).toDouble(),
      predictedSpending: (json['predicted_spending'] as num).toDouble(),
      confidenceLevel: (json['confidence_level'] as num).toDouble(),
      trend: PredictionTrend.values.firstWhere(
        (e) => e.name == json['trend'],
        orElse: () => PredictionTrend.stable,
      ),
    );
  }
  final String categoryId;
  final String categoryName;
  final double currentSpending;
  final double predictedSpending;
  final double confidenceLevel;
  final PredictionTrend trend;

  @override
  List<Object?> get props => [
    categoryId,
    categoryName,
    currentSpending,
    predictedSpending,
    confidenceLevel,
    trend,
  ];
}

class AnomalyDetection extends Equatable {

  const AnomalyDetection({
    required this.anomalies,
    required this.anomalyScore,
    required this.detectionDate,
    required this.insights,
  });

  factory AnomalyDetection.fromJson(Map<String, dynamic> json) {
    return AnomalyDetection(
      anomalies: (json['anomalies'] as List)
          .map((e) => TransactionAnomaly.fromJson(e as Map<String, dynamic>))
          .toList(),
      anomalyScore: (json['anomaly_score'] as num).toDouble(),
      detectionDate: DateTime.parse(json['detection_date'] as String),
      insights: List<String>.from(json['insights'] as List),
    );
  }
  final List<TransactionAnomaly> anomalies;
  final double anomalyScore;
  final DateTime detectionDate;
  final List<String> insights;

  @override
  List<Object?> get props => [anomalies, anomalyScore, detectionDate, insights];
}

class TransactionAnomaly extends Equatable {

  const TransactionAnomaly({
    required this.transactionId,
    required this.title,
    required this.amount,
    required this.date,
    required this.categoryName,
    required this.anomalyScore,
    required this.type,
    required this.reason,
  });

  factory TransactionAnomaly.fromJson(Map<String, dynamic> json) {
    return TransactionAnomaly(
      transactionId: json['transaction_id'] as String,
      title: json['title'] as String,
      amount: (json['amount'] as num).toDouble(),
      date: DateTime.parse(json['date'] as String),
      categoryName: json['category_name'] as String,
      anomalyScore: (json['anomaly_score'] as num).toDouble(),
      type: AnomalyType.values.firstWhere(
        (e) => e.name == json['type'],
        orElse: () => AnomalyType.unusualSpending,
      ),
      reason: json['reason'] as String,
    );
  }
  final String transactionId;
  final String title;
  final double amount;
  final DateTime date;
  final String categoryName;
  final double anomalyScore;
  final AnomalyType type;
  final String reason;

  @override
  List<Object?> get props => [
    transactionId,
    title,
    amount,
    date,
    categoryName,
    anomalyScore,
    type,
    reason,
  ];
}

class BudgetRecommendation extends Equatable {

  const BudgetRecommendation({
    required this.budgetId,
    required this.budgetName,
    required this.categoryRecommendations,
    required this.estimatedSavings,
    required this.confidenceScore,
  });

  factory BudgetRecommendation.fromJson(Map<String, dynamic> json) {
    return BudgetRecommendation(
      budgetId: json['budget_id'] as String,
      budgetName: json['budget_name'] as String,
      categoryRecommendations: (json['category_recommendations'] as List)
          .map(
            (e) => CategoryRecommendation.fromJson(e as Map<String, dynamic>),
          )
          .toList(),
      estimatedSavings: (json['estimated_savings'] as num).toDouble(),
      confidenceScore: (json['confidence_score'] as num).toDouble(),
    );
  }
  final String budgetId;
  final String budgetName;
  final List<CategoryRecommendation> categoryRecommendations;
  final double estimatedSavings;
  final double confidenceScore;

  @override
  List<Object?> get props => [
    budgetId,
    budgetName,
    categoryRecommendations,
    estimatedSavings,
    confidenceScore,
  ];
}

class CategoryRecommendation extends Equatable {

  const CategoryRecommendation({
    required this.categoryId,
    required this.categoryName,
    required this.currentBudget,
    required this.recommendedBudget,
    required this.potentialSavings,
    required this.reasoning,
  });

  factory CategoryRecommendation.fromJson(Map<String, dynamic> json) {
    return CategoryRecommendation(
      categoryId: json['category_id'] as String,
      categoryName: json['category_name'] as String,
      currentBudget: (json['current_budget'] as num).toDouble(),
      recommendedBudget: (json['recommended_budget'] as num).toDouble(),
      potentialSavings: (json['potential_savings'] as num).toDouble(),
      reasoning: json['reasoning'] as String,
    );
  }
  final String categoryId;
  final String categoryName;
  final double currentBudget;
  final double recommendedBudget;
  final double potentialSavings;
  final String reasoning;

  @override
  List<Object?> get props => [
    categoryId,
    categoryName,
    currentBudget,
    recommendedBudget,
    potentialSavings,
    reasoning,
  ];
}

class SavingsOpportunity extends Equatable {

  const SavingsOpportunity({
    required this.opportunities,
    required this.totalPotentialSavings,
    required this.calculationDate,
  });

  factory SavingsOpportunity.fromJson(Map<String, dynamic> json) {
    return SavingsOpportunity(
      opportunities: (json['opportunities'] as List)
          .map((e) => Opportunity.fromJson(e as Map<String, dynamic>))
          .toList(),
      totalPotentialSavings: (json['total_potential_savings'] as num)
          .toDouble(),
      calculationDate: DateTime.parse(json['calculation_date'] as String),
    );
  }
  final List<Opportunity> opportunities;
  final double totalPotentialSavings;
  final DateTime calculationDate;

  @override
  List<Object?> get props => [
    opportunities,
    totalPotentialSavings,
    calculationDate,
  ];
}

class Opportunity extends Equatable {

  const Opportunity({
    required this.id,
    required this.type,
    required this.title,
    required this.description,
    required this.potentialSavings,
    required this.action,
    required this.confidence,
    required this.relatedCategories,
  });

  factory Opportunity.fromJson(Map<String, dynamic> json) {
    return Opportunity(
      id: json['id'] as String,
      type: OpportunityType.values.firstWhere(
        (e) => e.name == json['type'],
        orElse: () => OpportunityType.subscription,
      ),
      title: json['title'] as String,
      description: json['description'] as String,
      potentialSavings: (json['potential_savings'] as num).toDouble(),
      action: json['action'] as String,
      confidence: (json['confidence'] as num).toDouble(),
      relatedCategories: List<String>.from(json['related_categories'] as List),
    );
  }
  final String id;
  final OpportunityType type;
  final String title;
  final String description;
  final double potentialSavings;
  final String action;
  final double confidence;
  final List<String> relatedCategories;

  @override
  List<Object?> get props => [
    id,
    type,
    title,
    description,
    potentialSavings,
    action,
    confidence,
    relatedCategories,
  ];
}

enum PredictionTrend {
  increasing('Increasing'),
  decreasing('Decreasing'),
  stable('Stable');

  final String displayName;
  const PredictionTrend(this.displayName);
}

enum AnomalyType {
  unusualSpending('Unusual Spending'),
  duplicateTransaction('Duplicate Transaction'),
  irregularPattern('Irregular Pattern'),
  potentialFraud('Potential Fraud');

  final String displayName;
  const AnomalyType(this.displayName);
}

enum OpportunityType {
  subscription('Subscription'),
  utility('Utility'),
  grocery('Grocery'),
  entertainment('Entertainment'),
  dining('Dining'),
  shopping('Shopping'),
  transportation('Transportation'),
  other('Other');

  final String displayName;
  const OpportunityType(this.displayName);
}

class PredictionInsight extends Equatable {

  const PredictionInsight({
    required this.type,
    required this.title,
    required this.message,
    required this.severity,
    required this.suggestedAction,
    required this.generatedAt,
  });
  final InsightType type;
  final String title;
  final String message;
  final InsightSeverity severity;
  final String suggestedAction;
  final DateTime generatedAt;

  @override
  List<Object?> get props => [
    type,
    title,
    message,
    severity,
    suggestedAction,
    generatedAt,
  ];
}

enum InsightType {
  spendingIncrease('Spending Increase'),
  savingsOpportunity('Savings Opportunity'),
  budgetOptimization('Budget Optimization'),
  anomalyDetected('Anomaly Detected'),
  trendAlert('Trend Alert');

  final String displayName;
  const InsightType(this.displayName);
}

enum InsightSeverity {
  low('Low'),
  medium('Medium'),
  high('High'),
  critical('Critical');

  final String displayName;
  const InsightSeverity(this.displayName);
}
