import 'dart:async';

/// Base failure class for representing failures in the domain layer
abstract class Failure {
  final String message;
  final String code;
  final Map<String, dynamic>? details;
  final StackTrace? stackTrace;

  const Failure({
    required this.message,
    required this.code,
    this.details,
    this.stackTrace,
  });

  @override
  String toString() {
    return '$runtimeType(code: $code, message: $message)';
  }

  /// Convert to map for serialization
  Map<String, dynamic> toJson() {
    return {
      'type': runtimeType.toString(),
      'code': code,
      'message': message,
      'details': details,
      'stackTrace': stackTrace?.toString(),
    };
  }

  @override
  bool operator ==(Object other) {
    if (identical(this, other)) return true;

    return other is Failure &&
        other.message == message &&
        other.code == code &&
        other.runtimeType == runtimeType;
  }

  @override
  int get hashCode => message.hashCode ^ code.hashCode ^ runtimeType.hashCode;
}

// ===========================================================================
// NETWORK FAILURES
// ===========================================================================

/// Network-related failures
class NetworkFailure extends Failure {
  final int? statusCode;
  final String? url;
  final String? method;

  const NetworkFailure({
    required super.message,
    required super.code,
    this.statusCode,
    this.url,
    this.method,
    super.details,
    super.stackTrace,
  });

  factory NetworkFailure.connectionError({
    String? url,
    String? method,
    StackTrace? stackTrace,
  }) {
    return NetworkFailure(
      message: 'Unable to connect to the server.',
      code: 'network_connection_error',
      statusCode: null,
      url: url,
      method: method,
      details: {'url': url, 'method': method},
      stackTrace: stackTrace,
    );
  }

  factory NetworkFailure.timeout({
    String? url,
    String? method,
    Duration? timeout,
    StackTrace? stackTrace,
  }) {
    return NetworkFailure(
      message: 'Request timed out.',
      code: 'network_timeout',
      statusCode: null,
      url: url,
      method: method,
      details: {
        'url': url,
        'method': method,
        'timeout': timeout?.inSeconds,
      },
      stackTrace: stackTrace,
    );
  }

  factory NetworkFailure.serverError({
    required int statusCode,
    String? url,
    String? method,
    String? serverMessage,
    StackTrace? stackTrace,
  }) {
    return NetworkFailure(
      message: serverMessage ?? 'Server error occurred.',
      code: 'network_server_error',
      statusCode: statusCode,
      url: url,
      method: method,
      details: {
        'url': url,
        'method': method,
        'statusCode': statusCode,
        'serverMessage': serverMessage,
      },
      stackTrace: stackTrace,
    );
  }

  factory NetworkFailure.clientError({
    required int statusCode,
    String? url,
    String? method,
    String? clientMessage,
    StackTrace? stackTrace,
  }) {
    return NetworkFailure(
      message: clientMessage ?? 'Invalid request.',
      code: 'network_client_error',
      statusCode: statusCode,
      url: url,
      method: method,
      details: {
        'url': url,
        'method': method,
        'statusCode': statusCode,
        'clientMessage': clientMessage,
      },
      stackTrace: stackTrace,
    );
  }

  factory NetworkFailure.unauthorized({
    String? url,
    String? method,
    StackTrace? stackTrace,
  }) {
    return NetworkFailure(
      message: 'Authentication required.',
      code: 'network_unauthorized',
      statusCode: 401,
      url: url,
      method: method,
      details: {'url': url, 'method': method},
      stackTrace: stackTrace,
    );
  }

  factory NetworkFailure.forbidden({
    String? url,
    String? method,
    StackTrace? stackTrace,
  }) {
    return NetworkFailure(
      message: 'Permission denied.',
      code: 'network_forbidden',
      statusCode: 403,
      url: url,
      method: method,
      details: {'url': url, 'method': method},
      stackTrace: stackTrace,
    );
  }

