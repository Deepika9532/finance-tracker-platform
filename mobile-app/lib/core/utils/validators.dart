/// Validators for form inputs and data validation
class Validators {
  // ============================================================================
  // EMAIL VALIDATION
  // ============================================================================

  /// Validate email address
  static String? email(String? value) {
    if (value == null || value.isEmpty) {
      return 'Email is required';
    }

    final emailRegex = RegExp(
      r'^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$',
    );

    if (!emailRegex.hasMatch(value)) {
      return 'Please enter a valid email';
    }

    return null;
  }

  /// Check if email is valid (boolean)
  static bool isValidEmail(String? value) {
    return email(value) == null;
  }

  // ============================================================================
  // PASSWORD VALIDATION
  // ============================================================================

  /// Validate password with customizable requirements
  static String? password(
    String? value, {
    int minLength = 8,
    bool requireUppercase = true,
    bool requireLowercase = true,
    bool requireDigit = true,
    bool requireSpecialChar = true,
  }) {
    if (value == null || value.isEmpty) {
      return 'Password is required';
    }

    if (value.length < minLength) {
      return 'Password must be at least $minLength characters';
    }

    if (requireUppercase && !value.contains(RegExp(r'[A-Z]'))) {
      return 'Password must contain at least one uppercase letter';
    }

    if (requireLowercase && !value.contains(RegExp(r'[a-z]'))) {
      return 'Password must contain at least one lowercase letter';
    }

    if (requireDigit && !value.contains(RegExp(r'[0-9]'))) {
      return 'Password must contain at least one digit';
    }

    if (requireSpecialChar &&
        !value.contains(RegExp(r'[!@#$%^&*(),.?":{}|<>]'))) {
      return 'Password must contain at least one special character';
    }

    return null;
  }

  /// Validate password confirmation
  static String? confirmPassword(String? value, String? password) {
    if (value == null || value.isEmpty) {
      return 'Please confirm your password';
    }

    if (value != password) {
      return 'Passwords do not match';
    }

    return null;
  }

  /// Get password strength (0-5)
  static int getPasswordStrength(String? password) {
    if (password == null || password.isEmpty) return 0;

    int strength = 0;

    if (password.length >= 8) strength++;
    if (password.length >= 12) strength++;
    if (password.contains(RegExp(r'[A-Z]'))) strength++;
    if (password.contains(RegExp(r'[a-z]'))) strength++;
    if (password.contains(RegExp(r'[0-9]'))) strength++;
    if (password.contains(RegExp(r'[!@#$%^&*(),.?":{}|<>]'))) strength++;

    return strength > 5 ? 5 : strength;
  }

  /// Get password strength label
  static String getPasswordStrengthLabel(String? password) {
    final strength = getPasswordStrength(password);
    switch (strength) {
      case 0:
      case 1:
        return 'Very Weak';
      case 2:
        return 'Weak';
      case 3:
        return 'Fair';
      case 4:
        return 'Strong';
      case 5:
        return 'Very Strong';
      default:
        return 'Unknown';
    }
  }

  // ============================================================================
  // PHONE NUMBER VALIDATION
  // ============================================================================

  /// Validate phone number
  static String? phoneNumber(String? value, {String? countryCode}) {
    if (value == null || value.isEmpty) {
      return 'Phone number is required';
    }

    // Remove all non-digit characters
    final digitsOnly = value.replaceAll(RegExp(r'\D'), '');

    if (digitsOnly.length < 10) {
      return 'Phone number must be at least 10 digits';
    }

    if (digitsOnly.length > 15) {
      return 'Phone number is too long';
    }

    return null;
  }

  /// Validate US phone number
  static String? usPhoneNumber(String? value) {
    if (value == null || value.isEmpty) {
      return 'Phone number is required';
    }

    final digitsOnly = value.replaceAll(RegExp(r'\D'), '');

    if (digitsOnly.length != 10) {
      return 'Please enter a valid 10-digit US phone number';
    }

    return null;
  }

  // ============================================================================
  // NAME VALIDATION
  // ============================================================================

  /// Validate name
  static String? name(String? value, {int minLength = 2, int maxLength = 50}) {
    if (value == null || value.isEmpty) {
      return 'Name is required';
    }

    if (value.trim().length < minLength) {
      return 'Name must be at least $minLength characters';
    }

    if (value.length > maxLength) {
      return 'Name must be less than $maxLength characters';
    }

    if (!RegExp(r'^[a-zA-Z\s]+$').hasMatch(value)) {
      return 'Name can only contain letters and spaces';
    }

    return null;
  }

