import 'package:dartz/dartz.dart';
import 'package:finance_tracker_mobile/domain/repositories/analytics_repository.dart';
import 'package:finance_tracker_mobile/domain/entities/analytics.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';

class GetCategoryBreakdownUseCase {

  GetCategoryBreakdownUseCase(this.repository);
  final AnalyticsRepository repository;

  Future<Either<Failure, Map<String, dynamic>>> execute(
      GetCategoryBreakdownParams params,
      ) async {
    // Validate parameters
    final validationResult = _validateParams(params);
    if (validationResult != null) {
      return Left(validationResult);
    }

    // Get spending by category
    final spendingResult = await repository.getSpendingByCategory(
      startDate: params.startDate,
      endDate: params.endDate,
    );

    return spendingResult.fold((failure) => Left(failure), (
        spendingByCategory,
        ) {
      // Get top categories
      final topCategories = _getTopCategories(
        spendingByCategory,
        params.topCategoriesLimit,
      );

      // Generate category insights
      final insights = _generateCategoryInsights(spendingByCategory);

      // Prepare response
      final breakdownData = {
        'period': {
          'start': spendingByCategory.startDate.toIso8601String(),
          'end': spendingByCategory.endDate.toIso8601String(),
        },
        'total_spending': spendingByCategory.totalSpending,
        'category_count': spendingByCategory.categories.length,
        'top_categories': topCategories,
        'all_categories': spendingByCategory.categories,
        'insights': insights,
        'distribution': _calculateDistribution(spendingByCategory.categories),
      };

      return Right(breakdownData);
    });
  }

  Failure? _validateParams(GetCategoryBreakdownParams params) {
    if (params.startDate != null && params.endDate != null) {
      if (params.endDate!.isBefore(params.startDate!)) {
        return const ValidationFailure(message: 'End date cannot be before start date');
      }
    }

    if (params.topCategoriesLimit != null &&
        (params.topCategoriesLimit! < 1 || params.topCategoriesLimit! > 20)) {
      return const ValidationFailure(message: 'Top categories limit must be between 1 and 20');
    }

    return null;
  }

  List<CategorySpending> _getTopCategories(
      SpendingByCategory spendingByCategory,
      int? limit,
      ) {
    final sortedCategories = spendingByCategory.categories.toList()
      ..sort((a, b) => b.amount.compareTo(a.amount));

    return limit != null
        ? sortedCategories.take(limit).toList()
        : sortedCategories;
  }

  List<CategoryInsight> _generateCategoryInsights(
      SpendingByCategory spendingByCategory,
      ) {
    final insights = <CategoryInsight>[];
    final categories = spendingByCategory.categories;

    if (categories.isEmpty) {
      return insights;
    }

    // Find category with highest percentage
    final maxCategory = categories.reduce(
          (a, b) => a.percentage > b.percentage ? a : b,
    );

    if (maxCategory.percentage > 50) {
      insights.add(
        CategoryInsight(
          type: CategoryInsightType.dominantCategory,
          categoryName: maxCategory.categoryName,
          percentage: maxCategory.percentage,
          message:
          '${maxCategory.categoryName} accounts for more than '
              '50% of your total spending',
          suggestion:
          'Consider diversifying your spending across more categories',
        ),
      );
    }

    // Check for categories with very low spending
    final lowSpendingCategories = categories
        .where((c) => c.percentage < 5 && c.amount > 0)
        .toList();

    if (lowSpendingCategories.isNotEmpty) {
      insights.add(
        CategoryInsight(
          type: CategoryInsightType.lowSpendingCategories,
          categoryName: lowSpendingCategories
              .map((c) => c.categoryName)
              .join(', '),
          percentage: lowSpendingCategories.fold(
            0.0,
                (sum, c) => sum + c.percentage,
          ),
          message:
          '${lowSpendingCategories.length} category(s) account for '
              'less than 5% of your spending each',
          suggestion:
          'Review if these categories are necessary or can be optimized',
        ),
      );
    }

    return insights;
  }

  Map<String, double> _calculateDistribution(
      List<CategorySpending> categories,
      ) {
    final distribution = <String, double>{};

    for (final category in categories) {
      distribution[category.categoryName] = category.percentage;
    }

    return distribution;
  }
}

class GetCategoryBreakdownParams {

  const GetCategoryBreakdownParams({
    this.startDate,
    this.endDate,
    this.topCategoriesLimit = 5,
    this.includeSubcategories = false,
  });
  final DateTime? startDate;
  final DateTime? endDate;
  final int? topCategoriesLimit;
  final bool includeSubcategories;
}

class CategoryInsight {

  const CategoryInsight({
    required this.type,
    required this.categoryName,
    required this.percentage,
    required this.message,
    required this.suggestion,
  });
  final CategoryInsightType type;
  final String categoryName;
  final double percentage;
  final String message;
  final String suggestion;
}

enum CategoryInsightType {
  dominantCategory,
  lowSpendingCategories,
  unusualSpending,
  seasonalPattern,
}