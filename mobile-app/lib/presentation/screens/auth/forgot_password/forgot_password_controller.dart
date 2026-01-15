import 'package:flutter/material.dart';

class ForgotPasswordController extends ChangeNotifier {
  bool _isLoading = false;
  bool _isSuccess = false;
  String? _errorMessage;
  String? _emailError;

  bool get isLoading => _isLoading;
  bool get isSuccess => _isSuccess;
  String? get errorMessage => _errorMessage;
  String? get emailError => _emailError;

  Future<void> resetPassword({required String email}) async {
    if (_isLoading) return;

    _clearErrors();
    _isLoading = true;
    notifyListeners();

    try {
      // Simulate API call
      await Future.delayed(const Duration(seconds: 2));

      // Validate email format
      if (!_isValidEmail(email)) {
        _emailError = 'Please enter a valid email address';
        _isLoading = false;
        notifyListeners();
        return;
      }

      // Simulate success
      _isSuccess = true;

      // Auto-navigate back after 3 seconds
      Future.delayed(const Duration(seconds: 3), () {
        if (_isSuccess) {
          // Navigation will be handled by the screen
        }
      });
    } catch (e) {
      _errorMessage = 'Failed to send reset email. Please try again.';
    } finally {
      _isLoading = false;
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
  }

  void clearError() {
    _errorMessage = null;
    notifyListeners();
  }

  void clearFieldErrors() {
    _emailError = null;
    notifyListeners();
  }

  void resetState() {
    _isLoading = false;
    _isSuccess = false;
    _errorMessage = null;
    _emailError = null;
    notifyListeners();
  }

}