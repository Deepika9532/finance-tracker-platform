import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:finance_tracker_mobile/presentation/screens/bloc/predictions_bloc.dart';
import 'package:finance_tracker_mobile/presentation/screens/models/predictions_data.dart';

class PredictionsController {
  PredictionsController(this.context);
  final BuildContext context;

  PredictionsBloc get bloc => BlocProvider.of<PredictionsBloc>(context);

  void loadPredictions() {
    bloc.add(
      const LoadPredictionsEvent(userId: 'current_user'),
    ); // Using a placeholder user ID
  }

  void refreshPredictions() {
    bloc.add(const RefreshPredictionsEvent());
  }

  void exportPredictions() async {
    try {
      // Export logic here
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text('Report exported successfully'),
          duration: Duration(seconds: 2),
        ),
      );
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text('Export failed: ${e.toString()}'),
          backgroundColor: Colors.red,
        ),
      );
    }
  }

  void applyRecommendations() async {
    final state = bloc.state;
    if (state is PredictionsLoaded) {
      // Apply recommendations logic here
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text('Recommendations applied successfully'),
          duration: Duration(seconds: 2),
        ),
      );
    }
  }

  List<PredictionData>? getCurrentPredictions() {
    final state = bloc.state;
    if (state is PredictionsLoaded) {
      return state.predictions;
    }
    return null;
  }

  void updatePredictionModel(String modelId) {
    bloc.add(UpdatePredictionSettingsEvent(settings: {'modelId': modelId}));
  }

  void simulateScenario(Map<String, dynamic> scenario) {
    bloc.add(UpdatePredictionSettingsEvent(settings: scenario));
  }

  void sharePredictions() {
    final predictions = getCurrentPredictions();
    if (predictions != null) {
      // Share logic here
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text('Predictions shared successfully'),
          duration: Duration(seconds: 2),
        ),
      );
    }
  }
}
