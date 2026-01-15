import 'dart:async';
import 'dart:convert';
import 'package:flutter/foundation.dart';
import 'package:local_auth/local_auth.dart';
import 'package:local_auth_android/local_auth_android.dart';
import 'package:shared_preferences/shared_preferences.dart';

class BiometricService {
  factory BiometricService() => _instance;

  BiometricService._create();
  static final BiometricService _instance = BiometricService._create();

  final LocalAuthentication _auth = LocalAuthentication();
  bool _isInitialized = false;
  BiometricType _availableBiometrics = BiometricType.weak;
  bool _isDeviceSupported = false;

  static const String _biometricEnabledKey = 'biometric_enabled';
  static const String _biometricTypeKey = 'biometric_type';

  Future<void> initialize() async {
    if (_isInitialized) return;

    try {
      // Check device support
      _isDeviceSupported = await _auth.isDeviceSupported();

      if (_isDeviceSupported) {
        // Get available biometrics
        final availableBiometrics = await _auth.getAvailableBiometrics();

        if (availableBiometrics.contains(BiometricType.strong)) {
          _availableBiometrics = BiometricType.strong;
        } else if (availableBiometrics.contains(BiometricType.face)) {
          _availableBiometrics = BiometricType.face;
        } else if (availableBiometrics.contains(BiometricType.fingerprint)) {
          _availableBiometrics = BiometricType.fingerprint;
        } else if (availableBiometrics.contains(BiometricType.iris)) {
          _availableBiometrics = BiometricType.iris;
        }

        // Save biometric type
        final prefs = await SharedPreferences.getInstance();
        await prefs.setString(
          _biometricTypeKey,
          _availableBiometrics.toString(),
        );
      }

      _isInitialized = true;
      debugPrint(
        'Biometric service initialized. Supported: $_isDeviceSupported, Type: $_availableBiometrics',
      );
    } catch (e) {
      debugPrint('Failed to initialize biometric service: $e');
    }
  }

  // Public API
  Future<bool> isBiometricAvailable() async {
    if (!_isInitialized) await initialize();

    if (!_isDeviceSupported) return false;

    try {
      final canCheck = await _auth.canCheckBiometrics;
      final isAvailable = await _auth.isDeviceSupported();
      return canCheck && isAvailable;
    } catch (e) {
      debugPrint('Error checking biometric availability: $e');
      return false;
    }
  }

  Future<BiometricType> getAvailableBiometricType() async {
    if (!_isInitialized) await initialize();
    return _availableBiometrics;
  }

  Future<bool> authenticate({
    required String reason,
    bool stickyAuth = false,
    bool useErrorDialogs = true,
    bool sensitiveTransaction = true,
    AndroidAuthMessages? androidAuthStrings,
  }) async {
    if (!_isInitialized) await initialize();

    if (!_isDeviceSupported) {
      throw BiometricException(
        'Biometric authentication not supported on this device',
        BiometricErrorType.notSupported,
      );
    }

    try {
      final authOptions = AuthenticationOptions(
        stickyAuth: stickyAuth,
        sensitiveTransaction: sensitiveTransaction,
        biometricOnly: true,
        useErrorDialogs: useErrorDialogs,
      );

      final authenticated = await _auth.authenticate(
        localizedReason: reason,
        options: authOptions,
        authMessages: [
          AndroidAuthMessages(
            signInTitle: 'Biometric Authentication',
            cancelButton: 'Cancel',
            biometricHint: 'Verify your identity',
            biometricNotRecognized: 'Not recognized. Try again.',
            biometricRequiredTitle: 'Biometric required',
            biometricSuccess: 'Authentication successful',
            goToSettingsButton: 'Go to settings',
            goToSettingsDescription: 'Please enable biometrics',
          ),
        ],
      );

      return authenticated;
    } on Exception catch (e) {
      debugPrint('Biometric authentication error: $e');
      throw BiometricException(
        'Authentication failed: ${e.toString()}',
        _mapExceptionToErrorType(e),
      );
    }
  }

  Future<bool> authenticateWithFallback({
    required String reason,
    String fallbackTitle = 'Use Passcode',
    bool allowCredentials = true,
  }) async {
    try {
      final authenticated = await _auth.authenticate(
        localizedReason: reason,
        options: const AuthenticationOptions(
          stickyAuth: true,
          sensitiveTransaction: true,
          biometricOnly: false,
          useErrorDialogs: true,
        ),
        authMessages: [
          AndroidAuthMessages(
            signInTitle: 'Authentication Required',
            cancelButton: 'Cancel',
            biometricHint: 'Verify your identity',
            goToSettingsButton: 'Settings',
            goToSettingsDescription: 'Please enable biometrics',
          ),
        ],
      );

      return authenticated;
    } catch (e) {
      debugPrint('Authentication with fallback failed: $e');
      return false;
    }
  }