  factory NetworkFailure.notFound({
    String? url,
    String? method,
    StackTrace? stackTrace,
  }) {
    return NetworkFailure(
      message: 'Resource not found.',
      code: 'network_not_found',
      statusCode: 404,
      url: url,
      method: method,
      details: {'url': url, 'method': method},
      stackTrace: stackTrace,
    );
  }

  factory NetworkFailure.rateLimit({
    String? url,
    String? method,
    Duration? retryAfter,
    StackTrace? stackTrace,
  }) {
    return NetworkFailure(
      message: 'Rate limit exceeded.',
      code: 'network_rate_limit',
      statusCode: 429,
      url: url,
      method: method,
      details: {
        'url': url,
        'method': method,
        'retryAfter': retryAfter?.inSeconds,
      },
      stackTrace: stackTrace,
    );
  }
}

// ===========================================================================
// CACHE FAILURES
// ===========================================================================

/// Cache-related failures
class CacheFailure extends Failure {
  final String? key;
  final String? operation;

  const CacheFailure({
    required super.message,
    required super.code,
    this.key,
    this.operation,
    super.details,
    super.stackTrace,
  });

  factory CacheFailure.notFound({
    required String key,
    String? operation,
    StackTrace? stackTrace,
  }) {
    return CacheFailure(
      message: 'Cache entry not found for key: $key',
      code: 'cache_not_found',
      key: key,
      operation: operation,
      details: {'key': key, 'operation': operation},
      stackTrace: stackTrace,
    );
  }

  factory CacheFailure.expired({
    required String key,
    String? operation,
    StackTrace? stackTrace,
  }) {
    return CacheFailure(
      message: 'Cache entry expired for key: $key',
      code: 'cache_expired',
      key: key,
      operation: operation,
      details: {'key': key, 'operation': operation},
      stackTrace: stackTrace,
    );
  }

  factory CacheFailure.invalidData({
    required String key,
    String? operation,
    StackTrace? stackTrace,
  }) {
    return CacheFailure(
      message: 'Invalid cache data for key: $key',
      code: 'cache_invalid_data',
      key: key,
      operation: operation,
      details: {'key': key, 'operation': operation},
      stackTrace: stackTrace,
    );
  }

  factory CacheFailure.storageFull({
    String? operation,
    StackTrace? stackTrace,
  }) {
    return CacheFailure(
      message: 'Cache storage is full',
      code: 'cache_storage_full',
      operation: operation,
      details: {'operation': operation},
      stackTrace: stackTrace,
    );
  }

  factory CacheFailure.writeFailed({
    required String key,
    String? operation,
    StackTrace? stackTrace,
  }) {
    return CacheFailure(
      message: 'Failed to write to cache for key: $key',
      code: 'cache_write_failed',
      key: key,
      operation: operation,
      details: {'key': key, 'operation': operation},
      stackTrace: stackTrace,
    );
  }
}

// ===========================================================================
// DATABASE FAILURES
// ===========================================================================

/// Database-related failures
class DatabaseFailure extends Failure {
  final String? operation;
  final String? table;

  const DatabaseFailure({
    required super.message,
    required super.code,
    this.operation,
    this.table,
    super.details,
    super.stackTrace,
  });

  factory DatabaseFailure.connection({
    String? operation,
    String? table,
    StackTrace? stackTrace,
  }) {
    return DatabaseFailure(
      message: 'Database connection failed',
      code: 'database_connection_error',
      operation: operation,
      table: table,
      details: {'operation': operation, 'table': table},
      stackTrace: stackTrace,
    );
  }

  factory DatabaseFailure.query({
    required String operation,
    String? table,
    String? query,
    StackTrace? stackTrace,
  }) {
    return DatabaseFailure(
      message: 'Database query failed',
      code: 'database_query_error',
      operation: operation,
      table: table,
      details: {
        'operation': operation,
        'table': table,
        'query': query,
      },
      stackTrace: stackTrace,
    );
  }

