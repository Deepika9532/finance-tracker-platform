import 'package:dartz/dartz.dart';
import 'package:equatable/equatable.dart';

/// Base class for all use cases with parameters
/// Returns Either<Failure, Success>
abstract class UseCase<ReturnType, Params> {
  /// Execute the use case
  Future<Either<Failure, ReturnType>> call(Params params);
}

/// Base class for use cases without parameters
abstract class NoParamsUseCase<ReturnType> {
  /// Execute the use case
  Future<Either<Failure, ReturnType>> call();
}

/// Base class for synchronous use cases with parameters
abstract class SyncUseCase<ReturnType, Params> {
  /// Execute the use case synchronously
  Either<Failure, ReturnType> call(Params params);
}

/// Base class for synchronous use cases without parameters
abstract class NoParamsSyncUseCase<ReturnType> {
  /// Execute the use case synchronously
  Either<Failure, ReturnType> call();
}

/// Base class for stream use cases with parameters
abstract class StreamUseCase<ReturnType, Params> {
  /// Execute the use case and return a stream
  Stream<Either<Failure, ReturnType>> call(Params params);
}

/// Base class for stream use cases without parameters
abstract class NoParamsStreamUseCase<ReturnType> {
  /// Execute the use case and return a stream
  Stream<Either<Failure, ReturnType>> call();
}

/// No parameters class for use cases
class NoParams extends Equatable {
  @override
  List<Object?> get props => [];
}

/// Base failure class
abstract class Failure extends Equatable {

  const Failure({required this.message, this.error, this.stackTrace});
  final String message;
  final dynamic error;
  final StackTrace? stackTrace;

  @override
  List<Object?> get props => [message, error, stackTrace];

  @override
  String toString() => message;
}

/// Server failure
class ServerFailure extends Failure {

  const ServerFailure({
    required super.message,
    this.statusCode,
    super.error,
    super.stackTrace,
  });
  final int? statusCode;

  @override
  List<Object?> get props => [message, statusCode, error, stackTrace];
}

/// Cache failure
class CacheFailure extends Failure {
  const CacheFailure({
    required super.message,
    super.error,
    super.stackTrace,
  });
}

/// Network failure
class NetworkFailure extends Failure {
  const NetworkFailure({
    required super.message,
    super.error,
    super.stackTrace,
  });
}

/// Validation failure
class ValidationFailure extends Failure {

  const ValidationFailure({
    required super.message,
    this.errors,
    super.error,
    super.stackTrace,
  });
  final Map<String, String>? errors;

  @override
  List<Object?> get props => [message, errors, error, stackTrace];
}

/// Authentication failure
class AuthFailure extends Failure {
  const AuthFailure({
    required super.message,
    super.error,
    super.stackTrace,
  });
}

/// Authorization failure (permissions)
class AuthorizationFailure extends Failure {
  const AuthorizationFailure({
    required super.message,
    super.error,
    super.stackTrace,
  });
}

/// Not found failure
class NotFoundFailure extends Failure {
  const NotFoundFailure({
    required super.message,
    super.error,
    super.stackTrace,
  });
}

/// Timeout failure
class TimeoutFailure extends Failure {
  const TimeoutFailure({
    required super.message,
    super.error,
    super.stackTrace,
  });
}

/// Parse failure
class ParseFailure extends Failure {
  const ParseFailure({
    required super.message,
    super.error,
    super.stackTrace,
  });
}

/// Generic failure
class GenericFailure extends Failure {
  const GenericFailure({
    required super.message,
    super.error,
    super.stackTrace,
  });
}

/// Database failure
class DatabaseFailure extends Failure {
  const DatabaseFailure({
    required super.message,
    super.error,
    super.stackTrace,
  });
}

/// File system failure
class FileSystemFailure extends Failure {
  const FileSystemFailure({
    required super.message,
    super.error,
    super.stackTrace,
  });
}

/// Permission failure
class PermissionFailure extends Failure {
  const PermissionFailure({
    required super.message,
    super.error,
    super.stackTrace,
  });
}

/// Extension methods for Either
extension EitherExtensions<L, R> on Either<L, R> {
  /// Fold the Either and return a single value
  T when<T>({
    required T Function(L failure) left,
    required T Function(R success) right,
  }) {
    return fold(left, right);
  }

  /// Execute action only on success
  void onSuccess(void Function(R value) action) {
    fold((_) {}, action);
  }

  /// Execute action only on failure
  void onFailure(void Function(L value) action) {
    fold(action, (_) {});
  }

