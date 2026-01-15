import 'package:flutter/material.dart';
import 'package:syncfusion_flutter_charts/charts.dart';

class PieChartWidget extends StatelessWidget {

  const PieChartWidget({
    super.key,
    required this.data,
    this.title,
    this.radius = 80,
    this.showLegend = true,
    this.showDataLabels = true,
    this.animate = true,
    this.onSliceTap,
    this.colorPalette = const [
      Colors.blue,
      Colors.green,
      Colors.red,
      Colors.orange,
      Colors.purple,
      Colors.teal,
      Colors.pink,
      Colors.indigo,
      Colors.cyan,
      Colors.amber,
    ],
  });
  final List<ChartData> data;
  final String? title;
  final double radius;
  final bool showLegend;
  final bool showDataLabels;
  final bool animate;
  final ValueChanged<int>? onSliceTap;
  final List<Color> colorPalette;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final sortedData = List<ChartData>.from(data)
      ..sort((a, b) => b.y.compareTo(a.y));

    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: theme.colorScheme.surface,
        borderRadius: BorderRadius.circular(16),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withOpacity(0.1),
            blurRadius: 8,
            offset: const Offset(0, 2),
          ),
        ],
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          if (title != null) ...[
            Text(
              title!,
              style: TextStyle(
                fontSize: 16,
                fontWeight: FontWeight.w600,
                color: theme.colorScheme.onSurface,
              ),
            ),
            const SizedBox(height: 8),
          ],
          SizedBox(
            height: 250,
            child: Row(
              children: [
                Expanded(
                  flex: 3,
                  child: SfCircularChart(
                    margin: EdgeInsets.zero,
                    annotations: <CircularChartAnnotation>[
                      if (data.isNotEmpty)
                        CircularChartAnnotation(
                          widget: Column(
                            mainAxisAlignment: MainAxisAlignment.center,
                            children: [
                              Text(
                                'Total',
                                style: TextStyle(
                                  fontSize: 12,
                                  color: theme.colorScheme.onSurface
                                      .withOpacity(0.6),
                                ),
                              ),
                              Text(
                                '\$${_calculateTotal().toStringAsFixed(2)}',
                                style: TextStyle(
                                  fontSize: 16,
                                  fontWeight: FontWeight.w700,
                                  color: theme.colorScheme.onSurface,
                                ),
                              ),
                            ],
                          ),
                        ),
                    ],
                    series: <CircularSeries>[
                      DoughnutSeries<ChartData, String>(
                        dataSource: sortedData,
                        xValueMapper: (ChartData data, _) => data.x,
                        yValueMapper: (ChartData data, _) => data.y,
                        pointColorMapper: (ChartData data, int index) {
                          return index < colorPalette.length
                              ? colorPalette[index]
                              : Colors.grey;
                        },
                        radius: '$radius%',
                        innerRadius: '40%',
                        dataLabelSettings: DataLabelSettings(
                          isVisible: showDataLabels,
                          labelPosition: ChartDataLabelPosition.outside,
                          textStyle: TextStyle(
                            fontSize: 10,
                            color: theme.colorScheme.onSurface,
                          ),
                          connectorLineSettings: ConnectorLineSettings(
                            length: '10%',
                            color: theme.colorScheme.outline.withOpacity(0.3),
                            width: 1,
                          ),
                          labelIntersectAction: LabelIntersectAction.shift,
                          showZeroValue: false,
                        ),
                        animationDuration: animate ? 1000 : 0,
                        enableTooltip: true,
                        onPointTap: onSliceTap != null
                            ? (ChartPointDetails details) {
                          onSliceTap!(details.pointIndex!);
                        }
                            : null,
                      ),
                    ],
                    tooltipBehavior: TooltipBehavior(
                      enable: true,
                      format: 'point.x : point.y (\$point.percentage%)',
                    ),
                  ),
                ),
                if (showLegend) ...[
                  const SizedBox(width: 16),
                  Expanded(flex: 2, child: _buildLegend(sortedData, theme)),
                ],
              ],
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildLegend(List<ChartData> data, ThemeData theme) {
    final total = _calculateTotal();

    return ListView.builder(
      shrinkWrap: true,
      physics: const NeverScrollableScrollPhysics(),
      itemCount: data.length,
      itemBuilder: (context, index) {
        final item = data[index];
        final percentage = total > 0 ? (item.y / total * 100) : 0;
        final color = index < colorPalette.length
            ? colorPalette[index]
            : Colors.grey;

        return Padding(
          padding: const EdgeInsets.only(bottom: 8),
          child: Row(
            children: [
              Container(
                width: 12,
                height: 12,
                decoration: BoxDecoration(color: color, shape: BoxShape.circle),
              ),
              const SizedBox(width: 8),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      item.x,
                      style: TextStyle(
                        fontSize: 12,
                        color: theme.colorScheme.onSurface,
                        fontWeight: FontWeight.w500,
                      ),
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                    ),
                    Text(
                      '\$${item.y.toStringAsFixed(2)} (${percentage.toStringAsFixed(1)}%)',
                      style: TextStyle(
                        fontSize: 10,
                        color: theme.colorScheme.onSurface.withOpacity(0.6),
                      ),
                    ),
                  ],
                ),
              ),
            ],
          ),
        );
      },
    );
  }

  double _calculateTotal() {
    return data.fold(0.0, (sum, item) => sum + item.y);
  }
}

