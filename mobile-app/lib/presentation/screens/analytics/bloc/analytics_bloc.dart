// lib/presentation/screens/analytics/bloc/analytics_bloc.dart
import 'dart:async';
import 'package:bloc/bloc.dart';
import 'package:finance_tracker_mobile/data/repositories/analytics_repository.dart';
import 'package:finance_tracker_mobile/presentation/screens/analytics/bloc/analytics_event.dart';
import 'package:finance_tracker_mobile/presentation/screens/analytics/bloc/analytics_state.dart';

class AnalyticsBloc extends Bloc<AnalyticsEvent, AnalyticsState> {

  AnalyticsBloc(this._repository) : super(AnalyticsInitial()) {
    on<LoadAnalytics>(_onLoadAnalytics);
    on<FilterAnalytics>(_onFilterAnalytics);
    on<ExportAnalytics>(_onExportAnalytics);
    on<RefreshAnalytics>(_onRefreshAnalytics);
  }
  final AnalyticsRepository _repository;

  Future<void> _onLoadAnalytics(
      LoadAnalytics event,
      Emitter<AnalyticsState> emit,
      ) async {
    emit(AnalyticsLoading());
    try {
      final data = await _repository.getAnalytics(
        startDate: event.startDate,
        endDate: event.endDate,
      );
      emit(AnalyticsLoaded(data));
    } catch (e) {
      emit(AnalyticsError(e.toString()));
    }
  }

  Future<void> _onFilterAnalytics(
      FilterAnalytics event,
      Emitter<AnalyticsState> emit,
      ) async {
    final currentState = state;
    if (currentState is AnalyticsLoaded) {
      emit(AnalyticsLoading());
      try {
        final filteredData = await _repository.getAnalytics(
          startDate: event.startDate,
          endDate: event.endDate,
          category: event.category,
        );
        emit(AnalyticsLoaded(filteredData));
      } catch (e) {
        emit(AnalyticsError(e.toString()));
      }
    }
  }

  Future<void> _onRefreshAnalytics(
      RefreshAnalytics event,
      Emitter<AnalyticsState> emit,
      ) async {
    try {
      final data = await _repository.getAnalytics();
      emit(AnalyticsLoaded(data));
    } catch (e) {
      emit(AnalyticsError(e.toString()));
    }
  }

  Future<void> _onExportAnalytics(
      ExportAnalytics event,
      Emitter<AnalyticsState> emit,
      ) async {
    // TODO: Implement export logic
    // For now, just log the format
    print('Exporting analytics in ${event.format} format');
  }
}