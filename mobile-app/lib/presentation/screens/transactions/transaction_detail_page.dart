// ignore_for_file: deprecated_member_use

import 'package:auto_route/auto_route.dart';
import 'package:flutter/material.dart';
import 'package:finance_tracker_mobile/domain/entities/transaction.dart';
import 'package:intl/intl.dart';

@RoutePage()
class TransactionDetailPage extends StatefulWidget {
  const TransactionDetailPage({super.key, @pathParam required this.id});

  final String id;

  @override
  State<TransactionDetailPage> createState() => _TransactionDetailPageState();
}

class _TransactionDetailPageState extends State<TransactionDetailPage> {
  // Mock transaction data - in a real app, this would come from a repository
  Transaction? _transaction;

  @override
  void initState() {
    super.initState();
    _loadTransaction();
  }

  void _loadTransaction() {
    // Simulate loading transaction from repository
    // In a real app, you would fetch from your repository
    WidgetsBinding.instance.addPostFrameCallback((_) {
      setState(() {
        _transaction = _getMockTransaction(widget.id);
      });
    });
  }

  Transaction _getMockTransaction(String id) {
    return Transaction(
      id: id,
      amount: -125.50,
      type: TransactionType.expense,
      categoryId: 'food',
      accountId: 'checking',
      date: DateTime.now().subtract(const Duration(hours: 2)),
      description: 'Weekly grocery shopping at Walmart',
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Transaction Details'), elevation: 0),
      body: _transaction == null
          ? const Center(child: CircularProgressIndicator())
          : Padding(
              padding: const EdgeInsets.all(16.0),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  // Amount and type header
                  _buildHeader(context),
                  const SizedBox(height: 24),
                  // Main details
                  _buildMainDetails(),
                  const SizedBox(height: 24),
                  // Additional details
                  _buildAdditionalDetails(),
                  const SizedBox(height: 24),
                  // Action buttons
                  _buildActionButtons(),
                ],
              ),
            ),
    );
  }

  Widget _buildHeader(BuildContext context) {
    if (_transaction == null) return const SizedBox.shrink();

    final transaction = _transaction!;
    final formattedAmount = NumberFormat.currency(
      locale: 'en_US',
      symbol: r'\$',
    ).format(transaction.amount.abs());
    final isIncome = transaction.type == TransactionType.income;
    final amountColor = isIncome ? Colors.green : Colors.red;
    final amountSign = isIncome ? '+' : '-';

    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(24),
      decoration: BoxDecoration(
        color: Theme.of(context).cardColor,
        borderRadius: BorderRadius.circular(16),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withOpacity(0.05),
            blurRadius: 10,
            offset: const Offset(0, 5),
          ),
        ],
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            '$amountSign$formattedAmount',
            style: TextStyle(
              fontSize: 32,
              fontWeight: FontWeight.bold,
              color: amountColor,
            ),
          ),
          const SizedBox(height: 8),
          Text(
            transaction.description ?? 'Transaction',
            style: const TextStyle(fontSize: 20, fontWeight: FontWeight.w600),
          ),
          const SizedBox(height: 8),
          Row(
            children: [
              Icon(
                transaction.type == TransactionType.income
                    ? Icons.arrow_downward
                    : Icons.arrow_upward,
                color: amountColor,
                size: 16,
              ),
              const SizedBox(width: 4),
              Text(
                transaction.type == TransactionType.income
                    ? 'Income'
                    : 'Expense',
                style: TextStyle(color: amountColor, fontSize: 14),
              ),
              const Spacer(),
              Text(
                DateFormat('MMM dd, yyyy hh:mm a').format(transaction.date),
                style: const TextStyle(color: Colors.grey, fontSize: 14),
              ),
            ],
          ),
        ],
      ),
    );
  }

  Widget _buildMainDetails() {
    if (_transaction == null) return const SizedBox.shrink();

    final transaction = _transaction!;

    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              'Details',
              style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 16),
            _buildDetailRow('Category ID', transaction.categoryId),
            _buildDetailRow('Account ID', transaction.accountId),
            if (transaction.description != null)
              _buildDetailRow('Description', transaction.description!),
          ],
        ),
      ),
    );
  }

  Widget _buildAdditionalDetails() {
    if (_transaction == null) return const SizedBox.shrink();

    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              'Additional Info',
              style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 16),
            // Additional fields not available in mobile Transaction entity
            // Location, tags, payment method, recurring info, timestamps
            // are not part of the simplified mobile entity model
          ],
        ),
      ),
    );
  }

  Widget _buildDetailRow(String label, String value) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 12),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          SizedBox(
            width: 100,
            child: Text(
              label,
              style: const TextStyle(
                fontWeight: FontWeight.w500,
                color: Colors.grey,
              ),
            ),
          ),
          const SizedBox(width: 12),
          Expanded(child: Text(value, style: const TextStyle(fontSize: 16))),
        ],
      ),
    );
  }

  Widget _buildActionButtons() {
    return Row(
      children: [
        Expanded(
          child: OutlinedButton(
            onPressed: () {
              // Implement edit functionality
              print('Edit transaction');
            },
            style: OutlinedButton.styleFrom(
              padding: const EdgeInsets.symmetric(vertical: 16),
              side: BorderSide(color: Colors.grey.shade300),
              shape: RoundedRectangleBorder(
                borderRadius: BorderRadius.circular(12),
              ),
            ),
            child: const Text('Edit'),
          ),
        ),
        const SizedBox(width: 12),
        Expanded(
          child: OutlinedButton(
            onPressed: () {
              // Implement delete functionality
              _confirmDelete();
            },
            style: OutlinedButton.styleFrom(
              foregroundColor: Colors.red,
              side: const BorderSide(color: Colors.red),
              padding: const EdgeInsets.symmetric(vertical: 16),
              shape: RoundedRectangleBorder(
                borderRadius: BorderRadius.circular(12),
              ),
            ),
            child: const Text('Delete'),
          ),
        ),
      ],
    );
  }

  void _confirmDelete() {
    showDialog(
      context: context,
      builder: (BuildContext context) {
        return AlertDialog(
          title: const Text('Confirm Delete'),
          content: const Text(
            'Are you sure you want to delete this transaction?',
          ),
          actions: [
            TextButton(
              onPressed: () {
                Navigator.of(context).pop();
              },
              child: const Text('Cancel'),
            ),
            TextButton(
              onPressed: () {
                // Implement actual delete
                Navigator.of(context).pop();
                ScaffoldMessenger.of(context).showSnackBar(
                  const SnackBar(
                    content: Text('Transaction deleted'),
                    backgroundColor: Colors.green,
                  ),
                );
              },
              child: const Text('Delete', style: TextStyle(color: Colors.red)),
            ),
          ],
        );
      },
    );
  }
}
