// lib/presentation/screens/analytics/widgets/category_breakdown.dart
import 'package:flutter/material.dart';
import 'package:fl_chart/fl_chart.dart';
import 'package:finance_tracker_mobile/presentation/screens/analytics/models/analytics_data.dart';

class CategoryBreakdown extends StatelessWidget {

  const CategoryBreakdown({super.key, required this.data});
  final AnalyticsData data;

  @override
  Widget build(BuildContext context) {
    return Card(
      elevation: 4,
      child: Padding(
        padding: const EdgeInsets.all(16.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              'Category Breakdown',
              style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 16),
            SizedBox(
              height: 300,
              child: data.categoryBreakdown.isEmpty
                  ? const Center(child: Text('No data available'))
                  : PieChart(
                PieChartData(
                  sections: _createSections(),
                  sectionsSpace: 2,
                  centerSpaceRadius: 60,
                  borderData: FlBorderData(show: false),
                ),
              ),
            ),
            const SizedBox(height: 16),
            ..._buildLegend(),
          ],
        ),
      ),
    );
  }

  List<PieChartSectionData> _createSections() {
    final total = data.categoryBreakdown.fold<double>(
      0,
          (sum, item) => sum + item.amount,
    );

    return data.categoryBreakdown.map((category) {
      final percentage = (category.amount / total) * 100;
      return PieChartSectionData(
        value: category.amount,
        title: '${percentage.toStringAsFixed(1)}%',
        color: Color(category.colorValue),
        radius: 80,
        titleStyle: const TextStyle(
          fontSize: 14,
          fontWeight: FontWeight.bold,
          color: Colors.white,
        ),
      );
    }).toList();
  }

  List<Widget> _buildLegend() {
    return data.categoryBreakdown.map((category) {
      return Padding(
        padding: const EdgeInsets.symmetric(vertical: 4.0),
        child: Row(
          children: [
            Container(
              width: 12,
              height: 12,
              decoration: BoxDecoration(
                color: Color(category.colorValue),
                shape: BoxShape.circle,
              ),
            ),
            const SizedBox(width: 8),
            Expanded(child: Text(category.category)),
            Text(
              '\$${category.amount.toStringAsFixed(2)}',
              style: const TextStyle(fontWeight: FontWeight.bold),
            ),
          ],
        ),
      );
    }).toList();
  }
}