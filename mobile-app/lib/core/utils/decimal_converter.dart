// lib/core/utils/decimal_converter.dart
import 'package:decimal/decimal.dart';
import 'package:json_annotation/json_annotation.dart';

/// Comprehensive Decimal converter for JSON serialization
///
/// This converter handles conversion between Decimal objects and JSON.
/// Supports multiple input types and provides both strict and lenient modes.
/// Choose the appropriate converter based on your API requirements.
///
/// For strict string-only APIs: Use [DecimalStringConverter]
/// For flexible APIs: Use [DecimalConverter] with appropriate strictness
/// For backward compatibility: Use [LenientDecimalConverter]

// ============================================
// SIMPLE STRING-ONLY CONVERTER (First snippet)
// ============================================

/// Simple string-only Decimal converter
/// Use this when your API always returns Decimal values as strings
class DecimalStringOnlyConverter implements JsonConverter<Decimal, String> {
  const DecimalStringOnlyConverter();

  @override
  Decimal fromJson(String json) => Decimal.parse(json);

  @override
  String toJson(Decimal object) => object.toString();
}

// ============================================
// COMPREHENSIVE CONVERTERS (Second snippet)
// ============================================

/// Comprehensive Decimal converter with strict/lenient modes
/// Supports parsing from String, numeric types, and handles null values
class DecimalConverter implements JsonConverter<Decimal, dynamic> {

  const DecimalConverter({this.strictMode = true});
  /// Determines whether to use strict mode (throw exceptions) or lenient mode (return Decimal.zero)
  final bool strictMode;

  @override
  Decimal fromJson(dynamic json) {
    if (json == null) {
      if (strictMode) {
        throw const FormatException('Cannot convert null to Decimal');
      }
      return Decimal.zero;
    }

    if (json is Decimal) return json;

    if (json is String) {
      try {
        return Decimal.parse(json);
      } catch (e) {
        if (strictMode) {
          throw FormatException('Cannot parse "$json" as Decimal: $e');
        }
        return Decimal.zero;
      }
    } else if (json is num) {
      return Decimal.parse(json.toString());
    }

    if (strictMode) {
      throw FormatException(
        'Cannot convert ${json.runtimeType} to Decimal. '
        'Expected String or num, got: $json',
      );
    }
    return Decimal.zero;
  }

  @override
  dynamic toJson(Decimal decimal) {
    // Return as string to preserve precision
    return decimal.toString();
  }
}

/// Lenient Decimal converter that returns Decimal.zero on errors
/// Backward compatible with original implementation
class LenientDecimalConverter implements JsonConverter<Decimal, dynamic> {
  const LenientDecimalConverter();

  @override
  Decimal fromJson(dynamic json) {
    if (json == null) return Decimal.zero;
    if (json is Decimal) return json;
    if (json is String) {
      try {
        return Decimal.parse(json);
      } catch (_) {
        return Decimal.zero;
      }
    }
    if (json is num) return Decimal.parse(json.toString());
    return Decimal.zero;
  }

  @override
  dynamic toJson(Decimal object) {
    return object.toString();
  }
}

/// Nullable version of DecimalConverter for optional Decimal fields
class NullableDecimalConverter implements JsonConverter<Decimal?, dynamic> {

  const NullableDecimalConverter({this.strictMode = true});
  /// Determines whether to use strict mode (throw exceptions) or lenient mode (return null)
  final bool strictMode;

  @override
  Decimal? fromJson(dynamic json) {
    if (json == null) {
      return null;
    }

    if (json is Decimal) return json;

    if (json is String) {
      try {
        return Decimal.parse(json);
      } catch (e) {
        if (strictMode) {
          throw FormatException('Cannot parse "$json" as Decimal: $e');
        }
        return null;
      }
    } else if (json is num) {
      return Decimal.parse(json.toString());
    }

    if (strictMode) {
      throw FormatException(
        'Cannot convert ${json.runtimeType} to Decimal. '
        'Expected String or num, got: $json',
      );
    }
    return null;
  }

  @override
  dynamic toJson(Decimal? decimal) {
    return decimal?.toString();
  }
}

/// Lenient nullable converter (original behavior)
class LenientNullableDecimalConverter
    implements JsonConverter<Decimal?, dynamic> {
  const LenientNullableDecimalConverter();

  @override
  Decimal? fromJson(dynamic json) {
    if (json == null) {
      return null;
    }

    if (json is String) {
      try {
        return Decimal.parse(json);
      } catch (e) {
        return null;
      }
    } else if (json is num) {
      return Decimal.parse(json.toString());
    } else if (json is Decimal) {
      return json;
    }

    return null;
  }

  @override
  dynamic toJson(Decimal? decimal) {
    return decimal?.toString();
  }
}

/// String-only Decimal converter for strict JSON string format
/// This maintains compatibility with APIs that require string representation
class DecimalStringConverter implements JsonConverter<Decimal, String> {
  const DecimalStringConverter();

  @override
  Decimal fromJson(String json) {
    if (json.isEmpty) {
      throw const FormatException('Cannot convert empty string to Decimal');
    }
    return Decimal.parse(json);
  }

  @override
  String toJson(Decimal object) => object.toString();
}

/// Nullable version of the String-only Decimal converter
class NullableDecimalStringConverter
    implements JsonConverter<Decimal?, String?> {
  const NullableDecimalStringConverter();

  @override
  Decimal? fromJson(String? json) {
    if (json == null || json.isEmpty) {
      return null;
    }
    try {
      return Decimal.parse(json);
    } catch (e) {
      return null;
    }
  }

  @override
  String? toJson(Decimal? object) => object?.toString();
}

