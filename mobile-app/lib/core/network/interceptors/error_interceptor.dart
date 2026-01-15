import 'dart:io';

import 'package:dio/dio.dart';
import 'package:flutter/foundation.dart';

class ErrorInterceptor extends Interceptor {
  @override
  void onError(DioException err, ErrorInterceptorHandler handler) {
    final apiError = _handleError(err);

    if (kDebugMode) {
      debugPrint('🔴 API Error: ${apiError.message}');
      debugPrint('   Status Code: ${apiError.statusCode}');
      debugPrint('   Error Type: ${apiError.errorType}');
    }

    // Create a new DioException with custom error message
    final customError = DioException(
      requestOptions: err.requestOptions,
      response: err.response,
      type: err.type,
      error: apiError,
      message: apiError.message,
    );

    return handler.next(customError);
  }

  ApiError _handleError(DioException error) {
    switch (error.type) {
      case DioExceptionType.connectionTimeout:
        return ApiError(
          message: 'Connection timeout. Please check your internet connection.',
          statusCode: 0,
          errorType: ErrorType.connectionTimeout,
        );

      case DioExceptionType.sendTimeout:
        return ApiError(
          message: 'Request timeout. Please try again.',
          statusCode: 0,
          errorType: ErrorType.sendTimeout,
        );

      case DioExceptionType.receiveTimeout:
        return ApiError(
          message: 'Server response timeout. Please try again.',
          statusCode: 0,
          errorType: ErrorType.receiveTimeout,
        );

      case DioExceptionType.badResponse:
        return _handleResponseError(error.response);

      case DioExceptionType.cancel:
        return ApiError(
          message: 'Request was cancelled.',
          statusCode: 0,
          errorType: ErrorType.cancel,
        );

      case DioExceptionType.connectionError:
        return _handleConnectionError(error.error);

      case DioExceptionType.badCertificate:
        return ApiError(
          message: 'Certificate verification failed.',
          statusCode: 0,
          errorType: ErrorType.badCertificate,
        );

      case DioExceptionType.unknown:
      default:
        return _handleUnknownError(error.error);
    }
  }

  ApiError _handleResponseError(Response? response) {
    final statusCode = response?.statusCode ?? 0;
    String message;
    ErrorType errorType;

    switch (statusCode) {
      case 400:
        message = _extractErrorMessage(response?.data) ?? 'Bad request.';
        errorType = ErrorType.badRequest;
        break;

      case 401:
        message = 'Unauthorized. Please login again.';
        errorType = ErrorType.unauthorized;
        break;

      case 403:
        message = 'Access forbidden. You don\'t have permission.';
        errorType = ErrorType.forbidden;
        break;

      case 404:
        message = 'Resource not found.';
        errorType = ErrorType.notFound;
        break;

      case 408:
        message = 'Request timeout. Please try again.';
        errorType = ErrorType.requestTimeout;
        break;

      case 409:
        message = _extractErrorMessage(response?.data) ?? 'Conflict occurred.';
        errorType = ErrorType.conflict;
        break;

      case 422:
        message = _extractErrorMessage(response?.data) ??
            'Validation error. Please check your input.';
        errorType = ErrorType.validationError;
        break;

      case 429:
        message = 'Too many requests. Please try again later.';
        errorType = ErrorType.tooManyRequests;
        break;

      case 500:
        message = 'Internal server error. Please try again later.';
        errorType = ErrorType.internalServerError;
        break;

      case 502:
        message = 'Bad gateway. Please try again later.';
        errorType = ErrorType.badGateway;
        break;

      case 503:
        message = 'Service unavailable. Please try again later.';
        errorType = ErrorType.serviceUnavailable;
        break;

      case 504:
        message = 'Gateway timeout. Please try again.';
        errorType = ErrorType.gatewayTimeout;
        break;

      default:
        message = _extractErrorMessage(response?.data) ??
            'An error occurred. Please try again.';
        errorType = ErrorType.unknown;
    }

    return ApiError(
      message: message,
      statusCode: statusCode,
      errorType: errorType,
      data: response?.data,
    );
  }

  ApiError _handleConnectionError(Object? error) {
    if (error is SocketException) {
      return ApiError(
        message: 'No internet connection. Please check your network.',
        statusCode: 0,
        errorType: ErrorType.noInternetConnection,
      );
    }

    return ApiError(
      message: 'Connection failed. Please check your internet.',
      statusCode: 0,
      errorType: ErrorType.connectionError,
    );
  }

  ApiError _handleUnknownError(Object? error) {
    if (error is SocketException) {
      return ApiError(
        message: 'No internet connection. Please check your network.',
        statusCode: 0,
        errorType: ErrorType.noInternetConnection,
      );
    }

    return ApiError(
      message:
          'An unexpected error occurred: ${error?.toString() ?? 'Unknown'}',
      statusCode: 0,
      errorType: ErrorType.unknown,
    );
  }