  factory DatabaseFailure.constraint({
    required String operation,
    String? table,
    String? constraint,
    StackTrace? stackTrace,
  }) {
    return DatabaseFailure(
      message: 'Database constraint violation',
      code: 'database_constraint_error',
      operation: operation,
      table: table,
      details: {
        'operation': operation,
        'table': table,
        'constraint': constraint,
      },
      stackTrace: stackTrace,
    );
  }

  factory DatabaseFailure.transaction({
    required String operation,
    StackTrace? stackTrace,
  }) {
    return DatabaseFailure(
      message: 'Database transaction failed',
      code: 'database_transaction_error',
      operation: operation,
      details: {'operation': operation},
      stackTrace: stackTrace,
    );
  }

  factory DatabaseFailure.notFound({
    required String operation,
    String? table,
    String? id,
    StackTrace? stackTrace,
  }) {
    return DatabaseFailure(
      message: 'Record not found in database',
      code: 'database_not_found',
      operation: operation,
      table: table,
      details: {
        'operation': operation,
        'table': table,
        'id': id,
      },
      stackTrace: stackTrace,
    );
  }
}

// ===========================================================================
// STORAGE FAILURES
// ===========================================================================

/// Storage-related failures
class StorageFailure extends Failure {
  final String? key;
  final String? operation;

  const StorageFailure({
    required super.message,
    required super.code,
    this.key,
    this.operation,
    super.details,
    super.stackTrace,
  });

  factory StorageFailure.notFound({
    required String key,
    String? operation,
    StackTrace? stackTrace,
  }) {
    return StorageFailure(
      message: 'Storage entry not found for key: $key',
      code: 'storage_not_found',
      key: key,
      operation: operation,
      details: {'key': key, 'operation': operation},
      stackTrace: stackTrace,
    );
  }

  factory StorageFailure.writeFailed({
    required String key,
    String? operation,
    StackTrace? stackTrace,
  }) {
    return StorageFailure(
      message: 'Failed to write to storage for key: $key',
      code: 'storage_write_failed',
      key: key,
      operation: operation,
      details: {'key': key, 'operation': operation},
      stackTrace: stackTrace,
    );
  }

  factory StorageFailure.readFailed({
    required String key,
    String? operation,
    StackTrace? stackTrace,
  }) {
    return StorageFailure(
      message: 'Failed to read from storage for key: $key',
      code: 'storage_read_failed',
      key: key,
      operation: operation,
      details: {'key': key, 'operation': operation},
      stackTrace: stackTrace,
    );
  }

  factory StorageFailure.deleteFailed({
    required String key,
    String? operation,
    StackTrace? stackTrace,
  }) {
    return StorageFailure(
      message: 'Failed to delete from storage for key: $key',
      code: 'storage_delete_failed',
      key: key,
      operation: operation,
      details: {'key': key, 'operation': operation},
      stackTrace: stackTrace,
    );
  }

  factory StorageFailure.storageFull({
    String? operation,
    StackTrace? stackTrace,
  }) {
    return StorageFailure(
      message: 'Storage is full',
      code: 'storage_full',
      operation: operation,
      details: {'operation': operation},
      stackTrace: stackTrace,
    );
  }

  factory StorageFailure.permissionDenied({
    required String key,
    String? operation,
    StackTrace? stackTrace,
  }) {
    return StorageFailure(
      message: 'Permission denied for storage operation',
      code: 'storage_permission_denied',
      key: key,
      operation: operation,
      details: {'key': key, 'operation': operation},
      stackTrace: stackTrace,
    );
  }
}

// ===========================================================================
// VALIDATION FAILURES
// ===========================================================================

/// Validation-related failures
class ValidationFailure extends Failure {
  final String? field;
  final Map<String, dynamic>? validationErrors;

  const ValidationFailure({
    required super.message,
    required super.code,
    this.field,
    this.validationErrors,
    super.details,
    super.stackTrace,
  });

  factory ValidationFailure.fieldRequired({
    required String field,
    StackTrace? stackTrace,
  }) {
    return ValidationFailure(
      message: '$field is required',
      code: 'validation_field_required',
      field: field,
      details: {'field': field},
      stackTrace: stackTrace,
    );
  }

