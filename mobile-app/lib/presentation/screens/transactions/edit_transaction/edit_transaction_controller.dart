import 'package:flutter/material.dart';
import 'package:get/get.dart';
import 'package:finance_tracker_mobile/presentation/screens/transactions/add_transaction/add_transaction_controller.dart';

class EditTransactionController extends AddTransactionController {
  late final dynamic transaction;

  @override
  void onInit() {
    super.onInit();

    // Get transaction from arguments
    transaction = Get.arguments;

    if (transaction != null) {
      // Populate form with existing transaction data
      titleController.text = transaction.title ?? '';
      amountController.text = transaction.amount.abs().toString();
      descriptionController.text = transaction.description ?? '';
      selectedDate.value = transaction.date ?? DateTime.now();
      selectedCategory.value = transaction.category ?? '';
      transactionType.value = transaction.amount >= 0 ? 'Income' : 'Expense';

      // Set category color and icon if available
      final categoryData = _findCategoryData(transaction.category);
      if (categoryData != null) {
        selectedCategoryColor.value = categoryData['color'];
      }
    }
  }

  Map<String, dynamic>? _findCategoryData(String categoryName) {
    // Search in both expense and income categories
    for (var category in [...expenseCategories, ...incomeCategories]) {
      if (category['name'] == categoryName) {
        return category;
      }
    }
    return null;
  }

  // Update transaction
  Future<void> updateTransaction() async {
    if (!formKey.currentState!.validate()) {
      return;
    }

    if (selectedCategory.value.isEmpty) {
      Get.snackbar(
        'Error',
        'Please select a category',
        snackPosition: SnackPosition.BOTTOM,
        backgroundColor: Colors.red[100],
      );
      return;
    }

    if (amountController.text.isEmpty) {
      Get.snackbar(
        'Error',
        'Please enter an amount',
        snackPosition: SnackPosition.BOTTOM,
        backgroundColor: Colors.red[100],
      );
      return;
    }

    isSaving.value = true;

    try {
      // Simulate API call
      await Future.delayed(const Duration(seconds: 1));

      final amount = double.parse(amountController.text);
      final finalAmount = transactionType.value == 'Expense' ? -amount : amount;

      // Here you would typically update in database/API
      print('Updating transaction ${transaction.id}:');
      print('Title: ${titleController.text}');
      print('Amount: $finalAmount');
      print('Category: ${selectedCategory.value}');
      print('Date: ${selectedDate.value}');
      print('Description: ${descriptionController.text}');

      Get.back(result: true);

      Get.snackbar(
        'Success',
        'Transaction updated successfully',
        snackPosition: SnackPosition.BOTTOM,
        backgroundColor: Colors.green[100],
        duration: const Duration(seconds: 2),
      );
    } catch (e) {
      Get.snackbar(
        'Error',
        'Failed to update transaction: $e',
        snackPosition: SnackPosition.BOTTOM,
        backgroundColor: Colors.red[100],
      );
    } finally {
      isSaving.value = false;
    }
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
        print('Deleting transaction ${transaction.id}');

        Get.back(result: true);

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
