import 'package:shared_preferences/shared_preferences.dart';
import 'package:flutter/foundation.dart';
import 'dart:convert';

/// Local storage service for non-sensitive data
/// Uses SharedPreferences for persistent key-value storage
class LocalStorage {

  // Singleton pattern
  factory LocalStorage() {
    _instance ??= LocalStorage._internal();
    return _instance!;
  }

  LocalStorage._internal();
  static LocalStorage? _instance;
  SharedPreferences? _prefs;

  // Storage keys
  static const String keyThemeMode = 'theme_mode';
  static const String keyLanguage = 'language';
  static const String keyIsFirstLaunch = 'is_first_launch';
  static const String keyOnboardingCompleted = 'onboarding_completed';
  static const String keyUserPreferences = 'user_preferences';
  static const String keyNotificationsEnabled = 'notifications_enabled';
  static const String keyLastSyncTime = 'last_sync_time';
  static const String keyCachedUser = 'cached_user';
  static const String keySearchHistory = 'search_history';
  static const String keyRecentItems = 'recent_items';
  static const String keyFavorites = 'favorites';
  static const String keyAppVersion = 'app_version';
  static const String keyBuildNumber = 'build_number';

  /// Initialize SharedPreferences
  Future<void> init() async {
    try {
      _prefs = await SharedPreferences.getInstance();
      debugPrint('✅ LocalStorage: Initialized');
    } catch (e) {
      debugPrint('❌ LocalStorage init error: $e');
    }
  }

  /// Get SharedPreferences instance
  SharedPreferences? get prefs => _prefs;

  /// Ensure preferences are initialized
  Future<SharedPreferences> _getPrefs() async {
    if (_prefs == null) {
      await init();
    }
    return _prefs!;
  }

  // ============================================================================
  // STRING OPERATIONS
  // ============================================================================

  /// Save string value
  Future<bool> setString(String key, String value) async {
    try {
      final prefs = await _getPrefs();
      final result = await prefs.setString(key, value);
      debugPrint('✅ LocalStorage: Set string - $key');
      return result;
    } catch (e) {
      debugPrint('❌ LocalStorage setString error for $key: $e');
      return false;
    }
  }

  /// Get string value
  Future<String?> getString(String key, {String? defaultValue}) async {
    try {
      final prefs = await _getPrefs();
      return prefs.getString(key) ?? defaultValue;
    } catch (e) {
      debugPrint('❌ LocalStorage getString error for $key: $e');
      return defaultValue;
    }
  }

  // ============================================================================
  // INT OPERATIONS
  // ============================================================================

  /// Save int value
  Future<bool> setInt(String key, int value) async {
    try {
      final prefs = await _getPrefs();
      final result = await prefs.setInt(key, value);
      debugPrint('✅ LocalStorage: Set int - $key: $value');
      return result;
    } catch (e) {
      debugPrint('❌ LocalStorage setInt error for $key: $e');
      return false;
    }
  }

  /// Get int value
  Future<int?> getInt(String key, {int? defaultValue}) async {
    try {
      final prefs = await _getPrefs();
      return prefs.getInt(key) ?? defaultValue;
    } catch (e) {
      debugPrint('❌ LocalStorage getInt error for $key: $e');
      return defaultValue;
    }
  }

  // ============================================================================
  // DOUBLE OPERATIONS
  // ============================================================================

  /// Save double value
  Future<bool> setDouble(String key, double value) async {
    try {
      final prefs = await _getPrefs();
      final result = await prefs.setDouble(key, value);
      debugPrint('✅ LocalStorage: Set double - $key: $value');
      return result;
    } catch (e) {
      debugPrint('❌ LocalStorage setDouble error for $key: $e');
      return false;
    }
  }

  /// Get double value
  Future<double?> getDouble(String key, {double? defaultValue}) async {
    try {
      final prefs = await _getPrefs();
      return prefs.getDouble(key) ?? defaultValue;
    } catch (e) {
      debugPrint('❌ LocalStorage getDouble error for $key: $e');
      return defaultValue;
    }
  }

