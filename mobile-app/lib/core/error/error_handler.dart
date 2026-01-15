import 'dart:async';
import 'dart:io';

import 'package:dio/dio.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';

/// Converts Exceptions into Failures
class ErrorHandler {
  static Failure handle(dynamic error, [StackTrace? stackTrace]) {
    /// ---------------- DIO ERRORS ----------------
    if (error is DioException) {
      final response = error.response;
      final statusCode = response?.statusCode;

      switch (error.type) {
        case DioExceptionType.connectionTimeout:
        case DioExceptionType.sendTimeout:
        case DioExceptionType.receiveTimeout:
        case DioExceptionType.connectionError:
          return NetworkFailure(
            message: 'No internet connection',
            stackTrace: stackTrace,
          );

        case DioExceptionType.badResponse:
          return _handleHttpError(
            statusCode,
            response?.data,
            stackTrace,
          );

        default:
          return ServerFailure(
            message: 'Something went wrong',
            stackTrace: stackTrace,
          );
      }
    }

    /// ---------------- SOCKET / TIMEOUT ----------------
    if (error is SocketException) {
      return NetworkFailure(
        message: 'No internet connection',
        stackTrace: stackTrace,
      );
    }

    if (error is TimeoutException) {
      return NetworkFailure(
        message: 'Request timeout',
        stackTrace: stackTrace,
      );
    }

    /// ---------------- FALLBACK ----------------
    return UnexpectedFailure(
      message: error.toString(),
      stackTrace: stackTrace,
    );
  }

  /// Handles HTTP status codes
  static Failure _handleHttpError(
    int? statusCode,
    dynamic data,
    StackTrace? stackTrace,
  ) {
    final message = _extractMessage(data);

    switch (statusCode) {
      case 400:
        return ValidationFailure(
          message: message ?? 'Invalid request',
          errors: _extractValidationErrors(data),
          stackTrace: stackTrace,
        );

      case 401:
        return AuthenticationFailure(
          message: message ?? 'Authentication failed',
          stackTrace: stackTrace,
        );

      case 403:
        return PermissionFailure(
          message: message ?? 'Permission denied',
          stackTrace: stackTrace,
        );

      case 404:
        return NotFoundFailure(
          message: message ?? 'Resource not found',
          stackTrace: stackTrace,
        );

      case 500:
      default:
        return ServerFailure(
          message: message ?? 'Server error',
          stackTrace: stackTrace,
        );
    }
  }

  /// Extracts message from API response
  static String? _extractMessage(dynamic data) {
    if (data is Map<String, dynamic>) {
      return data['message']?.toString();
    }
    return null;
  }

  /// Extracts validation errors from API response
  static Map<String, List<String>>? _extractValidationErrors(dynamic data) {
    if (data is Map<String, dynamic> && data['errors'] is Map) {
      final errors = <String, List<String>>{};
      (data['errors'] as Map).forEach((key, value) {
        errors[key.toString()] = List<String>.from(value);
      });
      return errors;
    }
    return null;
  }

  /// Alias for handle method for compatibility
  static Failure handleException(dynamic error, [StackTrace? stackTrace]) {
    return handle(error, stackTrace);
  }

  /// Simple logging method (you might want to replace this with a proper logger)
  static void logError(dynamic error) {
    print('Error: $error');
  }
}
