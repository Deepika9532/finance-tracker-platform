import 'package:dartz/dartz.dart';

import 'package:finance_tracker_mobile/core/error/failures.dart';
import 'package:finance_tracker_mobile/domain/entities/category.dart';
import 'package:finance_tracker_mobile/domain/entities/transaction.dart';

abstract class CategoryRepository {
  // CRUD Operations
  Future<Either<Failure, List<Category>>> getCategories({
    int? page,
    int? limit,
  });

  Future<Either<Failure, Category>> getCategory(String id);
  Future<Either<Failure, Category>> createCategory(
    Map<String, dynamic> categoryData,
  );
  Future<Either<Failure, Category>> updateCategory({
    required String id,
    required Map<String, dynamic> updates,
  });
  Future<Either<Failure, void>> deleteCategory(String id);

  // Default Categories
  Future<Either<Failure, List<Category>>> getDefaultCategories();

  // Category Transactions
  Future<Either<Failure, List<Transaction>>> getCategoryTransactions({
    required String categoryId,
    DateTime? startDate,
    DateTime? endDate,
  });

  // Category Analysis
  Future<Either<Failure, List<Category>>> getTopSpendingCategories({
    DateTime? startDate,
    DateTime? endDate,
    int limit = 5,
  });

  Future<Either<Failure, Map<String, double>>> getCategorySpendingSummary({
    DateTime? startDate,
    DateTime? endDate,
  });

  // Category Groups
  Future<Either<Failure, List<Map<String, dynamic>>>> getCategoryGroups();
  Future<Either<Failure, List<Category>>> getCategoriesByGroup(String groupId);

  // Budget Integration
  Future<Either<Failure, List<Category>>> getCategoriesWithBudgets();
  Future<Either<Failure, void>> updateCategoryBudget({
    required String categoryId,
    required double monthlyBudget,
  });

  // Category Recommendations
  Future<Either<Failure, List<Category>>> getRecommendedCategories();

  // Bulk Operations
  Future<Either<Failure, void>> createMultipleCategories(
    List<Map<String, dynamic>> categories,
  );
  Future<Either<Failure, void>> updateCategoryOrder(List<String> categoryIds);

  // Icon and Color Management
  Future<Either<Failure, List<String>>> getAvailableIcons();
  Future<Either<Failure, List<String>>> getAvailableColors();

  // Custom Categories
  Future<Either<Failure, Category>> createCustomCategory({
    required String name,
    required String type,
    String? icon,
    String? color,
  });
}
