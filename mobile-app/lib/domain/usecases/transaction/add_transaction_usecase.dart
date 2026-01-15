import 'package:dartz/dartz.dart';
import 'package:finance_tracker_mobile/domain/repositories/transaction_repository.dart';
import 'package:finance_tracker_mobile/domain/entities/transaction.dart';
import 'package:finance_tracker_mobile/domain/entities/recurrence_pattern.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';

class AddTransactionUseCase {
  AddTransactionUseCase(this.repository);
  final TransactionRepository repository;

  Future<Either<Failure, Transaction>> execute(
    AddTransactionParams params,
  ) async {
    // Validate transaction data
    final validationResult = _validateTransaction(params);
    if (validationResult != null) {
      return Left(validationResult);
    }

    // Prepare transaction data
    final transactionData = _prepareTransactionData(params);

    // Add transaction
    final result = await repository.createTransaction(transactionData);

    // Log transaction creation
    await _logTransactionCreation(params.type);

    return result;
  }

  ValidationFailure? _validateTransaction(AddTransactionParams params) {
    if (params.title.isEmpty) {
      return const ValidationFailure(message: 'Title is required');
    }

    if (params.amount <= 0) {
      return const ValidationFailure(message: 'Amount must be greater than 0');
    }

    if (params.categoryId.isEmpty) {
      return const ValidationFailure(message: 'Category is required');
    }

    if (params.date.isAfter(DateTime.now().add(const Duration(days: 1)))) {
      return const ValidationFailure(message: 'Date cannot be in the future');
    }

    return null;
  }

  Map<String, dynamic> _prepareTransactionData(AddTransactionParams params) {
    return {
      'title': params.title,
      'description': params.description ?? '',
      'amount': params.amount,
      'type': params.type,
      'date': params.date.toIso8601String(),
      'category_id': params.categoryId,
      'payment_method': params.paymentMethod ?? 'cash',
      'location': params.location,
      'receipt_url': params.receiptUrl,
      'tags': params.tags,
      'is_recurring': params.isRecurring,
      if (params.isRecurring && params.recurrencePattern != null)
        'recurrence_pattern': params.recurrencePattern!.toJson(),
    };
  }

  Future<void> _logTransactionCreation(String type) async {
    // Log transaction creation for analytics
    // This could be sent to analytics service
  }
}

class AddTransactionParams {
  const AddTransactionParams({
    required this.title,
    this.description,
    required this.amount,
    required this.type,
    required this.date,
    required this.categoryId,
    this.paymentMethod,
    this.location,
    this.receiptUrl,
    this.tags = const [],
    this.isRecurring = false,
    this.recurrencePattern,
  });
  final String title;
  final String? description;
  final double amount;
  final String type; // 'income' or 'expense'
  final DateTime date;
  final String categoryId;
  final String? paymentMethod;
  final String? location;
  final String? receiptUrl;
  final List<String> tags;
  final bool isRecurring;
  final RecurrencePattern? recurrencePattern;
}
