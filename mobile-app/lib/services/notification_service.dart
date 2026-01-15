import 'dart:async';
import 'dart:convert';
import 'package:flutter/foundation.dart';
import 'package:flutter_local_notifications/flutter_local_notifications.dart';
import 'package:timezone/timezone.dart' as tz;
import 'package:timezone/data/latest.dart' as tz;
import 'package:shared_preferences/shared_preferences.dart';

// Import for the notification date interpretation

import 'package:finance_tracker_mobile/services/connectivity_service.dart';

// Define our own notification classes since they're not in domain layer
enum NotificationType { info, transaction, reminder, alert, summary, report }

class Notification {
  final int id;
  final String title;
  final String body;
  final NotificationType type;
  final DateTime timestamp;
  final String? payload;
  final bool isRead;

  Notification({
    required this.id,
    required this.title,
    required this.body,
    required this.type,
    required this.timestamp,
    this.payload,
    this.isRead = false,
  });

  Notification copyWith({
    int? id,
    String? title,
    String? body,
    NotificationType? type,
    DateTime? timestamp,
    String? payload,
    bool? isRead,
  }) {
    return Notification(
      id: id ?? this.id,
      title: title ?? this.title,
      body: body ?? this.body,
      type: type ?? this.type,
      timestamp: timestamp ?? this.timestamp,
      payload: payload ?? this.payload,
      isRead: isRead ?? this.isRead,
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'title': title,
      'body': body,
      'type': type.toString(),
      'timestamp': timestamp.toIso8601String(),
      'payload': payload,
      'isRead': isRead,
    };
  }

  factory Notification.fromJson(Map<String, dynamic> json) {
    return Notification(
      id: json['id'],
      title: json['title'],
      body: json['body'],
      type: _stringToNotificationType(json['type']),
      timestamp: DateTime.parse(json['timestamp']),
      payload: json['payload'],
      isRead: json['isRead'] ?? false,
    );
  }

  static NotificationType _stringToNotificationType(String typeString) {
    switch (typeString) {
      case 'NotificationType.transaction':
        return NotificationType.transaction;
      case 'NotificationType.reminder':
        return NotificationType.reminder;
      case 'NotificationType.alert':
        return NotificationType.alert;
      case 'NotificationType.summary':
        return NotificationType.summary;
      case 'NotificationType.report':
        return NotificationType.report;
      case 'NotificationType.info':
      default:
        return NotificationType.info;
    }
  }
}

class NotificationService {
  factory NotificationService() => _instance;

  NotificationService._create();
  static final NotificationService _instance = NotificationService._create();

  late FlutterLocalNotificationsPlugin _localNotifications;
  late AndroidNotificationChannel _channel;
  bool _isInitialized = false;
  final StreamController<Notification> _notificationStreamController =
      StreamController<Notification>.broadcast();
  final List<Notification> _notifications = [];

  static const String _notificationsKey = 'notifications';
  static const String _badgeCountKey = 'badge_count';

  Future<void> initialize() async {
    if (_isInitialized) return;

    try {
      // Initialize timezone
      tz.initializeTimeZones();

      // Initialize local notifications
      _localNotifications = FlutterLocalNotificationsPlugin();

      // Create notification channel for Android
      _channel = const AndroidNotificationChannel(
        'finance_app_channel',
        'Finance App Notifications',
        description: 'Notifications for financial transactions and alerts',
        importance: Importance.high,
        playSound: true,
        enableVibration: true,
        showBadge: true,
      );

      // Initialize settings
      const initializationSettingsAndroid = AndroidInitializationSettings(
        '@mipmap/ic_launcher',
      );
      const initializationSettingsIOS = DarwinInitializationSettings(
        requestAlertPermission: true,
        requestBadgePermission: true,
        requestSoundPermission: true,
      );
      const initializationSettings = InitializationSettings(
        android: initializationSettingsAndroid,
        iOS: initializationSettingsIOS,
      );

      await _localNotifications.initialize(
        initializationSettings,
        onDidReceiveNotificationResponse: _onDidReceiveNotificationResponse,
      );

      // Create channel for Android
      await _localNotifications
          .resolvePlatformSpecificImplementation<
            AndroidFlutterLocalNotificationsPlugin
          >()
          ?.createNotificationChannel(_channel);

      // Load stored notifications
      await _loadStoredNotifications();

      _isInitialized = true;
      debugPrint('Notification service initialized');
    } catch (e) {
      debugPrint('Failed to initialize notification service: $e');
    }
  }

