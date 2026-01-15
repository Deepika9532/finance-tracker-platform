import 'dart:convert';
import 'dart:async';
import 'package:flutter/foundation.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:http/http.dart' as http;
import 'package:jwt_decoder/jwt_decoder.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:finance_tracker_mobile/domain/entities/user.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';
import 'package:finance_tracker_mobile/services/biometric_service.dart';
import 'package:finance_tracker_mobile/services/sync_service.dart';

// Define AuthException class since it's used throughout the service
class AuthException implements Exception {
  final String message;
  final String code;

  AuthException(this.message, this.code);

  @override
  String toString() => 'AuthException: $message (Code: $code)';
}

// Create a simple AuthResponse class since it's not in domain layer
class AuthResponse {
  final bool success;
  final String? message;
  final User? user;
  final Exception? error;

  AuthResponse.success({this.user})
    : success = true,
      message = null,
      error = null;

  AuthResponse.failure({this.message, this.error})
    : success = false,
      user = null;

  AuthResponse.error(this.error)
    : success = false,
      message = error?.toString(),
      user = null;
}

class AuthService {
  factory AuthService() => _instance;

  AuthService._create()
    : _httpClient = http.Client(),
      _prefs = null,
      _authStateController = StreamController<AuthState>.broadcast() {
    _initialize();
  }

  // For testing with mock dependencies
  AuthService.test({
    required http.Client httpClient,
    required SharedPreferences prefs,
    required FlutterSecureStorage secureStorage,
  }) : _httpClient = httpClient,
       _prefs = prefs,
       _authStateController = StreamController<AuthState>.broadcast() {
    _initialize();
  }
  static final AuthService _instance = AuthService._create();

  static const String _baseUrl = 'https://api.example.com';
  static const String _tokenKey = 'auth_token';
  static const String _refreshTokenKey = 'refresh_token';
  static const String _userKey = 'user_data';
  static const Duration _tokenRefreshThreshold = Duration(minutes: 5);

  final FlutterSecureStorage _secureStorage = const FlutterSecureStorage();
  final SharedPreferences? _prefs;
  final http.Client _httpClient;
  User? _currentUser;
  String? _accessToken;
  String? _refreshToken;
  Timer? _tokenRefreshTimer;
  StreamController<AuthState>? _authStateController;

  // Events
  final StreamController<AuthEvent> _authEvents =
      StreamController<AuthEvent>.broadcast();

  Future<void> _initialize() async {
    await _loadStoredCredentials();
    if (_accessToken != null && !_isTokenExpired(_accessToken!)) {
      await _loadUserData();
      _startTokenRefreshTimer();
      _authStateController?.add(AuthState.authenticated);
    } else {
      _authStateController?.add(AuthState.unauthenticated);
    }
  }

  // Public API
  Future<AuthResponse> login({
    required String email,
    required String password,
    bool rememberMe = false,
  }) async {
    try {
      final response = await _httpClient.post(
        Uri.parse('$_baseUrl/auth/login'),
        headers: {'Content-Type': 'application/json'},
        body: jsonEncode({'email': email, 'password': password}),
      );

      if (response.statusCode == 200) {
        final data = jsonDecode(response.body);
        await _handleLoginResponse(data, rememberMe);
        return AuthResponse.success(user: _currentUser!);
      } else {
        final error = _parseAuthError(response);
        throw AuthException(error.message, error.code);
      }
    } catch (e) {
      if (e is AuthException) rethrow;
      throw AuthException('Login failed: ${e.toString()}', 'LOGIN_FAILED');
    }
  }

  Future<AuthResponse> loginWithBiometrics() async {
    try {
      final biometricService = BiometricService();
      final isAvailable = await biometricService.isBiometricAvailable();

      if (!isAvailable) {
        throw AuthException(
          'Biometric authentication not available',
          'BIOMETRIC_UNAVAILABLE',
        );
      }

      final authenticated = await biometricService.authenticate(
        reason: 'Authenticate to access your account',
      );

      if (authenticated) {
        await _loadStoredCredentials();
        if (_accessToken != null && !_isTokenExpired(_accessToken!)) {
          await _loadUserData();
          _startTokenRefreshTimer();
          _authStateController?.add(AuthState.authenticated);
          _authEvents.add(BiometricLoginSuccess());
          return AuthResponse.success(user: _currentUser!);
        } else {
          throw AuthException(
            'Stored credentials are invalid',
            'INVALID_CREDENTIALS',
          );
        }
      } else {
        throw AuthException(
          'Biometric authentication failed',
          'BIOMETRIC_FAILED',
        );
      }
    } catch (e) {
      if (e is AuthException) rethrow;
      throw AuthException(
        'Biometric login failed: ${e.toString()}',
        'BIOMETRIC_LOGIN_FAILED',
      );
    }
  }

