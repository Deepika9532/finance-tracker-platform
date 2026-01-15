import 'package:finance_tracker_mobile/app/config/app_config.dart';
import 'package:flutter/foundation.dart';

/// API configuration class
class ApiConfig {
  factory ApiConfig() => _instance;
  ApiConfig._internal();
  // Singleton instance
  static final ApiConfig _instance = ApiConfig._internal();

  // Base URLs for different environments
  static const String _devBaseUrl = 'https://dev-api.yourapp.com/api/v1';
  static const String _stagingBaseUrl =
      'https://staging-api.yourapp.com/api/v1';
  static const String _prodBaseUrl = 'https://api.yourapp.com/api/v1';

  // Get base URL based on environment
  static String get baseUrl {
    final env = AppConfig().environment;
    switch (env) {
      case Environment.development:
        return _devBaseUrl;
      case Environment.staging:
        return _stagingBaseUrl;
      case Environment.production:
        return _prodBaseUrl;
    }
  }

  // API Version
  static const String apiVersion = 'v1';

  // API Endpoints - Authentication
  static const String login = '/auth/login';
  static const String register = '/auth/register';
  static const String logout = '/auth/logout';
  static const String refreshToken = '/auth/refresh';
  static const String forgotPassword = '/auth/forgot-password';
  static const String resetPassword = '/auth/reset-password';
  static const String verifyEmail = '/auth/verify-email';
  static const String resendVerification = '/auth/resend-verification';
  static const String changePassword = '/auth/change-password';

  // API Endpoints - User
  static const String profile = '/user/profile';
  static const String updateProfile = '/user/profile';
  static const String deleteAccount = '/user/delete';
  static const String uploadAvatar = '/user/avatar';
  static const String users = '/users';
  static String userById(String id) => '/users/$id';

  // API Endpoints - Posts/Content
  static const String posts = '/posts';
  static String postById(String id) => '/posts/$id';
  static const String createPost = '/posts';
  static String updatePost(String id) => '/posts/$id';
  static String deletePost(String id) => '/posts/$id';
  static String likePost(String id) => '/posts/$id/like';
  static String commentPost(String id) => '/posts/$id/comments';

  // API Endpoints - Notifications
  static const String notifications = '/notifications';
  static String markNotificationRead(String id) => '/notifications/$id/read';
  static const String markAllRead = '/notifications/mark-all-read';
  static const String notificationSettings = '/notifications/settings';

  // API Endpoints - Search
  static const String search = '/search';
  static const String searchUsers = '/search/users';
  static const String searchPosts = '/search/posts';

  // API Endpoints - Categories/Tags
  static const String categories = '/categories';
  static String categoryById(String id) => '/categories/$id';
  static const String tags = '/tags';

  // API Endpoints - Comments
  static const String comments = '/comments';
  static String commentById(String id) => '/comments/$id';
  static String updateComment(String id) => '/comments/$id';
  static String deleteComment(String id) => '/comments/$id';

  // API Endpoints - Media/Upload
  static const String uploadImage = '/media/upload/image';
  static const String uploadVideo = '/media/upload/video';
  static const String uploadFile = '/media/upload/file';
  static String deleteMedia(String id) => '/media/$id';

  // API Endpoints - Settings
  static const String settings = '/settings';
  static const String appSettings = '/settings/app';
  static const String privacySettings = '/settings/privacy';
  static const String notificationPreferences = '/settings/notifications';

  // API Endpoints - Analytics
  static const String analytics = '/analytics';
  static const String pageViews = '/analytics/page-views';
  static const String userActivity = '/analytics/user-activity';

  // HTTP Headers
  static const String contentType = 'Content-Type';
  static const String authorization = 'Authorization';
  static const String accept = 'Accept';
  static const String acceptLanguage = 'Accept-Language';
  static const String userAgent = 'User-Agent';

  // Header Values
  static const String applicationJson = 'application/json';
  static const String multipartFormData = 'multipart/form-data';
  static const String applicationFormUrlEncoded =
      'application/x-www-form-urlencoded';

  // HTTP Status Codes
  static const int statusOk = 200;
  static const int statusCreated = 201;
  static const int statusAccepted = 202;
  static const int statusNoContent = 204;
  static const int statusBadRequest = 400;
  static const int statusUnauthorized = 401;
  static const int statusForbidden = 403;
  static const int statusNotFound = 404;
  static const int statusConflict = 409;
  static const int statusUnprocessableEntity = 422;
  static const int statusTooManyRequests = 429;
  static const int statusInternalServerError = 500;
  static const int statusServiceUnavailable = 503;

