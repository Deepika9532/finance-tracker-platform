import 'package:flutter/material.dart';

// ============================================
// MODEL CLASSES
// ============================================

enum ForecastType { expense, income, saving, investment }

enum TrendDirection { up, down }

class Trend {
  Trend({
    required this.direction,
    required this.value,
    required this.description,
  });

  final TrendDirection direction;
  final double value;
  final String description;
}

class Forecast {
  Forecast({
    required this.type,
    required this.title,
    required this.description,
    required this.value,
    required this.subtitle,
    required this.dateRange,
    this.trend,
  });

  final ForecastType type;
  final String title;
  final String description;
  final double value;
  final String subtitle;
  final String dateRange;
  final Trend? trend;
}

// ============================================
// CONFIGURATION CLASS
// ============================================

class _ForecastConfig {
  _ForecastConfig({
    required this.icon,
    required this.label,
    required this.color,
    required this.gradient,
  });

  final IconData icon;
  final String label;
  final Color color;
  final LinearGradient gradient;
}

// ============================================
// FORECAST CARD WIDGET
// ============================================

class ForecastCard extends StatelessWidget {
  const ForecastCard({
    super.key,
    required this.forecast,
    required this.index,
    required this.total,
    this.onTap,
    this.showProgressIndicator = true,
  });

  final Forecast forecast;
  final int index;
  final int total;
  final VoidCallback? onTap;
  final bool showProgressIndicator;

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: onTap,
      child: Card(
        elevation: 4,
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(16)),
        margin: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
        child: Container(
          padding: const EdgeInsets.all(20),
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(16),
            gradient: _getForecastConfig(forecast.type).gradient,
          ),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              // Header with badge and progress
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  _buildTypeBadge(forecast.type),
                  if (showProgressIndicator) _buildProgressIndicator(),
                ],
              ),

              const SizedBox(height: 16),

              // Title
              Text(
                forecast.title,
                style: const TextStyle(
                  fontSize: 20,
                  fontWeight: FontWeight.bold,
                  color: Colors.white,
                ),
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
              ),

              const SizedBox(height: 8),

              // Description
              Text(
                forecast.description,
                style: const TextStyle(color: Colors.white70, fontSize: 14),
                maxLines: 2,
                overflow: TextOverflow.ellipsis,
              ),

              const SizedBox(height: 20),

              // Value and date indicators
              Row(
                children: [
                  _buildValueIndicator(forecast),
                  const Spacer(),
                  _buildDateIndicator(forecast),
                ],
              ),

              const SizedBox(height: 12),

              // Trend indicator (if available)
              if (forecast.trend != null) _buildTrendIndicator(forecast.trend!),
            ],
          ),
        ),
      ),
    );
  }

  // ============================================
  // HELPER WIDGETS
  // ============================================

  Widget _buildTypeBadge(ForecastType type) {
    final config = _getForecastConfig(type);
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 6),
      decoration: BoxDecoration(
        color: config.color.withOpacity(0.3),
        borderRadius: BorderRadius.circular(20),
      ),
      child: Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          Icon(config.icon, size: 14, color: Colors.white),
          const SizedBox(width: 4),
          Text(
            config.label,
            style: const TextStyle(
              color: Colors.white,
              fontSize: 12,
              fontWeight: FontWeight.bold,
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildProgressIndicator() {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 4),
      decoration: BoxDecoration(
        color: Colors.white.withOpacity(0.2),
        borderRadius: BorderRadius.circular(12),
      ),
      child: Text(
        '${index + 1}/$total',
        style: const TextStyle(color: Colors.white70, fontSize: 12),
      ),
    );
  }

  Widget _buildValueIndicator(Forecast forecast) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        // Main value
        Text(
          '\$${forecast.value.toStringAsFixed(2)}',
          style: const TextStyle(
            fontSize: 28,
            fontWeight: FontWeight.bold,
            color: Colors.white,
          ),
        ),
        const SizedBox(height: 4),
        // Subtitle
        Text(
          forecast.subtitle,
          style: const TextStyle(color: Colors.white70, fontSize: 12),
        ),
      ],
    );
  }

  Widget _buildDateIndicator(Forecast forecast) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.end,
      children: [
        Row(
          mainAxisSize: MainAxisSize.min,
          children: [
            const Icon(Icons.calendar_today, size: 16, color: Colors.white70),
            const SizedBox(width: 4),
            Text(
              forecast.dateRange,
              style: const TextStyle(color: Colors.white70, fontSize: 12),
            ),
          ],
        ),
      ],
    );
  }

  Widget _buildTrendIndicator(Trend trend) {
    final isPositive = trend.direction == TrendDirection.up;
    final icon = isPositive ? Icons.trending_up : Icons.trending_down;
    final color = isPositive ? Colors.green : Colors.red;
    final sign = isPositive ? '+' : '';
    final percentage = (trend.value * 100).toStringAsFixed(1);

    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
      decoration: BoxDecoration(
        color: Colors.white.withOpacity(0.1),
        borderRadius: BorderRadius.circular(8),
      ),
      child: Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          Icon(icon, size: 16, color: color),
          const SizedBox(width: 6),
          Text(
            '$sign${percentage}%',
            style: TextStyle(
              color: color,
              fontWeight: FontWeight.bold,
              fontSize: 13,
            ),
          ),
          const SizedBox(width: 6),
          Text(
            trend.description,
            style: const TextStyle(color: Colors.white70, fontSize: 12),
          ),
        ],
      ),
    );
  }

  // ============================================
  // CONFIGURATION GETTERS
  // ============================================

  _ForecastConfig _getForecastConfig(ForecastType type) {
    switch (type) {
      case ForecastType.expense:
        return _ForecastConfig(
          icon: Icons.arrow_upward,
          label: 'Expense',
          color: Colors.red,
          gradient: const LinearGradient(
            begin: Alignment.topLeft,
            end: Alignment.bottomRight,
            colors: [Color(0xFFEF5350), Color(0xFFE53935)],
          ),
        );
      case ForecastType.income:
        return _ForecastConfig(
          icon: Icons.arrow_downward,
          label: 'Income',
          color: Colors.green,
          gradient: const LinearGradient(
            begin: Alignment.topLeft,
            end: Alignment.bottomRight,
            colors: [Color(0xFF4CAF50), Color(0xFF388E3C)],
          ),
        );
      case ForecastType.saving:
        return _ForecastConfig(
          icon: Icons.account_balance,
          label: 'Saving',
          color: Colors.blue,
          gradient: const LinearGradient(
            begin: Alignment.topLeft,
            end: Alignment.bottomRight,
            colors: [Color(0xFF29B6F6), Color(0xFF0288D1)],
          ),
        );
      case ForecastType.investment:
        return _ForecastConfig(
          icon: Icons.trending_up,
          label: 'Investment',
          color: Colors.purple,
          gradient: const LinearGradient(
            begin: Alignment.topLeft,
            end: Alignment.bottomRight,
            colors: [Color(0xFFAB47BC), Color(0xFF8E24AA)],
          ),
        );
    }
  }
}

