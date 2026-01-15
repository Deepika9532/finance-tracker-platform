class UserSettings {
  UserSettings({
    required this.id,
    this.language = 'English',
    this.currency = 'USD',
    this.notificationsEnabled = true,
    this.biometricEnabled = false,
    this.twoFactorEnabled = false,
    this.connectedDevices = 1,
  });

  final String id;
  final String language;
  final String currency;
  final bool notificationsEnabled;
  final bool biometricEnabled;
  final bool twoFactorEnabled;
  final int connectedDevices;

  UserSettings copyWith({
    String? id,
    String? language,
    String? currency,
    bool? notificationsEnabled,
    bool? biometricEnabled,
    bool? twoFactorEnabled,
    int? connectedDevices,
  }) {
    return UserSettings(
      id: id ?? this.id,
      language: language ?? this.language,
      currency: currency ?? this.currency,
      notificationsEnabled: notificationsEnabled ?? this.notificationsEnabled,
      biometricEnabled: biometricEnabled ?? this.biometricEnabled,
      twoFactorEnabled: twoFactorEnabled ?? this.twoFactorEnabled,
      connectedDevices: connectedDevices ?? this.connectedDevices,
    );
  }
}
