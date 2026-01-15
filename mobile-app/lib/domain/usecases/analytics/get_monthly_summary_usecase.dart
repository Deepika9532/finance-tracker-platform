import 'package:dartz/dartz.dart';
import 'package:finance_tracker_mobile/domain/repositories/analytics_repository.dart';
import 'package:finance_tracker_mobile/domain/entities/analytics.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';

class GetMonthlySummaryUseCase {

  GetMonthlySummaryUseCase(this.repository);
  final AnalyticsRepository repository;

  Future<Either<Failure, MonthlySummary>> execute(
      GetMonthlySummaryParams params,
      ) async {
    // Validate year and month
    final validationResult = _validateParams(params);
    if (validationResult != null) {
      return Left(validationResult);
    }

    // Get monthly summary
    return await repository.getMonthlySummary(
      year: params.year,
      month: params.month,
    );
  }

  Failure? _validateParams(GetMonthlySummaryParams params) {
    if (params.year != null) {
      if (params.year! < 2000 || params.year! > DateTime.now().year + 1) {
        return ValidationFailure(
          message: 'Year must be between 2000 and ${DateTime.now().year + 1}',
        );
      }
    }

    if (params.month != null) {
      if (params.month! < 1 || params.month! > 12) {
        return const ValidationFailure(message: 'Month must be between 1 and 12');
      }

      // Check if month is in the future
      final now = DateTime.now();
      if (params.year != null &&
          (params.year! > now.year ||
              (params.year! == now.year && params.month! > now.month))) {
        return const ValidationFailure(message: 'Cannot get summary for future month');
      }
    }

    return null;
  }
}

class GetMonthlySummaryParams {

  const GetMonthlySummaryParams({this.year, this.month});

  factory GetMonthlySummaryParams.currentMonth() {
    final now = DateTime.now();
    return GetMonthlySummaryParams(year: now.year, month: now.month);
  }

  factory GetMonthlySummaryParams.previousMonth() {
    final now = DateTime.now();
    final previousMonth = DateTime(now.year, now.month - 1, 1);
    return GetMonthlySummaryParams(
      year: previousMonth.year,
      month: previousMonth.month,
    );
  }
  final int? year;
  final int? month;
}

enum SummaryType { income, expense, savings }