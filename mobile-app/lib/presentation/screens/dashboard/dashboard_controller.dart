import 'package:flutter/material.dart';
import 'package:get/get.dart';

class DashboardController extends GetxController {
  // Observable variables
  final RxString userName = 'John Doe'.obs;
  final RxDouble totalBalance = 12458.50.obs;
  final RxDouble monthlyIncome = 5000.00.obs;
  final RxDouble monthlyExpenses = 3245.80.obs;
  final RxBool isLoading = false.obs;
  final RxBool isBalanceVisible = true.obs;

  // Transactions
  final RxList<Transaction> recentTransactions = <Transaction>[].obs;

  // Budget data
  final RxList<Budget> budgets = <Budget>[].obs;

  // Spending data for chart
  final RxList<SpendingCategory> spendingData = <SpendingCategory>[].obs;

  @override
  void onInit() {
    super.onInit();
    loadDashboardData();
  }

  // Load all dashboard data
  Future<void> loadDashboardData() async {
    isLoading.value = true;
    try {
      await Future.wait([
        loadTransactions(),
        loadBudgets(),
        loadSpendingData(),
      ]);
    } catch (e) {
      Get.snackbar(
        'Error',
        'Failed to load dashboard data',
        snackPosition: SnackPosition.BOTTOM,
        backgroundColor: Colors.red[100],
      );
    } finally {
      isLoading.value = false;
    }
  }

  // Load recent transactions
  Future<void> loadTransactions() async {
    // Simulate API call
    await Future.delayed(const Duration(milliseconds: 500));

    recentTransactions.value = [
      Transaction(
        id: '1',
        title: 'Grocery Shopping',
        category: 'Food',
        amount: -125.50,
        date: DateTime.now().subtract(const Duration(hours: 2)),
        icon: Icons.shopping_cart,
        color: Colors.green,
      ),
      Transaction(
        id: '2',
        title: 'Salary Deposit',
        category: 'Income',
        amount: 5000.00,
        date: DateTime.now().subtract(const Duration(days: 1)),
        icon: Icons.account_balance_wallet,
        color: Colors.blue,
      ),
      Transaction(
        id: '3',
        title: 'Netflix Subscription',
        category: 'Entertainment',
        amount: -15.99,
        date: DateTime.now().subtract(const Duration(days: 2)),
        icon: Icons.movie,
        color: Colors.red,
      ),
      Transaction(
        id: '4',
        title: 'Electricity Bill',
        category: 'Utilities',
        amount: -89.00,
        date: DateTime.now().subtract(const Duration(days: 3)),
        icon: Icons.lightbulb,
        color: Colors.orange,
      ),
      Transaction(
        id: '5',
        title: 'Coffee Shop',
        category: 'Food',
        amount: -12.50,
        date: DateTime.now().subtract(const Duration(days: 3)),
        icon: Icons.local_cafe,
        color: Colors.brown,
      ),
    ];
  }

  // Load budget data
  Future<void> loadBudgets() async {
    await Future.delayed(const Duration(milliseconds: 500));

    budgets.value = [
      Budget(
        category: 'Food & Dining',
        allocated: 500.00,
        spent: 324.50,
        icon: Icons.restaurant,
        color: Colors.green,
      ),
      Budget(
        category: 'Transportation',
        allocated: 200.00,
        spent: 145.00,
        icon: Icons.directions_car,
        color: Colors.blue,
      ),
      Budget(
        category: 'Entertainment',
        allocated: 150.00,
        spent: 98.50,
        icon: Icons.movie,
        color: Colors.purple,
      ),
      Budget(
        category: 'Shopping',
        allocated: 300.00,
        spent: 278.90,
        icon: Icons.shopping_bag,
        color: Colors.orange,
      ),
    ];
  }

  // Load spending data for chart
  Future<void> loadSpendingData() async {
    await Future.delayed(const Duration(milliseconds: 500));

    spendingData.value = [
      SpendingCategory(category: 'Food', amount: 324.50, color: Colors.green),
      SpendingCategory(
        category: 'Transport',
        amount: 145.00,
        color: Colors.blue,
      ),
      SpendingCategory(
        category: 'Entertainment',
        amount: 98.50,
        color: Colors.purple,
      ),
      SpendingCategory(
        category: 'Shopping',
        amount: 278.90,
        color: Colors.orange,
      ),
      SpendingCategory(category: 'Bills', amount: 189.00, color: Colors.red),
      SpendingCategory(category: 'Others', amount: 95.40, color: Colors.grey),
    ];
  }

  // Refresh dashboard
  Future<void> refreshDashboard() async {
    await loadDashboardData();
    Get.snackbar(
      'Success',
      'Dashboard updated',
      snackPosition: SnackPosition.BOTTOM,
      duration: const Duration(seconds: 2),
    );
  }

  // Toggle balance visibility
  void toggleBalanceVisibility() {
    isBalanceVisible.value = !isBalanceVisible.value;
  }

  // Navigation methods
  void viewAllTransactions() {
    Get.toNamed('/transactions');
  }

  void viewAllBudgets() {
    Get.toNamed('/budgets');
  }

  void addTransaction() {
    Get.toNamed('/add-transaction');
  }

  void openNotifications() {
    Get.toNamed('/notifications');
  }

  // Quick action methods
  void sendMoney() {
    Get.toNamed('/send-money');
  }

  void requestMoney() {
    Get.toNamed('/request-money');
  }

  void payBills() {
    Get.toNamed('/pay-bills');
  }

  void scanQR() {
    Get.toNamed('/scan-qr');
  }

  // Calculate savings
  double get savings => totalBalance.value - monthlyExpenses.value;

  // Calculate budget utilization percentage
  double getBudgetPercentage(Budget budget) {
    return (budget.spent / budget.allocated * 100).clamp(0, 100);
  }
}

// Data Models
class Transaction {

  Transaction({
    required this.id,
    required this.title,
    required this.category,
    required this.amount,
    required this.date,
    required this.icon,
    required this.color,
  });
  final String id;
  final String title;
  final String category;
  final double amount;
  final DateTime date;
  final IconData icon;
  final Color color;

  bool get isExpense => amount < 0;
}

class Budget {

  Budget({
    required this.category,
    required this.allocated,
    required this.spent,
    required this.icon,
    required this.color,
  });
  final String category;
  final double allocated;
  final double spent;
  final IconData icon;
  final Color color;

  double get remaining => allocated - spent;
  double get percentage => (spent / allocated * 100).clamp(0, 100);
  bool get isOverBudget => spent > allocated;
}

class SpendingCategory {

  SpendingCategory({
    required this.category,
    required this.amount,
    required this.color,
  });
  final String category;
  final double amount;
  final Color color;
}
