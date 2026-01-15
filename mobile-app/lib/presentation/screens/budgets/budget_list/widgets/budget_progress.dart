import 'package:flutter/material.dart';
import 'package:finance_tracker_mobile/presentation/screens/budgets/budget_list/budget_list_controller.dart';

class BudgetProgress extends StatelessWidget {

  const BudgetProgress({super.key, required this.budget});
  final BudgetModel budget;

  @override
  Widget build(BuildContext context) {
    final percentage = budget.percentage / 100;
    final isOverBudget = budget.isOverBudget;

    Color progressColor;
    if (isOverBudget) {
      progressColor = Colors.red;
    } else if (percentage > 0.9) {
      progressColor = Colors.orange;
    } else if (percentage > 0.7) {
      progressColor = Colors.blue;
    } else {
      progressColor = Colors.green;
    }

    return Column(
      children: [
        // Progress bar with segments
        Stack(
          children: [
            // Background
            Container(
              height: 12,
              decoration: BoxDecoration(
                color: Colors.grey[200],
                borderRadius: BorderRadius.circular(6),
              ),
            ),

            // Progress
            FractionallySizedBox(
              widthFactor: percentage.clamp(0.0, 1.0),
              child: Container(
                height: 12,
                decoration: BoxDecoration(
                  gradient: LinearGradient(
                    colors: [progressColor.withOpacity(0.8), progressColor],
                  ),
                  borderRadius: BorderRadius.circular(6),
                  boxShadow: [
                    BoxShadow(
                      color: progressColor.withOpacity(0.3),
                      blurRadius: 4,
                      offset: const Offset(0, 2),
                    ),
                  ],
                ),
              ),
            ),

            // Warning markers at 70% and 90%
            if (!isOverBudget) ...[
              Positioned(
                left:
                    MediaQuery.of(context).size.width * 0.7 -
                    32, // Adjust for padding
                child: Container(
                  width: 2,
                  height: 12,
                  color: Colors.orange.withOpacity(0.3),
                ),
              ),
              Positioned(
                left:
                    MediaQuery.of(context).size.width * 0.9 -
                    32, // Adjust for padding
                child: Container(
                  width: 2,
                  height: 12,
                  color: Colors.red.withOpacity(0.3),
                ),
              ),
            ],
          ],
        ),

        // Projection indicator (if applicable)
        if (budget.projectedTotal > budget.allocated && !isOverBudget)
          Padding(
            padding: const EdgeInsets.only(top: 8),
            child: Row(
              children: [
                Icon(Icons.trending_up, size: 14, color: Colors.orange[700]),
                const SizedBox(width: 4),
                Expanded(
                  child: Text(
                    'Projected to spend \$${budget.projectedTotal.toStringAsFixed(0)} by end of period',
                    style: TextStyle(
                      fontSize: 11,
                      color: Colors.orange[700],
                      fontStyle: FontStyle.italic,
                    ),
                  ),
                ),
              ],
            ),
          ),
      ],
    );
  }
}
