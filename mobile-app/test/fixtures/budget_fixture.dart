// Fixture data for Budget-related tests
// This file provides sample data for testing purposes

class BudgetFixture {
  // TODO: Implement budget fixture data after Budget entity is created
  // This is a placeholder until the Budget model is implemented

  static Map<String, dynamic> createBudgetData({
    String? id,
    String? name,
    double? limit,
    double? spent,
    String? category,
    DateTime? startDate,
    DateTime? endDate,
  }) {
    return {
      'id': id ?? 'budget_1',
      'name': name ?? 'Sample Budget',
      'limit': limit ?? 1000.0,
      'spent': spent ?? 250.0,
      'category': category ?? 'food',
      'startDate': startDate ?? DateTime.now(),
      'endDate': endDate ?? DateTime.now().add(Duration(days: 30)),
    };
  }
}
