import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:url_launcher/url_launcher.dart';
import 'package:finance_tracker_mobile/presentation/screens/bloc/settings_bloc.dart';
import 'package:finance_tracker_mobile/presentation/screens/models/settings.dart'
    as settings_lib;
import 'package:finance_tracker_mobile/presentation/screens/settings/settings_controller.dart';

class SettingsScreen extends StatefulWidget {
  const SettingsScreen({super.key});

  @override
  State<SettingsScreen> createState() => _SettingsScreenState();
}

class _SettingsScreenState extends State<SettingsScreen> {
  late SettingsController _controller;

  @override
  void initState() {
    super.initState();
    _controller = SettingsController(context);
    WidgetsBinding.instance.addPostFrameCallback((_) {
      _controller.loadSettings('user123');
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Settings'), centerTitle: true),
      body: BlocBuilder<SettingsBloc, SettingsState>(
        builder: (context, state) {
          if (state is SettingsLoading) {
            return _buildLoadingState();
          }

          if (state is SettingsError) {
            return _buildErrorState(state.message);
          }

          if (state is SettingsLoaded) {
            return _buildContent(state.settings);
          } else if (state is SettingsUpdated) {
            return _buildContent(state.settings);
          }

          return _buildInitialState();
        },
      ),
    );
  }

  Widget _buildLoadingState() {
    return const Center(child: CircularProgressIndicator());
  }

  Widget _buildErrorState(String message) {
    return Center(
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          const Icon(Icons.error_outline, size: 64, color: Colors.red),
          const SizedBox(height: 16),
          const Text(
            'Failed to Load Settings',
            style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
          ),
          const SizedBox(height: 8),
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 32.0),
            child: Text(
              message,
              textAlign: TextAlign.center,
              style: TextStyle(color: Colors.grey.shade600),
            ),
          ),
          const SizedBox(height: 24),
          ElevatedButton(
            onPressed: () => _controller.loadSettings('user123'),
            child: const Text('Try Again'),
          ),
        ],
      ),
    );
  }

  Widget _buildContent(settings_lib.UserSettings settings) {
    return ListView(
      padding: const EdgeInsets.all(16),
      children: [
        _buildSection(
          title: 'Account',
          icon: Icons.person,
          children: _buildAccountSettings(settings),
        ),
        const SizedBox(height: 16),
        _buildSection(
          title: 'Security',
          icon: Icons.security,
          children: _buildSecuritySettings(settings),
        ),
        const SizedBox(height: 16),
        _buildSection(
          title: 'Privacy',
          icon: Icons.privacy_tip,
          children: _buildPrivacySettings(settings),
        ),
        const SizedBox(height: 16),
        _buildSection(
          title: 'General',
          icon: Icons.settings,
          children: _buildGeneralSettings(settings),
        ),
        const SizedBox(height: 16),
        _buildSection(
          title: 'Backup & Sync',
          icon: Icons.backup,
          children: _buildBackupSettings(settings),
        ),
        const SizedBox(height: 16),
        ..._buildSupportSection(),
      ],
    );
  }

  Widget _buildSection({
    required String title,
    required IconData icon,
    required List<Widget> children,
  }) {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Icon(icon, color: Theme.of(context).colorScheme.primary),
                const SizedBox(width: 12),
                Text(
                  title,
                  style: const TextStyle(
                    fontSize: 18,
                    fontWeight: FontWeight.bold,
                  ),
                ),
              ],
            ),
            const SizedBox(height: 16),
            ...children,
          ],
        ),
      ),
    );
  }

  List<Widget> _buildAccountSettings(settings_lib.UserSettings settings) {
    return [
      _buildSettingItem(
        icon: Icons.person,
        title: 'Edit Profile',
        subtitle: 'Manage your personal information',
        onTap: () {
          // Navigate to edit profile
        },
      ),
      const Divider(height: 1),
      _buildSettingItem(
        icon: Icons.password,
        title: 'Change Password',
        subtitle: 'Update your account password',
        onTap: () {
          // Navigate to change password
        },
      ),
    ];
  }

  List<Widget> _buildSecuritySettings(settings_lib.UserSettings settings) {
    return [
      _buildSettingSwitch(
        icon: Icons.fingerprint,
        title: 'Biometric Authentication',
        value: settings.biometricEnabled,
        onChanged: (value) => _controller.toggleBiometric(value),
      ),
      const Divider(height: 1),
      _buildSettingSwitch(
        icon: Icons.phone,
        title: 'Two-Factor Authentication',
        value: settings.twoFactorEnabled,
        onChanged: (value) => _controller.toggleTwoFactor(value),
      ),
    ];
  }

  List<Widget> _buildPrivacySettings(settings_lib.UserSettings settings) {
    return [
      _buildSettingSwitch(
        icon: Icons.location_on,
        title: 'Location Tracking',
        value: settings.locationTracking,
        onChanged: (value) => _controller.toggleLocationTracking(value),
      ),
      const Divider(height: 1),
      _buildSettingSwitch(
        icon: Icons.share,
        title: 'Data Sharing',
        value: settings.dataSharing,
        onChanged: (value) => _controller.toggleDataSharing(value),
      ),
    ];
  }

  List<Widget> _buildGeneralSettings(settings_lib.UserSettings settings) {
    return [
      _buildSettingSwitch(
        icon: Icons.notifications,
        title: 'Notifications',
        value: settings.notificationsEnabled,
        onChanged: (value) => _controller.toggleNotifications(value),
      ),
      const Divider(height: 1),
      _buildSettingItem(
        icon: Icons.language,
        title: 'Language',
        subtitle: _getLanguageDisplay(settings.language),
        trailing: const Icon(Icons.chevron_right),
        onTap: () => _showLanguageSelector(settings),
      ),
      const Divider(height: 1),
      _buildSettingItem(
        icon: Icons.currency_exchange,
        title: 'Currency',
        subtitle: settings.currency,
        trailing: const Icon(Icons.chevron_right),
        onTap: () => _showCurrencySelector(settings),
      ),
      const Divider(height: 1),
      _buildSettingItem(
        icon: Icons.invert_colors,
        title: 'Theme',
        subtitle: _getThemeModeDisplay(settings.themeMode),
        trailing: const Icon(Icons.chevron_right),
        onTap: () => _showThemeSelector(settings),
      ),
    ];
  }

  List<Widget> _buildBackupSettings(settings_lib.UserSettings settings) {
    return [
      _buildSettingSwitch(
        icon: Icons.cloud_sync,
        title: 'Auto-backup',
        value: settings.autoBackup,
        onChanged: (value) => _controller.updateBackupSettings(
          frequency: settings.backupFrequency,
          autoBackup: value,
        ),
      ),
      const Divider(height: 1),
      _buildSettingItem(
        icon: Icons.schedule,
        title: 'Backup Frequency',
        subtitle: _getBackupFrequencyDisplay(settings.backupFrequency),
        trailing: const Icon(Icons.chevron_right),
        onTap: () => _showBackupFrequencySelector(settings),
      ),
      const Divider(height: 1),
      _buildSettingSwitch(
        icon: Icons.sync,
        title: 'Sync Across Devices',
        value: settings.syncAcrossDevices,
        onChanged: (value) => _controller.toggleSyncAcrossDevices(value),
      ),
    ];
  }

  List<Widget> _buildSupportSection() {
    return [
      _buildSettingItem(
        icon: Icons.help,
        title: 'Help & Support',
        subtitle: 'Get help with the app',
        onTap: _openHelpCenter,
      ),
      const Divider(height: 1),
      _buildSettingItem(
        icon: Icons.rate_review,
        title: 'Rate App',
        subtitle: 'Share your feedback',
        onTap: _rateApp,
      ),
      const Divider(height: 1),
      _buildSettingItem(
        icon: Icons.info,
        title: 'About',
        subtitle: 'App information',
        onTap: _showAboutDialog,
      ),
    ];
  }

  Widget _buildSettingItem({
    required IconData icon,
    required String title,
    String? subtitle,
    Widget? trailing,
    VoidCallback? onTap,
  }) {
    return ListTile(
      leading: Icon(icon, color: Theme.of(context).colorScheme.primary),
      title: Text(title),
      subtitle: subtitle != null ? Text(subtitle) : null,
      trailing: trailing,
      onTap: onTap,
    );
  }

  Widget _buildSettingSwitch({
    required IconData icon,
    required String title,
    required bool value,
    required ValueChanged<bool> onChanged,
  }) {
    return SwitchListTile(
      title: Row(
        children: [
          Icon(icon, color: Theme.of(context).colorScheme.primary),
          const SizedBox(width: 12),
          Text(title),
        ],
      ),
      value: value,
      onChanged: onChanged,
    );
  }

  Widget _buildInitialState() {
    return Center(
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          const Icon(Icons.settings, size: 64, color: Colors.grey),
          const SizedBox(height: 16),
          const Text(
            'Settings',
            style: TextStyle(fontSize: 24, fontWeight: FontWeight.bold),
          ),
          const SizedBox(height: 8),
          const Text(
            'Manage your app preferences and settings',
            style: TextStyle(color: Colors.grey),
          ),
          const SizedBox(height: 24),
          ElevatedButton(
            onPressed: () => _controller.loadSettings('user123'),
            child: const Text('Load Settings'),
          ),
        ],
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
      case 'ja':
        return 'Japanese';
      case 'ko':
        return 'Korean';
      case 'ar':
        return 'Arabic';
      case 'pt':
        return 'Portuguese';
      case 'it':
        return 'Italian';
      case 'nl':
        return 'Dutch';
      case 'sv':
        return 'Swedish';
      case 'da':
        return 'Danish';
      case 'fi':
        return 'Finnish';
      case 'el':
        return 'Greek';
      case 'he':
        return 'Hebrew';
      case 'tr':
        return 'Turkish';
      case 'ru':
        return 'Russian';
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

  void _showLanguageSelector(settings_lib.UserSettings settings) {
    // Show language selector
  }

  void _showCurrencySelector(settings_lib.UserSettings settings) {
    // Show currency selector
  }

  void _showThemeSelector(settings_lib.UserSettings settings) {
    // Show theme selector
  }

  void _showBackupFrequencySelector(settings_lib.UserSettings settings) {
    // Show backup frequency selector
  }

  void _openHelpCenter() async {
    const url = 'https://help.example.com';
    if (await canLaunchUrl(Uri.parse(url))) {
      await launchUrl(Uri.parse(url));
    }
  }

  void _rateApp() async {
    const url = 'https://play.google.com/store/apps/details?id=com.example.app';
    if (await canLaunchUrl(Uri.parse(url))) {
      await launchUrl(Uri.parse(url));
    }
  }

  void _showAboutDialog() {
    showAboutDialog(
      context: context,
      applicationName: 'Finance Tracker',
      applicationVersion: '1.0.0',
      applicationLegalese: '© 2024 Finance Tracker. All rights reserved.',
    );
  }
}