  // Public API
  Future<void> showNotification({
    required String title,
    required String body,
    String? payload,
    NotificationType type = NotificationType.info,
    bool playSound = true,
    bool enableVibration = true,
  }) async {
    if (!_isInitialized) await initialize();

    try {
      final androidDetails = AndroidNotificationDetails(
        'finance_app_channel',
        'Finance App Notifications',
        channelDescription:
            'Notifications for financial transactions and alerts',
        importance: Importance.high,
        priority: Priority.high,
        playSound: playSound,
        enableVibration: enableVibration,
        ticker: 'ticker',
        styleInformation: BigTextStyleInformation(''),
      );

      final iosDetails = DarwinNotificationDetails(
        presentAlert: true,
        presentBadge: true,
        presentSound: playSound,
      );

      final platformDetails = NotificationDetails(
        android: androidDetails,
        iOS: iosDetails,
      );

      await _localNotifications.show(
        0,
        title,
        body,
        platformDetails,
        payload: payload,
      );

      // Store notification
      final notification = Notification(
        id: DateTime.now().millisecondsSinceEpoch,
        title: title,
        body: body,
        type: type,
        timestamp: DateTime.now(),
        payload: payload,
        isRead: false,
      );

      await _storeNotification(notification);
      _notificationStreamController.add(notification);

      // Update badge count
      await _updateBadgeCount(1);
    } catch (e) {
      debugPrint('Failed to show notification: $e');
    }
  }

  Future<void> scheduleNotification({
    required String title,
    required String body,
    required DateTime scheduledTime,
    String? payload,
    NotificationType type = NotificationType.reminder,
    bool playSound = true,
    bool enableVibration = true,
  }) async {
    if (!_isInitialized) await initialize();

    try {
      final tz.TZDateTime scheduledDate = tz.TZDateTime.from(
        scheduledTime,
        tz.local,
      );

      const androidDetails = AndroidNotificationDetails(
        'finance_app_channel',
        'Finance App Notifications',
        channelDescription:
            'Notifications for financial transactions and alerts',
        importance: Importance.high,
        priority: Priority.high,
      );

      const iosDetails = DarwinNotificationDetails();

      final platformDetails = NotificationDetails(
        android: androidDetails,
        iOS: iosDetails,
      );

      await _localNotifications.zonedSchedule(
        0,
        title,
        body,
        scheduledDate,
        platformDetails,
        payload: payload,

        androidScheduleMode: AndroidScheduleMode.exactAllowWhileIdle,
      );

      debugPrint('Notification scheduled for $scheduledTime');
    } catch (e) {
      debugPrint('Failed to schedule notification: $e');
    }
  }

  Future<void> showTransactionNotification({
    required String title,
    required String body,
    required double amount,
    required String category,
    bool isIncome = false,
  }) async {
    final payload = jsonEncode({
      'type': 'transaction',
      'amount': amount,
      'category': category,
      'isIncome': isIncome,
    });

    await showNotification(
      title: title,
      body: body,
      payload: payload,
      type: NotificationType.transaction,
      playSound: true,
      enableVibration: true,
    );
  }

  Future<void> showReminderNotification({
    required String title,
    required String body,
    required DateTime dueDate,
  }) async {
    final payload = jsonEncode({
      'type': 'reminder',
      'dueDate': dueDate.toIso8601String(),
    });

    await showNotification(
      title: title,
      body: body,
      payload: payload,
      type: NotificationType.reminder,
      playSound: true,
      enableVibration: true,
    );
  }

