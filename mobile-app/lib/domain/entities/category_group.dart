// lib/domain/entities/category_group.dart
import 'package:freezed_annotation/freezed_annotation.dart';

part 'category_group.freezed.dart';
part 'category_group.g.dart';

@freezed
sealed class CategoryGroup with _$CategoryGroup {
  const CategoryGroup._();

  @JsonSerializable(explicitToJson: true)
  const factory CategoryGroup.expense({
    @JsonKey(name: '_id') required String id,
    required String name,
    required String icon,
    required String color,
    required int order,
    @JsonKey(name: 'is_default') required bool isDefault,
    @JsonKey(name: 'created_at') required DateTime createdAt,
    @JsonKey(name: 'updated_at') required DateTime updatedAt,
  }) = ExpenseCategoryGroup;

  @JsonSerializable(explicitToJson: true)
  const factory CategoryGroup.income({
    @JsonKey(name: '_id') required String id,
    required String name,
    required String icon,
    required String color,
    required int order,
    @JsonKey(name: 'is_default') required bool isDefault,
    @JsonKey(name: 'created_at') required DateTime createdAt,
    @JsonKey(name: 'updated_at') required DateTime updatedAt,
    @JsonKey(name: 'is_taxable') @Default(false) bool isTaxable,
    @JsonKey(name: 'tax_rate') double? taxRate,
  }) = IncomeCategoryGroup;

  // Factory method to create from JSON
  factory CategoryGroup.fromJson(Map<String, dynamic> json) =>
      _$CategoryGroupFromJson(json);

  // Helper getters
  bool get isExpense => this is ExpenseCategoryGroup;
  bool get isIncome => this is IncomeCategoryGroup;

  // Get type as string for compatibility
  String get type => isExpense ? 'expense' : 'income';

  // Type-specific getters with safe casting
  ExpenseCategoryGroup? get asExpense =>
      this is ExpenseCategoryGroup ? this as ExpenseCategoryGroup : null;

  IncomeCategoryGroup? get asIncome =>
      this is IncomeCategoryGroup ? this as IncomeCategoryGroup : null;

  // Common methods
  bool get isCustom => !isDefault;
  String get displayName => name;

  Map<String, dynamic> toDisplayMap() {
    return {
      'id': id,
      'name': name,
      'icon': icon,
      'color': color,
      'type': type,
      'isDefault': isDefault,
    };
  }

  // Compatibility method to convert to the simpler version if needed
  CategoryGroupSimplified toSimplified() => CategoryGroupSimplified(
    id: id,
    name: name,
    icon: icon,
    color: color,
    order: order,
    isDefault: isDefault,
    createdAt: createdAt,
    updatedAt: updatedAt,
    type: type,
  );
}

// Type-safe pattern matching method
extension CategoryGroupMatch on CategoryGroup {
  R when<R>({
    required R Function(ExpenseCategoryGroup) expense,
    required R Function(IncomeCategoryGroup) income,
  }) {
    return map(expense: expense, income: income);
  }

  R maybeWhen<R>({
    R Function(ExpenseCategoryGroup)? expense,
    R Function(IncomeCategoryGroup)? income,
    required R Function() orElse,
  }) {
    return map(
      expense: (e) => expense != null ? expense(e) : orElse(),
      income: (i) => income != null ? income(i) : orElse(),
    );
  }
}

// Extension for additional utilities
extension CategoryGroupUtils on CategoryGroup {
  String get typeName => isExpense ? 'Expense' : 'Income';
  String get formattedInfo => '$typeName: $name';
}

// Alternative simpler version for compatibility (non-Freezed)
class CategoryGroupSimplified { // 'expense' or 'income'

  const CategoryGroupSimplified({
    required this.id,
    required this.name,
    required this.icon,
    required this.color,
    required this.order,
    required this.isDefault,
    required this.createdAt,
    required this.updatedAt,
    required this.type,
  });

