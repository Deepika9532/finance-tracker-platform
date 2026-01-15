import 'package:flutter/material.dart';

class EmptyStateWidget extends StatelessWidget {

  const EmptyStateWidget({
    super.key,
    required this.title,
    required this.description,
    this.icon,
    this.image,
    this.iconColor,
    this.iconSize = 64,
    this.spacing = 16,
    this.actions,
  });
  final String title;
  final String description;
  final IconData? icon;
  final Widget? image;
  final Color? iconColor;
  final double iconSize;
  final double spacing;
  final List<Widget>? actions;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return Center(
      child: Padding(
        padding: const EdgeInsets.all(24),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            if (image != null)
              image!
            else if (icon != null)
              Icon(
                icon,
                size: iconSize,
                color:
                    iconColor ?? theme.colorScheme.onSurface.withOpacity(0.3),
              ),
            SizedBox(height: spacing),
            Text(
              title,
              style: TextStyle(
                fontSize: 18,
                fontWeight: FontWeight.w600,
                color: theme.colorScheme.onSurface,
              ),
              textAlign: TextAlign.center,
            ),
            SizedBox(height: spacing / 2),
            Text(
              description,
              style: TextStyle(
                fontSize: 14,
                color: theme.colorScheme.onSurface.withOpacity(0.7),
              ),
              textAlign: TextAlign.center,
            ),
            if (actions != null && actions!.isNotEmpty) ...[
              SizedBox(height: spacing),
              Column(
                mainAxisSize: MainAxisSize.min,
                children: actions!
                    .map(
                      (action) => Padding(
                        padding: const EdgeInsets.only(bottom: 8),
                        child: action,
                      ),
                    )
                    .toList(),
              ),
            ],
          ],
        ),
      ),
    );
  }
}

class NoTransactionsWidget extends StatelessWidget {

  const NoTransactionsWidget({super.key, this.onAddTransaction});
  final VoidCallback? onAddTransaction;

  @override
  Widget build(BuildContext context) {
    return EmptyStateWidget(
      title: 'No Transactions Yet',
      description:
          'Start tracking your expenses by adding your first transaction.',
      icon: Icons.receipt_long_outlined,
      actions: onAddTransaction != null
          ? [
              ElevatedButton(
                onPressed: onAddTransaction,
                child: const Text('Add Transaction'),
              ),
            ]
          : null,
    );
  }
}

class NoBudgetsWidget extends StatelessWidget {

  const NoBudgetsWidget({super.key, this.onCreateBudget});
  final VoidCallback? onCreateBudget;

  @override
  Widget build(BuildContext context) {
    return EmptyStateWidget(
      title: 'No Budgets Created',
      description:
          'Create a budget to start tracking and managing your spending.',
      icon: Icons.pie_chart_outline_rounded,
      actions: onCreateBudget != null
          ? [
              ElevatedButton(
                onPressed: onCreateBudget,
                child: const Text('Create Budget'),
              ),
            ]
          : null,
    );
  }
}

class NoSearchResultsWidget extends StatelessWidget {

  const NoSearchResultsWidget({super.key, required this.searchQuery});
  final String searchQuery;

  @override
  Widget build(BuildContext context) {
    return EmptyStateWidget(
      title: 'No Results Found',
      description:
          'No transactions found for "$searchQuery". Try a different search term.',
      icon: Icons.search_off_rounded,
    );
  }
}

class OfflineDataWidget extends StatelessWidget {

  const OfflineDataWidget({super.key, required this.onSync});
  final VoidCallback onSync;

  @override
  Widget build(BuildContext context) {
    return EmptyStateWidget(
      title: 'Offline Data Available',
      description:
          'You\'re viewing cached data. Sync with server to get latest updates.',
      icon: Icons.cloud_off_outlined,
      actions: [
        OutlinedButton(onPressed: onSync, child: const Text('Sync Now')),
      ],
    );
  }
}

class WelcomeWidget extends StatelessWidget {

  const WelcomeWidget({super.key, required this.onGetStarted});
  final VoidCallback onGetStarted;

  @override
  Widget build(BuildContext context) {
    return EmptyStateWidget(
      title: 'Welcome to Budget Tracker',
      description:
          'Track your expenses, create budgets, and achieve your financial goals.',
      icon: Icons.savings_outlined,
      actions: [
        ElevatedButton(
          onPressed: onGetStarted,
          child: const Text('Get Started'),
        ),
        const SizedBox(height: 8),
        TextButton(onPressed: () {}, child: const Text('Take a Tour')),
      ],
    );
  }
}
