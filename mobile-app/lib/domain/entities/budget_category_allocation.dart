import 'package:equatable/equatable.dart';

/// Entity representing the allocation of budget to a specific category
class BudgetCategoryAllocation extends Equatable {

  const BudgetCategoryAllocation({
    required this.categoryId,
    required this.categoryName,
    required this.allocatedAmount,
    required this.spentAmount,
    required this.remainingAmount,
  });

  /// Create from JSON
  factory BudgetCategoryAllocation.fromJson(Map<String, dynamic> json) {
    final allocatedAmount =
        (json['allocated_amount'] ?? json['allocatedAmount'] ?? 0).toDouble();
    final spentAmount =
        (json['spent_amount'] ?? json['spentAmount'] ?? 0).toDouble();
    final remainingAmount = (json['remaining_amount'] ??
            json['remainingAmount'] ??
            (allocatedAmount - spentAmount))
        .toDouble();

    return BudgetCategoryAllocation(
      categoryId: json['category_id'] ?? json['categoryId'] ?? '',
      categoryName: json['category_name'] ?? json['categoryName'] ?? '',
      allocatedAmount: allocatedAmount,
      spentAmount: spentAmount,
      remainingAmount: remainingAmount,
    );
  }
  final String categoryId;
  final String categoryName;
  final double allocatedAmount;
  final double spentAmount;
  final double remainingAmount;

  /// Check if this category allocation is over budget
  bool get isOverBudget => spentAmount > allocatedAmount;

  /// Get the amount over budget (0 if not over budget)
  double get overBudgetAmount =>
      isOverBudget ? spentAmount - allocatedAmount : 0.0;

  /// Get the utilization rate as a percentage
  double get utilizationRate =>
      allocatedAmount > 0 ? (spentAmount / allocatedAmount) * 100.0 : 0.0;

  /// Get the remaining percentage
  double get remainingPercentage =>
      allocatedAmount > 0 ? (remainingAmount / allocatedAmount) * 100.0 : 0.0;

  /// Convert to JSON
  Map<String, dynamic> toJson() {
    return {
      'category_id': categoryId,
      'category_name': categoryName,
      'allocated_amount': allocatedAmount,
      'spent_amount': spentAmount,
      'remaining_amount': remainingAmount,
    };
  }

  /// Create a copy with updated fields
  BudgetCategoryAllocation copyWith({
    String? categoryId,
    String? categoryName,
    double? allocatedAmount,
    double? spentAmount,
    double? remainingAmount,
  }) {
    return BudgetCategoryAllocation(
      categoryId: categoryId ?? this.categoryId,
      categoryName: categoryName ?? this.categoryName,
      allocatedAmount: allocatedAmount ?? this.allocatedAmount,
      spentAmount: spentAmount ?? this.spentAmount,
      remainingAmount: remainingAmount ?? this.remainingAmount,
    );
  }

  /// Update spent amount and recalculate remaining
  BudgetCategoryAllocation updateSpent(double newSpentAmount) {
    return BudgetCategoryAllocation(
      categoryId: categoryId,
      categoryName: categoryName,
      allocatedAmount: allocatedAmount,
      spentAmount: newSpentAmount,
      remainingAmount: allocatedAmount - newSpentAmount,
    );
  }

  /// Update allocated amount and recalculate remaining
  BudgetCategoryAllocation updateAllocated(double newAllocatedAmount) {
    return BudgetCategoryAllocation(
      categoryId: categoryId,
      categoryName: categoryName,
      allocatedAmount: newAllocatedAmount,
      spentAmount: spentAmount,
      remainingAmount: newAllocatedAmount - spentAmount,
    );
  }

  @override
  List<Object?> get props => [
        categoryId,
        categoryName,
        allocatedAmount,
        spentAmount,
        remainingAmount,
      ];

  @override
  String toString() {
    return 'BudgetCategoryAllocation(categoryId: $categoryId, categoryName: $categoryName, '
        'allocatedAmount: $allocatedAmount, spentAmount: $spentAmount, '
        'remainingAmount: $remainingAmount)';
  }
}
