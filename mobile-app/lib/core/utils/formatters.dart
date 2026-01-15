import 'package:flutter/services.dart';
import 'package:intl/intl.dart';

/// ============================================================================
/// GENERAL FORMATTERS (PURE UTILS)
/// ============================================================================
class Formatters {
  // ===========================================================================
  // PHONE
  // ===========================================================================

  static String formatUsPhoneNumber(String phoneNumber) {
    final digitsOnly = phoneNumber.replaceAll(RegExp(r'\D'), '');
    if (digitsOnly.length == 10) {
      return '(${digitsOnly.substring(0, 3)}) '
          '${digitsOnly.substring(3, 6)}-${digitsOnly.substring(6)}';
    }
    return phoneNumber;
  }

  static String formatInternationalPhoneNumber(
    String phoneNumber, {
    String? countryCode,
  }) {
    final digitsOnly = phoneNumber.replaceAll(RegExp(r'\D'), '');
    return countryCode != null ? '+$countryCode $digitsOnly' : phoneNumber;
  }

  // ===========================================================================
  // CREDIT CARD
  // ===========================================================================

  static String formatCreditCard(String cardNumber) {
    final digitsOnly = cardNumber.replaceAll(RegExp(r'\D'), '');
    final buffer = StringBuffer();

    for (int i = 0; i < digitsOnly.length; i++) {
      if (i > 0 && i % 4 == 0) buffer.write(' ');
      buffer.write(digitsOnly[i]);
    }
    return buffer.toString();
  }

  static String maskCreditCard(String cardNumber) {
    final digitsOnly = cardNumber.replaceAll(RegExp(r'\D'), '');
    if (digitsOnly.length < 4) return cardNumber;

    final lastFour = digitsOnly.substring(digitsOnly.length - 4);
    final masked = 'X' * (digitsOnly.length - 4);
    return formatCreditCard(masked + lastFour);
  }

  // ===========================================================================
  // CURRENCY & NUMBER
  // ===========================================================================

  static String formatCurrency(
    double amount, {
    String symbol = '\$',
    int decimalDigits = 2,
    String locale = 'en_US',
  }) {
    return NumberFormat.currency(
      symbol: symbol,
      decimalDigits: decimalDigits,
      locale: locale,
    ).format(amount);
  }

  static String formatCompactCurrency(
    double amount, {
    String symbol = '\$',
    String locale = 'en_US',
  }) {
    return NumberFormat.compactCurrency(
      symbol: symbol,
      locale: locale,
    ).format(amount);
  }

  static double? parseCurrency(String value) {
    final cleaned = value.replaceAll(RegExp(r'[^\d.-]'), '');
    return double.tryParse(cleaned);
  }

  static String formatNumber(
    num number, {
    int? decimalDigits,
    String locale = 'en_US',
  }) {
    final formatter = NumberFormat(
      '#,##0${decimalDigits != null ? '.${'0' * decimalDigits}' : ''}',
      locale,
    );
    return formatter.format(number);
  }

  static String formatCompactNumber(num number, {String locale = 'en_US'}) {
    return NumberFormat.compact(locale: locale).format(number);
  }

  static String formatPercentage(
    double value, {
    int decimalDigits = 2,
    String locale = 'en_US',
  }) {
    final formatter = NumberFormat.percentPattern(locale)
      ..minimumFractionDigits = decimalDigits
      ..maximumFractionDigits = decimalDigits;
    return formatter.format(value);
  }

  static String formatFileSize(int bytes) {
    if (bytes < 1024) return '$bytes B';
    if (bytes < 1024 * 1024) {
      return '${(bytes / 1024).toStringAsFixed(2)} KB';
    }
    if (bytes < 1024 * 1024 * 1024) {
      return '${(bytes / (1024 * 1024)).toStringAsFixed(2)} MB';
    }
    return '${(bytes / (1024 * 1024 * 1024)).toStringAsFixed(2)} GB';
  }

  // ===========================================================================
  // TEXT
  // ===========================================================================

  static String capitalize(String text) => text.isEmpty
      ? text
      : text[0].toUpperCase() + text.substring(1).toLowerCase();

  static String capitalizeWords(String text) =>
      text.split(' ').map(capitalize).join(' ');

  static String truncate(String text, int maxLength, {String suffix = '...'}) {
    if (text.length <= maxLength) return text;
    return text.substring(0, maxLength - suffix.length) + suffix;
  }

  static String removeExtraSpaces(String text) =>
      text.trim().replaceAll(RegExp(r'\s+'), ' ');

  static String maskText(
    String text, {
    int visibleChars = 4,
    String maskChar = '*',
  }) {
    if (text.length <= visibleChars) return text;
    return maskChar * (text.length - visibleChars) +
        text.substring(text.length - visibleChars);
  }

  static String maskEmail(String email) {
    final parts = email.split('@');
    if (parts.length != 2) return email;
    final username = parts[0];
    final domain = parts[1];
    if (username.length <= 3) return '$username***@$domain';
    return '${username.substring(0, 3)}***@$domain';
  }

  // ===========================================================================
  // DATE & TIME
  // ===========================================================================

  static String formatDate(DateTime date, {String format = 'MM/dd/yyyy'}) =>
      DateFormat(format).format(date);

  static String formatTime(DateTime time, {bool use24Hour = false}) =>
      DateFormat(use24Hour ? 'HH:mm' : 'hh:mm a').format(time);

