import 'package:flutter/material.dart';

// ============================================
// MODEL CLASS
// ============================================

class SpendingPredictionData {
  SpendingPredictionData({
    required this.category,
    required this.currentAmount,
    required this.predictedAmount,
  });

  final String category;
  final double currentAmount;
  final double predictedAmount;
}

// ============================================
// ENUMS AND CONFIG
// ============================================

enum ChartLibrary {
  fl_chart, // Uses fl_chart (default)
  charts_flutter, // Uses charts_flutter package
  custom, // Uses custom simple chart
}

// ============================================
// MAIN WIDGET
// ============================================

class SpendingPrediction extends StatefulWidget {
  const SpendingPrediction({
    super.key,
    required this.predictions,
    this.chartLibrary = ChartLibrary.custom, // Default to custom
    this.showDetails = true,
    this.onCategorySelected,
  });

  final List<SpendingPredictionData> predictions;
  final ChartLibrary chartLibrary;
  final bool showDetails;
  final ValueChanged<String>? onCategorySelected;

  @override
  State<SpendingPrediction> createState() => _SpendingPredictionState();
}

class _SpendingPredictionState extends State<SpendingPrediction> {
  String _selectedCategory = 'All';
  late List<String> _categories;

  @override
  void initState() {
    super.initState();
    _initializeCategories();
  }

  void _initializeCategories() {
    final categorySet = widget.predictions.map((p) => p.category).toSet();
    _categories = ['All', ...categorySet];
    if (_categories.length > 1) {
      _selectedCategory = _categories[0];
    }
  }

