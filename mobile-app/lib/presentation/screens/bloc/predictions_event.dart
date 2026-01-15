import 'package:equatable/equatable.dart';

abstract class PredictionsEvent extends Equatable {
  const PredictionsEvent();

  @override
  List<Object> get props => [];
}

class LoadPredictionsEvent extends PredictionsEvent {
  final String userId;

  const LoadPredictionsEvent({required this.userId});

  @override
  List<Object> get props => [userId];
}

class RefreshPredictionsEvent extends PredictionsEvent {
  const RefreshPredictionsEvent();

  @override
  List<Object> get props => [];
}

class UpdatePredictionSettingsEvent extends PredictionsEvent {
  final Map<String, dynamic> settings;

  const UpdatePredictionSettingsEvent({required this.settings});

  @override
  List<Object> get props => [settings];
}

class GenerateMonthlyForecastEvent extends PredictionsEvent {
  final int months;

  const GenerateMonthlyForecastEvent({this.months = 3});

  @override
  List<Object> get props => [months];
}
