import 'package:equatable/equatable.dart';

class CategoryGroup extends Equatable {

  const CategoryGroup({
    required this.id,
    required this.name,
    required this.description,
    required this.icon,
    required this.categoryIds,
    required this.createdAt,
    required this.updatedAt,
  });

  factory CategoryGroup.fromJson(Map<String, dynamic> json) {
    return CategoryGroup(
      id: json['id'] as String,
      name: json['name'] as String,
      description: json['description'] as String,
      icon: json['icon'] as String,
      categoryIds: List<String>.from(json['category_ids'] as List),
      createdAt: DateTime.parse(json['created_at'] as String),
      updatedAt: DateTime.parse(json['updated_at'] as String),
    );
  }
  final String id;
  final String name;
  final String description;
  final String icon;
  final List<String> categoryIds;
  final DateTime createdAt;
  final DateTime updatedAt;

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'name': name,
      'description': description,
      'icon': icon,
      'category_ids': categoryIds,
      'created_at': createdAt.toIso8601String(),
      'updated_at': updatedAt.toIso8601String(),
    };
  }

  @override
  List<Object?> get props => [
        id,
        name,
        description,
        icon,
        categoryIds,
        createdAt,
        updatedAt,
      ];
}