  factory ValidationFailure.invalidEmail({
    required String field,
    String? value,
    StackTrace? stackTrace,
  }) {
    return ValidationFailure(
      message: 'Invalid email address',
      code: 'validation_invalid_email',
      field: field,
      details: {'field': field, 'value': value},
      stackTrace: stackTrace,
    );
  }

  factory ValidationFailure.invalidFormat({
    required String field,
    required String format,
    String? value,
    StackTrace? stackTrace,
  }) {
    return ValidationFailure(
      message: '$field must be in format: $format',
      code: 'validation_invalid_format',
      field: field,
      details: {
        'field': field,
        'format': format,
        'value': value,
      },
      stackTrace: stackTrace,
    );
  }

  factory ValidationFailure.outOfRange({
    required String field,
    required num min,
    required num max,
    num? value,
    StackTrace? stackTrace,
  }) {
    return ValidationFailure(
      message: '$field must be between $min and $max',
      code: 'validation_out_of_range',
      field: field,
      details: {
        'field': field,
        'min': min,
        'max': max,
        'value': value,
      },
      stackTrace: stackTrace,
    );
  }

  factory ValidationFailure.multipleErrors({
    required Map<String, dynamic> validationErrors,
    StackTrace? stackTrace,
  }) {
    return ValidationFailure(
      message: 'Multiple validation errors',
      code: 'validation_multiple_errors',
      validationErrors: validationErrors,
      details: {'validationErrors': validationErrors},
      stackTrace: stackTrace,
    );
  }
}

// ===========================================================================
// BUSINESS LOGIC FAILURES
// ===========================================================================

/// Business logic-related failures
class BusinessLogicFailure extends Failure {
  final String? domain;
  final String? businessRule;

  const BusinessLogicFailure({
    required super.message,
    required super.code,
    this.domain,
    this.businessRule,
    super.details,
    super.stackTrace,
  });

  factory BusinessLogicFailure.insufficientFunds({
    num? balance,
    num? requiredAmount,
    StackTrace? stackTrace,
  }) {
    return BusinessLogicFailure(
      message: 'Insufficient funds',
      code: 'business_insufficient_funds',
      domain: 'finance',
      businessRule: 'balance_check',
      details: {
        'balance': balance,
        'requiredAmount': requiredAmount,
      },
      stackTrace: stackTrace,
    );
  }

  factory BusinessLogicFailure.duplicateEntry({
    required String entity,
    required String identifier,
    StackTrace? stackTrace,
  }) {
    return BusinessLogicFailure(
      message: '$entity already exists: $identifier',
      code: 'business_duplicate_entry',
      domain: 'data',
      businessRule: 'unique_constraint',
      details: {
        'entity': entity,
        'identifier': identifier,
      },
      stackTrace: stackTrace,
    );
  }

  factory BusinessLogicFailure.invalidState({
    required String entity,
    required String currentState,
    required String requiredState,
    StackTrace? stackTrace,
  }) {
    return BusinessLogicFailure(
      message: 'Invalid state: $currentState (required: $requiredState)',
      code: 'business_invalid_state',
      domain: 'workflow',
      businessRule: 'state_validation',
      details: {
        'entity': entity,
        'currentState': currentState,
        'requiredState': requiredState,
      },
      stackTrace: stackTrace,
    );
  }

  factory BusinessLogicFailure.operationNotAllowed({
    required String operation,
    required String reason,
    StackTrace? stackTrace,
  }) {
    return BusinessLogicFailure(
      message: 'Operation not allowed: $operation',
      code: 'business_operation_not_allowed',
      domain: 'workflow',
      businessRule: 'operation_validation',
      details: {
        'operation': operation,
        'reason': reason,
      },
      stackTrace: stackTrace,
    );
  }
}

// ===========================================================================
// AUTHENTICATION FAILURES
// ===========================================================================

