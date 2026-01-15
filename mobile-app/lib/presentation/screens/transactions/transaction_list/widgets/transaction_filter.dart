import 'package:flutter/material.dart';
import 'package:finance_tracker_mobile/presentation/screens/transactions/transaction_list/transaction_list_controller.dart';
import 'package:finance_tracker_mobile/domain/entities/transaction.dart';

class TransactionFilter extends StatefulWidget {
  const TransactionFilter({super.key, required this.controller});
  final TransactionListController controller;

  @override
  State<TransactionFilter> createState() => _TransactionFilterState();
}

class _TransactionFilterState extends State<TransactionFilter> {
  late String? _selectedCategory;
  late TransactionType? _selectedType;
  late DateTimeRange? _selectedDateRange;

  @override
  void initState() {
    super.initState();
    // Initialize with current values from controller
    _selectedCategory = widget.controller.selectedCategory;
    _selectedType = widget.controller.selectedType;
    _selectedDateRange = widget.controller.dateRange;
  }

  @override
  Widget build(BuildContext context) {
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
                'Filter Transactions',
                style: TextStyle(fontSize: 20, fontWeight: FontWeight.bold),
              ),
              IconButton(
                icon: const Icon(Icons.close),
                onPressed: () => Navigator.of(context).pop(),
              ),
            ],
          ),
          const SizedBox(height: 24),

          // Transaction Type
          const Text(
            'Transaction Type',
            style: TextStyle(fontSize: 16, fontWeight: FontWeight.w600),
          ),
          const SizedBox(height: 12),
          Wrap(
            spacing: 8,
            children: [
              _buildTypeFilterChip('All', null),
              _buildTypeFilterChip('Income', TransactionType.income),
              _buildTypeFilterChip('Expense', TransactionType.expense),
            ],
          ),
          const SizedBox(height: 24),

          // Category
          const Text(
            'Category',
            style: TextStyle(fontSize: 16, fontWeight: FontWeight.w600),
          ),
          const SizedBox(height: 12),
          Wrap(
            spacing: 8,
            runSpacing: 8,
            children: [
              _buildCategoryFilterChip('All', null),
              _buildCategoryFilterChip('Food', 'Food'),
              _buildCategoryFilterChip('Transportation', 'Transportation'),
              _buildCategoryFilterChip('Entertainment', 'Entertainment'),
              _buildCategoryFilterChip('Shopping', 'Shopping'),
              _buildCategoryFilterChip('Utilities', 'Utilities'),
              _buildCategoryFilterChip('Health', 'Health'),
              _buildCategoryFilterChip('Income', 'Income'),
            ],
          ),
          const SizedBox(height: 24),

          // Date Range
          const Text(
            'Date Range',
            style: TextStyle(fontSize: 16, fontWeight: FontWeight.w600),
          ),
          const SizedBox(height: 12),
          OutlinedButton.icon(
            onPressed: () => _selectDateRange(context),
            icon: const Icon(Icons.calendar_today),
            label: Text(
              _selectedDateRange == null
                  ? 'Select Date Range'
                  : '\${_formatDate(_selectedDateRange!.start)} - \${_formatDate(_selectedDateRange!.end)}',
            ),
            style: OutlinedButton.styleFrom(
              padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
            ),
          ),
          const SizedBox(height: 32),

          // Action buttons
          Row(
            children: [
              Expanded(
                child: OutlinedButton(
                  onPressed: () {
                    widget.controller.clearAllFilters();
                    Navigator.of(context).pop();
                  },
                  style: OutlinedButton.styleFrom(
                    padding: const EdgeInsets.symmetric(vertical: 16),
                  ),
                  child: const Text('Clear All'),
                ),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: ElevatedButton(
                  onPressed: () {
                    // Apply filters
                    widget.controller.setSelectedCategory(_selectedCategory);
                    widget.controller.setSelectedType(_selectedType);
                    widget.controller.setDateRange(_selectedDateRange);
                    Navigator.of(context).pop();
                  },
                  style: ElevatedButton.styleFrom(
                    padding: const EdgeInsets.symmetric(vertical: 16),
                  ),
                  child: const Text('Apply Filters'),
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }

  Widget _buildTypeFilterChip(String label, TransactionType? typeValue) {
    bool isSelected = typeValue == _selectedType;
    if (label == 'All') {
      isSelected = _selectedType == null;
    }

    return ChoiceChip(
      label: Text(label),
      selected: isSelected,
      onSelected: (selected) {
        setState(() {
          if (label == 'All' || !selected) {
            _selectedType = null;
          } else {
            _selectedType = typeValue;
          }
        });
      },
      selectedColor: Colors.blue[100],
      labelStyle: TextStyle(color: isSelected ? Colors.blue : Colors.black87),
    );
  }

  Widget _buildCategoryFilterChip(String label, String? categoryValue) {
    bool isSelected = categoryValue == _selectedCategory;
    if (label == 'All') {
      isSelected = _selectedCategory == null;
    }

    return ChoiceChip(
      label: Text(label),
      selected: isSelected,
      onSelected: (selected) {
        setState(() {
          if (label == 'All' || !selected) {
            _selectedCategory = null;
          } else {
            _selectedCategory = categoryValue;
          }
        });
      },
      selectedColor: Colors.blue[100],
      labelStyle: TextStyle(color: isSelected ? Colors.blue : Colors.black87),
    );
  }

  Future<void> _selectDateRange(BuildContext context) async {
    final DateTimeRange? picked = await showDateRangePicker(
      context: context,
      firstDate: DateTime(2020),
      lastDate: DateTime.now(),
      initialDateRange: _selectedDateRange,
    );

    if (picked != null) {
      setState(() {
        _selectedDateRange = picked;
      });
    }
  }

  String _formatDate(DateTime date) {
    return '\${date.month}/\${date.day}/\${date.year}';
  }
}
