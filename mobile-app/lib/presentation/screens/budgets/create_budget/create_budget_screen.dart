import 'package:flutter/material.dart';
import 'package:get/get.dart';
import 'package:finance_tracker_mobile/presentation/screens/budgets/create_budget/create_budget_controller.dart';
import 'package:finance_tracker_mobile/presentation/screens/budgets/create_budget/widgets/budget_form.dart';

class CreateBudgetScreen extends StatelessWidget {
  const CreateBudgetScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final controller = Get.put(CreateBudgetController());

    return Scaffold(
      backgroundColor: Colors.grey[50],
      appBar: AppBar(
        elevation: 0,
        backgroundColor: Colors.white,
        title: const Text(
          'Create Budget',
          style: TextStyle(color: Colors.black87, fontWeight: FontWeight.bold),
        ),
        iconTheme: const IconThemeData(color: Colors.black87),
        actions: [
          TextButton(
            onPressed: controller.saveBudget,
            child: Obx(
              () => controller.isSaving.value
                  ? const SizedBox(
                      width: 20,
                      height: 20,
                      child: CircularProgressIndicator(strokeWidth: 2),
                    )
                  : const Text(
                      'Save',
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
            // Info Card
            Container(
              margin: const EdgeInsets.all(16),
              padding: const EdgeInsets.all(16),
              decoration: BoxDecoration(
                color: Colors.blue[50],
                borderRadius: BorderRadius.circular(12),
                border: Border.all(color: Colors.blue[200]!),
              ),
              child: Row(
                children: [
                  Icon(Icons.info_outline, color: Colors.blue[700]),
                  const SizedBox(width: 12),
                  Expanded(
                    child: Text(
                      'Set a spending limit for a category to track your expenses',
                      style: TextStyle(fontSize: 13, color: Colors.blue[900]),
                    ),
                  ),
                ],
              ),
            ),

            // Budget Form
            const BudgetForm(),

            // Templates (Optional)
            Padding(
              padding: const EdgeInsets.all(16),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  const Text(
                    'Quick Templates',
                    style: TextStyle(
                      fontSize: 16,
                      fontWeight: FontWeight.bold,
                      color: Colors.black87,
                    ),
                  ),
                  const SizedBox(height: 12),
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      _buildTemplateChip(
                        label: 'Groceries - \$400',
                        onTap: () => controller.applyTemplate('Food', 400),
                      ),
                      _buildTemplateChip(
                        label: 'Gas - \$150',
                        onTap: () =>
                            controller.applyTemplate('Transportation', 150),
                      ),
                      _buildTemplateChip(
                        label: 'Entertainment - \$100',
                        onTap: () =>
                            controller.applyTemplate('Entertainment', 100),
                      ),
                      _buildTemplateChip(
                        label: 'Shopping - \$200',
                        onTap: () => controller.applyTemplate('Shopping', 200),
                      ),
                    ],
                  ),
                ],
              ),
            ),
            const SizedBox(height: 32),
          ],
        ),
      ),
    );
  }

  Widget _buildTemplateChip({
    required String label,
    required VoidCallback onTap,
  }) {
    return ActionChip(
      label: Text(label),
      onPressed: onTap,
      backgroundColor: Colors.white,
      side: BorderSide(color: Colors.grey[300]!),
      avatar: const Icon(Icons.flash_on, size: 18),
    );
  }
}