/// Authentication-related failures
class AuthFailure extends Failure {
  final String? operation;

  const AuthFailure({
    required super.message,
    required super.code,
    this.operation,
    super.details,
    super.stackTrace,
  });

  factory AuthFailure.invalidCredentials({
    String? operation,
    StackTrace? stackTrace,
  }) {
    return AuthFailure(
      message: 'Invalid credentials',
      code: 'auth_invalid_credentials',
      operation: operation,
      details: {'operation': operation},
      stackTrace: stackTrace,
    );
  }

  factory AuthFailure.userNotFound({
    String? operation,
    String? email,
    StackTrace? stackTrace,
  }) {
    return AuthFailure(
      message: 'User not found',
      code: 'auth_user_not_found',
      operation: operation,
      details: {'operation': operation, 'email': email},
      stackTrace: stackTrace,
    );
  }

  factory AuthFailure.tokenExpired({
    String? operation,
    StackTrace? stackTrace,
  }) {
    return AuthFailure(
      message: 'Token expired',
      code: 'auth_token_expired',
      operation: operation,
      details: {'operation': operation},
      stackTrace: stackTrace,
    );
  }

  factory AuthFailure.tokenInvalid({
    String? operation,
    StackTrace? stackTrace,
  }) {
    return AuthFailure(
      message: 'Invalid token',
      code: 'auth_token_invalid',
      operation: operation,
      details: {'operation': operation},
      stackTrace: stackTrace,
    );
  }

  factory AuthFailure.permissionDenied({
    String? operation,
    StackTrace? stackTrace,
  }) {
    return AuthFailure(
      message: 'Permission denied',
      code: 'auth_permission_denied',
      operation: operation,
      details: {'operation': operation},
      stackTrace: stackTrace,
    );
  }
}

// ===========================================================================
// UNKNOWN FAILURE
// ===========================================================================

/// Unknown/unexpected failures
class UnknownFailure extends Failure {
  const UnknownFailure({
    String? message,
    StackTrace? stackTrace,
  }) : super(
          message: message ?? 'An unknown failure occurred',
          code: 'unknown_failure',
          stackTrace: stackTrace,
        );
}

// ===========================================================================
// FAILURE EXTENSIONS
// ===========================================================================

/// Extension methods for Failure
extension FailureExtensions on Failure {
  /// Check if failure is recoverable
  bool get isRecoverable {
    if (this is NetworkFailure) {
      final networkFailure = this as NetworkFailure;
      return networkFailure.statusCode == null ||
          networkFailure.statusCode! >= 500 ||
          networkFailure.statusCode == 429;
    }
    return false;
  }

  /// Check if failure is related to authentication
  bool get isAuthFailure => this is AuthFailure;

  /// Check if failure is related to network
  bool get isNetworkFailure => this is NetworkFailure;

  /// Check if failure is related to validation
  bool get isValidationFailure => this is ValidationFailure;

  /// Get user-friendly message
  String toUserMessage() {
    if (this is ValidationFailure) {
      return message;
    } else if (this is AuthFailure) {
      return message;
    } else if (this is NetworkFailure) {
      final networkFailure = this as NetworkFailure;
      switch (networkFailure.statusCode) {
        case 401:
          return 'Please sign in again';
        case 403:
          return 'You don\'t have permission to access this resource';
        case 404:
          return 'The requested resource was not found';
        case 429:
          return 'Too many requests. Please try again later';
        default:
          return 'Network error occurred. Please try again';
      }
    }
    return 'An error occurred. Please try again';
  }
}

/// Result type for handling operations that can fail
sealed class Result<T> {
  const Result();

  factory Result.success(T value) = Success<T>;
  factory Result.failure(Failure failure) = FailureResult<T>;

  bool get isSuccess => this is Success<T>;
  bool get isFailure => this is FailureResult<T>;

  T? get valueOrNull => switch (this) {
        Success<T>(:final value) => value,
        FailureResult<T>() => null,
      };

