import 'package:flutter/material.dart';

class LoginController extends ChangeNotifier {
  bool _isLoading = false;
  bool _isSocialLoginLoading = false;
  String? _errorMessage;
  String? _emailError;
  String? _passwordError;

  bool get isLoading => _isLoading;
  bool get isSocialLoginLoading => _isSocialLoginLoading;
  String? get errorMessage => _errorMessage;
  String? get emailError => _emailError;
  String? get passwordError => _passwordError;

  Future<void> login({
    required String email,
    required String password,
  }) async {
    if (_isLoading) return;

    _clearErrors();
    _isLoading = true;
    notifyListeners();

    try {
      // Simulate API call
      await Future.delayed(const Duration(seconds: 2));

      // Validate credentials (mock validation)
      if (!_isValidEmail(email)) {
        _emailError = 'Please enter a valid email address';
        return;
      }

      if (password.length < 6) {
        _passwordError = 'Password must be at least 6 characters';
        return;
      }

      // Mock success - in real app, navigate to dashboard
      // Navigator will be handled by the UI

    } catch (e) {
      _errorMessage = 'Login failed. Please try again.';
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  Future<void> socialLogin(String provider) async {
    if (_isSocialLoginLoading) return;

    _clearErrors();
    _isSocialLoginLoading = true;
    notifyListeners();

    try {
      // Simulate social login API call
      await Future.delayed(const Duration(seconds: 2));

      // Mock success

    } catch (e) {
      _errorMessage = 'Social login failed. Please try again.';
    } finally {
      _isSocialLoginLoading = false;
      notifyListeners();
    }
  }

  bool _isValidEmail(String email) {
    final emailRegex = RegExp(r'^[a-zA-Z0-9.]+@[a-zA-Z0-9]+\.[a-zA-Z]+');
    return emailRegex.hasMatch(email);
  }

  void _clearErrors() {
    _errorMessage = null;
    _emailError = null;
    _passwordError = null;
  }

  void clearError() {
    _errorMessage = null;
    notifyListeners();
  }

  void clearFieldErrors() {
    _emailError = null;
    _passwordError = null;
    notifyListeners();
  }

  @override
  void dispose() {
    _clearErrors();
    super.dispose();
  }
}