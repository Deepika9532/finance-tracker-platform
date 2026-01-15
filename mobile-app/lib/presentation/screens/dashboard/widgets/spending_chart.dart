import 'package:flutter/material.dart';
import 'package:get/get.dart';
import 'dart:math' as math;
import 'package:finance_tracker_mobile/presentation/screens/dashboard/dashboard_controller.dart';

class SpendingChart extends StatelessWidget {
  const SpendingChart({super.key});

  @override
  Widget build(BuildContext context) {
    final controller = Get.find<DashboardController>();

    return Obx(
      () => Container(
        padding: const EdgeInsets.all(20),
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
        child: controller.spendingData.isEmpty
            ? const Center(
                child: Padding(
                  padding: EdgeInsets.all(40.0),
                  child: Text('No spending data available'),
                ),
              )
            : Column(
                children: [
                  SizedBox(
                    height: 200,
                    child: Row(
                      children: [
                        // Pie Chart
                        Expanded(
                          flex: 2,
                          child: CustomPaint(
                            painter: PieChartPainter(
                              data: controller.spendingData.value,
                            ),
                            child: const SizedBox.expand(),
                          ),
                        ),
                        const SizedBox(width: 20),
                        // Legend
                        Expanded(
                          flex: 2,
                          child: Column(
                            mainAxisAlignment: MainAxisAlignment.center,
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: controller.spendingData.map((category) {
                              final total = controller.spendingData
                                  .fold<double>(
                                    0,
                                    (sum, item) => sum + item.amount,
                                  );
                              final percentage =
                                  (category.amount / total * 100);
                              return Padding(
                                padding: const EdgeInsets.only(bottom: 12),
                                child: _buildLegendItem(
                                  color: category.color,
                                  label: category.category,
                                  amount: category.amount,
                                  percentage: percentage,
                                ),
                              );
                            }).toList(),
                          ),
                        ),
                      ],
                    ),
                  ),
                  const SizedBox(height: 20),
                  Divider(color: Colors.grey[200]),
                  const SizedBox(height: 12),
                  Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      Text(
                        'Total Spending',
                        style: TextStyle(fontSize: 14, color: Colors.grey[600]),
                      ),
                      Text(
                        '\$${controller.spendingData.fold<double>(0, (sum, item) => sum + item.amount).toStringAsFixed(2)}',
                        style: const TextStyle(
                          fontSize: 18,
                          fontWeight: FontWeight.bold,
                          color: Colors.black87,
                        ),
                      ),
                    ],
                  ),
                ],
              ),
      ),
    );
  }

  Widget _buildLegendItem({
    required Color color,
    required String label,
    required double amount,
    required double percentage,
  }) {
    return Row(
      children: [
        Container(
          width: 12,
          height: 12,
          decoration: BoxDecoration(color: color, shape: BoxShape.circle),
        ),
        const SizedBox(width: 8),
        Expanded(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                label,
                style: const TextStyle(
                  fontSize: 12,
                  fontWeight: FontWeight.w500,
                ),
              ),
              Text(
                '\$${amount.toStringAsFixed(0)} (${percentage.toStringAsFixed(0)}%)',
                style: TextStyle(fontSize: 10, color: Colors.grey[600]),
              ),
            ],
          ),
        ),
      ],
    );
  }
}

class PieChartPainter extends CustomPainter {
  PieChartPainter({required this.data});
  final List<SpendingCategory> data;

  @override
  void paint(Canvas canvas, Size size) {
    if (data.isEmpty) return;

    final center = Offset(size.width / 2, size.height / 2);
    final radius = math.min(size.width, size.height) / 2 * 0.8;
    final total = data.fold<double>(0, (sum, item) => sum + item.amount);

    double startAngle = -math.pi / 2;

    for (var category in data) {
      final sweepAngle = (category.amount / total) * 2 * math.pi;

      final paint = Paint()
        ..color = category.color
        ..style = PaintingStyle.fill;

      canvas.drawArc(
        Rect.fromCircle(center: center, radius: radius),
        startAngle,
        sweepAngle,
        true,
        paint,
      );

      startAngle += sweepAngle;
    }

    // Draw white circle in center for donut effect
    final innerPaint = Paint()
      ..color = Colors.white
      ..style = PaintingStyle.fill;

    canvas.drawCircle(center, radius * 0.5, innerPaint);
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => true;
}
