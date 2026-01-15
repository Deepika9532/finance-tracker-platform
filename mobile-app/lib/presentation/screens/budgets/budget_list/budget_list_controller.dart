import 'package:flutter/material.dart';
import 'package:get/get.dart';

class BudgetListController extends GetxController {
  final RxList<BudgetModel> budgets = <BudgetModel>[].obs;
  final RxBool isLoading = false.obs;
  final RxString selectedPeriod = 'This Month'.obs;

  // Summary values
  final RxDouble totalBudget = 0.0.obs;
  final RxDouble totalSpent = 0.0.obs;
  final RxDouble totalRemaining = 0.0.obs;
  final RxDouble overallProgress = 0.0.obs;

  @override
  void onInit() {
    super.onInit();
    loadBudgets();
  }

  // Load budgets
  Future<void> loadBudgets() async {
    isLoading.value = true;
    try {
      await Future.delayed(const Duration(milliseconds: 800));

      budgets.value = [
        BudgetModel(
          id: '1',
          category: 'Food & Dining',
          allocated: 500.00,
          spent: 324.50,
          icon: Icons.restaurant,
          color: Colors.green,
          startDate: DateTime.now().subtract(const Duration(days: 15)),
          endDate: DateTime.now().add(const Duration(days: 15)),
          description: 'Monthly food budget including groceries and dining out',
        ),
        BudgetModel(
          id: '2',
          category: 'Transportation',
          allocated: 200.00,
          spent: 145.00,
          icon: Icons.directions_car,
          color: Colors.blue,
          startDate: DateTime.now().subtract(const Duration(days: 15)),
          endDate: DateTime.now().add(const Duration(days: 15)),
          description: 'Gas, parking, and public transport',
        ),
        BudgetModel(
          id: '3',
          category: 'Entertainment',
          allocated: 150.00,
          spent: 98.50,
          icon: Icons.movie,
          color: Colors.purple,
          startDate: DateTime.now().subtract(const Duration(days: 15)),
          endDate: DateTime.now().add(const Duration(days: 15)),
          description: 'Movies, games, and subscriptions',
        ),
        BudgetModel(
          id: '4',
          category: 'Shopping',
          allocated: 300.00,
          spent: 278.90,
          icon: Icons.shopping_bag,
          color: Colors.orange,
          startDate: DateTime.now().subtract(const Duration(days: 15)),
          endDate: DateTime.now().add(const Duration(days: 15)),
          description: 'Clothes, accessories, and personal items',
        ),
        BudgetModel(
          id: '5',
          category: 'Health & Fitness',
          allocated: 100.00,
          spent: 45.00,
          icon: Icons.fitness_center,
          color: Colors.teal,
          startDate: DateTime.now().subtract(const Duration(days: 15)),
          endDate: DateTime.now().add(const Duration(days: 15)),
          description: 'Gym, supplements, and health products',
        ),
        BudgetModel(
          id: '6',
          category: 'Utilities',
          allocated: 250.00,
          spent: 289.00,
          icon: Icons.lightbulb,
          color: Colors.amber,
          startDate: DateTime.now().subtract(const Duration(days: 15)),
          endDate: DateTime.now().add(const Duration(days: 15)),
          description: 'Electricity, water, internet, and phone',
        ),
      ];

      calculateSummary();
    } catch (e) {
      Get.snackbar('Error', 'Failed to load budgets');
    } finally {
      isLoading.value = false;
    }
  }

  // Calculate summary
  void calculateSummary() {
    totalBudget.value = budgets.fold(
      0,
      (sum, budget) => sum + budget.allocated,
    );
    totalSpent.value = budgets.fold(0, (sum, budget) => sum + budget.spent);
    totalRemaining.value = totalBudget.value - totalSpent.value;
    overallProgress.value = totalBudget.value > 0
        ? (totalSpent.value / totalBudget.value).clamp(0.0, 1.0)
        : 0.0;
  }

  // Refresh budgets
  Future<void> refreshBudgets() async {
    await loadBudgets();
    Get.snackbar(
      'Success',
      'Budgets updated',
      snackPosition: SnackPosition.BOTTOM,
      duration: const Duration(seconds: 2),
    );
  }

  // View budget details
  void viewBudgetDetails(BudgetModel budget) {
    Get.toNamed('/budget-details', arguments: budget);
  }

  // Create new budget
  void createNewBudget() {
    Get.toNamed('/create-budget')?.then((result) {
      if (result == true) {
        refreshBudgets();
      }
    });
  }

  // View budget history
  void viewBudgetHistory() {
    Get.toNamed('/budget-history');
  }

  // Get budgets by status
  List<BudgetModel> get activeBudgets {
    return budgets.where((b) => !b.isOverBudget && b.percentage < 90).toList();
  }

  List<BudgetModel> get warningBudgets {
    return budgets.where((b) => !b.isOverBudget && b.percentage >= 90).toList();
  }

  List<BudgetModel> get overBudgets {
    return budgets.where((b) => b.isOverBudget).toList();
  }
}

// Budget Model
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
