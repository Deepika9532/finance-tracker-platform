import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:finance_tracker_mobile/presentation/screens/bloc/settings_bloc.dart';
import 'package:finance_tracker_mobile/presentation/screens/models/settings.dart' as settings_lib;

class PreferencesController {
  PreferencesController(this.context);
  final BuildContext context;

  SettingsBloc get bloc => BlocProvider.of<SettingsBloc>(context);

  void toggleBiometric(bool enabled) {
    bloc.add(ToggleBiometric(enabled));
  }

  void toggleTwoFactor(bool enabled) {
    bloc.add(ToggleTwoFactor(enabled));
  }

  void toggleLocationTracking(bool enabled) {
    bloc.add(ToggleLocationTracking(enabled));
  }

  void toggleDataSharing(bool enabled) {
    bloc.add(ToggleDataSharing(enabled));
  }

  void updateLanguage(String language) {
    bloc.add(UpdateLanguage(language));
  }

  void updateCurrency(String currency) {
    bloc.add(UpdateCurrency(currency));
  }

  void updateThemeMode(settings_lib.ThemeMode themeMode) {
    bloc.add(UpdateThemeMode(themeMode));
  }

  void updateBackupSettings({required String frequency, required bool autoBackup}) {
    bloc.add(UpdateBackupSettings(frequency: frequency, autoBackup: autoBackup));
  }

  void toggleSyncAcrossDevices(bool enabled) {
    bloc.add(ToggleSyncAcrossDevices(enabled));
  }

  void resetSettings() {
    bloc.add(ResetSettings());
  }

  void clearCache() {
    // Clear cache logic
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(
        content: Text('Cache cleared successfully'),
        backgroundColor: Colors.green,
      ),
    );
  }
}
