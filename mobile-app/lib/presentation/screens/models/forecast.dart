import 'package:equatable/equatable.dart';

enum TrendDirection { up, down }

enum ForecastType { expense, income, saving, investment }

class Forecast extends Equatable {
  final String title;
  final String description;
  final String subtitle;
  final double value;
  final ForecastType type;
  final String dateRange;
  final Trend? trend;

  const Forecast({
    required this.title,
    required this.description,
    required this.subtitle,
    required this.value,
    required this.type,
    required this.dateRange,
    this.trend,
  });

  @override
  List<Object?> get props => [
    title,
    description,
    subtitle,
    value,
    type,
    dateRange,
    trend,
  ];

  Forecast copyWith({
    String? title,
    String? description,
    String? subtitle,
    double? value,
    ForecastType? type,
    String? dateRange,
    Trend? trend,
  }) {
    return Forecast(
      title: title ?? this.title,
      description: description ?? this.description,
      subtitle: subtitle ?? this.subtitle,
      value: value ?? this.value,
      type: type ?? this.type,
      dateRange: dateRange ?? this.dateRange,
      trend: trend ?? this.trend,
    );
  }
}

class Trend extends Equatable {
  final TrendDirection direction;
  final double value;
  final String description;

  const Trend({
    required this.direction,
    required this.value,
    required this.description,
  });

  @override
  List<Object?> get props => [direction, value, description];

  Trend copyWith({
    TrendDirection? direction,
    double? value,
    String? description,
  }) {
    return Trend(
      direction: direction ?? this.direction,
      value: value ?? this.value,
      description: description ?? this.description,
    );
  }
}
