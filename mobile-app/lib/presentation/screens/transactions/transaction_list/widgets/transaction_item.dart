import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'package:finance_tracker_mobile/domain/entities/transaction.dart';

// Helper method to get color based on transaction type
Color _getColorForTransactionType(TransactionType type) {
  switch (type) {
    case TransactionType.income:
      return Colors.green;
    case TransactionType.expense:
      return Colors.red;
    case TransactionType.transfer:
      return Colors.blue;
  }
}

// Helper method to get icon based on category
IconData _getIconForCategory(String? category) {
  if (category == null) return Icons.category;

  switch (category.toLowerCase()) {
    case 'food':
    case 'groceries':
      return Icons.restaurant;
    case 'transportation':
    case 'car':
      return Icons.directions_car;
    case 'entertainment':
    case 'movies':
      return Icons.movie;
    case 'shopping':
    case 'retail':
      return Icons.shopping_bag;
    case 'utilities':
    case 'electricity':
    case 'gas':
      return Icons.electrical_services;
    case 'health':
    case 'medical':
      return Icons.medical_information;
    case 'income':
    case 'salary':
    case 'salary deposit':
      return Icons.account_balance_wallet;
    default:
      return Icons.category;
  }
}

class TransactionItem extends StatelessWidget {
  const TransactionItem({
    super.key,
    required this.transaction,
    required this.onTap,
  });
  final Transaction transaction;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final color = _getColorForTransactionType(transaction.type);
    final icon = _getIconForCategory(transaction.categoryId);
    final formattedAmount = NumberFormat.currency(
      locale: 'en_US',
      symbol: r'\$',
    ).format(transaction.amount.abs());
    final amountSign = transaction.type == TransactionType.income ? '+' : '-';

    return Container(
      margin: const EdgeInsets.only(bottom: 12),
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(12),
        boxShadow: [
          BoxShadow(
            color: Colors.grey.withOpacity(0.1),
            blurRadius: 8,
            offset: const Offset(0, 2),
          ),
        ],
      ),
      child: ListTile(
        contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
        onTap: onTap,
        leading: Container(
          padding: const EdgeInsets.all(12),
          decoration: BoxDecoration(
            color: color.withOpacity(0.1),
            borderRadius: BorderRadius.circular(12),
          ),
          child: Icon(icon, color: color, size: 24),
        ),
        title: Text(
          transaction.description ?? 'Untitled Transaction',
          style: const TextStyle(
            fontSize: 15,
            fontWeight: FontWeight.w600,
            color: Colors.black87,
          ),
        ),
        subtitle: Padding(
          padding: const EdgeInsets.only(top: 4),
          child: Row(
            children: [
              Text(
                transaction.categoryId.isEmpty
                    ? 'Uncategorized'
                    : transaction.categoryId,
                style: TextStyle(fontSize: 13, color: Colors.grey[600]),
              ),
              const SizedBox(width: 8),
              Container(
                width: 3,
                height: 3,
                decoration: BoxDecoration(
                  color: Colors.grey[400],
                  shape: BoxShape.circle,
                ),
              ),
              const SizedBox(width: 8),
              Text(
                DateFormat('hh:mm a').format(transaction.date),
                style: TextStyle(fontSize: 13, color: Colors.grey[600]),
              ),
            ],
          ),
        ),
        trailing: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          crossAxisAlignment: CrossAxisAlignment.end,
          children: [
            Text(
              '\${amountSign}\${formattedAmount}',
              style: TextStyle(
                fontSize: 16,
                fontWeight: FontWeight.bold,
                color: transaction.type == TransactionType.income
                    ? Colors.green[600]
                    : Colors.red[600],
              ),
            ),
            const SizedBox(height: 4),
            Container(
              padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 2),
              decoration: BoxDecoration(
                color: transaction.type == TransactionType.income
                    ? Colors.green[50]
                    : Colors.red[50],
                borderRadius: BorderRadius.circular(4),
              ),
              child: Text(
                transaction.type == TransactionType.income
                    ? 'Income'
                    : 'Expense',
                style: TextStyle(
                  fontSize: 10,
                  color: transaction.type == TransactionType.income
                      ? Colors.green[700]
                      : Colors.red[700],
                  fontWeight: FontWeight.w500,
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
