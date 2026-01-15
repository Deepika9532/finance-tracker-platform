import 'package:equatable/equatable.dart';

enum PredictionType { income, expense, saving, investment, budget }

enum ConfidenceLevel { low, medium, high }

enum TrendDirection { increasing, decreasing, stable }

/// Represents a single prediction for a specific category
class Prediction extends Equatable {
  final String id;
  final String category;
  final PredictionType type;
  final double predictedValue;
  final double currentValue;
  final double difference;
  final ConfidenceLevel confidence;
  final DateTime date;
  final String description;
  final List<PredictionFactor> factors;

  const Prediction({
    required this.id,
    required this.category,
    required this.type,
    required this.predictedValue,
    required this.currentValue,
    required this.difference,
    required this.confidence,
    required this.date,
    required this.description,
    required this.factors,
  });

  @override
  List<Object?> get props => [
    id,
    category,
    type,
    predictedValue,
    currentValue,
    difference,
    confidence,
    date,
    description,
    factors,
  ];

  double get percentageChange {
    if (currentValue == 0) return 0.0;
    return ((predictedValue - currentValue) / currentValue) * 100;
  }

  Prediction copyWith({
    String? id,
    String? category,
    PredictionType? type,
    double? predictedValue,
    double? currentValue,
    double? difference,
    ConfidenceLevel? confidence,
    DateTime? date,
    String? description,
    List<PredictionFactor>? factors,
  }) {
    return Prediction(
      id: id ?? this.id,
      category: category ?? this.category,
      type: type ?? this.type,
      predictedValue: predictedValue ?? this.predictedValue,
      currentValue: currentValue ?? this.currentValue,
      difference: difference ?? this.difference,
      confidence: confidence ?? this.confidence,
      date: date ?? this.date,
      description: description ?? this.description,
      factors: factors ?? this.factors,
    );
  }
}

/// Represents a factor that influences a prediction
class PredictionFactor extends Equatable {
  final String name;
  final double
  weight; // How much this factor influences the prediction (0.0 to 1.0)
  final String description;
  final TrendDirection trend;

  const PredictionFactor({
    required this.name,
    required this.weight,
    required this.description,
    required this.trend,
  });

  @override
  List<Object?> get props => [name, weight, description, trend];

  PredictionFactor copyWith({
    String? name,
    double? weight,
    String? description,
    TrendDirection? trend,
  }) {
    return PredictionFactor(
      name: name ?? this.name,
      weight: weight ?? this.weight,
      description: description ?? this.description,
      trend: trend ?? this.trend,
    );
  }
}

/// Represents a summary of predictions for a given period
class PredictionSummary extends Equatable {
  final double totalPredictedIncome;
  final double totalPredictedExpenses;
  final double totalPredictedSavings;
  final double netChange;
  final double savingsRate;
  final ConfidenceLevel overallConfidence;
  final DateTime periodStart;
  final DateTime periodEnd;
  final String recommendation;
  final List<CategoryPrediction> categoryPredictions;

  const PredictionSummary({
    required this.totalPredictedIncome,
    required this.totalPredictedExpenses,
    required this.totalPredictedSavings,
    required this.netChange,
    required this.savingsRate,
    required this.overallConfidence,
    required this.periodStart,
    required this.periodEnd,
    required this.recommendation,
    required this.categoryPredictions,
  });

  @override
  List<Object?> get props => [
    totalPredictedIncome,
    totalPredictedExpenses,
    totalPredictedSavings,
    netChange,
    savingsRate,
    overallConfidence,
    periodStart,
    periodEnd,
    recommendation,
    categoryPredictions,
  ];

  double get projectedBalance => totalPredictedIncome - totalPredictedExpenses;

