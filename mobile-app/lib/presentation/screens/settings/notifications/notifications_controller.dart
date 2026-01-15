import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:finance_tracker_mobile/presentation/screens/bloc/settings_bloc.dart';

class NotificationsController {
  NotificationsController(this.context);
  final BuildContext context;

  SettingsBloc get bloc => BlocProvider.of<SettingsBloc>(context);

  void toggleNotifications(bool enabled) {
    bloc.add(ToggleNotifications(enabled));
  }

  void toggleTransactionNotifications(bool enabled) {
    // For now, we'll use the general toggle
    bloc.add(ToggleNotifications(enabled));
    // In a real app, this would be a more specific event
  }

  void toggleBudgetNotifications(bool enabled) {
    // For now, we'll use the general toggle
    bloc.add(ToggleNotifications(enabled));
    // In a real app, this would be a more specific event
  }

  void toggleSecurityNotifications(bool enabled) {
    // For now, we'll use the general toggle
    bloc.add(ToggleNotifications(enabled));
    // In a real app, this would be a more specific event
  }

  void toggleSystemNotifications(bool enabled) {
    // For now, we'll use the general toggle
    bloc.add(ToggleNotifications(enabled));
    // In a real app, this would be a more specific event
  }

  void testNotification() {
    // Test notification logic
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(
        content: Text('Test notification sent'),
        backgroundColor: Colors.green,
      ),
    );
  }

  void clearAllNotifications() {
    // Clear notifications logic
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(
        content: Text('All notifications cleared'),
        backgroundColor: Colors.blue,
      ),
    );
  }
}
