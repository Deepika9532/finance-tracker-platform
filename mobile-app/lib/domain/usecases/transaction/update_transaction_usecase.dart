import 'package:dartz/dartz.dart';
import 'package:finance_tracker_mobile/domain/repositories/transaction_repository.dart';
import 'package:finance_tracker_mobile/domain/entities/transaction.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';

class UpdateTransactionUseCase {
  UpdateTransactionUseCase(this.repository);
  final TransactionRepository repository;

  Future<Either<Failure, Transaction>> execute(
    UpdateTransactionParams params,
  ) async {
    // Validate transaction ID
    if (params.transactionId.isEmpty) {
      return const Left(
        ValidationFailure(message: 'Transaction ID is required'),
      );
    }

    // Validate update data
    final validationResult = _validateUpdates(params.updates);
    if (validationResult != null) {
      return Left(validationResult);
    }

    // Check if transaction exists
    final existingTransaction = await repository.getTransaction(
      params.transactionId,
    );

    return existingTransaction.fold((failure) => Left(failure), (
      transaction,
    ) async {
      // Prepare updates
      final updates = _prepareUpdates(params.updates, transaction);

      // Update transaction
      return await repository.updateTransaction(
        id: params.transactionId,
        updates: updates,
      );
    });
  }

  ValidationFailure? _validateUpdates(Map<String, dynamic> updates) {
    if (updates.containsKey('amount') && updates['amount'] <= 0) {
      return const ValidationFailure(message: 'Amount must be greater than 0');
    }

    if (updates.containsKey('description') &&
        (updates['description'] as String?).toString().isEmpty) {
      return const ValidationFailure(message: 'Description cannot be empty');
    }

    if (updates.containsKey('date')) {
      final date = updates['date'] as DateTime;
      if (date.isAfter(DateTime.now().add(const Duration(days: 1)))) {
        return const ValidationFailure(message: 'Date cannot be in the future');
      }
    }

    return null;
  }

  Map<String, dynamic> _prepareUpdates(
    Map<String, dynamic> updates,
    Transaction existingTransaction,
  ) {
    final preparedUpdates = <String, dynamic>{};

    // Only include fields that are actually changing
    if (updates.containsKey('amount') &&
        updates['amount'] != existingTransaction.amount) {
      preparedUpdates['amount'] = updates['amount'];
    }

    if (updates.containsKey('categoryId') &&
        updates['categoryId'] != existingTransaction.categoryId) {
      preparedUpdates['category_id'] = updates['categoryId'];
    }

    if (updates.containsKey('date') &&
        updates['date'] != existingTransaction.date) {
      preparedUpdates['date'] = (updates['date'] as DateTime).toIso8601String();
    }

    if (updates.containsKey('description') &&
        updates['description'] != existingTransaction.description) {
      preparedUpdates['description'] = updates['description'];
    }

    return preparedUpdates;
  }
}

class UpdateTransactionParams {
  const UpdateTransactionParams({
    required this.transactionId,
    required this.updates,
  });
  final String transactionId;
  final Map<String, dynamic> updates;
}
