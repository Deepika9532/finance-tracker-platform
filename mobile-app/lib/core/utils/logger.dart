import 'dart:developer' as developer;

import 'package:flutter/foundation.dart';
import 'package:intl/intl.dart';

/// ============================================================================
/// LOGGER (Singleton)
/// ============================================================================
class Logger {
  factory Logger() => _instance;
  Logger._internal();
  /// Singleton boilerplate
  static final Logger _instance = Logger._internal();

  // Log levels
  static const int _levelDebug = 0;
  static const int _levelInfo = 1;
  static const int _levelWarning = 2;
  static const int _levelError = 3;
  static const int _levelFatal = 4;

  // Minimum log level
  static int _minLogLevel = kDebugMode ? _levelDebug : _levelInfo;

  // Flags
  static bool _isEnabled = true;
  static bool _logToConsole = true;
  static bool _storeLogsInMemory = false;

  // Stored logs
  static final List<LogEntry> _storedLogs = [];
  static const int _maxStoredLogs = 1000;

  // ===========================================================================
  // PUBLIC LOG METHODS
  // ===========================================================================

  static void debug(
    String message, {
    String? tag,
    dynamic data,
    StackTrace? stackTrace,
  }) {
    _log(
      level: _levelDebug,
      message: message,
      tag: tag,
      data: data,
      stackTrace: stackTrace,
    );
  }

  static void info(
    String message, {
    String? tag,
    dynamic data,
    StackTrace? stackTrace,
  }) {
    _log(
      level: _levelInfo,
      message: message,
      tag: tag,
      data: data,
      stackTrace: stackTrace,
    );
  }

  static void warning(
    String message, {
    String? tag,
    dynamic data,
    StackTrace? stackTrace,
  }) {
    _log(
      level: _levelWarning,
      message: message,
      tag: tag,
      data: data,
      stackTrace: stackTrace,
    );
  }

  static void error(
    String message, {
    String? tag,
    dynamic error,
    StackTrace? stackTrace,
  }) {
    _log(
      level: _levelError,
      message: message,
      tag: tag,
      data: error,
      stackTrace: stackTrace,
    );
  }

  static void fatal(
    String message, {
    String? tag,
    dynamic error,
    StackTrace? stackTrace,
  }) {
    _log(
      level: _levelFatal,
      message: message,
      tag: tag,
      data: error,
      stackTrace: stackTrace,
    );
  }

  // ===========================================================================
  // SPECIALIZED LOGGING
  // ===========================================================================

  static void httpRequest({
    required String method,
    required String url,
    Map<String, dynamic>? headers,
    dynamic body,
  }) {
    if (!_shouldLog(_levelDebug)) return;

    final buffer = StringBuffer()
      ..writeln('HTTP REQUEST')
      ..writeln('Method: $method')
      ..writeln('URL: $url');

    if (headers != null && headers.isNotEmpty) {
      buffer.writeln('Headers: $headers');
    }

    if (body != null) {
      buffer.writeln('Body: $body');
    }

    debug(buffer.toString(), tag: 'HTTP');
  }

  static void httpResponse({
    required int statusCode,
    required String url,
    Map<String, dynamic>? headers,
    dynamic body,
    Duration? duration,
  }) {
    if (!_shouldLog(_levelDebug)) return;

    final buffer = StringBuffer()
      ..writeln('HTTP RESPONSE')
      ..writeln('Status: $statusCode')
      ..writeln('URL: $url');

    if (duration != null) {
      buffer.writeln('Duration: ${duration.inMilliseconds}ms');
    }

    if (headers != null && headers.isNotEmpty) {
      buffer.writeln('Headers: $headers');
    }

    if (body != null) {
      buffer.writeln('Body: $body');
    }

    debug(buffer.toString(), tag: 'HTTP');
  }

  static void navigation(String route, {Map<String, dynamic>? arguments}) {
    info(
      arguments != null
          ? 'Navigating to $route with args: $arguments'
          : 'Navigating to $route',
      tag: 'Navigation',
    );
  }

  static void performance(String operation, Duration duration) {
    info('$operation took ${duration.inMilliseconds}ms', tag: 'Performance');
  }

  // ===========================================================================
  // CONFIGURATION
  // ===========================================================================

  static void setMinLogLevel(LogLevel level) {
    _minLogLevel = switch (level) {
      LogLevel.debug => _levelDebug,
      LogLevel.info => _levelInfo,
      LogLevel.warning => _levelWarning,
      LogLevel.error => _levelError,
      LogLevel.fatal => _levelFatal,
    };
  }

  static void setEnabled(bool enabled) => _isEnabled = enabled;
  static void setLogToConsole(bool enabled) => _logToConsole = enabled;

  static void setStoreLogsInMemory(bool enabled) {
    _storeLogsInMemory = enabled;
    if (!enabled) _storedLogs.clear();
  }

  // ===========================================================================
  // STORED LOGS
  // ===========================================================================

  static List<LogEntry> getStoredLogs() => List.unmodifiable(_storedLogs);

