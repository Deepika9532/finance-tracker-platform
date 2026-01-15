import 'package:decimal/decimal.dart';
import 'package:finance_tracker_mobile/data/models/budget_category_model.dart';
import 'package:finance_tracker_mobile/domain/entities/budget_category_summary.dart';

/// Helper function to convert BudgetCategoryModel to BudgetCategorySummary
/// This function is explicitly typed to avoid any ambiguity
BudgetCategorySummary categoryModelToSummary(BudgetCategoryModel model) {
  final allocated = model.allocatedAmount.toDouble();
  final spent = model.spentAmount.toDouble();
  final remaining = allocated - spent;
  final utilization = allocated > 0 ? (spent / allocated) * 100.0 : 0.0;

  return BudgetCategorySummary(
    categoryId: model.categoryId,
    categoryName: model.categoryName,
    allocatedAmount: allocated,
    spentAmount: spent,
    remainingAmount: remaining,
    utilizationRate: utilization,
    isOverBudget: remaining < 0,
    recentTransactions: const [],
  );
}

/// Helper function to convert BudgetCategorySummary to BudgetCategoryModel
BudgetCategoryModel categorySummaryToModel(BudgetCategorySummary summary) {
  return BudgetCategoryModel(
    id: '${summary.categoryId}_${DateTime.now().millisecondsSinceEpoch}',
    budgetId: '',
    categoryId: summary.categoryId,
    categoryName: summary.categoryName,
    allocatedAmount: Decimal.parse(summary.allocatedAmount.toString()),
    spentAmount: Decimal.parse(summary.spentAmount.toString()),
    remainingAmount: Decimal.parse(summary.remainingAmount.toString()),
    percentageUsed: summary.utilizationRate,
    isOverBudget: summary.isOverBudget,
    createdAt: DateTime.now(),
    updatedAt: DateTime.now(),
  );
}

/// Extension to convert BudgetCategoryModel to BudgetCategorySummary
/// This bridges the gap between the data layer model and domain entity
extension BudgetCategoryModelToCategorySummaryX on BudgetCategoryModel {
  BudgetCategorySummary toSummaryEntity() => categoryModelToSummary(this);
}

/// Extension to convert BudgetCategorySummary back to BudgetCategoryModel
extension BudgetCategorySummaryToModelX on BudgetCategorySummary {
  BudgetCategoryModel toModel() => categorySummaryToModel(this);
}
