import 'package:intl/intl.dart';

/// Currency utilities for formatting, parsing, and conversion
class CurrencyUtils {
  // ============================================================================
  // CURRENCY FORMATTING
  // ============================================================================

  /// Format amount as currency
  static String format(
    double amount, {
    String symbol = '\$',
    int decimalDigits = 2,
    String locale = 'en_US',
  }) {
    final formatter = NumberFormat.currency(
      symbol: symbol,
      decimalDigits: decimalDigits,
      locale: locale,
    );
    return formatter.format(amount);
  }

  /// Format amount with currency code (e.g., "USD 1,234.56")
  static String formatWithCode(
    double amount, {
    String currencyCode = 'USD',
    int decimalDigits = 2,
    String locale = 'en_US',
  }) {
    final formatter = NumberFormat.currency(
      symbol: '',
      decimalDigits: decimalDigits,
      locale: locale,
    );
    return '$currencyCode ${formatter.format(amount).trim()}';
  }

  /// Format as compact currency (e.g., "$1.2K", "$1.5M")
  static String formatCompact(
    double amount, {
    String symbol = '\$',
    String locale = 'en_US',
  }) {
    final formatter = NumberFormat.compactCurrency(
      symbol: symbol,
      locale: locale,
    );
    return formatter.format(amount);
  }

  /// Format without symbol
  static String formatWithoutSymbol(
    double amount, {
    int decimalDigits = 2,
    String locale = 'en_US',
  }) {
    final formatter = NumberFormat.currency(
      symbol: '',
      decimalDigits: decimalDigits,
      locale: locale,
    );
    return formatter.format(amount).trim();
  }

  /// Format with custom thousand separator
  static String formatCustom(
    double amount, {
    String symbol = '\$',
    int decimalDigits = 2,
    String thousandSeparator = ',',
    String decimalSeparator = '.',
  }) {
    final parts = amount.toStringAsFixed(decimalDigits).split('.');
    final integerPart = parts[0];
    final decimalPart = parts.length > 1 ? parts[1] : '';

    // Add thousand separators
    final formattedInteger = integerPart.replaceAllMapped(
      RegExp(r'(\d{1,3})(?=(\d{3})+(?!\d))'),
      (Match match) => '${match[1]}$thousandSeparator',
    );

    if (decimalDigits > 0) {
      return '$symbol$formattedInteger$decimalSeparator$decimalPart';
    } else {
      return '$symbol$formattedInteger';
    }
  }

  // ============================================================================
  // CURRENCY PARSING
  // ============================================================================

  /// Parse currency string to double
  static double? parse(String value) {
    try {
      // Remove all non-numeric characters except dots and minus
      final cleaned = value.replaceAll(RegExp(r'[^\d.-]'), '');
      return double.tryParse(cleaned);
    } catch (e) {
      return null;
    }
  }

  /// Parse with specific currency symbol
  static double? parseWithSymbol(String value, String symbol) {
    try {
      final cleaned = value.replaceAll(symbol, '').trim();
      return parse(cleaned);
    } catch (e) {
      return null;
    }
  }

  // ============================================================================
  // CURRENCY CONVERSION
  // ============================================================================

  /// Convert currency amount with exchange rate
  static double convert(double amount, double exchangeRate) {
    return amount * exchangeRate;
  }

  /// Convert and format currency
  static String convertAndFormat(
    double amount,
    double exchangeRate, {
    String targetSymbol = '\$',
    int decimalDigits = 2,
    String locale = 'en_US',
  }) {
    final converted = convert(amount, exchangeRate);
    return format(
      converted,
      symbol: targetSymbol,
      decimalDigits: decimalDigits,
      locale: locale,
    );
  }

  // ============================================================================
  // CALCULATIONS
  // ============================================================================

  /// Calculate percentage of amount
  static double calculatePercentage(double amount, double percentage) {
    return (amount * percentage) / 100;
  }

  /// Add percentage to amount
  static double addPercentage(double amount, double percentage) {
    return amount + calculatePercentage(amount, percentage);
  }

  /// Subtract percentage from amount
  static double subtractPercentage(double amount, double percentage) {
    return amount - calculatePercentage(amount, percentage);
  }

  /// Calculate discount
  static double calculateDiscount(
    double originalPrice,
    double discountPercent,
  ) {
    return originalPrice - calculatePercentage(originalPrice, discountPercent);
  }

  /// Calculate tax
  static double calculateTax(double amount, double taxRate) {
    return calculatePercentage(amount, taxRate);
  }

  /// Calculate total with tax
  static double calculateTotalWithTax(double amount, double taxRate) {
    return amount + calculateTax(amount, taxRate);
  }

  /// Calculate tip
  static double calculateTip(double amount, double tipPercent) {
    return calculatePercentage(amount, tipPercent);
  }

  /// Calculate total with tip
  static double calculateTotalWithTip(double amount, double tipPercent) {
    return amount + calculateTip(amount, tipPercent);
  }

  /// Split amount among people
  static double splitAmount(double amount, int people) {
    if (people <= 0) return 0;
    return amount / people;
  }

