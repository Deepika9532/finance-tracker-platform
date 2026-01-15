import 'package:dartz/dartz.dart';
import 'package:finance_tracker_mobile/domain/entities/transaction.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';

abstract class TransactionRepository {
  // CRUD Operations
  Future<Either<Failure, List<Transaction>>> getTransactions({
    int? page,
    int? limit,
    DateTime? startDate,
    DateTime? endDate,
    String? categoryId,
  });

  Future<Either<Failure, Transaction>> getTransaction(String id);
  Future<Either<Failure, Transaction>> createTransaction(
    Map<String, dynamic> transactionData,
  );
  Future<Either<Failure, Transaction>> updateTransaction({
    required String id,
    required Map<String, dynamic> updates,
  });
  Future<Either<Failure, void>> deleteTransaction(String id);

  // Search Operations
  Future<Either<Failure, List<Transaction>>> searchTransactions(
    String query, {
    int? page,
    int? limit,
  });

  // Aggregation Operations
  Future<Either<Failure, double>> getTotalSpending({
    DateTime? startDate,
    DateTime? endDate,
    String? categoryId,
  });

  Future<Either<Failure, double>> getTotalIncome({
    DateTime? startDate,
    DateTime? endDate,
  });

  Future<Either<Failure, List<Transaction>>> getRecentTransactions({
    int limit = 10,
  });

  // Recurring Transactions
  Future<Either<Failure, List<Transaction>>> getRecurringTransactions();
  Future<Either<Failure, Transaction>> createRecurringTransaction({
    required Map<String, dynamic> transactionData,
    required Map<String, dynamic> recurrencePattern,
  });

  // Bulk Operations
  Future<Either<Failure, void>> importTransactions(
    List<Map<String, dynamic>> transactions,
  );
  Future<Either<Failure, List<Transaction>>> exportTransactions({
    DateTime? startDate,
    DateTime? endDate,
  });

  // Cache Management
  Future<Either<Failure, void>> clearCache();
}
