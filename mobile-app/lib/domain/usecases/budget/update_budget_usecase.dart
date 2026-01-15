import 'package:dartz/dartz.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';
import 'package:finance_tracker_mobile/domain/entities/budget.dart';
import 'package:finance_tracker_mobile/domain/repositories/budget_repository.dart';

/// Use case to update a budget by ID
class UpdateBudgetUseCase {
  UpdateBudgetUseCase(this.repository);
  final BudgetRepository repository;

  Future<Either<Failure, Budget>> execute(UpdateBudgetParams params) async {
    // Validate required inputs
    if (params.budgetId.isEmpty) {
      return const Left(ValidationFailure(message: 'Budget ID is required'));
    }

    // Input field validation
    final validationResult = _validateUpdates(params.updates);
    if (validationResult != null) {
      return Left(validationResult);
    }

    // Fetch the existing budget
    final existingBudget = await repository.getBudget(params.budgetId);

    return existingBudget.fold((failure) => Left(failure), (budget) async {
      // Business rules: can the user modify this budget?
      final modificationCheck = _canModifyBudget(budget);
      if (modificationCheck != null) {
        return Left(modificationCheck);
      }

      // Make sure we only send fields that changed
      final preparedUpdates = _prepareUpdates(params.updates, budget);

      // Skip the request entirely if nothing changed
      if (preparedUpdates.isEmpty) {
        return Right(budget);
      }

      // Update using normalized parameter names
      return await repository.updateBudget(
        id: params.budgetId,
        updates: preparedUpdates,
      );
    });
  }

  /// Validate update payload fields
  ValidationFailure? _validateUpdates(Map<String, dynamic> updates) {
    if (updates.containsKey('totalAmount') && updates['totalAmount'] <= 0) {
      return const ValidationFailure(
        message: 'Budget amount must be greater than 0',
      );
    }

    if (updates.containsKey('name') &&
        (updates['name'] as String).trim().isEmpty) {
      return const ValidationFailure(message: 'Budget name cannot be empty');
    }

    return null;
  }

  /// Validate whether user can still modify the budget
  ValidationFailure? _canModifyBudget(Budget budget) {
    if (budget.status == BudgetStatus.completed) {
      return const ValidationFailure(
        message: 'Cannot modify a completed budget',
      );
    }

    if (budget.status == BudgetStatus.cancelled) {
      return const ValidationFailure(
        message: 'Cannot modify a cancelled budget',
      );
    }

    if (DateTime.now().isAfter(budget.endDate)) {
      return const ValidationFailure(
        message: 'Cannot modify a budget after its end date',
      );
    }

    return null;
  }

  /// Only include changed values in update payload
  Map<String, dynamic> _prepareUpdates(
    Map<String, dynamic> updates,
    Budget existingBudget,
  ) {
    final preparedUpdates = <String, dynamic>{};

    if (updates.containsKey('name') && updates['name'] != existingBudget.name) {
      preparedUpdates['name'] = updates['name'];
    }

    if (updates.containsKey('description') &&
        updates['description'] != existingBudget.description) {
      preparedUpdates['description'] = updates['description'];
    }

    if (updates.containsKey('totalAmount') &&
        updates['totalAmount'] != existingBudget.totalAmount) {
      preparedUpdates['total_amount'] = updates['totalAmount'];
    }

    // Always allow updating category metadata
    if (updates.containsKey('categories')) {
      preparedUpdates['categories'] = updates['categories'];
    }

    return preparedUpdates;
  }
}

/// Request DTO
class UpdateBudgetParams {
  const UpdateBudgetParams({required this.budgetId, required this.updates});

  final String budgetId;
  final Map<String, dynamic> updates;
}
