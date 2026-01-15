import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:finance_tracker_mobile/presentation/screens/bloc/settings_bloc.dart';
import 'package:finance_tracker_mobile/presentation/screens/models/settings.dart'
    as settings_lib;

class SecurityController {
  SecurityController(this.context);
  final BuildContext context;

  SettingsBloc get bloc => BlocProvider.of<SettingsBloc>(context);

  void toggleBiometric(bool enabled) {
    bloc.add(ToggleBiometric(enabled));
  }

  void toggleTwoFactor(bool enabled) {
    bloc.add(ToggleTwoFactor(enabled));
  }

  void changePassword(String currentPassword, String newPassword) {
    // In a real app, this would trigger password change
    // For now, just show a snackbar
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: const Text('Password change initiated'),
        backgroundColor: Theme.of(context).colorScheme.primary,
      ),
    );
  }

  void enableSecurityAlerts(bool enabled) {
    // This would be implemented if security alerts were part of the model
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text('Security alerts ${enabled ? 'enabled' : 'disabled'}'),
        backgroundColor: Theme.of(context).colorScheme.primary,
      ),
    );
  }

  void updateThemeMode(settings_lib.ThemeMode themeMode) {
    bloc.add(UpdateThemeMode(themeMode));
  }

  void updateSecurityQuestions(List<String> questions) {
    // This would be implemented if security questions were part of the model
  }

  void updatePin(String pin) {
    // This would be implemented if PIN was part of the model
  }

  void resetSecuritySettings() {
    bloc.add(ResetSettings());
  }
}
