import 'package:equatable/equatable.dart';

enum RecommendationPriority { low, medium, high }

enum RecommendationType { budget, expense, income, savings, investment }

class Recommendation extends Equatable {
  final String title;
  final String description;
  final RecommendationPriority priority;
  final RecommendationType? type;
  final double potentialSavings;
  final List<String> actions;
  final DateTime createdAt;

  Recommendation({
    required this.title,
    required this.description,
    required this.priority,
    this.type,
    required this.potentialSavings,
    required this.actions,
    DateTime? createdAt,
  }) : createdAt = createdAt ?? DateTime.now();

  @override
  List<Object?> get props => [
    title,
    description,
    priority,
    type,
    potentialSavings,
    actions,
    createdAt,
  ];

  Recommendation copyWith({
    String? title,
    String? description,
    RecommendationPriority? priority,
    RecommendationType? type,
    double? potentialSavings,
    List<String>? actions,
    DateTime? createdAt,
  }) {
    return Recommendation(
      title: title ?? this.title,
      description: description ?? this.description,
      priority: priority ?? this.priority,
      type: type ?? this.type,
      potentialSavings: potentialSavings ?? this.potentialSavings,
      actions: actions ?? this.actions,
      createdAt: createdAt ?? this.createdAt,
    );
  }
}
