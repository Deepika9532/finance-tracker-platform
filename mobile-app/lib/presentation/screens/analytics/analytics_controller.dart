// lib/presentation/screens/analytics/analytics_controller.dart
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:finance_tracker_mobile/presentation/screens/analytics/bloc/analytics_bloc.dart';
import 'package:finance_tracker_mobile/presentation/screens/analytics/bloc/analytics_event.dart';
import 'package:finance_tracker_mobile/presentation/screens/analytics/bloc/analytics_state.dart';
import 'package:finance_tracker_mobile/presentation/screens/analytics/models/analytics_data.dart';

class AnalyticsController {

  AnalyticsController(this.context);
  final BuildContext context;

  AnalyticsBloc get bloc => BlocProvider.of<AnalyticsBloc>(context);

  void loadAnalytics({DateTime? startDate, DateTime? endDate}) {
    bloc.add(LoadAnalytics(startDate: startDate, endDate: endDate));
  }

  void filterAnalytics({
    required DateTime startDate,
    required DateTime endDate,
    String? category,
  }) {
    bloc.add(
      FilterAnalytics(
        startDate: startDate,
        endDate: endDate,
        category: category,
      ),
    );
  }

  void exportAnalytics(String format) {
    bloc.add(ExportAnalytics(format));
  }

  AnalyticsData? getCurrentData() {
    final state = bloc.state;
    if (state is AnalyticsLoaded) {
      return state.data;
    }
    return null;
  }
}