  Future<AuthResponse> register({
    required String email,
    required String password,
    required String name,
    String? phone,
  }) async {
    try {
      final response = await _httpClient.post(
        Uri.parse('$_baseUrl/auth/register'),
        headers: {'Content-Type': 'application/json'},
        body: jsonEncode({
          'email': email,
          'password': password,
          'name': name,
          'phone': phone,
        }),
      );

      if (response.statusCode == 201) {
        final data = jsonDecode(response.body);
        await _handleLoginResponse(data, true);
        return AuthResponse.success(user: _currentUser!);
      } else {
        final error = _parseAuthError(response);
        throw AuthException(error.message, error.code);
      }
    } catch (e) {
      if (e is AuthException) rethrow;
      throw AuthException(
        'Registration failed: ${e.toString()}',
        'REGISTRATION_FAILED',
      );
    }
  }

  Future<void> logout() async {
    try {
      // Revoke token on server
      if (_accessToken != null) {
        await _httpClient.post(
          Uri.parse('$_baseUrl/auth/logout'),
          headers: _getAuthHeaders(),
        );
      }
    } catch (e) {
      debugPrint('Logout API call failed: $e');
    } finally {
      await _clearStoredCredentials();
      _currentUser = null;
      _accessToken = null;
      _refreshToken = null;
      _stopTokenRefreshTimer();
      _authStateController?.add(AuthState.unauthenticated);
      _authEvents.add(UserLoggedOut());

      // Clear sync data
      final syncService = SyncService();
      await syncService.clearLocalData();
    }
  }

  Future<AuthResponse> refreshToken() async {
    if (_refreshToken == null) {
      throw AuthException('No refresh token available', 'NO_REFRESH_TOKEN');
    }

    try {
      final response = await _httpClient.post(
        Uri.parse('$_baseUrl/auth/refresh'),
        headers: {'Content-Type': 'application/json'},
        body: jsonEncode({'refresh_token': _refreshToken}),
      );

      if (response.statusCode == 200) {
        final data = jsonDecode(response.body);
        _accessToken = data['access_token'];
        _refreshToken = data['refresh_token'] ?? _refreshToken;

        await _secureStorage.write(key: _tokenKey, value: _accessToken);
        await _secureStorage.write(key: _refreshTokenKey, value: _refreshToken);

        _startTokenRefreshTimer();
        _authEvents.add(TokenRefreshed());

        return AuthResponse.success(user: _currentUser!);
      } else {
        await logout();
        throw AuthException('Token refresh failed', 'TOKEN_REFRESH_FAILED');
      }
    } catch (e) {
      await logout();
      throw AuthException(
        'Token refresh failed: ${e.toString()}',
        'TOKEN_REFRESH_FAILED',
      );
    }
  }

  Future<void> forgotPassword(String email) async {
    try {
      final response = await _httpClient.post(
        Uri.parse('$_baseUrl/auth/forgot-password'),
        headers: {'Content-Type': 'application/json'},
        body: jsonEncode({'email': email}),
      );

      if (response.statusCode != 200) {
        final error = _parseAuthError(response);
        throw AuthException(error.message, error.code);
      }
    } catch (e) {
      if (e is AuthException) rethrow;
      throw AuthException(
        'Forgot password failed: ${e.toString()}',
        'FORGOT_PASSWORD_FAILED',
      );
    }
  }

  Future<void> resetPassword({
    required String token,
    required String newPassword,
  }) async {
    try {
      final response = await _httpClient.post(
        Uri.parse('$_baseUrl/auth/reset-password'),
        headers: {'Content-Type': 'application/json'},
        body: jsonEncode({'token': token, 'new_password': newPassword}),
      );

      if (response.statusCode != 200) {
        final error = _parseAuthError(response);
        throw AuthException(error.message, error.code);
      }
    } catch (e) {
      if (e is AuthException) rethrow;
      throw AuthException(
        'Reset password failed: ${e.toString()}',
        'RESET_PASSWORD_FAILED',
      );
    }
  }

  Future<void> changePassword({
    required String currentPassword,
    required String newPassword,
  }) async {
    try {
      final response = await _httpClient.put(
        Uri.parse('$_baseUrl/auth/change-password'),
        headers: _getAuthHeaders(),
        body: jsonEncode({
          'current_password': currentPassword,
          'new_password': newPassword,
        }),
      );

      if (response.statusCode != 200) {
        final error = _parseAuthError(response);
        throw AuthException(error.message, error.code);
      }
    } catch (e) {
      if (e is AuthException) rethrow;
      throw AuthException(
        'Change password failed: ${e.toString()}',
        'CHANGE_PASSWORD_FAILED',
      );
    }
  }

  Future<void> updateProfile(User user) async {
    try {
      final response = await _httpClient.put(
        Uri.parse('$_baseUrl/user/profile'),
        headers: _getAuthHeaders(),
        body: jsonEncode(user.toJson()),
      );

      if (response.statusCode == 200) {
        final data = jsonDecode(response.body);
        _currentUser = User.fromJson(data['user']);
        await _storeUserData(_currentUser!);
        _authEvents.add(ProfileUpdated(user: _currentUser!));
      } else {
        final error = _parseAuthError(response);
        throw AuthException(error.message, error.code);
      }
    } catch (e) {
      if (e is AuthException) rethrow;
      throw AuthException(
        'Profile update failed: ${e.toString()}',
        'PROFILE_UPDATE_FAILED',
      );
    }
  }