  // ============================================================================
  // BOOL OPERATIONS
  // ============================================================================

  /// Save bool value
  Future<bool> setBool(String key, bool value) async {
    try {
      final prefs = await _getPrefs();
      final result = await prefs.setBool(key, value);
      debugPrint('✅ LocalStorage: Set bool - $key: $value');
      return result;
    } catch (e) {
      debugPrint('❌ LocalStorage setBool error for $key: $e');
      return false;
    }
  }

  /// Get bool value
  Future<bool> getBool(String key, {bool defaultValue = false}) async {
    try {
      final prefs = await _getPrefs();
      return prefs.getBool(key) ?? defaultValue;
    } catch (e) {
      debugPrint('❌ LocalStorage getBool error for $key: $e');
      return defaultValue;
    }
  }

  // ============================================================================
  // STRING LIST OPERATIONS
  // ============================================================================

  /// Save string list
  Future<bool> setStringList(String key, List<String> value) async {
    try {
      final prefs = await _getPrefs();
      final result = await prefs.setStringList(key, value);
      debugPrint(
        '✅ LocalStorage: Set string list - $key (${value.length} items)',
      );
      return result;
    } catch (e) {
      debugPrint('❌ LocalStorage setStringList error for $key: $e');
      return false;
    }
  }

  /// Get string list
  Future<List<String>> getStringList(
    String key, {
    List<String>? defaultValue,
  }) async {
    try {
      final prefs = await _getPrefs();
      return prefs.getStringList(key) ?? defaultValue ?? [];
    } catch (e) {
      debugPrint('❌ LocalStorage getStringList error for $key: $e');
      return defaultValue ?? [];
    }
  }

  // ============================================================================
  // JSON OPERATIONS
  // ============================================================================

  /// Save object as JSON
  Future<bool> setObject(String key, Map<String, dynamic> value) async {
    try {
      final jsonString = jsonEncode(value);
      return await setString(key, jsonString);
    } catch (e) {
      debugPrint('❌ LocalStorage setObject error for $key: $e');
      return false;
    }
  }

  /// Get object from JSON
  Future<Map<String, dynamic>?> getObject(String key) async {
    try {
      final jsonString = await getString(key);
      if (jsonString == null) return null;
      return jsonDecode(jsonString) as Map<String, dynamic>;
    } catch (e) {
      debugPrint('❌ LocalStorage getObject error for $key: $e');
      return null;
    }
  }

  /// Save list of objects as JSON
  Future<bool> setObjectList(
    String key,
    List<Map<String, dynamic>> value,
  ) async {
    try {
      final jsonString = jsonEncode(value);
      return await setString(key, jsonString);
    } catch (e) {
      debugPrint('❌ LocalStorage setObjectList error for $key: $e');
      return false;
    }
  }

  /// Get list of objects from JSON
  Future<List<Map<String, dynamic>>> getObjectList(String key) async {
    try {
      final jsonString = await getString(key);
      if (jsonString == null) return [];
      final decoded = jsonDecode(jsonString);
      if (decoded is List) {
        return decoded.cast<Map<String, dynamic>>();
      }
      return [];
    } catch (e) {
      debugPrint('❌ LocalStorage getObjectList error for $key: $e');
      return [];
    }
  }

  // ============================================================================
  // GENERAL OPERATIONS
  // ============================================================================

  /// Check if key exists
  Future<bool> containsKey(String key) async {
    try {
      final prefs = await _getPrefs();
      return prefs.containsKey(key);
    } catch (e) {
      debugPrint('❌ LocalStorage containsKey error for $key: $e');
      return false;
    }
  }

  /// Remove value by key
  Future<bool> remove(String key) async {
    try {
      final prefs = await _getPrefs();
      final result = await prefs.remove(key);
      debugPrint('✅ LocalStorage: Removed - $key');
      return result;
    } catch (e) {
      debugPrint('❌ LocalStorage remove error for $key: $e');
      return false;
    }
  }

  /// Clear all data
  Future<bool> clear() async {
    try {
      final prefs = await _getPrefs();
      final result = await prefs.clear();
      debugPrint('✅ LocalStorage: All data cleared');
      return result;
    } catch (e) {
      debugPrint('❌ LocalStorage clear error: $e');
      return false;
    }
  }

