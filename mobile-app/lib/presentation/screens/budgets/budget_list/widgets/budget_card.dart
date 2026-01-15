import 'package:flutter/material.dart';
import 'package:finance_tracker_mobile/presentation/screens/budgets/budget_list/budget_list_controller.dart';
import 'package:finance_tracker_mobile/presentation/screens/budgets/budget_list/widgets/budget_progress.dart';

class BudgetCard extends StatelessWidget {

  const BudgetCard({super.key, required this.budget, required this.onTap});
  final BudgetModel budget;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final percentage = budget.percentage;
    final isOverBudget = budget.isOverBudget;

    Color statusColor;
    String statusText;

    switch (budget.status) {
      case BudgetStatus.good:
        statusColor = Colors.green;
        statusText = 'On Track';
        break;
      case BudgetStatus.onTrack:
        statusColor = Colors.blue;
        statusText = 'Doing Well';
        break;
      case BudgetStatus.warning:
        statusColor = Colors.orange;
        statusText = 'Almost There';
        break;
      case BudgetStatus.exceeded:
        statusColor = Colors.red;
        statusText = 'Over Budget';
        break;
    }

    return Container(
      margin: const EdgeInsets.only(bottom: 16),
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(16),
        boxShadow: [
          BoxShadow(
            color: Colors.grey.withOpacity(0.1),
            blurRadius: 10,
            offset: const Offset(0, 4),
          ),
        ],
      ),
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(16),
        child: Padding(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Row(
                children: [
                  Container(
                    padding: const EdgeInsets.all(12),
                    decoration: BoxDecoration(
                      color: budget.color.withOpacity(0.1),
                      borderRadius: BorderRadius.circular(12),
                    ),
                    child: Icon(budget.icon, color: budget.color, size: 24),
                  ),
                  const SizedBox(width: 12),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          budget.category,
                          style: const TextStyle(
                            fontSize: 16,
                            fontWeight: FontWeight.w600,
                            color: Colors.black87,
                          ),
                        ),
                        const SizedBox(height: 4),
                        Row(
                          children: [
                            Container(
                              padding: const EdgeInsets.symmetric(
                                horizontal: 8,
                                vertical: 2,
                              ),
                              decoration: BoxDecoration(
                                color: statusColor.withOpacity(0.1),
                                borderRadius: BorderRadius.circular(4),
                              ),
                              child: Text(
                                statusText,
                                style: TextStyle(
                                  fontSize: 11,
                                  color: statusColor,
                                  fontWeight: FontWeight.w500,
                                ),
                              ),
                            ),
                            const SizedBox(width: 8),
                            Text(
                              '${budget.daysRemaining} days left',
                              style: TextStyle(
                                fontSize: 11,
                                color: Colors.grey[600],
                              ),
                            ),
                          ],
                        ),
                      ],
                    ),
                  ),
                  Column(
                    crossAxisAlignment: CrossAxisAlignment.end,
                    children: [
                      Text(
                        '\$${budget.spent.toStringAsFixed(0)}',
                        style: TextStyle(
                          fontSize: 18,
                          fontWeight: FontWeight.bold,
                          color: isOverBudget
                              ? Colors.red[600]
                              : Colors.black87,
                        ),
                      ),
                      Text(
                        'of \$${budget.allocated.toStringAsFixed(0)}',
                        style: TextStyle(fontSize: 12, color: Colors.grey[600]),
                      ),
                    ],
                  ),
                ],
              ),
              const SizedBox(height: 16),

              // Progress Bar
              BudgetProgress(budget: budget),

              const SizedBox(height: 12),

              // Additional Info
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  _buildInfoItem(
                    icon: Icons.trending_down,
                    label: 'Remaining',
                    value: isOverBudget
                        ? '-\$${budget.remaining.abs().toStringAsFixed(0)}'
                        : '\$${budget.remaining.toStringAsFixed(0)}',
                    color: isOverBudget ? Colors.red : Colors.green,
                  ),
                  _buildInfoItem(
                    icon: Icons.pie_chart,
                    label: 'Used',
                    value: '${percentage.toStringAsFixed(0)}%',
                    color: statusColor,
                  ),
                  _buildInfoItem(
                    icon: Icons.calendar_today,
                    label: 'Daily Avg',
                    value: '\$${budget.dailyAverage.toStringAsFixed(0)}',
                    color: Colors.blue,
                  ),
                ],
              ),

              if (isOverBudget)
                Padding(
                  padding: const EdgeInsets.only(top: 12),
                  child: Container(
                    padding: const EdgeInsets.all(12),
                    decoration: BoxDecoration(
                      color: Colors.red[50],
                      borderRadius: BorderRadius.circular(8),
                      border: Border.all(color: Colors.red[200]!),
                    ),
                    child: Row(
                      children: [
                        Icon(
                          Icons.warning_rounded,
                          size: 16,
                          color: Colors.red[700],
                        ),
                        const SizedBox(width: 8),
                        Expanded(
                          child: Text(
                            'You\'ve exceeded this budget by \$${budget.remaining.abs().toStringAsFixed(2)}',
                            style: TextStyle(
                              fontSize: 12,
                              color: Colors.red[700],
                              fontWeight: FontWeight.w500,
                            ),
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildInfoItem({
    required IconData icon,
    required String label,
    required String value,
    required Color color,
  }) {
    return Row(
      mainAxisSize: MainAxisSize.min,
      children: [
        Icon(icon, size: 14, color: color),
        const SizedBox(width: 4),
        Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              label,
              style: TextStyle(fontSize: 10, color: Colors.grey[600]),
            ),
            Text(
              value,
              style: TextStyle(
                fontSize: 12,
                fontWeight: FontWeight.w600,
                color: color,
              ),
            ),
          ],
        ),
      ],
    );
  }
}
