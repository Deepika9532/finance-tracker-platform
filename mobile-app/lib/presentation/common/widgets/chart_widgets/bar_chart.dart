// bar_chart.dart - Combined implementation with both fl_chart and Syncfusion options
import 'package:fl_chart/fl_chart.dart';
import 'package:flutter/material.dart';
import 'package:syncfusion_flutter_charts/charts.dart';

// Common chart data class used by both implementations
class ChartData {
  ChartData(this.x, this.y);
  final String x;
  final double y;
}

// Stacked chart data classes
class StackedChartData {
  StackedChartData(this.x, this.y);
  final String x;
  final double y;
}

class StackedChartSeries {
  StackedChartSeries(this.name, this.data);
  final String name;
  final List<StackedChartData> data;
}

// ============================================
// fl_chart Implementation
// ============================================

class FlBarChartWidget extends StatelessWidget {
  const FlBarChartWidget({
    super.key,
    required this.data,
    this.title,
    this.barColor = Colors.blue,
    this.showDataLabels = false,
    this.animate = true,
    this.maxY,
    this.onBarTap,
  });

  final List<ChartData> data;
  final String? title;
  final Color barColor;
  final bool showDataLabels;
  final bool animate;
  final double? maxY;
  final ValueChanged<int>? onBarTap;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final maxYValue =
        maxY ?? data.map((d) => d.y).reduce((a, b) => a > b ? a : b) * 1.1;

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
            height: 200,
            child: BarChart(
              BarChartData(
                barTouchData: BarTouchData(
                  enabled: onBarTap != null,
                  touchTooltipData: BarTouchTooltipData(
                    getTooltipColor: (group) => theme.colorScheme.surface,
                    tooltipBorder: BorderSide(color: theme.colorScheme.outline),
                  ),
                  touchCallback: (event, response) {
                    if (response?.spot?.touchedBarGroupIndex != null &&
                        onBarTap != null) {
                      onBarTap!(response!.spot!.touchedBarGroupIndex);
                    }
                  },
                ),
                titlesData: FlTitlesData(
                  show: true,
                  bottomTitles: AxisTitles(
                    sideTitles: SideTitles(
                      showTitles: true,
                      getTitlesWidget: (value, meta) {
                        final index = value.toInt();
                        if (index >= 0 && index < data.length) {
                          return Padding(
                            padding: const EdgeInsets.only(top: 8.0),
                            child: Text(
                              data[index].x,
                              style: TextStyle(
                                fontSize: 10,
                                color: theme.colorScheme.onSurface.withOpacity(
                                  0.6,
                                ),
                              ),
                            ),
                          );
                        }
                        return const SizedBox();
                      },
                    ),
                  ),
                  leftTitles: AxisTitles(
                    sideTitles: SideTitles(
                      showTitles: true,
                      getTitlesWidget: (value, meta) {
                        return Text(
                          '\$${value.toInt()}',
                          style: TextStyle(
                            fontSize: 10,
                            color: theme.colorScheme.onSurface.withOpacity(0.6),
                          ),
                        );
                      },
                    ),
                  ),
                  rightTitles: const AxisTitles(
                    sideTitles: SideTitles(showTitles: false),
                  ),
                  topTitles: const AxisTitles(
                    sideTitles: SideTitles(showTitles: false),
                  ),
                ),
                borderData: FlBorderData(show: false),
                barGroups: data.asMap().entries.map((entry) {
                  final index = entry.key;
                  final item = entry.value;
                  return BarChartGroupData(
                    x: index,
                    barRods: [
                      BarChartRodData(
                        toY: item.y,
                        color: barColor,
                        width: 16,
                        borderRadius: const BorderRadius.only(
                          topLeft: Radius.circular(4),
                          topRight: Radius.circular(4),
                        ),
                      ),
                    ],
                    showingTooltipIndicators: [0],
                  );
                }).toList(),
                gridData: const FlGridData(show: false),
                alignment: BarChartAlignment.spaceAround,
                maxY: maxYValue,
              ),
            ),
          ),
        ],
      ),
    );
  }
}

// ============================================
// Syncfusion Implementation
// ============================================

class SfBarChartWidget extends StatelessWidget {
  const SfBarChartWidget({
    super.key,
    required this.data,
    this.title,
    this.xAxisTitle,
    this.yAxisTitle,
    this.barColor = Colors.blue,
    this.horizontal = false,
    this.showDataLabels = false,
    this.animate = true,
    this.maxY,
    this.tooltipText,
    this.onBarTap,
  });

