import 'package:equatable/equatable.dart';

/// Budget status enum with display names
enum BudgetStatus {
  active('Active'),
  completed('Completed'),
  cancelled('Cancelled'),
  draft('Draft');

  final String displayName;
  const BudgetStatus(this.displayName);

  /// Get status from string
  static BudgetStatus fromString(String status) {
    return BudgetStatus.values.firstWhere(
      (e) => e.name == status.toLowerCase(),
      orElse: () => BudgetStatus.draft,
    );
  }
}

/// Main Budget entity
class Budget extends Equatable {

  const Budget({
    required this.id,
    required this.name,
    this.description,
    required this.totalAmount,
    required this.spentAmount,
    required this.startDate,
    required this.endDate,
    required this.categories,
    required this.status,
    this.notificationsEnabled = true,
    this.autoRollover = false,
    required this.createdAt,
    required this.updatedAt,
    this.isFavorite = false, // Add with default value
    this.isPublic = false, // Add with default value
  });

  factory Budget.fromJson(Map<String, dynamic> json) {
    return Budget(
      id: json['id'] as String,
      name: json['name'] as String,
      description: json['description'] as String?,
      totalAmount: (json['total_amount'] as num).toDouble(),
      spentAmount: (json['spent_amount'] as num?)?.toDouble() ?? 0.0,
      startDate: DateTime.parse(json['start_date'] as String),
      endDate: DateTime.parse(json['end_date'] as String),
      categories: (json['categories'] as List?)
              ?.map(
                (e) => BudgetCategoryAllocation.fromJson(
                  e as Map<String, dynamic>,
                ),
              )
              .toList() ??
          [],
      status: BudgetStatus.fromString(json['status'] as String),
      notificationsEnabled: json['notifications_enabled'] as bool? ?? true,
      autoRollover: json['auto_rollover'] as bool? ?? false,
      createdAt: DateTime.parse(json['created_at'] as String),
      updatedAt: DateTime.parse(json['updated_at'] as String),
      isFavorite: json['is_favorite'] as bool? ?? false, // Add this
      isPublic: json['is_public'] as bool? ?? false, // Add this
    );
  }
  final String id;
  final String name;
  final String? description;
  final double totalAmount;
  final double spentAmount;
  final DateTime startDate;
  final DateTime endDate;
  final List<BudgetCategoryAllocation> categories;
  final BudgetStatus status;
  final bool notificationsEnabled;
  final bool autoRollover;
  final DateTime createdAt;
  final DateTime updatedAt;

