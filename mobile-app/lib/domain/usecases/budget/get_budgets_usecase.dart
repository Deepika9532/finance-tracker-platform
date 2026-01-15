import 'package:dartz/dartz.dart';
import 'package:finance_tracker_mobile/domain/repositories/budget_repository.dart';
import 'package:finance_tracker_mobile/domain/entities/budget.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';  // Fixed import path (assuming failures is in core/error)


class GetBudgetsUseCase {

  GetBudgetsUseCase(this.repository);
  final BudgetRepository repository;

  Future<Either<Failure, List<Budget>>> execute(
      GetBudgetsParams params,
      ) async {
    // Validate parameters
    final validationResult = _validateParams(params);
    if (validationResult != null) {
      return Left(validationResult);
    }

    // Get budgets with filters
    return await repository.getBudgets(
      page: params.page,
      limit: params.limit,
      startDate: params.startDate,
      endDate: params.endDate,
      status: params.status,        // Added status parameter
      activeOnly: params.activeOnly, // Added activeOnly parameter
    );
  }

  ValidationFailure? _validateParams(GetBudgetsParams params) {
    if (params.page != null && params.page! < 1) {
      return const ValidationFailure(message: 'Page must be greater than 0');
    }

    if (params.limit != null && (params.limit! < 1 || params.limit! > 50)) {
      return const ValidationFailure(message: 'Limit must be between 1 and 50');
    }

    if (params.startDate != null && params.endDate != null) {
      if (params.endDate!.isBefore(params.startDate!)) {
        return const ValidationFailure(message: 'End date cannot be before start date');
      }
    }

    return null;
  }
}

class GetBudgetsParams {

  const GetBudgetsParams({
    this.page,
    this.limit = 20,
    this.startDate,
    this.endDate,
    this.status,
    this.activeOnly,
  });
  final int? page;
  final int? limit;
  final DateTime? startDate;
  final DateTime? endDate;
  final BudgetStatus? status;
  final bool? activeOnly;
}