class SpendingByCategoryChart extends StatelessWidget {

  const SpendingByCategoryChart({
    super.key,
    required this.categoryData,
    this.title,
    this.maxCategories = 8,
  });
  final List<ChartData> categoryData;
  final String? title;
  final int maxCategories;

  @override
  Widget build(BuildContext context) {
    final sortedData = List<ChartData>.from(categoryData)
      ..sort((a, b) => b.y.compareTo(a.y));

    final displayData = sortedData.length > maxCategories
        ? [
      ...sortedData.take(maxCategories - 1),
      ChartData(
        'Other',
        sortedData
            .skip(maxCategories - 1)
            .fold(0.0, (sum, item) => sum + item.y),
      ),
    ]
        : sortedData;

    return PieChartWidget(
      title: title ?? 'Spending by Category',
      data: displayData,
      radius: 70,
      showLegend: true,
      showDataLabels: displayData.length <= 6,
    );
  }
}

class BudgetAllocationChart extends StatelessWidget {

  const BudgetAllocationChart({
    super.key,
    required this.budgetData,
    required this.actualData,
  });
  final List<ChartData> budgetData;
  final List<ChartData> actualData;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: theme.colorScheme.surface,
        borderRadius: BorderRadius.circular(16),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withOpacity(0.1),
            blurRadius: 8,
            offset: const Offset(0, 2),
          ),
        ],
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            'Budget vs Actual',
            style: TextStyle(
              fontSize: 16,
              fontWeight: FontWeight.w600,
              color: theme.colorScheme.onSurface,
            ),
          ),
          const SizedBox(height: 16),
          SizedBox(
            height: 300,
            child: SfCircularChart(
              margin: EdgeInsets.zero,
              legend: Legend(
                isVisible: true,
                position: LegendPosition.bottom,
                overflowMode: LegendItemOverflowMode.wrap,
                textStyle: TextStyle(
                  fontSize: 12,
                  color: theme.colorScheme.onSurface.withOpacity(0.7),
                ),
              ),
              series: <CircularSeries>[
                DoughnutSeries<ComparisonData, String>(
                  dataSource: _prepareComparisonData(),
                  xValueMapper: (ComparisonData data, _) => data.category,
                  yValueMapper: (ComparisonData data, _) => data.budget,
                  pointColorMapper: (ComparisonData data, _) =>
                      Colors.blue.withOpacity(0.3),
                  radius: '70%',
                  innerRadius: '50%',
                  dataLabelSettings: const DataLabelSettings(isVisible: false),
                  animationDuration: 1000,
                  enableTooltip: true,
                ),
                DoughnutSeries<ComparisonData, String>(
                  dataSource: _prepareComparisonData(),
                  xValueMapper: (ComparisonData data, _) => data.category,
                  yValueMapper: (ComparisonData data, _) => data.actual,
                  pointColorMapper: (ComparisonData data, _) => Colors.red,
                  radius: '50%',
                  innerRadius: '30%',
                  dataLabelSettings: const DataLabelSettings(isVisible: false),
                  animationDuration: 1000,
                  enableTooltip: true,
                ),
              ],
              tooltipBehavior: TooltipBehavior(
                enable: true,
                format:
                'point.category\nBudget: \$point.budget\nActual: \$point.actual',
              ),
            ),
          ),
        ],
      ),
    );
  }

  List<ComparisonData> _prepareComparisonData() {
    final data = <ComparisonData>[];

    for (var budget in budgetData) {
      final actual = actualData.firstWhere(
            (a) => a.x == budget.x,
        orElse: () => ChartData(budget.x, 0),
      );
      data.add(ComparisonData(budget.x, budget.y, actual.y));
    }

    return data;
  }
}

class ComparisonData {

  ComparisonData(this.category, this.budget, this.actual);
  final String category;
  final double budget;
  final double actual;
}

class ChartData {

  ChartData(this.x, this.y);
  final String x;
  final double y;
}