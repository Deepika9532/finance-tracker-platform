import 'dart:async';
import 'dart:convert';
import 'dart:io';

import 'package:flutter/foundation.dart';
import 'package:path_provider/path_provider.dart';
import 'package:shared_preferences/shared_preferences.dart';

/// Cache manager for handling app cache with expiration
class CacheManager {

  // Singleton pattern
  factory CacheManager() {
    _instance ??= CacheManager._internal();
    return _instance!;
  }

  CacheManager._internal();
  static CacheManager? _instance;
  SharedPreferences? _prefs;

  // Cache key prefixes
  static const String _cachePrefix = 'cache_';
  static const String _expiryPrefix = 'expiry_';
  static const String _timestampPrefix = 'timestamp_';

  // Cache configuration
  static const Duration defaultCacheDuration = Duration(hours: 24);
  static const int maxCacheSize = 50 * 1024 * 1024; // 50MB
  static const int maxCacheEntries = 1000;

  /// Initialize cache manager
  Future<void> init() async {
    try {
      _prefs = await SharedPreferences.getInstance();
      debugPrint('✅ CacheManager: Initialized');

      // Clean expired cache on init
      await cleanExpiredCache();
    } catch (e) {
      debugPrint('❌ CacheManager init error: $e');
    }
  }

  /// Get SharedPreferences instance
  Future<SharedPreferences> _getPrefs() async {
    if (_prefs == null) {
      await init();
    }
    return _prefs!;
  }

  // ============================================================================
  // BASIC CACHE OPERATIONS
  // ============================================================================

  /// Save data to cache with expiration
  Future<bool> set({
    required String key,
    required dynamic value,
    Duration? duration,
  }) async {
    try {
      final prefs = await _getPrefs();
      final cacheKey = '$_cachePrefix$key';
      final expiryKey = '$_expiryPrefix$key';
      final timestampKey = '$_timestampPrefix$key';

      // Convert value to string
      final valueString = _serializeValue(value);

      // Save value
      await prefs.setString(cacheKey, valueString);

      // Save timestamp
      await prefs.setInt(timestampKey, DateTime.now().millisecondsSinceEpoch);

      // Save expiry if duration provided
      if (duration != null) {
        final expiryTime = DateTime.now().add(duration).millisecondsSinceEpoch;
        await prefs.setInt(expiryKey, expiryTime);
      }

      debugPrint(
        '✅ CacheManager: Cached - $key (expires in ${duration?.inMinutes ?? "never"} min)',
      );
      return true;
    } catch (e) {
      debugPrint('❌ CacheManager set error for $key: $e');
      return false;
    }
  }

  /// Get data from cache
  Future<T?> get<T>(String key) async {
    try {
      final prefs = await _getPrefs();
      final cacheKey = '$_cachePrefix$key';
      final expiryKey = '$_expiryPrefix$key';

      // Check if key exists
      if (!prefs.containsKey(cacheKey)) {
        return null;
      }

      // Check if expired
      if (await _isExpired(key)) {
        await remove(key);
        debugPrint('⚠️ CacheManager: Cache expired - $key');
        return null;
      }

      // Get and deserialize value
      final valueString = prefs.getString(cacheKey);
      if (valueString == null) return null;

      return _deserializeValue<T>(valueString);
    } catch (e) {
      debugPrint('❌ CacheManager get error for $key: $e');
      return null;
    }
  }

  /// Remove cache entry
  Future<bool> remove(String key) async {
    try {
      final prefs = await _getPrefs();
      final cacheKey = '$_cachePrefix$key';
      final expiryKey = '$_expiryPrefix$key';
      final timestampKey = '$_timestampPrefix$key';

      await prefs.remove(cacheKey);
      await prefs.remove(expiryKey);
      await prefs.remove(timestampKey);

      debugPrint('✅ CacheManager: Removed - $key');
      return true;
    } catch (e) {
      debugPrint('❌ CacheManager remove error for $key: $e');
      return false;
    }
  }

  /// Check if cache exists and is valid
  Future<bool> has(String key) async {
    try {
      final prefs = await _getPrefs();
      final cacheKey = '$_cachePrefix$key';

      if (!prefs.containsKey(cacheKey)) {
        return false;
      }

      return !(await _isExpired(key));
    } catch (e) {
      debugPrint('❌ CacheManager has error for $key: $e');
      return false;
    }
  }

