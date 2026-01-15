import 'dart:async';
import 'dart:convert';
import 'dart:io';
import 'package:flutter/foundation.dart';
import 'package:sqflite/sqflite.dart';
import 'package:path/path.dart';
import 'package:http/http.dart' as http;
import 'package:shared_preferences/shared_preferences.dart';
// Define our own sync models since they're not in the domain layer
import 'package:finance_tracker_mobile/core/error/failures.dart';
import 'package:finance_tracker_mobile/services/auth_service.dart';
import 'package:finance_tracker_mobile/services/connectivity_service.dart';
import 'package:finance_tracker_mobile/services/notification_service.dart';

class SyncService {
  factory SyncService() => _instance;

  SyncService._create();
  static final SyncService _instance = SyncService._create();

  late Database _database;
  bool _isInitialized = false;
  bool _isSyncing = false;
  bool _autoSyncEnabled = true;
  Duration _syncInterval = const Duration(minutes: 5);
  Timer? _syncTimer;
  final StreamController<SyncStatus> _statusController =
      StreamController<SyncStatus>.broadcast();
  final StreamController<SyncProgress> _progressController =
      StreamController<SyncProgress>.broadcast();
  final List<SyncConflict> _conflicts = [];

  static const String _syncSettingsKey = 'sync_settings';
  static const String _lastSyncKey = 'last_sync';
  static const Duration _retryDelay = Duration(seconds: 30);
  static const int _maxRetries = 3;

  final Map<SyncDataType, String> _endpoints = {
    SyncDataType.transactions: '/sync/transactions',
    SyncDataType.categories: '/sync/categories',
    SyncDataType.budgets: '/sync/budgets',
    SyncDataType.accounts: '/sync/accounts',
    SyncDataType.profile: '/sync/profile',
  };

  Future<void> initialize() async {
    if (_isInitialized) return;

    try {
      // Initialize database
      final databasesPath = await getDatabasesPath();
      final path = join(databasesPath, 'sync.db');

      _database = await openDatabase(
        path,
        version: 1,
        onCreate: _createDatabase,
      );

      // Load sync settings
      await _loadSyncSettings();

      // Start sync timer if auto-sync is enabled
      if (_autoSyncEnabled) {
        _startSyncTimer();
      }

      _isInitialized = true;
      debugPrint('Sync service initialized');
    } catch (e) {
      debugPrint('Failed to initialize sync service: $e');
    }
  }

  // Public API
  Future<void> syncNow({
    bool force = false,
    List<SyncDataType>? dataTypes,
  }) async {
    if (_isSyncing && !force) {
      debugPrint('Sync already in progress');
      return;
    }

    final connectivityService = ConnectivityService();
    final hasConnection = await connectivityService.isConnected();

    if (!hasConnection) {
      _statusController.add(SyncStatus.noConnection);
      throw SyncException('No internet connection', SyncErrorType.noConnection);
    }

    final authService = AuthService();
    if (!authService.isAuthenticated) {
      _statusController.add(SyncStatus.unauthorized);
      throw SyncException('Not authenticated', SyncErrorType.unauthorized);
    }

    _isSyncing = true;
    _statusController.add(SyncStatus.syncing);

    try {
      final types = dataTypes ?? SyncDataType.values;
      var totalItems = 0;
      var completedItems = 0;

      // Calculate total items
      for (final type in types) {
        final pendingCount = await _getPendingCount(type);
        totalItems += pendingCount;
      }

      // Sync each data type
      for (final type in types) {
        await _syncDataType(
          type,
          onProgress: (progress) {
            // Don't increment completedItems since SyncProgress doesn't have a processed property
            _progressController.add(
              SyncProgress(
                completed: completedItems,
                total: totalItems,
                dataType: type,
              ),
            );
          },
        );
      }

      // Update last sync time
      await _updateLastSync();

      _statusController.add(SyncStatus.completed);

      // Show notification
      final notificationService = NotificationService();
      await notificationService.showNotification(
        title: 'Sync Complete',
        body: 'Your data has been synchronized',
        type: NotificationType.info,
      );

      debugPrint('Sync completed successfully');
    } catch (e) {
      _statusController.add(SyncStatus.failed);
      debugPrint('Sync failed: $e');
      throw SyncException(
        'Sync failed: ${e.toString()}',
        SyncErrorType.syncFailed,
      );
    } finally {
      _isSyncing = false;
    }
  }

  Future<void> syncInBackground() async {
    try {
      await syncNow();
    } catch (e) {
      debugPrint('Background sync failed: $e');
    }
  }

  Future<void> enableAutoSync(bool enabled) async {
    _autoSyncEnabled = enabled;
    await _saveSyncSettings();

    if (enabled) {
      _startSyncTimer();
    } else {
      _stopSyncTimer();
    }
  }

