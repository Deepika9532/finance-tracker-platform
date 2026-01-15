import 'package:dartz/dartz.dart';

import 'package:finance_tracker_mobile/domain/entities/user.dart';
import 'package:finance_tracker_mobile/domain/entities/auth_params.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';

abstract class AuthRepository {
  // ==========================
  // Authentication
  // ==========================
  Future<Either<Failure, User>> login(LoginParams params);

  Future<Either<Failure, User>> register(RegisterParams params);

  Future<Either<Failure, void>> logout();

  // ==========================
  // Token Management
  // ==========================
  Future<Either<Failure, User>> refreshToken();

  Future<Either<Failure, bool>> isLoggedIn();

  // ==========================
  // Password Management
  // ==========================
  Future<Either<Failure, void>> forgotPassword(ForgotPasswordParams params);

  Future<Either<Failure, void>> resetPassword(ResetPasswordParams params);

  Future<Either<Failure, void>> changePassword(ChangePasswordParams params);

  // ==========================
  // Email Verification
  // ==========================
  Future<Either<Failure, void>> verifyEmail(VerifyEmailParams params);

  // ==========================
  // User Management
  // ==========================
  Future<Either<Failure, User>> getCurrentUser();

  Future<Either<Failure, User>> updateProfile(UpdateUserProfileParams params);

  Future<Either<Failure, void>> deleteAccount(DeleteAccountParams params);
}
