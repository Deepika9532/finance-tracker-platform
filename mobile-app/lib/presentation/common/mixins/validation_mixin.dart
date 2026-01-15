import 'package:flutter/material.dart';

mixin ValidationMixin {
  // Email validation
  String? validateEmail(String? value) {
    if (value == null || value.isEmpty) {
      return 'Email is required';
    }

    final emailRegex = RegExp(r'^[a-zA-Z0-9.]+@[a-zA-Z0-9]+\.[a-zA-Z]+');

    if (!emailRegex.hasMatch(value)) {
      return 'Please enter a valid email address';
    }

    return null;
  }

  // Password validation
  String? validatePassword(String? value) {
    if (value == null || value.isEmpty) {
      return 'Password is required';
    }

    if (value.length < 6) {
      return 'Password must be at least 6 characters';
    }

    return null;
  }

  // Strong password validation
  String? validateStrongPassword(String? value) {
    if (value == null || value.isEmpty) {
      return 'Password is required';
    }

    if (value.length < 8) {
      return 'Password must be at least 8 characters';
    }

    if (!value.contains(RegExp(r'[A-Z]'))) {
      return 'Password must contain at least one uppercase letter';
    }

    if (!value.contains(RegExp(r'[a-z]'))) {
      return 'Password must contain at least one lowercase letter';
    }

    if (!value.contains(RegExp(r'[0-9]'))) {
      return 'Password must contain at least one number';
    }

    return null;
  }

  // Confirm password validation
  String? validateConfirmPassword(String? value, String password) {
    if (value == null || value.isEmpty) {
      return 'Please confirm your password';
    }

    if (value != password) {
      return 'Passwords do not match';
    }

    return null;
  }

  // Required field validation
  String? validateRequired(String? value, String fieldName) {
    if (value == null || value.isEmpty) {
      return '$fieldName is required';
    }

    return null;
  }

  // Minimum length validation
  String? validateMinLength(String? value, int minLength, String fieldName) {
    if (value == null || value.length < minLength) {
      return '$fieldName must be at least $minLength characters';
    }

    return null;
  }

  // Maximum length validation
  String? validateMaxLength(String? value, int maxLength, String fieldName) {
    if (value != null && value.length > maxLength) {
      return '$fieldName must be at most $maxLength characters';
    }

    return null;
  }

  // Phone number validation
  String? validatePhoneNumber(String? value) {
    if (value == null || value.isEmpty) {
      return 'Phone number is required';
    }

    final phoneRegex = RegExp(r'^[0-9]{10,15}$');

    if (!phoneRegex.hasMatch(value)) {
      return 'Please enter a valid phone number';
    }

    return null;
  }

  // Amount validation
  String? validateAmount(String? value) {
    if (value == null || value.isEmpty) {
      return 'Amount is required';
    }

    final amount = double.tryParse(value);
    if (amount == null) {
      return 'Please enter a valid amount';
    }

    if (amount <= 0) {
      return 'Amount must be greater than 0';
    }

    return null;
  }

  // Date validation
  String? validateDate(DateTime? value) {
    if (value == null) {
      return 'Date is required';
    }

    if (value.isAfter(DateTime.now())) {
      return 'Date cannot be in the future';
    }

    return null;
  }

  // Future date validation
  String? validateFutureDate(DateTime? value) {
    if (value == null) {
      return 'Date is required';
    }

    if (value.isBefore(DateTime.now())) {
      return 'Date must be in the future';
    }

    return null;
  }

  // Date range validation
  String? validateDateRange(DateTime? start, DateTime? end) {
    if (start == null || end == null) {
      return 'Both start and end dates are required';
    }

    if (end.isBefore(start)) {
      return 'End date cannot be before start date';
    }

    return null;
  }

  // URL validation
  String? validateUrl(String? value) {
    if (value == null || value.isEmpty) {
      return null; // URL is optional
    }

    final urlRegex = RegExp(
      r'^(https?:\/\/)?([\da-z\.-]+)\.([a-z\.]{2,6})([\/\w \.-]*)*\/?$',
    );

    if (!urlRegex.hasMatch(value)) {
      return 'Please enter a valid URL';
    }

    return null;
  }

  // Numeric validation
  String? validateNumeric(String? value) {
    if (value == null || value.isEmpty) {
      return null; // Optional field
    }

    if (double.tryParse(value) == null) {
      return 'Please enter a valid number';
    }

    return null;
  }

  // Integer validation
  String? validateInteger(String? value) {
    if (value == null || value.isEmpty) {
      return null; // Optional field
    }

    if (int.tryParse(value) == null) {
      return 'Please enter a valid integer';
    }

    return null;
  }

  // Percentage validation
  String? validatePercentage(String? value) {
    if (value == null || value.isEmpty) {
      return null; // Optional field
    }

    final percentage = double.tryParse(value);
    if (percentage == null) {
      return 'Please enter a valid percentage';
    }

    if (percentage < 0 || percentage > 100) {
      return 'Percentage must be between 0 and 100';
    }

    return null;
  }

  // Multiple fields validation
  Map<String, String> validateForm(Map<String, dynamic> formData) {
    final errors = <String, String>{};

    for (final entry in formData.entries) {
      final fieldName = entry.key;
      final value = entry.value;

      if (value == null || (value is String && value.isEmpty)) {
        errors[fieldName] = '${_formatFieldName(fieldName)} is required';
      }
    }

    return errors;
  }

  String _formatFieldName(String fieldName) {
    // Convert camelCase to Title Case with spaces
    return fieldName
        .replaceAllMapped(RegExp(r'([A-Z])'), (match) => ' ${match.group(1)}')
        .replaceAllMapped(
      RegExp(r'^[a-z]'),
          (match) => match.group(0)!.toUpperCase(),
    )
        .trim();
  }
}

mixin FormValidationMixin<T extends StatefulWidget> on State<T> {
  final GlobalKey<FormState> _formKey = GlobalKey<FormState>();
  final Map<String, String> _fieldErrors = {};

  GlobalKey<FormState> get formKey => _formKey;
  Map<String, String> get fieldErrors => _fieldErrors;

  bool validateForm() {
    if (_formKey.currentState?.validate() ?? false) {
      _clearFieldErrors();
      return true;
    }
    return false;
  }

  void setFieldError(String fieldName, String error) {
    setState(() {
      _fieldErrors[fieldName] = error;
    });
  }

  void clearFieldError(String fieldName) {
    setState(() {
      _fieldErrors.remove(fieldName);
    });
  }

  void _clearFieldErrors() {
    setState(() {
      _fieldErrors.clear();
    });
  }

  String? getFieldError(String fieldName) {
    return _fieldErrors[fieldName];
  }

  bool hasFieldErrors() {
    return _fieldErrors.isNotEmpty;
  }
}

mixin InputValidationMixin on ValidationMixin {
  // Real-time validation for TextFormField
  String? Function(String?)? getEmailValidator() {
    return (value) => validateEmail(value);
  }

  String? Function(String?)? getPasswordValidator() {
    return (value) => validatePassword(value);
  }

  String? Function(String?)? getRequiredValidator(String fieldName) {
    return (value) => validateRequired(value, fieldName);
  }

  String? Function(String?)? getAmountValidator() {
    return (value) => validateAmount(value);
  }

  String? Function(String?)? getPhoneValidator() {
    return (value) => validatePhoneNumber(value);
  }
}