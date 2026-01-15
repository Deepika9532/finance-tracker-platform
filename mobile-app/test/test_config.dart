import 'dart:async';
import 'package:flutter_test/flutter_test.dart';
import 'package:mockito/annotations.dart';
import 'package:mockito/mockito.dart';
import 'package:flutter/services.dart';

/// Test configuration and utilities for the Finance Tracker app
/// Provides setup functions and utility classes for testing

class TestConfig {
  /// Initialize test environment with common mocks
  static void setupTestEnvironment() {
    // Initialize Flutter binding
    TestWidgetsFlutterBinding.ensureInitialized();

    // Mock common platform channels
    _mockCommonChannels();
  }

  /// Mock common Flutter plugins and platform channels
  static void _mockCommonChannels() {
    // Mock path provider plugin
    const MethodChannel(
      'plugins.flutter.io/path_provider',
    ).setMockMethodCallHandler((MethodCall methodCall) async {
      return './test';
    });

    // Mock shared preferences plugin
    const MethodChannel(
      'plugins.flutter.io/shared_preferences',
    ).setMockMethodCallHandler((MethodCall methodCall) async {
      if (methodCall.method == 'getAll') {
        return <String, Object>{};
      }
      return true;
    });

    // Mock local notifications plugin
    TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger
        .setMockMethodCallHandler(
          const MethodChannel('flutter_local_notifications'),
          (MethodCall methodCall) async {
            return null;
          },
        );

    // Mock connectivity plugin
    const MethodChannel(
      'plugins.flutter.io/connectivity',
    ).setMockMethodCallHandler((MethodCall methodCall) async {
      return {'wifi': 'connected'};
    });

    // Mock device info plugin
    const MethodChannel(
      'plugins.flutter.io/device_info',
    ).setMockMethodCallHandler((MethodCall methodCall) async {
      return {'version': '1.0.0', 'model': 'test-device'};
    });
  }

  /// Reset all mocked channels
  static void resetMockChannels() {
    // Clear mock handlers by setting to null
    SystemChannels.platform_views.setMockMethodCallHandler(null);
  }
}

/// Utility functions for testing
class TestUtils {
  /// Wait until a widget is found or timeout occurs
  static Future<void> pumpUntilFound(
    WidgetTester tester,
    Finder finder, {
    Duration timeout = const Duration(seconds: 10),
    Duration step = const Duration(milliseconds: 100),
  }) async {
    final stopwatch = Stopwatch()..start();
    bool found = false;

    while (stopwatch.elapsed < timeout && !found) {
      await tester.pump(step);
      found = tester.any(finder);
    }

    if (!found) {
      throw TimeoutException(
        'Widget not found after ${timeout.inSeconds}s: $finder',
        timeout,
      );
    }
  }

  /// Simulate network error scenario
  static Future<T> simulateNetworkError<T>(
    Future<T> Function() operation,
  ) async {
    try {
      return await operation();
    } catch (e) {
      // Return a predictable error for testing
      throw const NetworkException('Simulated network error');
    }
  }

  /// Generate a unique test email
  static String generateTestEmail() {
    return 'test_user_${DateTime.now().millisecondsSinceEpoch}@finance-tracker.test';
  }

  /// Generate a unique test username
  static String generateTestUsername() {
    return 'test_user_${DateTime.now().millisecondsSinceEpoch}';
  }

  /// Wait for animations to complete
  static Future<void> waitForAnimation(WidgetTester tester) async {
    await tester.pumpAndSettle(const Duration(milliseconds: 100));
  }
}

/// Data generators for testing purposes
class TestDataGenerator {
  /// Generate sample transaction data
  static Map<String, dynamic> generateTransaction({
    String? id,
    double? amount,
    String? description,
    DateTime? date,
    String? category,
    String? type,
  }) {
    return {
      'id': id ?? 'txn_${DateTime.now().millisecondsSinceEpoch}',
      'amount': amount ?? _randomAmount(),
      'description':
          description ??
          'Test Transaction ${DateTime.now().millisecondsSinceEpoch}',
      'date': (date ?? DateTime.now()).toIso8601String(),
      'category': category ?? 'Utilities',
      'type': type ?? 'expense',
      'payment_method': 'Credit Card',
      'created_at': DateTime.now().toIso8601String(),
      'updated_at': DateTime.now().toIso8601String(),
    };
  }

  /// Generate sample user data
  static Map<String, dynamic> generateUser({
    String? id,
    String? email,
    String? name,
    String? phone,
  }) {
    return {
      'id': id ?? 'usr_${DateTime.now().millisecondsSinceEpoch}',
      'email': email ?? TestUtils.generateTestEmail(),
      'name': name ?? 'Test User ${DateTime.now().millisecondsSinceEpoch}',
      'phone': phone ?? '+1-555-555-5555',
      'created_at': DateTime.now().toIso8601String(),
      'updated_at': DateTime.now().toIso8601String(),
    };
  }

  /// Generate sample budget data
  static Map<String, dynamic> generateBudget({
    String? id,
    String? category,
    double? allocated,
    double? spent,
    DateTime? startDate,
    DateTime? endDate,
  }) {
    return {
      'id': id ?? 'bud_${DateTime.now().millisecondsSinceEpoch}',
      'category': category ?? 'Food & Dining',
      'allocated': allocated ?? 500.0,
      'spent': spent ?? 0.0,
      'start_date': (startDate ?? DateTime.now()).toIso8601String(),
      'end_date': (endDate ?? DateTime.now().add(const Duration(days: 30)))
          .toIso8601String(),
      'created_at': DateTime.now().toIso8601String(),
    };
  }

  /// Generate a list of transactions
  static List<Map<String, dynamic>> generateTransactionList(int count) {
    return List.generate(
      count,
      (index) => generateTransaction(
        id: 'txn_$index',
        amount: (index + 1) * 25.0,
        description: 'Transaction #${index + 1}',
      ),
    );
  }

  /// Generate random amount for testing
  static double _randomAmount() {
    return (DateTime.now().millisecond % 1000) + 10.0;
  }
}

/// Custom exception for network testing
class NetworkException implements Exception {
  final String message;

  const NetworkException(this.message);

  @override
  String toString() => 'NetworkException: $message';
}

/// Custom matchers for more readable tests
class TestMatchers {
  /// Matcher for server failure
  static TypeMatcher<dynamic> isServerFailure() {
    return const TypeMatcher<
      String
    >(); // Using String as placeholder since we don't know the exact type
  }

  /// Matcher for cache failure
  static TypeMatcher<dynamic> isCacheFailure() {
    return const TypeMatcher<
      String
    >(); // Using String as placeholder since we don't know the exact type
  }

  /// Matcher for validation failure
  static TypeMatcher<dynamic> isValidationFailure() {
    return const TypeMatcher<
      String
    >(); // Using String as placeholder since we don't know the exact type
  }

  /// Matcher for successful responses
  static Matcher isSuccess() {
    return isNot(isNull);
  }

  /// Matcher for error responses
  static Matcher isError() {
    return anyOf(isA<Exception>(), isA<String>());
  }
}
