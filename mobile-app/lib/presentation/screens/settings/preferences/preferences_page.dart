import 'package:auto_route/auto_route.dart';
import 'package:flutter/material.dart';
import 'preferences_controller.dart';

@RoutePage()
class PreferencesPage extends StatefulWidget {
  const PreferencesPage({super.key});

  @override
  State<PreferencesPage> createState() => _PreferencesPageState();
}

class _PreferencesPageState extends State<PreferencesPage> {
  late final PreferencesController _controller;

  // Local state for preferences
  bool _biometricEnabled = false;
  bool _twoFactorEnabled = false;
  bool _locationTracking = false;
  bool _dataSharing = false;
  String _language = 'English';
  String _currency = 'USD';
  String _backupFrequency = 'weekly';
  bool _autoBackup = true;
  bool _syncAcrossDevices = false;

  @override
  void initState() {
    super.initState();
    _controller = PreferencesController(context);
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Preferences'), elevation: 0),
      body: ListView(
        children: [
          _buildSecuritySettings(),
          const SizedBox(height: 16),
          _buildPrivacySettings(),
          const SizedBox(height: 16),
          _buildGeneralSettings(),
          const SizedBox(height: 16),
          _buildBackupSettings(),
          const SizedBox(height: 16),
          _buildAccountSyncSettings(),
          const SizedBox(height: 16),
          _buildActionButtons(),
        ],
      ),
    );
  }

  Widget _buildSecuritySettings() {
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
          ],
        ),
      ),
    );
  }

  Widget _buildPrivacySettings() {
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
          ],
        ),
      ),
    );
  }

  Widget _buildGeneralSettings() {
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
          ],
        ),
      ),
    );
  }

  Widget _buildBackupSettings() {
    return Card(
      margin: const EdgeInsets.symmetric(horizontal: 16),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              'Backup',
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
          ],
        ),
      ),
    );
  }

  Widget _buildAccountSyncSettings() {
    return Card(
      margin: const EdgeInsets.symmetric(horizontal: 16),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              'Account Sync',
              style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 12),
            SwitchListTile.adaptive(
              title: const Text('Sync Across Devices'),
              subtitle: const Text('Keep settings synchronized'),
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

  Widget _buildActionButtons() {
    return Padding(
      padding: const EdgeInsets.all(16),
      child: Column(
        children: [
          SizedBox(
            width: double.infinity,
            child: OutlinedButton.icon(
              onPressed: _resetPreferences,
              icon: const Icon(Icons.restore),
              label: const Text('Reset to Defaults'),
              style: OutlinedButton.styleFrom(
                padding: const EdgeInsets.symmetric(vertical: 16),
              ),
            ),
          ),
          const SizedBox(height: 12),
          SizedBox(
            width: double.infinity,
            child: OutlinedButton.icon(
              onPressed: _clearCache,
              icon: const Icon(Icons.delete),
              label: const Text('Clear Cache'),
              style: OutlinedButton.styleFrom(
                padding: const EdgeInsets.symmetric(vertical: 16),
              ),
            ),
          ),
        ],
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
      'AUD - Australian Dollar',
      'NZD - New Zealand Dollar',
      'CHF - Swiss Franc',
      'SEK - Swedish Krona',
      'NOK - Norwegian Krone',
      'HKD - Hong Kong Dollar',
      'SGD - Singapore Dollar',
      'THB - Thai Baht',
      'PHP - Philippine Peso',
      'MYR - Malaysian Ringgit',
      'THB - Thai Baht',
      'PHP - Philippine Peso',
      'INR - Indian Rupee',
      'IDR - Indonesian Rupiah',
      'BRL - Brazilian Real',
      'RON - Romanian Leu',
      'PLN - Polish Zloty',
      'ZAR - South African Rand',
      'MXN - Mexican Peso',
      'BRX - Brazilian Real',
      'ARS - Argentine Peso',
      'UYI - Uruguayan Peso',
      'VEF - Venezuelan Peso',
      'CLP - Chilean Peso',
      'PEN - Peruvian Sol',
      'CRC - Costa Rican Colón',
      'UYI - Uruguayan Peso',
      'VEF - Venezuelan Peso',
      'CLP - Chilean Peso',
      'PEN - Peruvian Sol',
      'CRC - Costa Rican Colón',
      'PYG - Paraguayan Guarani',
      'BOB - Bolivian Peso',
      'VEF - Venezuelan Peso',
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

  Future<void> _resetPreferences() async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Reset Preferences'),
        content: const Text(
          'This will reset all preferences to their default values. This action cannot be undone.',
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
      setState(() {
        _biometricEnabled = false;
        _twoFactorEnabled = false;
        _locationTracking = false;
        _dataSharing = false;
        _language = 'English';
        _currency = 'USD';
        _backupFrequency = 'weekly';
        _autoBackup = true;
        _syncAcrossDevices = false;
      });
    }
  }

  Future<void> _clearCache() async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Clear Cache'),
        content: const Text(
          'This will clear all cached data. Do you want to continue?',
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context, false),
            child: const Text('Cancel'),
          ),
          ElevatedButton(
            onPressed: () => Navigator.pop(context, true),
            child: const Text('Clear'),
          ),
        ],
      ),
    );

    if (confirmed == true) {
      _controller.clearCache();
    }
  }
}