  static void clearStoredLogs() => _storedLogs.clear();

  static String exportLogs() => _storedLogs.map((e) => e.toString()).join('\n');

  // ===========================================================================
  // INTERNALS
  // ===========================================================================

  static void _log({
    required int level,
    required String message,
    String? tag,
    dynamic data,
    StackTrace? stackTrace,
  }) {
    if (!_isEnabled || !_shouldLog(level)) return;

    final timestamp = DateTime.now();
    final levelName = _getLevelName(level);
    final emoji = _getLevelEmoji(level);
    final tagStr = tag != null ? '[$tag] ' : '';

    final formatted = '$emoji $levelName | $tagStr$message';

    if (_logToConsole) {
      if (kDebugMode) {
        debugPrint(formatted);
        if (data != null) debugPrint('Data: $data');
        if (stackTrace != null) debugPrint('StackTrace: $stackTrace');
      }

      developer.log(
        message,
        name: tag ?? 'App',
        time: timestamp,
        level: level,
        error: data,
        stackTrace: stackTrace,
      );
    }

    if (_storeLogsInMemory) {
      _storeLog(
        LogEntry(
          timestamp: timestamp,
          level: level,
          levelName: levelName,
          tag: tag,
          message: message,
          data: data,
          stackTrace: stackTrace,
        ),
      );
    }
  }

  static void _storeLog(LogEntry entry) {
    _storedLogs.add(entry);
    if (_storedLogs.length > _maxStoredLogs) {
      _storedLogs.removeAt(0);
    }
  }

  static bool _shouldLog(int level) => level >= _minLogLevel;

  static String _getLevelName(int level) => switch (level) {
        _levelDebug => 'DEBUG',
        _levelInfo => 'INFO',
        _levelWarning => 'WARNING',
        _levelError => 'ERROR',
        _levelFatal => 'FATAL',
        _ => 'UNKNOWN',
      };

  static String _getLevelEmoji(int level) => switch (level) {
        _levelDebug => '🔍',
        _levelInfo => 'ℹ️',
        _levelWarning => '⚠️',
        _levelError => '❌',
        _levelFatal => '💀',
        _ => '📝',
      };
}

/// ============================================================================
/// ENUMS & MODELS
/// ============================================================================

enum LogLevel { debug, info, warning, error, fatal }

class LogEntry {

  LogEntry({
    required this.timestamp,
    required this.level,
    required this.levelName,
    this.tag,
    required this.message,
    this.data,
    this.stackTrace,
  });
  final DateTime timestamp;
  final int level;
  final String levelName;
  final String? tag;
  final String message;
  final dynamic data;
  final StackTrace? stackTrace;

  String get formattedTimestamp =>
      DateFormat('yyyy-MM-dd HH:mm:ss.SSS').format(timestamp);

  @override
  String toString() {
    final buffer = StringBuffer()..write('[$formattedTimestamp] $levelName');
    if (tag != null) buffer.write(' [$tag]');
    buffer.write(': $message');
    if (data != null) buffer.write('\nData: $data');
    if (stackTrace != null) buffer.write('\nStackTrace: $stackTrace');
    return buffer.toString();
  }
}

/// ============================================================================
/// PERFORMANCE LOGGER
/// ============================================================================

class PerformanceLogger {

  PerformanceLogger(this.operation, {this.tag}) : _stopwatch = Stopwatch() {
    _stopwatch.start();
    Logger.debug('Started: $operation', tag: tag ?? 'Performance');
  }
  final String operation;
  final Stopwatch _stopwatch;
  final String? tag;

  void stop() {
    _stopwatch.stop();
    Logger.performance(operation, _stopwatch.elapsed);
  }

  Duration get elapsed => _stopwatch.elapsed;
}

/// ============================================================================
/// MIXIN & EXTENSIONS
/// ============================================================================

mixin LoggerMixin {
  String get loggerTag => runtimeType.toString();

  void logDebug(String message, {dynamic data}) =>
      Logger.debug(message, tag: loggerTag, data: data);

  void logInfo(String message, {dynamic data}) =>
      Logger.info(message, tag: loggerTag, data: data);

  void logWarning(String message, {dynamic data}) =>
      Logger.warning(message, tag: loggerTag, data: data);

  void logError(String message, {dynamic error, StackTrace? stackTrace}) =>
      Logger.error(message,
          tag: loggerTag, error: error, stackTrace: stackTrace);
}

extension LoggerExtension on Object {
  void logDebug(String message, {String? tag}) =>
      Logger.debug(message, tag: tag ?? runtimeType.toString());

  void logInfo(String message, {String? tag}) =>
      Logger.info(message, tag: tag ?? runtimeType.toString());

  void logWarning(String message, {String? tag}) =>
      Logger.warning(message, tag: tag ?? runtimeType.toString());

  void logError(
    String message, {
    dynamic error,
    StackTrace? stackTrace,
    String? tag,
  }) {
    Logger.error(
      message,
      tag: tag ?? runtimeType.toString(),
      error: error,
      stackTrace: stackTrace,
    );
  }
}