  /// Calculate profit margin
  static double calculateProfitMargin(double revenue, double cost) {
    if (revenue == 0) return 0;
    return ((revenue - cost) / revenue) * 100;
  }

  /// Calculate markup percentage
  static double calculateMarkup(double cost, double sellingPrice) {
    if (cost == 0) return 0;
    return ((sellingPrice - cost) / cost) * 100;
  }

  /// Round to nearest cent
  static double roundToCent(double amount) {
    return (amount * 100).round() / 100;
  }

  /// Round up to nearest dollar
  static double roundUpToDollar(double amount) {
    return amount.ceil().toDouble();
  }

  /// Round down to nearest dollar
  static double roundDownToDollar(double amount) {
    return amount.floor().toDouble();
  }

  // ============================================================================
  // COMPARISON
  // ============================================================================

  /// Compare two amounts (accounting for floating point errors)
  static bool areEqual(
    double amount1,
    double amount2, {
    double tolerance = 0.01,
  }) {
    return (amount1 - amount2).abs() < tolerance;
  }

  /// Check if amount is positive
  static bool isPositive(double amount) {
    return amount > 0;
  }

  /// Check if amount is negative
  static bool isNegative(double amount) {
    return amount < 0;
  }

  /// Check if amount is zero
  static bool isZero(double amount, {double tolerance = 0.01}) {
    return amount.abs() < tolerance;
  }

  // ============================================================================
  // VALIDATION
  // ============================================================================

  /// Validate currency string
  static bool isValidCurrencyString(String value) {
    final regex = RegExp(r'^\$?\d{1,3}(,\d{3})*(\.\d{2})?$');
    return regex.hasMatch(value);
  }

  /// Validate amount is within budget
  static bool isWithinBudget(double amount, double budget) {
    return amount <= budget;
  }

  /// Validate minimum amount
  static bool meetsMinimum(double amount, double minimum) {
    return amount >= minimum;
  }

  // ============================================================================
  // CURRENCY SYMBOLS & CODES
  // ============================================================================

  /// Get currency symbol by code
  static String getSymbolByCode(String currencyCode) {
    final symbols = {
      'USD': '\$',
      'EUR': '€',
      'GBP': '£',
      'JPY': '¥',
      'CNY': '¥',
      'INR': '₹',
      'AUD': 'A\$',
      'CAD': 'C\$',
      'CHF': 'CHF',
      'NZD': 'NZ\$',
      'SGD': 'S\$',
      'HKD': 'HK\$',
      'SEK': 'kr',
      'NOK': 'kr',
      'DKK': 'kr',
      'RUB': '₽',
      'BRL': 'R\$',
      'MXN': 'Mex\$',
      'ZAR': 'R',
      'AED': 'د.إ',
      'SAR': '﷼',
      'KRW': '₩',
      'TRY': '₺',
      'PLN': 'zł',
      'THB': '฿',
      'IDR': 'Rp',
      'MYR': 'RM',
      'PHP': '₱',
      'VND': '₫',
    };

    return symbols[currencyCode.toUpperCase()] ?? currencyCode;
  }

  /// Get currency name by code
  static String getNameByCode(String currencyCode) {
    final names = {
      'USD': 'US Dollar',
      'EUR': 'Euro',
      'GBP': 'British Pound',
      'JPY': 'Japanese Yen',
      'CNY': 'Chinese Yuan',
      'INR': 'Indian Rupee',
      'AUD': 'Australian Dollar',
      'CAD': 'Canadian Dollar',
      'CHF': 'Swiss Franc',
      'NZD': 'New Zealand Dollar',
      'SGD': 'Singapore Dollar',
      'HKD': 'Hong Kong Dollar',
      'SEK': 'Swedish Krona',
      'NOK': 'Norwegian Krone',
      'DKK': 'Danish Krone',
      'RUB': 'Russian Ruble',
      'BRL': 'Brazilian Real',
      'MXN': 'Mexican Peso',
      'ZAR': 'South African Rand',
      'AED': 'UAE Dirham',
      'SAR': 'Saudi Riyal',
      'KRW': 'South Korean Won',
      'TRY': 'Turkish Lira',
      'PLN': 'Polish Zloty',
      'THB': 'Thai Baht',
      'IDR': 'Indonesian Rupiah',
      'MYR': 'Malaysian Ringgit',
      'PHP': 'Philippine Peso',
      'VND': 'Vietnamese Dong',
    };

    return names[currencyCode.toUpperCase()] ?? currencyCode;
  }