  // Add the missing properties needed by BudgetRepositoryImpl
  final bool? isFavorite;
  final bool? isPublic;

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'name': name,
      'description': description,
      'total_amount': totalAmount,
      'spent_amount': spentAmount,
      'start_date': startDate.toIso8601String(),
      'end_date': endDate.toIso8601String(),
      'categories': categories.map((e) => e.toJson()).toList(),
      'status': status.name,
      'notifications_enabled': notificationsEnabled,
      'auto_rollover': autoRollover,
      'created_at': createdAt.toIso8601String(),
      'updated_at': updatedAt.toIso8601String(),
      'is_favorite': isFavorite, // Add this
      'is_public': isPublic, // Add this
    };
  }

  Budget copyWith({
    String? id,
    String? name,
    String? description,
    double? totalAmount,
    double? spentAmount,
    DateTime? startDate,
    DateTime? endDate,
    List<BudgetCategoryAllocation>? categories,
    BudgetStatus? status,
    bool? notificationsEnabled,
    bool? autoRollover,
    DateTime? createdAt,
    DateTime? updatedAt,
    bool? isFavorite, // Add this
    bool? isPublic, // Add this
  }) {
    return Budget(
      id: id ?? this.id,
      name: name ?? this.name,
      description: description ?? this.description,
      totalAmount: totalAmount ?? this.totalAmount,
      spentAmount: spentAmount ?? this.spentAmount,
      startDate: startDate ?? this.startDate,
      endDate: endDate ?? this.endDate,
      categories: categories ?? this.categories,
      status: status ?? this.status,
      notificationsEnabled: notificationsEnabled ?? this.notificationsEnabled,
      autoRollover: autoRollover ?? this.autoRollover,
      createdAt: createdAt ?? this.createdAt,
      updatedAt: updatedAt ?? this.updatedAt,
      isFavorite: isFavorite ?? this.isFavorite, // Add this
      isPublic: isPublic ?? this.isPublic, // Add this
    );
  }

  /// Calculate remaining amount
  double get remainingAmount {
    return totalAmount - spentAmount;
  }

  /// Calculate utilization rate (percentage spent)
  double get utilizationRate {
    return totalAmount > 0 ? (spentAmount / totalAmount) * 100 : 0;
  }

  /// Check if budget is currently active
  bool get isActive {
    final now = DateTime.now();
    return status == BudgetStatus.active &&
        now.isAfter(startDate) &&
        now.isBefore(endDate);
  }

  /// Check if budget has exceeded the allocated amount
  bool get isOverBudget {
    return spentAmount > totalAmount;
  }

  /// Check if budget is about to end (within 7 days)
  bool get isEndingSoon {
    final now = DateTime.now();
    final daysUntilEnd = endDate.difference(now).inDays;
    return isActive && daysUntilEnd <= 7 && daysUntilEnd >= 0;
  }

  /// Get total allocated amount across all categories
  double get totalAllocatedAmount {
    return categories.fold(
      0.0,
      (sum, category) => sum + category.allocatedAmount,
    );
  }

  /// Check if all categories are allocated correctly
  bool get isFullyAllocated {
    return (totalAllocatedAmount - totalAmount).abs() < 0.01;
  }

  /// Get days remaining in budget period
  int get daysRemaining {
    final now = DateTime.now();
    if (!isActive) return 0;
    final difference = endDate.difference(now);
    return difference.inDays > 0 ? difference.inDays : 0;
  }

  @override
  List<Object?> get props => [
        id,
        name,
        description,
        totalAmount,
        spentAmount,
        startDate,
        endDate,
        categories,
        status,
        notificationsEnabled,
        autoRollover,
        createdAt,
        updatedAt,
        isFavorite, // Add this
        isPublic, // Add this
      ];

  @override
  String toString() {
    return 'Budget(id: $id, name: $name, total: \$$totalAmount, spent: \$$spentAmount, status: ${status.displayName})';
  }
}

/// Budget category allocation with spent tracking
class BudgetCategoryAllocation extends Equatable {

  const BudgetCategoryAllocation({
    required this.categoryId,
    required this.categoryName,
    required this.allocatedAmount,
    required this.spentAmount,
    required this.remainingAmount,
  });

  factory BudgetCategoryAllocation.fromJson(Map<String, dynamic> json) {
    return BudgetCategoryAllocation(
      categoryId: json['category_id'] as String,
      categoryName: json['category_name'] as String,
      allocatedAmount: (json['allocated_amount'] as num).toDouble(),
      spentAmount: (json['spent_amount'] as num).toDouble(),
      remainingAmount: (json['remaining_amount'] as num).toDouble(),
    );
  }
  final String categoryId;
  final String categoryName;
  final double allocatedAmount;
  final double spentAmount;
  final double remainingAmount;

  Map<String, dynamic> toJson() {
    return {
      'category_id': categoryId,
      'category_name': categoryName,
      'allocated_amount': allocatedAmount,
      'spent_amount': spentAmount,
      'remaining_amount': remainingAmount,
    };
  }

  BudgetCategoryAllocation copyWith({
    String? categoryId,
    String? categoryName,
    double? allocatedAmount,
    double? spentAmount,
    double? remainingAmount,
  }) {
    return BudgetCategoryAllocation(
      categoryId: categoryId ?? this.categoryId,
      categoryName: categoryName ?? this.categoryName,
      allocatedAmount: allocatedAmount ?? this.allocatedAmount,
      spentAmount: spentAmount ?? this.spentAmount,
      remainingAmount: remainingAmount ?? this.remainingAmount,
    );
  }

  /// Calculate utilization rate for this category
  double get utilizationRate {
    return allocatedAmount > 0 ? (spentAmount / allocatedAmount) * 100 : 0;
  }

  /// Check if category is over budget
  bool get isOverBudget {
    return spentAmount > allocatedAmount;
  }

