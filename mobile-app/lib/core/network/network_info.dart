import 'dart:async';
import 'dart:io';

import 'package:connectivity_plus/connectivity_plus.dart';
import 'package:flutter/foundation.dart';

abstract class NetworkInfo {
  Future<bool> get isConnected;
  Stream<bool> get onConnectivityChanged;
  Future<ConnectionType> get connectionType;
}

enum ConnectionType { wifi, mobile, ethernet, bluetooth, vpn, other, none }

class NetworkInfoImpl implements NetworkInfo {
  NetworkInfoImpl({required this.connectivity});

  final Connectivity connectivity;

  @override
  Future<bool> get isConnected async {
    try {
      final connectivityResult = await connectivity.checkConnectivity();

      // Check if there's any connectivity
      final hasConnection = connectivityResult != ConnectivityResult.none;

      if (!hasConnection) {
        return false;
      }

      // Additional check by attempting to reach a reliable host
      return await _hasInternetAccess();
    } catch (e) {
      debugPrint('Error checking connectivity: $e');
      return false;
    }
  }

  @override
  Stream<bool> get onConnectivityChanged {
    return connectivity.onConnectivityChanged.asyncMap((result) async {
      final hasConnection = result != ConnectivityResult.none;

      if (!hasConnection) {
        return false;
      }

      return await _hasInternetAccess();
    });
  }

  @override
  Future<ConnectionType> get connectionType async {
    try {
      final connectivityResult = await connectivity.checkConnectivity();

      switch (connectivityResult) {
        case ConnectivityResult.wifi:
          return ConnectionType.wifi;
        case ConnectivityResult.mobile:
          return ConnectionType.mobile;
        case ConnectivityResult.ethernet:
          return ConnectionType.ethernet;
        case ConnectivityResult.bluetooth:
          return ConnectionType.bluetooth;
        case ConnectivityResult.vpn:
          return ConnectionType.vpn;
        case ConnectivityResult.other:
          return ConnectionType.other;
        case ConnectivityResult.none:
          return ConnectionType.none;
        default:
          return ConnectionType.none;
      }
    } catch (e) {
      debugPrint('Error getting connection type: $e');
      return ConnectionType.none;
    }
  }

  /// Check if device has actual internet access by attempting to reach a host
  Future<bool> _hasInternetAccess() async {
    try {
      final result = await InternetAddress.lookup('google.com')
          .timeout(const Duration(seconds: 5));
      return result.isNotEmpty && result[0].rawAddress.isNotEmpty;
    } on SocketException catch (_) {
      return false;
    } on TimeoutException catch (_) {
      return false;
    } catch (e) {
      debugPrint('Error checking internet access: $e');
      return false;
    }
  }

  /// Check connectivity to a specific host
  Future<bool> canReachHost(String host) async {
    try {
      final result = await InternetAddress.lookup(host)
          .timeout(const Duration(seconds: 5));
      return result.isNotEmpty && result[0].rawAddress.isNotEmpty;
    } catch (e) {
      debugPrint('Cannot reach host $host: $e');
      return false;
    }
  }

  /// Get detailed connection information
  Future<String> getConnectionDetails() async {
    final type = await connectionType;
    final isConn = await isConnected;

    return 'Connection Type: ${type.name}, Connected: $isConn';
  }
}

/// Extension for ConnectionType
extension ConnectionTypeExtension on ConnectionType {
  String get displayName {
    switch (this) {
      case ConnectionType.wifi:
        return 'Wi-Fi';
      case ConnectionType.mobile:
        return 'Mobile Data';
      case ConnectionType.ethernet:
        return 'Ethernet';
      case ConnectionType.bluetooth:
        return 'Bluetooth';
      case ConnectionType.vpn:
        return 'VPN';
      case ConnectionType.other:
        return 'Other';
      case ConnectionType.none:
        return 'No Connection';
    }
  }

  bool get isHighSpeed {
    return this == ConnectionType.wifi ||
        this == ConnectionType.ethernet ||
        this == ConnectionType.vpn;
  }

  bool get isMobileData {
    return this == ConnectionType.mobile;
  }
}

/// Extension for ConnectivityResult
extension ConnectivityResultExtension on ConnectivityResult {
  bool get isConnected {
    return this != ConnectivityResult.none;
  }

  ConnectionType get toConnectionType {
    switch (this) {
      case ConnectivityResult.wifi:
        return ConnectionType.wifi;
      case ConnectivityResult.mobile:
        return ConnectionType.mobile;
      case ConnectivityResult.ethernet:
        return ConnectionType.ethernet;
      case ConnectivityResult.bluetooth:
        return ConnectionType.bluetooth;
      case ConnectivityResult.vpn:
        return ConnectionType.vpn;
      case ConnectivityResult.other:
        return ConnectionType.other;
      case ConnectivityResult.none:
        return ConnectionType.none;
    }
  }
}
