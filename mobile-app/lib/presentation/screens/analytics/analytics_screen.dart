// lib/presentation/screens/analytics/analytics_screen.dart
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:finance_tracker_mobile/data/repositories/analytics_repository.dart';
import 'package:finance_tracker_mobile/presentation/screens/analytics/bloc/analytics_bloc.dart';
import 'package:finance_tracker_mobile/presentation/screens/analytics/bloc/analytics_state.dart';
import 'package:finance_tracker_mobile/presentation/screens/analytics/analytics_controller.dart';
import 'package:finance_tracker_mobile/presentation/screens/analytics/widgets/spending_trends.dart';
import 'package:finance_tracker_mobile/presentation/screens/analytics/widgets/category_breakdown.dart';
import 'package:finance_tracker_mobile/presentation/screens/analytics/widgets/monthly_comparison.dart';
import 'package:finance_tracker_mobile/presentation/screens/analytics/widgets/income_expense_chart.dart';
import 'package:finance_tracker_mobile/presentation/screens/analytics/models/analytics_data.dart';

class AnalyticsScreen extends StatelessWidget {
  const AnalyticsScreen({super.key});

  @override
  Widget build(BuildContext context) {
    return BlocProvider(
      create: (context) => AnalyticsBloc(AnalyticsRepository()),
      child: const _AnalyticsView(),
    );
  }
}

class _AnalyticsView extends StatelessWidget {
  const _AnalyticsView();

  @override
  Widget build(BuildContext context) {
    final controller = AnalyticsController(context);

    return Scaffold(
      appBar: AppBar(
        title: const Text('Financial Analytics'),
        actions: [
          IconButton(
            icon: const Icon(Icons.filter_alt),
            onPressed: () => _showFilterDialog(context, controller),
          ),
          IconButton(
            icon: const Icon(Icons.download),
            onPressed: () => controller.exportAnalytics('pdf'),
          ),
        ],
      ),
      body: BlocBuilder<AnalyticsBloc, AnalyticsState>(
        builder: (context, state) {
          if (state is AnalyticsLoading) {
            return const Center(child: CircularProgressIndicator());
          }

          if (state is AnalyticsError) {
            return Center(child: Text('Error: ${state.message}'));
          }

          if (state is AnalyticsLoaded) {
            return RefreshIndicator(
              onRefresh: () async {
                controller.loadAnalytics();
              },
              child: SingleChildScrollView(
                padding: const EdgeInsets.all(16.0),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    // Summary Cards
                    _buildSummaryCards(state.data),
                    const SizedBox(height: 24),

                    // Charts and Widgets
                    IncomeExpenseChart(data: state.data),
                    const SizedBox(height: 24),

                    CategoryBreakdown(data: state.data),
                    const SizedBox(height: 24),

                    SpendingTrends(data: state.data),
                    const SizedBox(height: 24),

                    MonthlyComparison(data: state.data),
                  ],
                ),
              ),
            );
          }

          return Center(
            child: ElevatedButton(
              onPressed: () => controller.loadAnalytics(),
              child: const Text('Load Analytics'),
            ),
          );
        },
      ),
    );
  }

  Widget _buildSummaryCards(AnalyticsData data) {
    return GridView.count(
      shrinkWrap: true,
      physics: const NeverScrollableScrollPhysics(),
      crossAxisCount: 2,
      crossAxisSpacing: 16,
      mainAxisSpacing: 16,
      childAspectRatio: 1.5,
      children: [
        _buildSummaryCard(
          'Total Income',
          '\$${data.totalIncome.toStringAsFixed(2)}',
          Icons.arrow_upward,
          Colors.green,
        ),
        _buildSummaryCard(
          'Total Expenses',
          '\$${data.totalExpenses.toStringAsFixed(2)}',
          Icons.arrow_downward,
          Colors.red,
        ),
        _buildSummaryCard(
          'Net Balance',
          '\$${data.netBalance.toStringAsFixed(2)}',
          Icons.account_balance_wallet,
          data.netBalance >= 0 ? Colors.blue : Colors.orange,
        ),
        _buildSummaryCard(
          'Avg. Monthly',
          '\$${data.averageMonthlyExpense.toStringAsFixed(2)}',
          Icons.trending_up,
          Colors.purple,
        ),
      ],
    );
  }

  Widget _buildSummaryCard(
      String title,
      String value,
      IconData icon,
      Color color,
      ) {
    return Card(
      elevation: 4,
      child: Padding(
        padding: const EdgeInsets.all(16.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          mainAxisAlignment: MainAxisAlignment.spaceBetween,
          children: [
            Icon(icon, color: color, size: 24),
            const SizedBox(height: 8),
            Text(
              title,
              style: const TextStyle(fontSize: 12, color: Colors.grey),
            ),
            Text(
              value,
              style: const TextStyle(fontSize: 20, fontWeight: FontWeight.bold),
            ),
          ],
        ),
      ),
    );
  }

  void _showFilterDialog(BuildContext context, AnalyticsController controller) {
    showDialog(
      context: context,
      builder: (context) {
        DateTimeRange? selectedRange;

        return AlertDialog(
          title: const Text('Filter Analytics'),
          content: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              ElevatedButton(
                onPressed: () async {
                  final range = await showDateRangePicker(
                    context: context,
                    firstDate: DateTime(2020),
                    lastDate: DateTime.now(),
                  );
                  if (range != null) {
                    selectedRange = range;
                  }
                },
                child: const Text('Select Date Range'),
              ),
            ],
          ),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(context),
              child: const Text('Cancel'),
            ),
            ElevatedButton(
              onPressed: () {
                if (selectedRange != null) {
                  controller.filterAnalytics(
                    startDate: selectedRange!.start,
                    endDate: selectedRange!.end,
                  );
                }
                Navigator.pop(context);
              },
              child: const Text('Apply'),
            ),
          ],
        );
      },
    );
  }
}