  Future<void> setSyncInterval(Duration interval) async {
    _syncInterval = interval;
    await _saveSyncSettings();

    if (_autoSyncEnabled) {
      _stopSyncTimer();
      _startSyncTimer();
    }
  }

  Future<void> addToSyncQueue({
    required SyncDataType type,
    required Map<String, dynamic> data,
    required SyncOperation operation,
    String? localId,
  }) async {
    final syncItem = SyncQueueItem(
      id: localId ?? DateTime.now().millisecondsSinceEpoch.toString(),
      dataType: type,
      operation: operation,
      data: data,
      createdAt: DateTime.now(),
      retryCount: 0,
      status: SyncItemStatus.pending,
    );

    await _insertSyncItem(syncItem);
  }

  Future<List<SyncConflict>> getConflicts() async {
    return _conflicts;
  }

  Future<void> resolveConflict(
    SyncConflict conflict,
    ConflictResolution resolution,
  ) async {
    switch (resolution) {
      case ConflictResolution.useLocal:
        await _syncDataType(conflict.dataType, force: true);
        break;
      case ConflictResolution.useRemote:
        await _updateLocalData(conflict.dataType, conflict.remoteData);
        break;
      case ConflictResolution.merge:
        await _mergeData(conflict);
        break;
      case ConflictResolution.keepBoth:
        await _keepBothVersions(conflict);
        break;
    }

    _conflicts.remove(conflict);
  }

  Future<void> clearSyncQueue() async {
    await _database.delete('sync_queue');
  }

  Future<void> retryFailedItems() async {
    final failedItems = await _getFailedItems();

    for (final item in failedItems) {
      if (item.retryCount < _maxRetries) {
        await _retrySyncItem(item);
      }
    }
  }

  Future<SyncStats> getSyncStats() async {
    final pending = await _getPendingCount();
    final failed = await _getFailedCount();
    final synced = await _getSyncedCount();
    final lastSync = await _getLastSyncTime();

    return SyncStats(
      pending: pending,
      failed: failed,
      synced: synced,
      lastSync: lastSync,
    );
  }

  Stream<SyncStatus> get onStatusChanged => _statusController.stream;
  Stream<SyncProgress> get onProgress => _progressController.stream;

  bool get isSyncing => _isSyncing;
  bool get autoSyncEnabled => _autoSyncEnabled;

  Future<void> clearLocalData() async {
    try {
      await _database.delete('sync_queue');
      await _database.delete('sync_history');

      final prefs = await SharedPreferences.getInstance();
      await prefs.remove(_lastSyncKey);

      debugPrint('Local sync data cleared');
    } catch (e) {
      debugPrint('Failed to clear local data: $e');
    }
  }

  // Private methods
  Future<void> _createDatabase(Database db, int version) async {
    // Sync queue table
    await db.execute('''
      CREATE TABLE sync_queue (
        id TEXT PRIMARY KEY,
        data_type TEXT NOT NULL,
        operation TEXT NOT NULL,
        data TEXT NOT NULL,
        created_at INTEGER NOT NULL,
        retry_count INTEGER DEFAULT 0,
        status TEXT DEFAULT 'pending',
        error_message TEXT
      )
    ''');

    // Sync history table
    await db.execute('''
      CREATE TABLE sync_history (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        data_type TEXT NOT NULL,
        operation TEXT NOT NULL,
        item_id TEXT NOT NULL,
        synced_at INTEGER NOT NULL,
        success BOOLEAN DEFAULT 1
      )
    ''');

    // Conflicts table
    await db.execute('''
      CREATE TABLE sync_conflicts (
        id TEXT PRIMARY KEY,
        data_type TEXT NOT NULL,
        local_data TEXT NOT NULL,
        remote_data TEXT NOT NULL,
        detected_at INTEGER NOT NULL
      )
    ''');
  }

  Future<void> _syncDataType(
    SyncDataType type, {
    bool force = false,
    Function(SyncProgress)? onProgress,
  }) async {
    final pendingItems = await _getPendingItems(type);

    if (pendingItems.isEmpty && !force) {
      return;
    }

    final endpoint = _endpoints[type];
    if (endpoint == null) {
      throw SyncException(
        'No endpoint for $type',
        SyncErrorType.invalidEndpoint,
      );
    }

    final authService = AuthService();
    final headers = authService.getAuthHeaders();

    for (final item in pendingItems) {
      try {
        final response = await _sendSyncRequest(
          endpoint: endpoint,
          headers: headers,
          data: item.data,
          operation: item.operation,
        );

        if (response.statusCode >= 200 && response.statusCode < 300) {
          await _markItemAsSynced(item.id);

          // Record in history
          await _recordSyncHistory(
            type: type,
            operation: item.operation,
            itemId: item.id,
            success: true,
          );
        } else {
          await _markItemAsFailed(item.id, 'HTTP ${response.statusCode}');
        }
      } catch (e) {
        await _markItemAsFailed(item.id, e.toString());
      }

      onProgress?.call(
        SyncProgress(
          completed: pendingItems.indexOf(item) + 1,
          total: pendingItems.length,
          dataType: type,
        ),
      );
    }
  }

