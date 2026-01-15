import 'package:flutter/material.dart';
import 'package:syncfusion_flutter_charts/charts.dart';
import 'package:intl/intl.dart';

class TrendChartWidget extends StatelessWidget {

  const TrendChartWidget({
    super.key,
    required this.data,
    this.title,
    this.xAxisTitle,
    this.yAxisTitle,
    this.lineColor = Colors.blue,
    this.trendLineColor = Colors.red,
    this.showTrendLine = true,
    this.showForecast = false,
    this.forecastData,
    this.animate = true,
    this.minY,
    this.maxY,
  });
  final List<TrendData> data;
  final String? title;
  final String? xAxisTitle;
  final String? yAxisTitle;
  final Color lineColor;
  final Color trendLineColor;
  final bool showTrendLine;
  final bool showForecast;
  final List<TrendData>? forecastData;
  final bool animate;
  final double? minY;
  final double? maxY;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final allData = showForecast && forecastData != null
        ? [...data, ...forecastData!]
        : data;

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
              primaryXAxis: DateTimeAxis(
                title: AxisTitle(text: xAxisTitle ?? ''), // Fixed
                majorGridLines: const MajorGridLines(width: 0),
                labelStyle: TextStyle(
                  fontSize: 10,
                  color: theme.colorScheme.onSurface.withOpacity(0.6),
                ),
                axisLine: const AxisLine(width: 0),
                dateFormat: _getDateFormat(allData), // Fixed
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
                ..._buildSeries(allData),
              ],
              tooltipBehavior: TooltipBehavior(
                enable: true,
                format: 'point.x : point.y',
              ),
            ),
          ),
        ],
      ),
    );
  }

  List<LineSeries<TrendData, DateTime>> _buildSeries(List<TrendData> allData) {
    final series = <LineSeries<TrendData, DateTime>>[
      LineSeries<TrendData, DateTime>(
        name: 'Actual',
        dataSource: data,
        xValueMapper: (TrendData data, _) => data.date,
        yValueMapper: (TrendData data, _) => data.value,
        color: lineColor,
        width: 2,
        markerSettings: MarkerSettings(
          isVisible: true,
          shape: DataMarkerType.circle,
          borderWidth: 2,
          borderColor: lineColor,
          color: Colors.white,
        ),
        animationDuration: animate ? 1000 : 0,
      ),
    ];

    if (showTrendLine) {
      series.add(
        LineSeries<TrendData, DateTime>(
          name: 'Trend',
          dataSource: _calculateTrendLine(data),
          xValueMapper: (TrendData data, _) => data.date,
          yValueMapper: (TrendData data, _) => data.value,
          color: trendLineColor,
          width: 2,
          dashArray: [5, 5],
          animationDuration: animate ? 1000 : 0,
        ),
      );
    }

    if (showForecast && forecastData != null && forecastData!.isNotEmpty) {
      series.add(
        LineSeries<TrendData, DateTime>(
          name: 'Forecast',
          dataSource: forecastData!,
          xValueMapper: (TrendData data, _) => data.date,
          yValueMapper: (TrendData data, _) => data.value,
          color: Colors.orange,
          width: 2,
          dashArray: [3, 3],
          animationDuration: animate ? 1000 : 0,
        ),
      );
    }

    return series;
  }

  List<TrendData> _calculateTrendLine(List<TrendData> data) {
    if (data.length < 2) return data;

    // Simple linear regression
    final n = data.length;
    double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;

    for (int i = 0; i < n; i++) {
      final x = i.toDouble();
      final y = data[i].value;
      sumX += x;
      sumY += y;
      sumXY += x * y;
      sumX2 += x * x;
    }

    final slope = (n * sumXY - sumX * sumY) / (n * sumX2 - sumX * sumX);
    final intercept = (sumY - slope * sumX) / n;

    return List.generate(n, (i) {
      final date = data[i].date;
      final trendValue = intercept + slope * i;
      return TrendData(date, trendValue);
    });
  }

  DateFormat? _getDateFormat(List<TrendData> data) {
    // Fixed return type
    if (data.isEmpty) return null;

    final firstDate = data.first.date;
    final lastDate = data.last.date;
    final diff = lastDate.difference(firstDate).inDays;

    if (diff <= 7) {
      return DateFormat('dd/MM');
    } else if (diff <= 31) {
      return DateFormat('dd/MM');
    } else if (diff <= 365) {
      return DateFormat('MMM yy');
    } else {
      return DateFormat('yyyy');
    }
  }

  NumberFormat? _getNumberFormat() {
    // Fixed return type
    if (maxY != null && maxY! >= 1000) {
      return NumberFormat.compact();
    }
    return null;
  }
}

class TrendData {

  TrendData(this.date, this.value);
  final DateTime date;
  final double value;
}

class SpendingTrendChart extends StatelessWidget {

