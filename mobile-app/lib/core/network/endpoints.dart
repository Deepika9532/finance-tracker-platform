// endpoints.dart
class Endpoints {
  // Base URLs
  static const String baseUrl = 'https://api.example.com/v1';
  static const String stagingBaseUrl = 'https://staging-api.example.com/v1';
  static const String localBaseUrl = 'http://localhost:3000/v1';

  // Authentication
  static const String login = '/auth/login';
  static const String register = '/auth/register';
  static const String logout = '/auth/logout';
  static const String refreshToken = '/auth/refresh';
  static const String forgotPassword = '/auth/forgot-password';
  static const String resetPassword = '/auth/reset-password';
  static const String verifyEmail = '/auth/verify-email';

  // User Management
  static const String userProfile = '/users/profile';
  static const String updateProfile = '/users/profile';
  static const String changePassword = '/users/change-password';
  static const String deleteAccount = '/users/account';
  static const String uploadAvatar = '/users/avatar';

  // Transactions
  static const String transactions = '/transactions';
  static String transaction(String id) => '/transactions/$id';
  static const String createTransaction = '/transactions';
  static String updateTransaction(String id) => '/transactions/$id';
  static String deleteTransaction(String id) => '/transactions/$id';
  static const String transactionSummary = '/transactions/summary';
  static const String transactionCategories = '/transactions/categories';

  // Categories
  static const String categories = '/categories';
  static String category(String id) => '/categories/$id';
  static const String createCategory = '/categories';
  static String updateCategory(String id) => '/categories/$id';
  static String deleteCategory(String id) => '/categories/$id';

  // Budgets
  static const String budgets = '/budgets';
  static String budget(String id) => '/budgets/$id';
  static const String createBudget = '/budgets';
  static String updateBudget(String id) => '/budgets/$id';
  static String deleteBudget(String id) => '/budgets/$id';
  static const String budgetSummary = '/budgets/summary';

  // Goals
  static const String goals = '/goals';
  static String goal(String id) => '/goals/$id';
  static const String createGoal = '/goals';
  static String updateGoal(String id) => '/goals/$id';
  static String deleteGoal(String id) => '/goals/$id';

  // Reports
  static const String reports = '/reports';
  static const String monthlyReport = '/reports/monthly';
  static const String yearlyReport = '/reports/yearly';
  static const String categoryReport = '/reports/category';
  static const String exportReport = '/reports/export';

  // Notifications
  static const String notifications = '/notifications';
  static String notification(String id) => '/notifications/$id';
  static const String markAllRead = '/notifications/read-all';
  static String markAsRead(String id) => '/notifications/$id/read';

  // Settings
  static const String appSettings = '/settings';
  static const String notificationSettings = '/settings/notifications';
  static const String currencySettings = '/settings/currency';

  // Utility endpoints
  static const String currencies = '/currencies';
  static const String countries = '/countries';
  static const String timezones = '/timezones';

  // File upload
  static const String upload = '/upload';
  static const String uploadReceipt = '/upload/receipt';

  // Backup & Restore
  static const String backup = '/backup';
  static const String restore = '/restore';

  // Health check
  static const String health = '/health';
  static const String ping = '/ping';

  // Helper methods
  static String withQueryParams(String basePath, Map<String, dynamic> params) {
    if (params.isEmpty) return basePath;

    final queryString = params.entries
        .map((entry) => '${Uri.encodeComponent(entry.key)}=${Uri.encodeComponent(entry.value.toString())}')
        .join('&');

    return '$basePath?$queryString';
  }

  static Map<String, String> defaultHeaders({
    String? contentType,
    String? accept,
  }) {
    return {
      'Content-Type': contentType ?? 'application/json',
      'Accept': accept ?? 'application/json',
    };
  }
}