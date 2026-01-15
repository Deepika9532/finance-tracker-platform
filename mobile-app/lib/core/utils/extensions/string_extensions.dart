/// Extensions for String class
extension StringExtensions on String {
  // ============================================================================
  // VALIDATION
  // ============================================================================

  /// Check if string is empty or null
  bool get isNullOrEmpty => isEmpty;

  /// Check if string is not empty
  bool get isNotEmpty => !isEmpty;

  /// Check if string contains only whitespace
  bool get isBlank => trim().isEmpty;

  /// Check if string is not blank
  bool get isNotBlank => !isBlank;

  /// Check if string is a valid email
  bool get isEmail {
    final emailRegex = RegExp(
      r'^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$',
    );
    return emailRegex.hasMatch(this);
  }

  /// Check if string is a valid URL
  bool get isUrl {
    final urlRegex = RegExp(
      r'^https?:\/\/(www\.)?[-a-zA-Z0-9@:%._\+~#=]{1,256}\.[a-zA-Z0-9()]{1,6}\b([-a-zA-Z0-9()@:%_\+.~#?&//=]*)$',
    );
    return urlRegex.hasMatch(this);
  }

  /// Check if string is numeric
  bool get isNumeric => double.tryParse(this) != null;

  /// Check if string is an integer
  bool get isInteger => int.tryParse(this) != null;

  /// Check if string contains only letters
  bool get isAlpha => RegExp(r'^[a-zA-Z]+$').hasMatch(this);

  /// Check if string contains only alphanumeric characters
  bool get isAlphanumeric => RegExp(r'^[a-zA-Z0-9]+$').hasMatch(this);

  /// Check if string is a valid phone number
  bool get isPhoneNumber {
    final phoneRegex = RegExp(r'^\+?[\d\s\-\(\)]+$');
    return phoneRegex.hasMatch(this) &&
        replaceAll(RegExp(r'\D'), '').length >= 10;
  }

  /// Check if string is a valid hex color
  bool get isHexColor =>
      RegExp(r'^#?([0-9A-Fa-f]{6}|[0-9A-Fa-f]{3})$').hasMatch(this);

  // ============================================================================
  // CASE CONVERSION
  // ============================================================================

  /// Capitalize first letter
  String get capitalize {
    if (isEmpty) return this;
    return this[0].toUpperCase() + substring(1).toLowerCase();
  }

  /// Capitalize first letter of each word
  String get capitalizeWords {
    if (isEmpty) return this;
    return split(' ').map((word) => word.capitalize).join(' ');
  }

  /// Convert to title case
  String get toTitleCase => capitalizeWords;

  /// Convert to sentence case
  String get toSentenceCase {
    if (isEmpty) return this;
    return this[0].toUpperCase() + substring(1).toLowerCase();
  }

  /// Convert to camelCase
  String get toCamelCase {
    if (isEmpty) return this;
    final words = split(RegExp(r'[\s_-]+'));
    if (words.isEmpty) return this;

    return words.first.toLowerCase() +
        words.skip(1).map((word) => word.capitalize).join();
  }

  /// Convert to PascalCase
  String get toPascalCase {
    if (isEmpty) return this;
    return split(RegExp(r'[\s_-]+')).map((word) => word.capitalize).join();
  }

  /// Convert to snake_case
  String get toSnakeCase {
    if (isEmpty) return this;
    return replaceAllMapped(
      RegExp(r'[A-Z]'),
      (match) => '_${match.group(0)!.toLowerCase()}',
    ).replaceAll(RegExp(r'^_'), '').toLowerCase();
  }

  /// Convert to kebab-case
  String get toKebabCase {
    if (isEmpty) return this;
    return replaceAllMapped(
      RegExp(r'[A-Z]'),
      (match) => '-${match.group(0)!.toLowerCase()}',
    ).replaceAll(RegExp(r'^-'), '').toLowerCase();
  }

  // ============================================================================
  // TEXT MANIPULATION
  // ============================================================================

  /// Reverse string
  String get reverse => split('').reversed.join();

  /// Remove all whitespace
  String get removeWhitespace => replaceAll(RegExp(r'\s+'), '');

