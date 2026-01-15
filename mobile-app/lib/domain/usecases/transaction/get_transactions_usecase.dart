import 'package:dartz/dartz.dart';
import 'package:finance_tracker_mobile/domain/repositories/transaction_repository.dart';
import 'package:finance_tracker_mobile/domain/entities/transaction.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';

class GetTransactionsUseCase {

  GetTransactionsUseCase(this.repository);
  final TransactionRepository repository;

  Future<Either<Failure, List<Transaction>>> execute(
      GetTransactionsParams params,
      ) async {
    // Validate date range if provided
    if (params.startDate != null && params.endDate != null) {
      if (params.endDate!.isBefore(params.startDate!)) {
        return const Left(ValidationFailure(message: 'End date cannot be before start date'));
      }

      const maxRange = Duration(days: 365); // 1 year max
      if (params.endDate!.difference(params.startDate!) > maxRange) {
        return const Left(ValidationFailure(message: 'Date range cannot exceed 1 year'));
      }
    }

    // Validate pagination
    if (params.page != null && params.page! < 1) {
      return const Left(ValidationFailure(message: 'Page must be greater than 0'));
    }

    if (params.limit != null && (params.limit! < 1 || params.limit! > 100)) {
      return const Left(ValidationFailure(message: 'Limit must be between 1 and 100'));
    }

    return await repository.getTransactions(
      page: params.page,
      limit: params.limit,
      startDate: params.startDate,
      endDate: params.endDate,
      categoryId: params.categoryId,
    );
  }
}

class GetTransactionsParams {

  const GetTransactionsParams({
    this.page,
    this.limit = 20,
    this.startDate,
    this.endDate,
    this.categoryId,
    this.searchQuery,
  });
  final int? page;
  final int? limit;
  final DateTime? startDate;
  final DateTime? endDate;
  final String? categoryId;
  final String? searchQuery;
}