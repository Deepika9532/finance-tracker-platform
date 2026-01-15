import 'dart:async';
import 'package:bloc/bloc.dart';
import 'package:equatable/equatable.dart';
import 'package:meta/meta.dart';

abstract class PredictionsEvent extends Equatable {
  const PredictionsEvent();

  @override
  List<Object> get props => [];
}

// Events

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

// States

abstract class PredictionsState extends Equatable {
  const PredictionsState();

  @override
  List<Object> get props => [];
}

class PredictionsInitial extends PredictionsState {}

class PredictionsLoading extends PredictionsState {}

class PredictionsLoaded extends PredictionsState {
  final List<PredictionData> predictions;
  final PredictionSummary summary;
  final List<SpendingTrend> trends;

  const PredictionsLoaded({
    required this.predictions,
    required this.summary,
    required this.trends,
  });

  @override
  List<Object> get props => [predictions, summary, trends];
}

class PredictionsError extends PredictionsState {
  final String message;

  const PredictionsError({required this.message});

  @override
  List<Object> get props => [message];
}

class PredictionsEmpty extends PredictionsState {
  const PredictionsEmpty();

  @override
  List<Object> get props => [];
}

// Data Models

class PredictionData {
  final String month;
  final double predictedIncome;
  final double predictedExpenses;
  final double predictedSavings;
  final double confidence;

  const PredictionData({
    required this.month,
    required this.predictedIncome,
    required this.predictedExpenses,
    required this.predictedSavings,
    required this.confidence,
  });

  @override
  List<Object> get props => [
    month,
    predictedIncome,
    predictedExpenses,
    predictedSavings,
    confidence,
  ];
}

class PredictionSummary {
  final double totalPredictedIncome;
  final double totalPredictedExpenses;
  final double totalPredictedSavings;
  final double netChange;
  final double savingsRate;
  final String recommendation;

  const PredictionSummary({
    required this.totalPredictedIncome,
    required this.totalPredictedExpenses,
    required this.totalPredictedSavings,
    required this.netChange,
    required this.savingsRate,
    required this.recommendation,
  });

  @override
  List<Object> get props => [
    totalPredictedIncome,
    totalPredictedExpenses,
    totalPredictedSavings,
    netChange,
    savingsRate,
    recommendation,
  ];
}

class SpendingTrend {
  final String category;
  final double currentAvg;
  final double projectedAvg;
  final double changePercentage;
  final TrendDirection direction;

  const SpendingTrend({
    required this.category,
    required this.currentAvg,
    required this.projectedAvg,
    required this.changePercentage,
    required this.direction,
  });

  @override
  List<Object> get props => [
    category,
    currentAvg,
    projectedAvg,
    changePercentage,
    direction,
  ];
}

enum TrendDirection { increasing, decreasing, stable }

class PredictionsBloc extends Bloc<PredictionsEvent, PredictionsState> {
  PredictionsBloc() : super(PredictionsInitial()) {
    on<LoadPredictionsEvent>(_onLoadPredictions);
    on<RefreshPredictionsEvent>(_onRefreshPredictions);
    on<UpdatePredictionSettingsEvent>(_onUpdatePredictionSettings);
    on<GenerateMonthlyForecastEvent>(_onGenerateMonthlyForecast);
  }

  Future<void> _onLoadPredictions(
    LoadPredictionsEvent event,
    Emitter<PredictionsState> emit,
  ) async {
    emit(PredictionsLoading());

    try {
      // Simulate API call delay
      await Future.delayed(const Duration(milliseconds: 800));

      // Mock prediction data - in real app, this would come from API
      final predictions = _generateMockPredictions();
      final summary = _generateMockSummary(predictions);
      final trends = _generateMockTrends();

      if (predictions.isEmpty) {
        emit(const PredictionsEmpty());
      } else {
        emit(
          PredictionsLoaded(
            predictions: predictions,
            summary: summary,
            trends: trends,
          ),
        );
      }
    } catch (e) {
      emit(PredictionsError(message: e.toString()));
    }
  }

  Future<void> _onRefreshPredictions(
    RefreshPredictionsEvent event,
    Emitter<PredictionsState> emit,
  ) async {
    emit(PredictionsLoading());

    try {
      // Simulate API call delay
      await Future.delayed(const Duration(milliseconds: 600));

      // Regenerate mock data
      final predictions = _generateMockPredictions();
      final summary = _generateMockSummary(predictions);
      final trends = _generateMockTrends();

      emit(
        PredictionsLoaded(
          predictions: predictions,
          summary: summary,
          trends: trends,
        ),
      );
    } catch (e) {
      emit(PredictionsError(message: e.toString()));
    }
  }

  Future<void> _onUpdatePredictionSettings(
    UpdatePredictionSettingsEvent event,
    Emitter<PredictionsState> emit,
  ) async {
    // In a real app, this would update prediction algorithms
    // For now, just emit the current state
    if (state is PredictionsLoaded) {
      final currentState = state as PredictionsLoaded;
      emit(currentState); // Re-emit with updated settings
    }
  }

