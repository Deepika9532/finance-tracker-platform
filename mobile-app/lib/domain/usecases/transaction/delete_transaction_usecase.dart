import 'package:dartz/dartz.dart';
import 'package:finance_tracker_mobile/domain/repositories/transaction_repository.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';
import 'package:finance_tracker_mobile/domain/entities/transaction.dart';

class DeleteTransactionUseCase {

  DeleteTransactionUseCase(this.repository);
  final TransactionRepository repository;

  Future<Either<Failure, void>> execute(
      DeleteTransactionParams params,
      ) async {
    // Validate transaction ID
    if (params.transactionId.isEmpty) {
      return const Left(ValidationFailure(message: 'Transaction ID is required'));
    }

    // Check if transaction exists
    final existingTransaction =
    await repository.getTransaction(params.transactionId);

    return existingTransaction.fold(
          (failure) => Left(failure),
          (transaction) async {
        // Log deletion for audit
        await _logTransactionDeletion(transaction);

        // Delete transaction
        return await repository.deleteTransaction(params.transactionId);
      },
    );
  }

  Future<void> _logTransactionDeletion(Transaction transaction) async {
    // Log transaction deletion for audit purposes
    // This could be sent to audit log service
  }
}

class DeleteTransactionParams {

  const DeleteTransactionParams({
    required this.transactionId,
    this.reason,
    this.deleteRecurring = false,
  });
  final String transactionId;
  final String? reason;
  final bool deleteRecurring;
}