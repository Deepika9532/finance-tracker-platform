import 'package:dartz/dartz.dart';
import 'package:finance_tracker_mobile/domain/repositories/budget_repository.dart';
import 'package:finance_tracker_mobile/domain/entities/budget.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';  // Keep this if it exists in your project

class CreateBudgetUseCase {

  CreateBudgetUseCase(this.repository);
  final BudgetRepository repository;

  Future<Either<Failure, Budget>> execute(
      CreateBudgetParams params,
      ) async {
    // Validate budget data
    final validationResult = _validateBudget(params);
    if (validationResult != null) {
      return Left(validationResult);
    }

    // Check for overlapping budgets
    final overlapResult = await _checkForOverlappingBudgets(params);
    if (overlapResult != null) {
      return Left(overlapResult);
    }

    // Prepare budget data
    final budgetData = _prepareBudgetData(params);

    // Create budget
    final result = await repository.createBudget(budgetData);

    // Log budget creation
    await _logBudgetCreation(params);

    return result;
  }

  ValidationFailure? _validateBudget(CreateBudgetParams params) {
    if (params.name.isEmpty) {
      return ValidationFailure.single('Budget name is required');
    }

    if (params.totalAmount <= 0) {
      return ValidationFailure.single('Budget amount must be greater than 0');
    }

    if (params.startDate.isAfter(params.endDate)) {
      return ValidationFailure.single('Start date cannot be after end date');
    }

    final duration = params.endDate.difference(params.startDate);
    if (duration.inDays < 1) {
      return ValidationFailure.single('Budget period must be at least 1 day');
    }

    if (duration.inDays > 365) {
      return ValidationFailure.single('Budget period cannot exceed 1 year');
    }

    // Validate categories
    if (params.categories.isEmpty) {
      return ValidationFailure.single('At least one category is required');
    }

    final totalCategoryAmount = params.categories.fold(
      0.0,
          (sum, category) => sum + category.allocatedAmount,
    );

    if ((totalCategoryAmount - params.totalAmount).abs() > 0.01) {
      return ValidationFailure.single(
        'Category allocations must equal total budget amount',
      );
    }

    return null;
  }

  Future<ValidationFailure?> _checkForOverlappingBudgets(
      CreateBudgetParams params,
      ) async {
    final budgetsResult = await repository.getBudgets(
      startDate: params.startDate.subtract(const Duration(days: 30)),
      endDate: params.endDate.add(const Duration(days: 30)),
    );

    return budgetsResult.fold(
          (failure) => null, // If we can't check, proceed anyway
          (budgets) {
        final overlappingBudgets = budgets.where((budget) {
          return params.startDate.isBefore(budget.endDate) &&
              params.endDate.isAfter(budget.startDate);
        }).toList();

        if (overlappingBudgets.isNotEmpty) {
          return ValidationFailure.single(
            'Budget overlaps with existing budget(s): '
                '${overlappingBudgets.map((b) => b.name).join(', ')}',
          );
        }

        return null;
      },
    );
  }

  Map<String, dynamic> _prepareBudgetData(CreateBudgetParams params) {
    return {
      'name': params.name,
      'description': params.description ?? '',
      'total_amount': params.totalAmount,
      'start_date': params.startDate.toIso8601String(),
      'end_date': params.endDate.toIso8601String(),
      'categories': params.categories
          .map((category) => {
        'category_id': category.categoryId,
        'allocated_amount': category.allocatedAmount,
      })
          .toList(),
      'notifications_enabled': params.notificationsEnabled,
      'auto_rollover': params.autoRollover,
    };
  }

  Future<void> _logBudgetCreation(CreateBudgetParams params) async {
    // Log budget creation for analytics
    // Implement your logging logic here
  }
}

class CreateBudgetParams {

  const CreateBudgetParams({
    required this.name,
    this.description,
    required this.totalAmount,
    required this.startDate,
    required this.endDate,
    required this.categories,
    this.notificationsEnabled = true,
    this.autoRollover = false,
  });
  final String name;
  final String? description;
  final double totalAmount;
  final DateTime startDate;
  final DateTime endDate;
  final List<BudgetCategoryAllocation> categories;
  final bool notificationsEnabled;
  final bool autoRollover;
}

class BudgetCategoryAllocation {

  const BudgetCategoryAllocation({
    required this.categoryId,
    required this.allocatedAmount,
  });
  final String categoryId;
  final double allocatedAmount;
}