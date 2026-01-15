import 'package:flutter/material.dart';
import 'package:syncfusion_flutter_charts/charts.dart';
import 'package:intl/intl.dart';

class LineChartWidget extends StatelessWidget {

  const LineChartWidget({
    super.key,
    required this.data,
    this.title,
    this.xAxisTitle,
    this.yAxisTitle,
    this.lineColor = Colors.blue,
    this.areaColor = Colors.blue,
    this.showGridLines = true,
    this.showDataPoints = true,
    this.animate = true,
    this.minY,
    this.maxY,
    this.tooltipText,
    this.onPointTap,
  });
  final List<ChartData> data;
  final String? title;
  final String? xAxisTitle;
  final String? yAxisTitle;
  final Color lineColor;
  final Color areaColor;
  final bool showGridLines;
  final bool showDataPoints;
  final bool animate;
  final double? minY;
  final double? maxY;
  final String? tooltipText;
  final ValueChanged<int>? onPointTap;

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
              primaryXAxis: CategoryAxis(
                title: AxisTitle(text: xAxisTitle ?? ''), // Fixed
                majorGridLines: const MajorGridLines(width: 0),
                labelStyle: TextStyle(
                  fontSize: 10,
                  color: theme.colorScheme.onSurface.withOpacity(0.6),
                ),
                axisLine: const AxisLine(width: 0),
              ),
              primaryYAxis: NumericAxis(
                title: AxisTitle(text: yAxisTitle ?? ''), // Fixed
                minimum: minY,
                maximum: maxY,
                numberFormat: _getNumberFormat(), // Fixed
                majorGridLines: showGridLines
                    ? MajorGridLines(
                  width: 1,
                  color: theme.colorScheme.outline.withOpacity(0.1),
                )
                    : const MajorGridLines(width: 0),
                axisLine: const AxisLine(width: 0),
                majorTickLines: const MajorTickLines(size: 0),
                labelStyle: TextStyle(
                  fontSize: 10,
                  color: theme.colorScheme.onSurface.withOpacity(0.6),
                ),
              ),
              series: <CartesianSeries<dynamic, dynamic>>[
                // Fixed type
                LineSeries<ChartData, String>(
                  dataSource: data,
                  xValueMapper: (ChartData data, _) => data.x,
                  yValueMapper: (ChartData data, _) => data.y,
                  color: lineColor,
                  width: 2,
                  markerSettings: MarkerSettings(
                    isVisible: showDataPoints,
                    shape: DataMarkerType.circle,
                    borderWidth: 2,
                    borderColor: lineColor,
                    color: theme.colorScheme.surface,
                  ),
                  dataLabelSettings: const DataLabelSettings(isVisible: false),
                  enableTooltip: true,
                  animationDuration: animate ? 1000 : 0,
                  onPointTap: onPointTap != null
                      ? (ChartPointDetails details) {
                    onPointTap!(details.pointIndex!);
                  }
                      : null,
                ),
                AreaSeries<ChartData, String>(
                  dataSource: data,
                  xValueMapper: (ChartData data, _) => data.x,
                  yValueMapper: (ChartData data, _) => data.y,
                  color: areaColor.withOpacity(0.1),
                  borderColor: Colors.transparent,
                  animationDuration: animate ? 1000 : 0,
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

  NumberFormat? _getNumberFormat() {
    // Fixed return type
    if (maxY != null && maxY! >= 1000) {
      return NumberFormat.compact(); // or NumberFormat('#,##0K')
    }
    return null;
  }
}

class MultiLineChartWidget extends StatelessWidget {

  const MultiLineChartWidget({
    super.key,
    required this.seriesList,
    this.title,
    this.xAxisTitle,
    this.yAxisTitle,
    this.showLegend = true,
    this.animate = true,
    this.minY,
    this.maxY,
    this.colors = const [
      Colors.blue,
      Colors.green,
      Colors.red,
      Colors.orange,
      Colors.purple,
    ],
  });
  final List<ChartSeriesData> seriesList;
  final String? title;
  final String? xAxisTitle;
  final String? yAxisTitle;
  final bool showLegend;
  final bool animate;
  final double? minY;
  final double? maxY;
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
            height: 200,
            child: SfCartesianChart(
              plotAreaBorderWidth: 0,
              margin: EdgeInsets.zero,
              primaryXAxis: CategoryAxis(
                title: AxisTitle(text: xAxisTitle ?? ''), // Fixed
                majorGridLines: const MajorGridLines(width: 0),
                labelStyle: TextStyle(
                  fontSize: 10,
                  color: theme.colorScheme.onSurface.withOpacity(0.6),
                ),
                axisLine: const AxisLine(width: 0),
              ),
              primaryYAxis: NumericAxis(
                title: AxisTitle(text: yAxisTitle ?? ''), // Fixed
                minimum: minY,
                maximum: maxY,
                numberFormat: _getNumberFormat(), // Fixed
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
              series: <CartesianSeries<dynamic, dynamic>>[
                // Fixed type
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

  List<LineSeries<ChartData, String>> _buildSeries() {
    return seriesList
        .asMap()
        .map((index, series) {
      final color = index < colors.length ? colors[index] : Colors.blue;

      return MapEntry(
        index,
        LineSeries<ChartData, String>(
          name: series.name,
          dataSource: series.data,
          xValueMapper: (ChartData data, _) => data.x,
          yValueMapper: (ChartData data, _) => data.y,
          color: color,
          width: 2,
          markerSettings: MarkerSettings(
            isVisible: true,
            shape: DataMarkerType.circle,
            borderWidth: 2,
            borderColor: color,
            color: Colors.white,
          ),
          animationDuration: animate ? 1000 : 0,
        ),
      );
    })
        .values
        .toList();
  }

  NumberFormat? _getNumberFormat() {
    // Fixed return type
    if (maxY != null && maxY! >= 1000) {
      return NumberFormat.compact(); // or NumberFormat('#,##0K')
    }
    return null;
  }
}

class ChartData {

  ChartData(this.x, this.y);
  final String x;
  final double y;
}

class ChartSeriesData {

  ChartSeriesData(this.name, this.data);
  final String name;
  final List<ChartData> data;
}

class SpendingTrendChart extends StatelessWidget {

  const SpendingTrendChart({
    super.key,
    required this.incomeData,
    required this.expenseData,
    this.title,
    required this.dateRange,
  });
  final List<ChartData> incomeData;
  final List<ChartData> expenseData;
  final String? title;
  final DateTimeRange dateRange;

  @override
  Widget build(BuildContext context) {
    return MultiLineChartWidget(
      title: title ?? 'Income vs Expenses',
      xAxisTitle: 'Date',
      yAxisTitle: 'Amount (\$)',
      seriesList: [
        ChartSeriesData('Income', incomeData),
        ChartSeriesData('Expenses', expenseData),
      ],
      colors: [Colors.green, Colors.red],
    );
  }
}

class MonthlyTrendChart extends StatelessWidget {

  const MonthlyTrendChart({
    super.key,
    required this.monthlyData,
    required this.year,
  });
  final List<ChartData> monthlyData;
  final String year;

  @override
  Widget build(BuildContext context) {
    return LineChartWidget(
      title: 'Monthly Spending - $year',
      xAxisTitle: 'Month',
      yAxisTitle: 'Amount (\$)',
      data: monthlyData,
      lineColor: Theme.of(context).colorScheme.primary,
      areaColor: Theme.of(context).colorScheme.primary,
      showDataPoints: true,
    );
  }
}