  /// Remove extra whitespace (multiple spaces become one)
  String get removeExtraSpaces => trim().replaceAll(RegExp(r'\s+'), ' ');

  /// Truncate string with ellipsis
  String truncate(int maxLength, {String suffix = '...'}) {
    if (length <= maxLength) return this;
    return substring(0, maxLength - suffix.length) + suffix;
  }

  /// Remove prefix
  String removePrefix(String prefix) {
    if (startsWith(prefix)) {
      return substring(prefix.length);
    }
    return this;
  }

  /// Remove suffix
  String removeSuffix(String suffix) {
    if (endsWith(suffix)) {
      return substring(0, length - suffix.length);
    }
    return this;
  }

  /// Replace multiple occurrences
  String replaceMultiple(Map<String, String> replacements) {
    String result = this;
    replacements.forEach((from, to) {
      result = result.replaceAll(from, to);
    });
    return result;
  }

  /// Repeat string n times
  String repeat(int times) {
    return List.filled(times, this).join();
  }

  /// Wrap text at specified width
  String wrapText(int width) {
    if (length <= width) return this;

    final words = split(' ');
    final lines = <String>[];
    String currentLine = '';

    for (final word in words) {
      if ((currentLine + word).length <= width) {
        currentLine += (currentLine.isEmpty ? '' : ' ') + word;
      } else {
        if (currentLine.isNotEmpty) {
          lines.add(currentLine);
        }
        currentLine = word;
      }
    }

    if (currentLine.isNotEmpty) {
      lines.add(currentLine);
    }

    return lines.join('\n');
  }

  // ============================================================================
  // MASKING & OBFUSCATION
  // ============================================================================

  /// Mask string (show last n characters)
  String mask({int visibleChars = 4, String maskChar = '*'}) {
    if (length <= visibleChars) return this;

    final visible = substring(length - visibleChars);
    final masked = maskChar * (length - visibleChars);

    return masked + visible;
  }

  /// Mask email
  String get maskEmail {
    if (!contains('@')) return this;

    final parts = split('@');
    final username = parts[0];
    final domain = parts[1];

    if (username.length <= 3) {
      return '$username***@$domain';
    }

    final visiblePart = username.substring(0, 3);
    return '$visiblePart***@$domain';
  }

  /// Mask phone number
  String get maskPhone {
    final digitsOnly = replaceAll(RegExp(r'\D'), '');
    if (digitsOnly.length < 10) return this;

    final lastFour = digitsOnly.substring(digitsOnly.length - 4);
    return '***-***-$lastFour';
  }

  // ============================================================================
  // EXTRACTION
  // ============================================================================

  /// Extract numbers from string
  String get extractNumbers => replaceAll(RegExp(r'[^\d]'), '');

  /// Extract letters from string
  String get extractLetters => replaceAll(RegExp(r'[^a-zA-Z]'), '');

  /// Get first n characters
  String first(int n) {
    if (n >= length) return this;
    return substring(0, n);
  }

  /// Get last n characters
  String last(int n) {
    if (n >= length) return this;
    return substring(length - n);
  }

  /// Get initials (first letter of each word)
  String getInitials({int maxInitials = 2}) {
    final words = trim().split(RegExp(r'\s+'));
    return words
        .take(maxInitials)
        .map((word) => word.isNotEmpty ? word[0].toUpperCase() : '')
        .join();
  }

  /// Count occurrences of substring
  int countOccurrences(String substring) {
    if (substring.isEmpty) return 0;

    int count = 0;
    int position = 0;

    while (position < length) {
      final index = indexOf(substring, position);
      if (index == -1) break;
      count++;
      position = index + substring.length;
    }

    return count;
  }

  // ============================================================================
  // CONVERSION
  // ============================================================================

  /// Convert to int
  int? toInt() => int.tryParse(this);

  /// Convert to double
  double? toDouble() => double.tryParse(this);

  /// Convert to bool
  bool? toBool() {
    final lower = toLowerCase();
    if (lower == 'true' || lower == '1' || lower == 'yes') return true;
    if (lower == 'false' || lower == '0' || lower == 'no') return false;
    return null;
  }

  /// Convert to DateTime
  DateTime? toDateTime() => DateTime.tryParse(this);

