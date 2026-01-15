import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:finance_tracker_mobile/presentation/screens/bloc/settings_bloc.dart';
import 'package:finance_tracker_mobile/presentation/screens/models/settings.dart'
    as settings_lib;
import 'package:finance_tracker_mobile/presentation/screens/settings/security/security_controller.dart';

class SecurityScreen extends StatefulWidget {
  const SecurityScreen({super.key});

  @override
  State<SecurityScreen> createState() => _SecurityScreenState();
}

class _SecurityScreenState extends State<SecurityScreen> {
  late SecurityController _controller;

  @override
  void initState() {
    super.initState();
    _controller = SecurityController(context);
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Security'), centerTitle: true),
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
          _buildSecurityCard(
            icon: Icons.lock,
            title: 'Password',
            subtitle: 'Change your password regularly',
            action: _changePassword,
          ),
          _buildSecurityCard(
            icon: Icons.phone,
            title: 'Two-Factor Authentication',
            subtitle: settings.twoFactorEnabled
                ? 'Enabled'
                : 'Add an extra layer of security',
            switchValue: settings.twoFactorEnabled,
            onSwitchChanged: (value) => _controller.toggleTwoFactor(value),
          ),
          _buildSecurityCard(
            icon: Icons.fingerprint,
            title: 'Biometric Authentication',
            subtitle: settings.biometricEnabled
                ? 'Use fingerprint or face ID'
                : 'Enable biometric login',
            switchValue: settings.biometricEnabled,
            onSwitchChanged: (value) => _controller.toggleBiometric(value),
          ),
          _buildSecurityCard(
            icon: Icons.privacy_tip,
            title: 'Security Alerts',
            subtitle: 'Get notified of suspicious activities',
            switchValue: true, // Assuming enabled by default
            onSwitchChanged: (value) => _controller.enableSecurityAlerts(value),
          ),
          const SizedBox(height: 32),
          _buildSecurityScore(settings),
          const SizedBox(height: 24),
          _buildSecurityTips(),
        ],
      ),
    );
  }

  Widget _buildSecurityCard({
    required IconData icon,
    required String title,
    required String subtitle,
    VoidCallback? action,
    bool? switchValue,
    ValueChanged<bool>? onSwitchChanged,
  }) {
    return Card(
      margin: const EdgeInsets.only(bottom: 12),
      child: ListTile(
        leading: Icon(icon, color: Theme.of(context).colorScheme.primary),
        title: Text(title, style: const TextStyle(fontWeight: FontWeight.w600)),
        subtitle: Text(subtitle),
        trailing: switchValue != null
            ? Switch(
                value: switchValue,
                onChanged: onSwitchChanged,
                activeThumbColor: Theme.of(context).colorScheme.primary,
              )
            : const Icon(Icons.chevron_right),
        onTap: action,
        contentPadding: const EdgeInsets.symmetric(
          horizontal: 16,
          vertical: 12,
        ),
      ),
    );
  }

  Widget _buildSecurityScore(settings_lib.UserSettings settings) {
    final score = _calculateSecurityScore(settings);
    final color = score >= 80
        ? Colors.green
        : score >= 60
        ? Colors.orange
        : Colors.red;

    return Container(
      padding: const EdgeInsets.all(20),
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(12),
        color: color.withOpacity(0.1),
        border: Border.all(color: color.withOpacity(0.3)),
      ),
      child: Column(
        children: [
          Row(
            children: [
              Icon(Icons.security, color: color),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    const Text(
                      'Security Score',
                      style: TextStyle(
                        fontWeight: FontWeight.bold,
                        fontSize: 16,
                      ),
                    ),
                    Text(
                      'Your account security is ${score >= 80
                          ? 'Strong'
                          : score >= 60
                          ? 'Moderate'
                          : 'Weak'}',
                      style: TextStyle(color: Colors.grey.shade600),
                    ),
                  ],
                ),
              ),
              Text(
                '$score%',
                style: TextStyle(
                  fontSize: 32,
                  fontWeight: FontWeight.bold,
                  color: color,
                ),
              ),
            ],
          ),
          const SizedBox(height: 16),
          LinearProgressIndicator(
            value: score / 100,
            backgroundColor: Colors.grey.shade200,
            color: color,
          ),
          const SizedBox(height: 12),
          Text(
            _getSecurityRecommendations(settings),
            style: TextStyle(color: Colors.grey.shade600),
            textAlign: TextAlign.center,
          ),
        ],
      ),
    );
  }

  Widget _buildSecurityTips() {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              'Security Tips',
              style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 12),
            ..._securityTips.map(
              (tip) => Padding(
                padding: const EdgeInsets.only(bottom: 8),
                child: Row(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    const Icon(
                      Icons.check_circle,
                      size: 16,
                      color: Colors.green,
                    ),
                    const SizedBox(width: 8),
                    Expanded(child: Text(tip)),
                  ],
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }

  int _calculateSecurityScore(settings_lib.UserSettings settings) {
    int score = 40; // Base score

    if (settings.twoFactorEnabled) score += 30;
    if (settings.biometricEnabled) score += 20;

    return score.clamp(0, 100);
  }

  String _getSecurityRecommendations(settings_lib.UserSettings settings) {
    final recommendations = <String>[];

    if (!settings.twoFactorEnabled) {
      recommendations.add('Enable two-factor authentication');
    }
    if (!settings.biometricEnabled) {
      recommendations.add('Enable biometric login');
    }

    if (recommendations.isEmpty) {
      return 'Great! Your security settings are optimal.';
    }

    return 'Recommendations: ${recommendations.join(', ')}';
  }

  final List<String> _securityTips = [
    'Use a strong, unique password',
    'Enable two-factor authentication',
    'Regularly review connected devices',
    'Log out from unused devices',
    'Be cautious of phishing attempts',
    'Keep the app updated',
    'Use biometric authentication when available',
  ];

  void _changePassword() {
    // Show password change dialog
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Change Password'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            TextField(
              obscureText: true,
              decoration: const InputDecoration(labelText: 'Current Password'),
            ),
            const SizedBox(height: 16),
            TextField(
              obscureText: true,
              decoration: const InputDecoration(labelText: 'New Password'),
            ),
            const SizedBox(height: 16),
            TextField(
              obscureText: true,
              decoration: const InputDecoration(
                labelText: 'Confirm New Password',
              ),
            ),
          ],
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('Cancel'),
          ),
          ElevatedButton(
            onPressed: () {
              // In a real app, this would call the controller's changePassword method
              _controller.changePassword('current_password', 'new_password');
              Navigator.pop(context);
            },
            child: const Text('Change'),
          ),
        ],
      ),
    );
  }
}
