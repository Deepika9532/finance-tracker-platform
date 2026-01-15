import 'package:equatable/equatable.dart';

/// --------------------
/// USER ENTITY
/// --------------------
class User extends Equatable {

  const User({
    required this.id,
    required this.name,
    required this.email,
    this.phone,
    this.avatarUrl,
    required this.createdAt,
    required this.updatedAt,
    required this.emailVerified,
    required this.preferences,
  });

  factory User.fromJson(Map<String, dynamic> json) {
    return User(
      id: json['id'] as String,
      name: json['name'] as String,
      email: json['email'] as String,
      phone: json['phone'] as String?,
      avatarUrl: json['avatar_url'] as String?,
      createdAt: DateTime.parse(json['created_at'] as String),
      updatedAt: DateTime.parse(json['updated_at'] as String),
      emailVerified: json['email_verified'] as bool? ?? false,
      preferences: UserPreferences.fromJson(
        json['preferences'] as Map<String, dynamic>? ?? {},
      ),
    );
  }
  final String id;
  final String name;
  final String email;
  final String? phone;
  final String? avatarUrl;
  final DateTime createdAt;
  final DateTime updatedAt;
  final bool emailVerified;
  final UserPreferences preferences;

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'name': name,
      'email': email,
      'phone': phone,
      'avatar_url': avatarUrl,
      'created_at': createdAt.toIso8601String(),
      'updated_at': updatedAt.toIso8601String(),
      'email_verified': emailVerified,
      'preferences': preferences.toJson(),
    };
  }

  User copyWith({
    String? id,
    String? name,
    String? email,
    String? phone,
    String? avatarUrl,
    DateTime? createdAt,
    DateTime? updatedAt,
    bool? emailVerified,
    UserPreferences? preferences,
  }) {
    return User(
      id: id ?? this.id,
      name: name ?? this.name,
      email: email ?? this.email,
      phone: phone ?? this.phone,
      avatarUrl: avatarUrl ?? this.avatarUrl,
      createdAt: createdAt ?? this.createdAt,
      updatedAt: updatedAt ?? this.updatedAt,
      emailVerified: emailVerified ?? this.emailVerified,
      preferences: preferences ?? this.preferences,
    );
  }

  @override
  List<Object?> get props => [
    id,
    name,
    email,
    phone,
    avatarUrl,
    createdAt,
    updatedAt,
    emailVerified,
    preferences,
  ];
}

/// --------------------
/// USER PREFERENCES
/// --------------------
class UserPreferences extends Equatable {

  const UserPreferences({
    this.currency = 'USD',
    this.language = 'en',
    this.notificationsEnabled = true,
    this.biometricAuthEnabled = false,
    this.dashboardLayoutType = DashboardLayoutType.defaultLayout,
    this.dataSyncTime,
  });

  factory UserPreferences.fromJson(Map<String, dynamic> json) {
    return UserPreferences(
      currency: json['currency'] as String? ?? 'USD',
      language: json['language'] as String? ?? 'en',
      notificationsEnabled: json['notifications_enabled'] as bool? ?? true,
      biometricAuthEnabled: json['biometric_auth_enabled'] as bool? ?? false,
      dashboardLayoutType: DashboardLayoutType.values.firstWhere(
        (e) => e.name == (json['dashboard_layout'] as String?),
        orElse: () => DashboardLayoutType.defaultLayout,
      ),
      dataSyncTime: json['data_sync_time'] != null
          ? DateTime.parse(json['data_sync_time'] as String)
          : null,
    );
  }
  final String currency;
  final String language;
  final bool notificationsEnabled;
  final bool biometricAuthEnabled;
  final DashboardLayoutType dashboardLayoutType;
  final DateTime? dataSyncTime;

  Map<String, dynamic> toJson() {
    return {
      'currency': currency,
      'language': language,
      'notifications_enabled': notificationsEnabled,
      'biometric_auth_enabled': biometricAuthEnabled,
      'dashboard_layout': dashboardLayoutType.name,
      'data_sync_time': dataSyncTime?.toIso8601String(),
    };
  }

  UserPreferences copyWith({
    String? currency,
    String? language,
    bool? notificationsEnabled,
    bool? biometricAuthEnabled,
    DashboardLayoutType? dashboardLayoutType,
    DateTime? dataSyncTime,
  }) {
    return UserPreferences(
      currency: currency ?? this.currency,
      language: language ?? this.language,
      notificationsEnabled: notificationsEnabled ?? this.notificationsEnabled,
      biometricAuthEnabled: biometricAuthEnabled ?? this.biometricAuthEnabled,
      dashboardLayoutType: dashboardLayoutType ?? this.dashboardLayoutType,
      dataSyncTime: dataSyncTime ?? this.dataSyncTime,
    );
  }

  @override
  List<Object?> get props => [
    currency,
    language,
    notificationsEnabled,
    biometricAuthEnabled,
    dashboardLayoutType,
    dataSyncTime,
  ];
}

/// --------------------
/// DASHBOARD LAYOUT TYPE (ENUM)
/// --------------------
/// This represents *user preference*, not widget geometry
enum DashboardLayoutType {
  defaultLayout('default'),
  compact('compact'),
  detailed('detailed'),
  custom('custom');

  final String value;
  const DashboardLayoutType(this.value);
}