  static String formatDateTime(
    DateTime dateTime, {
    String format = 'MM/dd/yyyy HH:mm',
  }) =>
      DateFormat(format).format(dateTime);

  // ===========================================================================
  // SLUG & ORDINAL
  // ===========================================================================

  static String toSlug(String text) => text
      .toLowerCase()
      .trim()
      .replaceAll(RegExp(r'[^\w\s-]'), '')
      .replaceAll(RegExp(r'[\s_-]+'), '-')
      .replaceAll(RegExp(r'^-+|-+$'), '');

  static String toOrdinal(int number) {
    if (number % 100 >= 11 && number % 100 <= 13) {
      return '${number}th';
    }
    switch (number % 10) {
      case 1:
        return '${number}st';
      case 2:
        return '${number}nd';
      case 3:
        return '${number}rd';
      default:
        return '${number}th';
    }
  }
}

/// ============================================================================
/// TEXT INPUT FORMATTERS (FLUTTER)
/// ============================================================================

class PhoneNumberFormatter extends TextInputFormatter {
  @override
  TextEditingValue formatEditUpdate(
    TextEditingValue oldValue,
    TextEditingValue newValue,
  ) {
    final digits = newValue.text.replaceAll(RegExp(r'\D'), '');
    if (digits.isEmpty) return newValue.copyWith(text: '');

    String formatted = '';
    if (digits.length >= 1) {
      formatted = '(${digits.substring(0, digits.length.clamp(0, 3))}';
    }
    if (digits.length >= 4) {
      formatted += ') ${digits.substring(3, digits.length.clamp(3, 6))}';
    }
    if (digits.length >= 7) {
      formatted += '-${digits.substring(6, digits.length.clamp(6, 10))}';
    }

    return TextEditingValue(
      text: formatted,
      selection: TextSelection.collapsed(offset: formatted.length),
    );
  }
}

class CreditCardFormatter extends TextInputFormatter {
  @override
  TextEditingValue formatEditUpdate(
    TextEditingValue oldValue,
    TextEditingValue newValue,
  ) {
    final digits = newValue.text.replaceAll(RegExp(r'\D'), '');
    if (digits.isEmpty) return newValue.copyWith(text: '');

    final buffer = StringBuffer();
    for (int i = 0; i < digits.length && i < 16; i++) {
      if (i > 0 && i % 4 == 0) buffer.write(' ');
      buffer.write(digits[i]);
    }

    final formatted = buffer.toString();
    return TextEditingValue(
      text: formatted,
      selection: TextSelection.collapsed(offset: formatted.length),
    );
  }
}

class ExpiryDateFormatter extends TextInputFormatter {
  @override
  TextEditingValue formatEditUpdate(
    TextEditingValue oldValue,
    TextEditingValue newValue,
  ) {
    final digits = newValue.text.replaceAll(RegExp(r'\D'), '');
    if (digits.isEmpty) return newValue.copyWith(text: '');

    String formatted = digits.substring(0, digits.length.clamp(0, 2));
    if (digits.length > 2) {
      formatted += '/${digits.substring(2, digits.length.clamp(2, 4))}';
    }

    return TextEditingValue(
      text: formatted,
      selection: TextSelection.collapsed(offset: formatted.length),
    );
  }
}

/// 💰 Currency Input Formatter (COMBINED + FINAL)
class CurrencyInputFormatter extends TextInputFormatter {

  CurrencyInputFormatter({
    this.symbol = '\$',
    this.decimalDigits = 2,
  });
  final String symbol;
  final int decimalDigits;

  @override
  TextEditingValue formatEditUpdate(
    TextEditingValue oldValue,
    TextEditingValue newValue,
  ) {
    if (newValue.text.isEmpty) {
      return newValue.copyWith(text: '');
    }

    final digitsOnly = newValue.text.replaceAll(RegExp(r'[^\d]'), '');
    if (digitsOnly.isEmpty) {
      return newValue.copyWith(text: '');
    }

    final value = int.parse(digitsOnly) / (10 * decimalDigits).toDouble();

    final formatted =
        '$symbol${Formatters.formatNumber(value, decimalDigits: decimalDigits)}';

    return TextEditingValue(
      text: formatted,
      selection: TextSelection.collapsed(offset: formatted.length),
    );
  }
}

class UpperCaseTextFormatter extends TextInputFormatter {
  @override
  TextEditingValue formatEditUpdate(
    TextEditingValue oldValue,
    TextEditingValue newValue,
  ) =>
      newValue.copyWith(text: newValue.text.toUpperCase());
}

class LowerCaseTextFormatter extends TextInputFormatter {
  @override
  TextEditingValue formatEditUpdate(
    TextEditingValue oldValue,
    TextEditingValue newValue,
  ) =>
      newValue.copyWith(text: newValue.text.toLowerCase());
}

class DecimalNumberFormatter extends TextInputFormatter {
  DecimalNumberFormatter({this.decimalDigits = 2});
  final int decimalDigits;

  @override
  TextEditingValue formatEditUpdate(
    TextEditingValue oldValue,
    TextEditingValue newValue,
  ) {
    if (!RegExp(r'^\d*\.?\d*$').hasMatch(newValue.text)) {
      return oldValue;
    }

    if (newValue.text.contains('.')) {
      final parts = newValue.text.split('.');
      if (parts[1].length > decimalDigits) return oldValue;
    }

    return newValue;
  }
}
