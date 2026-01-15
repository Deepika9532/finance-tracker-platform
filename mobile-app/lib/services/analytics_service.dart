import 'dart:async';
import 'dart:convert';
import 'package:flutter/foundation.dart';
import 'package:firebase_analytics/firebase_analytics.dart';
import 'package:amplitude_flutter/amplitude.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:finance_tracker_mobile/services/connectivity_service.dart';

// Remove unused import
// import 'package:http/http.dart' as http;

class AnalyticsService {
  factory AnalyticsService() => _instance;
  AnalyticsService._internal();
  static final AnalyticsService _instance = AnalyticsService._internal();

  late FirebaseAnalytics _firebaseAnalytics;
  late Amplitude _amplitude;
  bool _isInitialized = false;
  bool _isEnabled = true;
  final List<AnalyticsEvent> _eventQueue = [];
  Timer? _flushTimer;
  final ConnectivityService _connectivityService = ConnectivityService();

  static const String _analyticsEnabledKey = 'analytics_enabled';
  static const String _userIdKey = 'analytics_user_id';
  static const String _eventQueueKey = 'analytics_event_queue';
  static const Duration _flushInterval = Duration(seconds: 30);
  static const int _maxBatchSize = 20;

  Future<void> initialize() async {
    if (_isInitialized) return;

    try {
      // Initialize Firebase Analytics
      _firebaseAnalytics = FirebaseAnalytics.instance;

      // Initialize Amplitude
      _amplitude = Amplitude.getInstance();
      await _amplitude.init(_getAmplitudeApiKey());

      // Load settings
      final prefs = await SharedPreferences.getInstance();
      _isEnabled = prefs.getBool(_analyticsEnabledKey) ?? true;

      // Load queued events
      await _loadEventQueue();

      // Start flush timer
      _startFlushTimer();

      _isInitialized = true;
      debugPrint('Analytics service initialized');
    } catch (e) {
      debugPrint('Failed to initialize analytics service: $e');
    }
  }

  /// Returns the Amplitude API key from environment or default value
  String _getAmplitudeApiKey() {
    // In a real app, you would get this from environment variables
    // For now, return a placeholder that can be configured
    return const String.fromEnvironment(
      'AMPLITUDE_API_KEY',
      defaultValue: 'YOUR_AMPLITUDE_API_KEY',
    );
  }

  // Public API
  Future<void> logEvent({
    required String name,
    Map<String, dynamic>? parameters,
    EventType type = EventType.user,
  }) async {
    if (!_isEnabled || !_isInitialized) return;

    final event = AnalyticsEvent(
      name: name,
      parameters: parameters ?? {},
      type: type,
      timestamp: DateTime.now(),
    );

    // Add to queue
    _eventQueue.add(event);

    // Try to send immediately
    await _flushEvents();

    // Save queue
    await _saveEventQueue();
  }

  Future<void> logScreenView({
    required String screenName,
    String? screenClass,
    Map<String, dynamic>? parameters,
  }) async {
    await logEvent(
      name: 'screen_view',
      parameters: {
        'screen_name': screenName,
        'screen_class': screenClass ?? screenName,
        ...?parameters,
      },
      type: EventType.screen,
    );

    // Firebase specific
    if (_isInitialized) {
      await _firebaseAnalytics.logScreenView(
        screenName: screenName,
        screenClass: screenClass,
      );
    }
  }

  Future<void> logButtonTap({
    required String buttonName,
    required String screenName,
    Map<String, dynamic>? parameters,
  }) async {
    await logEvent(
      name: 'button_tap',
      parameters: {
        'button_name': buttonName,
        'screen_name': screenName,
        ...?parameters,
      },
      type: EventType.user,
    );
  }

  Future<void> logTransaction({
    required double amount,
    required String category,
    required String type, // income/expense
    bool isRecurring = false,
    String? paymentMethod,
    Map<String, dynamic>? additionalParams,
  }) async {
    await logEvent(
      name: 'transaction_completed',
      parameters: {
        'amount': amount,
        'category': category,
        'transaction_type': type,
        'is_recurring': isRecurring,
        'payment_method': paymentMethod,
        ...?additionalParams,
      },
      type: EventType.transaction,
    );
  }

  Future<void> logBudgetEvent({
    required String category,
    required double budget,
    required double spent,
    required double percentage,
    bool isExceeded = false,
  }) async {
    await logEvent(
      name: 'budget_updated',
      parameters: {
        'category': category,
        'budget_amount': budget,
        'spent_amount': spent,
        'percentage_used': percentage,
        'is_exceeded': isExceeded,
      },
      type: EventType.budget,
    );
  }

  Future<void> logError({
    required String errorType,
    required String errorMessage,
    String? screenName,
    Map<String, dynamic>? additionalParams,
  }) async {
    await logEvent(
      name: 'error_occurred',
      parameters: {
        'error_type': errorType,
        'error_message': errorMessage,
        'screen_name': screenName,
        ...?additionalParams,
      },
      type: EventType.error,
    );
  }

  Future<void> logAppOpen() async {
    await logEvent(name: 'app_open', type: EventType.app);
  }

  Future<void> logAppBackground() async {
    await logEvent(name: 'app_background', type: EventType.app);
  }

  Future<void> logUserProperty(String key, String value) async {
    if (!_isEnabled || !_isInitialized) return;

    try {
      // Firebase
      await _firebaseAnalytics.setUserProperty(name: key, value: value);

      // Amplitude
      _amplitude.setUserProperties({key: value});
    } catch (e) {
      debugPrint('Failed to set user property: $e');
    }
  }

