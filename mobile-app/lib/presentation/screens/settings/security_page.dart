import 'package:auto_route/auto_route.dart';
import 'package:flutter/material.dart';

@RoutePage()
class SecurityPage extends StatelessWidget {
  const SecurityPage({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Security'), elevation: 0),
      body: const SecurityContent(),
    );
  }
}

class SecurityContent extends StatelessWidget {
  const SecurityContent({super.key});

  @override
  Widget build(BuildContext context) {
    return ListView(
      children: [
        // Security Status
        _buildSecurityStatusCard(),

        const SizedBox(height: 16),

        // Authentication Settings
        _buildAuthSettings(),

        const SizedBox(height: 16),

        // Privacy Settings
        _buildPrivacySettings(),

        const SizedBox(height: 16),

        // Account Actions
        _buildAccountActions(),
      ],
    );
  }

  Widget _buildSecurityStatusCard() {
    return Card(
      margin: const EdgeInsets.symmetric(horizontal: 16),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              'Security Status',
              style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 12),
            Row(
              children: [
                Container(
                  padding: const EdgeInsets.all(8),
                  decoration: BoxDecoration(
                    color: Colors.green.withOpacity(0.1),
                    borderRadius: BorderRadius.circular(8),
                  ),
                  child: Icon(Icons.shield, color: Colors.green, size: 24),
                ),
                const SizedBox(width: 12),
                const Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        'All Good',
                        style: TextStyle(
                          fontSize: 16,
                          fontWeight: FontWeight.w500,
                        ),
                      ),
                      Text(
                        'Your account is secure',
                        style: TextStyle(color: Colors.grey, fontSize: 14),
                      ),
                    ],
                  ),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildAuthSettings() {
    return Card(
      margin: const EdgeInsets.symmetric(horizontal: 16),
      child: Column(
        children: [
          _buildSecurityOption(
            icon: Icons.lock,
            title: 'Change Password',
            subtitle: 'Update your account password',
            onTap: () {},
          ),
          const Divider(height: 1),
          _buildSecurityOption(
            icon: Icons.phonelink_lock,
            title: 'Two-Factor Authentication',
            subtitle: 'Add extra security to your account',
            trailing: Switch(value: false, onChanged: (value) {}),
            onTap: () {},
          ),
          const Divider(height: 1),
          _buildSecurityOption(
            icon: Icons.fingerprint,
            title: 'Biometric Login',
            subtitle: 'Use fingerprint or face recognition',
            trailing: Switch(value: true, onChanged: (value) {}),
            onTap: () {},
          ),
        ],
      ),
    );
  }

  Widget _buildPrivacySettings() {
    return Card(
      margin: const EdgeInsets.symmetric(horizontal: 16),
      child: Column(
        children: [
          _buildSecurityOption(
            icon: Icons.visibility,
            title: 'Visibility Settings',
            subtitle: 'Control who can see your profile',
            onTap: () {},
          ),
          const Divider(height: 1),
          _buildSecurityOption(
            icon: Icons.location_on,
            title: 'Location Services',
            subtitle: 'Manage location sharing',
            trailing: Switch(value: true, onChanged: (value) {}),
            onTap: () {},
          ),
          const Divider(height: 1),
          _buildSecurityOption(
            icon: Icons.app_registration,
            title: 'Login History',
            subtitle: 'View recent account activity',
            onTap: () {},
          ),
        ],
      ),
    );
  }

  Widget _buildAccountActions() {
    return Card(
      margin: const EdgeInsets.symmetric(horizontal: 16),
      child: Column(
        children: [
          _buildSecurityOption(
            icon: Icons.privacy_tip,
            title: 'Privacy Policy',
            onTap: () {},
          ),
          const Divider(height: 1),
          _buildSecurityOption(
            icon: Icons.gavel,
            title: 'Terms of Service',
            onTap: () {},
          ),
          const Divider(height: 1),
          _buildSecurityOption(
            icon: Icons.delete,
            title: 'Delete Account',
            titleColor: Colors.red,
            onTap: () {},
          ),
        ],
      ),
    );
  }

  Widget _buildSecurityOption({
    required IconData icon,
    required String title,
    String? subtitle,
    VoidCallback? onTap,
    Widget? trailing,
    Color? titleColor,
  }) {
    return Builder(
      builder: (context) {
        return ListTile(
          leading: Container(
            width: 40,
            height: 40,
            decoration: BoxDecoration(
              color: Theme.of(context).colorScheme.primary.withOpacity(0.1),
              borderRadius: BorderRadius.circular(10),
            ),
            child: Icon(icon, color: Theme.of(context).colorScheme.primary),
          ),
          title: Text(title, style: TextStyle(color: titleColor)),
          subtitle: subtitle != null ? Text(subtitle) : null,
          trailing: trailing ?? const Icon(Icons.chevron_right),
          onTap: onTap,
        );
      },
    );
  }
}
