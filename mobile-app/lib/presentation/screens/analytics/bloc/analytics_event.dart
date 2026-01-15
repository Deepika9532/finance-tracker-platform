// lib/presentation/screens/analytics/bloc/analytics_event.dart
import 'package:equatable/equatable.dart';

abstract class AnalyticsEvent extends Equatable {
  const AnalyticsEvent();

  @override
  List<Object?> get props => [];
}

class LoadAnalytics extends AnalyticsEvent {

  const LoadAnalytics({this.startDate, this.endDate});
  final DateTime? startDate;
  final DateTime? endDate;

  @override
  List<Object?> get props => [startDate, endDate];
}

class FilterAnalytics extends AnalyticsEvent {

  const FilterAnalytics({
    required this.startDate,
    required this.endDate,
    this.category,
  });
  final DateTime startDate;
  final DateTime endDate;
  final String? category;

  @override
  List<Object?> get props => [startDate, endDate, category];
}

class ExportAnalytics extends AnalyticsEvent {

  const ExportAnalytics(this.format);
  final String format;

  @override
  List<Object> get props => [format];
}

class RefreshAnalytics extends AnalyticsEvent {
  const RefreshAnalytics();
}