  PredictionSummary copyWith({
    double? totalPredictedIncome,
    double? totalPredictedExpenses,
    double? totalPredictedSavings,
    double? netChange,
    double? savingsRate,
    ConfidenceLevel? overallConfidence,
    DateTime? periodStart,
    DateTime? periodEnd,
    String? recommendation,
    List<CategoryPrediction>? categoryPredictions,
  }) {
    return PredictionSummary(
      totalPredictedIncome: totalPredictedIncome ?? this.totalPredictedIncome,
      totalPredictedExpenses:
          totalPredictedExpenses ?? this.totalPredictedExpenses,
      totalPredictedSavings:
          totalPredictedSavings ?? this.totalPredictedSavings,
      netChange: netChange ?? this.netChange,
      savingsRate: savingsRate ?? this.savingsRate,
      overallConfidence: overallConfidence ?? this.overallConfidence,
      periodStart: periodStart ?? this.periodStart,
      periodEnd: periodEnd ?? this.periodEnd,
      recommendation: recommendation ?? this.recommendation,
      categoryPredictions: categoryPredictions ?? this.categoryPredictions,
    );
  }
}

/// Represents a prediction for a specific category
class CategoryPrediction extends Equatable {
  final String category;
  final double predictedValue;
  final double currentValue;
  final double change;
  final TrendDirection trend;
  final ConfidenceLevel confidence;
  final List<Prediction> subPredictions;

  const CategoryPrediction({
    required this.category,
    required this.predictedValue,
    required this.currentValue,
    required this.change,
    required this.trend,
    required this.confidence,
    required this.subPredictions,
  });

  @override
  List<Object?> get props => [
    category,
    predictedValue,
    currentValue,
    change,
    trend,
    confidence,
    subPredictions,
  ];

  double get percentageChange {
    if (currentValue == 0) return 0.0;
    return ((predictedValue - currentValue) / currentValue) * 100;
  }

  CategoryPrediction copyWith({
    String? category,
    double? predictedValue,
    double? currentValue,
    double? change,
    TrendDirection? trend,
    ConfidenceLevel? confidence,
    List<Prediction>? subPredictions,
  }) {
    return CategoryPrediction(
      category: category ?? this.category,
      predictedValue: predictedValue ?? this.predictedValue,
      currentValue: currentValue ?? this.currentValue,
      change: change ?? this.change,
      trend: trend ?? this.trend,
      confidence: confidence ?? this.confidence,
      subPredictions: subPredictions ?? this.subPredictions,
    );
  }
}

/// Represents a prediction timeline with multiple points
class PredictionTimeline extends Equatable {
  final String category;
  final List<TimelinePoint> points;
  final TrendDirection overallTrend;
  final ConfidenceLevel confidence;

  const PredictionTimeline({
    required this.category,
    required this.points,
    required this.overallTrend,
    required this.confidence,
  });

  @override
  List<Object?> get props => [category, points, overallTrend, confidence];

  TimelinePoint get earliestPoint =>
      points.firstWhere((point) => true, orElse: () => points.first);
  TimelinePoint get latestPoint =>
      points.lastWhere((point) => true, orElse: () => points.last);

  PredictionTimeline copyWith({
    String? category,
    List<TimelinePoint>? points,
    TrendDirection? overallTrend,
    ConfidenceLevel? confidence,
  }) {
    return PredictionTimeline(
      category: category ?? this.category,
      points: points ?? this.points,
      overallTrend: overallTrend ?? this.overallTrend,
      confidence: confidence ?? this.confidence,
    );
  }
}

/// Represents a single point in a prediction timeline
class TimelinePoint extends Equatable {
  final DateTime date;
  final double value;
  final ConfidenceLevel confidence;

  const TimelinePoint({
    required this.date,
    required this.value,
    required this.confidence,
  });

  @override
  List<Object?> get props => [date, value, confidence];

  TimelinePoint copyWith({
    DateTime? date,
    double? value,
    ConfidenceLevel? confidence,
  }) {
    return TimelinePoint(
      date: date ?? this.date,
      value: value ?? this.value,
      confidence: confidence ?? this.confidence,
    );
  }
}
