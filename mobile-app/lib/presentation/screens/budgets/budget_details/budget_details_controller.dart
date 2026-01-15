import 'package:flutter/material.dart';
import 'package:get/get.dart';

class BudgetDetailsController extends GetxController {
  final Rx<BudgetModel?> budget = Rx<BudgetModel?>(null);
  final RxList<Map<String, dynamic>> transactions =
      <Map<String, dynamic>>[].obs;

  @override
  void onInit() {
    super.onInit();

    // Get budget from arguments
    final args = Get.arguments;
    if (args != null) {
      budget.value = args as BudgetModel;
      loadTransactions();
    }
  }

  // Load transactions for this budget
  Future<void> loadTransactions() async {
    // Simulate API call
    await Future.delayed(const Duration(milliseconds: 500));

    transactions.value = [
      {'title': 'Grocery Store', 'date': 'Today, 2:30 PM', 'amount': '45.50'},
      {'title': 'Restaurant', 'date': 'Yesterday, 7:15 PM', 'amount': '32.00'},
      {'title': 'Coffee Shop', 'date': '2 days ago', 'amount': '8.50'},
      {'title': 'Fast Food', 'date': '3 days ago', 'amount': '15.75'},
    ];
  }

  // Edit budget
  void editBudget() {
    Get.toNamed('/edit-budget', arguments: budget.value)?.then((result) {
      if (result == true) {
        // Refresh budget data
        Get.back(result: true);
      }
    });
  }

  // Delete budget
  Future<void> deleteBudget() async {
    final confirmed = await Get.dialog<bool>(
      AlertDialog(
        title: const Text('Delete Budget'),
        content: const Text(
          'Are you sure you want to delete this budget? This action cannot be undone.',
        ),
        actions: [
          TextButton(
            onPressed: () => Get.back(result: false),
            child: const Text('Cancel'),
          ),
          ElevatedButton(
            onPressed: () => Get.back(result: true),
            style: ElevatedButton.styleFrom(backgroundColor: Colors.red),
            child: const Text('Delete'),
          ),
        ],
      ),
    );

    if (confirmed == true) {
      try {
        // Simulate API call
        await Future.delayed(const Duration(milliseconds: 500));

        // Here you would typically delete from database/API
        print('Deleting budget ${budget.value?.id}');

        Get.back(result: true); // Go back to budget list

        Get.snackbar(
          'Success',
          'Budget deleted successfully',
          snackPosition: SnackPosition.BOTTOM,
          backgroundColor: Colors.green[100],
          duration: const Duration(seconds: 2),
        );
      } catch (e) {
        Get.snackbar(
          'Error',
          'Failed to delete budget: $e',
          snackPosition: SnackPosition.BOTTOM,
          backgroundColor: Colors.red[100],
        );
      }
    }
  }

  // View all transactions
  void viewAllTransactions() {
    Get.toNamed(
      '/transactions',
      arguments: {'category': budget.value?.category},
    );
  }

  // Add transaction to this budget
  void addTransaction() {
    Get.toNamed(
      '/add-transaction',
      arguments: {'category': budget.value?.category},
    );
  }
}

// Budget Model (should match the one in budget_list_controller)
class BudgetModel {

  BudgetModel({
    required this.id,
    required this.category,
    required this.allocated,
    required this.spent,
    required this.icon,
    required this.color,
    required this.startDate,
    required this.endDate,
    required this.description,
  });
  final String id;
  final String category;
  final double allocated;
  final double spent;
  final IconData icon;
  final Color color;
  final DateTime startDate;
  final DateTime endDate;
  final String description;

  double get remaining => allocated - spent;
  double get percentage => (spent / allocated * 100).clamp(0, 100);
  bool get isOverBudget => spent > allocated;

  int get daysRemaining {
    final now = DateTime.now();
    if (now.isAfter(endDate)) return 0;
    return endDate.difference(now).inDays;
  }

  double get dailyAverage {
    final daysPassed = DateTime.now().difference(startDate).inDays;
    return daysPassed > 0 ? spent / daysPassed : 0;
  }

  double get projectedTotal {
    final totalDays = endDate.difference(startDate).inDays;
    return dailyAverage * totalDays;
  }

  BudgetStatus get status {
    if (isOverBudget) return BudgetStatus.exceeded;
    if (percentage >= 90) return BudgetStatus.warning;
    if (percentage >= 70) return BudgetStatus.onTrack;
    return BudgetStatus.good;
  }
}

enum BudgetStatus { good, onTrack, warning, exceeded }
