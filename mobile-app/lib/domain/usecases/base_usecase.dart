// lib/domain/usecases/base_usecase.dart
import 'package:dartz/dartz.dart';

import '../entities/failures.dart';

abstract class UseCase<Type, Params> {
  Future<Either<Failure, Type>> call(Params params);
}

// For use cases that don't need parameters
abstract class NoParamsUseCase<Type> {
  Future<Either<Failure, Type>> call();
}