  /// Validate full name (first and last name)
  static String? fullName(String? value) {
    if (value == null || value.isEmpty) {
      return 'Full name is required';
    }

    final parts = value.trim().split(RegExp(r'\s+'));
    if (parts.length < 2) {
      return 'Please enter both first and last name';
    }

    return name(value);
  }

  // ============================================================================
  // USERNAME VALIDATION
  // ============================================================================

  /// Validate username
  static String? username(
    String? value, {
    int minLength = 3,
    int maxLength = 20,
  }) {
    if (value == null || value.isEmpty) {
      return 'Username is required';
    }

    if (value.length < minLength) {
      return 'Username must be at least $minLength characters';
    }

    if (value.length > maxLength) {
      return 'Username must be less than $maxLength characters';
    }

    if (!RegExp(r'^[a-zA-Z0-9_]+$').hasMatch(value)) {
      return 'Username can only contain letters, numbers, and underscores';
    }

    if (value.startsWith('_') || value.endsWith('_')) {
      return 'Username cannot start or end with an underscore';
    }

    return null;
  }

  // ============================================================================
  // URL VALIDATION
  // ============================================================================

  /// Validate URL
  static String? url(String? value) {
    if (value == null || value.isEmpty) {
      return 'URL is required';
    }

    final urlRegex = RegExp(
      r'^https?:\/\/(www\.)?[-a-zA-Z0-9@:%._\+~#=]{1,256}\.[a-zA-Z0-9()]{1,6}\b([-a-zA-Z0-9()@:%_\+.~#?&//=]*)$',
    );

    if (!urlRegex.hasMatch(value)) {
      return 'Please enter a valid URL';
    }

    return null;
  }

  /// Check if URL is valid (boolean)
  static bool isValidUrl(String? value) {
    return url(value) == null;
  }

  // ============================================================================
  // NUMERIC VALIDATION
  // ============================================================================

  /// Validate required field
  static String? required(dynamic value, {String fieldName = 'This field'}) {
    if (value == null ||
        (value is String && value.trim().isEmpty) ||
        (value is List && value.isEmpty)) {
      return '$fieldName is required';
    }
    return null;
  }

  /// Validate number
  static String? number(String? value) {
    if (value == null || value.isEmpty) {
      return 'Number is required';
    }

    if (double.tryParse(value) == null) {
      return 'Please enter a valid number';
    }

    return null;
  }

  /// Validate integer
  static String? integer(String? value) {
    if (value == null || value.isEmpty) {
      return 'Number is required';
    }

    if (int.tryParse(value) == null) {
      return 'Please enter a valid integer';
    }

    return null;
  }

  /// Validate positive number
  static String? positiveNumber(String? value) {
    final numberError = number(value);
    if (numberError != null) return numberError;

    final num = double.parse(value!);
    if (num <= 0) {
      return 'Number must be positive';
    }

    return null;
  }

  /// Validate number in range
  static String? numberInRange(
    String? value, {
    required double min,
    required double max,
  }) {
    final numberError = number(value);
    if (numberError != null) return numberError;

    final num = double.parse(value!);
    if (num < min || num > max) {
      return 'Number must be between $min and $max';
    }

    return null;
  }

  // ============================================================================
  // LENGTH VALIDATION
  // ============================================================================

  /// Validate minimum length
  static String? minLength(String? value, int length, {String? fieldName}) {
    if (value == null || value.isEmpty) {
      return '${fieldName ?? "Field"} is required';
    }

    if (value.length < length) {
      return '${fieldName ?? "Field"} must be at least $length characters';
    }

    return null;
  }

  /// Validate maximum length
  static String? maxLength(String? value, int length, {String? fieldName}) {
    if (value != null && value.length > length) {
      return '${fieldName ?? "Field"} must be less than $length characters';
    }

    return null;
  }

  /// Validate exact length
  static String? exactLength(String? value, int length, {String? fieldName}) {
    if (value == null || value.isEmpty) {
      return '${fieldName ?? "Field"} is required';
    }

    if (value.length != length) {
      return '${fieldName ?? "Field"} must be exactly $length characters';
    }

    return null;
  }

  // ============================================================================
  // CREDIT CARD VALIDATION
  // ============================================================================

  /// Validate credit card number using Luhn algorithm
  static String? creditCard(String? value) {
    if (value == null || value.isEmpty) {
      return 'Card number is required';
    }

    final digitsOnly = value.replaceAll(RegExp(r'\D'), '');

    if (digitsOnly.length < 13 || digitsOnly.length > 19) {
      return 'Invalid card number';
    }

    if (!_luhnCheck(digitsOnly)) {
      return 'Invalid card number';
    }

    return null;
  }