  @override
  void didUpdateWidget(SpendingPrediction oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (widget.predictions != oldWidget.predictions) {
      _initializeCategories();
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final filteredPredictions = _getFilteredPredictions();

    return Card(
      elevation: 4,
      margin: const EdgeInsets.all(16),
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(16)),
      child: Padding(
        padding: const EdgeInsets.all(16.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // Header
            _buildHeader(theme),
            const SizedBox(height: 16),

            // Chart
            SizedBox(
              height: 200,
              child: _buildChart(filteredPredictions, theme),
            ),

            // Details
            if (widget.showDetails && filteredPredictions.isNotEmpty) ...[
              const SizedBox(height: 16),
              _buildDetailsHeader(),
              ..._buildPredictionDetails(filteredPredictions),
            ],
          ],
        ),
      ),
    );
  }

  // ============================================
  // HEADER SECTION
  // ============================================

  Widget _buildHeader(ThemeData theme) {
    return Row(
      mainAxisAlignment: MainAxisAlignment.spaceBetween,
      children: [
        Text(
          'Spending Predictions',
          style: theme.textTheme.titleMedium?.copyWith(
            fontWeight: FontWeight.bold,
          ),
        ),
        if (_categories.length > 1) _buildCategoryDropdown(),
      ],
    );
  }

  Widget _buildCategoryDropdown() {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 8),
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: Theme.of(context).colorScheme.outline),
      ),
      child: DropdownButtonHideUnderline(
        child: DropdownButton<String>(
          value: _selectedCategory,
          icon: const Icon(Icons.arrow_drop_down, size: 20),
          iconSize: 16,
          style: TextStyle(
            fontSize: 14,
            color: Theme.of(context).colorScheme.onSurface,
          ),
          onChanged: (String? newValue) {
            if (newValue != null) {
              setState(() {
                _selectedCategory = newValue;
              });
              widget.onCategorySelected?.call(newValue);
            }
          },
          items: _categories.map((String category) {
            return DropdownMenuItem<String>(
              value: category,
              child: Text(category, style: const TextStyle(fontSize: 14)),
            );
          }).toList(),
        ),
      ),
    );
  }

  // ============================================
  // CHART BUILDERS
  // ============================================

  Widget _buildChart(
    List<SpendingPredictionData> predictions,
    ThemeData theme,
  ) {
    if (predictions.isEmpty) {
      return const Center(
        child: Text('No data available', style: TextStyle(color: Colors.grey)),
      );
    }

    switch (widget.chartLibrary) {
      case ChartLibrary.charts_flutter:
        return _buildChartsFlutterChart(predictions);
      case ChartLibrary.fl_chart:
        return _buildFlChart(predictions, theme);
      case ChartLibrary.custom:
      default:
        return _buildCustomChart(predictions, theme);
    }
  }

  Widget _buildChartsFlutterChart(List<SpendingPredictionData> predictions) {
    try {
      // Dynamically import charts_flutter if needed
      // This is a placeholder - you'd need to import the package properly
      return Container(
        color: Colors.grey[100],
        child: const Center(
          child: Text(
            'charts_flutter not imported\nPlease add package: charts_flutter',
            textAlign: TextAlign.center,
            style: TextStyle(color: Colors.grey),
          ),
        ),
      );
    } catch (e) {
      return _buildCustomChart(predictions, Theme.of(context));
    }
  }

  Widget _buildFlChart(
    List<SpendingPredictionData> predictions,
    ThemeData theme,
  ) {
    try {
      // Dynamically import fl_chart if needed
      // This is a placeholder - you'd need to import the package properly
      return Container(
        color: Colors.grey[100],
        child: const Center(
          child: Text(
            'fl_chart not imported\nPlease add package: fl_chart',
            textAlign: TextAlign.center,
            style: TextStyle(color: Colors.grey),
          ),
        ),
      );
    } catch (e) {
      return _buildCustomChart(predictions, theme);
    }
  }

  Widget _buildCustomChart(
    List<SpendingPredictionData> predictions,
    ThemeData theme,
  ) {
    final maxAmount = _getMaxAmount(predictions);

    return Column(
      children: [
        // Legend
        _buildLegend(),
        const SizedBox(height: 16),

        // Chart bars
        Expanded(
          child: Row(
            crossAxisAlignment: CrossAxisAlignment.end,
            mainAxisAlignment: MainAxisAlignment.spaceEvenly,
            children: predictions.map((prediction) {
              return Expanded(
                child: Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 4.0),
                  child: Column(
                    mainAxisAlignment: MainAxisAlignment.end,
                    children: [
                      // Bar container
                      Expanded(
                        child: Row(
                          crossAxisAlignment: CrossAxisAlignment.end,
                          children: [
                            // Current bar
                            Expanded(
                              child: Container(
                                height:
                                    (prediction.currentAmount / maxAmount) *
                                    100,
                                decoration: BoxDecoration(
                                  color: Colors.grey[400],
                                  borderRadius: const BorderRadius.only(
                                    topLeft: Radius.circular(4),
                                    topRight: Radius.circular(4),
                                  ),
                                ),
                                child: Tooltip(
                                  message:
                                      'Current: \$${prediction.currentAmount.toStringAsFixed(0)}',
                                  child: Container(),
                                ),
                              ),
                            ),
                            const SizedBox(width: 2),

                            // Predicted bar
                            Expanded(
                              child: Container(
                                height:
                                    (prediction.predictedAmount / maxAmount) *
                                    100,
                                decoration: BoxDecoration(
                                  color: theme.colorScheme.primary,
                                  borderRadius: const BorderRadius.only(
                                    topLeft: Radius.circular(4),
                                    topRight: Radius.circular(4),
                                  ),
                                ),
                                child: Tooltip(
                                  message:
                                      'Predicted: \$${prediction.predictedAmount.toStringAsFixed(0)}',
                                  child: Container(),
                                ),
                              ),
                            ),
                          ],
                        ),
                      ),

                      const SizedBox(height: 8),

                      // Category label
                      Text(
                        _getCategoryAbbreviation(prediction.category),
                        style: TextStyle(
                          fontSize: 10,
                          color: theme.colorScheme.onSurface.withOpacity(0.7),
                        ),
                        textAlign: TextAlign.center,
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                      ),
                    ],
                  ),
                ),
              );
            }).toList(),
          ),
        ),
      ],
    );
  }

  Widget _buildLegend() {
    final theme = Theme.of(context);

    return Row(
      mainAxisAlignment: MainAxisAlignment.center,
      children: [
        _buildLegendItem(Colors.grey[400]!, 'Current'),
        const SizedBox(width: 16),
        _buildLegendItem(theme.colorScheme.primary, 'Predicted'),
      ],
    );
  }

  Widget _buildLegendItem(Color color, String label) {
    return Row(
      children: [
        Container(
          width: 12,
          height: 12,
          decoration: BoxDecoration(
            color: color,
            borderRadius: BorderRadius.circular(2),
          ),
        ),
        const SizedBox(width: 6),
        Text(
          label,
          style: const TextStyle(fontSize: 12, fontWeight: FontWeight.w500),
        ),
      ],
    );
  }

  // ============================================
  // DETAILS SECTION
  // ============================================

  Widget _buildDetailsHeader() {
    return Column(
      children: [
        Padding(
          padding: const EdgeInsets.symmetric(vertical: 8.0),
          child: Row(
            children: [
              const Expanded(
                flex: 2,
                child: Text(
                  'Category',
                  style: TextStyle(fontWeight: FontWeight.bold, fontSize: 12),
                ),
              ),
              const Expanded(
                child: Text(
                  'Current',
                  textAlign: TextAlign.right,
                  style: TextStyle(fontWeight: FontWeight.bold, fontSize: 12),
                ),
              ),
              const Expanded(
                child: Text(
                  'Predicted',
                  textAlign: TextAlign.right,
                  style: TextStyle(fontWeight: FontWeight.bold, fontSize: 12),
                ),
              ),
              const Expanded(
                child: Text(
                  'Change',
                  textAlign: TextAlign.right,
                  style: TextStyle(fontWeight: FontWeight.bold, fontSize: 12),
                ),
              ),
            ],
          ),
        ),
        Divider(
          height: 1,
          thickness: 1,
          color: Theme.of(context).colorScheme.outline.withOpacity(0.1),
        ),
      ],
    );
  }

  List<Widget> _buildPredictionDetails(
    List<SpendingPredictionData> predictions,
  ) {
    return predictions.map((prediction) {
      final increase = prediction.predictedAmount - prediction.currentAmount;
      final percentage = prediction.currentAmount > 0
          ? (increase / prediction.currentAmount * 100)
          : 0;
      final isIncrease = increase > 0;
      final color = isIncrease
          ? Theme.of(context).colorScheme.error
          : Theme.of(context).colorScheme.primary;

      return Padding(
        padding: const EdgeInsets.symmetric(vertical: 12.0),
        child: Row(
          children: [
            Expanded(
              flex: 2,
              child: Text(
                prediction.category,
                style: const TextStyle(fontWeight: FontWeight.w500),
              ),
            ),
            Expanded(
              child: Text(
                '\$${prediction.currentAmount.toStringAsFixed(0)}',
                textAlign: TextAlign.right,
              ),
            ),
            Expanded(
              child: Text(
                '\$${prediction.predictedAmount.toStringAsFixed(0)}',
                textAlign: TextAlign.right,
                style: TextStyle(color: color, fontWeight: FontWeight.w600),
              ),
            ),
            Expanded(
              child: Text(
                '${isIncrease ? '+' : ''}${percentage.toStringAsFixed(1)}%',
                textAlign: TextAlign.right,
                style: TextStyle(color: color, fontWeight: FontWeight.bold),
              ),
            ),
          ],
        ),
      );
    }).toList();
  }

  // ============================================
  // HELPER METHODS
  // ============================================

  List<SpendingPredictionData> _getFilteredPredictions() {
    return _selectedCategory == 'All'
        ? widget.predictions
        : widget.predictions
              .where((p) => p.category == _selectedCategory)
              .toList();
  }

  double _getMaxAmount(List<SpendingPredictionData> predictions) {
    if (predictions.isEmpty) return 1.0;

    double maxAmount = 0;
    for (final prediction in predictions) {
      final maxForPrediction =
          prediction.predictedAmount > prediction.currentAmount
          ? prediction.predictedAmount
          : prediction.currentAmount;
      if (maxForPrediction > maxAmount) {
        maxAmount = maxForPrediction;
      }
    }

    // Add 10% padding for visual appeal
    return maxAmount * 1.1;
  }

  String _getCategoryAbbreviation(String category) {
    if (category.length <= 8) return category;

    final words = category.split(' ');
    if (words.length > 1) {
      // Get first letter of each word
      final abbreviation = words
          .where((word) => word.isNotEmpty)
          .map((word) => word[0].toUpperCase())
          .join();
      return abbreviation.length <= 4
          ? abbreviation
          : abbreviation.substring(0, 4);
    }

    // Return first 4-5 characters for single words
    return category.length <= 5 ? category : '${category.substring(0, 5)}...';
  }
}

