import 'package:finance_tracker_mobile/core/error/failures.dart';

/// Base application exception
abstract class AppException implements Exception {

  const AppException(this.message, {this.stackTrace});
  final String message;
  final StackTrace? stackTrace;

  Failure toFailure();

  @override
  String toString() => message;
}

/// ---------------- SERVER ----------------
class ServerException extends AppException {

  const ServerException(
      super.message, {
        this.statusCode,
        this.data,
        super.stackTrace,
      });
  final int? statusCode;
  final dynamic data;

  @override
  Failure toFailure() =>
      ServerFailure(message: message, stackTrace: stackTrace);
}

/// ---------------- VALIDATION ----------------
class ValidationException extends AppException {

  const ValidationException(
      super.message, {
        required this.errors,
        super.stackTrace,
      });
  final Map<String, List<String>> errors;

  @override
  String toString() {
    if (errors.isEmpty) return message;

    final errorMessages = errors.entries
        .map((e) => '${e.key}: ${e.value.join(", ")}')
        .join('\n');

    return '$message\n$errorMessages';
  }

  @override
  Failure toFailure() => ValidationFailure(
    message: message,
    errors: errors,
    stackTrace: stackTrace,
  );
}

/// ---------------- NOT FOUND ----------------
class NotFoundException extends AppException {
  const NotFoundException(super.message, {super.stackTrace});

  @override
  Failure toFailure() =>
      NotFoundFailure(message: message, stackTrace: stackTrace);
}

/// ---------------- AUTH / UNAUTHORIZED ----------------
class UnauthorizedException extends AppException {
  const UnauthorizedException(super.message, {super.stackTrace});

  @override
  Failure toFailure() =>
      AuthenticationFailure(message: message, stackTrace: stackTrace);
}

/// Aliases for compatibility
class AuthenticationException extends UnauthorizedException {
  const AuthenticationException(super.message, {super.stackTrace});
}

class AuthException extends UnauthorizedException {
  const AuthException(super.message, {super.stackTrace});
}

/// ---------------- NETWORK ----------------
class NetworkException extends AppException {
  const NetworkException(super.message, {super.stackTrace});

  @override
  Failure toFailure() =>
      NetworkFailure(message: message, stackTrace: stackTrace);
}

/// ---------------- CACHE ----------------
class CacheException extends AppException {
  const CacheException(super.message, {super.stackTrace});

  @override
  Failure toFailure() =>
      CacheFailure(message: message, stackTrace: stackTrace);
}

/// ---------------- PERMISSION ----------------
class PermissionException extends AppException {
  const PermissionException(super.message, {super.stackTrace});

  @override
  Failure toFailure() =>
      PermissionFailure(message: message, stackTrace: stackTrace);
}

/// ---------------- FORMAT / UNEXPECTED ----------------
/// Renamed to avoid conflict with Dart's FormatException
class AppFormatException extends AppException {
  const AppFormatException(super.message, {super.stackTrace});

  @override
  Failure toFailure() =>
      UnexpectedFailure(message: message, stackTrace: stackTrace);
}