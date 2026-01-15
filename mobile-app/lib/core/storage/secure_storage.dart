import 'package:flutter/foundation.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';

/// Secure storage service for sensitive data like tokens, passwords, etc.
/// Uses flutter_secure_storage which provides encrypted storage
class SecureStorage {

  // Singleton pattern
  factory SecureStorage() {
    _instance ??= SecureStorage._internal();
    return _instance!;
  }

  SecureStorage._internal() {
    _storage = const FlutterSecureStorage(
      aOptions: AndroidOptions(
        encryptedSharedPreferences: true,
        resetOnError: true,
      ),
      iOptions: IOSOptions(accessibility: KeychainAccessibility.first_unlock),
    );
  }
  static SecureStorage? _instance;
  late final FlutterSecureStorage _storage;

  // Storage keys
  static const String keyAccessToken = 'access_token';
  static const String keyRefreshToken = 'refresh_token';
  static const String keyUserId = 'user_id';
  static const String keyUserEmail = 'user_email';
  static const String keyBiometricEnabled = 'biometric_enabled';
  static const String keyPin = 'user_pin';
  static const String keyEncryptionKey = 'encryption_key';
  static const String keyApiKey = 'api_key';
  static const String keyDeviceId = 'device_id';

  /// Write data to secure storage
  Future<bool> write({required String key, required String value}) async {
    try {
      await _storage.write(key: key, value: value);
      debugPrint('✅ SecureStorage: Written key: $key');
      return true;
    } catch (e) {
      debugPrint('❌ SecureStorage write error for key $key: $e');
      return false;
    }
  }

  /// Read data from secure storage
  Future<String?> read({required String key}) async {
    try {
      final value = await _storage.read(key: key);
      if (value != null) {
        debugPrint('✅ SecureStorage: Read key: $key');
      }
      return value;
    } catch (e) {
      debugPrint('❌ SecureStorage read error for key $key: $e');
      return null;
    }
  }

  /// Delete data from secure storage
  Future<bool> delete({required String key}) async {
    try {
      await _storage.delete(key: key);
      debugPrint('✅ SecureStorage: Deleted key: $key');
      return true;
    } catch (e) {
      debugPrint('❌ SecureStorage delete error for key $key: $e');
      return false;
    }
  }

  /// Check if key exists
  Future<bool> containsKey({required String key}) async {
    try {
      final value = await _storage.read(key: key);
      return value != null;
    } catch (e) {
      debugPrint('❌ SecureStorage containsKey error for key $key: $e');
      return false;
    }
  }

  /// Delete all data from secure storage
  Future<bool> deleteAll() async {
    try {
      await _storage.deleteAll();
      debugPrint('✅ SecureStorage: All data deleted');
      return true;
    } catch (e) {
      debugPrint('❌ SecureStorage deleteAll error: $e');
      return false;
    }
  }

  /// Read all data from secure storage
  Future<Map<String, String>> readAll() async {
    try {
      final all = await _storage.readAll();
      debugPrint('✅ SecureStorage: Read all data (${all.length} items)');
      return all;
    } catch (e) {
      debugPrint('❌ SecureStorage readAll error: $e');
      return {};
    }
  }

  // ============================================================================
  // TOKEN MANAGEMENT
  // ============================================================================

  /// Save access token
  Future<bool> saveAccessToken(String token) async {
    return await write(key: keyAccessToken, value: token);
  }

  /// Get access token
  Future<String?> getAccessToken() async {
    return await read(key: keyAccessToken);
  }

  /// Delete access token
  Future<bool> deleteAccessToken() async {
    return await delete(key: keyAccessToken);
  }

  /// Save refresh token
  Future<bool> saveRefreshToken(String token) async {
    return await write(key: keyRefreshToken, value: token);
  }

  /// Get refresh token
  Future<String?> getRefreshToken() async {
    return await read(key: keyRefreshToken);
  }

  /// Delete refresh token
  Future<bool> deleteRefreshToken() async {
    return await delete(key: keyRefreshToken);
  }

  /// Save both tokens
  Future<bool> saveTokens({
    required String accessToken,
    required String refreshToken,
  }) async {
    final accessSaved = await saveAccessToken(accessToken);
    final refreshSaved = await saveRefreshToken(refreshToken);
    return accessSaved && refreshSaved;
  }

  /// Delete both tokens
  Future<bool> deleteTokens() async {
    final accessDeleted = await deleteAccessToken();
    final refreshDeleted = await deleteRefreshToken();
    return accessDeleted && refreshDeleted;
  }

  /// Check if user has valid tokens
  Future<bool> hasValidTokens() async {
    final accessToken = await getAccessToken();
    final refreshToken = await getRefreshToken();
    return accessToken != null &&
        accessToken.isNotEmpty &&
        refreshToken != null &&
        refreshToken.isNotEmpty;
  }

  // ============================================================================
  // USER DATA MANAGEMENT
  // ============================================================================

  /// Save user ID
  Future<bool> saveUserId(String userId) async {
    return await write(key: keyUserId, value: userId);
  }

  /// Get user ID
  Future<String?> getUserId() async {
    return await read(key: keyUserId);
  }