  Future<void> _onGenerateMonthlyForecast(
    GenerateMonthlyForecastEvent event,
    Emitter<PredictionsState> emit,
  ) async {
    if (state is PredictionsLoaded) {
      final currentState = state as PredictionsLoaded;

      // Generate additional forecast data
      final newPredictions = List<PredictionData>.from(
        currentState.predictions,
      );

      // Add forecast for additional months
      for (int i = 0; i < event.months; i++) {
        final monthNumber = currentState.predictions.length + i + 1;
        // Add approximately 'monthNumber' months by adding days (30 days per month)
        final futureDate = DateTime.now().add(Duration(days: monthNumber * 30));
        final monthName = _getMonthName(futureDate.month);

        newPredictions.add(
          PredictionData(
            month: monthName,
            predictedIncome: _calculateProjectedIncome(monthNumber),
            predictedExpenses: _calculateProjectedExpenses(monthNumber),
            predictedSavings: _calculateProjectedSavings(monthNumber),
            confidence:
                0.85 +
                (i *
                    0.02), // Confidence decreases slightly for further predictions
          ),
        );
      }

      final newSummary = _generateMockSummary(newPredictions);

      emit(
        PredictionsLoaded(
          predictions: newPredictions,
          summary: newSummary,
          trends: currentState.trends, // Keep existing trends
        ),
      );
    }
  }

  // Mock data generators
  List<PredictionData> _generateMockPredictions() {
    return [
      PredictionData(
        month: 'January',
        predictedIncome: 5200.0,
        predictedExpenses: 3200.0,
        predictedSavings: 2000.0,
        confidence: 0.92,
      ),
      PredictionData(
        month: 'February',
        predictedIncome: 5300.0,
        predictedExpenses: 3400.0,
        predictedSavings: 1900.0,
        confidence: 0.89,
      ),
      PredictionData(
        month: 'March',
        predictedIncome: 5250.0,
        predictedExpenses: 3100.0,
        predictedSavings: 2150.0,
        confidence: 0.87,
      ),
    ];
  }

  PredictionSummary _generateMockSummary(List<PredictionData> predictions) {
    double totalIncome = 0;
    double totalExpenses = 0;
    double totalSavings = 0;

    for (final prediction in predictions) {
      totalIncome += prediction.predictedIncome;
      totalExpenses += prediction.predictedExpenses;
      totalSavings += prediction.predictedSavings;
    }

    final netChange = totalIncome - totalExpenses;
    final savingsRate = (totalSavings / totalIncome) * 100;

    String recommendation;
    if (savingsRate > 20) {
      recommendation =
          'Great job! You are saving more than 20% of your income.';
    } else if (savingsRate > 10) {
      recommendation = 'Good savings rate. Try to increase it to 20%.';
    } else {
      recommendation =
          'Consider reducing expenses to increase your savings rate.';
    }

    return PredictionSummary(
      totalPredictedIncome: totalIncome,
      totalPredictedExpenses: totalExpenses,
      totalPredictedSavings: totalSavings,
      netChange: netChange,
      savingsRate: savingsRate,
      recommendation: recommendation,
    );
  }

  List<SpendingTrend> _generateMockTrends() {
    return [
      SpendingTrend(
        category: 'Food & Dining',
        currentAvg: 650.0,
        projectedAvg: 680.0,
        changePercentage: 4.6,
        direction: TrendDirection.increasing,
      ),
      SpendingTrend(
        category: 'Transportation',
        currentAvg: 320.0,
        projectedAvg: 310.0,
        changePercentage: -3.1,
        direction: TrendDirection.decreasing,
      ),
      SpendingTrend(
        category: 'Entertainment',
        currentAvg: 280.0,
        projectedAvg: 290.0,
        changePercentage: 3.6,
        direction: TrendDirection.increasing,
      ),
      SpendingTrend(
        category: 'Shopping',
        currentAvg: 420.0,
        projectedAvg: 380.0,
        changePercentage: -9.5,
        direction: TrendDirection.decreasing,
      ),
    ];
  }

  String _getMonthName(int month) {
    const months = [
      'January',
      'February',
      'March',
      'April',
      'May',
      'June',
      'July',
      'August',
      'September',
      'October',
      'November',
      'December',
    ];
    return months[(month - 1) % 12];
  }

  double _calculateProjectedIncome(int monthOffset) {
    // Simple projection algorithm - in real app, this would be more sophisticated
    return 5200.0 + (monthOffset * 50.0) + (DateTime.now().day * 0.5);
  }

  double _calculateProjectedExpenses(int monthOffset) {
    // Simple projection algorithm - in real app, this would be more sophisticated
    return 3200.0 + (monthOffset * 20.0) + (DateTime.now().day * 0.2);
  }

  double _calculateProjectedSavings(int monthOffset) {
    // Calculate savings based on projected income and expenses
    return _calculateProjectedIncome(monthOffset) -
        _calculateProjectedExpenses(monthOffset);
  }
}
