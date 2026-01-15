import 'dart:math' as math;

/// Extensions for num (int and double)
extension NumExtensions on num {
  // ============================================================================
  // FORMATTING
  // ============================================================================

  /// Format with thousand separators
  String get formatted {
    return toString().replaceAllMapped(
      RegExp(r'(\d{1,3})(?=(\d{3})+(?!\d))'),
      (Match match) => '${match[1]},',
    );
  }

  /// Format as currency
  String toCurrency({String symbol = '\$', int decimals = 2}) {
    return '$symbol${toStringAsFixed(decimals).replaceAllMapped(RegExp(r'(\d{1,3})(?=(\d{3})+(?!\d))'), (Match match) => '${match[1]},')}';
  }

  /// Format as percentage
  String toPercentage({int decimals = 2}) {
    return '${toStringAsFixed(decimals)}%';
  }

  /// Format as compact (1K, 1M, 1B, etc.)
  String get compact {
    if (this >= 1e9) {
      return '${(this / 1e9).toStringAsFixed(1)}B';
    } else if (this >= 1e6) {
      return '${(this / 1e6).toStringAsFixed(1)}M';
    } else if (this >= 1e3) {
      return '${(this / 1e3).toStringAsFixed(1)}K';
    }
    return toString();
  }

  /// Format as ordinal (1st, 2nd, 3rd, etc.)
  String get ordinal {
    final n = toInt();
    if (n % 100 >= 11 && n % 100 <= 13) {
      return '${n}th';
    }

    switch (n % 10) {
      case 1:
        return '${n}st';
      case 2:
        return '${n}nd';
      case 3:
        return '${n}rd';
      default:
        return '${n}th';
    }
  }

  // ============================================================================
  // MATHEMATICAL OPERATIONS
  // ============================================================================

  /// Check if number is even
  bool get isEven => this % 2 == 0;

  /// Check if number is odd
  bool get isOdd => this % 2 != 0;

  /// Check if number is positive
  bool get isPositive => this > 0;

  /// Check if number is negative
  bool get isNegative => this < 0;

  /// Check if number is zero
  bool get isZero => this == 0;

  /// Get absolute value
  num get absolute => abs();

  /// Square the number
  num get squared => this * this;

  /// Cube the number
  num get cubed => this * this * this;

  /// Get square root
  double get squareRoot => math.sqrt(this);

  /// Get cube root
  double get cubeRoot => math.pow(this, 1 / 3).toDouble();

  /// Power
  num pow(num exponent) => math.pow(this, exponent);

  /// Factorial (for integers)
  int get factorial {
    if (this < 0) throw ArgumentError('Factorial of negative number');
    if (this == 0 || this == 1) return 1;

    int result = 1;
    for (int i = 2; i <= this; i++) {
      result *= i;
    }
    return result;
  }

  // ============================================================================
  // RANGE & CLAMPING
  // ============================================================================

  /// Clamp value between min and max
  num clampValue(num min, num max) => clamp(min, max);

  /// Check if value is in range
  bool inRange(num min, num max) => this >= min && this <= max;

  /// Check if value is between (exclusive)
  bool between(num min, num max) => this > min && this < max;

  /// Map value from one range to another
  double mapToRange({
    required num fromMin,
    required num fromMax,
    required num toMin,
    required num toMax,
  }) {
    return ((this - fromMin) / (fromMax - fromMin)) * (toMax - toMin) + toMin;
  }

  // ============================================================================
  // ROUNDING
  // ============================================================================

  /// Round to decimal places
  double roundToDecimals(int decimals) {
    final multiplier = math.pow(10, decimals);
    return (this * multiplier).round() / multiplier;
  }

  /// Round to nearest multiple
  num roundToNearest(num multiple) {
    return ((this / multiple).round() * multiple).toDouble();
  }

  /// Round up to nearest integer
  int get ceilInt => ceil();

  /// Round down to nearest integer
  int get floorInt => floor();

  // ============================================================================
  // PERCENTAGE CALCULATIONS
  // ============================================================================

  /// Calculate percentage of this number
  num percentOf(num total) {
    if (total == 0) return 0;
    return (this / total) * 100;
  }