  /// Get list of supported currencies
  static List<CurrencyInfo> getSupportedCurrencies() {
    return [
      CurrencyInfo(code: 'USD', name: 'US Dollar', symbol: '\$'),
      CurrencyInfo(code: 'EUR', name: 'Euro', symbol: '€'),
      CurrencyInfo(code: 'GBP', name: 'British Pound', symbol: '£'),
      CurrencyInfo(code: 'JPY', name: 'Japanese Yen', symbol: '¥'),
      CurrencyInfo(code: 'CNY', name: 'Chinese Yuan', symbol: '¥'),
      CurrencyInfo(code: 'INR', name: 'Indian Rupee', symbol: '₹'),
      CurrencyInfo(code: 'AUD', name: 'Australian Dollar', symbol: 'A\$'),
      CurrencyInfo(code: 'CAD', name: 'Canadian Dollar', symbol: 'C\$'),
      CurrencyInfo(code: 'CHF', name: 'Swiss Franc', symbol: 'CHF'),
      CurrencyInfo(code: 'NZD', name: 'New Zealand Dollar', symbol: 'NZ\$'),
      CurrencyInfo(code: 'SGD', name: 'Singapore Dollar', symbol: 'S\$'),
      CurrencyInfo(code: 'HKD', name: 'Hong Kong Dollar', symbol: 'HK\$'),
      CurrencyInfo(code: 'SEK', name: 'Swedish Krona', symbol: 'kr'),
      CurrencyInfo(code: 'NOK', name: 'Norwegian Krone', symbol: 'kr'),
      CurrencyInfo(code: 'DKK', name: 'Danish Krone', symbol: 'kr'),
      CurrencyInfo(code: 'RUB', name: 'Russian Ruble', symbol: '₽'),
      CurrencyInfo(code: 'BRL', name: 'Brazilian Real', symbol: 'R\$'),
      CurrencyInfo(code: 'MXN', name: 'Mexican Peso', symbol: 'Mex\$'),
      CurrencyInfo(code: 'ZAR', name: 'South African Rand', symbol: 'R'),
      CurrencyInfo(code: 'AED', name: 'UAE Dirham', symbol: 'د.إ'),
      CurrencyInfo(code: 'SAR', name: 'Saudi Riyal', symbol: '﷼'),
      CurrencyInfo(code: 'KRW', name: 'South Korean Won', symbol: '₩'),
      CurrencyInfo(code: 'TRY', name: 'Turkish Lira', symbol: '₺'),
      CurrencyInfo(code: 'PLN', name: 'Polish Zloty', symbol: 'zł'),
      CurrencyInfo(code: 'THB', name: 'Thai Baht', symbol: '฿'),
      CurrencyInfo(code: 'IDR', name: 'Indonesian Rupiah', symbol: 'Rp'),
      CurrencyInfo(code: 'MYR', name: 'Malaysian Ringgit', symbol: 'RM'),
      CurrencyInfo(code: 'PHP', name: 'Philippine Peso', symbol: '₱'),
      CurrencyInfo(code: 'VND', name: 'Vietnamese Dong', symbol: '₫'),
    ];
  }

  // ============================================================================
  // DISPLAY HELPERS
  // ============================================================================

  /// Format for display in lists (compact format for large amounts)
  static String formatForDisplay(double amount, {String symbol = '\$'}) {
    if (amount.abs() >= 1000000) {
      return formatCompact(amount, symbol: symbol);
    }
    return format(amount, symbol: symbol);
  }

  /// Format with sign (+ or -)
  static String formatWithSign(double amount, {String symbol = '\$'}) {
    final sign = amount >= 0 ? '+' : '';
    return '$sign${format(amount, symbol: symbol)}';
  }

  /// Format difference between two amounts
  static String formatDifference(
    double newAmount,
    double oldAmount, {
    String symbol = '\$',
    bool showPercentage = true,
  }) {
    final difference = newAmount - oldAmount;
    final percentage = oldAmount != 0 ? (difference / oldAmount) * 100 : 0;

    final formattedDiff = formatWithSign(difference, symbol: symbol);

    if (showPercentage) {
      final sign = percentage >= 0 ? '+' : '';
      return '$formattedDiff ($sign${percentage.toStringAsFixed(1)}%)';
    }

    return formattedDiff;
  }
}

/// Currency information model
class CurrencyInfo {

  CurrencyInfo({required this.code, required this.name, required this.symbol});

  factory CurrencyInfo.fromJson(Map<String, dynamic> json) => CurrencyInfo(
        code: json['code'] as String,
        name: json['name'] as String,
        symbol: json['symbol'] as String,
      );
  final String code;
  final String name;
  final String symbol;

  @override
  String toString() => '$code - $name ($symbol)';

  Map<String, dynamic> toJson() => {
        'code': code,
        'name': name,
        'symbol': symbol,
      };
}

/// Extension on double for currency operations
extension CurrencyExtension on double {
  /// Format as currency
  String toCurrency({String symbol = '\$', int decimalDigits = 2}) {
    return CurrencyUtils.format(
      this,
      symbol: symbol,
      decimalDigits: decimalDigits,
    );
  }

  /// Format as compact currency
  String toCompactCurrency({String symbol = '\$'}) {
    return CurrencyUtils.formatCompact(this, symbol: symbol);
  }

  /// Round to cent
  double roundToCent() {
    return CurrencyUtils.roundToCent(this);
  }

  /// Calculate percentage
  double percentOf(double total) {
    if (total == 0) return 0;
    return (this / total) * 100;
  }

  /// Add percentage
  double addPercent(double percentage) {
    return CurrencyUtils.addPercentage(this, percentage);
  }

  /// Subtract percentage
  double subtractPercent(double percentage) {
    return CurrencyUtils.subtractPercentage(this, percentage);
  }
}
