import 'package:equatable/equatable.dart';

class Category extends Equatable {

  const Category({
    required this.id,
    required this.name,
    required this.description,
    required this.icon,
    required this.type,
    required this.color,
    this.monthlyBudget,
    this.isDefault = false,
    required this.createdAt,
    required this.updatedAt,
  });

  factory Category.fromJson(Map<String, dynamic> json) {
    return Category(
      id: json['id'] as String,
      name: json['name'] as String,
      description: json['description'] as String,
      icon: json['icon'] as String,
      type: CategoryType.values.firstWhere(
        (e) => e.name == json['type'],
        orElse: () => CategoryType.expense,
      ),
      color: json['color'] as String,
      monthlyBudget: json['monthly_budget'] != null
          ? (json['monthly_budget'] as num).toDouble()
          : null,
      isDefault: json['is_default'] as bool? ?? false,
      createdAt: DateTime.parse(json['created_at'] as String),
      updatedAt: DateTime.parse(json['updated_at'] as String),
    );
  }
  final String id;
  final String name;
  final String description;
  final String icon;
  final CategoryType type;
  final String color;
  final double? monthlyBudget;
  final bool isDefault;
  final DateTime createdAt;
  final DateTime updatedAt;

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'name': name,
      'description': description,
      'icon': icon,
      'type': type.name,
      'color': color,
      'monthly_budget': monthlyBudget,
      'is_default': isDefault,
      'created_at': createdAt.toIso8601String(),
      'updated_at': updatedAt.toIso8601String(),
    };
  }

  Category copyWith({
    String? id,
    String? name,
    String? description,
    String? icon,
    CategoryType? type,
    String? color,
    double? monthlyBudget,
    bool? isDefault,
    DateTime? createdAt,
    DateTime? updatedAt,
  }) {
    return Category(
      id: id ?? this.id,
      name: name ?? this.name,
      description: description ?? this.description,
      icon: icon ?? this.icon,
      type: type ?? this.type,
      color: color ?? this.color,
      monthlyBudget: monthlyBudget ?? this.monthlyBudget,
      isDefault: isDefault ?? this.isDefault,
      createdAt: createdAt ?? this.createdAt,
      updatedAt: updatedAt ?? this.updatedAt,
    );
  }

  bool get hasBudget => monthlyBudget != null && monthlyBudget! > 0;

  @override
  List<Object?> get props => [
    id,
    name,
    description,
    icon,
    type,
    color,
    monthlyBudget,
    isDefault,
    createdAt,
    updatedAt,
  ];
}

enum CategoryType {
  income('Income'),
  expense('Expense'),
  transfer('Transfer');

  final String displayName;
  const CategoryType(this.displayName);
}

class CategorySummary extends Equatable {

  const CategorySummary({
    required this.categoryId,
    required this.categoryName,
    required this.totalAmount,
    required this.transactionCount,
    required this.averageAmount,
    this.lastTransactionDate,
    required this.percentageOfTotal,
  });

  factory CategorySummary.fromJson(Map<String, dynamic> json) {
    return CategorySummary(
      categoryId: json['category_id'] as String,
      categoryName: json['category_name'] as String,
      totalAmount: (json['total_amount'] as num).toDouble(),
      transactionCount: json['transaction_count'] as int,
      averageAmount: (json['average_amount'] as num).toDouble(),
      lastTransactionDate: json['last_transaction_date'] != null
          ? DateTime.parse(json['last_transaction_date'] as String)
          : null,
      percentageOfTotal: (json['percentage_of_total'] as num).toDouble(),
    );
  }
  final String categoryId;
  final String categoryName;
  final double totalAmount;
  final int transactionCount;
  final double averageAmount;
  final DateTime? lastTransactionDate;
  final double percentageOfTotal;

  @override
  List<Object?> get props => [
    categoryId,
    categoryName,
    totalAmount,
    transactionCount,
    averageAmount,
    lastTransactionDate,
    percentageOfTotal,
  ];
}