  final List<ChartData> data;
  final String? title;
  final String? xAxisTitle;
  final String? yAxisTitle;
  final Color barColor;
  final bool horizontal;
  final bool showDataLabels;
  final bool animate;
  final double? maxY;
  final String? tooltipText;
  final ValueChanged<int>? onBarTap;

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
            height: 200,
            child: SfCartesianChart(
              plotAreaBorderWidth: 0,
              margin: EdgeInsets.zero,
              primaryXAxis: horizontal
                  ? NumericAxis(
                      title: AxisTitle(text: xAxisTitle ?? ''),
                      majorGridLines: const MajorGridLines(width: 0),
                      isVisible: true,
                      minimum: 0,
                      maximum: maxY,
                      opposedPosition: true,
                    )
                  : CategoryAxis(
                      title: AxisTitle(text: xAxisTitle ?? ''),
                      majorGridLines: const MajorGridLines(width: 0),
                      labelStyle: TextStyle(
                        fontSize: 10,
                        color: theme.colorScheme.onSurface.withOpacity(0.6),
                      ),
                      axisLine: const AxisLine(width: 0),
                    ),
              primaryYAxis: horizontal
                  ? CategoryAxis(
                      title: AxisTitle(text: yAxisTitle ?? ''),
                      majorGridLines: const MajorGridLines(width: 0),
                      labelStyle: TextStyle(
                        fontSize: 10,
                        color: theme.colorScheme.onSurface.withOpacity(0.6),
                      ),
                      axisLine: const AxisLine(width: 0),
                    )
                  : NumericAxis(
                      title: AxisTitle(text: yAxisTitle ?? ''),
                      maximum: maxY,
                      majorGridLines: MajorGridLines(
                        width: 1,
                        color: theme.colorScheme.outline.withOpacity(0.1),
                      ),
                      axisLine: const AxisLine(width: 0),
                      majorTickLines: const MajorTickLines(size: 0),
                      labelStyle: TextStyle(
                        fontSize: 10,
                        color: theme.colorScheme.onSurface.withOpacity(0.6),
                      ),
                    ),
              series: <CartesianSeries>[
                if (horizontal)
                  BarSeries<ChartData, String>(
                    dataSource: data,
                    xValueMapper: (ChartData data, _) => data.y.toString(),
                    yValueMapper: (ChartData data, _) => double.parse(data.x),
                    color: barColor,
                    width: 0.6,
                    dataLabelSettings: DataLabelSettings(
                      isVisible: showDataLabels,
                      labelAlignment: ChartDataLabelAlignment.outer,
                      textStyle: TextStyle(
                        fontSize: 10,
                        color: theme.colorScheme.onSurface,
                      ),
                    ),
                    animationDuration: animate ? 1000 : 0,
                    enableTooltip: true,
                    onPointTap: onBarTap != null
                        ? (ChartPointDetails details) {
                            onBarTap!(details.pointIndex!);
                          }
                        : null,
                  )
                else
                  ColumnSeries<ChartData, String>(
                    dataSource: data,
                    xValueMapper: (ChartData data, _) => data.x,
                    yValueMapper: (ChartData data, _) => data.y,
                    color: barColor,
                    width: 0.6,
                    dataLabelSettings: DataLabelSettings(
                      isVisible: showDataLabels,
                      labelAlignment: ChartDataLabelAlignment.top,
                      textStyle: TextStyle(
                        fontSize: 10,
                        color: theme.colorScheme.onSurface,
                      ),
                    ),
                    animationDuration: animate ? 1000 : 0,
                    enableTooltip: true,
                    onPointTap: onBarTap != null
                        ? (ChartPointDetails details) {
                            onBarTap!(details.pointIndex!);
                          }
                        : null,
                  ),
              ],
              tooltipBehavior: TooltipBehavior(
                enable: true,
                header: '',
                format: tooltipText ?? 'point.x : point.y',
              ),
            ),
          ),
        ],
      ),
    );
  }
}

// ============================================
// Stacked Bar Chart (Syncfusion only)
// ============================================

class SfStackedBarChartWidget extends StatelessWidget {
  const SfStackedBarChartWidget({
    super.key,
    required this.seriesList,
    this.title,
    this.xAxisTitle,
    this.yAxisTitle,
    this.showLegend = true,
    this.animate = true,
    this.colors = const [
      Colors.blue,
      Colors.green,
      Colors.red,
      Colors.orange,
      Colors.purple,
    ],
  });

