import 'package:dartz/dartz.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';
import 'package:finance_tracker_mobile/domain/repositories/auth_repository.dart';

class LogoutUseCase {
  LogoutUseCase(this.repository);
  final AuthRepository repository;

  Future<Either<Failure, void>> execute([LogoutParams? params]) async {
    // Additional business logic before logout
    await _clearLocalData();
    await _logLogoutEvent();

    return await repository.logout();
  }

  Future<void> _clearLocalData() async {
    // Clear any local data that should be removed on logout
    // This could include cached data, preferences, etc.
  }

  Future<void> _logLogoutEvent() async {
    // Log logout event for analytics
    // This could be sent to analytics service
  }
}

class LogoutParams {
  const LogoutParams({this.clearCache = true, this.revokeTokens = true});
  final bool clearCache;
  final bool revokeTokens;
}
