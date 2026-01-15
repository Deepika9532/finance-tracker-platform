import 'package:flutter/material.dart';
import 'package:auto_route/auto_route.dart';

// Import your actual predictions screen
// import 'predictions_screen.dart';

// ============================================
// PREDICTIONS SCREEN (COMMON CONTENT)
// ============================================

class PredictionsScreen extends StatefulWidget {
  const PredictionsScreen({
    super.key,
    this.initialCategory,
    this.showBackButton = false,
    this.onBackPressed,
  });

  final String? initialCategory;
  final bool showBackButton;
  final VoidCallback? onBackPressed;

  @override
  State<PredictionsScreen> createState() => _PredictionsScreenState();
}

class _PredictionsScreenState extends State<PredictionsScreen> {
  String _selectedCategory = 'All';

  @override
  void initState() {
    super.initState();
    if (widget.initialCategory != null) {
      _selectedCategory = widget.initialCategory!;
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: widget.showBackButton
          ? AppBar(
              title: const Text('Predictions'),
              leading: IconButton(
                icon: const Icon(Icons.arrow_back),
                onPressed: () {
                  if (widget.onBackPressed != null) {
                    widget.onBackPressed!();
                  } else {
                    context.router.pop();
                  }
                },
              ),
            )
          : null,
      body: _buildContent(),
      floatingActionButton: FloatingActionButton(
        onPressed: _refreshPredictions,
        child: const Icon(Icons.refresh),
      ),
    );
  }

  Widget _buildContent() {
    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          if (!widget.showBackButton)
            const Padding(
              padding: EdgeInsets.only(bottom: 16),
              child: Text(
                'Predictions',
                style: TextStyle(fontSize: 28, fontWeight: FontWeight.bold),
              ),
            ),

          // Prediction cards
          ..._buildPredictionCards(),

          const SizedBox(height: 24),

          // Charts section
          _buildChartsSection(),

          const SizedBox(height: 24),

          // Insights section
          _buildInsightsSection(),
        ],
      ),
    );
  }

  List<Widget> _buildPredictionCards() {
    // TODO: Replace with actual prediction data
    final sampleData = [
      {'title': 'Monthly Expense Forecast', 'amount': 2450.75, 'trend': 0.12},
      {'title': 'Income Prediction', 'amount': 3200.50, 'trend': 0.08},
      {'title': 'Savings Projection', 'amount': 850.25, 'trend': 0.05},
    ];

    return sampleData.map((data) {
      return Card(
        margin: const EdgeInsets.only(bottom: 12),
        child: ListTile(
          leading: CircleAvatar(
            backgroundColor: Theme.of(
              context,
            ).colorScheme.primary.withOpacity(0.1),
            child: Icon(
              Icons.timeline,
              color: Theme.of(context).colorScheme.primary,
            ),
          ),
          title: Text(data['title'] as String),
          subtitle: Text(
            'Trend: ${((data['trend'] as double) * 100).toStringAsFixed(1)}%',
            style: TextStyle(
              color: (data['trend'] as double) >= 0 ? Colors.green : Colors.red,
            ),
          ),
          trailing: Text(
            '\$${(data['amount'] as double).toStringAsFixed(2)}',
            style: const TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
          ),
          onTap: () {
            // Navigate to detailed prediction view
            // context.router.push(PredictionDetailRoute(predictionId: ...));
          },
        ),
      );
    }).toList();
  }

  Widget _buildChartsSection() {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              'Spending Predictions',
              style: Theme.of(context).textTheme.titleLarge,
            ),
            const SizedBox(height: 16),
            SizedBox(
              height: 200,
              child: Center(
                child: Text(
                  'Charts will appear here',
                  style: TextStyle(
                    color: Theme.of(
                      context,
                    ).colorScheme.onSurface.withOpacity(0.5),
                  ),
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildInsightsSection() {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text('Insights', style: Theme.of(context).textTheme.titleLarge),
            const SizedBox(height: 16),
            const ListTile(
              leading: Icon(Icons.warning_amber, color: Colors.amber),
              title: Text('High spending detected in Dining category'),
              subtitle: Text('Consider reducing dining out expenses'),
            ),
            const Divider(),
            const ListTile(
              leading: Icon(Icons.check_circle, color: Colors.green),
              title: Text('Savings on track'),
              subtitle: Text(
                'Your savings are projected to meet monthly goals',
              ),
            ),
            const Divider(),
            const ListTile(
              leading: Icon(Icons.trending_up, color: Colors.blue),
              title: Text('Investment growth expected'),
              subtitle: Text('Projected 8% growth in investment portfolio'),
            ),
          ],
        ),
      ),
    );
  }

  void _refreshPredictions() {
    // TODO: Implement prediction refresh logic
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(
        content: Text('Refreshing predictions...'),
        duration: Duration(seconds: 1),
      ),
    );
  }
}

