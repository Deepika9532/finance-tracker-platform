import 'dart:async';
import 'package:flutter/foundation.dart';
import 'package:connectivity_plus/connectivity_plus.dart';
import 'package:internet_connection_checker/internet_connection_checker.dart';

class ConnectivityService {
  factory ConnectivityService() => _instance;

  ConnectivityService._create();
  static final ConnectivityService _instance = ConnectivityService._create();

  final Connectivity _connectivity = Connectivity();
  final InternetConnectionChecker _connectionChecker =
      InternetConnectionChecker();
  final StreamController<ConnectivityStatus> _statusController =
      StreamController<ConnectivityStatus>.broadcast();
  final StreamController<bool> _connectionController =
      StreamController<bool>.broadcast();

  ConnectivityStatus _currentStatus = ConnectivityStatus.unknown;
  bool _hasInternet = false;
  Timer? _connectionCheckTimer;
  StreamSubscription<List<ConnectivityResult>>? _connectivitySubscription;
  StreamSubscription<InternetConnectionStatus>? _connectionSubscription;

  static const Duration _checkInterval = Duration(seconds: 10);
  static const int _maxRetries = 3;

  Future<void> initialize() async {
    // Listen to connectivity changes
    _connectivitySubscription = _connectivity.onConnectivityChanged.listen(
      _onConnectivityChanged,
    );

    // Listen to internet connection changes
    _connectionSubscription = _connectionChecker.onStatusChange.listen(
      _onConnectionStatusChanged,
    );

    // Get initial status
    await _checkConnectivity();
    await _checkInternetConnection();

    // Start periodic checks
    _startPeriodicChecks();
  }

  // Public API
  Future<ConnectivityStatus> getConnectivityStatus() async {
    final result = await _connectivity.checkConnectivity();
    // Get the first result if available, otherwise return unknown
    final firstResult = result.isNotEmpty
        ? result.first
        : ConnectivityResult.none;
    return _mapConnectivityResult(firstResult);
  }

  Future<bool> isConnected() async {
    return _hasInternet;
  }

  Future<bool> hasWifiConnection() async {
    final status = await getConnectivityStatus();
    return status == ConnectivityStatus.wifi && _hasInternet;
  }

  Future<bool> hasMobileConnection() async {
    final status = await getConnectivityStatus();
    return status == ConnectivityStatus.mobile && _hasInternet;
  }

  Stream<ConnectivityStatus> get onStatusChanged => _statusController.stream;
  Stream<bool> get onConnectionChanged => _connectionController.stream;

  ConnectivityStatus get currentStatus => _currentStatus;
  bool get hasInternet => _hasInternet;

  Future<void> checkNow() async {
    await _checkConnectivity();
    await _checkInternetConnection();
  }

  Future<NetworkInfo> getNetworkInfo() async {
    final status = await getConnectivityStatus();
    final hasInternet = await isConnected();

    return NetworkInfo(
      status: status,
      hasInternet: hasInternet,
      timestamp: DateTime.now(),
    );
  }

  Future<List<NetworkHistory>> getNetworkHistory({
    int limit = 100,
    Duration? duration,
  }) async {
    // In a real app, you would store this in a database
    // For now, return empty list
    return [];
  }

  Future<bool> testConnection({
    String url = 'https://www.google.com',
    Duration timeout = const Duration(seconds: 5),
  }) async {
    try {
      // You would typically use http package for this
      // For simplicity, we're using the connection checker
      return await InternetConnectionChecker().hasConnection;
    } catch (e) {
      debugPrint('Connection test failed: $e');
      return false;
    }
  }

  Future<void> retryConnection({
    int maxRetries = 3,
    Duration retryDelay = const Duration(seconds: 2),
  }) async {
    for (int i = 0; i < maxRetries; i++) {
      await Future.delayed(retryDelay);
      final connected = await isConnected();

      if (connected) {
        debugPrint('Connection restored after ${i + 1} retries');
        return;
      }
    }

    debugPrint('Failed to restore connection after $maxRetries retries');
  }

