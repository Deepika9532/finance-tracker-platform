import 'package:dartz/dartz.dart';
import 'package:finance_tracker_mobile/domain/repositories/transaction_repository.dart';
import 'package:finance_tracker_mobile/domain/entities/transaction.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';

class FilterTransactionsUseCase {

  FilterTransactionsUseCase(this.repository);
  final TransactionRepository repository;

  Future<Either<Failure, List<Transaction>>> execute(
    FilterTransactionsParams params,
  ) async {
    // Validate filters
    final validationResult = _validateFilters(params);
    if (validationResult != null) {
      return Left(validationResult);
    }

    // Apply filters
    return await repository.getTransactions(
      page: params.page,
      limit: params.limit,
      startDate: params.startDate,
      endDate: params.endDate,
      categoryId: params.categoryId,
    );
  }

  ValidationFailure? _validateFilters(FilterTransactionsParams params) {
    // Validate date range
    if (params.startDate != null && params.endDate != null) {
      if (params.endDate!.isBefore(params.startDate!)) {
        return const ValidationFailure(
            message: 'End date cannot be before start date');
      }

      const maxRange = Duration(days: 365 * 5); // 5 years max
      if (params.endDate!.difference(params.startDate!) > maxRange) {
        return const ValidationFailure(
            message: 'Date range cannot exceed 5 years');
      }
    }

    // Validate amount range
    if (params.minAmount != null && params.maxAmount != null) {
      if (params.maxAmount! < params.minAmount!) {
        return const ValidationFailure(
            message: 'Max amount cannot be less than min amount');
      }
    }

    return null;
  }
}

class FilterTransactionsParams {

  const FilterTransactionsParams({
    this.page,
    this.limit = 50,
    this.startDate,
    this.endDate,
    this.categoryId,
    this.type,
    this.minAmount,
    this.maxAmount,
    this.paymentMethod,
    this.searchQuery,
    this.tags,
  });
  final int? page;
  final int? limit;
  final DateTime? startDate;
  final DateTime? endDate;
  final String? categoryId;
  final String? type;
  final double? minAmount;
  final double? maxAmount;
  final String? paymentMethod;
  final String? searchQuery;
  final List<String>? tags;
}