  String? _extractErrorMessage(dynamic data) {
    try {
      if (data == null) return null;

      if (data is Map<String, dynamic>) {
        // Try common error message keys
        if (data.containsKey('message')) {
          return data['message']?.toString();
        }
        if (data.containsKey('error')) {
          final error = data['error'];
          if (error is String) return error;
          if (error is Map && error.containsKey('message')) {
            return error['message']?.toString();
          }
        }
        if (data.containsKey('errors')) {
          final errors = data['errors'];
          if (errors is List && errors.isNotEmpty) {
            return errors.first.toString();
          }
          if (errors is Map) {
            final firstError = errors.values.first;
            if (firstError is List && firstError.isNotEmpty) {
              return firstError.first.toString();
            }
          }
        }
      }

      if (data is String) {
        return data;
      }

      return null;
    } catch (e) {
      debugPrint('Error extracting error message: $e');
      return null;
    }
  }
}

/// Custom API Error class
class ApiError {
  ApiError({
    required this.message,
    required this.statusCode,
    required this.errorType,
    this.data,
  });

  final String message;
  final int statusCode;
  final ErrorType errorType;
  final dynamic data;

  @override
  String toString() {
    return 'ApiError(message: $message, statusCode: $statusCode, errorType: $errorType)';
  }

  /// Check if error is related to authentication
  bool get isAuthError {
    return errorType == ErrorType.unauthorized ||
        errorType == ErrorType.forbidden;
  }

  /// Check if error is related to network
  bool get isNetworkError {
    return errorType == ErrorType.connectionTimeout ||
        errorType == ErrorType.connectionError ||
        errorType == ErrorType.noInternetConnection;
  }

  /// Check if error is related to server
  bool get isServerError {
    return errorType == ErrorType.internalServerError ||
        errorType == ErrorType.badGateway ||
        errorType == ErrorType.serviceUnavailable ||
        errorType == ErrorType.gatewayTimeout;
  }

  /// Check if error is retryable
  bool get isRetryable {
    return isNetworkError ||
        errorType == ErrorType.requestTimeout ||
        errorType == ErrorType.gatewayTimeout ||
        errorType == ErrorType.serviceUnavailable;
  }
}

/// Error type enum
enum ErrorType {
  // Network errors
  connectionTimeout,
  sendTimeout,
  receiveTimeout,
  connectionError,
  noInternetConnection,
  badCertificate,
  cancel,

  // Client errors (4xx)
  badRequest,
  unauthorized,
  forbidden,
  notFound,
  requestTimeout,
  conflict,
  validationError,
  tooManyRequests,

  // Server errors (5xx)
  internalServerError,
  badGateway,
  serviceUnavailable,
  gatewayTimeout,

  // Other
  unknown,
}

/// Extension for ErrorType
extension ErrorTypeExtension on ErrorType {
  String get description {
    switch (this) {
      case ErrorType.connectionTimeout:
        return 'Connection Timeout';
      case ErrorType.sendTimeout:
        return 'Send Timeout';
      case ErrorType.receiveTimeout:
        return 'Receive Timeout';
      case ErrorType.connectionError:
        return 'Connection Error';
      case ErrorType.noInternetConnection:
        return 'No Internet Connection';
      case ErrorType.badCertificate:
        return 'Bad Certificate';
      case ErrorType.cancel:
        return 'Request Cancelled';
      case ErrorType.badRequest:
        return 'Bad Request';
      case ErrorType.unauthorized:
        return 'Unauthorized';
      case ErrorType.forbidden:
        return 'Forbidden';
      case ErrorType.notFound:
        return 'Not Found';
      case ErrorType.requestTimeout:
        return 'Request Timeout';
      case ErrorType.conflict:
        return 'Conflict';
      case ErrorType.validationError:
        return 'Validation Error';
      case ErrorType.tooManyRequests:
        return 'Too Many Requests';
      case ErrorType.internalServerError:
        return 'Internal Server Error';
      case ErrorType.badGateway:
        return 'Bad Gateway';
      case ErrorType.serviceUnavailable:
        return 'Service Unavailable';
      case ErrorType.gatewayTimeout:
        return 'Gateway Timeout';
      case ErrorType.unknown:
        return 'Unknown Error';
    }
  }

  bool get isClientError {
    return [
      ErrorType.badRequest,
      ErrorType.unauthorized,
      ErrorType.forbidden,
      ErrorType.notFound,
      ErrorType.requestTimeout,
      ErrorType.conflict,
      ErrorType.validationError,
      ErrorType.tooManyRequests,
    ].contains(this);
  }

  bool get isServerError {
    return [
      ErrorType.internalServerError,
      ErrorType.badGateway,
      ErrorType.serviceUnavailable,
      ErrorType.gatewayTimeout,
    ].contains(this);
  }
}
