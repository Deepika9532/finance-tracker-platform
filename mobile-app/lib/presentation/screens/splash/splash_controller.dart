import 'package:flutter/material.dart';
import 'package:package_info_plus/package_info_plus.dart';
import 'package:finance_tracker_mobile/services/auth_service.dart';
// import 'package:auto_route/auto_route.dart';  // Temporarily commented out until routes are generated
// import 'package:finance_tracker_mobile/app/router/app_router.gr.dart';  // Temporarily commented out until routes are generated

class SplashController extends ChangeNotifier {
  SplashController(this.authService);

  final AuthService authService;
  bool _isLoading = true;
  String _appVersion = '1.0.0';
  bool _hasError = false;
  String? _errorMessage;

  bool get isLoading => _isLoading;
  String get appVersion => _appVersion;
  bool get hasError => _hasError;
  String? get errorMessage => _errorMessage;

  Future<void> initializeApp(BuildContext context) async {
    try {
      // Get app version
      await _loadAppVersion();

      // Initialize app services
      await _initializeServices();

      // Check authentication status
      await _checkAuthentication(context);
    } catch (e) {
      _handleError(e);
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  Future<void> _loadAppVersion() async {
    try {
      final packageInfo = await PackageInfo.fromPlatform();
      _appVersion = packageInfo.version;
      notifyListeners();
    } catch (e) {
      // Use default version if package info fails
      _appVersion = '1.0.0';
    }
  }

  Future<void> _initializeServices() async {
    // Initialize analytics, crash reporting, etc.
    await Future.delayed(const Duration(milliseconds: 500));
  }

  Future<void> _checkAuthentication(BuildContext context) async {
    try {
      // Add a minimum delay to ensure the splash screen shows for a reasonable amount of time
      await Future.delayed(const Duration(seconds: 2));

      // Check if user is logged in
      final isLoggedIn = authService.isAuthenticated;

      if (isLoggedIn) {
        _navigateToHome(context);
      } else {
        _navigateToLogin(context);
      }
    } catch (e) {
      _handleError(e);
      // Navigate to login as fallback
      _navigateToLogin(context);
    }
  }

  void _navigateToHome(BuildContext context) {
    WidgetsBinding.instance.addPostFrameCallback((_) {
      // AutoRouter.of(context).replaceAll([const DashboardRoute()]);  // Temporarily commented out until routes are generated
      // For now, use a direct navigation approach
      Navigator.of(
        context,
      ).pushReplacementNamed('/dashboard'); // Placeholder route
    });
  }

  void _navigateToLogin(BuildContext context) {
    WidgetsBinding.instance.addPostFrameCallback((_) {
      // AutoRouter.of(context).replaceAll([const LoginRoute()]);  // Temporarily commented out until routes are generated
      // For now, use a direct navigation approach
      Navigator.of(context).pushReplacementNamed('/login'); // Placeholder route
    });
  }

  void _handleError(dynamic error) {
    _hasError = true;
    _errorMessage = error.toString();
    notifyListeners();
  }

  void retry() {
    _hasError = false;
    _errorMessage = null;
    _isLoading = true;
    notifyListeners();

    // Reinitialize without context - this would need to be called differently
  }
}
