import 'package:equatable/equatable.dart';

class SpendingPredictionData extends Equatable {
  final String category;
  final double currentAmount;
  final double predictedAmount;
  final double confidence;
  final DateTime startDate;
  final DateTime endDate;
  final List<PredictionFactor> factors;

  const SpendingPredictionData({
    required this.category,
    required this.currentAmount,
    required this.predictedAmount,
    required this.confidence,
    required this.startDate,
    required this.endDate,
    required this.factors,
  });

  @override
  List<Object?> get props => [
    category,
    currentAmount,
    predictedAmount,
    confidence,
    startDate,
    endDate,
    factors,
  ];

  double get percentageChange {
    if (currentAmount == 0) return 0.0;
    return ((predictedAmount - currentAmount) / currentAmount) * 100;
  }

  SpendingPredictionData copyWith({
    String? category,
    double? currentAmount,
    double? predictedAmount,
    double? confidence,
    DateTime? startDate,
    DateTime? endDate,
    List<PredictionFactor>? factors,
  }) {
    return SpendingPredictionData(
      category: category ?? this.category,
      currentAmount: currentAmount ?? this.currentAmount,
      predictedAmount: predictedAmount ?? this.predictedAmount,
      confidence: confidence ?? this.confidence,
      startDate: startDate ?? this.startDate,
      endDate: endDate ?? this.endDate,
      factors: factors ?? this.factors,
    );
  }
}

class PredictionFactor extends Equatable {
  final String name;
  final double
  weight; // How much this factor influences the prediction (0.0 to 1.0)
  final String description;

  const PredictionFactor({
    required this.name,
    required this.weight,
    required this.description,
  });

  @override
  List<Object?> get props => [name, weight, description];

  PredictionFactor copyWith({
    String? name,
    double? weight,
    String? description,
  }) {
    return PredictionFactor(
      name: name ?? this.name,
      weight: weight ?? this.weight,
      description: description ?? this.description,
    );
  }
}