  final List<StackedChartSeries> seriesList;
  final String? title;
  final String? xAxisTitle;
  final String? yAxisTitle;
  final bool showLegend;
  final bool animate;
  final List<Color> colors;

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
            child: SfCartesianChart(
              plotAreaBorderWidth: 0,
              margin: EdgeInsets.zero,
              primaryXAxis: CategoryAxis(
                title: AxisTitle(text: xAxisTitle ?? ''),
                majorGridLines: const MajorGridLines(width: 0),
                labelStyle: TextStyle(
                  fontSize: 10,
                  color: theme.colorScheme.onSurface.withOpacity(0.6),
                ),
                axisLine: const AxisLine(width: 0),
              ),
              primaryYAxis: NumericAxis(
                title: AxisTitle(text: yAxisTitle ?? ''),
                majorGridLines: MajorGridLines(
                  width: 1,
                  color: theme.colorScheme.outline.withOpacity(0.1),
                ),
                axisLine: const AxisLine(width: 0),
                majorTickLines: const MajorTickLines(size: 0),
                labelStyle: TextStyle(
                  fontSize: 10,
                  color: theme.colorScheme.onSurface.withOpacity(0.6),
                ),
              ),
              series: <StackedColumnSeries<StackedChartData, String>>[
                ..._buildSeries(),
              ],
              legend: showLegend
                  ? Legend(
                      isVisible: true,
                      position: LegendPosition.bottom,
                      overflowMode: LegendItemOverflowMode.wrap,
                      textStyle: TextStyle(
                        fontSize: 12,
                        color: theme.colorScheme.onSurface.withOpacity(0.7),
                      ),
                    )
                  : const Legend(isVisible: false),
              tooltipBehavior: TooltipBehavior(enable: true),
            ),
          ),
        ],
      ),
    );
  }

  List<StackedColumnSeries<StackedChartData, String>> _buildSeries() {
    return seriesList.asMap().entries.map((entry) {
      final index = entry.key;
      final series = entry.value;
      final color = index < colors.length ? colors[index] : Colors.blue;

      return StackedColumnSeries<StackedChartData, String>(
        name: series.name,
        dataSource: series.data,
        xValueMapper: (StackedChartData data, _) => data.x,
        yValueMapper: (StackedChartData data, _) => data.y,
        color: color,
        animationDuration: animate ? 1000 : 0,
      );
    }).toList();
  }
}

// ============================================
// Specialized Chart Widgets
// ============================================

/// Category spending chart using Syncfusion (horizontal bar chart)
class CategorySpendingChart extends StatelessWidget {
  const CategorySpendingChart({
    super.key,
    required this.spendingData,
    this.title,
    this.useFlChart = false,
  });

  final List<ChartData> spendingData;
  final String? title;
  final bool useFlChart; // Choose which chart library to use

  @override
  Widget build(BuildContext context) {
    final sortedData = List<ChartData>.from(spendingData)
      ..sort((a, b) => b.y.compareTo(a.y));

    if (useFlChart) {
      return FlBarChartWidget(
        title: title ?? 'Spending by Category',
        data: sortedData,
        barColor: Theme.of(context).colorScheme.primary,
        showDataLabels: true,
      );
    } else {
      return SfBarChartWidget(
        title: title ?? 'Spending by Category',
        xAxisTitle: 'Amount (\$)',
        yAxisTitle: 'Category',
        data: sortedData,
        barColor: Theme.of(context).colorScheme.primary,
        horizontal: true,
        showDataLabels: true,
      );
    }
  }
}

/// Monthly comparison chart using stacked bars (Syncfusion only)
class MonthlyComparisonChart extends StatelessWidget {
  const MonthlyComparisonChart({
    super.key,
    required this.currentMonthData,
    required this.previousMonthData,
    required this.currentMonth,
    required this.previousMonth,
  });

  final List<ChartData> currentMonthData;
  final List<ChartData> previousMonthData;
  final String currentMonth;
  final String previousMonth;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return SfStackedBarChartWidget(
      title: 'Monthly Comparison',
      xAxisTitle: 'Category',
      yAxisTitle: 'Amount (\$)',
      seriesList: [
        StackedChartSeries(
          currentMonth,
          _convertToStackedData(currentMonthData),
        ),
        StackedChartSeries(
          previousMonth,
          _convertToStackedData(previousMonthData),
        ),
      ],
      colors: [theme.colorScheme.primary, theme.colorScheme.secondary],
    );
  }

  List<StackedChartData> _convertToStackedData(List<ChartData> data) {
    return data.map((d) => StackedChartData(d.x, d.y)).toList();
  }
}

// ============================================
// Factory/Utility Functions
// ============================================

/// Enum to choose which chart library to use
enum ChartLibrary {
  flChart, // Open source, lighter
  syncfusion, // More features, commercial license needed for production
}

/// Factory method to create appropriate bar chart based on library choice
Widget createBarChart({
  required List<ChartData> data,
  required ChartLibrary library,
  String? title,
  String? xAxisTitle,
  String? yAxisTitle,
  Color barColor = Colors.blue,
  bool horizontal = false,
  bool showDataLabels = false,
  bool animate = true,
  double? maxY,
  String? tooltipText,
  ValueChanged<int>? onBarTap,
}) {
  switch (library) {
    case ChartLibrary.flChart:
      return FlBarChartWidget(
        data: data,
        title: title,
        barColor: barColor,
        showDataLabels: showDataLabels,
        animate: animate,
        maxY: maxY,
        onBarTap: onBarTap,
      );
    case ChartLibrary.syncfusion:
      return SfBarChartWidget(
        data: data,
        title: title,
        xAxisTitle: xAxisTitle,
        yAxisTitle: yAxisTitle,
        barColor: barColor,
        horizontal: horizontal,
        showDataLabels: showDataLabels,
        animate: animate,
        maxY: maxY,
        tooltipText: tooltipText,
        onBarTap: onBarTap,
      );
  }
}
