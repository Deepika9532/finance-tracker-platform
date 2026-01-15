import 'package:flutter/material.dart';
import 'package:get/get.dart';
import 'package:finance_tracker_mobile/presentation/screens/dashboard/dashboard_controller.dart';
import 'package:finance_tracker_mobile/presentation/screens/dashboard/widgets/balance_card.dart';
import 'package:finance_tracker_mobile/presentation/screens/dashboard/widgets/quick_actions.dart';
import 'package:finance_tracker_mobile/presentation/screens/dashboard/widgets/spending_chart.dart';
import 'package:finance_tracker_mobile/presentation/screens/dashboard/widgets/budget_overview.dart';
import 'package:finance_tracker_mobile/presentation/screens/dashboard/widgets/recent_transactions.dart';

class DashboardScreen extends StatelessWidget {
  const DashboardScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final controller = Get.put(DashboardController());

    return Scaffold(
      backgroundColor: Colors.grey[50],
      appBar: AppBar(
        elevation: 0,
        backgroundColor: Colors.transparent,
        title: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              'Good Morning',
              style: TextStyle(
                fontSize: 14,
                color: Colors.grey[600],
                fontWeight: FontWeight.normal,
              ),
            ),
            Obx(
              () => Text(
                controller.userName.value,
                style: const TextStyle(
                  fontSize: 20,
                  color: Colors.black87,
                  fontWeight: FontWeight.bold,
                ),
              ),
            ),
          ],
        ),
        actions: [
          IconButton(
            icon: const Icon(
              Icons.notifications_outlined,
              color: Colors.black87,
            ),
            onPressed: () => controller.openNotifications(),
          ),
          Padding(
            padding: const EdgeInsets.only(right: 8.0),
            child: CircleAvatar(
              backgroundColor: Colors.blue[100],
              child: const Icon(Icons.person, color: Colors.blue),
            ),
          ),
        ],
      ),
      body: RefreshIndicator(
        onRefresh: controller.refreshDashboard,
        child: SingleChildScrollView(
          physics: const AlwaysScrollableScrollPhysics(),
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              // Balance Card
              const BalanceCard(),
              const SizedBox(height: 20),

              // Quick Actions
              const QuickActions(),
              const SizedBox(height: 24),

              // Spending Chart
              const Text(
                'Spending Overview',
                style: TextStyle(
                  fontSize: 18,
                  fontWeight: FontWeight.bold,
                  color: Colors.black87,
                ),
              ),
              const SizedBox(height: 12),
              const SpendingChart(),
              const SizedBox(height: 24),

              // Budget Overview
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  const Text(
                    'Budget Status',
                    style: TextStyle(
                      fontSize: 18,
                      fontWeight: FontWeight.bold,
                      color: Colors.black87,
                    ),
                  ),
                  TextButton(
                    onPressed: () => controller.viewAllBudgets(),
                    child: const Text('See All'),
                  ),
                ],
              ),
              const SizedBox(height: 12),
              const BudgetOverview(),
              const SizedBox(height: 24),

              // Recent Transactions
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  const Text(
                    'Recent Transactions',
                    style: TextStyle(
                      fontSize: 18,
                      fontWeight: FontWeight.bold,
                      color: Colors.black87,
                    ),
                  ),
                  TextButton(
                    onPressed: () => controller.viewAllTransactions(),
                    child: const Text('See All'),
                  ),
                ],
              ),
              const SizedBox(height: 12),
              const RecentTransactions(),
              const SizedBox(height: 20),
            ],
          ),
        ),
      ),
      floatingActionButton: FloatingActionButton.extended(
        onPressed: () => controller.addTransaction(),
        icon: const Icon(Icons.add),
        label: const Text('Add Transaction'),
        backgroundColor: Colors.blue,
      ),
    );
  }
}
