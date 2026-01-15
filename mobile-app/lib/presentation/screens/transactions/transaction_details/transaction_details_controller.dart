import 'package:flutter/material.dart';
import 'package:get/get.dart';

class TransactionDetailsController extends GetxController {
  final Rx<TransactionModel?> transaction = Rx<TransactionModel?>(null);

  @override
  void onInit() {
    super.onInit();

    // Get transaction from arguments
    final args = Get.arguments;
    if (args != null) {
      transaction.value = args as TransactionModel;
    }
  }

  // Edit transaction
  void editTransaction() {
    Get.toNamed('/edit-transaction', arguments: transaction.value)?.then((
      result,
    ) {
      if (result == true) {
        // Refresh transaction details if edited
        // In a real app, you would fetch updated data from API
        Get.back(); // Go back to previous screen
      }
    });
  }

  // Delete transaction
  Future<void> deleteTransaction() async {
    final confirmed = await Get.dialog<bool>(
      AlertDialog(
        title: const Text('Delete Transaction'),
        content: const Text(
          'Are you sure you want to delete this transaction? This action cannot be undone.',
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
        print('Deleting transaction ${transaction.value?.id}');

        Get.back(result: true); // Go back to transaction list

        Get.snackbar(
          'Success',
          'Transaction deleted successfully',
          snackPosition: SnackPosition.BOTTOM,
          backgroundColor: Colors.green[100],
          duration: const Duration(seconds: 2),
        );
      } catch (e) {
        Get.snackbar(
          'Error',
          'Failed to delete transaction: $e',
          snackPosition: SnackPosition.BOTTOM,
          backgroundColor: Colors.red[100],
        );
      }
    }
  }
}

// Transaction Model (should match the one in transaction_list_controller)
class TransactionModel {

  TransactionModel({
    required this.id,
    required this.title,
    required this.category,
    required this.amount,
    required this.date,
    required this.description,
    required this.icon,
    required this.color,
  });
  final String id;
  final String title;
  final String category;
  final double amount;
  final DateTime date;
  final String description;
  final IconData icon;
  final Color color;

  bool get isExpense => amount < 0;
  bool get isIncome => amount > 0;
}
