import 'package:dartz/dartz.dart';
import 'package:finance_tracker_mobile/domain/repositories/analytics_repository.dart';
import 'package:finance_tracker_mobile/domain/entities/analytics.dart';
import 'package:finance_tracker_mobile/domain/entities/analytics_period.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';

class GetAnalyticsUseCase {

  GetAnalyticsUseCase(this.repository);
  final AnalyticsRepository repository;

  Future<Either<Failure, Map<String, dynamic>>> execute(
      GetAnalyticsParams params,
      ) async {
    // Validate parameters
    final validationResult = _validateParams(params);
    if (validationResult != null) {
      return Left(validationResult);
    }

    // Determine date range
    final dateRange = _calculateDateRange(params);

    // Get analytics data
    final results = await Future.wait([
      repository.getSpendingByCategory(
        startDate: dateRange.startDate,
        endDate: dateRange.endDate,
      ),
      repository.getIncomeVsExpense(
        startDate: dateRange.startDate,
        endDate: dateRange.endDate,
      ),
      repository.getSpendingTrends(
        period: params.trendPeriod,
        startDate: dateRange.startDate,
        endDate: dateRange.endDate,
      ),
    ]);

    // Check for any failures
    for (var result in results) {
      if (result.isLeft()) {
        return result as Either<Failure, Map<String, dynamic>>;
      }
    }

    // Combine results
    final spendingByCategory =
    (results[0] as Right).value as SpendingByCategory;
    final incomeVsExpense = (results[1] as Right).value as IncomeVsExpense;
    final spendingTrend = (results[2] as Right).value as SpendingTrend;

    // Generate insights
    final insights = _generateInsights(
      spendingByCategory,
      incomeVsExpense,
      spendingTrend,
    );

    // Prepare response
    final analyticsData = {
      'period': params.period.displayName,
      'date_range': {
        'start': dateRange.startDate.toIso8601String(),
        'end': dateRange.endDate.toIso8601String(),
      },
      'spending_by_category': spendingByCategory,
      'income_vs_expense': incomeVsExpense,
      'spending_trend': spendingTrend,
      'insights': insights,
      'summary': _generateSummary(incomeVsExpense),
    };

    return Right(analyticsData);
  }

  Failure? _validateParams(GetAnalyticsParams params) {
    if (params.startDate != null && params.endDate != null) {
      if (params.endDate!.isBefore(params.startDate!)) {
        return const ValidationFailure(message: 'End date cannot be before start date');
      }

      const maxRange = Duration(days: 365 * 3); // 3 years max
      if (params.endDate!.difference(params.startDate!) > maxRange) {
        return const ValidationFailure(message: 'Date range cannot exceed 3 years');
      }
    }

    return null;
  }

  DateRange _calculateDateRange(GetAnalyticsParams params) {
    if (params.startDate != null && params.endDate != null) {
      return DateRange(
        startDate: params.startDate!,
        endDate: params.endDate!,
        period: AnalyticsPeriod.custom,
      );
    }

    return DateRange.fromPeriod(params.period);
  }

  List<AnalyticsInsight> _generateInsights(
      SpendingByCategory spendingByCategory,
      IncomeVsExpense incomeVsExpense,
      SpendingTrend spendingTrend,
      ) {
    final insights = <AnalyticsInsight>[];

    // Check for overspending categories
    final topCategories = spendingByCategory.topCategories.take(3).toList();
    if (topCategories.isNotEmpty) {
      final topCategory = topCategories.first;
      insights.add(
        AnalyticsInsight(
          type: InsightType.topSpending,
          title: 'Top Spending Category',
          message:
          '${topCategory.categoryName} accounts for '
              '${topCategory.percentage.toStringAsFixed(1)}% of your spending',
          severity: InsightSeverity.info,
        ),
      );
    }

    // Check savings rate
    if (incomeVsExpense.savingsRate < 0) {
      insights.add(
        const AnalyticsInsight(
          type: InsightType.negativeSavings,
          title: 'Negative Savings',
          message: 'You spent more than you earned this period',
          severity: InsightSeverity.high,
        ),
      );
    } else if (incomeVsExpense.savingsRate < 10) {
      insights.add(
        const AnalyticsInsight(
          type: InsightType.lowSavings,
          title: 'Low Savings Rate',
          message:
          'Consider increasing your savings rate for better financial health',
          severity: InsightSeverity.medium,
        ),
      );
    }

    // Check spending trend
    if (spendingTrend.direction == TrendDirection.increasing &&
        spendingTrend.trendPercentage > 20) {
      insights.add(
        AnalyticsInsight(
          type: InsightType.spendingIncrease,
          title: 'Spending Increase',
          message:
          'Your spending increased by '
              '${spendingTrend.trendPercentage.toStringAsFixed(1)}% compared to last period',
          severity: InsightSeverity.medium,
        ),
      );
    }

    return insights;
  }

  Map<String, dynamic> _generateSummary(IncomeVsExpense incomeVsExpense) {
    return {
      'total_income': incomeVsExpense.totalIncome,
      'total_expenses': incomeVsExpense.totalExpenses,
      'net_savings': incomeVsExpense.balance,
      'savings_rate': incomeVsExpense.savingsRate,
      'is_positive': incomeVsExpense.balance > 0,
    };
  }
}

class GetAnalyticsParams {

  const GetAnalyticsParams({
    this.period = AnalyticsPeriod.monthly,
    this.startDate,
    this.endDate,
    this.trendPeriod = 'monthly',
    this.metrics,
  });
  final AnalyticsPeriod period;
  final DateTime? startDate;
  final DateTime? endDate;
  final String trendPeriod;
  final List<String>? metrics;
}

class AnalyticsInsight {

  const AnalyticsInsight({
    required this.type,
    required this.title,
    required this.message,
    required this.severity,
  });
  final InsightType type;
  final String title;
  final String message;
  final InsightSeverity severity;
}

enum InsightType { topSpending, negativeSavings, lowSavings, spendingIncrease }

enum InsightSeverity { info, low, medium, high, critical }