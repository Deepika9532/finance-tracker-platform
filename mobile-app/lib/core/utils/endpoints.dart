// endpoints.dart
class Endpoints {
  static const String baseUrl = 'https://api.example.com/v1';

  // Auth endpoints
  static const String login = '/auth/login';
  static const String register = '/auth/register';
  static const String refreshToken = '/auth/refresh';

  // User endpoints
  static const String getUser = '/user';
  static const String updateUser = '/user/update';

  // Transaction endpoints
  static const String getTransactions = '/transactions';
  static const String createTransaction = '/transactions';
  static const String updateTransaction = '/transactions/{id}';
  static const String deleteTransaction = '/transactions/{id}';

  // Budget endpoints
  static const String getBudgets = '/budgets';
  static const String createBudget = '/budgets';
  static const String updateBudget = '/budgets/{id}';
  static const String deleteBudget = '/budgets/{id}';
}
