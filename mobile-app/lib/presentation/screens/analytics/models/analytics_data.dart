// lib/presentation/screens/analytics/models/analytics_data.dart
import 'package:equatable/equatable.dart';

class AnalyticsData extends Equatable {

  const AnalyticsData({
    required this.totalIncome,
    required this.totalExpenses,
    required this.netBalance,
    required this.averageMonthlyExpense,
    required this.categoryBreakdown,
    required this.incomeTrends,
    required this.expenseTrends,
    required this.spendingTrends,
    required this.monthlyData,
  });

  factory AnalyticsData.empty() {
    return const AnalyticsData(
      totalIncome: 0,
      totalExpenses: 0,
      netBalance: 0,
      averageMonthlyExpense: 0,
      categoryBreakdown: [],
      incomeTrends: [],
      expenseTrends: [],
      spendingTrends: [],
      monthlyData: [],
    );
  }
  final double totalIncome;
  final double totalExpenses;
  final double netBalance;
  final double averageMonthlyExpense;
  final List<CategoryData> categoryBreakdown;
  final List<TimeSeriesData> incomeTrends;
  final List<TimeSeriesData> expenseTrends;
  final List<TimeSeriesData> spendingTrends;
  final List<MonthlyData> monthlyData;

  @override
  List<Object> get props => [
    totalIncome,
    totalExpenses,
    netBalance,
    averageMonthlyExpense,
    categoryBreakdown,
    incomeTrends,
    expenseTrends,
    spendingTrends,
    monthlyData,
  ];
}

class CategoryData extends Equatable { // Store color as int value

  const CategoryData({
    required this.category,
    required this.amount,
    required this.colorValue,
  });
  final String category;
  final double amount;
  final int colorValue;

  @override
  List<Object> get props => [category, amount, colorValue];
}

class TimeSeriesData extends Equatable {

  const TimeSeriesData({
    required this.time,
    required this.value,
  });
  final DateTime time;
  final double value;

  @override
  List<Object> get props => [time, value];
}

class MonthlyData extends Equatable {

  const MonthlyData({
    required this.month,
    required this.income,
    required this.expenses,
  });
  final String month;
  final double income;
  final double expenses;

  @override
  List<Object> get props => [month, income, expenses];
}