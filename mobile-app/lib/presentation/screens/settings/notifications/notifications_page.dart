import 'package:auto_route/auto_route.dart';
import 'package:flutter/material.dart';
import 'notifications_controller.dart';

@RoutePage()
class NotificationsPage extends StatefulWidget {
  const NotificationsPage({super.key});

  @override
  State<NotificationsPage> createState() => _NotificationsPageState();
}

class _NotificationsPageState extends State<NotificationsPage> {
  late final NotificationsController _controller;

  // Local state for notification settings
  bool _transactionNotifications = true;
  bool _budgetNotifications = true;
  bool _securityNotifications = true;
  bool _systemNotifications = true;
  bool _pushNotifications = true;
  bool _emailNotifications = false;
  late TimeOfDay _startTime = TimeOfDay(hour: 8, minute: 0);
  late TimeOfDay _endTime = TimeOfDay(hour: 22, minute: 0);

  @override
  void initState() {
    super.initState();
    _controller = NotificationsController(context);
    _startTime = TimeOfDay(hour: 8, minute: 0);
    _endTime = TimeOfDay(hour: 22, minute: 0);
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Notification Settings'), elevation: 0),
      body: ListView(
        children: [
          _buildNotificationsToggleCard(),
          const SizedBox(height: 16),
          _buildNotificationTypesCard(),
          const SizedBox(height: 16),
          _buildDeliveryMethodsCard(),
          const SizedBox(height: 16),
          _buildScheduleCard(),
          const SizedBox(height: 16),
          _buildActionButtons(),
        ],
      ),
    );
  }

  Widget _buildNotificationsToggleCard() {
    return Card(
      margin: const EdgeInsets.symmetric(horizontal: 16),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              'Notifications',
              style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 8),
            SwitchListTile.adaptive(
              title: const Text('Enable Notifications'),
              value: _pushNotifications,
              onChanged: (value) {
                setState(() {
                  _pushNotifications = value;
                  _controller.toggleNotifications(value);
                });
              },
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildNotificationTypesCard() {
    return Card(
      margin: const EdgeInsets.symmetric(horizontal: 16),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              'Notification Types',
              style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 12),
            SwitchListTile.adaptive(
              title: const Text('Transaction Alerts'),
              subtitle: const Text('Receive notifications for transactions'),
              value: _transactionNotifications,
              onChanged: (value) {
                setState(() {
                  _transactionNotifications = value;
                  _controller.toggleTransactionNotifications(value);
                });
              },
            ),
            const Divider(height: 1),
            SwitchListTile.adaptive(
              title: const Text('Budget Reminders'),
              subtitle: const Text('Get alerts when approaching budget limits'),
              value: _budgetNotifications,
              onChanged: (value) {
                setState(() {
                  _budgetNotifications = value;
                  _controller.toggleBudgetNotifications(value);
                });
              },
            ),
            const Divider(height: 1),
            SwitchListTile.adaptive(
              title: const Text('Security Alerts'),
              subtitle: const Text('Important security notifications'),
              value: _securityNotifications,
              onChanged: (value) {
                setState(() {
                  _securityNotifications = value;
                  _controller.toggleSecurityNotifications(value);
                });
              },
            ),
            const Divider(height: 1),
            SwitchListTile.adaptive(
              title: const Text('System Updates'),
              subtitle: const Text('App updates and maintenance'),
              value: _systemNotifications,
              onChanged: (value) {
                setState(() {
                  _systemNotifications = value;
                  _controller.toggleSystemNotifications(value);
                });
              },
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildDeliveryMethodsCard() {
    return Card(
      margin: const EdgeInsets.symmetric(horizontal: 16),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              'Delivery Methods',
              style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 12),
            SwitchListTile.adaptive(
              title: const Text('Push Notifications'),
              value: _pushNotifications,
              onChanged: (value) {
                setState(() {
                  _pushNotifications = value;
                });
              },
            ),
            const Divider(height: 1),
            SwitchListTile.adaptive(
              title: const Text('Email Notifications'),
              value: _emailNotifications,
              onChanged: (value) {
                setState(() {
                  _emailNotifications = value;
                });
              },
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildScheduleCard() {
    return Card(
      margin: const EdgeInsets.symmetric(horizontal: 16),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              'Notification Schedule',
              style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 12),
            ListTile(
              title: const Text('Quiet Hours'),
              subtitle: Text(
                '${_startTime.format(context)} - ${_endTime.format(context)}',
              ),
              trailing: const Icon(Icons.chevron_right),
              onTap: _showScheduleDialog,
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildActionButtons() {
    return Padding(
      padding: const EdgeInsets.all(16),
      child: Column(
        children: [
          SizedBox(
            width: double.infinity,
            child: ElevatedButton.icon(
              onPressed: _controller.testNotification,
              icon: const Icon(Icons.notifications_active),
              label: const Text('Test Notification'),
              style: ElevatedButton.styleFrom(
                padding: const EdgeInsets.symmetric(vertical: 16),
              ),
            ),
          ),
          const SizedBox(height: 12),
          SizedBox(
            width: double.infinity,
            child: OutlinedButton.icon(
              onPressed: _controller.clearAllNotifications,
              icon: const Icon(Icons.clear_all),
              label: const Text('Clear All Notifications'),
              style: OutlinedButton.styleFrom(
                padding: const EdgeInsets.symmetric(vertical: 16),
              ),
            ),
          ),
        ],
      ),
    );
  }

  Future<void> _showScheduleDialog() async {
    final startTime = await showTimePicker(
      context: context,
      initialTime: _startTime,
    );

    if (startTime != null) {
      final endTime = await showTimePicker(
        context: context,
        initialTime: _endTime,
      );

      if (endTime != null) {
        setState(() {
          _startTime = startTime;
          _endTime = endTime;
        });
      }
    }
  }
}