// ============================================
// ALIAS FOR BACKWARD COMPATIBILITY
// ============================================

/// Alias for backward compatibility - uses the simple string-only converter
/// Deprecated: Use [DecimalStringConverter] or [DecimalConverter] instead
@Deprecated('Use DecimalStringConverter or DecimalConverter instead')
class DecimalConverterAlias extends DecimalStringOnlyConverter {
  const DecimalConverterAlias();
}

// ============================================
// FACTORY METHODS
// ============================================

/// Factory method to create a non-nullable Decimal converter
/// [strict] determines whether to throw exceptions on invalid input
/// [stringOnly] if true, returns a string-only converter
JsonConverter<Decimal, dynamic> createDecimalConverter({
  bool strict = true,
  bool stringOnly = false,
}) {
  if (stringOnly) {
    return const DecimalStringOnlyConverter();
  }
  return strict ? const DecimalConverter() : const LenientDecimalConverter();
}

/// Factory method to create a nullable Decimal converter
/// [strict] determines whether to throw exceptions on invalid input
/// [stringOnly] if true, returns a string-only converter
JsonConverter<Decimal?, dynamic> createNullableDecimalConverter({
  bool strict = true,
  bool stringOnly = false,
}) {
  if (stringOnly) {
    return const NullableDecimalStringConverter();
  }
  return strict
      ? const NullableDecimalConverter()
      : const LenientNullableDecimalConverter();
}

/// Generic factory method to create appropriate converter based on nullability, strictness and type
dynamic createDecimalConverterGeneric({
  bool nullable = false,
  bool strict = true,
  bool stringOnly = false,
}) {
  if (nullable) {
    if (stringOnly) {
      return const NullableDecimalStringConverter();
    }
    return strict
        ? const NullableDecimalConverter()
        : const LenientNullableDecimalConverter();
  } else {
    if (stringOnly) {
      return const DecimalStringOnlyConverter();
    }
    return strict ? const DecimalConverter() : const LenientDecimalConverter();
  }
}

// ============================================
// EXTENSION METHODS
// ============================================

/// Extension methods for easier Decimal handling in JSON
extension DecimalJsonExtensions on Decimal {
  /// Convert Decimal to JSON-compatible value
  dynamic toJsonValue({bool asString = true}) {
    return asString ? toString() : toDouble();
  }

  /// Create Decimal from JSON value with fallback
  static Decimal? tryFromJson(dynamic json) {
    try {
      if (json == null) return null;
      if (json is Decimal) return json;
      if (json is String) return Decimal.parse(json);
      if (json is num) return Decimal.parse(json.toString());
      return null;
    } catch (_) {
      return null;
    }
  }

  /// Create Decimal from JSON value with default value on error
  static Decimal fromJsonWithDefault(dynamic json, Decimal defaultValue) {
    return tryFromJson(json) ?? defaultValue;
  }

  /// Create Decimal from JSON value with lenient parsing (returns Decimal.zero on error)
  static Decimal lenientFromJson(dynamic json) {
    if (json == null) return Decimal.zero;
    if (json is Decimal) return json;
    if (json is String) {
      try {
        return Decimal.parse(json);
      } catch (_) {
        return Decimal.zero;
      }
    }
    if (json is num) return Decimal.parse(json.toString());
    return Decimal.zero;
  }

  /// Quick parse from string (alias for Decimal.parse with better error context)
  static Decimal parseFromString(String value, {String? fieldName}) {
    try {
      return Decimal.parse(value);
    } catch (e) {
      throw FormatException(
        'Failed to parse Decimal${fieldName != null ? ' for $fieldName' : ''}: "$value"',
      );
    }
  }
}

/// Extension for nullable Decimal handling
extension NullableDecimalJsonExtensions on Decimal? {
  /// Convert nullable Decimal to JSON-compatible value
  dynamic toJsonValue({bool asString = true}) {
    return this?.toJsonValue(asString: asString);
  }

  /// Get value or default
  Decimal orDefault(Decimal defaultValue) => this ?? defaultValue;

  /// Get value or zero
  Decimal orZero() => this ?? Decimal.zero;
}

// ============================================
// USAGE EXAMPLES
// ============================================

/// Example usage annotation for Freezed/JSON Serializable classes:
/*
@freezed
class Transaction {
  const factory Transaction({
    required String id,

    // Simple string-only (from first snippet)
    @DecimalStringOnlyConverter() required Decimal simpleAmount,

    // Strict non-nullable converter
    @DecimalConverter() required Decimal amount,

    // Lenient non-nullable converter
    @LenientDecimalConverter() required Decimal total,

    // Strict nullable converter
    @NullableDecimalConverter() Decimal? fee,

    // Lenient nullable converter
    @LenientNullableDecimalConverter() Decimal? discount,

    // String-only converter
    @DecimalStringConverter() required Decimal taxAmount,
  }) = _Transaction;

  factory Transaction.fromJson(Map<String, dynamic> json) =>
      _$TransactionFromJson(json);
}

// Using factory methods
final simpleConverter = createDecimalConverter(stringOnly: true);
final strictConverter = createDecimalConverter(strict: true);
final lenientConverter = createDecimalConverter(strict: false);
final nullableStrictConverter = createNullableDecimalConverter(strict: true);
final nullableLenientConverter = createNullableDecimalConverter(strict: false);

// Using extension methods
final decimal = Decimal.lenientFromJson(maybeInvalidJson);
final maybeDecimal = Decimal.tryFromJson(userInput);
final safeDecimal = Decimal.fromJsonWithDefault(apiResponse, Decimal.zero);

// Quick parse
final amount = Decimal.parseFromString('123.45', fieldName: 'amount');
*/