  /// Check if cache is expired
  Future<bool> _isExpired(String key) async {
    try {
      final prefs = await _getPrefs();
      final expiryKey = '$_expiryPrefix$key';

      if (!prefs.containsKey(expiryKey)) {
        return false; // No expiry means never expires
      }

      final expiryTime = prefs.getInt(expiryKey);
      if (expiryTime == null) return false;

      return DateTime.now().millisecondsSinceEpoch > expiryTime;
    } catch (e) {
      debugPrint('❌ CacheManager _isExpired error for $key: $e');
      return false;
    }
  }

  // ============================================================================
  // CACHE WITH FALLBACK
  // ============================================================================

  /// Get cache or fetch from source
  Future<T?> getOrFetch<T>({
    required String key,
    required Future<T> Function() fetcher,
    Duration? duration,
  }) async {
    try {
      // Try to get from cache first
      final cachedValue = await get<T>(key);
      if (cachedValue != null) {
        debugPrint('✅ CacheManager: Cache hit - $key');
        return cachedValue;
      }

      // Fetch from source
      debugPrint('⚠️ CacheManager: Cache miss - $key, fetching...');
      final fetchedValue = await fetcher();

      // Save to cache
      await set(key: key, value: fetchedValue, duration: duration);

      return fetchedValue;
    } catch (e) {
      debugPrint('❌ CacheManager getOrFetch error for $key: $e');
      return null;
    }
  }

  // ============================================================================
  // BULK OPERATIONS
  // ============================================================================

  /// Get all cache keys
  Future<List<String>> getAllKeys() async {
    try {
      final prefs = await _getPrefs();
      final allKeys = prefs.getKeys();

      return allKeys
          .where((key) => key.startsWith(_cachePrefix))
          .map((key) => key.replaceFirst(_cachePrefix, ''))
          .toList();
    } catch (e) {
      debugPrint('❌ CacheManager getAllKeys error: $e');
      return [];
    }
  }

  /// Clear all cache
  Future<bool> clearAll() async {
    try {
      final prefs = await _getPrefs();
      final allKeys = prefs.getKeys();

      for (final key in allKeys) {
        if (key.startsWith(_cachePrefix) ||
            key.startsWith(_expiryPrefix) ||
            key.startsWith(_timestampPrefix)) {
          await prefs.remove(key);
        }
      }

      debugPrint('✅ CacheManager: All cache cleared');
      return true;
    } catch (e) {
      debugPrint('❌ CacheManager clearAll error: $e');
      return false;
    }
  }

  /// Clean expired cache entries
  Future<int> cleanExpiredCache() async {
    try {
      final keys = await getAllKeys();
      int cleanedCount = 0;

      for (final key in keys) {
        if (await _isExpired(key)) {
          await remove(key);
          cleanedCount++;
        }
      }

      if (cleanedCount > 0) {
        debugPrint('✅ CacheManager: Cleaned $cleanedCount expired entries');
      }

      return cleanedCount;
    } catch (e) {
      debugPrint('❌ CacheManager cleanExpiredCache error: $e');
      return 0;
    }
  }

  /// Remove cache entries by pattern
  Future<int> removeByPattern(String pattern) async {
    try {
      final keys = await getAllKeys();
      int removedCount = 0;

      for (final key in keys) {
        if (key.contains(pattern)) {
          await remove(key);
          removedCount++;
        }
      }

      debugPrint(
        '✅ CacheManager: Removed $removedCount entries matching "$pattern"',
      );
      return removedCount;
    } catch (e) {
      debugPrint('❌ CacheManager removeByPattern error: $e');
      return 0;
    }
  }

  // ============================================================================
  // FILE CACHE OPERATIONS
  // ============================================================================

  /// Get cache directory
  Future<Directory> getCacheDirectory() async {
    final directory = await getTemporaryDirectory();
    final cacheDir = Directory('${directory.path}/app_cache');

    if (!await cacheDir.exists()) {
      await cacheDir.create(recursive: true);
    }

    return cacheDir;
  }

  /// Save file to cache
  Future<bool> cacheFile({
    required String key,
    required List<int> bytes,
    Duration? duration,
  }) async {
    try {
      final cacheDir = await getCacheDirectory();
      final file = File('${cacheDir.path}/$key');

      await file.writeAsBytes(bytes);

      // Store metadata
      await set(
        key: 'file_meta_$key',
        value: {
          'path': file.path,
          'size': bytes.length,
          'created': DateTime.now().toIso8601String(),
        },
        duration: duration,
      );

      debugPrint('✅ CacheManager: File cached - $key (${bytes.length} bytes)');
      return true;
    } catch (e) {
      debugPrint('❌ CacheManager cacheFile error for $key: $e');
      return false;
    }
  }