  /// Get all keys
  Future<Set<String>> getKeys() async {
    try {
      final prefs = await _getPrefs();
      return prefs.getKeys();
    } catch (e) {
      debugPrint('❌ LocalStorage getKeys error: $e');
      return {};
    }
  }

  /// Reload preferences
  Future<void> reload() async {
    try {
      final prefs = await _getPrefs();
      await prefs.reload();
      debugPrint('✅ LocalStorage: Reloaded');
    } catch (e) {
      debugPrint('❌ LocalStorage reload error: $e');
    }
  }

  // ============================================================================
  // APP-SPECIFIC OPERATIONS
  // ============================================================================

  /// Save theme mode
  Future<bool> setThemeMode(String mode) async {
    return await setString(keyThemeMode, mode);
  }

  /// Get theme mode
  Future<String> getThemeMode({String defaultMode = 'system'}) async {
    return await getString(keyThemeMode, defaultValue: defaultMode) ??
        defaultMode;
  }

  /// Save language
  Future<bool> setLanguage(String language) async {
    return await setString(keyLanguage, language);
  }

  /// Get language
  Future<String?> getLanguage() async {
    return await getString(keyLanguage);
  }

  /// Set first launch flag
  Future<bool> setIsFirstLaunch(bool value) async {
    return await setBool(keyIsFirstLaunch, value);
  }

  /// Check if first launch
  Future<bool> isFirstLaunch() async {
    return await getBool(keyIsFirstLaunch, defaultValue: true);
  }

  /// Set onboarding completed
  Future<bool> setOnboardingCompleted(bool value) async {
    return await setBool(keyOnboardingCompleted, value);
  }

  /// Check if onboarding completed
  Future<bool> isOnboardingCompleted() async {
    return await getBool(keyOnboardingCompleted, defaultValue: false);
  }

  /// Set notifications enabled
  Future<bool> setNotificationsEnabled(bool value) async {
    return await setBool(keyNotificationsEnabled, value);
  }

  /// Check if notifications enabled
  Future<bool> isNotificationsEnabled() async {
    return await getBool(keyNotificationsEnabled, defaultValue: true);
  }

  /// Save last sync time
  Future<bool> setLastSyncTime(DateTime time) async {
    return await setInt(keyLastSyncTime, time.millisecondsSinceEpoch);
  }

  /// Get last sync time
  Future<DateTime?> getLastSyncTime() async {
    final timestamp = await getInt(keyLastSyncTime);
    if (timestamp == null) return null;
    return DateTime.fromMillisecondsSinceEpoch(timestamp);
  }

  /// Save user preferences
  Future<bool> setUserPreferences(Map<String, dynamic> preferences) async {
    return await setObject(keyUserPreferences, preferences);
  }

  /// Get user preferences
  Future<Map<String, dynamic>?> getUserPreferences() async {
    return await getObject(keyUserPreferences);
  }

  /// Save cached user data
  Future<bool> setCachedUser(Map<String, dynamic> user) async {
    return await setObject(keyCachedUser, user);
  }

  /// Get cached user data
  Future<Map<String, dynamic>?> getCachedUser() async {
    return await getObject(keyCachedUser);
  }

  /// Clear cached user data
  Future<bool> clearCachedUser() async {
    return await remove(keyCachedUser);
  }

  // ============================================================================
  // SEARCH HISTORY
  // ============================================================================

  /// Add to search history
  Future<bool> addSearchHistory(String query, {int maxItems = 10}) async {
    try {
      final history = await getSearchHistory();

      // Remove if already exists
      history.remove(query);

      // Add to beginning
      history.insert(0, query);

      // Limit size
      if (history.length > maxItems) {
        history.removeRange(maxItems, history.length);
      }

      return await setStringList(keySearchHistory, history);
    } catch (e) {
      debugPrint('❌ LocalStorage addSearchHistory error: $e');
      return false;
    }
  }