  /// Get the right value or return default
  R getOrElse(R Function() defaultValue) {
    return fold((_) => defaultValue(), (r) => r);
  }

  /// Get the right value or null
  R? get valueOrNull {
    return fold((_) => null, (r) => r);
  }

  /// Check if this is a Right
  bool get isRight {
    return fold((_) => false, (_) => true);
  }

  /// Check if this is a Left
  bool get isLeft {
    return fold((_) => true, (_) => false);
  }
}

/// Extension for handling nullable Either results
extension NullableEitherExtensions<L, R> on Either<L, R>? {
  /// Get the right value or null if Either is null
  R? get valueOrNull {
    return this?.fold((_) => null, (r) => r);
  }
}

/// Helper function to handle exceptions and return Either
Future<Either<Failure, T>> executeUseCase<T>(
  Future<T> Function() action, {
  String? errorMessage,
}) async {
  try {
    final result = await action();
    return Right(result);
  } on ServerException catch (e) {
    return Left(
      ServerFailure(
        message: errorMessage ?? e.message,
        statusCode: e.statusCode,
        error: e,
      ),
    );
  } on CacheException catch (e) {
    return Left(CacheFailure(message: errorMessage ?? e.message, error: e));
  } on NetworkException catch (e) {
    return Left(NetworkFailure(message: errorMessage ?? e.message, error: e));
  } on ValidationException catch (e) {
    return Left(
      ValidationFailure(
        message: errorMessage ?? e.message,
        errors: e.errors,
        error: e,
      ),
    );
  } on AuthException catch (e) {
    return Left(AuthFailure(message: errorMessage ?? e.message, error: e));
  } on NotFoundException catch (e) {
    return Left(NotFoundFailure(message: errorMessage ?? e.message, error: e));
  } on TimeoutException catch (e) {
    return Left(TimeoutFailure(message: errorMessage ?? e.message, error: e));
  } catch (e, stackTrace) {
    return Left(
      GenericFailure(
        message: errorMessage ?? 'An unexpected error occurred',
        error: e,
        stackTrace: stackTrace,
      ),
    );
  }
}

/// Helper function to handle synchronous exceptions and return Either
Either<Failure, T> executeSyncUseCase<T>(
  T Function() action, {
  String? errorMessage,
}) {
  try {
    final result = action();
    return Right(result);
  } on ServerException catch (e) {
    return Left(
      ServerFailure(
        message: errorMessage ?? e.message,
        statusCode: e.statusCode,
        error: e,
      ),
    );
  } on CacheException catch (e) {
    return Left(CacheFailure(message: errorMessage ?? e.message, error: e));
  } on NetworkException catch (e) {
    return Left(NetworkFailure(message: errorMessage ?? e.message, error: e));
  } on ValidationException catch (e) {
    return Left(
      ValidationFailure(
        message: errorMessage ?? e.message,
        errors: e.errors,
        error: e,
      ),
    );
  } on AuthException catch (e) {
    return Left(AuthFailure(message: errorMessage ?? e.message, error: e));
  } on NotFoundException catch (e) {
    return Left(NotFoundFailure(message: errorMessage ?? e.message, error: e));
  } on TimeoutException catch (e) {
    return Left(TimeoutFailure(message: errorMessage ?? e.message, error: e));
  } catch (e, stackTrace) {
    return Left(
      GenericFailure(
        message: errorMessage ?? 'An unexpected error occurred',
        error: e,
        stackTrace: stackTrace,
      ),
    );
  }
}

// Custom exceptions for domain layer
class ServerException implements Exception {

  ServerException({required this.message, this.statusCode});
  final String message;
  final int? statusCode;

  @override
  String toString() => message;
}

class CacheException implements Exception {

  CacheException({required this.message});
  final String message;

  @override
  String toString() => message;
}

class NetworkException implements Exception {

  NetworkException({required this.message});
  final String message;

  @override
  String toString() => message;
}

class ValidationException implements Exception {

  ValidationException({required this.message, this.errors});
  final String message;
  final Map<String, String>? errors;

  @override
  String toString() => message;
}

class AuthException implements Exception {

  AuthException({required this.message});
  final String message;

  @override
  String toString() => message;
}

class NotFoundException implements Exception {

  NotFoundException({required this.message});
  final String message;

  @override
  String toString() => message;
}

class TimeoutException implements Exception {

  TimeoutException({required this.message});
  final String message;

  @override
  String toString() => message;
}
