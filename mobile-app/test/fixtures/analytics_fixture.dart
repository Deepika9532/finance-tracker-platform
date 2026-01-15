// Fixture data for Analytics-related tests
// This file provides sample data for testing purposes

class AnalyticsFixture {
  // TODO: Implement analytics fixture data after Analytics entity is created
  // This is a placeholder until the Analytics model is implemented

  static Map<String, dynamic> createAnalyticsData({
    double? totalIncome,
    double? totalExpenses,
    double? netBalance,
    Map<String, double>? categoryBreakdown,
    List<Map<String, dynamic>>? monthlyData,
  }) {
    return {
      'totalIncome': totalIncome ?? 5000.0,
      'totalExpenses': totalExpenses ?? 3000.0,
      'netBalance': netBalance ?? 2000.0,
      'categoryBreakdown':
          categoryBreakdown ??
          {
            'food': 800.0,
            'transport': 400.0,
            'entertainment': 300.0,
            'utilities': 500.0,
          },
      'monthlyData':
          monthlyData ??
          [
            {'month': 'January 2024', 'income': 5000.0, 'expenses': 3000.0},
            {'month': 'February 2024', 'income': 5200.0, 'expenses': 3100.0},
          ],
    };
  }
}
