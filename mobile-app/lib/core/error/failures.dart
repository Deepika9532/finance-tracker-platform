import 'package:equatable/equatable.dart';

/// Base Failure class used across Domain & Presentation layers
abstract class Failure extends Equatable {
  const Failure({
    required this.message,
    this.stackTrace,
  });

  final String message;
  final StackTrace? stackTrace;

  @override
  List<Object?> get props => [message, stackTrace];

  @override
  String toString() => message;
}

// =========================
// API / Server related errors
// =========================

/// Server errors (5xx)
class ServerFailure extends Failure {
  const ServerFailure({
    required super.message,
    super.stackTrace,
  });
}

/// No internet / timeout / socket issues
class NetworkFailure extends Failure {
  const NetworkFailure({
    required super.message,
    super.stackTrace,
  });
}

// =========================
// Authentication & Authorization
// =========================

/// Login / auth errors (invalid credentials, token expired, etc.)
class AuthenticationFailure extends Failure {
  const AuthenticationFailure({
    required super.message,
    super.stackTrace,
  });
}

/// Invalid credentials (email/password mismatch)
class InvalidCredentialsFailure extends Failure {
  const InvalidCredentialsFailure({
    required super.message,
    super.stackTrace,
  });
}

/// User is authenticated but not authorized for the action
class UnauthorizedFailure extends Failure {
  const UnauthorizedFailure({
    required super.message,
    super.stackTrace,
  });
}

/// Permission denied (roles, access control)
class PermissionFailure extends Failure {
  const PermissionFailure({
    required super.message,
    super.stackTrace,
  });
}

// =========================
// Data & Storage errors
// =========================

/// Database errors (SQL, constraints, etc.)
class DatabaseFailure extends Failure {
  const DatabaseFailure({
    required super.message,
    super.stackTrace,
  });
}

/// Local cache / database errors
class CacheFailure extends Failure {
  const CacheFailure({
    required super.message,
    super.stackTrace,
  });
}

// =========================
// Resource & Business Logic
// =========================

/// Resource not found (404)
class NotFoundFailure extends Failure {
  const NotFoundFailure({
    required super.message,
    super.stackTrace,
  });
}

/// Resource already exists (409)
class AlreadyExistsFailure extends Failure {
  const AlreadyExistsFailure({
    required super.message,
    super.stackTrace,
  });
}

// =========================
// Validation errors
// =========================

/// Validation errors (form / API validation)
class ValidationFailure extends Failure {
  const ValidationFailure({
    required super.message,
    this.errors,
    super.stackTrace,
  });

  /// Create a ValidationFailure from a single error message
  factory ValidationFailure.single(String message) {
    return ValidationFailure(message: message);
  }

  /// Create a ValidationFailure from field-specific errors
  factory ValidationFailure.withErrors(
    Map<String, List<String>> errors, {
    String message = 'Validation failed',
  }) {
    return ValidationFailure(message: message, errors: errors);
  }

  final Map<String, List<String>>? errors;

  @override
  List<Object?> get props => [message, errors, stackTrace];
}

// =========================
// Budget & Finance specific failures
// =========================

/// Budget periods overlapping
class BudgetOverlapFailure extends Failure {
  const BudgetOverlapFailure({
    required super.message,
    super.stackTrace,
  });
}

/// Budget amount exceeded
class BudgetExceededFailure extends Failure {
  const BudgetExceededFailure({
    required super.message,
    super.stackTrace,
  });
}

/// Transaction validation errors (amount negative, invalid date, etc.)
class TransactionValidationFailure extends Failure {
  const TransactionValidationFailure({
    required super.message,
    super.stackTrace,
  });
}

/// Currency conversion errors
class CurrencyConversionFailure extends Failure {
  const CurrencyConversionFailure({
    required super.message,
    super.stackTrace,
  });
}

/// Insufficient funds for transaction
class InsufficientFundsFailure extends Failure {
  const InsufficientFundsFailure({
    required super.message,
    super.stackTrace,
  });
}

// =========================
// Platform & External Services
// =========================

/// Camera/Gallery permission errors
class MediaPermissionFailure extends Failure {
  const MediaPermissionFailure({
    required super.message,
    super.stackTrace,
  });
}

/// File upload/download errors
class FileOperationFailure extends Failure {
  const FileOperationFailure({
    required super.message,
    super.stackTrace,
  });
}

/// Third-party API/service errors
class ExternalServiceFailure extends Failure {
  const ExternalServiceFailure({
    required super.message,
    required this.serviceName,
    super.stackTrace,
  });

  final String serviceName;

  @override
  List<Object?> get props => [message, serviceName, stackTrace];
}

// =========================
// Generic & Unknown errors
// =========================

/// Fallback for unknown/unexpected errors
class UnexpectedFailure extends Failure {
  const UnexpectedFailure({
    required super.message,
    super.stackTrace,
  });
}

/// Feature not implemented yet
class NotImplementedFailure extends Failure {
  const NotImplementedFailure({
    String? message,
    super.stackTrace,
  }) : super(message: message ?? 'This feature is not implemented yet');
}

/// Platform-specific failures
class PlatformFailure extends Failure {
  const PlatformFailure({
    required super.message,
    super.stackTrace,
  });
}

// =========================
// Utility extensions
// =========================

extension FailureExtensions on Failure {
  /// Check if failure is related to network/connectivity
  bool get isNetworkError => this is NetworkFailure;

  /// Check if failure is related to authentication
  bool get isAuthError =>
      this is AuthenticationFailure ||
      this is InvalidCredentialsFailure ||
      this is UnauthorizedFailure;

  /// Check if failure is a validation error
  bool get isValidationError => this is ValidationFailure;

  /// Check if failure is a server error
  bool get isServerError => this is ServerFailure;

  /// Check if failure is a data storage error
  bool get isStorageError =>
      this is DatabaseFailure ||
      this is CacheFailure ||
      this is FileOperationFailure;

  /// Convert to user-friendly message (could be localized)
  String toUserFriendlyMessage() {
    if (this is NetworkFailure) {
      return 'Please check your internet connection and try again.';
    }

    if (this is ServerFailure) {
      return 'Server error. Please try again later.';
    }

    if (this is AuthenticationFailure || this is UnauthorizedFailure) {
      return 'Please log in again to continue.';
    }

    // Return the original message for other failures
    return message;
  }
}

/// Utility class for creating common failure messages
class FailureMessages {
  static const networkError = 'Network error. Please check your connection.';
  static const serverError = 'Server error. Please try again later.';
  static const unauthorized = 'You are not authorized to perform this action.';
  static const notFound = 'The requested resource was not found.';
  static const validationFailed = 'Please check your input and try again.';
  static const unexpectedError = 'An unexpected error occurred.';

  static String fieldRequired(String fieldName) => '$fieldName is required.';

  static String fieldInvalid(String fieldName) =>
      'Please enter a valid $fieldName.';
}
