import 'package:equatable/equatable.dart';
import 'package:decimal/decimal.dart';

class BudgetCategory extends Equatable {

  const BudgetCategory({
    required this.id,
    required this.budgetId,
    required this.categoryId,
    required this.categoryName,
    required this.allocatedAmount,
    required this.spentAmount,
    required this.remainingAmount,
    required this.percentageUsed,
    required this.isOverBudget,
    required this.createdAt,
    required this.updatedAt,
  });
  final String id;
  final String budgetId;
  final String categoryId;
  final String categoryName;
  final Decimal allocatedAmount;
  final Decimal spentAmount;
  final Decimal remainingAmount;
  final double percentageUsed;
  final bool isOverBudget;
  final DateTime createdAt;
  final DateTime updatedAt;

  BudgetCategory copyWith({
    String? id,
    String? budgetId,
    String? categoryId,
    String? categoryName,
    Decimal? allocatedAmount,
    Decimal? spentAmount,
    Decimal? remainingAmount,
    double? percentageUsed,
    bool? isOverBudget,
    DateTime? createdAt,
    DateTime? updatedAt,
  }) {
    return BudgetCategory(
      id: id ?? this.id,
      budgetId: budgetId ?? this.budgetId,
      categoryId: categoryId ?? this.categoryId,
      categoryName: categoryName ?? this.categoryName,
      allocatedAmount: allocatedAmount ?? this.allocatedAmount,
      spentAmount: spentAmount ?? this.spentAmount,
      remainingAmount: remainingAmount ?? this.remainingAmount,
      percentageUsed: percentageUsed ?? this.percentageUsed,
      isOverBudget: isOverBudget ?? this.isOverBudget,
      createdAt: createdAt ?? this.createdAt,
      updatedAt: updatedAt ?? this.updatedAt,
    );
  }

  @override
  List<Object> get props => [
    id,
    budgetId,
    categoryId,
    categoryName,
    allocatedAmount,
    spentAmount,
    remainingAmount,
    percentageUsed,
    isOverBudget,
    createdAt,
    updatedAt,
  ];

  @override
  String toString() => 'BudgetCategory(id: $id, category: $categoryName, '
      'allocated: $allocatedAmount, spent: $spentAmount)';
}