// profile.dart
class Profile {

  Profile({
    required this.id,
    required this.name,
    required this.email,
    required this.phone,
    this.avatarUrl = '',
    this.bio = '',
    required this.memberSince,
    this.verificationLevel = 'Basic',
    this.rating,
    this.badges = const [],
    this.metadata,
  });
  final String id;
  final String name;
  final String email;
  final String phone;
  final String avatarUrl;
  final String bio;
  final DateTime memberSince;
  final String verificationLevel;
  final double? rating;
  final List<String> badges;
  final Map<String, dynamic>? metadata;

  String get memberSinceFormatted {
    final now = DateTime.now();
    final difference = now.difference(memberSince);

    if (difference.inDays < 1) return 'Today';
    if (difference.inDays < 7) return '${difference.inDays} days';
    if (difference.inDays < 30) return '${difference.inDays ~/ 7} weeks';
    if (difference.inDays < 365) return '${difference.inDays ~/ 30} months';
    return '${difference.inDays ~/ 365} years';
  }
}

// user_settings.dart
class UserSettings {

  UserSettings({
    this.language = 'English',
    this.currency = 'USD',
    this.notificationsEnabled = true,
    this.biometricEnabled = false,
    this.twoFactorEnabled = false,
    this.connectedDevices = 1,
    this.preferences = const {},
  });
  final String language;
  final String currency;
  final bool notificationsEnabled;
  final bool biometricEnabled;
  final bool twoFactorEnabled;
  final int connectedDevices;
  final Map<String, dynamic> preferences;
}
