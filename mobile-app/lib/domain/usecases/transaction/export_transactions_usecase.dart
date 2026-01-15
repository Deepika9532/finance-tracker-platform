import 'package:dartz/dartz.dart';
import 'dart:convert';
import 'package:finance_tracker_mobile/domain/repositories/transaction_repository.dart';
import 'package:finance_tracker_mobile/domain/entities/transaction.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';

class ExportTransactionsUseCase {
  ExportTransactionsUseCase(this.repository);
  final TransactionRepository repository;

  Future<Either<Failure, String>> execute(
    ExportTransactionsParams params,
  ) async {
    // Validate export parameters
    final validationResult = _validateExportParams(params);
    if (validationResult != null) {
      return Left(validationResult);
    }

    // Get transactions
    final result = await repository.exportTransactions(
      startDate: params.startDate,
      endDate: params.endDate,
    );

    return result.fold((failure) => Left(failure), (transactions) async {
      // Format data based on export type
      final formattedData = _formatExportData(transactions, params.format);

      // Generate export file
      final exportResult = await _generateExportFile(
        formattedData,
        params.format,
      );

      // Log export event
      await _logExportEvent(params.format, transactions.length);

      return Right(exportResult);
    });
  }

  ValidationFailure? _validateExportParams(ExportTransactionsParams params) {
    if (params.startDate != null && params.endDate != null) {
      if (params.endDate!.isBefore(params.startDate!)) {
        return const ValidationFailure(
          message: 'End date cannot be before start date',
        );
      }
    }

    return null;
  }

  String _formatExportData(
    List<Transaction> transactions,
    ExportFormat format,
  ) {
    switch (format) {
      case ExportFormat.csv:
        return _formatAsCsv(transactions);
      case ExportFormat.json:
        return _formatAsJson(transactions);
      case ExportFormat.pdf:
        return _formatAsPdf(transactions);
      default:
        return _formatAsCsv(transactions);
    }
  }

  String _formatAsCsv(List<Transaction> transactions) {
    final csvBuffer = StringBuffer();

    // Add header
    csvBuffer.writeln('Date,Description,Amount,Category ID,Type');

    // Add rows
    for (final transaction in transactions) {
      csvBuffer.writeln(
        '${transaction.date.toIso8601String()},'
        '${_escapeCsvField(transaction.description ?? 'Transaction')},'
        '${transaction.amount},'
        '${_escapeCsvField(transaction.categoryId)},'
        '${transaction.type.toString().split('.').last}',
      );
    }

    return csvBuffer.toString();
  }

  String _formatAsJson(List<Transaction> transactions) {
    final jsonList = transactions.map((t) => t.toJson()).toList();
    return json.encode(jsonList);
  }

  String _formatAsPdf(List<Transaction> transactions) {
    // PDF generation would be implemented with a PDF library
    // For now, return a placeholder
    return 'PDF content would be generated here';
  }

  String _escapeCsvField(String field) {
    if (field.contains(',') || field.contains('"') || field.contains('\n')) {
      return '"${field.replaceAll('"', '""')}"';
    }
    return field;
  }

  Future<String> _generateExportFile(String data, ExportFormat format) async {
    // Generate file and return path
    // This would use a file system or storage service
    final timestamp = DateTime.now().millisecondsSinceEpoch;
    return '/exports/transactions_$timestamp.${format.extension}';
  }

  Future<void> _logExportEvent(ExportFormat format, int count) async {
    // Log export event for analytics
  }
}

class ExportTransactionsParams {
  const ExportTransactionsParams({
    this.startDate,
    this.endDate,
    this.format = ExportFormat.csv,
    this.includeReceipts = false,
  });
  final DateTime? startDate;
  final DateTime? endDate;
  final ExportFormat format;
  final bool includeReceipts;
}

enum ExportFormat {
  csv('csv'),
  json('json'),
  pdf('pdf'),
  excel('xlsx');

  final String extension;
  const ExportFormat(this.extension);
}
