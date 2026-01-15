enum PaymentMethod {
  cash,
  creditCard,
  debitCard,
  bankTransfer,
  digitalWallet,
  check,
  other,
}

extension PaymentMethodExtension on PaymentMethod {
  String get name {
    switch (this) {
      case PaymentMethod.cash:
        return 'Cash';
      case PaymentMethod.creditCard:
        return 'Credit Card';
      case PaymentMethod.debitCard:
        return 'Debit Card';
      case PaymentMethod.bankTransfer:
        return 'Bank Transfer';
      case PaymentMethod.digitalWallet:
        return 'Digital Wallet';
      case PaymentMethod.check:
        return 'Check';
      case PaymentMethod.other:
        return 'Other';
    }
  }

  static PaymentMethod fromString(String method) {
    switch (method.toLowerCase()) {
      case 'cash':
        return PaymentMethod.cash;
      case 'credit card':
      case 'creditcard':
        return PaymentMethod.creditCard;
      case 'debit card':
      case 'debitcard':
        return PaymentMethod.debitCard;
      case 'bank transfer':
      case 'banktransfer':
        return PaymentMethod.bankTransfer;
      case 'digital wallet':
      case 'digitalwallet':
        return PaymentMethod.digitalWallet;
      case 'check':
        return PaymentMethod.check;
      default:
        return PaymentMethod.other;
    }
  }
}
