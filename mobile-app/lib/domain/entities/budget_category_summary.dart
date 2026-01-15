// lib/domain/entities/budget_category_summary.dart
import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'budget_category_summary.g.dart';

@JsonSerializable()
class BudgetCategorySummary extends Equatable {

  const BudgetCategorySummary({
    required this.categoryId,
    required this.categoryName,
    required this.allocatedAmount,
    required this.spentAmount,
    required this.remainingAmount,
    required this.utilizationRate,
    required this.isOverBudget,
    required this.recentTransactions,
  });

  factory BudgetCategorySummary.fromJson(Map<String, dynamic> json) =>
      _$BudgetCategorySummaryFromJson(json);
  final String categoryId;
  final String categoryName;
  final double allocatedAmount;
  final double spentAmount;
  final double remainingAmount;
  final double utilizationRate;
  final bool isOverBudget;
  final List<dynamic> recentTransactions;

  Map<String, dynamic> toJson() => _$BudgetCategorySummaryToJson(this);

  @override
  List<Object?> get props => [
    categoryId,
    categoryName,
    allocatedAmount,
    spentAmount,
    remainingAmount,
    utilizationRate,
    isOverBudget,
    recentTransactions,
  ];

  @override
  bool get stringify => true;

  BudgetCategorySummary copyWith({
    String? categoryId,
    String? categoryName,
    double? allocatedAmount,
    double? spentAmount,
    double? remainingAmount,
    double? utilizationRate,
    bool? isOverBudget,
    List<dynamic>? recentTransactions,
  }) {
    return BudgetCategorySummary(
      categoryId: categoryId ?? this.categoryId,
      categoryName: categoryName ?? this.categoryName,
      allocatedAmount: allocatedAmount ?? this.allocatedAmount,
      spentAmount: spentAmount ?? this.spentAmount,
      remainingAmount: remainingAmount ?? this.remainingAmount,
      utilizationRate: utilizationRate ?? this.utilizationRate,
      isOverBudget: isOverBudget ?? this.isOverBudget,
      recentTransactions: recentTransactions ?? this.recentTransactions,
    );
  }
}
