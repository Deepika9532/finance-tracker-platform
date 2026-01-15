import 'package:dartz/dartz.dart';
import 'package:finance_tracker_mobile/domain/repositories/auth_repository.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';
import 'package:finance_tracker_mobile/domain/entities/user.dart';

/// ==========================
/// Refresh Token Use Case
/// ==========================
class RefreshTokenUseCase {

  RefreshTokenUseCase(this.repository);
  final AuthRepository repository;

  /// Refreshes the user's token and returns the updated User object
  Future<Either<Failure, User>> execute() async {
    try {
      final result = await repository.refreshToken();
      await _logTokenRefresh(success: true);
      return result;
    } catch (e) {
      await _logTokenRefresh(success: false);
      rethrow;
    }
  }

  /// Logs token refresh event (success/failure) for monitoring
  Future<void> _logTokenRefresh({required bool success}) async {
    // TODO: Implement actual logging here if needed
  }
}