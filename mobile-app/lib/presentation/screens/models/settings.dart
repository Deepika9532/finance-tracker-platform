import 'package:equatable/equatable.dart';

enum NotificationType { transaction, budget, security, system }

enum ThemeMode { light, dark, system }

class UserSettings extends Equatable {
  final String userId;
  final String language;
  final String currency;
  final bool notificationsEnabled;
  final bool biometricEnabled;
  final bool twoFactorEnabled;
  final bool locationTracking;
  final bool dataSharing;
  final ThemeMode themeMode;
  final List<NotificationType> notificationTypes;
  final String backupFrequency;
  final bool autoBackup;
  final bool syncAcrossDevices;

  const UserSettings({
    required this.userId,
    required this.language,
    required this.currency,
    required this.notificationsEnabled,
    required this.biometricEnabled,
    required this.twoFactorEnabled,
    required this.locationTracking,
    required this.dataSharing,
    required this.themeMode,
    required this.notificationTypes,
    required this.backupFrequency,
    required this.autoBackup,
    required this.syncAcrossDevices,
  });

  @override
  List<Object?> get props => [
    userId,
    language,
    currency,
    notificationsEnabled,
    biometricEnabled,
    twoFactorEnabled,
    locationTracking,
    dataSharing,
    themeMode,
    notificationTypes,
    backupFrequency,
    autoBackup,
    syncAcrossDevices,
  ];

  UserSettings copyWith({
    String? userId,
    String? language,
    String? currency,
    bool? notificationsEnabled,
    bool? biometricEnabled,
    bool? twoFactorEnabled,
    bool? locationTracking,
    bool? dataSharing,
    ThemeMode? themeMode,
    List<NotificationType>? notificationTypes,
    String? backupFrequency,
    bool? autoBackup,
    bool? syncAcrossDevices,
  }) {
    return UserSettings(
      userId: userId ?? this.userId,
      language: language ?? this.language,
      currency: currency ?? this.currency,
      notificationsEnabled: notificationsEnabled ?? this.notificationsEnabled,
      biometricEnabled: biometricEnabled ?? this.biometricEnabled,
      twoFactorEnabled: twoFactorEnabled ?? this.twoFactorEnabled,
      locationTracking: locationTracking ?? this.locationTracking,
      dataSharing: dataSharing ?? this.dataSharing,
      themeMode: themeMode ?? this.themeMode,
      notificationTypes: notificationTypes ?? this.notificationTypes,
      backupFrequency: backupFrequency ?? this.backupFrequency,
      autoBackup: autoBackup ?? this.autoBackup,
      syncAcrossDevices: syncAcrossDevices ?? this.syncAcrossDevices,
    );
  }

  factory UserSettings.initial() {
    return UserSettings(
      userId: '',
      language: 'en',
      currency: 'USD',
      notificationsEnabled: true,
      biometricEnabled: false,
      twoFactorEnabled: false,
      locationTracking: false,
      dataSharing: false,
      themeMode: ThemeMode.system,
      notificationTypes: [
        NotificationType.transaction,
        NotificationType.budget,
        NotificationType.security,
        NotificationType.system,
      ],
      backupFrequency: 'weekly',
      autoBackup: true,
      syncAcrossDevices: false,
    );
  }
}

// Preferences model for individual settings
class SettingPreference {
  final String key;
  final dynamic value;
  final String label;
  final String description;
  final bool isEditable;

  SettingPreference({
    required this.key,
    required this.value,
    required this.label,
    required this.description,
    this.isEditable = true,
  });
}
