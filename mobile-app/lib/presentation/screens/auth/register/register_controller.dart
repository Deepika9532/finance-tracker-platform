import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';

class RegisterController extends ChangeNotifier {
  bool _isLoading = false;
  String? _errorMessage;
  String? _nameError;
  String? _emailError;
  String? _passwordError;
  String? _confirmPasswordError;
  String? _phoneError;

  bool get isLoading => _isLoading;
  String? get errorMessage => _errorMessage;
  String? get nameError => _nameError;
  String? get emailError => _emailError;
  String? get passwordError => _passwordError;
  String? get confirmPasswordError => _confirmPasswordError;
  String? get phoneError => _phoneError;

  Future<void> register({
    required String name,
    required String email,
    required String password,
    required String confirmPassword,
    String? phone,
    bool acceptTerms = false,
    bool subscribeToNewsletter = false,
    required BuildContext context,
  }) async {
    if (_isLoading) return;

    _clearErrors();

    // Client-side validation
    if (!_validateFields(name, email, password, confirmPassword, phone)) {
      notifyListeners();
      return;
    }

    _isLoading = true;
    notifyListeners();

    try {
      // TODO: Replace with actual API call
      // Example: final result = await _authRepository.register(...)
      await _mockRegisterApiCall(name, email, password, phone);

      // Registration successful
      await _handleRegisterSuccess(context);
    } catch (e) {
      _handleError(e);
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  bool _validateFields(
      String name,
      String email,
      String password,
      String confirmPassword,
      String? phone,
      ) {
    bool isValid = true;

    // Validate name
    if (name.isEmpty) {
      _nameError = 'Name is required';
      isValid = false;
    } else if (name.length < 2) {
      _nameError = 'Name must be at least 2 characters';
      isValid = false;
    }

    // Validate email
    if (email.isEmpty) {
      _emailError = 'Email is required';
      isValid = false;
    } else if (!_isValidEmail(email)) {
      _emailError = 'Please enter a valid email address';
      isValid = false;
    }

    // Validate password
    if (password.isEmpty) {
      _passwordError = 'Password is required';
      isValid = false;
    } else if (password.length < 8) {
      _passwordError = 'Password must be at least 8 characters';
      isValid = false;
    }

    // Validate confirm password
    if (confirmPassword.isEmpty) {
      _confirmPasswordError = 'Please confirm your password';
      isValid = false;
    } else if (password != confirmPassword) {
      _confirmPasswordError = 'Passwords do not match';
      isValid = false;
    }

    // Validate phone (optional)
    if (phone != null && phone.isNotEmpty && !_isValidPhone(phone)) {
      _phoneError = 'Please enter a valid phone number';
      isValid = false;
    }

    return isValid;
  }

  bool _isValidEmail(String email) {
    return RegExp(r'^[a-zA-Z0-9.]+@[a-zA-Z0-9]+\.[a-zA-Z]+').hasMatch(email);
  }

  bool _isValidPhone(String phone) {
    return RegExp(r'^[0-9]{10,15}$').hasMatch(phone);
  }

  // Mock API call - replace with actual implementation
  Future<void> _mockRegisterApiCall(
      String name,
      String email,
      String password,
      String? phone,
      ) async {
    await Future.delayed(const Duration(seconds: 2));

    // Simulate potential errors
    if (email == 'test@error.com') {
      throw Exception('Email already exists');
    }

    // Simulate successful registration
    // In real implementation, this would return user data and tokens
  }

  Future<void> _handleRegisterSuccess(BuildContext context) async {
    // Save registration status
    final prefs = await SharedPreferences.getInstance();
    await prefs.setBool('is_registered', true);

    // Navigate to onboarding or home
    if (context.mounted) {
      _navigateToOnboarding(context);
    }
  }

  void _handleError(dynamic error) {
    if (error is Exception) {
      _errorMessage = error.toString().replaceAll('Exception: ', '');
    } else {
      _errorMessage = 'Registration failed. Please try again.';
    }
  }

  void _clearErrors() {
    _errorMessage = null;
    _nameError = null;
    _emailError = null;
    _passwordError = null;
    _confirmPasswordError = null;
    _phoneError = null;
  }

  void clearError() {
    _errorMessage = null;
    notifyListeners();
  }

  void clearFieldErrors() {
    _nameError = null;
    _emailError = null;
    _passwordError = null;
    _confirmPasswordError = null;
    _phoneError = null;
    notifyListeners();
  }

  void _navigateToOnboarding(BuildContext context) {
    WidgetsBinding.instance.addPostFrameCallback((_) {
      if (context.mounted) {
        Navigator.of(context).pushNamedAndRemoveUntil(
          '/onboarding',
              (route) => false,
        );
      }
    });
  }

  void navigateToLogin(BuildContext context) {
    if (context.mounted) {
      Navigator.of(context).pushReplacementNamed('/login');
    }
  }

  @override
  void dispose() {
    _clearErrors();
    super.dispose();
  }
}