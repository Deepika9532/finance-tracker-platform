import 'package:dio/dio.dart';
import 'package:flutter/foundation.dart';

class LoggingInterceptor extends Interceptor {
  @override
  void onRequest(RequestOptions options, RequestInterceptorHandler handler) {
    if (kDebugMode) {
      debugPrint(
        '┌────────────────────────────────────────────────────────────',
      );
      debugPrint('│ 📤 REQUEST');
      debugPrint(
        '├────────────────────────────────────────────────────────────',
      );
      debugPrint('│ Method: ${options.method}');
      debugPrint('│ URL: ${options.uri}');
      debugPrint('│ Headers:');
      options.headers.forEach((key, value) {
        // Hide sensitive information
        if (key.toLowerCase() == 'authorization') {
          debugPrint('│   $key: ${_maskToken(value.toString())}');
        } else {
          debugPrint('│   $key: $value');
        }
      });

      if (options.queryParameters.isNotEmpty) {
        debugPrint('│ Query Parameters:');
        options.queryParameters.forEach((key, value) {
          debugPrint('│   $key: $value');
        });
      }

      if (options.data != null) {
        debugPrint('│ Body:');
        debugPrint('│ ${_formatData(options.data)}');
      }

      debugPrint(
        '└────────────────────────────────────────────────────────────',
      );
    }

    super.onRequest(options, handler);
  }

  @override
  void onResponse(Response response, ResponseInterceptorHandler handler) {
    if (kDebugMode) {
      debugPrint(
        '┌────────────────────────────────────────────────────────────',
      );
      debugPrint('│ 📥 RESPONSE');
      debugPrint(
        '├────────────────────────────────────────────────────────────',
      );
      debugPrint('│ Status Code: ${response.statusCode}');
      debugPrint('│ URL: ${response.requestOptions.uri}');
      debugPrint('│ Method: ${response.requestOptions.method}');

      if (response.headers.map.isNotEmpty) {
        debugPrint('│ Headers:');
        response.headers.map.forEach((key, value) {
          debugPrint('│   $key: ${value.join(', ')}');
        });
      }

      if (response.data != null) {
        debugPrint('│ Response Data:');
        debugPrint('│ ${_formatData(response.data)}');
      }

      debugPrint(
        '└────────────────────────────────────────────────────────────',
      );
    }

    super.onResponse(response, handler);
  }

  @override
  void onError(DioException err, ErrorInterceptorHandler handler) {
    if (kDebugMode) {
      debugPrint(
        '┌────────────────────────────────────────────────────────────',
      );
      debugPrint('│ ❌ ERROR');
      debugPrint(
        '├────────────────────────────────────────────────────────────',
      );
      debugPrint('│ URL: ${err.requestOptions.uri}');
      debugPrint('│ Method: ${err.requestOptions.method}');
      debugPrint('│ Error Type: ${err.type}');
      debugPrint('│ Error Message: ${err.message}');

      if (err.response != null) {
        debugPrint('│ Status Code: ${err.response?.statusCode}');
        debugPrint('│ Response Data:');
        debugPrint('│ ${_formatData(err.response?.data)}');
      }

      debugPrint('│ Stack Trace:');
      debugPrint('│ ${err.stackTrace}');
    
      debugPrint(
        '└────────────────────────────────────────────────────────────',
      );
    }

    super.onError(err, handler);
  }

  /// Format data for better readability
  String _formatData(dynamic data) {
    try {
      if (data == null) return 'null';

      if (data is Map || data is List) {
        // Pretty print JSON
        final jsonString = data.toString();
        if (jsonString.length > 1000) {
          return '${jsonString.substring(0, 1000)}... (truncated)';
        }
        return jsonString;
      }

      if (data is String) {
        if (data.length > 1000) {
          return '${data.substring(0, 1000)}... (truncated)';
        }
        return data;
      }

      return data.toString();
    } catch (e) {
      return 'Error formatting data: $e';
    }
  }

  /// Mask sensitive token information
  String _maskToken(String token) {
    if (token.isEmpty) return '';
    if (token.length <= 10) return '***';

    final start = token.substring(0, 5);
    final end = token.substring(token.length - 5);
    return '$start...$end';
  }
}

/// Enhanced logging interceptor with more detailed information
class DetailedLoggingInterceptor extends Interceptor {
  DetailedLoggingInterceptor({
    this.logHeaders = true,
    this.logBody = true,
    this.logError = true,
    this.maxBodyLength = 1000,
  });

  final bool logHeaders;
  final bool logBody;
  final bool logError;
  final int maxBodyLength;