  Future<bool> isBiometricEnabled() async {
    final prefs = await SharedPreferences.getInstance();
    return prefs.getBool(_biometricEnabledKey) ?? false;
  }

  Future<void> enableBiometric(bool enabled) async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setBool(_biometricEnabledKey, enabled);
  }

  Future<void> storeCredentialsWithBiometric({
    required String key,
    required String value,
    required String prompt,
  }) async {
    final authenticated = await authenticate(reason: prompt);

    if (authenticated) {
      // Store encrypted credentials
      await _storeEncryptedData(key, value);
    } else {
      throw BiometricException(
        'Authentication failed',
        BiometricErrorType.authenticationFailed,
      );
    }
  }

  Future<String?> retrieveCredentialsWithBiometric({
    required String key,
    required String prompt,
  }) async {
    final authenticated = await authenticate(reason: prompt);

    if (authenticated) {
      return await _retrieveEncryptedData(key);
    } else {
      throw BiometricException(
        'Authentication failed',
        BiometricErrorType.authenticationFailed,
      );
    }
  }

  Future<bool> hasStoredCredentials(String key) async {
    final prefs = await SharedPreferences.getInstance();
    return prefs.containsKey('biometric_$key');
  }

  Future<void> clearStoredCredentials(String key) async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.remove('biometric_$key');
  }

  Future<void> clearAllBiometricData() async {
    final prefs = await SharedPreferences.getInstance();
    final keys = prefs.getKeys().where((key) => key.startsWith('biometric_'));

    for (final key in keys) {
      await prefs.remove(key);
    }

    await prefs.remove(_biometricEnabledKey);
    await prefs.remove(_biometricTypeKey);
  }

  // Device biometric status
  Future<BiometricStatus> getBiometricStatus() async {
    if (!_isInitialized) await initialize();

    if (!_isDeviceSupported) {
      return BiometricStatus.notSupported;
    }

    final isEnabled = await isBiometricEnabled();
    final hasBiometrics = await _hasEnrolledBiometrics();

    if (!hasBiometrics) {
      return BiometricStatus.notEnrolled;
    }

    return isEnabled ? BiometricStatus.enabled : BiometricStatus.disabled;
  }

  Future<void> openBiometricSettings() async {
    try {
      await _auth.stopAuthentication();
      // Note: Direct settings opening may not be possible on all platforms
      // This would typically require platform channels
    } catch (e) {
      debugPrint('Failed to open biometric settings: $e');
    }
  }

  // Private methods
  Future<bool> _hasEnrolledBiometrics() async {
    try {
      return await _auth.canCheckBiometrics;
    } catch (e) {
      debugPrint('Error checking enrolled biometrics: $e');
      return false;
    }
  }

  BiometricErrorType _mapExceptionToErrorType(Exception e) {
    final errorString = e.toString().toLowerCase();

    if (errorString.contains('notenrolled') ||
        errorString.contains('no biometric')) {
      return BiometricErrorType.notEnrolled;
    } else if (errorString.contains('lockedout') ||
        errorString.contains('locked out')) {
      return BiometricErrorType.lockedOut;
    } else if (errorString.contains('permanentlylockedout')) {
      return BiometricErrorType.permanentlyLockedOut;
    } else if (errorString.contains('notsupported')) {
      return BiometricErrorType.notSupported;
    } else if (errorString.contains('passcodenotset')) {
      return BiometricErrorType.passcodeNotSet;
    } else {
      return BiometricErrorType.authenticationFailed;
    }
  }

  Future<void> _storeEncryptedData(String key, String value) async {
    // In a real app, you would use proper encryption
    // For simplicity, we're using base64 encoding here
    final encoded = _base64Encode(value);
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString('biometric_$key', encoded);
  }

  Future<String?> _retrieveEncryptedData(String key) async {
    final prefs = await SharedPreferences.getInstance();
    final encoded = prefs.getString('biometric_$key');

    if (encoded != null) {
      return _base64Decode(encoded);
    }

    return null;
  }

  String _base64Encode(String text) {
    final bytes = utf8.encode(text);
    return base64.encode(bytes);
  }

  String _base64Decode(String encoded) {
    final bytes = base64.decode(encoded);
    return utf8.decode(bytes);
  }

  // Cleanup
  void dispose() {
    _auth.stopAuthentication();
  }
}

// Exceptions
class BiometricException implements Exception {
  BiometricException(this.message, this.errorType);
  final String message;
  final BiometricErrorType errorType;

  @override
  String toString() => 'BiometricException: $message ($errorType)';
}

enum BiometricErrorType {
  notSupported,
  notEnrolled,
  lockedOut,
  permanentlyLockedOut,
  authenticationFailed,
  passcodeNotSet,
  userCanceled,
  systemCanceled,
  timedOut,
}

enum BiometricStatus { notSupported, notEnrolled, disabled, enabled }