  /// Get cached file
  Future<File?> getCachedFile(String key) async {
    try {
      final metadata = await get<Map<String, dynamic>>('file_meta_$key');
      if (metadata == null) return null;

      final filePath = metadata['path'] as String?;
      if (filePath == null) return null;

      final file = File(filePath);
      if (!await file.exists()) {
        await remove('file_meta_$key');
        return null;
      }

      return file;
    } catch (e) {
      debugPrint('❌ CacheManager getCachedFile error for $key: $e');
      return null;
    }
  }

  /// Delete cached file
  Future<bool> deleteCachedFile(String key) async {
    try {
      final file = await getCachedFile(key);
      if (file != null && await file.exists()) {
        await file.delete();
      }

      await remove('file_meta_$key');
      debugPrint('✅ CacheManager: File deleted - $key');
      return true;
    } catch (e) {
      debugPrint('❌ CacheManager deleteCachedFile error for $key: $e');
      return false;
    }
  }

  /// Get cache directory size
  Future<int> getCacheSize() async {
    try {
      final cacheDir = await getCacheDirectory();
      int totalSize = 0;

      if (await cacheDir.exists()) {
        final files = cacheDir.listSync(recursive: true);
        for (final file in files) {
          if (file is File) {
            totalSize += await file.length();
          }
        }
      }

      return totalSize;
    } catch (e) {
      debugPrint('❌ CacheManager getCacheSize error: $e');
      return 0;
    }
  }

  /// Clear file cache
  Future<bool> clearFileCache() async {
    try {
      final cacheDir = await getCacheDirectory();

      if (await cacheDir.exists()) {
        await cacheDir.delete(recursive: true);
        await cacheDir.create();
      }

      // Remove all file metadata
      final keys = await getAllKeys();
      for (final key in keys) {
        if (key.startsWith('file_meta_')) {
          await remove(key);
        }
      }

      debugPrint('✅ CacheManager: File cache cleared');
      return true;
    } catch (e) {
      debugPrint('❌ CacheManager clearFileCache error: $e');
      return false;
    }
  }

  // ============================================================================
  // STATISTICS & INFO
  // ============================================================================

  /// Get cache statistics
  Future<CacheStats> getStats() async {
    try {
      final keys = await getAllKeys();
      final fileSize = await getCacheSize();
      final prefs = await _getPrefs();

      int expiredCount = 0;
      int totalMemorySize = 0;

      for (final key in keys) {
        if (await _isExpired(key)) {
          expiredCount++;
        }

        final cacheKey = '$_cachePrefix$key';
        final value = prefs.getString(cacheKey);
        if (value != null) {
          totalMemorySize += value.length;
        }
      }

      return CacheStats(
        totalEntries: keys.length,
        expiredEntries: expiredCount,
        memorySize: totalMemorySize,
        fileSize: fileSize,
        totalSize: totalMemorySize + fileSize,
      );
    } catch (e) {
      debugPrint('❌ CacheManager getStats error: $e');
      return CacheStats(
        totalEntries: 0,
        expiredEntries: 0,
        memorySize: 0,
        fileSize: 0,
        totalSize: 0,
      );
    }
  }

  /// Get cache entry info
  Future<CacheEntryInfo?> getEntryInfo(String key) async {
    try {
      final prefs = await _getPrefs();
      final cacheKey = '$_cachePrefix$key';
      final expiryKey = '$_expiryPrefix$key';
      final timestampKey = '$_timestampPrefix$key';

      if (!prefs.containsKey(cacheKey)) {
        return null;
      }

      final value = prefs.getString(cacheKey);
      final timestamp = prefs.getInt(timestampKey);
      final expiry = prefs.getInt(expiryKey);

      return CacheEntryInfo(
        key: key,
        size: value?.length ?? 0,
        createdAt: timestamp != null
            ? DateTime.fromMillisecondsSinceEpoch(timestamp)
            : null,
        expiresAt:
            expiry != null ? DateTime.fromMillisecondsSinceEpoch(expiry) : null,
        isExpired: await _isExpired(key),
      );
    } catch (e) {
      debugPrint('❌ CacheManager getEntryInfo error for $key: $e');
      return null;
    }
  }

  // ============================================================================
  // SERIALIZATION
  // ============================================================================