  /// Get x percent of this number
  num getPercent(num percent) {
    return (this * percent) / 100;
  }

  /// Add percentage to this number
  num addPercent(num percent) {
    return this + getPercent(percent);
  }

  /// Subtract percentage from this number
  num subtractPercent(num percent) {
    return this - getPercent(percent);
  }

  /// Increase by percentage
  num increaseBy(num percent) => addPercent(percent);

  /// Decrease by percentage
  num decreaseBy(num percent) => subtractPercent(percent);

  // ============================================================================
  // COMPARISON
  // ============================================================================

  /// Check if approximately equal (accounting for floating point errors)
  bool approximatelyEqual(num other, {double tolerance = 0.0001}) {
    return (this - other).abs() < tolerance;
  }

  /// Get closest value from list
  num closestFrom(List<num> values) {
    if (values.isEmpty) return this;

    num closest = values.first;
    double minDiff = (this - values.first).abs().toDouble();

    for (final value in values.skip(1)) {
      final diff = (this - value).abs().toDouble();
      if (diff < minDiff) {
        minDiff = diff;
        closest = value;
      }
    }

    return closest;
  }

  // ============================================================================
  // UTILITIES
  // ============================================================================

  /// Convert to binary string
  String get toBinary => toInt().toRadixString(2);

  /// Convert to hexadecimal string
  String get toHex => toInt().toRadixString(16).toUpperCase();

  /// Convert to octal string
  String get toOctal => toInt().toRadixString(8);

  /// Get sign (-1, 0, or 1)
  int get sign {
    if (this < 0) return -1;
    if (this > 0) return 1;
    return 0;
  }

  /// Convert bytes to human readable format
  String get bytesToSize {
    if (this < 1024) return '$this B';
    if (this < 1024 * 1024) {
      return '${(this / 1024).toStringAsFixed(2)} KB';
    }
    if (this < 1024 * 1024 * 1024) {
      return '${(this / (1024 * 1024)).toStringAsFixed(2)} MB';
    }
    return '${(this / (1024 * 1024 * 1024)).toStringAsFixed(2)} GB';
  }

  /// Repeat action n times
  void times(void Function(int index) action) {
    for (int i = 0; i < toInt(); i++) {
      action(i);
    }
  }

  /// Generate list from 0 to n-1
  List<int> get range => List.generate(toInt(), (index) => index);

  /// Generate list with custom mapper
  List<T> generate<T>(T Function(int index) generator) {
    return List.generate(toInt(), generator);
  }
}

/// Extensions for int
extension IntExtensions on int {
  // ============================================================================
  // DURATION HELPERS
  // ============================================================================

  /// Convert to Duration in milliseconds
  Duration get milliseconds => Duration(milliseconds: this);

  /// Convert to Duration in seconds
  Duration get seconds => Duration(seconds: this);

  /// Convert to Duration in minutes
  Duration get minutes => Duration(minutes: this);

  /// Convert to Duration in hours
  Duration get hours => Duration(hours: this);

  /// Convert to Duration in days
  Duration get days => Duration(days: this);

  /// Convert to Duration in weeks
  Duration get weeks => Duration(days: this * 7);

  // ============================================================================
  // DATE HELPERS
  // ============================================================================

  /// Add days to current date
  DateTime get daysFromNow => DateTime.now().add(days);

  /// Subtract days from current date
  DateTime get daysAgo => DateTime.now().subtract(days);

  /// Add hours to current time
  DateTime get hoursFromNow => DateTime.now().add(hours);

  /// Subtract hours from current time
  DateTime get hoursAgo => DateTime.now().subtract(hours);

  /// Add minutes to current time
  DateTime get minutesFromNow => DateTime.now().add(minutes);

  /// Subtract minutes from current time
  DateTime get minutesAgo => DateTime.now().subtract(minutes);

  // ============================================================================
  // SPECIAL NUMBERS
  // ============================================================================

  /// Check if prime number
  bool get isPrime {
    if (this < 2) return false;
    if (this == 2) return true;
    if (isEven) return false;

    for (int i = 3; i <= squareRoot; i += 2) {
      if (this % i == 0) return false;
    }

    return true;
  }