// ============================================
// FORECAST CARD LIST (OPTIONAL)
// ============================================

class ForecastCardList extends StatelessWidget {
  const ForecastCardList({
    super.key,
    required this.forecasts,
    this.onCardTap,
    this.showProgressIndicator = true,
  });

  final List<Forecast> forecasts;
  final ValueChanged<int>? onCardTap;
  final bool showProgressIndicator;

  @override
  Widget build(BuildContext context) {
    if (forecasts.isEmpty) {
      return const Center(
        child: Text(
          'No forecasts available',
          style: TextStyle(color: Colors.grey),
        ),
      );
    }

    return ListView.builder(
      shrinkWrap: true,
      physics: const NeverScrollableScrollPhysics(),
      itemCount: forecasts.length,
      itemBuilder: (context, index) {
        final forecast = forecasts[index];
        return ForecastCard(
          forecast: forecast,
          index: index,
          total: forecasts.length,
          onTap: () => onCardTap?.call(index),
          showProgressIndicator: showProgressIndicator,
        );
      },
    );
  }
}

// ============================================
// FORECAST CARD GRID (OPTIONAL)
// ============================================

class ForecastCardGrid extends StatelessWidget {
  const ForecastCardGrid({
    super.key,
    required this.forecasts,
    this.crossAxisCount = 2,
    this.childAspectRatio = 1.5,
    this.onCardTap,
  });

  final List<Forecast> forecasts;
  final int crossAxisCount;
  final double childAspectRatio;
  final ValueChanged<int>? onCardTap;

  @override
  Widget build(BuildContext context) {
    if (forecasts.isEmpty) {
      return const Center(
        child: Text(
          'No forecasts available',
          style: TextStyle(color: Colors.grey),
        ),
      );
    }

    return GridView.builder(
      shrinkWrap: true,
      physics: const NeverScrollableScrollPhysics(),
      gridDelegate: SliverGridDelegateWithFixedCrossAxisCount(
        crossAxisCount: crossAxisCount,
        childAspectRatio: childAspectRatio,
        crossAxisSpacing: 12,
        mainAxisSpacing: 12,
      ),
      itemCount: forecasts.length,
      itemBuilder: (context, index) {
        final forecast = forecasts[index];
        return ForecastCard(
          forecast: forecast,
          index: index,
          total: forecasts.length,
          onTap: () => onCardTap?.call(index),
          showProgressIndicator: false, // Typically hidden in grid view
        );
      },
    );
  }
}