  /// Delete user ID
  Future<bool> deleteUserId() async {
    return await delete(key: keyUserId);
  }

  /// Save user email
  Future<bool> saveUserEmail(String email) async {
    return await write(key: keyUserEmail, value: email);
  }

  /// Get user email
  Future<String?> getUserEmail() async {
    return await read(key: keyUserEmail);
  }

  /// Delete user email
  Future<bool> deleteUserEmail() async {
    return await delete(key: keyUserEmail);
  }

  // ============================================================================
  // BIOMETRIC & SECURITY
  // ============================================================================

  /// Save biometric enabled status
  Future<bool> setBiometricEnabled(bool enabled) async {
    return await write(key: keyBiometricEnabled, value: enabled.toString());
  }

  /// Check if biometric is enabled
  Future<bool> isBiometricEnabled() async {
    final value = await read(key: keyBiometricEnabled);
    return value?.toLowerCase() == 'true';
  }

  /// Save PIN
  Future<bool> savePin(String pin) async {
    return await write(key: keyPin, value: pin);
  }

  /// Get PIN
  Future<String?> getPin() async {
    return await read(key: keyPin);
  }

  /// Delete PIN
  Future<bool> deletePin() async {
    return await delete(key: keyPin);
  }

  /// Verify PIN
  Future<bool> verifyPin(String pin) async {
    final storedPin = await getPin();
    return storedPin != null && storedPin == pin;
  }

  // ============================================================================
  // API & DEVICE
  // ============================================================================

  /// Save API key
  Future<bool> saveApiKey(String apiKey) async {
    return await write(key: keyApiKey, value: apiKey);
  }

  /// Get API key
  Future<String?> getApiKey() async {
    return await read(key: keyApiKey);
  }

  /// Delete API key
  Future<bool> deleteApiKey() async {
    return await delete(key: keyApiKey);
  }

  /// Save device ID
  Future<bool> saveDeviceId(String deviceId) async {
    return await write(key: keyDeviceId, value: deviceId);
  }

  /// Get device ID
  Future<String?> getDeviceId() async {
    return await read(key: keyDeviceId);
  }

  /// Delete device ID
  Future<bool> deleteDeviceId() async {
    return await delete(key: keyDeviceId);
  }

  // ============================================================================
  // ENCRYPTION KEY MANAGEMENT
  // ============================================================================

  /// Save encryption key
  Future<bool> saveEncryptionKey(String key) async {
    return await write(key: keyEncryptionKey, value: key);
  }

  /// Get encryption key
  Future<String?> getEncryptionKey() async {
    return await read(key: keyEncryptionKey);
  }

  /// Delete encryption key
  Future<bool> deleteEncryptionKey() async {
    return await delete(key: keyEncryptionKey);
  }

  // ============================================================================
  // UTILITY METHODS
  // ============================================================================

  /// Clear all user-related data (logout)
  Future<bool> clearUserData() async {
    try {
      await deleteTokens();
      await deleteUserId();
      await deleteUserEmail();
      await deletePin();
      debugPrint('✅ SecureStorage: All user data cleared');
      return true;
    } catch (e) {
      debugPrint('❌ SecureStorage clearUserData error: $e');
      return false;
    }
  }

  /// Get storage statistics
  Future<Map<String, dynamic>> getStorageStats() async {
    try {
      final all = await readAll();
      return {
        'total_items': all.length,
        'has_access_token': all.containsKey(keyAccessToken),
        'has_refresh_token': all.containsKey(keyRefreshToken),
        'has_user_id': all.containsKey(keyUserId),
        'has_user_email': all.containsKey(keyUserEmail),
        'has_pin': all.containsKey(keyPin),
        'has_api_key': all.containsKey(keyApiKey),
        'has_device_id': all.containsKey(keyDeviceId),
        'biometric_enabled': await isBiometricEnabled(),
      };
    } catch (e) {
      debugPrint('❌ SecureStorage getStorageStats error: $e');
      return {};
    }
  }

  /// Migrate data from one key to another
  Future<bool> migrateKey({
    required String oldKey,
    required String newKey,
  }) async {
    try {
      final value = await read(key: oldKey);
      if (value != null) {
        await write(key: newKey, value: value);
        await delete(key: oldKey);
        debugPrint('✅ SecureStorage: Migrated $oldKey to $newKey');
        return true;
      }
      return false;
    } catch (e) {
      debugPrint('❌ SecureStorage migrateKey error: $e');
      return false;
    }
  }

  /// Backup all secure data (returns encrypted map)
  Future<Map<String, String>> backup() async {
    try {
      return await readAll();
    } catch (e) {
      debugPrint('❌ SecureStorage backup error: $e');
      return {};
    }
  }

  /// Restore data from backup
  Future<bool> restore(Map<String, String> backup) async {
    try {
      for (final entry in backup.entries) {
        await write(key: entry.key, value: entry.value);
      }
      debugPrint('✅ SecureStorage: Restored ${backup.length} items');
      return true;
    } catch (e) {
      debugPrint('❌ SecureStorage restore error: $e');
      return false;
    }
  }
}