  // Request Types
  static const String get = 'GET';
  static const String post = 'POST';
  static const String put = 'PUT';
  static const String patch = 'PATCH';
  static const String delete = 'DELETE';

  // Timeout Configuration
  static const Duration connectTimeout = Duration(seconds: 30);
  static const Duration receiveTimeout = Duration(seconds: 30);
  static const Duration sendTimeout = Duration(seconds: 30);

  // Retry Configuration
  static const int maxRetries = 3;
  static const Duration retryDelay = Duration(seconds: 2);

  // Pagination
  static const String pageParam = 'page';
  static const String limitParam = 'limit';
  static const String sortParam = 'sort';
  static const String orderParam = 'order';
  static const int defaultPageSize = 20;
  static const int maxPageSize = 100;

  // Query Parameters
  static const String searchQuery = 'q';
  static const String filterParam = 'filter';
  static const String includeParam = 'include';

  // Error Messages
  static const String networkError =
      'Network error. Please check your connection.';
  static const String timeoutError = 'Request timeout. Please try again.';
  static const String serverError = 'Server error. Please try again later.';
  static const String unauthorizedError = 'Unauthorized. Please login again.';
  static const String notFoundError = 'Resource not found.';
  static const String badRequestError =
      'Invalid request. Please check your input.';
  static const String unknownError = 'An unknown error occurred.';

  // Success Messages
  static const String loginSuccess = 'Login successful';
  static const String registerSuccess = 'Registration successful';
  static const String updateSuccess = 'Updated successfully';
  static const String deleteSuccess = 'Deleted successfully';
  static const String uploadSuccess = 'Upload successful';

  /// Get default headers
  static Map<String, String> getDefaultHeaders({String? token}) {
    final headers = <String, String>{
      contentType: applicationJson,
      accept: applicationJson,
      acceptLanguage: AppConfig.defaultLanguage,
    };

    if (token != null && token.isNotEmpty) {
      headers[authorization] = 'Bearer $token';
    }

    return headers;
  }

  /// Get multipart headers
  static Map<String, String> getMultipartHeaders({String? token}) {
    final headers = <String, String>{
      contentType: multipartFormData,
      accept: applicationJson,
    };

    if (token != null && token.isNotEmpty) {
      headers[authorization] = 'Bearer $token';
    }

    return headers;
  }

  /// Build full URL
  static String buildUrl(String endpoint, {Map<String, dynamic>? queryParams}) {
    final uri = Uri.parse('$baseUrl$endpoint');

    if (queryParams != null && queryParams.isNotEmpty) {
      return uri
          .replace(
            queryParameters: queryParams.map(
              (key, value) => MapEntry(key, value.toString()),
            ),
          )
          .toString();
    }

    return uri.toString();
  }

  /// Build pagination URL
  static String buildPaginationUrl(
    String endpoint, {
    int page = 1,
    int limit = defaultPageSize,
    String? sort,
    String? order,
  }) {
    final queryParams = <String, dynamic>{pageParam: page, limitParam: limit};

    if (sort != null) queryParams[sortParam] = sort;
    if (order != null) queryParams[orderParam] = order;

    return buildUrl(endpoint, queryParams: queryParams);
  }

  /// Get error message from status code
  static String getErrorMessage(int statusCode) {
    switch (statusCode) {
      case statusBadRequest:
        return badRequestError;
      case statusUnauthorized:
        return unauthorizedError;
      case statusForbidden:
        return 'Access forbidden';
      case statusNotFound:
        return notFoundError;
      case statusConflict:
        return 'Conflict occurred';
      case statusUnprocessableEntity:
        return 'Validation failed';
      case statusTooManyRequests:
        return 'Too many requests. Please try again later';
      case statusInternalServerError:
        return serverError;
      case statusServiceUnavailable:
        return 'Service unavailable';
      default:
        return unknownError;
    }
  }

  /// Check if status code is successful
  static bool isSuccessful(int statusCode) {
    return statusCode >= 200 && statusCode < 300;
  }

  /// Print API configuration
  static void printConfig() {
    if (kDebugMode) {
      print('═══════════════════════════════════════');
      print('          API CONFIGURATION            ');
      print('═══════════════════════════════════════');
      print('Environment: ${AppConfig().environment.name}');
      print('Base URL: $baseUrl');
      print('API Version: $apiVersion');
      print('Connect Timeout: ${connectTimeout.inSeconds}s');
      print('Receive Timeout: ${receiveTimeout.inSeconds}s');
      print('Max Retries: $maxRetries');
      print('═══════════════════════════════════════');
    }
  }
}