  /// Serialize value to string
  String _serializeValue(dynamic value) {
    if (value is String) {
      return value;
    } else if (value is Map || value is List) {
      return jsonEncode(value);
    } else {
      return value.toString();
    }
  }

  /// Deserialize value from string
  T? _deserializeValue<T>(String value) {
    try {
      if (T == String) {
        return value as T;
      } else if (T == int) {
        return int.parse(value) as T;
      } else if (T == double) {
        return double.parse(value) as T;
      } else if (T == bool) {
        return (value.toLowerCase() == 'true') as T;
      } else {
        // Try to parse as JSON
        return jsonDecode(value) as T;
      }
    } catch (e) {
      debugPrint('❌ CacheManager deserialization error: $e');
      return null;
    }
  }

  // ============================================================================
  // MAINTENANCE
  // ============================================================================

  /// Schedule periodic cache cleanup
  Timer scheduleCleanup({Duration interval = const Duration(hours: 1)}) {
    return Timer.periodic(interval, (timer) async {
      await cleanExpiredCache();
    });
  }

  /// Optimize cache by removing old entries when limit exceeded
  Future<void> optimize() async {
    try {
      final stats = await getStats();

      // Check if cache size exceeds limit
      if (stats.totalSize > maxCacheSize ||
          stats.totalEntries > maxCacheEntries) {
        debugPrint('⚠️ CacheManager: Cache limit exceeded, optimizing...');

        // Remove expired entries first
        await cleanExpiredCache();

        // If still over limit, remove oldest entries
        final keys = await getAllKeys();
        final entries = <CacheEntryInfo>[];

        for (final key in keys) {
          final info = await getEntryInfo(key);
          if (info != null) {
            entries.add(info);
          }
        }

        // Sort by creation date
        entries.sort((a, b) {
          if (a.createdAt == null || b.createdAt == null) return 0;
          return a.createdAt!.compareTo(b.createdAt!);
        });

        // Remove oldest entries until under limit
        int removed = 0;
        for (final entry in entries) {
          if (stats.totalSize - removed * 1024 < maxCacheSize * 0.8) {
            break;
          }
          await remove(entry.key);
          removed++;
        }

        debugPrint('✅ CacheManager: Optimized, removed $removed entries');
      }
    } catch (e) {
      debugPrint('❌ CacheManager optimize error: $e');
    }
  }
}

/// Cache statistics model
class CacheStats {

  CacheStats({
    required this.totalEntries,
    required this.expiredEntries,
    required this.memorySize,
    required this.fileSize,
    required this.totalSize,
  });
  final int totalEntries;
  final int expiredEntries;
  final int memorySize;
  final int fileSize;
  final int totalSize;

  String get memorySizeFormatted => _formatBytes(memorySize);
  String get fileSizeFormatted => _formatBytes(fileSize);
  String get totalSizeFormatted => _formatBytes(totalSize);

  String _formatBytes(int bytes) {
    if (bytes < 1024) return '$bytes B';
    if (bytes < 1024 * 1024) return '${(bytes / 1024).toStringAsFixed(2)} KB';
    if (bytes < 1024 * 1024 * 1024) {
      return '${(bytes / (1024 * 1024)).toStringAsFixed(2)} MB';
    }
    return '${(bytes / (1024 * 1024 * 1024)).toStringAsFixed(2)} GB';
  }

  @override
  String toString() {
    return 'CacheStats(entries: $totalEntries, expired: $expiredEntries, '
        'memory: $memorySizeFormatted, files: $fileSizeFormatted, '
        'total: $totalSizeFormatted)';
  }
}

/// Cache entry information model
class CacheEntryInfo {

  CacheEntryInfo({
    required this.key,
    required this.size,
    this.createdAt,
    this.expiresAt,
    required this.isExpired,
  });
  final String key;
  final int size;
  final DateTime? createdAt;
  final DateTime? expiresAt;
  final bool isExpired;

  String get sizeFormatted {
    if (size < 1024) return '$size B';
    if (size < 1024 * 1024) return '${(size / 1024).toStringAsFixed(2)} KB';
    return '${(size / (1024 * 1024)).toStringAsFixed(2)} MB';
  }

  Duration? get timeUntilExpiry {
    if (expiresAt == null) return null;
    return expiresAt!.difference(DateTime.now());
  }

  @override
  String toString() {
    return 'CacheEntryInfo(key: $key, size: $sizeFormatted, '
        'created: $createdAt, expires: $expiresAt, expired: $isExpired)';
  }
}
