import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:finance_tracker_mobile/presentation/screens/bloc/settings_bloc.dart';
import 'package:finance_tracker_mobile/presentation/screens/models/settings.dart' as settings_lib;
import 'package:finance_tracker_mobile/presentation/screens/settings/preferences/preferences_controller.dart';

class PreferencesScreen extends StatefulWidget {
  const PreferencesScreen({super.key});

  @override
  State<PreferencesScreen> createState() => _PreferencesScreenState();
}

class _PreferencesScreenState extends State<PreferencesScreen> {
  late PreferencesController _controller;

  @override
  void initState() {
    super.initState();
    _controller = PreferencesController(context);
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Preferences'), centerTitle: true),
      body: BlocBuilder<SettingsBloc, SettingsState>(
        builder: (context, state) {
          if (state is SettingsLoaded) {
            return _buildContent(state.settings);
          } else if (state is SettingsUpdated) {
            return _buildContent(state.settings);
          }
          return const Center(child: CircularProgressIndicator());
        },
      ),
    );
  }

  Widget _buildContent(settings_lib.UserSettings settings) {
    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          _buildPreferenceSection(
            title: 'Security',
            icon: Icons.security,
            children: _buildSecurityPreferences(settings),
          ),
          _buildPreferenceSection(
            title: 'Privacy',
            icon: Icons.privacy_tip,
            children: _buildPrivacyPreferences(settings),
          ),
          _buildPreferenceSection(
            title: 'General',
            icon: Icons.settings,
            children: _buildGeneralPreferences(settings),
          ),
          _buildPreferenceSection(
            title: 'Backup & Sync',
            icon: Icons.backup,
            children: _buildBackupPreferences(settings),
          ),
          const SizedBox(height: 32),
          _buildResetButton(),
        ],
      ),
    );
  }

  Widget _buildPreferenceSection({
    required String title,
    required IconData icon,
    required List<Widget> children,
  }) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        const SizedBox(height: 24),
        Row(
          children: [
            Icon(icon, color: Theme.of(context).colorScheme.primary),
            const SizedBox(width: 8),
            Text(
              title,
              style: const TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
            ),
          ],
        ),
        const SizedBox(height: 12),
        Card(child: Column(children: children)),
      ],
    );
  }

  List<Widget> _buildSecurityPreferences(settings_lib.UserSettings settings) {
    return [
      _buildPreferenceSwitch(
        title: 'Biometric Authentication',
        value: settings.biometricEnabled,
        onChanged: (value) => _controller.toggleBiometric(value),
      ),
      _buildPreferenceSwitch(
        title: 'Two-Factor Authentication',
        value: settings.twoFactorEnabled,
        onChanged: (value) => _controller.toggleTwoFactor(value),
      ),
    ];
  }

  List<Widget> _buildPrivacyPreferences(settings_lib.UserSettings settings) {
    return [
      _buildPreferenceSwitch(
        title: 'Location Tracking',
        value: settings.locationTracking,
        onChanged: (value) => _controller.toggleLocationTracking(value),
      ),
      _buildPreferenceSwitch(
        title: 'Data Sharing',
        value: settings.dataSharing,
        onChanged: (value) => _controller.toggleDataSharing(value),
      ),
    ];
  }

  List<Widget> _buildGeneralPreferences(settings_lib.UserSettings settings) {
    return [
      _buildPreferenceItem(
        title: 'Language',
        subtitle: _getLanguageDisplay(settings.language),
        onTap: _changeLanguage,
      ),
      _buildPreferenceItem(
        title: 'Currency',
        subtitle: settings.currency,
        onTap: _changeCurrency,
      ),
      _buildPreferenceItem(
        title: 'Theme Mode',
        subtitle: _getThemeModeDisplay(settings.themeMode),
        onTap: _changeThemeMode,
      ),
    ];
  }

  List<Widget> _buildBackupPreferences(settings_lib.UserSettings settings) {
    return [
      _buildPreferenceSwitch(
        title: 'Auto-backup',
        value: settings.autoBackup,
        onChanged: (value) => _controller.updateBackupSettings(frequency: settings.backupFrequency, autoBackup: value),
      ),
      _buildPreferenceItem(
        title: 'Backup Frequency',
        subtitle: _getBackupFrequencyDisplay(settings.backupFrequency),
        onTap: _changeBackupFrequency,
      ),
      _buildPreferenceSwitch(
        title: 'Sync Across Devices',
        value: settings.syncAcrossDevices,
        onChanged: (value) => _controller.toggleSyncAcrossDevices(value),
      ),
      _buildPreferenceButton(
        title: 'Clear Cache',
        onTap: _clearCache,
        color: Colors.orange,
      ),
    ];
  }

  Widget _buildPreferenceItem({
    required String title,
    String? subtitle,
    Widget? trailing,
    VoidCallback? onTap,
  }) {
    return ListTile(
      title: Text(title),
      subtitle: subtitle != null ? Text(subtitle) : null,
      trailing: trailing ?? const Icon(Icons.chevron_right),
      onTap: onTap,
    );
  }

  Widget _buildPreferenceSwitch({
    required String title,
    required bool value,
    required ValueChanged<bool> onChanged,
  }) {
    return SwitchListTile(
      title: Text(title),
      value: value,
      onChanged: onChanged,
    );
  }

  Widget _buildPreferenceButton({
    required String title,
    required VoidCallback onTap,
    Color color = Colors.blue,
  }) {
    return ListTile(
      title: Text(title, style: TextStyle(color: color)),
      trailing: Icon(Icons.chevron_right, color: color),
      onTap: onTap,
    );
  }

  Widget _buildResetButton() {
    return Center(
      child: ElevatedButton(
        onPressed: _resetPreferences,
        style: ElevatedButton.styleFrom(
          backgroundColor: Colors.red.shade50,
          foregroundColor: Colors.red,
        ),
        child: const Text('Reset to Default Preferences'),
      ),
    );
  }

  String _getLanguageDisplay(String languageCode) {
    switch (languageCode.toLowerCase()) {
      case 'en':
        return 'English';
      case 'es':
        return 'Spanish';
      case 'fr':
        return 'French';
      case 'de':
        return 'German';
      case 'zh':
        return 'Chinese';
      default:
        return 'English';
    }
  }

  String _getThemeModeDisplay(settings_lib.ThemeMode themeMode) {
    switch (themeMode) {
      case settings_lib.ThemeMode.light:
        return 'Light';
      case settings_lib.ThemeMode.dark:
        return 'Dark';
      case settings_lib.ThemeMode.system:
        return 'System';
      default:
        return 'System';
    }
  }

  String _getBackupFrequencyDisplay(String frequency) {
    switch (frequency.toLowerCase()) {
      case 'daily':
        return 'Daily';
      case 'weekly':
        return 'Weekly';
      case 'monthly':
        return 'Monthly';
      default:
        return 'Never';
    }
  }

  void _changeLanguage() {
    // Change language - would typically show a dialog or bottom sheet
  }

  void _changeCurrency() {
    // Change currency - would typically show a dialog or bottom sheet
  }

  void _changeThemeMode() {
    // Change theme mode - would typically show a dialog or bottom sheet
  }

  void _changeBackupFrequency() {
    // Change backup frequency - would typically show a dialog or bottom sheet
  }

  void _clearCache() {
    _controller.clearCache();
  }

  void _resetPreferences() async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Reset Preferences'),
        content: const Text(
          'This will reset all preferences to their default values.',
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
      _controller.resetSettings();
    }
  }
}