  /// Check if perfect number (sum of divisors equals the number)
  bool get isPerfect {
    if (this <= 1) return false;

    int sum = 1;
    for (int i = 2; i <= this ~/ 2; i++) {
      if (this % i == 0) {
        sum += i;
      }
    }

    return sum == this;
  }

  /// Get all divisors
  List<int> get divisors {
    final result = <int>[];
    for (int i = 1; i <= this; i++) {
      if (this % i == 0) {
        result.add(i);
      }
    }
    return result;
  }

  /// Get prime factors
  List<int> get primeFactors {
    if (this <= 1) return [];

    final factors = <int>[];
    int n = this;

    while (n % 2 == 0) {
      factors.add(2);
      n ~/= 2;
    }

    for (int i = 3; i <= math.sqrt(n); i += 2) {
      while (n % i == 0) {
        factors.add(i);
        n ~/= i;
      }
    }

    if (n > 2) {
      factors.add(n);
    }

    return factors;
  }

  // ============================================================================
  // DIGIT OPERATIONS
  // ============================================================================

  /// Get number of digits
  int get digitCount => toString().length;

  /// Get sum of digits
  int get digitSum {
    return toString()
        .split('')
        .map((d) => int.parse(d))
        .reduce((a, b) => a + b);
  }

  /// Get list of digits
  List<int> get digits {
    return toString().split('').map((d) => int.parse(d)).toList();
  }

  /// Reverse the number
  int get reversed {
    return int.parse(toString().split('').reversed.join());
  }

  /// Check if palindrome
  bool get isPalindrome => this == reversed;

  // ============================================================================
  // ROMAN NUMERALS
  // ============================================================================

  /// Convert to Roman numerals
  String get toRoman {
    if (this <= 0 || this >= 4000) {
      throw ArgumentError('Number must be between 1 and 3999');
    }

    final values = [1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1];
    final symbols = [
      'M',
      'CM',
      'D',
      'CD',
      'C',
      'XC',
      'L',
      'XL',
      'X',
      'IX',
      'V',
      'IV',
      'I',
    ];

    final result = StringBuffer();
    int remaining = this;

    for (int i = 0; i < values.length; i++) {
      while (remaining >= values[i]) {
        result.write(symbols[i]);
        remaining -= values[i];
      }
    }

    return result.toString();
  }
}

/// Extensions for double
extension DoubleExtensions on double {
  // ============================================================================
  // PRECISION
  // ============================================================================

  /// Round to specific decimal places
  double toPrecision(int decimals) {
    final multiplier = math.pow(10, decimals);
    return (this * multiplier).round() / multiplier;
  }

  /// Format with fixed decimal places
  String toFixed(int decimals) => toStringAsFixed(decimals);

  /// Format with specific precision (significant figures)
  String toSignificantDigits(int digits) => toStringAsPrecision(digits);

  // ============================================================================
  // RANGE MAPPING
  // ============================================================================

  /// Normalize value (map to 0-1 range)
  double normalize(double min, double max) {
    if (max == min) return 0;
    return ((this - min) / (max - min)).clamp(0, 1);
  }

  /// Denormalize value (map from 0-1 to min-max range)
  double denormalize(double min, double max) {
    return this * (max - min) + min;
  }

  // ============================================================================
  // INTERPOLATION
  // ============================================================================

  /// Linear interpolation between two values
  double lerp(double to, double t) {
    return this + (to - this) * t;
  }

  // ============================================================================
  // CONVERSION
  // ============================================================================

  /// Convert radians to degrees
  double get toDegrees => this * 180 / math.pi;

  /// Convert degrees to radians
  double get toRadians => this * math.pi / 180;
}

/// Extension for nullable num
extension NullableNumExtensions on num? {
  /// Get value or default
  num orDefault(num defaultValue) => this ?? defaultValue;

  /// Get value or zero
  num get orZero => this ?? 0;

  /// Check if null or zero
  bool get isNullOrZero => this == null || this == 0;

  /// Safe arithmetic operations
  num safeAdd(num other) => (this ?? 0) + other;
  num safeSubtract(num other) => (this ?? 0) - other;
  num safeMultiply(num other) => (this ?? 0) * other;
  num safeDivide(num other) => other == 0 ? 0 : (this ?? 0) / other;
}
