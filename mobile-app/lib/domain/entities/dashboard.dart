import 'package:equatable/equatable.dart';
import 'package:finance_tracker_mobile/domain/entities/prediction.dart';

/// --------------------
/// DASHBOARD ENTITY
/// --------------------
class Dashboard extends Equatable {

  const Dashboard({
    required this.metrics,
    required this.widgets,
    required this.lastUpdated,
    required this.period,
  });

  factory Dashboard.empty() {
    return Dashboard(
      metrics: DashboardMetrics.empty(),
      widgets: const [],
      lastUpdated: DateTime.now(),
      period: DashboardPeriod.monthly,
    );
  }
  final DashboardMetrics metrics;
  final List<DashboardWidget> widgets;
  final DateTime lastUpdated;
  final DashboardPeriod period;

  @override
  List<Object?> get props => [metrics, widgets, lastUpdated, period];
}

/// --------------------
/// DASHBOARD METRICS
/// --------------------
class DashboardMetrics extends Equatable {

  const DashboardMetrics({
    required this.totalIncome,
    required this.totalExpenses,
    required this.netSavings,
    required this.savingsRate,
    required this.activeBudgets,
    required this.overdueBudgets,
    required this.recentTransactions,
    required this.insights,
    required this.alerts,
  });

  factory DashboardMetrics.empty() {
    return const DashboardMetrics(
      totalIncome: 0,
      totalExpenses: 0,
      netSavings: 0,
      savingsRate: 0,
      activeBudgets: 0,
      overdueBudgets: 0,
      recentTransactions: 0,
      insights: [],
      alerts: [],
    );
  }
  final double totalIncome;
  final double totalExpenses;
  final double netSavings;
  final double savingsRate;
  final int activeBudgets;
  final int overdueBudgets;
  final int recentTransactions;
  final List<PredictionInsight> insights;
  final List<DashboardAlert> alerts;

  @override
  List<Object?> get props => [
    totalIncome,
    totalExpenses,
    netSavings,
    savingsRate,
    activeBudgets,
    overdueBudgets,
    recentTransactions,
    insights,
    alerts,
  ];
}

/// --------------------
/// DASHBOARD WIDGET
/// --------------------
class DashboardWidget extends Equatable {

  const DashboardWidget({
    required this.type,
    required this.title,
    required this.position,
    required this.data,
    this.isCollapsible = true,
    this.isExpanded = true,
  });
  final WidgetType type;
  final String title;
  final WidgetPosition position;
  final Map<String, dynamic> data;
  final bool isCollapsible;
  final bool isExpanded;

  @override
  List<Object?> get props => [
    type,
    title,
    position,
    data,
    isCollapsible,
    isExpanded,
  ];
}

/// --------------------
/// DASHBOARD LAYOUT (STRUCTURE)
/// --------------------
class DashboardLayout extends Equatable {

  const DashboardLayout({
    this.rows = 4,
    this.columns = 4,
    this.widgetPositions = const {},
  });
  static const DashboardLayout defaultLayout = DashboardLayout();

  final int rows;
  final int columns;
  final Map<WidgetType, WidgetPosition> widgetPositions;

  @override
  List<Object?> get props => [rows, columns, widgetPositions];
}

/// --------------------
/// SUPPORTING TYPES
/// --------------------
class WidgetPosition extends Equatable {

  const WidgetPosition({
    required this.row,
    required this.column,
    this.rowSpan = 1,
    this.columnSpan = 1,
  });
  final int row;
  final int column;
  final int rowSpan;
  final int columnSpan;

  @override
  List<Object?> get props => [row, column, rowSpan, columnSpan];
}

enum WidgetType {
  metrics,
  spendingChart,
  categoryBreakdown,
  recentTransactions,
  budgetStatus,
  predictions,
  insights,
}

class DashboardAlert extends Equatable {

  const DashboardAlert({
    required this.type,
    required this.title,
    required this.message,
    required this.priority,
    required this.action,
    required this.createdAt,
  });
  final AlertType type;
  final String title;
  final String message;
  final AlertPriority priority;
  final String action;
  final DateTime createdAt;

  @override
  List<Object?> get props => [
    type,
    title,
    message,
    priority,
    action,
    createdAt,
  ];
}

enum AlertType { info, warning, error, success }

enum AlertPriority { low, medium, high, critical }

enum DashboardPeriod { weekly, monthly, quarterly, yearly }
