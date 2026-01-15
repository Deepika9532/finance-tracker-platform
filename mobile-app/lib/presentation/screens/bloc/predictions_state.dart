import 'package:equatable/equatable.dart';

abstract class PredictionsState extends Equatable {
  const PredictionsState();

  @override
  List<Object> get props => [];
}

class PredictionsInitial extends PredictionsState {}

class PredictionsLoading extends PredictionsState {}

class PredictionsLoaded extends PredictionsState {
  final List<PredictionData> predictions;
  final PredictionSummary summary;
  final List<SpendingTrend> trends;

  const PredictionsLoaded({
    required this.predictions,
    required this.summary,
    required this.trends,
  });

  @override
  List<Object> get props => [predictions, summary, trends];
}

class PredictionsError extends PredictionsState {
  final String message;

  const PredictionsError({required this.message});

  @override
  List<Object> get props => [message];
}

class PredictionsEmpty extends PredictionsState {
  const PredictionsEmpty();

  @override
  List<Object> get props => [];
}

// Data Models

class PredictionData {
  final String month;
  final double predictedIncome;
  final double predictedExpenses;
  final double predictedSavings;
  final double confidence;

  const PredictionData({
    required this.month,
    required this.predictedIncome,
    required this.predictedExpenses,
    required this.predictedSavings,
    required this.confidence,
  });

  @override
  List<Object> get props => [
    month,
    predictedIncome,
    predictedExpenses,
    predictedSavings,
    confidence,
  ];
}

class PredictionSummary {
  final double totalPredictedIncome;
  final double totalPredictedExpenses;
  final double totalPredictedSavings;
  final double netChange;
  final double savingsRate;
  final String recommendation;

  const PredictionSummary({
    required this.totalPredictedIncome,
    required this.totalPredictedExpenses,
    required this.totalPredictedSavings,
    required this.netChange,
    required this.savingsRate,
    required this.recommendation,
  });

  @override
  List<Object> get props => [
    totalPredictedIncome,
    totalPredictedExpenses,
    totalPredictedSavings,
    netChange,
    savingsRate,
    recommendation,
  ];
}

class SpendingTrend {
  final String category;
  final double currentAvg;
  final double projectedAvg;
  final double changePercentage;
  final TrendDirection direction;

  const SpendingTrend({
    required this.category,
    required this.currentAvg,
    required this.projectedAvg,
    required this.changePercentage,
    required this.direction,
  });

  @override
  List<Object> get props => [
    category,
    currentAvg,
    projectedAvg,
    changePercentage,
    direction,
  ];
}

enum TrendDirection { increasing, decreasing, stable }
