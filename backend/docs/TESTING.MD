# Testing Guide

This document outlines the testing strategy, guidelines, and best practices for the Finance Tracker Flutter application.

## Table of Contents

- [Testing Strategy](#testing-strategy)
- [Test Types](#test-types)
- [Setup](#setup)
- [Writing Tests](#writing-tests)
- [Running Tests](#running-tests)
- [Code Coverage](#code-coverage)
- [Best Practices](#best-practices)
- [CI/CD Integration](#cicd-integration)

## Testing Strategy

### Testing Pyramid

```
        ┌─────────────┐
        │  E2E Tests  │  10%
        │   (Few)     │
    ┌───┴─────────────┴───┐
    │ Integration Tests    │  20%
    │    (Some)            │
┌───┴──────────────────────┴───┐
│     Unit Tests               │  70%
│       (Many)                 │
└──────────────────────────────┘
```

### Coverage Goals

- **Unit Tests**: 80%+ coverage
- **Widget Tests**: 60%+ coverage  
- **Integration Tests**: Critical user flows
- **Overall**: 75%+ coverage

## Test Types

### 1. Unit Tests

Test individual functions, methods, and classes in isolation.

**Location**: `test/unit/`

**Example:**
```dart
import 'package:flutter_test/flutter_test.dart';

void main() {
  group('CurrencyFormatter Tests', () {
    test('should format currency correctly', () {
      // Arrange
      final formatter = CurrencyFormatter();
      final amount = 1234.56;
      
      // Act
      final result = formatter.format(amount);
      
      // Assert
      expect(result, '\$1,234.56');
    });
    
    test('should handle negative amounts', () {
      final formatter = CurrencyFormatter();
      final result = formatter.format(-100.00);
      expect(result, '-\$100.00');
    });
  });
}
```

### 2. Widget Tests

Test individual widgets and their interactions.

**Location**: `test/widget/`

**Example:**
```dart
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  testWidgets('CustomButton should render correctly', (tester) async {
    // Arrange
    var buttonPressed = false;
    
    // Act
    await tester.pumpWidget(
      MaterialApp(
        home: Scaffold(
          body: CustomButton(
            text: 'Click Me',
            onPressed: () => buttonPressed = true,
          ),
        ),
      ),
    );
    
    // Assert
    expect(find.text('Click Me'), findsOneWidget);
    expect(find.byType(ElevatedButton), findsOneWidget);
    
    // Interact
    await tester.tap(find.byType(CustomButton));
    await tester.pump();
    
    expect(buttonPressed, true);
  });
}
```

### 3. Integration Tests

Test complete user flows and feature interactions.

**Location**: `test/integration/`

**Example:**
```dart
import 'package:flutter_test/flutter_test.dart';
import 'package:integration_test/integration_test.dart';

void main() {
  IntegrationTestWidgetsFlutterBinding.ensureInitialized();

  group('Transaction Flow', () {
    testWidgets('should add and view transaction', (tester) async {
      // Launch app
      await tester.pumpWidget(MyApp());
      await tester.pumpAndSettle();
      
      // Login
      await tester.enterText(find.byKey(Key('email')), 'test@example.com');
      await tester.enterText(find.byKey(Key('password')), 'password');
      await tester.tap(find.text('Login'));
      await tester.pumpAndSettle();
      
      // Add transaction
      await tester.tap(find.byType(FloatingActionButton));
      await tester.pumpAndSettle();
      
      await tester.enterText(find.byKey(Key('amount')), '100');
      await tester.enterText(find.byKey(Key('title')), 'Groceries');
      await tester.tap(find.text('Save'));
      await tester.pumpAndSettle();
      
      // Verify
      expect(find.text('Groceries'), findsOneWidget);
      expect(find.text('\$100.00'), findsOneWidget);
    });
  });
}
```

### 4. Golden Tests

Visual regression testing for widgets.

**Example:**
```dart
import 'package:flutter_test/flutter_test.dart';

void main() {
  testWidgets('TransactionCard matches golden', (tester) async {
    await tester.pumpWidget(
      MaterialApp(
        home: TransactionCard(
          transaction: testTransaction,
        ),
      ),
    );
    
    await expectLater(
      find.byType(TransactionCard),
      matchesGoldenFile('goldens/transaction_card.png'),
    );
  });
}
```

## Setup

### 1. Add Test Dependencies

```yaml
# pubspec.yaml
dev_dependencies:
  flutter_test:
    sdk: flutter
  integration_test:
    sdk: flutter
  mockito: ^5.4.0
  build_runner: ^2.4.0
  test: ^1.24.0
  fake_async: ^1.3.1
```

### 2. Generate Mocks

```dart
// test/mocks/mocks.dart
import 'package:mockito/annotations.dart';
import 'package:finance_tracker/services/api_service.dart';
import 'package:finance_tracker/services/storage_service.dart';

@GenerateMocks([ApiService, StorageService])
void main() {}
```

Generate mock files:
```bash
flutter pub run build_runner build
```

### 3. Create Test Fixtures

```dart
// test/fixtures/transaction_fixture.dart
class TransactionFixture {
  static final testTransaction = Transaction(
    id: '1',
    amount: -100.00,
    title: 'Groceries',
    category: 'Food',
    date: DateTime.now(),
  );
  
  static final List<Transaction> testTransactions = [
    testTransaction,
    // ... more test data
  ];
}
```

## Writing Tests

### Test Structure (AAA Pattern)

```dart
test('description', () {
  // Arrange - Set up test data and conditions
  final controller = TransactionController();
  final transaction = TransactionFixture.testTransaction;
  
  // Act - Execute the functionality being tested
  controller.addTransaction(transaction);
  
  // Assert - Verify the results
  expect(controller.transactions.length, 1);
  expect(controller.transactions.first, transaction);
});
```

### Naming Conventions

```dart
// Good
test('should add transaction when valid data provided', () {});
test('should throw ValidationException when amount is negative', () {});

// Bad
test('test1', () {});
test('works', () {});
```

### Testing Controllers

```dart
import 'package:flutter_test/flutter_test.dart';
import 'package:get/get.dart';

void main() {
  late TransactionController controller;
  
  setUp(() {
    // Initialize before each test
    Get.testMode = true;
    controller = TransactionController();
  });
  
  tearDown(() {
    // Clean up after each test
    Get.delete<TransactionController>();
  });
  
  group('TransactionController', () {
    test('should load transactions', () async {
      await controller.loadTransactions();
      expect(controller.transactions, isNotEmpty);
    });
    
    test('should update balance when transaction added', () {
      final initialBalance = controller.balance.value;
      controller.addTransaction(TransactionFixture.testTransaction);
      expect(controller.balance.value, lessThan(initialBalance));
    });
  });
}
```

### Testing with Mocks

```dart
import 'package:mockito/mockito.dart';
import 'mocks/mocks.mocks.dart';

void main() {
  late MockApiService mockApi;
  late TransactionService service;
  
  setUp(() {
    mockApi = MockApiService();
    service = TransactionService(mockApi);
  });
  
  test('should fetch transactions from API', () async {
    // Arrange
    when(mockApi.getTransactions())
        .thenAnswer((_) async => TransactionFixture.testTransactions);
    
    // Act
    final result = await service.getTransactions();
    
    // Assert
    expect(result, TransactionFixture.testTransactions);
    verify(mockApi.getTransactions()).called(1);
  });
  
  test('should handle API errors', () async {
    // Arrange
    when(mockApi.getTransactions())
        .thenThrow(NetworkException('Connection failed'));
    
    // Act & Assert
    expect(
      () => service.getTransactions(),
      throwsA(isA<NetworkException>()),
    );
  });
}
```

### Testing Async Code

```dart
test('should complete async operation', () async {
  final future = controller.loadData();
  expect(controller.isLoading.value, true);
  
  await future;
  expect(controller.isLoading.value, false);
  expect(controller.data, isNotEmpty);
});

test('should handle async errors', () async {
  await expectLater(
    controller.loadInvalidData(),
    throwsA(isA<ValidationException>()),
  );
});
```

### Testing Widgets with GetX

```dart
testWidgets('should update UI when state changes', (tester) async {
  final controller = Get.put(CounterController());
  
  await tester.pumpWidget(
    GetMaterialApp(
      home: Obx(() => Text('${controller.count}')),
    ),
  );
  
  expect(find.text('0'), findsOneWidget);
  
  controller.increment();
  await tester.pump();
  
  expect(find.text('1'), findsOneWidget);
});
```

### Testing Navigation

```dart
testWidgets('should navigate to detail screen', (tester) async {
  await tester.pumpWidget(
    GetMaterialApp(
      home: TransactionListScreen(),
      getPages: [
        GetPage(
          name: '/details',
          page: () => TransactionDetailsScreen(),
        ),
      ],
    ),
  );
  
  await tester.tap(find.text('View Details'));
  await tester.pumpAndSettle();
  
  expect(find.byType(TransactionDetailsScreen), findsOneWidget);
});
```

## Running Tests

### Run All Tests

```bash
# Run all tests
flutter test

# With verbose output
flutter test --verbose

# Run specific file
flutter test test/widget/login_test.dart

# Run tests matching pattern
flutter test --name "should add transaction"
```

### Run with Coverage

```bash
# Generate coverage
flutter test --coverage

# View coverage report
genhtml coverage/lcov.info -o coverage/html
open coverage/html/index.html
```

### Run Integration Tests

```bash
# Run on connected device
flutter test integration_test

# Run on specific device
flutter test integration_test -d <device-id>
```

### Watch Mode

```bash
# Using test package
flutter test --watch
```

## Code Coverage

### Generate Coverage Report

```bash
# 1. Run tests with coverage
flutter test --coverage

# 2. Remove generated files from coverage
lcov --remove coverage/lcov.info \
  'lib/*/*.g.dart' \
  'lib/generated/*' \
  -o coverage/lcov.info

# 3. Generate HTML report
genhtml coverage/lcov.info -o coverage/html

# 4. Open in browser
open coverage/html/index.html
```

### Coverage Configuration

```yaml
# analysis_options.yaml
linter:
  rules:
    - always_declare_return_types
    - prefer_const_constructors
    - avoid_print
```

### Exclude from Coverage

```dart
// coverage:ignore-file
class GeneratedCode {
  // This file is excluded from coverage
}

// coverage:ignore-start
void debugOnlyCode() {
  // This block is excluded
}
// coverage:ignore-end

void someFunction() {
  debugPrint('Debug'); // coverage:ignore-line
}
```

## Best Practices

### 1. Test Independence

```dart
// Good - Each test is independent
test('test 1', () {
  final controller = TransactionController();
  // test logic
});

test('test 2', () {
  final controller = TransactionController();
  // test logic
});

// Bad - Tests depend on each other
late TransactionController controller;

test('test 1', () {
  controller = TransactionController();
  controller.addTransaction(transaction);
});

test('test 2', () {
  // Relies on test 1's state
  expect(controller.transactions.length, 1);
});
```

### 2. Use Descriptive Names

```dart
// Good
test('should throw ValidationException when amount is zero', () {});

// Bad
test('test amount validation', () {});
```

### 3. Test Edge Cases

```dart
group('Date Validation', () {
  test('should accept valid date', () {});
  test('should reject future dates', () {});
  test('should reject dates before 1900', () {});
  test('should handle leap years', () {});
  test('should handle timezone differences', () {});
});
```

### 4. Keep Tests Simple

```dart
// Good - One assertion per test
test('should calculate total correctly', () {
  final total = calculator.sum([1, 2, 3]);
  expect(total, 6);
});

// Bad - Multiple unrelated assertions
test('calculator tests', () {
  expect(calculator.sum([1, 2]), 3);
  expect(calculator.multiply(2, 3), 6);
  expect(calculator.divide(10, 2), 5);
});
```

### 5. Mock External Dependencies

```dart
// Good - Mock external services
test('should save transaction', () async {
  final mockApi = MockApiService();
  when(mockApi.save(any)).thenAnswer((_) async => true);
  
  final service = TransactionService(mockApi);
  await service.saveTransaction(transaction);
  
  verify(mockApi.save(transaction)).called(1);
});

// Bad - Real network calls in tests
test('should save transaction', () async {
  final service = TransactionService(ApiService());
  await service.saveTransaction(transaction); // Slow & unreliable
});
```

### 6. Use Test Groups

```dart
group('TransactionController', () {
  group('Validation', () {
    test('should validate amount', () {});
    test('should validate category', () {});
  });
  
  group('CRUD Operations', () {
    test('should create transaction', () {});
    test('should read transaction', () {});
    test('should update transaction', () {});
    test('should delete transaction', () {});
  });
});
```

## CI/CD Integration

### GitHub Actions

```yaml
# .github/workflows/test.yml
name: Tests

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    
    steps:
      - uses: actions/checkout@v3
      
      - uses: subosito/flutter-action@v2
        with:
          flutter-version: '3.16.0'
      
      - name: Install dependencies
        run: flutter pub get
      
      - name: Run tests
        run: flutter test --coverage
      
      - name: Upload coverage
        uses: codecov/codecov-action@v3
        with:
          file: coverage/lcov.info
```

### Pre-commit Hook

```bash
# .git/hooks/pre-commit
#!/bin/sh

echo "Running tests..."
flutter test

if [ $? -ne 0 ]; then
  echo "Tests failed. Commit aborted."
  exit 1
fi

echo "All tests passed!"
exit 0
```

## Test Scripts

Use the provided test scripts:

```bash
# Run all tests
./scripts/run_tests.sh

# Run with coverage
./scripts/run_tests.sh --coverage

# Run specific type
./scripts/run_tests.sh --type=widget
```

## Resources

- [Flutter Testing Guide](https://flutter.dev/docs/testing)
- [Mockito Documentation](https://pub.dev/packages/mockito)
- [Integration Testing](https://flutter.dev/docs/testing/integration-tests)
- [Test-Driven Development](https://en.wikipedia.org/wiki/Test-driven_development)

## Common Testing Patterns

### Testing Forms

```dart
testWidgets('should validate form', (tester) async {
  final formKey = GlobalKey<FormState>();
  
  await tester.pumpWidget(
    MaterialApp(
      home: Scaffold(
        body: Form(
          key: formKey,
          child: TextFormField(
            validator: (value) => 
              value?.isEmpty ?? true ? 'Required' : null,
          ),
        ),
      ),
    ),
  );
  
  expect(formKey.currentState!.validate(), false);
  
  await tester.enterText(find.byType(TextFormField), 'text');
  expect(formKey.currentState!.validate(), true);
});
```

### Testing Animations

```dart
testWidgets('should complete animation', (tester) async {
  await tester.pumpWidget(MyAnimatedWidget());
  
  await tester.pump(); // Start animation
  await tester.pump(Duration(seconds: 1)); // Advance time
  await tester.pumpAndSettle(); // Complete animation
  
  // Verify final state
});
```

---

**Version**: 1.0.0  
**Last Updated**: January 2026  
**Maintained by**: Development Team