  /// Validate CVV
  static String? cvv(String? value) {
    if (value == null || value.isEmpty) {
      return 'CVV is required';
    }

    final digitsOnly = value.replaceAll(RegExp(r'\D'), '');

    if (digitsOnly.length < 3 || digitsOnly.length > 4) {
      return 'Invalid CVV';
    }

    return null;
  }

  /// Validate expiry date (MM/YY format)
  static String? expiryDate(String? value) {
    if (value == null || value.isEmpty) {
      return 'Expiry date is required';
    }

    final parts = value.split('/');
    if (parts.length != 2) {
      return 'Invalid format. Use MM/YY';
    }

    final month = int.tryParse(parts[0]);
    final year = int.tryParse(parts[1]);

    if (month == null || year == null) {
      return 'Invalid expiry date';
    }

    if (month < 1 || month > 12) {
      return 'Invalid month';
    }

    final now = DateTime.now();
    final currentYear = now.year % 100;
    final currentMonth = now.month;

    if (year < currentYear || (year == currentYear && month < currentMonth)) {
      return 'Card has expired';
    }

    return null;
  }

  /// Luhn algorithm for credit card validation
  static bool _luhnCheck(String cardNumber) {
    int sum = 0;
    bool alternate = false;

    for (int i = cardNumber.length - 1; i >= 0; i--) {
      int digit = int.parse(cardNumber[i]);

      if (alternate) {
        digit *= 2;
        if (digit > 9) {
          digit -= 9;
        }
      }

      sum += digit;
      alternate = !alternate;
    }

    return sum % 10 == 0;
  }

  // ============================================================================
  // DATE VALIDATION
  // ============================================================================

  /// Validate date
  static String? date(String? value) {
    if (value == null || value.isEmpty) {
      return 'Date is required';
    }

    if (DateTime.tryParse(value) == null) {
      return 'Invalid date format';
    }

    return null;
  }

  /// Validate date of birth (must be in the past)
  static String? dateOfBirth(String? value, {int? minAge}) {
    final dateError = date(value);
    if (dateError != null) return dateError;

    final dob = DateTime.parse(value!);
    final now = DateTime.now();

    if (dob.isAfter(now)) {
      return 'Date of birth cannot be in the future';
    }

    if (minAge != null) {
      final age = now.year - dob.year;
      if (age < minAge) {
        return 'You must be at least $minAge years old';
      }
    }

    return null;
  }

  // ============================================================================
  // CUSTOM VALIDATORS
  // ============================================================================

  /// Validate against custom regex
  static String? regex(String? value, RegExp pattern, String errorMessage) {
    if (value == null || value.isEmpty) {
      return 'This field is required';
    }

    if (!pattern.hasMatch(value)) {
      return errorMessage;
    }

    return null;
  }

  /// Validate with custom function
  static String? custom(
    String? value,
    bool Function(String) validator,
    String errorMessage,
  ) {
    if (value == null || value.isEmpty) {
      return 'This field is required';
    }

    if (!validator(value)) {
      return errorMessage;
    }

    return null;
  }

  /// Combine multiple validators
  static String? combine(
    String? value,
    List<String? Function(String?)> validators,
  ) {
    for (final validator in validators) {
      final error = validator(value);
      if (error != null) return error;
    }
    return null;
  }

  // ============================================================================
  // SPECIAL VALIDATIONS
  // ============================================================================

  /// Validate zip code (US)
  static String? zipCode(String? value) {
    if (value == null || value.isEmpty) {
      return 'ZIP code is required';
    }

    if (!RegExp(r'^\d{5}(-\d{4})?$').hasMatch(value)) {
      return 'Invalid ZIP code format';
    }

    return null;
  }

  /// Validate postal code (generic)
  static String? postalCode(String? value) {
    if (value == null || value.isEmpty) {
      return 'Postal code is required';
    }

    if (value.length < 3 || value.length > 10) {
      return 'Invalid postal code';
    }

    return null;
  }

  /// Validate IP address
  static String? ipAddress(String? value) {
    if (value == null || value.isEmpty) {
      return 'IP address is required';
    }

    final ipRegex = RegExp(
      r'^(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$',
    );

    if (!ipRegex.hasMatch(value)) {
      return 'Invalid IP address';
    }

    return null;
  }

  /// Validate hex color
  static String? hexColor(String? value) {
    if (value == null || value.isEmpty) {
      return 'Color is required';
    }

    if (!RegExp(r'^#?([0-9A-Fa-f]{6}|[0-9A-Fa-f]{3})$').hasMatch(value)) {
      return 'Invalid hex color format';
    }

    return null;
  }
}
