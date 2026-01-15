import 'package:dio/dio.dart';
import 'package:flutter/foundation.dart';
import 'package:shared_preferences/shared_preferences.dart';

class AuthInterceptor extends Interceptor {
  static const String _accessTokenKey = 'access_token';
  static const String _refreshTokenKey = 'refresh_token';

  @override
  void onRequest(
    RequestOptions options,
    RequestInterceptorHandler handler,
  ) async {
    // Skip auth for login/register endpoints
    if (_shouldSkipAuth(options.path)) {
      return handler.next(options);
    }

    try {
      // Get access token from storage
      final accessToken = await _getAccessToken();

      if (accessToken != null && accessToken.isNotEmpty) {
        // Add bearer token to headers
        options.headers['Authorization'] = 'Bearer $accessToken';
        debugPrint('🔐 Auth token added to request: ${options.path}');
      } else {
        debugPrint('⚠️ No access token available for: ${options.path}');
      }

      return handler.next(options);
    } catch (e) {
      debugPrint('❌ Error in AuthInterceptor.onRequest: $e');
      return handler.next(options);
    }
  }

  @override
  void onError(DioException err, ErrorInterceptorHandler handler) async {
    // Handle 401 Unauthorized errors
    if (err.response?.statusCode == 401) {
      debugPrint('🔄 Received 401, attempting token refresh...');

      try {
        // Attempt to refresh the token
        final newAccessToken = await _refreshToken();

        if (newAccessToken != null) {
          // Retry the original request with new token
          final options = err.requestOptions;
          options.headers['Authorization'] = 'Bearer $newAccessToken';

          debugPrint('✅ Token refreshed, retrying request: ${options.path}');

          // Create a new Dio instance to avoid interceptor loops
          final dio = Dio();
          final response = await dio.fetch(options);

          return handler.resolve(response);
        } else {
          debugPrint('❌ Token refresh failed, logging out user');
          await _clearTokens();
          return handler.next(err);
        }
      } catch (e) {
        debugPrint('❌ Error refreshing token: $e');
        await _clearTokens();
        return handler.next(err);
      }
    }

    return handler.next(err);
  }

  /// Check if the request path should skip authentication
  bool _shouldSkipAuth(String path) {
    final skipPaths = [
      '/auth/login',
      '/auth/register',
      '/auth/refresh',
      '/auth/forgot-password',
      '/auth/reset-password',
      '/auth/verify-email',
    ];

    return skipPaths.any((skipPath) => path.contains(skipPath));
  }

  /// Get access token from storage
  Future<String?> _getAccessToken() async {
    try {
      final prefs = await SharedPreferences.getInstance();
      return prefs.getString(_accessTokenKey);
    } catch (e) {
      debugPrint('Error getting access token: $e');
      return null;
    }
  }

  /// Get refresh token from storage
  Future<String?> _getRefreshToken() async {
    try {
      final prefs = await SharedPreferences.getInstance();
      return prefs.getString(_refreshTokenKey);
    } catch (e) {
      debugPrint('Error getting refresh token: $e');
      return null;
    }
  }

  /// Save access token to storage
  static Future<bool> saveAccessToken(String token) async {
    try {
      final prefs = await SharedPreferences.getInstance();
      return await prefs.setString(_accessTokenKey, token);
    } catch (e) {
      debugPrint('Error saving access token: $e');
      return false;
    }
  }

  /// Save refresh token to storage
  static Future<bool> saveRefreshToken(String token) async {
    try {
      final prefs = await SharedPreferences.getInstance();
      return await prefs.setString(_refreshTokenKey, token);
    } catch (e) {
      debugPrint('Error saving refresh token: $e');
      return false;
    }
  }

  /// Save both tokens
  static Future<bool> saveTokens({
    required String accessToken,
    required String refreshToken,
  }) async {
    try {
      final accessSaved = await saveAccessToken(accessToken);
      final refreshSaved = await saveRefreshToken(refreshToken);
      return accessSaved && refreshSaved;
    } catch (e) {
      debugPrint('Error saving tokens: $e');
      return false;
    }
  }

  /// Refresh the access token using refresh token
  Future<String?> _refreshToken() async {
    try {
      final refreshToken = await _getRefreshToken();

      if (refreshToken == null || refreshToken.isEmpty) {
        debugPrint('No refresh token available');
        return null;
      }

      // Make refresh token request
      final dio = Dio();
      final response = await dio.post(
        '/auth/refresh', // Update with your actual refresh endpoint
        data: {'refresh_token': refreshToken},
      );

      if (response.statusCode == 200 && response.data != null) {
        final newAccessToken = response.data['access_token'] as String?;
        final newRefreshToken = response.data['refresh_token'] as String?;

        if (newAccessToken != null) {
          await saveAccessToken(newAccessToken);

          if (newRefreshToken != null) {
            await saveRefreshToken(newRefreshToken);
          }

          return newAccessToken;
        }
      }

      return null;
    } catch (e) {
      debugPrint('Error in _refreshToken: $e');
      return null;
    }
  }

  /// Clear all tokens from storage
  Future<void> _clearTokens() async {
    try {
      final prefs = await SharedPreferences.getInstance();
      await prefs.remove(_accessTokenKey);
      await prefs.remove(_refreshTokenKey);
      debugPrint('🗑️ Tokens cleared from storage');
    } catch (e) {
      debugPrint('Error clearing tokens: $e');
    }
  }

  /// Public method to clear tokens (for logout)
  static Future<void> clearTokens() async {
    try {
      final prefs = await SharedPreferences.getInstance();
      await prefs.remove(_accessTokenKey);
      await prefs.remove(_refreshTokenKey);
      debugPrint('🗑️ Tokens cleared from storage');
    } catch (e) {
      debugPrint('Error clearing tokens: $e');
    }
  }

  /// Check if user has valid token
  static Future<bool> hasValidToken() async {
    try {
      final prefs = await SharedPreferences.getInstance();
      final token = prefs.getString(_accessTokenKey);
      return token != null && token.isNotEmpty;
    } catch (e) {
      debugPrint('Error checking token: $e');
      return false;
    }
  }
}