  Failure? get failureOrNull => switch (this) {
        Success<T>() => null,
        FailureResult<T>(:final failure) => failure,
      };

  T getOrThrow() {
    return switch (this) {
      Success<T>(:final value) => value,
      FailureResult<T>(:final failure) => throw failure,
    };
  }

  R fold<R>({
    required R Function(T value) onSuccess,
    required R Function(Failure failure) onFailure,
  }) {
    return switch (this) {
      Success<T>(:final value) => onSuccess(value),
      FailureResult<T>(:final failure) => onFailure(failure),
    };
  }

  Result<R> map<R>(R Function(T value) mapper) {
    return switch (this) {
      Success<T>(:final value) => Result.success(mapper(value)),
      FailureResult<T>(:final failure) => Result.failure(failure),
    };
  }

  Result<R> flatMap<R>(Result<R> Function(T value) mapper) {
    return switch (this) {
      Success<T>(:final value) => mapper(value),
      FailureResult<T>(:final failure) => Result.failure(failure),
    };
  }

  Result<T> recover(T Function(Failure failure) recoverFn) {
    return switch (this) {
      Success<T>() => this,
      FailureResult<T>(:final failure) => Result.success(recoverFn(failure)),
    };
  }
}

class Success<T> extends Result<T> {
  final T value;
  const Success(this.value);
}

class FailureResult<T> extends Result<T> {
  final Failure failure;
  const FailureResult(this.failure);
}

/// Async result type for asynchronous operations
typedef AsyncResult<T> = Future<Result<T>>;

/// Extension methods for AsyncResult
extension AsyncResultExtensions<T> on Future<Result<T>> {
  Future<Result<R>> mapAsync<R>(Future<R> Function(T value) mapper) async {
    final result = await this;
    return result.fold(
      onSuccess: (value) async {
        try {
          final mapped = await mapper(value);
          return Result.success(mapped);
        } catch (e, stackTrace) {
          return Result.failure(UnknownFailure(
            message: e.toString(),
            stackTrace: stackTrace,
          ));
        }
      },
      onFailure: (failure) => Future.value(Result.failure(failure)),
    );
  }

  Future<T?> getOrNull() async {
    final result = await this;
    return result.valueOrNull;
  }

  Future<T> getOrThrow() async {
    final result = await this;
    return result.getOrThrow();
  }

  Future<Result<T>> onSuccess(FutureOr<void> Function(T value) callback) async {
    final result = await this;
    if (result.isSuccess) {
      await callback(result.valueOrNull as T);
    }
    return result;
  }

  Future<Result<T>> onFailure(
      FutureOr<void> Function(Failure failure) callback) async {
    final result = await this;
    if (result.isFailure) {
      await callback(result.failureOrNull as Failure);
    }
    return result;
  }
}

/// Helper functions for working with failures
class FailureHelpers {
  /// Convert exceptions to failures
  static Failure fromException(dynamic exception, StackTrace stackTrace) {
    if (exception is Failure) {
      return exception;
    }

    // Convert string exceptions
    if (exception is String) {
      return UnknownFailure(
        message: exception,
        stackTrace: stackTrace,
      );
    }

    // Convert other exceptions
    return UnknownFailure(
      message: exception.toString(),
      stackTrace: stackTrace,
    );
  }

  /// Execute async operation with failure handling
  static Future<Result<T>> execute<T>(
    Future<T> Function() operation, {
    String? context,
  }) async {
    try {
      final result = await operation();
      return Result.success(result);
    } catch (e, stackTrace) {
      final failure = fromException(e, stackTrace);
      return Result.failure(failure);
    }
  }

  /// Chain multiple async operations
  static Future<Result<T>> chain<T>({
    required List<Future<Result<T>> Function()> operations,
    required T Function(List<T> values) combiner,
  }) async {
    final results = <T>[];

    for (final operation in operations) {
      final result = await operation();
      if (result.isFailure) {
        return result;
      }
      results.add(result.valueOrNull as T);
    }

    return Result.success(combiner(results));
  }
}
