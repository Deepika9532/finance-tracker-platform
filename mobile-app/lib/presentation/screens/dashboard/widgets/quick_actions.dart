import 'package:flutter/material.dart';
import 'package:get/get.dart';
import 'package:finance_tracker_mobile/presentation/screens/dashboard/dashboard_controller.dart';

class QuickActions extends StatelessWidget {
  const QuickActions({super.key});

  @override
  Widget build(BuildContext context) {
    final controller = Get.find<DashboardController>();

    return Row(
      mainAxisAlignment: MainAxisAlignment.spaceAround,
      children: [
        _buildActionButton(
          icon: Icons.send,
          label: 'Send',
          color: Colors.blue,
          onTap: controller.sendMoney,
        ),
        _buildActionButton(
          icon: Icons.account_balance_wallet,
          label: 'Request',
          color: Colors.green,
          onTap: controller.requestMoney,
        ),
        _buildActionButton(
          icon: Icons.receipt_long,
          label: 'Bills',
          color: Colors.orange,
          onTap: controller.payBills,
        ),
        _buildActionButton(
          icon: Icons.qr_code_scanner,
          label: 'Scan',
          color: Colors.purple,
          onTap: controller.scanQR,
        ),
      ],
    );
  }

  Widget _buildActionButton({
    required IconData icon,
    required String label,
    required Color color,
    required VoidCallback onTap,
  }) {
    return InkWell(
      onTap: onTap,
      borderRadius: BorderRadius.circular(16),
      child: Column(
        children: [
          Container(
            width: 64,
            height: 64,
            decoration: BoxDecoration(
              color: color.withOpacity(0.1),
              borderRadius: BorderRadius.circular(16),
            ),
            child: Icon(icon, color: color, size: 28),
          ),
          const SizedBox(height: 8),
          Text(
            label,
            style: TextStyle(
              fontSize: 13,
              color: Colors.grey[700],
              fontWeight: FontWeight.w500,
            ),
          ),
        ],
      ),
    );
  }
}
