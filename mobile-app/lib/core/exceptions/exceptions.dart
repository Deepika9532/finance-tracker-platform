import 'dart:async';

/// Base exception class for all application exceptions
abstract class AppException implements Exception {
  final String message;
  final String code;
  final Map<String, dynamic>? details;
  final StackTrace? stackTrace;

  const AppException({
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
}

// ===========================================================================
// USER-FRIENDLY EXCEPTIONS
// ===========================================================================

/// User-friendly exceptions that can be shown directly to users
class UserFriendlyException extends AppException {
  const UserFriendlyException({
    required super.message,
    required super.code,
    super.details,
    super.stackTrace,
  });
}

// ===========================================================================
// NETWORK EXCEPTIONS
// ===========================================================================

/// Network-related exceptions
class NetworkException extends AppException {
  final int? statusCode;
  final String? url;
  final String? method;

  const NetworkException({
    required super.message,
    required super.code,
    this.statusCode,
    this.url,
    this.method,
    super.details,
    super.stackTrace,
  });

  factory NetworkException.connectionError({
    String? url,
    String? method,
    StackTrace? stackTrace,
  }) {
    return NetworkException(
      message:
          'Unable to connect to the server. Please check your internet connection.',
      code: 'network_connection_error',
      statusCode: null,
      url: url,
      method: method,
      details: {'url': url, 'method': method},
      stackTrace: stackTrace,
    );
  }

  factory NetworkException.timeout({
    String? url,
    String? method,
    Duration? timeout,
    StackTrace? stackTrace,
  }) {
    return NetworkException(
      message: 'Request timed out. Please try again.',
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

  factory NetworkException.serverError({
    required int statusCode,
    String? url,
    String? method,
    String? serverMessage,
    StackTrace? stackTrace,
  }) {
    return NetworkException(
      message:
          serverMessage ?? 'Server error occurred. Please try again later.',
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

  factory NetworkException.clientError({
    required int statusCode,
    String? url,
    String? method,
    String? clientMessage,
    StackTrace? stackTrace,
  }) {
    return NetworkException(
      message: clientMessage ?? 'Invalid request. Please check your input.',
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

  factory NetworkException.unauthorized({
    String? url,
    String? method,
    StackTrace? stackTrace,
  }) {
    return NetworkException(
      message: 'Authentication required. Please sign in again.',
      code: 'network_unauthorized',
      statusCode: 401,
      url: url,
      method: method,
      details: {'url': url, 'method': method},
      stackTrace: stackTrace,
    );
  }

  factory NetworkException.forbidden({
    String? url,
    String? method,
    StackTrace? stackTrace,
  }) {
    return NetworkException(
      message: 'You don\'t have permission to access this resource.',
      code: 'network_forbidden',
      statusCode: 403,
      url: url,
      method: method,
      details: {'url': url, 'method': method},
      stackTrace: stackTrace,
    );
  }

  factory NetworkException.notFound({
    String? url,
    String? method,
    StackTrace? stackTrace,
  }) {
    return NetworkException(
      message: 'The requested resource was not found.',
      code: 'network_not_found',
      statusCode: 404,
      url: url,
      method: method,
      details: {'url': url, 'method': method},
      stackTrace: stackTrace,
    );
  }

  factory NetworkException.rateLimit({
    String? url,
    String? method,
    Duration? retryAfter,
    StackTrace? stackTrace,
  }) {
    return NetworkException(
      message: 'Too many requests. Please wait a moment and try again.',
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
// DATABASE EXCEPTIONS
// ===========================================================================

/// Database-related exceptions
class DatabaseException extends AppException {
  final String? operation;
  final String? table;

  const DatabaseException({
    required super.message,
    required super.code,
    this.operation,
    this.table,
    super.details,
    super.stackTrace,
  });

  factory DatabaseException.connection({
    String? operation,
    String? table,
    StackTrace? stackTrace,
  }) {
    return DatabaseException(
      message: 'Unable to connect to the database.',
      code: 'database_connection_error',
      operation: operation,
      table: table,
      details: {'operation': operation, 'table': table},
      stackTrace: stackTrace,
    );
  }

  factory DatabaseException.query({
    required String operation,
    String? table,
    String? query,
    StackTrace? stackTrace,
  }) {
    return DatabaseException(
      message: 'Database query failed.',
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

  factory DatabaseException.constraint({
    required String operation,
    String? table,
    String? constraint,
    StackTrace? stackTrace,
  }) {
    return DatabaseException(
      message: 'Database constraint violation.',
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

  factory DatabaseException.transaction({
    required String operation,
    StackTrace? stackTrace,
  }) {
    return DatabaseException(
      message: 'Database transaction failed.',
      code: 'database_transaction_error',
      operation: operation,
      details: {'operation': operation},
      stackTrace: stackTrace,
    );
  }

  factory DatabaseException.notFound({
    required String operation,
    String? table,
    String? id,
    StackTrace? stackTrace,
  }) {
    return DatabaseException(
      message: 'Record not found in database.',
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
// AUTHENTICATION EXCEPTIONS
// ===========================================================================

/// Authentication-related exceptions
class AuthException extends AppException {
  final String? operation;

  const AuthException({
    required super.message,
    required super.code,
    this.operation,
    super.details,
    super.stackTrace,
  });

  factory AuthException.invalidCredentials({
    String? operation,
    StackTrace? stackTrace,
  }) {
    return AuthException(
      message: 'Invalid email or password.',
      code: 'auth_invalid_credentials',
      operation: operation,
      details: {'operation': operation},
      stackTrace: stackTrace,
    );
  }

  factory AuthException.userNotFound({
    String? operation,
    String? email,
    StackTrace? stackTrace,
  }) {
    return AuthException(
      message: 'User account not found.',
      code: 'auth_user_not_found',
      operation: operation,
      details: {'operation': operation, 'email': email},
      stackTrace: stackTrace,
    );
  }

  factory AuthException.emailAlreadyInUse({
    String? operation,
    String? email,
    StackTrace? stackTrace,
  }) {
    return AuthException(
      message: 'Email is already registered.',
      code: 'auth_email_in_use',
      operation: operation,
      details: {'operation': operation, 'email': email},
      stackTrace: stackTrace,
    );
  }

  factory AuthException.weakPassword({
    String? operation,
    StackTrace? stackTrace,
  }) {
    return AuthException(
      message: 'Password is too weak. Please use a stronger password.',
      code: 'auth_weak_password',
      operation: operation,
      details: {'operation': operation},
      stackTrace: stackTrace,
    );
  }

  factory AuthException.invalidEmail({
    String? operation,
    String? email,
    StackTrace? stackTrace,
  }) {
    return AuthException(
      message: 'Invalid email address.',
      code: 'auth_invalid_email',
      operation: operation,
      details: {'operation': operation, 'email': email},
      stackTrace: stackTrace,
    );
  }

  factory AuthException.userDisabled({
    String? operation,
    StackTrace? stackTrace,
  }) {
    return AuthException(
      message: 'User account has been disabled.',
      code: 'auth_user_disabled',
      operation: operation,
      details: {'operation': operation},
      stackTrace: stackTrace,
    );
  }

  factory AuthException.tooManyRequests({
    String? operation,
    StackTrace? stackTrace,
  }) {
    return AuthException(
      message: 'Too many attempts. Please try again later.',
      code: 'auth_too_many_requests',
      operation: operation,
      details: {'operation': operation},
      stackTrace: stackTrace,
    );
  }

  factory AuthException.sessionExpired({
    String? operation,
    StackTrace? stackTrace,
  }) {
    return AuthException(
      message: 'Your session has expired. Please sign in again.',
      code: 'auth_session_expired',
      operation: operation,
      details: {'operation': operation},
      stackTrace: stackTrace,
    );
  }

  factory AuthException.tokenInvalid({
    String? operation,
    StackTrace? stackTrace,
  }) {
    return AuthException(
      message: 'Invalid or expired token.',
      code: 'auth_token_invalid',
      operation: operation,
      details: {'operation': operation},
      stackTrace: stackTrace,
    );
  }

  factory AuthException.permissionDenied({
    String? operation,
    StackTrace? stackTrace,
  }) {
    return AuthException(
      message: 'You don\'t have permission to perform this action.',
      code: 'auth_permission_denied',
      operation: operation,
      details: {'operation': operation},
      stackTrace: stackTrace,
    );
  }
}

// ===========================================================================
// VALIDATION EXCEPTIONS
// ===========================================================================

/// Validation-related exceptions
class ValidationException extends AppException {
  final String? field;
  final Map<String, dynamic>? validationErrors;

  const ValidationException({
    required super.message,
    required super.code,
    this.field,
    this.validationErrors,
    super.details,
    super.stackTrace,
  });

  factory ValidationException.fieldRequired({
    required String field,
    StackTrace? stackTrace,
  }) {
    return ValidationException(
      message: '$field is required.',
      code: 'validation_field_required',
      field: field,
      details: {'field': field},
      stackTrace: stackTrace,
    );
  }

  factory ValidationException.invalidEmail({
    required String field,
    String? value,
    StackTrace? stackTrace,
  }) {
    return ValidationException(
      message: 'Please enter a valid email address.',
      code: 'validation_invalid_email',
      field: field,
      details: {'field': field, 'value': value},
      stackTrace: stackTrace,
    );
  }

  factory ValidationException.invalidPhone({
    required String field,
    String? value,
    StackTrace? stackTrace,
  }) {
    return ValidationException(
      message: 'Please enter a valid phone number.',
      code: 'validation_invalid_phone',
      field: field,
      details: {'field': field, 'value': value},
      stackTrace: stackTrace,
    );
  }

  factory ValidationException.invalidPassword({
    required String field,
    StackTrace? stackTrace,
  }) {
    return ValidationException(
      message:
          'Password must be at least 8 characters long and contain letters and numbers.',
      code: 'validation_invalid_password',
      field: field,
      details: {'field': field},
      stackTrace: stackTrace,
    );
  }

  factory ValidationException.passwordsDontMatch({
    StackTrace? stackTrace,
  }) {
    return ValidationException(
      message: 'Passwords do not match.',
      code: 'validation_passwords_dont_match',
      field: 'confirmPassword',
      details: {'field': 'confirmPassword'},
      stackTrace: stackTrace,
    );
  }

  factory ValidationException.invalidAmount({
    required String field,
    num? value,
    StackTrace? stackTrace,
  }) {
    return ValidationException(
      message: 'Please enter a valid amount.',
      code: 'validation_invalid_amount',
      field: field,
      details: {'field': field, 'value': value},
      stackTrace: stackTrace,
    );
  }

  factory ValidationException.invalidDate({
    required String field,
    String? value,
    StackTrace? stackTrace,
  }) {
    return ValidationException(
      message: 'Please enter a valid date.',
      code: 'validation_invalid_date',
      field: field,
      details: {'field': field, 'value': value},
      stackTrace: stackTrace,
    );
  }

  factory ValidationException.minLength({
    required String field,
    required int minLength,
    int? actualLength,
    StackTrace? stackTrace,
  }) {
    return ValidationException(
      message: '$field must be at least $minLength characters.',
      code: 'validation_min_length',
      field: field,
      details: {
        'field': field,
        'minLength': minLength,
        'actualLength': actualLength,
      },
      stackTrace: stackTrace,
    );
  }

  factory ValidationException.maxLength({
    required String field,
    required int maxLength,
    int? actualLength,
    StackTrace? stackTrace,
  }) {
    return ValidationException(
      message: '$field must not exceed $maxLength characters.',
      code: 'validation_max_length',
      field: field,
      details: {
        'field': field,
        'maxLength': maxLength,
        'actualLength': actualLength,
      },
      stackTrace: stackTrace,
    );
  }

  factory ValidationException.invalidFormat({
    required String field,
    required String format,
    String? value,
    StackTrace? stackTrace,
  }) {
    return ValidationException(
      message: '$field must be in format: $format.',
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

  factory ValidationException.outOfRange({
    required String field,
    required num min,
    required num max,
    num? value,
    StackTrace? stackTrace,
  }) {
    return ValidationException(
      message: '$field must be between $min and $max.',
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

  factory ValidationException.multipleErrors({
    required Map<String, dynamic> validationErrors,
    StackTrace? stackTrace,
  }) {
    return ValidationException(
      message: 'Multiple validation errors occurred.',
      code: 'validation_multiple_errors',
      validationErrors: validationErrors,
      details: {'validationErrors': validationErrors},
      stackTrace: stackTrace,
    );
  }
}

// ===========================================================================
// FILE EXCEPTIONS
// ===========================================================================

/// File-related exceptions
class FileException extends AppException {
  final String? fileName;
  final String? operation;
  final int? fileSize;

  const FileException({
    required super.message,
    required super.code,
    this.fileName,
    this.operation,
    this.fileSize,
    super.details,
    super.stackTrace,
  });

  factory FileException.notFound({
    required String fileName,
    StackTrace? stackTrace,
  }) {
    return FileException(
      message: 'File not found: $fileName',
      code: 'file_not_found',
      fileName: fileName,
      operation: 'read',
      details: {'fileName': fileName, 'operation': 'read'},
      stackTrace: stackTrace,
    );
  }

  factory FileException.permissionDenied({
    required String fileName,
    required String operation,
    StackTrace? stackTrace,
  }) {
    return FileException(
      message: 'Permission denied to $operation file: $fileName',
      code: 'file_permission_denied',
      fileName: fileName,
      operation: operation,
      details: {'fileName': fileName, 'operation': operation},
      stackTrace: stackTrace,
    );
  }

  factory FileException.tooLarge({
    required String fileName,
    required int fileSize,
    required int maxSize,
    StackTrace? stackTrace,
  }) {
    return FileException(
      message:
          'File $fileName is too large. Maximum size is ${maxSize ~/ 1024}KB.',
      code: 'file_too_large',
      fileName: fileName,
      fileSize: fileSize,
      operation: 'upload',
      details: {
        'fileName': fileName,
        'fileSize': fileSize,
        'maxSize': maxSize,
        'operation': 'upload',
      },
      stackTrace: stackTrace,
    );
  }

  factory FileException.invalidFormat({
    required String fileName,
    required String expectedFormat,
    String? actualFormat,
    StackTrace? stackTrace,
  }) {
    return FileException(
      message: 'Invalid file format. Expected: $expectedFormat',
      code: 'file_invalid_format',
      fileName: fileName,
      operation: 'upload',
      details: {
        'fileName': fileName,
        'expectedFormat': expectedFormat,
        'actualFormat': actualFormat,
        'operation': 'upload',
      },
      stackTrace: stackTrace,
    );
  }

  factory FileException.corrupted({
    required String fileName,
    String? operation,
    StackTrace? stackTrace,
  }) {
    return FileException(
      message: 'File is corrupted: $fileName',
      code: 'file_corrupted',
      fileName: fileName,
      operation: operation,
      details: {'fileName': fileName, 'operation': operation},
      stackTrace: stackTrace,
    );
  }

  factory FileException.uploadFailed({
    required String fileName,
    String? error,
    StackTrace? stackTrace,
  }) {
    return FileException(
      message: 'Failed to upload file: $fileName',
      code: 'file_upload_failed',
      fileName: fileName,
      operation: 'upload',
      details: {'fileName': fileName, 'operation': 'upload', 'error': error},
      stackTrace: stackTrace,
    );
  }

  factory FileException.downloadFailed({
    required String fileName,
    String? url,
    StackTrace? stackTrace,
  }) {
    return FileException(
      message: 'Failed to download file: $fileName',
      code: 'file_download_failed',
      fileName: fileName,
      operation: 'download',
      details: {'fileName': fileName, 'operation': 'download', 'url': url},
      stackTrace: stackTrace,
    );
  }
}

// ===========================================================================
// BUSINESS LOGIC EXCEPTIONS
// ===========================================================================

/// Business logic-related exceptions
class BusinessLogicException extends AppException {
  final String? domain;
  final String? businessRule;

  const BusinessLogicException({
    required super.message,
    required super.code,
    this.domain,
    this.businessRule,
    super.details,
    super.stackTrace,
  });

  factory BusinessLogicException.insufficientFunds({
    num? balance,
    num? requiredAmount,
    StackTrace? stackTrace,
  }) {
    return BusinessLogicException(
      message: 'Insufficient funds to complete the transaction.',
      code: 'business_insufficient_funds',
      domain: 'finance',
      businessRule: 'balance_check',
      details: {
        'balance': balance,
        'requiredAmount': requiredAmount,
        'domain': 'finance',
        'businessRule': 'balance_check',
      },
      stackTrace: stackTrace,
    );
  }

  factory BusinessLogicException.duplicateEntry({
    required String entity,
    required String identifier,
    StackTrace? stackTrace,
  }) {
    return BusinessLogicException(
      message: '$entity with identifier "$identifier" already exists.',
      code: 'business_duplicate_entry',
      domain: 'data',
      businessRule: 'unique_constraint',
      details: {
        'entity': entity,
        'identifier': identifier,
        'domain': 'data',
        'businessRule': 'unique_constraint',
      },
      stackTrace: stackTrace,
    );
  }

  factory BusinessLogicException.invalidState({
    required String entity,
    required String currentState,
    required String requiredState,
    StackTrace? stackTrace,
  }) {
    return BusinessLogicException(
      message:
          '$entity is in $currentState state but must be in $requiredState state.',
      code: 'business_invalid_state',
      domain: 'workflow',
      businessRule: 'state_validation',
      details: {
        'entity': entity,
        'currentState': currentState,
        'requiredState': requiredState,
        'domain': 'workflow',
        'businessRule': 'state_validation',
      },
      stackTrace: stackTrace,
    );
  }

  factory BusinessLogicException.operationNotAllowed({
    required String operation,
    required String reason,
    StackTrace? stackTrace,
  }) {
    return BusinessLogicException(
      message: 'Operation "$operation" is not allowed. $reason',
      code: 'business_operation_not_allowed',
      domain: 'workflow',
      businessRule: 'operation_validation',
      details: {
        'operation': operation,
        'reason': reason,
        'domain': 'workflow',
        'businessRule': 'operation_validation',
      },
      stackTrace: stackTrace,
    );
  }

  factory BusinessLogicException.resourceUnavailable({
    required String resource,
    String? reason,
    StackTrace? stackTrace,
  }) {
    return BusinessLogicException(
      message: '$resource is currently unavailable.',
      code: 'business_resource_unavailable',
      domain: 'resources',
      businessRule: 'availability_check',
      details: {
        'resource': resource,
        'reason': reason,
        'domain': 'resources',
        'businessRule': 'availability_check',
      },
      stackTrace: stackTrace,
    );
  }

  factory BusinessLogicException.limitExceeded({
    required String limitType,
    num? current,
    num? limit,
    StackTrace? stackTrace,
  }) {
    return BusinessLogicException(
      message: '$limitType limit has been exceeded.',
      code: 'business_limit_exceeded',
      domain: 'limits',
      businessRule: 'limit_check',
      details: {
        'limitType': limitType,
        'current': current,
        'limit': limit,
        'domain': 'limits',
        'businessRule': 'limit_check',
      },
      stackTrace: stackTrace,
    );
  }
}

// ===========================================================================
// CONFIGURATION EXCEPTIONS
// ===========================================================================

/// Configuration-related exceptions
class ConfigurationException extends AppException {
  final String? configKey;
  final String? configFile;

  const ConfigurationException({
    required super.message,
    required super.code,
    this.configKey,
    this.configFile,
    super.details,
    super.stackTrace,
  });

  factory ConfigurationException.missingKey({
    required String configKey,
    String? configFile,
    StackTrace? stackTrace,
  }) {
    return ConfigurationException(
      message: 'Missing configuration key: $configKey',
      code: 'config_missing_key',
      configKey: configKey,
      configFile: configFile,
      details: {
        'configKey': configKey,
        'configFile': configFile,
      },
      stackTrace: stackTrace,
    );
  }

  factory ConfigurationException.invalidValue({
    required String configKey,
    required String value,
    String? expectedType,
    String? configFile,
    StackTrace? stackTrace,
  }) {
    return ConfigurationException(
      message: 'Invalid value "$value" for configuration key: $configKey',
      code: 'config_invalid_value',
      configKey: configKey,
      configFile: configFile,
      details: {
        'configKey': configKey,
        'value': value,
        'expectedType': expectedType,
        'configFile': configFile,
      },
      stackTrace: stackTrace,
    );
  }

  factory ConfigurationException.fileNotFound({
    required String configFile,
    StackTrace? stackTrace,
  }) {
    return ConfigurationException(
      message: 'Configuration file not found: $configFile',
      code: 'config_file_not_found',
      configFile: configFile,
      details: {'configFile': configFile},
      stackTrace: stackTrace,
    );
  }
}

// ===========================================================================
// THIRD-PARTY SERVICE EXCEPTIONS
// ===========================================================================

/// Third-party service exceptions
class ThirdPartyServiceException extends AppException {
  final String? serviceName;
  final String? operation;

  const ThirdPartyServiceException({
    required super.message,
    required super.code,
    this.serviceName,
    this.operation,
    super.details,
    super.stackTrace,
  });

  factory ThirdPartyServiceException.serviceUnavailable({
    required String serviceName,
    String? operation,
    StackTrace? stackTrace,
  }) {
    return ThirdPartyServiceException(
      message: '$serviceName service is currently unavailable.',
      code: 'third_party_service_unavailable',
      serviceName: serviceName,
      operation: operation,
      details: {
        'serviceName': serviceName,
        'operation': operation,
      },
      stackTrace: stackTrace,
    );
  }

  factory ThirdPartyServiceException.invalidResponse({
    required String serviceName,
    required String operation,
    dynamic response,
    StackTrace? stackTrace,
  }) {
    return ThirdPartyServiceException(
      message: 'Invalid response from $serviceName service.',
      code: 'third_party_invalid_response',
      serviceName: serviceName,
      operation: operation,
      details: {
        'serviceName': serviceName,
        'operation': operation,
        'response': response?.toString(),
      },
      stackTrace: stackTrace,
    );
  }

  factory ThirdPartyServiceException.quotaExceeded({
    required String serviceName,
    required String operation,
    StackTrace? stackTrace,
  }) {
    return ThirdPartyServiceException(
      message: '$serviceName quota has been exceeded.',
      code: 'third_party_quota_exceeded',
      serviceName: serviceName,
      operation: operation,
      details: {
        'serviceName': serviceName,
        'operation': operation,
      },
      stackTrace: stackTrace,
    );
  }
}

// ===========================================================================
// UNKNOWN EXCEPTION
// ===========================================================================

/// Unknown/unexpected exceptions
class UnknownException extends AppException {
  const UnknownException({
    String? message,
    StackTrace? stackTrace,
  }) : super(
          message: message ?? 'An unknown error occurred.',
          code: 'unknown_error',
          stackTrace: stackTrace,
        );
}

// ===========================================================================
// EXCEPTION EXTENSIONS
// ===========================================================================

/// Extensions for easier exception handling
extension AppExceptionExtensions on AppException {
  /// Check if exception is related to network issues
  bool get isNetworkError => this is NetworkException;

  /// Check if exception is related to authentication
  bool get isAuthError => this is AuthException;

  /// Check if exception is related to validation
  bool get isValidationError => this is ValidationException;

  /// Check if exception can be shown directly to users
  bool get isUserFriendly => this is UserFriendlyException;

  /// Convert to UserFriendlyException if not already
  UserFriendlyException toUserFriendly({
    String? defaultMessage = 'Something went wrong. Please try again.',
  }) {
    if (this is UserFriendlyException) {
      return this as UserFriendlyException;
    }

    // Handle specific exceptions with user-friendly messages
    if (this is NetworkException) {
      final networkEx = this as NetworkException;
      return UserFriendlyException(
        message: networkEx.message,
        code: networkEx.code,
        details: networkEx.details,
        stackTrace: networkEx.stackTrace,
      );
    } else if (this is ValidationException) {
      final validationEx = this as ValidationException;
      return UserFriendlyException(
        message: validationEx.message,
        code: validationEx.code,
        details: validationEx.details,
        stackTrace: validationEx.stackTrace,
      );
    } else if (this is AuthException) {
      final authEx = this as AuthException;
      return UserFriendlyException(
        message: authEx.message,
        code: authEx.code,
        details: authEx.details,
        stackTrace: authEx.stackTrace,
      );
    }

    // For other exceptions, use default message
    return UserFriendlyException(
      message: defaultMessage!,
      code: 'user_friendly_error',
      details: toJson(),
      stackTrace: stackTrace,
    );
  }
}

/// Helper functions for exception handling
class ExceptionHelpers {
  /// Wrap async operations with error handling
  static Future<T> wrapAsync<T>(
    Future<T> Function() operation, {
    String? context,
    Future<T> Function(AppException)? onError,
  }) async {
    try {
      return await operation();
    } catch (e, stackTrace) {
      final exception = _convertToAppException(e, stackTrace, context);
      if (onError != null) {
        return await onError(exception);
      }
      rethrow;
    }
  }

  /// Convert any exception to AppException
  static AppException _convertToAppException(
    dynamic error,
    StackTrace stackTrace,
    String? context,
  ) {
    if (error is AppException) {
      return error;
    } else if (error is FormatException) {
      return ValidationException(
        message: 'Invalid format: ${error.message}',
        code: 'format_exception',
        details: {
          'context': context,
          'source': error.source,
          'offset': error.offset,
        },
        stackTrace: stackTrace,
      );
    } else if (error is TimeoutException) {
      return NetworkException.timeout(
        stackTrace: stackTrace,
        details: {'context': context},
      );
    } else if (error is TypeError) {
      return ValidationException(
        message: 'Type error: ${error.toString()}',
        code: 'type_error',
        details: {'context': context},
        stackTrace: stackTrace,
      );
    } else if (error is StateError) {
      return BusinessLogicException(
        message: 'Invalid state: ${error.message}',
        code: 'state_error',
        details: {'context': context},
        stackTrace: stackTrace,
      );
    }

    // For any other exception type
    return UnknownException(
      message: error.toString(),
      stackTrace: stackTrace,
    );
  }

  /// Check if an operation should be retried based on exception type
  static bool shouldRetry(AppException exception) {
    if (exception is NetworkException) {
      return exception.statusCode == null || // Connection errors
          exception.statusCode! >= 500 || // Server errors
          exception.statusCode == 429; // Rate limiting
    }
    return false;
  }

  /// Get retry delay for an exception
  static Duration getRetryDelay(AppException exception) {
    if (exception is NetworkException &&
        exception.code == 'network_rate_limit') {
      // Extract retry-after from details if available
      final retryAfter = exception.details?['retryAfter'];
      if (retryAfter != null) {
        return Duration(seconds: retryAfter);
      }
    }
    // Default exponential backoff starting at 1 second
    return const Duration(seconds: 1);
  }
}