  /// Get search history
  Future<List<String>> getSearchHistory() async {
    return await getStringList(keySearchHistory);
  }

  /// Clear search history
  Future<bool> clearSearchHistory() async {
    return await remove(keySearchHistory);
  }

  /// Remove from search history
  Future<bool> removeFromSearchHistory(String query) async {
    try {
      final history = await getSearchHistory();
      history.remove(query);
      return await setStringList(keySearchHistory, history);
    } catch (e) {
      debugPrint('❌ LocalStorage removeFromSearchHistory error: $e');
      return false;
    }
  }

  // ============================================================================
  // FAVORITES
  // ============================================================================

  /// Add to favorites
  Future<bool> addFavorite(String id) async {
    try {
      final favorites = await getFavorites();
      if (!favorites.contains(id)) {
        favorites.add(id);
        return await setStringList(keyFavorites, favorites);
      }
      return true;
    } catch (e) {
      debugPrint('❌ LocalStorage addFavorite error: $e');
      return false;
    }
  }

  /// Remove from favorites
  Future<bool> removeFavorite(String id) async {
    try {
      final favorites = await getFavorites();
      favorites.remove(id);
      return await setStringList(keyFavorites, favorites);
    } catch (e) {
      debugPrint('❌ LocalStorage removeFavorite error: $e');
      return false;
    }
  }

  /// Get favorites
  Future<List<String>> getFavorites() async {
    return await getStringList(keyFavorites);
  }

  /// Check if favorite
  Future<bool> isFavorite(String id) async {
    final favorites = await getFavorites();
    return favorites.contains(id);
  }

  /// Clear favorites
  Future<bool> clearFavorites() async {
    return await remove(keyFavorites);
  }

  // ============================================================================
  // APP VERSION
  // ============================================================================

  /// Save app version
  Future<bool> setAppVersion(String version) async {
    return await setString(keyAppVersion, version);
  }

  /// Get app version
  Future<String?> getAppVersion() async {
    return await getString(keyAppVersion);
  }

  /// Save build number
  Future<bool> setBuildNumber(int buildNumber) async {
    return await setInt(keyBuildNumber, buildNumber);
  }

  /// Get build number
  Future<int?> getBuildNumber() async {
    return await getInt(keyBuildNumber);
  }

  // ============================================================================
  // UTILITY METHODS
  // ============================================================================

  /// Get storage statistics
  Future<Map<String, dynamic>> getStorageStats() async {
    try {
      final keys = await getKeys();
      return {
        'total_keys': keys.length,
        'all_keys': keys.toList(),
        'is_first_launch': await isFirstLaunch(),
        'onboarding_completed': await isOnboardingCompleted(),
        'has_cached_user': await containsKey(keyCachedUser),
        'theme_mode': await getThemeMode(),
        'notifications_enabled': await isNotificationsEnabled(),
      };
    } catch (e) {
      debugPrint('❌ LocalStorage getStorageStats error: $e');
      return {};
    }
  }

  /// Export all data
  Future<Map<String, dynamic>> exportData() async {
    try {
      final prefs = await _getPrefs();
      final keys = prefs.getKeys();
      final data = <String, dynamic>{};

      for (final key in keys) {
        final value = prefs.get(key);
        data[key] = value;
      }

      debugPrint('✅ LocalStorage: Exported ${data.length} items');
      return data;
    } catch (e) {
      debugPrint('❌ LocalStorage exportData error: $e');
      return {};
    }
  }

  /// Import data
  Future<bool> importData(Map<String, dynamic> data) async {
    try {
      for (final entry in data.entries) {
        final key = entry.key;
        final value = entry.value;

        if (value is String) {
          await setString(key, value);
        } else if (value is int) {
          await setInt(key, value);
        } else if (value is double) {
          await setDouble(key, value);
        } else if (value is bool) {
          await setBool(key, value);
        } else if (value is List<String>) {
          await setStringList(key, value);
        }
      }

      debugPrint('✅ LocalStorage: Imported ${data.length} items');
      return true;
    } catch (e) {
      debugPrint('❌ LocalStorage importData error: $e');
      return false;
    }
  }
}