// ============================================
// ROUTE PAGES
// ============================================

/// Option 1: Standalone Predictions Page
/// Use this when you want predictions as a separate page/screen
@RoutePage()
class PredictionsPage extends StatelessWidget {
  const PredictionsPage({super.key, this.initialCategory});

  final String? initialCategory;

  @override
  Widget build(BuildContext context) {
    return PredictionsScreen(
      showBackButton: true,
      initialCategory: initialCategory,
    );
  }
}

/// Option 2: Predictions Tab Page
/// Use this when predictions is one of the tabs in a tab-based layout
@RoutePage()
class PredictionsTabPage extends StatelessWidget {
  const PredictionsTabPage({super.key, this.initialCategory});

  final String? initialCategory;

  @override
  Widget build(BuildContext context) {
    return PredictionsScreen(
      showBackButton: false,
      initialCategory: initialCategory,
    );
  }
}

// ============================================
// ALTERNATIVE: FACTORY FOR DIFFERENT USE CASES
// ============================================

enum PredictionsPageType {
  standalone, // Full screen with app bar
  tab, // Part of tab view
  modal, // Bottom sheet or dialog
  embedded, // Embedded in another widget
}

class PredictionsPageFactory {
  static Widget create({
    required PredictionsPageType type,
    String? initialCategory,
    VoidCallback? onClose,
  }) {
    switch (type) {
      case PredictionsPageType.standalone:
        return PredictionsPage(initialCategory: initialCategory);
      case PredictionsPageType.tab:
        return PredictionsTabPage(initialCategory: initialCategory);
      case PredictionsPageType.modal:
        return _PredictionsModalPage(onClose: onClose);
      case PredictionsPageType.embedded:
        return PredictionsScreen(
          initialCategory: initialCategory,
          showBackButton: false,
        );
    }
  }
}

// ============================================
// MODAL VERSION (OPTIONAL)
// ============================================

class _PredictionsModalPage extends StatelessWidget {
  const _PredictionsModalPage({this.onClose});

  final VoidCallback? onClose;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Predictions'),
        actions: [
          if (onClose != null)
            IconButton(icon: const Icon(Icons.close), onPressed: onClose),
        ],
      ),
      body: const PredictionsScreen(showBackButton: false),
    );
  }
}

// ============================================
// ROUTE CONFIGURATION (FOR AUTO_ROUTE)
// ============================================

// Add to your router configuration:
/*
@AutoRouterConfig()
class AppRouter extends $AppRouter {
  @override
  List<AutoRoute> get routes => [
    // For standalone page
    AutoRoute(page: PredictionsRoute.page, path: '/predictions'),
    
    // For tab page (as part of a tab router)
    AutoRoute(
      page: TabRoute,
      children: [
        AutoRoute(page: HomeRoute.page),
        AutoRoute(page: PredictionsTabRoute.page),
        AutoRoute(page: SettingsRoute.page),
      ],
    ),
  ];
}
*/
