import 'package:dartz/dartz.dart';
import 'package:finance_tracker_mobile/domain/repositories/auth_repository.dart';
import 'package:finance_tracker_mobile/domain/entities/user.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';
import 'package:finance_tracker_mobile/domain/entities/auth_params.dart'; // Import from entities

class RegisterUseCase {

  RegisterUseCase(this.repository);
  final AuthRepository repository;

  Future<Either<Failure, User>> execute(RegisterParams params) async {
    if (params.name.isEmpty) {
      return const Left(ValidationFailure(message: 'Name is required'));
    }

    if (!_isValidEmail(params.email)) {
      return const Left(
          ValidationFailure(message: 'Please enter a valid email address'));
    }

    final passwordValidation = _validatePassword(params.password);
    if (passwordValidation != null) {
      return Left(ValidationFailure(message: passwordValidation));
    }

    if (params.password != params.confirmPassword) {
      return const Left(ValidationFailure(message: 'Passwords do not match'));
    }

    if (!params.acceptTerms) {
      return const Left(ValidationFailure(
          message: 'You must accept the terms and conditions'));
    }

    return await repository.register(params);
  }

  bool _isValidEmail(String email) {
    final emailRegex = RegExp(r'^[a-zA-Z0-9.]+@[a-zA-Z0-9]+\.[a-zA-Z]+');
    return emailRegex.hasMatch(email);
  }

  String? _validatePassword(String password) {
    if (password.length < 8) {
      return 'Password must be at least 8 characters';
    }

    if (!password.contains(RegExp(r'[A-Z]'))) {
      return 'Password must contain at least one uppercase letter';
    }

    if (!password.contains(RegExp(r'[a-z]'))) {
      return 'Password must contain at least one lowercase letter';
    }

    if (!password.contains(RegExp(r'[0-9]'))) {
      return 'Password must contain at least one number';
    }

    return null;
  }
}