  Future<http.Response> _sendSyncRequest({
    required String endpoint,
    required Map<String, String> headers,
    required Map<String, dynamic> data,
    required SyncOperation operation,
  }) async {
    final url = 'https://api.example.com$endpoint';

    switch (operation) {
      case SyncOperation.create:
        return await http.post(
          Uri.parse(url),
          headers: headers,
          body: jsonEncode(data),
        );
      case SyncOperation.update:
        return await http.put(
          Uri.parse(url),
          headers: headers,
          body: jsonEncode(data),
        );
      case SyncOperation.delete:
        return await http.delete(
          Uri.parse('$url/${data['id']}'),
          headers: headers,
        );
    }
  }

  Future<void> _insertSyncItem(SyncQueueItem item) async {
    await _database.insert(
      'sync_queue',
      item.toJson(),
      conflictAlgorithm: ConflictAlgorithm.replace,
    );
  }

  Future<List<SyncQueueItem>> _getPendingItems([SyncDataType? type]) async {
    var where = 'status = ?';
    final whereArgs = ['pending'];

    if (type != null) {
      where += ' AND data_type = ?';
      whereArgs.add(type.toString());
    }

    final results = await _database.query(
      'sync_queue',
      where: where,
      whereArgs: whereArgs,
      orderBy: 'created_at ASC',
    );

    return results.map((json) => SyncQueueItem.fromJson(json)).toList();
  }

  Future<int> _getPendingCount([SyncDataType? type]) async {
    var where = 'status = ?';
    final whereArgs = ['pending'];

    if (type != null) {
      where += ' AND data_type = ?';
      whereArgs.add(type.toString());
    }

    final result = await _database.rawQuery(
      'SELECT COUNT(*) as count FROM sync_queue WHERE $where',
      whereArgs,
    );

    return Sqflite.firstIntValue(result) ?? 0;
  }

  Future<void> _markItemAsSynced(String id) async {
    await _database.update(
      'sync_queue',
      {'status': 'synced'},
      where: 'id = ?',
      whereArgs: [id],
    );
  }

  Future<void> _markItemAsFailed(String id, String error) async {
    await _database.update(
      'sync_queue',
      {'status': 'failed', 'error_message': error},
      where: 'id = ?',
      whereArgs: [id],
    );
  }

  Future<void> _recordSyncHistory({
    required SyncDataType type,
    required SyncOperation operation,
    required String itemId,
    required bool success,
  }) async {
    await _database.insert('sync_history', {
      'data_type': type.toString(),
      'operation': operation.toString(),
      'item_id': itemId,
      'synced_at': DateTime.now().millisecondsSinceEpoch,
      'success': success ? 1 : 0,
    });
  }

  Future<void> _loadSyncSettings() async {
    final prefs = await SharedPreferences.getInstance();
    final settingsJson = prefs.getString(_syncSettingsKey);

    if (settingsJson != null) {
      final settings = jsonDecode(settingsJson);
      _autoSyncEnabled = settings['autoSyncEnabled'] ?? true;
      _syncInterval = Duration(minutes: settings['syncInterval'] ?? 5);
    } else {
      _autoSyncEnabled = true;
      _syncInterval = const Duration(minutes: 5);
    }
  }

  Future<void> _saveSyncSettings() async {
    final prefs = await SharedPreferences.getInstance();
    final settings = {
      'autoSyncEnabled': _autoSyncEnabled,
      'syncInterval': _syncInterval.inMinutes,
    };
    await prefs.setString(_syncSettingsKey, jsonEncode(settings));
  }