// ============================================
// UTILITY FUNCTIONS
// ============================================

/// Helper function to calculate summary statistics
class SpendingPredictionSummary {
  final double totalCurrent;
  final double totalPredicted;
  final double totalChange;
  final double averageChangePercentage;

  SpendingPredictionSummary({
    required this.totalCurrent,
    required this.totalPredicted,
    required this.totalChange,
    required this.averageChangePercentage,
  });
}

SpendingPredictionSummary calculatePredictionSummary(
  List<SpendingPredictionData> predictions,
) {
  if (predictions.isEmpty) {
    return SpendingPredictionSummary(
      totalCurrent: 0,
      totalPredicted: 0,
      totalChange: 0,
      averageChangePercentage: 0,
    );
  }

  final totalCurrent = predictions.fold<double>(
    0,
    (sum, prediction) => sum + prediction.currentAmount,
  );

  final totalPredicted = predictions.fold<double>(
    0,
    (sum, prediction) => sum + prediction.predictedAmount,
  );

  final totalChange = totalPredicted - totalCurrent;

  final averageChangePercentage =
      predictions.fold<double>(0, (sum, prediction) {
        final change = prediction.predictedAmount - prediction.currentAmount;
        final percentage = prediction.currentAmount > 0
            ? (change / prediction.currentAmount * 100)
            : 0;
        return sum + percentage;
      }) /
      predictions.length;

  return SpendingPredictionSummary(
    totalCurrent: totalCurrent,
    totalPredicted: totalPredicted,
    totalChange: totalChange,
    averageChangePercentage: averageChangePercentage,
  );
}
