import 'package:flutter/material.dart';
import 'package:get/get.dart';
import 'package:intl/intl.dart';
import 'package:finance_tracker_mobile/presentation/screens/transactions/add_transaction/add_transaction_controller.dart';
import 'package:finance_tracker_mobile/presentation/screens/transactions/add_transaction/widgets/amount_input.dart';
import 'package:finance_tracker_mobile/presentation/screens/transactions/add_transaction/widgets/category_selector.dart';

class TransactionForm extends StatelessWidget {
  const TransactionForm({super.key});

  @override
  Widget build(BuildContext context) {
    final controller = Get.find<AddTransactionController>();

    return Form(
      key: controller.formKey,
      child: Column(
        children: [
          // Amount Input
          const AmountInput(),
          const SizedBox(height: 16),

          // Title
          Container(
            margin: const EdgeInsets.symmetric(horizontal: 16),
            padding: const EdgeInsets.all(16),
            decoration: BoxDecoration(
              color: Colors.white,
              borderRadius: BorderRadius.circular(12),
            ),
            child: TextFormField(
              controller: controller.titleController,
              decoration: const InputDecoration(
                labelText: 'Title',
                hintText: 'Enter transaction title',
                border: InputBorder.none,
                icon: Icon(Icons.title),
              ),
              validator: (value) {
                if (value == null || value.isEmpty) {
                  return 'Please enter a title';
                }
                return null;
              },
            ),
          ),
          const SizedBox(height: 16),

          // Category Selector
          const CategorySelector(),
          const SizedBox(height: 16),

          // Date Picker
          Container(
            margin: const EdgeInsets.symmetric(horizontal: 16),
            padding: const EdgeInsets.all(16),
            decoration: BoxDecoration(
              color: Colors.white,
              borderRadius: BorderRadius.circular(12),
            ),
            child: InkWell(
              onTap: () => controller.selectDate(context),
              child: Row(
                children: [
                  const Icon(Icons.calendar_today, color: Colors.grey),
                  const SizedBox(width: 16),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          'Date',
                          style: TextStyle(
                            fontSize: 12,
                            color: Colors.grey[600],
                          ),
                        ),
                        const SizedBox(height: 4),
                        Obx(
                          () => Text(
                            DateFormat(
                              'MMMM dd, yyyy',
                            ).format(controller.selectedDate.value),
                            style: const TextStyle(
                              fontSize: 16,
                              fontWeight: FontWeight.w500,
                            ),
                          ),
                        ),
                      ],
                    ),
                  ),
                  const Icon(Icons.arrow_forward_ios, size: 16),
                ],
              ),
            ),
          ),
          const SizedBox(height: 16),

          // Description
          Container(
            margin: const EdgeInsets.symmetric(horizontal: 16),
            padding: const EdgeInsets.all(16),
            decoration: BoxDecoration(
              color: Colors.white,
              borderRadius: BorderRadius.circular(12),
            ),
            child: TextFormField(
              controller: controller.descriptionController,
              decoration: const InputDecoration(
                labelText: 'Description (Optional)',
                hintText: 'Add notes about this transaction',
                border: InputBorder.none,
                icon: Icon(Icons.note),
              ),
              maxLines: 3,
              minLines: 1,
            ),
          ),
          const SizedBox(height: 32),
        ],
      ),
    );
  }
}
