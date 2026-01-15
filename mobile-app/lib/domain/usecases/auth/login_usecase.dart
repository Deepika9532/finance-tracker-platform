import 'package:dartz/dartz.dart';
import 'package:finance_tracker_mobile/domain/repositories/auth_repository.dart';
import 'package:finance_tracker_mobile/domain/entities/user.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';
import 'package:finance_tracker_mobile/domain/entities/auth_params.dart'; // Import from entities

class LoginUseCase {

  LoginUseCase(this.repository);
  final AuthRepository repository;

  Future<Either<Failure, User>> execute(LoginParams params) async {
    if (!_isValidEmail(params.email)) {
      return const Left(
          ValidationFailure(message: 'Please enter a valid email address'));
    }

    if (!_isValidPassword(params.password)) {
      return const Left(
          ValidationFailure(message: 'Password must be at least 6 characters'));
    }

    return await repository.login(params);
  }

  bool _isValidEmail(String email) {
    final emailRegex = RegExp(r'^[a-zA-Z0-9.]+@[a-zA-Z0-9]+\.[a-zA-Z]+');
    return emailRegex.hasMatch(email);
  }

  bool _isValidPassword(String password) {
    return password.length >= 6;
  }
}