  const SpendingTrendChart({
    super.key,
    required this.spendingData,
    this.title,
    this.showForecast = false,
    this.forecastData,
  });
  final List<TrendData> spendingData;
  final String? title;
  final bool showForecast;
  final List<TrendData>? forecastData;

  @override
  Widget build(BuildContext context) {
    return TrendChartWidget(
      title: title ?? 'Spending Trend',
      xAxisTitle: 'Date',
      yAxisTitle: 'Amount (\$)',
      data: spendingData,
      lineColor: Theme.of(context).colorScheme.primary,
      trendLineColor: Colors.red,
      showTrendLine: true,
      showForecast: showForecast,
      forecastData: forecastData,
    );
  }
}

class IncomeTrendChart extends StatelessWidget {

  const IncomeTrendChart({super.key, required this.incomeData, this.title});
  final List<TrendData> incomeData;
  final String? title;

  @override
  Widget build(BuildContext context) {
    return TrendChartWidget(
      title: title ?? 'Income Trend',
      xAxisTitle: 'Date',
      yAxisTitle: 'Amount (\$)',
      data: incomeData,
      lineColor: Colors.green,
      trendLineColor: Colors.blue,
      showTrendLine: true,
    );
  }
}

class SavingsTrendChart extends StatelessWidget {

  const SavingsTrendChart({super.key, required this.savingsData, this.title});
  final List<TrendData> savingsData;
  final String? title;

  @override
  Widget build(BuildContext context) {
    return TrendChartWidget(
      title: title ?? 'Savings Trend',
      xAxisTitle: 'Date',
      yAxisTitle: 'Amount (\$)',
      data: savingsData,
      lineColor: Colors.teal,
      trendLineColor: Colors.purple,
      showTrendLine: true,
    );
  }
}

class PredictionChart extends StatelessWidget {

  const PredictionChart({
    super.key,
    required this.historicalData,
    required this.predictedData,
    this.title,
    this.confidenceLevel = 0.95,
  });
  final List<TrendData> historicalData;
  final List<TrendData> predictedData;
  final String? title;
  final double confidenceLevel;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final allData = [...historicalData, ...predictedData];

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
              primaryXAxis: DateTimeAxis(
                title: const AxisTitle(text: ''), // Fixed
                majorGridLines: const MajorGridLines(width: 0),
                labelStyle: TextStyle(
                  fontSize: 10,
                  color: theme.colorScheme.onSurface.withOpacity(0.6),
                ),
                axisLine: const AxisLine(width: 0),
                dateFormat: _getDateFormat(allData), // Fixed
              ),
              primaryYAxis: NumericAxis(
                title: const AxisTitle(text: ''), // Fixed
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
                // Fixed type (line 366)
                LineSeries<TrendData, DateTime>(
                  name: 'Historical',
                  dataSource: historicalData,
                  xValueMapper: (TrendData data, _) => data.date,
                  yValueMapper: (TrendData data, _) => data.value,
                  color: Colors.blue,
                  width: 2,
                  animationDuration: 1000,
                ),
                LineSeries<TrendData, DateTime>(
                  name: 'Prediction',
                  dataSource: predictedData,
                  xValueMapper: (TrendData data, _) => data.date,
                  yValueMapper: (TrendData data, _) => data.value,
                  color: Colors.orange,
                  width: 2,
                  dashArray: [5, 5],
                  animationDuration: 1000,
                ),
              ],
              annotations: <CartesianChartAnnotation>[
                CartesianChartAnnotation(
                  coordinateUnit: CoordinateUnit.point,
                  x: predictedData.first.date,
                  y: predictedData.first.value,
                  widget: Container(
                    padding: const EdgeInsets.all(4),
                    decoration: BoxDecoration(
                      color: theme.colorScheme.surface,
                      borderRadius: BorderRadius.circular(4),
                      border: Border.all(color: Colors.orange, width: 1),
                    ),
                    child: Text(
                      '${(confidenceLevel * 100).toStringAsFixed(0)}% confidence',
                      style: const TextStyle(fontSize: 10, color: Colors.orange),
                    ),
                  ),
                ),
              ],
              tooltipBehavior: TooltipBehavior(
                enable: true,
                format: 'point.x : point.y',
              ),
            ),
          ),
          const SizedBox(height: 8),
          Text(
            'Confidence: ${(confidenceLevel * 100).toStringAsFixed(0)}%',
            style: TextStyle(
              fontSize: 12,
              color: theme.colorScheme.onSurface.withOpacity(0.6),
            ),
          ),
        ],
      ),
    );
  }

  DateFormat? _getDateFormat(List<TrendData> data) {
    if (data.isEmpty) return null;

    final firstDate = data.first.date;
    final lastDate = data.last.date;
    final diff = lastDate.difference(firstDate).inDays;

    if (diff <= 7) {
      return DateFormat('dd/MM');
    } else if (diff <= 31) {
      return DateFormat('dd/MM');
    } else if (diff <= 365) {
      return DateFormat('MMM yy');
    } else {
      return DateFormat('yyyy');
    }
  }
}