  @override
  void onRequest(RequestOptions options, RequestInterceptorHandler handler) {
    if (kDebugMode) {
      final timestamp = DateTime.now().toIso8601String();

      debugPrint('');
      debugPrint('═══════════════════════════════════════════════════════════');
      debugPrint('🚀 HTTP REQUEST - $timestamp');
      debugPrint('═══════════════════════════════════════════════════════════');
      debugPrint('Method: ${options.method}');
      debugPrint('URL: ${options.baseUrl}${options.path}');
      debugPrint('Full URI: ${options.uri}');
      debugPrint('Connection Timeout: ${options.connectTimeout}');
      debugPrint('Receive Timeout: ${options.receiveTimeout}');

      if (logHeaders && options.headers.isNotEmpty) {
        debugPrint(
          '───────────────────────────────────────────────────────────',
        );
        debugPrint('Headers:');
        options.headers.forEach((key, value) {
          if (key.toLowerCase().contains('authorization') ||
              key.toLowerCase().contains('token')) {
            debugPrint('  $key: ${_maskSensitiveData(value.toString())}');
          } else {
            debugPrint('  $key: $value');
          }
        });
      }

      if (options.queryParameters.isNotEmpty) {
        debugPrint(
          '───────────────────────────────────────────────────────────',
        );
        debugPrint('Query Parameters:');
        options.queryParameters.forEach((key, value) {
          debugPrint('  $key: $value');
        });
      }

      if (logBody && options.data != null) {
        debugPrint(
          '───────────────────────────────────────────────────────────',
        );
        debugPrint('Request Body:');
        final formattedBody = _formatBody(options.data, maxBodyLength);
        debugPrint(formattedBody);
      }

      debugPrint('═══════════════════════════════════════════════════════════');
      debugPrint('');
    }

    super.onRequest(options, handler);
  }

  @override
  void onResponse(Response response, ResponseInterceptorHandler handler) {
    if (kDebugMode) {
      final timestamp = DateTime.now().toIso8601String();

      debugPrint('');
      debugPrint('═══════════════════════════════════════════════════════════');
      debugPrint('✅ HTTP RESPONSE - $timestamp');
      debugPrint('═══════════════════════════════════════════════════════════');
      debugPrint(
        'Status Code: ${response.statusCode} ${response.statusMessage}',
      );
      debugPrint('URL: ${response.requestOptions.uri}');
      debugPrint('Method: ${response.requestOptions.method}');

      if (logHeaders && response.headers.map.isNotEmpty) {
        debugPrint(
          '───────────────────────────────────────────────────────────',
        );
        debugPrint('Response Headers:');
        response.headers.map.forEach((key, value) {
          debugPrint('  $key: ${value.join(', ')}');
        });
      }

      if (logBody && response.data != null) {
        debugPrint(
          '───────────────────────────────────────────────────────────',
        );
        debugPrint('Response Body:');
        final formattedBody = _formatBody(response.data, maxBodyLength);
        debugPrint(formattedBody);
      }

      debugPrint('═══════════════════════════════════════════════════════════');
      debugPrint('');
    }

    super.onResponse(response, handler);
  }

  @override
  void onError(DioException err, ErrorInterceptorHandler handler) {
    if (kDebugMode && logError) {
      final timestamp = DateTime.now().toIso8601String();

      debugPrint('');
      debugPrint('═══════════════════════════════════════════════════════════');
      debugPrint('❌ HTTP ERROR - $timestamp');
      debugPrint('═══════════════════════════════════════════════════════════');
      debugPrint('Error Type: ${err.type}');
      debugPrint('Error Message: ${err.message}');
      debugPrint('URL: ${err.requestOptions.uri}');
      debugPrint('Method: ${err.requestOptions.method}');

      if (err.response != null) {
        debugPrint(
          '───────────────────────────────────────────────────────────',
        );
        debugPrint('Response Status: ${err.response?.statusCode}');
        debugPrint('Response Message: ${err.response?.statusMessage}');

        if (err.response?.data != null) {
          debugPrint('Response Data:');
          final formattedBody = _formatBody(err.response!.data, maxBodyLength);
          debugPrint(formattedBody);
        }
      }

      debugPrint(
        '───────────────────────────────────────────────────────────',
      );
      debugPrint('Stack Trace:');
      debugPrint(err.stackTrace.toString());
    
      debugPrint('═══════════════════════════════════════════════════════════');
      debugPrint('');
    }

    super.onError(err, handler);
  }

  String _formatBody(dynamic data, int maxLength) {
    try {
      if (data == null) return '  null';

      String bodyString;

      if (data is Map || data is List) {
        bodyString = data.toString();
      } else if (data is String) {
        bodyString = data;
      } else {
        bodyString = data.toString();
      }

      if (bodyString.length > maxLength) {
        return '  ${bodyString.substring(0, maxLength)}\n  ... (${bodyString.length - maxLength} more characters)';
      }

      return '  $bodyString';
    } catch (e) {
      return '  Error formatting body: $e';
    }
  }

  String _maskSensitiveData(String data) {
    if (data.isEmpty) return '';
    if (data.length <= 10) return '***';

    return '${data.substring(0, 5)}...${data.substring(data.length - 5)}';
  }
}
