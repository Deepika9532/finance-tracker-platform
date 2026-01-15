import '../../lib/domain/entities/transaction.dart';

class TransactionFixture {
  static Transaction createTransaction({
    String? id,
    double? amount,
    TransactionType? type,
    String? categoryId,
    String? accountId,
    DateTime? date,
    String? description,
  }) {
    return Transaction(
      id: id ?? '1',
      amount: amount ?? 100.0,
      type: type ?? TransactionType.expense,
      categoryId: categoryId ?? 'food',
      accountId: accountId ?? 'checking',
      date: date ?? DateTime.now(),
      description: description ?? 'Sample transaction',
    );
  }

  static List<Transaction> createTransactionList(int count) {
    return List.generate(count, (index) {
      return createTransaction(
        id: '${index + 1}',
        amount: (index + 1) * 10.0,
        description: 'Transaction ${index + 1}',
      );
    });
  }
}
