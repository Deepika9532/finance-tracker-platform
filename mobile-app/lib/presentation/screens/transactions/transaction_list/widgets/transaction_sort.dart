import 'package:flutter/material.dart';
import 'package:finance_tracker_mobile/presentation/screens/transactions/transaction_list/transaction_list_controller.dart';

class TransactionSort extends StatelessWidget {
  const TransactionSort({super.key, required this.controller});
  final TransactionListController controller;

  @override
  Widget build(BuildContext context) {
    final sortOptions = [
      'Date (Newest)',
      'Date (Oldest)',
      'Amount (High to Low)',
      'Amount (Low to High)',
      'Category',
    ];

    return Container(
      decoration: const BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.vertical(top: Radius.circular(20)),
      ),
      padding: const EdgeInsets.all(24),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              const Text(
                'Sort By',
                style: TextStyle(fontSize: 20, fontWeight: FontWeight.bold),
              ),
              IconButton(
                icon: const Icon(Icons.close),
                onPressed: () => Navigator.of(context).pop(),
              ),
            ],
          ),
          const SizedBox(height: 16),
          ...sortOptions.map((option) {
            return RadioListTile<String>(
              title: Text(option),
              value: option,
              groupValue: controller.sortBy,
              onChanged: (value) {
                if (value != null) {
                  controller.setSortBy(value);
                  Navigator.of(context).pop();
                }
              },
              activeColor: Colors.blue,
              contentPadding: EdgeInsets.zero,
            );
          }),
        ],
      ),
    );
  }
}