  Future<void> setUserId(String userId) async {
    if (!_isEnabled || !_isInitialized) return;

    try {
      final prefs = await SharedPreferences.getInstance();
      await prefs.setString(_userIdKey, userId);

      // Firebase
      await _firebaseAnalytics.setUserId(id: userId);

      // Amplitude
      _amplitude.setUserId(userId);
    } catch (e) {
      debugPrint('Failed to set user ID: $e');
    }
  }

  Future<void> setUserProperties(Map<String, dynamic> properties) async {
    if (!_isEnabled || !_isInitialized) return;

    try {
      // Firebase
      for (final entry in properties.entries) {
        await _firebaseAnalytics.setUserProperty(
          name: entry.key,
          value: entry.value.toString(),
        );
      }

      // Amplitude
      _amplitude.setUserProperties(properties);
    } catch (e) {
      debugPrint('Failed to set user properties: $e');
    }
  }

  Future<void> toggleAnalytics(bool enabled) async {
    _isEnabled = enabled;
    final prefs = await SharedPreferences.getInstance();
    await prefs.setBool(_analyticsEnabledKey, enabled);

    if (enabled) {
      await _flushEvents();
    }
  }

  bool get isEnabled => _isEnabled;

  // Session tracking
  Future<void> startSession() async {
    await logEvent(name: 'session_start', type: EventType.session);
  }

  Future<void> endSession() async {
    await logEvent(name: 'session_end', type: EventType.session);
    await _flushEvents();
  }

  // Revenue tracking
  Future<void> logRevenue({
    required double amount,
    required String productId,
    String? currency = 'USD',
    int? quantity = 1,
    String? receipt,
    Map<String, dynamic>? properties,
  }) async {
    await logEvent(
      name: 'revenue',
      parameters: {
        'amount': amount,
        'product_id': productId,
        'currency': currency,
        'quantity': quantity,
        'receipt': receipt,
        ...?properties,
      },
      type: EventType.revenue,
    );
  }

  // Private methods
  Future<void> _flushEvents() async {
    if (_eventQueue.isEmpty || !_isEnabled) return;

    final isConnected = await _connectivityService.isConnected();
    if (!isConnected) return;

    try {
      // Take batch of events
      final batchSize = _eventQueue.length > _maxBatchSize
          ? _maxBatchSize
          : _eventQueue.length;
      final batch = _eventQueue.sublist(0, batchSize);

      // Send to Firebase
      for (final event in batch) {
        await _firebaseAnalytics.logEvent(
          name: event.name,
          parameters: Map<String, Object>.from(event.parameters),
        );
      }

      // Send to Amplitude
      for (final event in batch) {
        _amplitude.logEvent(
          event.name,
          eventProperties: Map<String, dynamic>.from(event.parameters),
        );
      }

      // Remove sent events from queue
      _eventQueue.removeRange(0, batchSize);

      // Save updated queue
      await _saveEventQueue();

      debugPrint('Flushed ${batch.length} analytics events');
    } catch (e) {
      debugPrint('Failed to flush analytics events: $e');
    }
  }

  void _startFlushTimer() {
    _flushTimer?.cancel();
    _flushTimer = Timer.periodic(_flushInterval, (_) async {
      await _flushEvents();
    });
  }

  Future<void> _saveEventQueue() async {
    final prefs = await SharedPreferences.getInstance();
    final jsonList = _eventQueue.map((e) => e.toJson()).toList();
    await prefs.setString(_eventQueueKey, jsonEncode(jsonList));
  }

  Future<void> _loadEventQueue() async {
    final prefs = await SharedPreferences.getInstance();
    final jsonString = prefs.getString(_eventQueueKey);

    if (jsonString != null) {
      try {
        final jsonList = jsonDecode(jsonString) as List;
        _eventQueue.clear();
        _eventQueue.addAll(
          jsonList.map((json) => AnalyticsEvent.fromJson(json)).toList(),
        );
      } catch (e) {
        debugPrint('Failed to load analytics event queue: $e');
      }
    }
  }

  // Export analytics data
  Future<String> exportAnalyticsData({
    DateTime? startDate,
    DateTime? endDate,
  }) async {
    final filteredEvents = _eventQueue.where((event) {
      if (startDate != null && event.timestamp.isBefore(startDate)) {
        return false;
      }
      if (endDate != null && event.timestamp.isAfter(endDate)) {
        return false;
      }
      return true;
    }).toList();

    final jsonData = {
      'exported_at': DateTime.now().toIso8601String(),
      'total_events': filteredEvents.length,
      'events': filteredEvents.map((e) => e.toJson()).toList(),
    };

    return jsonEncode(jsonData);
  }

  // Cleanup
  void dispose() {
    _flushTimer?.cancel();
    _flushEvents();
  }
}

// Models
class AnalyticsEvent {
  AnalyticsEvent({
    required this.name,
    required this.parameters,
    required this.type,
    required this.timestamp,
  });

  factory AnalyticsEvent.fromJson(Map<String, dynamic> json) {
    return AnalyticsEvent(
      name: json['name'],
      parameters: Map<String, dynamic>.from(json['parameters']),
      type: EventType.values.firstWhere(
        (e) => e.toString() == json['type'],
        orElse: () => EventType.user,
      ),
      timestamp: DateTime.parse(json['timestamp']),
    );
  }
  final String name;
  final Map<String, dynamic> parameters;
  final EventType type;
  final DateTime timestamp;

  Map<String, dynamic> toJson() {
    return {
      'name': name,
      'parameters': parameters,
      'type': type.toString(),
      'timestamp': timestamp.toIso8601String(),
    };
  }
}

enum EventType {
  user,
  screen,
  transaction,
  budget,
  error,
  session,
  app,
  revenue,
}
