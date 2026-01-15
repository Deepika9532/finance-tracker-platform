import 'package:auto_route/auto_route.dart';
import 'package:flutter/material.dart';
import 'package:finance_tracker_mobile/presentation/screens/models/settings.dart'
    as settings_lib;
import 'settings_controller.dart';

@RoutePage()
class SettingsPage extends StatefulWidget {
  const SettingsPage({super.key});

  @override
  State<SettingsPage> createState() => _SettingsPageState();
}

class _SettingsPageState extends State<SettingsPage> {
  late final SettingsController _controller;

  // Local state for settings
  bool _notificationsEnabled = true;
  bool _biometricEnabled = false;
  bool _twoFactorEnabled = false;
  String _language = 'English';
  String _currency = 'USD';
  settings_lib.ThemeMode _themeMode = settings_lib.ThemeMode.system;
  bool _locationTracking = false;
  bool _dataSharing = false;
  String _backupFrequency = 'weekly';
  bool _autoBackup = true;
  bool _syncAcrossDevices = false;

  @override
  void initState() {
    super.initState();
    _controller = SettingsController(context);
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Settings'), elevation: 0),
      body: ListView(
        children: [
          _buildAccountSection(),
          const SizedBox(height: 16),
          _buildSecuritySection(),
          const SizedBox(height: 16),
          _buildPrivacySection(),
          const SizedBox(height: 16),
          _buildGeneralSection(),
          const SizedBox(height: 16),
          _buildBackupSection(),
          const SizedBox(height: 16),
          _buildSupportSection(),
        ],
      ),
    );
  }

  Widget _buildAccountSection() {
    return Card(
      margin: const EdgeInsets.symmetric(horizontal: 16),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              'Account',
              style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 12),
            ListTile(
              leading: const Icon(Icons.person),
              title: const Text('Edit Profile'),
              trailing: const Icon(Icons.chevron_right),
              onTap: () {
                // Navigate to edit profile page
                // Navigate to edit profile page
                // AutoRouter.of(context).push(ProfileEditRoute());
              },
            ),
            const Divider(height: 1),
            ListTile(
              leading: const Icon(Icons.password),
              title: const Text('Change Password'),
              trailing: const Icon(Icons.chevron_right),
              onTap: () {
                // Navigate to change password page
                // AutoRouter.of(context).push(ChangePasswordRoute());
              },
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildSecuritySection() {
    return Card(
      margin: const EdgeInsets.symmetric(horizontal: 16),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              'Security',
              style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 12),
            SwitchListTile.adaptive(
              title: const Text('Biometric Authentication'),
              subtitle: const Text('Use fingerprint or face recognition'),
              value: _biometricEnabled,
              onChanged: (value) {
                setState(() {
                  _biometricEnabled = value;
                  _controller.toggleBiometric(value);
                });
              },
            ),
            const Divider(height: 1),
            SwitchListTile.adaptive(
              title: const Text('Two-Factor Authentication'),
              subtitle: const Text('Add extra security to your account'),
              value: _twoFactorEnabled,
              onChanged: (value) {
                setState(() {
                  _twoFactorEnabled = value;
                  _controller.toggleTwoFactor(value);
                });
              },
            ),
            const Divider(height: 1),
            ListTile(
              leading: const Icon(Icons.security),
              title: const Text('Security Settings'),
              trailing: const Icon(Icons.chevron_right),
              onTap: () {
                // Navigate to security settings page
                // Navigate to security settings page
                // AutoRouter.of(context).push(SecurityRoute());
              },
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildPrivacySection() {
    return Card(
      margin: const EdgeInsets.symmetric(horizontal: 16),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              'Privacy',
              style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 12),
            SwitchListTile.adaptive(
              title: const Text('Location Tracking'),
              subtitle: const Text('Allow location services'),
              value: _locationTracking,
              onChanged: (value) {
                setState(() {
                  _locationTracking = value;
                  _controller.toggleLocationTracking(value);
                });
              },
            ),
            const Divider(height: 1),
            SwitchListTile.adaptive(
              title: const Text('Data Sharing'),
              subtitle: const Text('Share anonymous usage data'),
              value: _dataSharing,
              onChanged: (value) {
                setState(() {
                  _dataSharing = value;
                  _controller.toggleDataSharing(value);
                });
              },
            ),
            const Divider(height: 1),
            ListTile(
              leading: const Icon(Icons.privacy_tip),
              title: const Text('Privacy Policy'),
              trailing: const Icon(Icons.chevron_right),
              onTap: () {
                // Navigate to privacy policy page
                // AutoRouter.of(context).push(PrivacyPolicyRoute());
              },
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildGeneralSection() {
    return Card(
      margin: const EdgeInsets.symmetric(horizontal: 16),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              'General',
              style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 12),
            SwitchListTile.adaptive(
              title: const Text('Notifications'),
              value: _notificationsEnabled,
              onChanged: (value) {
                setState(() {
                  _notificationsEnabled = value;
                  _controller.toggleNotifications(value);
                });
              },
            ),
            const Divider(height: 1),
            ListTile(
              title: const Text('Language'),
              subtitle: Text(_language),
              trailing: const Icon(Icons.chevron_right),
              onTap: _showLanguageSelector,
            ),
            const Divider(height: 1),
            ListTile(
              title: const Text('Currency'),
              subtitle: Text(_currency),
              trailing: const Icon(Icons.chevron_right),
              onTap: _showCurrencySelector,
            ),
            const Divider(height: 1),
            ListTile(
              title: const Text('Theme'),
              subtitle: Text(_getThemeModeDisplay(_themeMode)),
              trailing: const Icon(Icons.chevron_right),
              onTap: _showThemeSelector,
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildBackupSection() {
    return Card(
      margin: const EdgeInsets.symmetric(horizontal: 16),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              'Backup & Sync',
              style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 12),
            SwitchListTile.adaptive(
              title: const Text('Automatic Backup'),
              value: _autoBackup,
              onChanged: (value) {
                setState(() {
                  _autoBackup = value;
                  _controller.updateBackupSettings(
                    frequency: _backupFrequency,
                    autoBackup: value,
                  );
                });
              },
            ),
            const Divider(height: 1),
            ListTile(
              title: const Text('Backup Frequency'),
              subtitle: Text(_backupFrequency),
              trailing: const Icon(Icons.chevron_right),
              onTap: _showBackupFrequencySelector,
            ),
            const Divider(height: 1),
            SwitchListTile.adaptive(
              title: const Text('Sync Across Devices'),
              value: _syncAcrossDevices,
              onChanged: (value) {
                setState(() {
                  _syncAcrossDevices = value;
                  _controller.toggleSyncAcrossDevices(value);
                });
              },
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildSupportSection() {
    return Card(
      margin: const EdgeInsets.symmetric(horizontal: 16),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              'Support',
              style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 12),
            ListTile(
              leading: const Icon(Icons.help),
              title: const Text('Help & Support'),
              trailing: const Icon(Icons.chevron_right),
              onTap: () {
                // Navigate to help page
                // AutoRouter.of(context).push(HelpRoute());
              },
            ),
            const Divider(height: 1),
            ListTile(
              leading: const Icon(Icons.rate_review),
              title: const Text('Rate App'),
              trailing: const Icon(Icons.chevron_right),
              onTap: () {
                // Open app store for rating
              },
            ),
            const Divider(height: 1),
            ListTile(
              leading: const Icon(Icons.info),
              title: const Text('About'),
              trailing: const Icon(Icons.chevron_right),
              onTap: () {
                // Navigate to about page
                // AutoRouter.of(context).push(AboutRoute());
              },
            ),
          ],
        ),
      ),
    );
  }

  Future<void> _showLanguageSelector() async {
    final languages = ['English', 'Spanish', 'French', 'German', 'Chinese'];
    final selected = await showModalBottomSheet<String>(
      context: context,
      builder: (BuildContext context) {
        return SafeArea(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: languages.map((lang) {
              return ListTile(
                title: Text(lang),
                selected: lang == _language,
                onTap: () {
                  Navigator.pop(context, lang);
                },
              );
            }).toList(),
          ),
        );
      },
    );

    if (selected != null) {
      setState(() {
        _language = selected;
        _controller.updateLanguage(selected.toLowerCase().substring(0, 2));
      });
    }
  }

  Future<void> _showCurrencySelector() async {
    final currencies = [
      'USD - US Dollar',
      'EUR - Euro',
      'GBP - British Pound',
      'JPY - Japanese Yen',
      'CAD - Canadian Dollar',
    ];
    final selected = await showModalBottomSheet<String>(
      context: context,
      builder: (BuildContext context) {
        return SafeArea(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: currencies.map((curr) {
              return ListTile(
                title: Text(curr),
                selected: curr.startsWith(_currency),
                onTap: () {
                  Navigator.pop(context, curr);
                },
              );
            }).toList(),
          ),
        );
      },
    );

    if (selected != null) {
      final code = selected.split(' ')[0];
      setState(() {
        _currency = code;
        _controller.updateCurrency(code);
      });
    }
  }

  Future<void> _showThemeSelector() async {
    final themes = <Map<String, dynamic>>[
      {'label': 'Light', 'value': settings_lib.ThemeMode.light},
      {'label': 'Dark', 'value': settings_lib.ThemeMode.dark},
      {'label': 'System', 'value': settings_lib.ThemeMode.system},
    ];

    final selected = await showModalBottomSheet<settings_lib.ThemeMode>(
      context: context,
      builder: (BuildContext context) {
        return SafeArea(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: themes.map((theme) {
              return ListTile(
                title: Text(theme['label'] as String),
                selected: theme['value'] == _themeMode,
                onTap: () {
                  Navigator.pop(
                    context,
                    theme['value'] as settings_lib.ThemeMode,
                  );
                },
              );
            }).toList(),
          ),
        );
      },
    );

    if (selected != null) {
      setState(() {
        _themeMode = selected;
        _controller.updateThemeMode(selected);
      });
    }
  }

  Future<void> _showBackupFrequencySelector() async {
    final frequencies = ['daily', 'weekly', 'monthly'];
    final selected = await showModalBottomSheet<String>(
      context: context,
      builder: (BuildContext context) {
        return SafeArea(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: frequencies.map((freq) {
              return ListTile(
                title: Text(freq[0].toUpperCase() + freq.substring(1)),
                selected: freq == _backupFrequency,
                onTap: () {
                  Navigator.pop(context, freq);
                },
              );
            }).toList(),
          ),
        );
      },
    );

    if (selected != null) {
      setState(() {
        _backupFrequency = selected;
        _controller.updateBackupSettings(
          frequency: selected,
          autoBackup: _autoBackup,
        );
      });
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
}