  /// Convert to Uri
  Uri? toUri() => Uri.tryParse(this);

  /// Convert to List (split by comma)
  List<String> toList({String separator = ','}) {
    return split(separator).map((e) => e.trim()).toList();
  }

  // ============================================================================
  // UTILITIES
  // ============================================================================

  /// Check if string matches regex
  bool matches(String pattern) => RegExp(pattern).hasMatch(this);

  /// Get all matches of regex
  List<String> getAllMatches(String pattern) {
    return RegExp(
      pattern,
    ).allMatches(this).map((match) => match.group(0) ?? '').toList();
  }

  /// Get word count
  int get wordCount => trim().split(RegExp(r'\s+')).length;

  /// Get character count (excluding spaces)
  int get charCount => replaceAll(RegExp(r'\s'), '').length;

  /// Check if string is palindrome
  bool get isPalindrome {
    final cleaned = toLowerCase().removeWhitespace;
    return cleaned == cleaned.reverse;
  }

  /// Calculate similarity with another string (0-1)
  double similarity(String other) {
    if (this == other) return 1.0;
    if (isEmpty || other.isEmpty) return 0.0;

    final len1 = length;
    final len2 = other.length;
    final maxLen = len1 > len2 ? len1 : len2;

    final int distance = _levenshteinDistance(other);
    return 1.0 - (distance / maxLen);
  }

  /// Calculate Levenshtein distance
  int _levenshteinDistance(String other) {
    if (isEmpty) return other.length;
    if (other.isEmpty) return length;

    final matrix = List.generate(
      length + 1,
      (i) => List.filled(other.length + 1, 0),
    );

    for (int i = 0; i <= length; i++) {
      matrix[i][0] = i;
    }

    for (int j = 0; j <= other.length; j++) {
      matrix[0][j] = j;
    }

    for (int i = 1; i <= length; i++) {
      for (int j = 1; j <= other.length; j++) {
        final cost = this[i - 1] == other[j - 1] ? 0 : 1;
        matrix[i][j] = [
          matrix[i - 1][j] + 1,
          matrix[i][j - 1] + 1,
          matrix[i - 1][j - 1] + cost,
        ].reduce((a, b) => a < b ? a : b);
      }
    }

    return matrix[length][other.length];
  }

  /// Convert to URL-friendly slug
  String toSlug() {
    return toLowerCase()
        .trim()
        .replaceAll(RegExp(r'[^\w\s-]'), '')
        .replaceAll(RegExp(r'[\s_-]+'), '-')
        .replaceAll(RegExp(r'^-+|-+$'), '');
  }

  /// Encode to base64
  String toBase64() {
    return codeUnits.map((c) => c.toRadixString(16).padLeft(2, '0')).join();
  }

  /// Add prefix if not already present
  String ensurePrefix(String prefix) {
    return startsWith(prefix) ? this : prefix + this;
  }

  /// Add suffix if not already present
  String ensureSuffix(String suffix) {
    return endsWith(suffix) ? this : this + suffix;
  }

  /// Insert string at position
  String insertAt(int index, String insertion) {
    if (index < 0 || index > length) return this;
    return substring(0, index) + insertion + substring(index);
  }

  /// Remove characters at range
  String removeRange(int start, int end) {
    if (start < 0 || end > length || start >= end) return this;
    return substring(0, start) + substring(end);
  }
}

/// Extensions for nullable String
extension NullableStringExtensions on String? {
  /// Check if string is null or empty
  bool get isNullOrEmpty => this == null || this!.isEmpty;

  /// Check if string is null or blank
  bool get isNullOrBlank => this == null || this!.isBlank;

  /// Get value or default
  String orDefault(String defaultValue) => this ?? defaultValue;

  /// Get value or empty string
  String get orEmpty => this ?? '';

  /// Convert to int with default value
  int toIntOr(int defaultValue) => this?.toInt() ?? defaultValue;

  /// Convert to double with default value
  double toDoubleOr(double defaultValue) => this?.toDouble() ?? defaultValue;

  /// Convert to bool with default value
  bool toBoolOr(bool defaultValue) => this?.toBool() ?? defaultValue;
}