  // Regular fromJson method without Freezed
  factory CategoryGroupSimplified.fromJson(Map<String, dynamic> json) {
    return CategoryGroupSimplified(
      id: json['id'] as String? ?? json['_id'] as String,
      name: json['name'] as String,
      icon: json['icon'] as String,
      color: json['color'] as String,
      order: json['order'] as int,
      isDefault: json['isDefault'] as bool? ?? json['is_default'] as bool,
      createdAt: DateTime.parse(
        (json['createdAt'] ?? json['created_at']) as String,
      ),
      updatedAt: DateTime.parse(
        (json['updatedAt'] ?? json['updated_at']) as String,
      ),
      type: json['type'] as String? ?? 'expense',
    );
  }

  // Backward compatibility - create from non-type-specific JSON
  factory CategoryGroupSimplified.fromBasicJson(Map<String, dynamic> json) {
    return CategoryGroupSimplified(
      id: json['id'] as String,
      name: json['name'] as String,
      icon: json['icon'] as String,
      color: json['color'] as String,
      order: json['order'] as int,
      isDefault: json['isDefault'] as bool,
      createdAt: DateTime.parse(json['createdAt'] as String),
      updatedAt: DateTime.parse(json['updatedAt'] as String),
      type:
          json['type'] as String? ??
          'expense', // Default to expense if not specified
    );
  }
  final String id;
  final String name;
  final String icon;
  final String color;
  final int order;
  final bool isDefault;
  final DateTime createdAt;
  final DateTime updatedAt;
  final String type;

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'name': name,
      'icon': icon,
      'color': color,
      'order': order,
      'isDefault': isDefault,
      'createdAt': createdAt.toIso8601String(),
      'updatedAt': updatedAt.toIso8601String(),
      'type': type,
    };
  }

  // Conversion to detailed Freezed version
  CategoryGroup toDetailed() {
    if (type == 'expense') {
      return CategoryGroup.expense(
        id: id,
        name: name,
        icon: icon,
        color: color,
        order: order,
        isDefault: isDefault,
        createdAt: createdAt,
        updatedAt: updatedAt,
      );
    } else {
      return CategoryGroup.income(
        id: id,
        name: name,
        icon: icon,
        color: color,
        order: order,
        isDefault: isDefault,
        createdAt: createdAt,
        updatedAt: updatedAt,
        isTaxable: false, // Default value
        taxRate: null,
      );
    }
  }
}

// Extension for converting CategoryGroup to simplified version
extension CategoryGroupToSimplifiedExt on CategoryGroup {
  CategoryGroupSimplified toCategoryGroupSimplified() => toSimplified();
}

// Extension for list operations
extension CategoryGroupListExtensions on List<CategoryGroup> {
  List<CategoryGroup> get expenseGroups =>
      where((group) => group.isExpense).toList();

  List<CategoryGroup> get incomeGroups =>
      where((group) => group.isIncome).toList();

  List<CategoryGroup> get customGroups =>
      where((group) => group.isCustom).toList();

  List<CategoryGroup> get defaultGroups =>
      where((group) => group.isDefault).toList();

  // Find group by ID
  CategoryGroup? findById(String id) {
    try {
      return firstWhere((group) => group.id == id);
    } catch (_) {
      return null;
    }
  }

  // Sort by order
  List<CategoryGroup> sortedByOrder({bool ascending = true}) {
    return List.of(this)..sort(
      (a, b) =>
          ascending ? a.order.compareTo(b.order) : b.order.compareTo(a.order),
    );
  }

  // Sort by name
  List<CategoryGroup> sortedByName({bool ascending = true}) {
    return List.of(this)..sort(
      (a, b) => ascending ? a.name.compareTo(b.name) : b.name.compareTo(a.name),
    );
  }

  // Convert all to simplified versions
  List<CategoryGroupSimplified> toSimplifiedList() {
    return map((group) => group.toSimplified()).toList();
  }

  // Convert all to display maps
  List<Map<String, dynamic>> toDisplayMapList() {
    return map((group) => group.toDisplayMap()).toList();
  }
}
