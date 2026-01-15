import 'package:dartz/dartz.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';
import 'package:finance_tracker_mobile/domain/entities/category_group.dart';

abstract class CategoryGroupRepository {
  // Get all category groups
  Future<Either<Failure, List<CategoryGroup>>> getCategoryGroups();

  // Get category groups by type
  Future<Either<Failure, List<CategoryGroup>>> getCategoryGroupsByType({
    required bool isIncome,
  });

  // Get default category groups
  Future<Either<Failure, List<CategoryGroup>>> getDefaultCategoryGroups();

  // Get specific category group
  Future<Either<Failure, CategoryGroup>> getCategoryGroup(String id);

  // Create new category group
  Future<Either<Failure, CategoryGroup>> createCategoryGroup(
      CategoryGroup categoryGroup,
      );

  // Update existing category group
  Future<Either<Failure, CategoryGroup>> updateCategoryGroup(
      CategoryGroup categoryGroup,
      );

  // Delete category group
  Future<Either<Failure, Unit>> deleteCategoryGroup(String id);

  // Reorder category groups
  Future<Either<Failure, Unit>> reorderCategoryGroups(
      List<String> orderedIds,
      );

  // Check if category group is in use
  Future<Either<Failure, bool>> isCategoryGroupInUse(String id);

  // Import default categories
  Future<Either<Failure, Unit>> importDefaultCategories();

  // Export category groups
  Future<Either<Failure, String>> exportCategoryGroups();

  // Sync category groups with cloud
  Future<Either<Failure, Unit>> syncCategoryGroups();
}