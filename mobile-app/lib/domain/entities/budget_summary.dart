import 'package:decimal/decimal.dart';
import 'package:finance_tracker_mobile/core/utils/decimal_converter.dart';
import 'package:finance_tracker_mobile/domain/entities/budget_category_summary.dart';
import 'package:freezed_annotation/freezed_annotation.dart';

part 'budget_summary.freezed.dart';
part 'budget_summary.g.dart';

@freezed
class BudgetSummary with _$BudgetSummary {
  const factory BudgetSummary({
    required String budgetId,
    required String budgetName,
    @DecimalConverter() required Decimal totalAllocated,
    @DecimalConverter() required Decimal totalSpent,
    @DecimalConverter() required Decimal totalRemaining,
    required double overallPercentageUsed,
    required int totalCategories,
    required int overBudgetCategories,
    required DateTime periodStart,
    required DateTime periodEnd,
    required List<BudgetCategorySummary> categories,
    required List<BudgetCategorySummary> topSpendingCategories,
    required List<BudgetCategorySummary> overBudgetCategoriesList,
  }) = _BudgetSummary;
  const BudgetSummary._();

  factory BudgetSummary.fromJson(Map<String, dynamic> json) =>
      _$BudgetSummaryFromJson(json);

  // Computed properties

  /// Check if the overall budget is over
  bool get isOverBudget => totalSpent > totalAllocated;

  /// Get the amount over budget (0 if not over budget)
  Decimal get overBudgetAmount =>
      isOverBudget ? totalSpent - totalAllocated : Decimal.zero;

  /// Get the number of days in the budget period
  int get periodDays => periodEnd.difference(periodStart).inDays;

  /// Get the number of days remaining in the budget period
  int get daysRemaining {
    final now = DateTime.now();
    if (now.isAfter(periodEnd)) return 0;
    if (now.isBefore(periodStart)) return periodDays;
    return periodEnd.difference(now).inDays;
  }

  /// Check if the budget period is active
  bool get isActive {
    final now = DateTime.now();
    return now.isAfter(periodStart) && now.isBefore(periodEnd);
  }

  /// Get the percentage of time elapsed in the budget period
  double get timeElapsedPercentage {
    final now = DateTime.now();
    if (now.isBefore(periodStart)) return 0.0;
    if (now.isAfter(periodEnd)) return 100.0;

    final totalDuration = periodEnd.difference(periodStart).inDays;
    final elapsedDuration = now.difference(periodStart).inDays;

    return totalDuration > 0 ? (elapsedDuration / totalDuration) * 100.0 : 0.0;
  }

  /// Check if spending is on track (spending percentage <= time elapsed percentage)
  bool get isOnTrack => overallPercentageUsed <= timeElapsedPercentage;

  /// Get categories that are at risk (> 80% utilized)
  List<BudgetCategorySummary> get atRiskCategories {
    return categories
        .where(
          (cat) => cat.utilizationRate > 80.0 && cat.utilizationRate <= 100.0,
        )
        .toList();
  }

  /// Get healthy categories (< 80% utilized)
  List<BudgetCategorySummary> get healthyCategories {
    return categories.where((cat) => cat.utilizationRate <= 80.0).toList();
  }

  @override
  // TODO: implement budgetId
  String get budgetId => throw UnimplementedError();

  @override
  // TODO: implement budgetName
  String get budgetName => throw UnimplementedError();

  @override
  // TODO: implement categories
  List<BudgetCategorySummary> get categories => throw UnimplementedError();

  @override
  // TODO: implement overBudgetCategories
  int get overBudgetCategories => throw UnimplementedError();

  @override
  // TODO: implement overBudgetCategoriesList
  List<BudgetCategorySummary> get overBudgetCategoriesList =>
      throw UnimplementedError();

  @override
  // TODO: implement overallPercentageUsed
  double get overallPercentageUsed => throw UnimplementedError();

  @override
  // TODO: implement periodEnd
  DateTime get periodEnd => throw UnimplementedError();

  @override
  // TODO: implement periodStart
  DateTime get periodStart => throw UnimplementedError();

  @override
  Map<String, dynamic> toJson() {
    // TODO: implement toJson
    throw UnimplementedError();
  }

  @override
  // TODO: implement topSpendingCategories
  List<BudgetCategorySummary> get topSpendingCategories =>
      throw UnimplementedError();

  @override
  // TODO: implement totalAllocated
  Decimal get totalAllocated => throw UnimplementedError();

  @override
  // TODO: implement totalCategories
  int get totalCategories => throw UnimplementedError();

  @override
  // TODO: implement totalRemaining
  Decimal get totalRemaining => throw UnimplementedError();

  @override
  // TODO: implement totalSpent
  Decimal get totalSpent => throw UnimplementedError();
}
