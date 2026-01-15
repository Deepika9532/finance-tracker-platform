import 'package:dartz/dartz.dart';
import 'package:finance_tracker_mobile/domain/entities/analytics.dart';
import 'package:finance_tracker_mobile/domain/entities/analytics_period.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';

abstract class AnalyticsRepository {
  // Spending Analysis
  Future<Either<Failure, SpendingByCategory>> getSpendingByCategory({
    DateTime? startDate,
    DateTime? endDate,
  });

  // Period Summaries
  Future<Either<Failure, MonthlySummary>> getMonthlySummary({
    int? year,
    int? month,
  });

  Future<Either<Failure, YearlySummary>> getYearlySummary({int? year});

  // Trend Analysis
  Future<Either<Failure, SpendingTrend>> getSpendingTrends({
    required String period,
    DateTime? startDate,
    DateTime? endDate,
  });

  // Comparative Analysis
  Future<Either<Failure, BudgetVsActual>> getBudgetVsActual(String budgetId);
  Future<Either<Failure, IncomeVsExpense>> getIncomeVsExpense({
    DateTime? startDate,
    DateTime? endDate,
  });

  // Dashboard Metrics
  Future<Either<Failure, Map<String, dynamic>>> getDashboardMetrics({
    DateTime? startDate,
    DateTime? endDate,
  });

  // Custom Analysis
  Future<Either<Failure, Map<String, dynamic>>> getCustomAnalysis({
    required AnalyticsPeriod period,
    required List<String> metrics,
    DateTime? startDate,
    DateTime? endDate,
  });

  // Comparison Analysis
  Future<Either<Failure, Map<String, dynamic>>> comparePeriods({
    required DateRange firstPeriod,
    required DateRange secondPeriod,
  });

  // Category Analysis
  Future<Either<Failure, List<CategorySpending>>> getTopSpendingCategories({
    int limit = 5,
    DateTime? startDate,
    DateTime? endDate,
  });

  // Income Analysis
  Future<Either<Failure, Map<String, dynamic>>> getIncomeAnalysis({
    DateTime? startDate,
    DateTime? endDate,
  });

  // Savings Analysis
  Future<Either<Failure, Map<String, dynamic>>> getSavingsAnalysis({
    DateTime? startDate,
    DateTime? endDate,
  });

  // Export Analytics
  Future<Either<Failure, Map<String, dynamic>>> exportAnalytics({
    required AnalyticsPeriod period,
    DateTime? startDate,
    DateTime? endDate,
  });

  // Historical Data
  Future<Either<Failure, List<MonthlySummary>>> getHistoricalMonthlySummaries({
    int? limit,
    DateTime? startDate,
    DateTime? endDate,
  });
}