  // Private methods
  Future<void> _checkConnectivity() async {
    try {
      final result = await _connectivity.checkConnectivity();
      // Get the first result if available, otherwise return unknown
      final firstResult = result.isNotEmpty
          ? result.first
          : ConnectivityResult.none;
      final newStatus = _mapConnectivityResult(firstResult);

      if (newStatus != _currentStatus) {
        _currentStatus = newStatus;
        _statusController.add(newStatus);
        debugPrint('Connectivity changed to: $newStatus');
      }
    } catch (e) {
      debugPrint('Error checking connectivity: $e');
    }
  }

  Future<void> _checkInternetConnection() async {
    try {
      final hasConnection = await _connectionChecker.hasConnection;

      if (hasConnection != _hasInternet) {
        _hasInternet = hasConnection;
        _connectionController.add(hasConnection);
        debugPrint('Internet connection: $hasConnection');
      }
    } catch (e) {
      debugPrint('Error checking internet connection: $e');
    }
  }

  void _onConnectivityChanged(List<ConnectivityResult> result) async {
    // Get the first result if available, otherwise return unknown
    final firstResult = result.isNotEmpty
        ? result.first
        : ConnectivityResult.none;
    final newStatus = _mapConnectivityResult(firstResult);

    if (newStatus != _currentStatus) {
      _currentStatus = newStatus;
      _statusController.add(newStatus);
      debugPrint('Connectivity changed to: $newStatus');
    }

    // Re-check internet connection when connectivity changes
    await _checkInternetConnection();
  }

  void _onConnectionStatusChanged(InternetConnectionStatus status) {
    final hasConnection = status == InternetConnectionStatus.connected;
    if (hasConnection != _hasInternet) {
      _hasInternet = hasConnection;
      _connectionController.add(hasConnection);
      debugPrint('Internet connection changed to: $hasConnection');
    }
  }

  ConnectivityStatus _mapConnectivityResult(ConnectivityResult result) {
    switch (result) {
      case ConnectivityResult.wifi:
        return ConnectivityStatus.wifi;
      case ConnectivityResult.mobile:
        return ConnectivityStatus.mobile;
      case ConnectivityResult.ethernet:
        return ConnectivityStatus.ethernet;
      case ConnectivityResult.vpn:
        return ConnectivityStatus.vpn;
      case ConnectivityResult.bluetooth:
        return ConnectivityStatus.bluetooth;
      case ConnectivityResult.other:
        return ConnectivityStatus.other;
      case ConnectivityResult.none:
        return ConnectivityStatus.none;
      default:
        return ConnectivityStatus.unknown;
    }
  }

  void _startPeriodicChecks() {
    _connectionCheckTimer?.cancel();
    _connectionCheckTimer = Timer.periodic(_checkInterval, (_) async {
      await _checkInternetConnection();
    });
  }

  // Cleanup
  Future<void> dispose() async {
    _connectionCheckTimer?.cancel();
    await _connectivitySubscription?.cancel();
    await _connectionSubscription?.cancel();
    await _statusController.close();
    await _connectionController.close();
  }
}

// Models
enum ConnectivityStatus {
  wifi,
  mobile,
  ethernet,
  vpn,
  bluetooth,
  other,
  none,
  unknown,
}

class NetworkInfo {
  NetworkInfo({
    required this.status,
    required this.hasInternet,
    required this.timestamp,
  });
  final ConnectivityStatus status;
  final bool hasInternet;
  final DateTime timestamp;

  String get statusString {
    switch (status) {
      case ConnectivityStatus.wifi:
        return 'WiFi';
      case ConnectivityStatus.mobile:
        return 'Mobile Data';
      case ConnectivityStatus.ethernet:
        return 'Ethernet';
      case ConnectivityStatus.vpn:
        return 'VPN';
      case ConnectivityStatus.bluetooth:
        return 'Bluetooth';
      case ConnectivityStatus.other:
        return 'Other';
      case ConnectivityStatus.none:
        return 'No Connection';
      case ConnectivityStatus.unknown:
        return 'Unknown';
    }
  }

  Map<String, dynamic> toJson() {
    return {
      'status': status.toString(),
      'hasInternet': hasInternet,
      'timestamp': timestamp.toIso8601String(),
    };
  }
}

class NetworkHistory {
  NetworkHistory({required this.info, required this.duration});
  final NetworkInfo info;
  final Duration duration;

  Map<String, dynamic> toJson() {
    return {'info': info.toJson(), 'duration': duration.inSeconds};
  }
}
