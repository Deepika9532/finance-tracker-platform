import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:finance_tracker_mobile/app/app.dart';
import 'package:finance_tracker_mobile/presentation/screens/analytics/analytics_page.dart';

void main() {
  group('Analytics Screen Tests', () {
    testWidgets('should render analytics screen', (WidgetTester tester) async {
      await tester.pumpWidget(const MyApp());
      await tester.pumpAndSettle();

      // Navigate to analytics tab
      await tester.tap(find.byIcon(Icons.analytics));
      await tester.pumpAndSettle();

      expect(find.byType(AnalyticsTabPage), findsOneWidget);
      expect(find.text('Analytics'), findsOneWidget);
    });

    testWidgets('should display analytics content', (
      WidgetTester tester,
    ) async {
      await tester.pumpWidget(const MyApp());
      await tester.pumpAndSettle();

      // Navigate to analytics tab
      await tester.tap(find.byIcon(Icons.analytics));
      await tester.pumpAndSettle();

      // Verify analytics content is displayed
      expect(find.text('Analytics'), findsOneWidget);
    });

    testWidgets('should have proper UI elements', (WidgetTester tester) async {
      await tester.pumpWidget(const MyApp());
      await tester.pumpAndSettle();

      // Navigate to analytics tab
      await tester.tap(find.byIcon(Icons.analytics));
      await tester.pumpAndSettle();

      // Check for basic UI elements
      expect(find.byType(Scaffold), findsOneWidget);
      expect(find.byType(AppBar), findsOneWidget);
      expect(find.byType(Center), findsOneWidget);
    });

    testWidgets('should handle tab navigation', (WidgetTester tester) async {
      await tester.pumpWidget(const MyApp());
      await tester.pumpAndSettle();

      // Navigate to analytics tab
      await tester.tap(find.byIcon(Icons.analytics));
      await tester.pumpAndSettle();

      // Verify we're on the analytics screen
      expect(find.text('Analytics Tab'), findsOneWidget);
    });
  });

  group('Analytics Screen Integration Tests', () {
    testWidgets('should integrate with app navigation', (
      WidgetTester tester,
    ) async {
      await tester.pumpWidget(const MyApp());
      await tester.pumpAndSettle();

      // Verify app loads initially
      expect(find.byType(MyApp), findsOneWidget);

      // Navigate to analytics
      await tester.tap(find.byIcon(Icons.analytics));
      await tester.pumpAndSettle();

      // Verify navigation occurred
      expect(find.byType(AnalyticsTabPage), findsOneWidget);
    });

    testWidgets('should maintain state during navigation', (
      WidgetTester tester,
    ) async {
      await tester.pumpWidget(const MyApp());
      await tester.pumpAndSettle();

      // Navigate to analytics
      await tester.tap(find.byIcon(Icons.analytics));
      await tester.pumpAndSettle();

      // Verify analytics screen is stable
      expect(find.byType(AnalyticsTabPage), findsOneWidget);
      await tester.pump();
      expect(find.byType(AnalyticsTabPage), findsOneWidget);
    });
  });
}
