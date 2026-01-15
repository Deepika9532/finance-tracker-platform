import 'package:flutter/foundation.dart';

/// Environment types for the application
enum Environment { development, staging, production }

/// Application configuration class
class AppConfig {
  factory AppConfig() => _instance;
  AppConfig._internal();
  // Singleton instance
  static final AppConfig _instance = AppConfig._internal();

  // Current environment
  Environment _environment = Environment.development;
  Environment get environment => _environment;

  // App Information
  static const String appName = 'Finance Tracker';
  static const String appVersion = '1.0.0';
  static const String buildNumber = '1';
  static const String packageName = 'com.example.finance_tracker';

  // Feature Flags
  static const bool enableAnalytics = true;
  static const bool enableCrashReporting = true;
  static const bool enablePushNotifications = true;
  static const bool enableBiometricAuth = true;
  static const bool enableDarkMode = true;
  static const bool enableOfflineMode = true;
  static bool get enableDebugMode => kDebugMode;

  // Timeout Configuration
  static const Duration connectionTimeout = Duration(seconds: 30);
  static const Duration receiveTimeout = Duration(seconds: 30);
  static const Duration sendTimeout = Duration(seconds: 30);

  // Pagination
  static const int defaultPageSize = 20;
  static const int maxPageSize = 100;

  // Cache Configuration
  static const Duration cacheExpiration = Duration(hours: 24);
  static const int maxCacheSize = 50; // MB

  // Image Configuration
  static const int maxImageWidth = 1920;
  static const int maxImageHeight = 1080;
  static const int imageQuality = 85;
  static const int maxImageSizeMB = 5;

  // File Upload Configuration
  static const int maxFileSize = 10 * 1024 * 1024; // 10 MB
  static const List<String> allowedFileTypes = [
    'jpg',
    'jpeg',
    'png',
    'pdf',
    'doc',
    'docx',
  ];

  // Security Configuration
  static const int maxLoginAttempts = 5;
  static const Duration loginLockoutDuration = Duration(minutes: 15);
  static const Duration sessionTimeout = Duration(hours: 2);
  static const bool requireStrongPassword = true;
  static const int minPasswordLength = 8;

  // UI Configuration
  static const Duration animationDuration = Duration(milliseconds: 300);
  static const Duration debounceDelay = Duration(milliseconds: 500);
  static const Duration toastDuration = Duration(seconds: 3);
  static const Duration snackbarDuration = Duration(seconds: 4);

  // Locale Configuration
  static const String defaultLanguage = 'en';
  static const List<String> supportedLanguages = ['en', 'es', 'fr', 'de'];

  // Storage Keys
  static const String tokenKey = 'auth_token';
  static const String refreshTokenKey = 'refresh_token';
  static const String userKey = 'user_data';
  static const String themeKey = 'theme_mode';
  static const String languageKey = 'language';
  static const String onboardingKey = 'onboarding_completed';

  // External Services
  static const String googleMapsApiKey = 'YOUR_GOOGLE_MAPS_API_KEY';
  static const String firebaseApiKey = 'YOUR_FIREBASE_API_KEY';
  static const String stripePublishableKey = 'YOUR_STRIPE_KEY';
  static const String oneSignalAppId = 'YOUR_ONESIGNAL_APP_ID';

  // Social Media Links
  static const String websiteUrl = 'https://yourwebsite.com';
  static const String supportEmail = 'support@yourapp.com';
  static const String privacyPolicyUrl = 'https://yourwebsite.com/privacy';
  static const String termsOfServiceUrl = 'https://yourwebsite.com/terms';
  static const String facebookUrl = 'https://facebook.com/yourapp';
  static const String twitterUrl = 'https://twitter.com/yourapp';
  static const String instagramUrl = 'https://instagram.com/yourapp';

  // Environment-specific getters
  bool get isDevelopment => _environment == Environment.development;
  bool get isStaging => _environment == Environment.staging;
  bool get isProduction => _environment == Environment.production;

  /// Initialize the app configuration
  void initialize(Environment env) {
    _environment = env;
    if (kDebugMode) {
      print('🚀 App initialized in ${env.name} mode');
      print('📱 App Name: $appName');
      print('📦 Version: $appVersion ($buildNumber)');
      print('🔧 Debug Mode: $enableDebugMode');
    }
  }

  /// Get environment-specific configuration
  static String getEnvironmentName() {
    return _instance._environment.name.toUpperCase();
  }

  /// Check if feature is enabled
  static bool isFeatureEnabled(String featureName) {
    switch (featureName) {
      case 'analytics':
        return enableAnalytics;
      case 'crash_reporting':
        return enableCrashReporting;
      case 'push_notifications':
        return enablePushNotifications;
      case 'biometric_auth':
        return enableBiometricAuth;
      case 'dark_mode':
        return enableDarkMode;
      case 'offline_mode':
        return enableOfflineMode;
      default:
        return false;
    }
  }

  /// Validate file size
  static bool isFileSizeValid(int fileSize) {
    return fileSize <= maxFileSize;
  }

  /// Validate file type
  static bool isFileTypeAllowed(String extension) {
    return allowedFileTypes.contains(extension.toLowerCase());
  }

  /// Get formatted app version
  static String get formattedVersion => 'v$appVersion ($buildNumber)';

  /// Get app info string
  static String get appInfo => '$appName $formattedVersion';
}

/// Extension for easy access to app config
extension AppConfigExtension on AppConfig {
  /// Print configuration summary
  void printConfigSummary() {
    if (kDebugMode) {
      print('═══════════════════════════════════════');
      print('          APP CONFIGURATION            ');
      print('═══════════════════════════════════════');
      print('Environment: ${_environment.name}');
      print('App Name: ${AppConfig.appName}');
      print('Version: ${AppConfig.formattedVersion}');
      print('Package: ${AppConfig.packageName}');
      print('───────────────────────────────────────');
      print('Features:');
      print('  Analytics: ${AppConfig.enableAnalytics}');
      print('  Crash Reporting: ${AppConfig.enableCrashReporting}');
      print('  Push Notifications: ${AppConfig.enablePushNotifications}');
      print('  Biometric Auth: ${AppConfig.enableBiometricAuth}');
      print('  Dark Mode: ${AppConfig.enableDarkMode}');
      print('  Offline Mode: ${AppConfig.enableOfflineMode}');
      print('═══════════════════════════════════════');
    }
  }
}
