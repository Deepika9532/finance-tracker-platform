class CreateTransactionParams {

  CreateTransactionParams({
    required this.title,
    required this.amount,
    required this.categoryId,
    required this.date,
    this.description,
    this.paymentMethod,
    this.isRecurring = false,
  });
  final String title;
  final double amount;
  final String categoryId;
  final DateTime date;
  final String? description;
  final String? paymentMethod;
  final bool isRecurring;
}

class UpdateTransactionParams {

  UpdateTransactionParams({
    required this.transactionId,
    this.title,
    this.amount,
    this.categoryId,
    this.date,
    this.description,
  });
  final String transactionId;
  final String? title;
  final double? amount;
  final String? categoryId;
  final DateTime? date;
  final String? description;
}
