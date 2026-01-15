import 'package:flutter/material.dart';
import 'package:get/get.dart';
import 'package:finance_tracker_mobile/presentation/screens/transactions/edit_transaction/edit_transaction_controller.dart';
import 'package:finance_tracker_mobile/presentation/screens/transactions/add_transaction/widgets/transaction_form.dart';
import 'package:finance_tracker_mobile/presentation/screens/transactions/add_transaction/widgets/amount_input.dart';
import 'package:finance_tracker_mobile/presentation/screens/transactions/add_transaction/widgets/category_selector.dart';

class EditTransactionScreen extends StatelessWidget {
  const EditTransactionScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final controller = Get.put(EditTransactionController());

    return Scaffold(
      backgroundColor: Colors.grey[50],
      appBar: AppBar(
        elevation: 0,
        backgroundColor: Colors.white,
        title: const Text(
          'Edit Transaction',
          style: TextStyle(color: Colors.black87, fontWeight: FontWeight.bold),
        ),
        iconTheme: const IconThemeData(color: Colors.black87),
        actions: [
          IconButton(
            icon: const Icon(Icons.delete, color: Colors.red),
            onPressed: controller.deleteTransaction,
          ),
          TextButton(
            onPressed: controller.updateTransaction,
            child: Obx(
              () => controller.isSaving.value
                  ? const SizedBox(
                      width: 20,
                      height: 20,
                      child: CircularProgressIndicator(strokeWidth: 2),
                    )
                  : const Text(
                      'Update',
                      style: TextStyle(
                        fontSize: 16,
                        fontWeight: FontWeight.w600,
                      ),
                    ),
            ),
          ),
        ],
      ),
      body: SingleChildScrollView(
        child: Column(
          children: [
            // Transaction Type Toggle
            Container(
              margin: const EdgeInsets.all(16),
              padding: const EdgeInsets.all(4),
              decoration: BoxDecoration(
                color: Colors.white,
                borderRadius: BorderRadius.circular(12),
              ),
              child: Obx(
                () => Row(
                  children: [
                    Expanded(
                      child: _buildTypeButton(
                        label: 'Expense',
                        isSelected:
                            controller.transactionType.value == 'Expense',
                        onTap: () =>
                            controller.transactionType.value = 'Expense',
                        color: Colors.red,
                      ),
                    ),
                    Expanded(
                      child: _buildTypeButton(
                        label: 'Income',
                        isSelected:
                            controller.transactionType.value == 'Income',
                        onTap: () =>
                            controller.transactionType.value = 'Income',
                        color: Colors.green,
                      ),
                    ),
                  ],
                ),
              ),
            ),

            // Use the same form components from Add Transaction
            const TransactionForm(),
          ],
        ),
      ),
    );
  }

  Widget _buildTypeButton({
    required String label,
    required bool isSelected,
    required VoidCallback onTap,
    required Color color,
  }) {
    return GestureDetector(
      onTap: onTap,
      child: Container(
        padding: const EdgeInsets.symmetric(vertical: 12),
        decoration: BoxDecoration(
          color: isSelected ? color.withOpacity(0.1) : Colors.transparent,
          borderRadius: BorderRadius.circular(8),
        ),
        child: Text(
          label,
          textAlign: TextAlign.center,
          style: TextStyle(
            fontSize: 16,
            fontWeight: FontWeight.w600,
            color: isSelected ? color : Colors.grey[600],
          ),
        ),
      ),
    );
  }
}
