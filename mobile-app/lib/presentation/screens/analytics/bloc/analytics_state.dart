import 'package:equatable/equatable.dart';
import 'package:finance_tracker_mobile/presentation/screens/analytics/models/analytics_data.dart';

abstract class AnalyticsState extends Equatable {
  const AnalyticsState();

  @override
  List<Object> get props => [];
}

class AnalyticsInitial extends AnalyticsState {}

class AnalyticsLoading extends AnalyticsState {}

class AnalyticsLoaded extends AnalyticsState {

  const AnalyticsLoaded(this.data);
  final AnalyticsData data;

  @override
  List<Object> get props => [data];
}

class AnalyticsError extends AnalyticsState {

  const AnalyticsError(this.message);
  final String message;

  @override
  List<Object> get props => [message];
}
