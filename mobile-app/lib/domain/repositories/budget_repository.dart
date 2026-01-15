import 'package:dartz/dartz.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';
import 'package:finance_tracker_mobile/domain/entities/budget.dart'
    hide BudgetSummary;
import 'package:finance_tracker_mobile/domain/entities/budget_summary.dart';

abstract class BudgetRepository {
  // CRUD Operations
  Future<Either<Failure, List<Budget>>> getBudgets({
    int? page,
    int? limit,
    DateTime? startDate,
    DateTime? endDate,
    BudgetStatus? status,
    bool? isArchived,
    bool? isFavorite,
    bool? isPublic,
    bool? activeOnly,
  });

  Future<Either<Failure, Budget>> getBudget(String id);
  Future<Either<Failure, Budget>> createBudget(Map<String, dynamic> budgetData);
  Future<Either<Failure, Budget>> updateBudget({
    required String id,
    required Map<String, dynamic> updates,
  });
  Future<Either<Failure, void>> deleteBudget(String id);

  // Budget Analysis
  Future<Either<Failure, BudgetSummary>> getBudgetSummary(String budgetId);
  Future<Either<Failure, List<Map<String, dynamic>>>> getBudgetCategories(
    String budgetId,
  );

  // Budget Status
  Future<Either<Failure, List<Budget>>> getActiveBudgets();
  Future<Either<Failure, List<Budget>>> getOverdueBudgets();
  Future<Either<Failure, List<Budget>>> getCompletedBudgets();

  // Budget Recommendations
  Future<Either<Failure, List<Budget>>> getSuggestedBudgets();
  Future<Either<Failure, Budget>> duplicateBudget(String budgetId);

  // Budget Calculations
  Future<Either<Failure, double>> getTotalBudgetedAmount({
    DateTime? startDate,
    DateTime? endDate,
  });

  Future<Either<Failure, double>> getTotalSpentAmount({
    DateTime? startDate,
    DateTime? endDate,
  });

  // Budget Categories
  Future<Either<Failure, void>> updateBudgetCategory({
    required String budgetId,
    required String categoryId,
    required double newAmount,
  });

  // Budget Periods
  Future<Either<Failure, Budget>> createBudgetForNextPeriod(String budgetId);

  // Notifications
  Future<Either<Failure, void>> enableBudgetNotifications(String budgetId);
  Future<Either<Failure, void>> disableBudgetNotifications(String budgetId);

  // Cache Management
  Future<Either<Failure, void>> clearCache();
}