  Future<void> _updateLastSync() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString(_lastSyncKey, DateTime.now().toIso8601String());
  }

  Future<DateTime?> _getLastSyncTime() async {
    final prefs = await SharedPreferences.getInstance();
    final lastSync = prefs.getString(_lastSyncKey);

    if (lastSync != null) {
      return DateTime.parse(lastSync);
    }

    return null;
  }

  void _startSyncTimer() {
    _stopSyncTimer();
    _syncTimer = Timer.periodic(_syncInterval, (_) async {
      await syncInBackground();
    });
  }

  void _stopSyncTimer() {
    _syncTimer?.cancel();
    _syncTimer = null;
  }

  Future<List<SyncQueueItem>> _getFailedItems() async {
    final results = await _database.query(
      'sync_queue',
      where: 'status = ? AND retry_count < ?',
      whereArgs: ['failed', _maxRetries],
    );

    return results.map((json) => SyncQueueItem.fromJson(json)).toList();
  }

  Future<int> _getFailedCount() async {
    final result = await _database.rawQuery(
      'SELECT COUNT(*) as count FROM sync_queue WHERE status = ?',
      ['failed'],
    );

    return Sqflite.firstIntValue(result) ?? 0;
  }

  Future<int> _getSyncedCount() async {
    final result = await _database.rawQuery(
      'SELECT COUNT(*) as count FROM sync_queue WHERE status = ?',
      ['synced'],
    );

    return Sqflite.firstIntValue(result) ?? 0;
  }

  Future<void> _retrySyncItem(SyncQueueItem item) async {
    await _database.update(
      'sync_queue',
      {'status': 'pending', 'retry_count': item.retryCount + 1},
      where: 'id = ?',
      whereArgs: [item.id],
    );
  }

  Future<void> _updateLocalData(
    SyncDataType type,
    Map<String, dynamic> data,
  ) async {
    // Implementation depends on your data model
    // This would update the local database with remote data
  }

  Future<void> _mergeData(SyncConflict conflict) async {
    // Merge local and remote data
    final mergedData = {...conflict.localData, ...conflict.remoteData};
    await _updateLocalData(conflict.dataType, mergedData);
  }

  Future<void> _keepBothVersions(SyncConflict conflict) async {
    // Create new item with merged ID
    final newData = {
      ...conflict.remoteData,
      'id': '${conflict.remoteData['id']}_merged',
      'merged_from': [conflict.localData['id'], conflict.remoteData['id']],
    };

    await _updateLocalData(conflict.dataType, newData);
  }

  // Cleanup
  Future<void> dispose() async {
    _stopSyncTimer();
    await _statusController.close();
    await _progressController.close();
    await _database.close();
  }
}

// Models
enum SyncDataType { transactions, categories, budgets, accounts, profile }

enum SyncOperation { create, update, delete }

enum SyncStatus { idle, syncing, completed, failed, noConnection, unauthorized }

enum ConflictResolution { useLocal, useRemote, merge, keepBoth }

class SyncQueueItem {
  SyncQueueItem({
    required this.id,
    required this.dataType,
    required this.operation,
    required this.data,
    required this.createdAt,
    this.retryCount = 0,
    this.status = SyncItemStatus.pending,
    this.errorMessage,
  });

  factory SyncQueueItem.fromJson(Map<String, dynamic> json) {
    return SyncQueueItem(
      id: json['id'],
      dataType: SyncDataType.values.firstWhere(
        (e) => e.toString() == json['data_type'],
      ),
      operation: SyncOperation.values.firstWhere(
        (e) => e.toString() == json['operation'],
      ),
      data: jsonDecode(json['data']),
      createdAt: DateTime.fromMillisecondsSinceEpoch(json['created_at']),
      retryCount: json['retry_count'],
      status: SyncItemStatus.values.firstWhere(
        (e) => e.toString() == json['status'],
      ),
      errorMessage: json['error_message'],
    );
  }
  final String id;
  final SyncDataType dataType;
  final SyncOperation operation;
  final Map<String, dynamic> data;
  final DateTime createdAt;
  final int retryCount;
  final SyncItemStatus status;
  final String? errorMessage;

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'data_type': dataType.toString(),
      'operation': operation.toString(),
      'data': jsonEncode(data),
      'created_at': createdAt.millisecondsSinceEpoch,
      'retry_count': retryCount,
      'status': status.toString(),
      'error_message': errorMessage,
    };
  }
}

enum SyncItemStatus { pending, syncing, synced, failed }

class SyncProgress {
  SyncProgress({
    required this.completed,
    required this.total,
    required this.dataType,
  });
  final int completed;
  final int total;
  final SyncDataType dataType;

  double get percentage => total > 0 ? completed / total : 0;
}

class SyncConflict {
  SyncConflict({
    required this.id,
    required this.dataType,
    required this.localData,
    required this.remoteData,
    required this.detectedAt,
  });
  final String id;
  final SyncDataType dataType;
  final Map<String, dynamic> localData;
  final Map<String, dynamic> remoteData;
  final DateTime detectedAt;
}

class SyncStats {
  SyncStats({
    required this.pending,
    required this.failed,
    required this.synced,
    required this.lastSync,
  });
  final int pending;
  final int failed;
  final int synced;
  final DateTime? lastSync;
}

class SyncException implements Exception {
  SyncException(this.message, this.errorType);
  final String message;
  final SyncErrorType errorType;

  @override
  String toString() => 'SyncException: $message ($errorType)';
}

enum SyncErrorType {
  noConnection,
  unauthorized,
  syncFailed,
  invalidEndpoint,
  conflict,
}
