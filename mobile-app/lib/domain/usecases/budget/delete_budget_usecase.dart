import 'package:dartz/dartz.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';
import 'package:finance_tracker_mobile/domain/entities/budget.dart';
import 'package:finance_tracker_mobile/domain/repositories/budget_repository.dart';

/// =====================================================
/// Delete Budget Use Case
/// =====================================================
class DeleteBudgetUseCase {
  DeleteBudgetUseCase(this.repository);
  final BudgetRepository repository;

  Future<Either<Failure, void>> execute(DeleteBudgetParams params) async {
    if (params.budgetId.isEmpty) {
      return const Left(ValidationFailure(message: 'Budget ID is required'));
    }

    final existingBudget = await repository.getBudget(params.budgetId);

    return existingBudget.fold((failure) => Left(failure), (budget) async {
      final deletionCheck = _canDeleteBudget(budget, params);
      if (deletionCheck != null) {
        return Left(deletionCheck);
      }

      await _logBudgetDeletion(budget, params);

      return await repository.deleteBudget(params.budgetId);
    });
  }

  ValidationFailure? _canDeleteBudget(
    Budget budget,
    DeleteBudgetParams params,
  ) {
    if (budget.status == BudgetStatus.completed && !params.forceDelete) {
      return const ValidationFailure(
        message: 'Cannot delete a completed budget without force delete',
      );
    }

    if (budget.spentAmount > 0 && !params.deleteTransactions) {
      return const ValidationFailure(
        message:
            'Budget has transactions. Enable deleteTransactions flag to proceed',
      );
    }

    return null;
  }

  Future<void> _logBudgetDeletion(
    Budget budget,
    DeleteBudgetParams params,
  ) async {
    print('Deleting budget: ${budget.id}, Reason: ${params.reason}');
  }
}

/// Delete Budget Parameters
class DeleteBudgetParams {
  const DeleteBudgetParams({
    required this.budgetId,
    this.reason,
    this.forceDelete = false,
    this.deleteTransactions = false,
  });

  final String budgetId;
  final String? reason;
  final bool forceDelete;
  final bool deleteTransactions;
}

/// =====================================================
/// Update Budget Use Case
/// =====================================================
class UpdateBudgetUseCase {
  UpdateBudgetUseCase(this.repository);
  final BudgetRepository repository;

  Future<Either<Failure, Budget>> execute(UpdateBudgetParams params) async {
    final validationResult = _validateBudget(params);
    if (validationResult != null) {
      return Left(validationResult);
    }

    final overlapResult = await _checkForOverlappingBudgets(params);
    if (overlapResult != null) {
      return Left(overlapResult);
    }

    final budgetData = _prepareBudgetData(params);

    final result = await repository.updateBudget(
      id: params.budgetId, // << unified naming
      updates: budgetData, // << unified naming
    );

    await _logBudgetUpdate(params);

    return result;
  }

  ValidationFailure? _validateBudget(UpdateBudgetParams params) {
    if (params.name.isEmpty) {
      return const ValidationFailure(message: 'Budget name is required');
    }

    if (params.totalAmount <= 0) {
      return const ValidationFailure(
        message: 'Budget amount must be greater than 0',
      );
    }

    if (params.startDate.isAfter(params.endDate)) {
      return const ValidationFailure(
        message: 'Start date cannot be after end date',
      );
    }

    final duration = params.endDate.difference(params.startDate);
    if (duration.inDays < 1) {
      return const ValidationFailure(
        message: 'Budget period must be at least 1 day',
      );
    }

    if (duration.inDays > 365) {
      return const ValidationFailure(
        message: 'Budget period cannot exceed 1 year',
      );
    }

    if (params.categories.isEmpty) {
      return const ValidationFailure(
        message: 'At least one category is required',
      );
    }

    final totalCategoryAmount = params.categories.fold(
      0.0,
      (sum, category) => sum + category.allocatedAmount,
    );

    if ((totalCategoryAmount - params.totalAmount).abs() > 0.01) {
      return const ValidationFailure(
        message: 'Category allocations must equal total budget amount',
      );
    }

    return null;
  }

  Future<ValidationFailure?> _checkForOverlappingBudgets(
    UpdateBudgetParams params,
  ) async {
    final budgetsResult = await repository.getBudgets(
      startDate: params.startDate.subtract(const Duration(days: 30)),
      endDate: params.endDate.add(const Duration(days: 30)),
    );

    return budgetsResult.fold((_) => null, (budgets) {
      final overlappingBudgets = budgets.where((budget) {
        return budget.id != params.budgetId &&
            params.startDate.isBefore(budget.endDate) &&
            params.endDate.isAfter(budget.startDate);
      }).toList();

      if (overlappingBudgets.isNotEmpty) {
        return ValidationFailure(
          message:
              'Budget overlaps with existing budget(s): '
              '${overlappingBudgets.map((b) => b.name).join(', ')}',
        );
      }

      return null;
    });
  }

  Map<String, dynamic> _prepareBudgetData(UpdateBudgetParams params) {
    return {
      'name': params.name,
      'description': params.description ?? '',
      'total_amount': params.totalAmount,
      'start_date': params.startDate.toIso8601String(),
      'end_date': params.endDate.toIso8601String(),
      'categories': params.categories
          .map(
            (c) => {
              'category_id': c.categoryId,
              'allocated_amount': c.allocatedAmount,
            },
          )
          .toList(),
      'notifications_enabled': params.notificationsEnabled,
      'auto_rollover': params.autoRollover,
      'updated_at': DateTime.now().toIso8601String(),
    };
  }

  Future<void> _logBudgetUpdate(UpdateBudgetParams params) async {
    print('Updating budget: ${params.budgetId}');
  }
}

/// Update Budget Parameters
class UpdateBudgetParams {
  const UpdateBudgetParams({
    required this.budgetId,
    required this.name,
    this.description,
    required this.totalAmount,
    required this.startDate,
    required this.endDate,
    required this.categories,
    this.notificationsEnabled = true,
    this.autoRollover = false,
  });

  final String budgetId;
  final String name;
  final String? description;
  final double totalAmount;
  final DateTime startDate;
  final DateTime endDate;
  final List<BudgetCategoryAllocation> categories;
  final bool notificationsEnabled;
  final bool autoRollover;
}

/// Category allocation model shared across both use cases
class BudgetCategoryAllocation {
  const BudgetCategoryAllocation({
    required this.categoryId,
    required this.allocatedAmount,
  });

  final String categoryId;
  final double allocatedAmount;
}
