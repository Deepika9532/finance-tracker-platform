// lib/presentation/screens/analytics/models/settings.dart
import 'package:equatable/equatable.dart';

class Settings extends Equatable {

  const Settings({
    required this.darkModeEnabled,
    required this.biometricEnabled,
    required this.notificationsEnabled,
    required this.currency,
    required this.language,
  });

  factory Settings.defaultSettings() {
    return const Settings(
      darkModeEnabled: false,
      biometricEnabled: false,
      notificationsEnabled: true,
      currency: 'USD',
      language: 'en',
    );
  }

  factory Settings.fromJson(Map<String, dynamic> json) {
    return Settings(
      darkModeEnabled: json['darkModeEnabled'] as bool? ?? false,
      biometricEnabled: json['biometricEnabled'] as bool? ?? false,
      notificationsEnabled: json['notificationsEnabled'] as bool? ?? true,
      currency: json['currency'] as String? ?? 'USD',
      language: json['language'] as String? ?? 'en',
    );
  }
  final bool darkModeEnabled;
  final bool biometricEnabled;
  final bool notificationsEnabled;
  final String currency;
  final String language;

  @override
  List<Object> get props => [
    darkModeEnabled,
    biometricEnabled,
    notificationsEnabled,
    currency,
    language,
  ];

  Settings copyWith({
    bool? darkModeEnabled,
    bool? biometricEnabled,
    bool? notificationsEnabled,
    String? currency,
    String? language,
  }) {
    return Settings(
      darkModeEnabled: darkModeEnabled ?? this.darkModeEnabled,
      biometricEnabled: biometricEnabled ?? this.biometricEnabled,
      notificationsEnabled: notificationsEnabled ?? this.notificationsEnabled,
      currency: currency ?? this.currency,
      language: language ?? this.language,
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'darkModeEnabled': darkModeEnabled,
      'biometricEnabled': biometricEnabled,
      'notificationsEnabled': notificationsEnabled,
      'currency': currency,
      'language': language,
    };
  }
}