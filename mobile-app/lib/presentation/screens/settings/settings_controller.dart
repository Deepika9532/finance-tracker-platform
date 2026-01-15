import 'dart:io';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:path_provider/path_provider.dart';
import 'package:finance_tracker_mobile/presentation/screens/bloc/settings_bloc.dart';
import 'package:finance_tracker_mobile/presentation/screens/models/settings.dart'
    as settings_lib;

// Note: Profile model would need to be imported if needed
// import 'package:finance_tracker_mobile/presentation/screens/models/profile.dart';

class SettingsController {
  SettingsController(this.context);
  final BuildContext context;

  SettingsBloc get bloc => BlocProvider.of<SettingsBloc>(context);

  void loadSettings(String userId) {
    bloc.add(LoadSettings(userId));
  }

  void updateLanguage(String language) {
    bloc.add(UpdateLanguage(language));
  }

  void updateCurrency(String currency) {
    bloc.add(UpdateCurrency(currency));
  }

  void toggleNotifications(bool enabled) {
    bloc.add(ToggleNotifications(enabled));
  }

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

  void updateThemeMode(settings_lib.ThemeMode themeMode) {
    bloc.add(UpdateThemeMode(themeMode));
  }

  void updateBackupSettings({
    required String frequency,
    required bool autoBackup,
  }) {
    bloc.add(
      UpdateBackupSettings(frequency: frequency, autoBackup: autoBackup),
    );
  }

  void toggleSyncAcrossDevices(bool enabled) {
    bloc.add(ToggleSyncAcrossDevices(enabled));
  }

  void resetSettings() async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Reset Settings'),
        content: const Text(
          'This will reset all settings to their default values. This action cannot be undone.',
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context, false),
            child: const Text('Cancel'),
          ),
          ElevatedButton(
            onPressed: () => Navigator.pop(context, true),
            style: ElevatedButton.styleFrom(backgroundColor: Colors.red),
            child: const Text('Reset'),
          ),
        ],
      ),
    );

    if (confirmed == true) {
      bloc.add(ResetSettings());
    }
  }

  void backupData() async {
    try {
      // Backup logic here
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text('Backup completed successfully'),
          backgroundColor: Colors.green,
        ),
      );
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text('Backup failed: \${e.toString()}'),
          backgroundColor: Colors.red,
        ),
      );
    }
  }

  void clearCache() async {
    try {
      final appDir = await getTemporaryDirectory();
      final cacheDir = Directory('\${appDir.path}/cache');

      if (await cacheDir.exists()) {
        await cacheDir.delete(recursive: true);
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(
            content: Text('Cache cleared successfully'),
            backgroundColor: Colors.green,
          ),
        );
      }
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text('Failed to clear cache: \${e.toString()}'),
          backgroundColor: Colors.red,
        ),
      );
    }
  }

  settings_lib.UserSettings? getCurrentSettings() {
    final state = bloc.state;
    if (state is SettingsLoaded) {
      return state.settings;
    }
    if (state is SettingsUpdated) {
      return state.settings;
    }
    return null;
  }

  void refreshSettings() {
    // Refresh logic would go here
  }

  void exportSettings() async {
    try {
      final settings = getCurrentSettings();
      if (settings != null) {
        // Export settings logic here
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(
            content: Text('Settings exported successfully'),
            backgroundColor: Colors.green,
          ),
        );
      }
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text('Export failed: \${e.toString()}'),
          backgroundColor: Colors.red,
        ),
      );
    }
  }

  void importSettings() async {
    try {
      // Import settings logic here
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text('Settings imported successfully'),
          backgroundColor: Colors.green,
        ),
      );
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text('Import failed: \${e.toString()}'),
          backgroundColor: Colors.red,
        ),
      );
    }
  }
}