  @override
  List<Object?> get props => [
        categoryId,
        categoryName,
        allocatedAmount,
        spentAmount,
        remainingAmount,
      ];
}

/// Budget summary for dashboard views
class BudgetSummary extends Equatable {

  const BudgetSummary({
    required this.budgetId,
    required this.budgetName,
    required this.totalAmount,
    required this.spentAmount,
    required this.remainingAmount,
    required this.utilizationRate,
    required this.categorySummaries,
    required this.periodStart,
    required this.periodEnd,
  });

  factory BudgetSummary.fromJson(Map<String, dynamic> json) {
    return BudgetSummary(
      budgetId: json['budget_id'] as String,
      budgetName: json['budget_name'] as String,
      totalAmount: (json['total_amount'] as num).toDouble(),
      spentAmount: (json['spent_amount'] as num).toDouble(),
      remainingAmount: (json['remaining_amount'] as num).toDouble(),
      utilizationRate: (json['utilization_rate'] as num).toDouble(),
      categorySummaries: (json['category_summaries'] as List)
          .map((e) => BudgetCategorySummary.fromJson(e as Map<String, dynamic>))
          .toList(),
      periodStart: DateTime.parse(json['period_start'] as String),
      periodEnd: DateTime.parse(json['period_end'] as String),
    );
  }
  final String budgetId;
  final String budgetName;
  final double totalAmount;
  final double spentAmount;
  final double remainingAmount;
  final double utilizationRate;
  final List<BudgetCategorySummary> categorySummaries;
  final DateTime periodStart;
  final DateTime periodEnd;

  @override
  List<Object?> get props => [
        budgetId,
        budgetName,
        totalAmount,
        spentAmount,
        remainingAmount,
        utilizationRate,
        categorySummaries,
        periodStart,
        periodEnd,
      ];
}

/// Budget category summary
class BudgetCategorySummary extends Equatable {

  const BudgetCategorySummary({
    required this.categoryId,
    required this.categoryName,
    required this.allocatedAmount,
    required this.spentAmount,
    required this.utilizationRate,
    required this.recentTransactions,
  });

  factory BudgetCategorySummary.fromJson(Map<String, dynamic> json) {
    return BudgetCategorySummary(
      categoryId: json['category_id'] as String,
      categoryName: json['category_name'] as String,
      allocatedAmount: (json['allocated_amount'] as num).toDouble(),
      spentAmount: (json['spent_amount'] as num).toDouble(),
      utilizationRate: (json['utilization_rate'] as num).toDouble(),
      recentTransactions: (json['recent_transactions'] as List?)
              ?.map(
                (e) => RecentTransaction.fromJson(e as Map<String, dynamic>),
              )
              .toList() ??
          [],
    );
  }
  final String categoryId;
  final String categoryName;
  final double allocatedAmount;
  final double spentAmount;
  final double utilizationRate;
  final List<RecentTransaction> recentTransactions;

  @override
  List<Object?> get props => [
        categoryId,
        categoryName,
        allocatedAmount,
        spentAmount,
        utilizationRate,
        recentTransactions,
      ];
}

/// Recent transaction for category summary
class RecentTransaction extends Equatable {

  const RecentTransaction({
    required this.id,
    required this.title,
    required this.amount,
    required this.date,
  });

  factory RecentTransaction.fromJson(Map<String, dynamic> json) {
    return RecentTransaction(
      id: json['id'] as String,
      title: json['title'] as String,
      amount: (json['amount'] as num).toDouble(),
      date: DateTime.parse(json['date'] as String),
    );
  }
  final String id;
  final String title;
  final double amount;
  final DateTime date;

  @override
  List<Object?> get props => [id, title, amount, date];
}

/// Simple budget category for allocation during creation
class BudgetCategorySimple {

  const BudgetCategorySimple({
    required this.id,
    required this.name,
    required this.allocatedAmount,
  });
  final String id;
  final String name;
  final double allocatedAmount;

  BudgetCategoryAllocation toAllocation() {
    return BudgetCategoryAllocation(
      categoryId: id,
      categoryName: name,
      allocatedAmount: allocatedAmount,
      spentAmount: 0.0,
      remainingAmount: allocatedAmount,
    );
  }
}