  Future<void> showBudgetAlertNotification({
    required String category,
    required double spent,
    required double budget,
    required double percentage,
  }) async {
    final title = 'Budget Alert: $category';
    final body =
        'You\'ve spent \$${spent.toStringAsFixed(2)} of \$${budget.toStringAsFixed(2)} (${percentage.toStringAsFixed(1)}%)';

    final payload = jsonEncode({
      'type': 'budget_alert',
      'category': category,
      'spent': spent,
      'budget': budget,
      'percentage': percentage,
    });

    await showNotification(
      title: title,
      body: body,
      payload: payload,
      type: NotificationType.alert,
      playSound: true,
      enableVibration: true,
    );
  }

  Future<List<Notification>> getNotifications({
    int limit = 50,
    bool unreadOnly = false,
  }) async {
    await _loadStoredNotifications();

    var filtered = _notifications;
    if (unreadOnly) {
      filtered = filtered.where((n) => !n.isRead).toList();
    }

    filtered.sort((a, b) => b.timestamp.compareTo(a.timestamp));

    return filtered.take(limit).toList();
  }

  Future<void> markAsRead(int notificationId) async {
    final index = _notifications.indexWhere((n) => n.id == notificationId);
    if (index != -1) {
      _notifications[index] = _notifications[index].copyWith(isRead: true);
      await _saveNotifications();

      // Update badge count
      await _updateBadgeCount(-1);
    }
  }

  Future<void> markAllAsRead() async {
    for (int i = 0; i < _notifications.length; i++) {
      if (!_notifications[i].isRead) {
        _notifications[i] = _notifications[i].copyWith(isRead: true);
      }
    }
    await _saveNotifications();
    await _clearBadgeCount();
  }

  Future<void> deleteNotification(int notificationId) async {
    _notifications.removeWhere((n) => n.id == notificationId);
    await _saveNotifications();
  }

  Future<void> clearAllNotifications() async {
    _notifications.clear();
    await _saveNotifications();
    await _clearBadgeCount();
    await _localNotifications.cancelAll();
  }

  Future<int> getUnreadCount() async {
    await _loadStoredNotifications();
    return _notifications.where((n) => !n.isRead).length;
  }

  Future<int> getBadgeCount() async {
    final prefs = await SharedPreferences.getInstance();
    return prefs.getInt(_badgeCountKey) ?? 0;
  }

  Stream<Notification> get notificationStream =>
      _notificationStreamController.stream;

  // Push notification handling
  Future<void> handlePushNotification(Map<String, dynamic> message) async {
    try {
      final data = message['data'] ?? message;
      final notification = message['notification'];

      final title = notification?['title'] ?? data['title'] ?? 'Notification';
      final body = notification?['body'] ?? data['body'] ?? '';
      final payload = jsonEncode(data);

      await showNotification(
        title: title,
        body: body,
        payload: payload,
        type: _parseNotificationType(data['type']),
      );

      // Handle specific notification types
      await _handleNotificationData(data);
    } catch (e) {
      debugPrint('Failed to handle push notification: $e');
    }
  }

  // Periodic notifications
  Future<void> scheduleDailySummary() async {
    // Schedule daily summary at 8 PM
    final now = DateTime.now();
    final scheduledTime = DateTime(
      now.year,
      now.month,
      now.day,
      20, // 8 PM
      0,
    );

    if (scheduledTime.isBefore(now)) {
      scheduledTime.add(const Duration(days: 1));
    }

    await scheduleNotification(
      title: 'Daily Summary',
      body: 'Check out your daily spending summary',
      scheduledTime: scheduledTime,
      type: NotificationType.summary,
    );
  }