  // Getters
  User? get currentUser => _currentUser;
  String? get token => _accessToken;
  bool get isAuthenticated =>
      _accessToken != null && !_isTokenExpired(_accessToken!);

  Stream<AuthState> get authStateChanges =>
      _authStateController?.stream ?? Stream.value(AuthState.unauthenticated);

  Stream<AuthEvent> get authEvents => _authEvents.stream;

  Future<bool> checkAuthStatus() async {
    if (_accessToken == null) {
      return false;
    }

    if (_isTokenExpired(_accessToken!)) {
      try {
        await refreshToken();
        return true;
      } catch (e) {
        return false;
      }
    }

    return true;
  }

  // Headers
  Map<String, String> _getAuthHeaders() {
    return {
      'Content-Type': 'application/json',
      'Authorization': 'Bearer $_accessToken',
    };
  }

  Map<String, String> getAuthHeaders() {
    if (_accessToken == null) {
      return {'Content-Type': 'application/json'};
    }
    return _getAuthHeaders();
  }

  // Private methods
  Future<void> _handleLoginResponse(
    Map<String, dynamic> data,
    bool rememberMe,
  ) async {
    _accessToken = data['access_token'];
    _refreshToken = data['refresh_token'];
    _currentUser = User.fromJson(data['user']);

    await _storeCredentials(rememberMe);
    await _storeUserData(_currentUser!);

    _startTokenRefreshTimer();
    _authStateController?.add(AuthState.authenticated);
    _authEvents.add(UserLoggedIn(user: _currentUser!));

    // Start sync service
    // final syncService = SyncService();
    // await syncService.start(); // TODO: Implement proper sync service start method
  }

  Future<void> _storeCredentials(bool rememberMe) async {
    if (rememberMe) {
      await _secureStorage.write(key: _tokenKey, value: _accessToken);
      await _secureStorage.write(key: _refreshTokenKey, value: _refreshToken);
    }
  }

  Future<void> _storeUserData(User user) async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString(_userKey, jsonEncode(user.toJson()));
  }

  Future<void> _loadStoredCredentials() async {
    _accessToken = await _secureStorage.read(key: _tokenKey);
    _refreshToken = await _secureStorage.read(key: _refreshTokenKey);
  }

  Future<void> _loadUserData() async {
    final prefs = await SharedPreferences.getInstance();
    final userData = prefs.getString(_userKey);

    if (userData != null) {
      try {
        _currentUser = User.fromJson(jsonDecode(userData));
      } catch (e) {
        debugPrint('Failed to load user data: $e');
      }
    }
  }

  Future<void> _clearStoredCredentials() async {
    await _secureStorage.delete(key: _tokenKey);
    await _secureStorage.delete(key: _refreshTokenKey);

    final prefs = await SharedPreferences.getInstance();
    await prefs.remove(_userKey);
  }

  bool _isTokenExpired(String token) {
    try {
      final expiryDate = JwtDecoder.getExpirationDate(token);
      return DateTime.now().isAfter(
        expiryDate.subtract(_tokenRefreshThreshold),
      );
    } catch (e) {
      return true;
    }
  }

  void _startTokenRefreshTimer() {
    _stopTokenRefreshTimer();

    if (_accessToken != null) {
      try {
        final expiryDate = JwtDecoder.getExpirationDate(_accessToken!);
        final refreshTime = expiryDate.subtract(_tokenRefreshThreshold);
        final duration = refreshTime.difference(DateTime.now());

        if (duration.inSeconds > 0) {
          _tokenRefreshTimer = Timer(duration, () async {
            try {
              await refreshToken();
            } catch (e) {
              debugPrint('Auto token refresh failed: $e');
            }
          });
        }
      } catch (e) {
        debugPrint('Failed to start token refresh timer: $e');
      }
    }
  }

  void _stopTokenRefreshTimer() {
    _tokenRefreshTimer?.cancel();
    _tokenRefreshTimer = null;
  }

  AuthError _parseAuthError(http.Response response) {
    try {
      final data = jsonDecode(response.body);
      return AuthError(
        message: data['message'] ?? 'Authentication failed',
        code: data['code'] ?? 'UNKNOWN_ERROR',
      );
    } catch (e) {
      return AuthError(
        message: 'Authentication failed (${response.statusCode})',
        code: 'HTTP_${response.statusCode}',
      );
    }
  }

  // Cleanup
  void dispose() {
    _tokenRefreshTimer?.cancel();
    _authStateController?.close();
    _authEvents.close();
    _httpClient.close();
  }
}

// Models
class AuthError {
  AuthError({required this.message, required this.code});
  final String message;
  final String code;
}

enum AuthState { authenticated, unauthenticated, loading }

abstract class AuthEvent {}

class UserLoggedIn extends AuthEvent {
  UserLoggedIn({required this.user});
  final User user;
}

class UserLoggedOut extends AuthEvent {}

class TokenRefreshed extends AuthEvent {}

class ProfileUpdated extends AuthEvent {
  ProfileUpdated({required this.user});
  final User user;
}

class BiometricLoginSuccess extends AuthEvent {}