  Future<void> scheduleWeeklyReport() async {
    // Schedule weekly report every Monday at 9 AM
    final now = DateTime.now();
    var scheduledTime = DateTime(
      now.year,
      now.month,
      now.day,
      9, // 9 AM
      0,
    );

    // Find next Monday
    while (scheduledTime.weekday != DateTime.monday) {
      scheduledTime = scheduledTime.add(const Duration(days: 1));
    }

    await scheduleNotification(
      title: 'Weekly Report',
      body: 'Your weekly financial report is ready',
      scheduledTime: scheduledTime,
      type: NotificationType.report,
    );
  }

  // Private methods
  static void _onDidReceiveLocalNotification(
    int id,
    String? title,
    String? body,
    String? payload,
  ) {
    debugPrint('Local notification received: $title - $body');
  }

  static void _onDidReceiveNotificationResponse(NotificationResponse response) {
    debugPrint('Notification response: ${response.payload}');
    // Handle notification tap
    _handleNotificationTap(response.payload);
  }

  static void _handleNotificationTap(String? payload) {
    if (payload != null) {
      try {
        final data = jsonDecode(payload);
        final type = data['type'];

        switch (type) {
          case 'transaction':
            // Navigate to transaction details
            break;
          case 'reminder':
            // Navigate to reminders
            break;
          case 'budget_alert':
            // Navigate to budget screen
            break;
        }
      } catch (e) {
        debugPrint('Failed to parse notification payload: $e');
      }
    }
  }

  NotificationType _parseNotificationType(String? type) {
    switch (type) {
      case 'transaction':
        return NotificationType.transaction;
      case 'reminder':
        return NotificationType.reminder;
      case 'alert':
        return NotificationType.alert;
      case 'summary':
        return NotificationType.summary;
      case 'report':
        return NotificationType.report;
      default:
        return NotificationType.info;
    }
  }

  Future<void> _handleNotificationData(Map<String, dynamic> data) async {
    final type = data['type'];

    switch (type) {
      case 'sync_complete':
        // Handle sync completion
        break;
      case 'budget_exceeded':
        // Handle budget exceeded
        break;
      case 'bill_due':
        // Handle bill due
        break;
    }
  }

  Future<void> _storeNotification(Notification notification) async {
    _notifications.add(notification);
    await _saveNotifications();
  }

  Future<void> _saveNotifications() async {
    final prefs = await SharedPreferences.getInstance();
    final jsonList = _notifications.map((n) => n.toJson()).toList();
    await prefs.setString(_notificationsKey, jsonEncode(jsonList));
  }

  Future<void> _loadStoredNotifications() async {
    final prefs = await SharedPreferences.getInstance();
    final jsonString = prefs.getString(_notificationsKey);

    if (jsonString != null) {
      try {
        final jsonList = jsonDecode(jsonString) as List;
        _notifications.clear();
        _notifications.addAll(
          jsonList.map((json) => Notification.fromJson(json)).toList(),
        );
      } catch (e) {
        debugPrint('Failed to load notifications: $e');
      }
    }
  }

  Future<void> _updateBadgeCount(int delta) async {
    final prefs = await SharedPreferences.getInstance();
    final currentCount = await getBadgeCount();
    final newCount = currentCount + delta;
    await prefs.setInt(_badgeCountKey, newCount < 0 ? 0 : newCount);

    // Update iOS badge
    // Badge count setting is not available in newer versions of flutter_local_notifications
    // await _localNotifications
    //     .resolvePlatformSpecificImplementation<
    //       IOSFlutterLocalNotificationsPlugin
    //     >()
    //     ?.setBadgeCount(newCount);
  }

  Future<void> _clearBadgeCount() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.remove(_badgeCountKey);

    // Clear iOS badge
    // Badge count setting is not available in newer versions of flutter_local_notifications
    // await _localNotifications
    //     .resolvePlatformSpecificImplementation<
    //       IOSFlutterLocalNotificationsPlugin
    //     >()
    //     ?.setBadgeCount(0);
  }

  // Cleanup
  void dispose() {
    _notificationStreamController.close();
  }
}
