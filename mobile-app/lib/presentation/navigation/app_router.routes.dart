// app_router_routes.dart
import 'package:auto_route/auto_route.dart';
import 'package:flutter/material.dart';

// Define all your route pages here with @RoutePage annotation
// These will be used by the router

@RoutePage()
class SplashRoute extends StatelessWidget {
  const SplashRoute({super.key});
  @override
  Widget build(BuildContext context) => const Scaffold(
      body: Center(child: Text('Splash'))
  );
}

@RoutePage()
class OnboardingRoute extends StatelessWidget {
  const OnboardingRoute({super.key});
  @override
  Widget build(BuildContext context) => const Scaffold(
      body: Center(child: Text('Onboarding'))
  );
}

@RoutePage()
class LoginRoute extends StatelessWidget {
  const LoginRoute({super.key});
  @override
  Widget build(BuildContext context) => const Scaffold(
      body: Center(child: Text('Login'))
  );
}

@RoutePage()
class RegisterRoute extends StatelessWidget {
  const RegisterRoute({super.key});
  @override
  Widget build(BuildContext context) => const Scaffold(
      body: Center(child: Text('Register'))
  );
}

@RoutePage()
class ForgotPasswordRoute extends StatelessWidget {
  const ForgotPasswordRoute({super.key});
  @override
  Widget build(BuildContext context) => const Scaffold(
      body: Center(child: Text('Forgot Password'))
  );
}

@RoutePage()
class DashboardRoute extends StatelessWidget {
  const DashboardRoute({super.key});
  @override
  Widget build(BuildContext context) => const Scaffold(
      body: Center(child: Text('Dashboard'))
  );
}

@RoutePage()
class TransactionsTabRoute extends StatelessWidget {
  const TransactionsTabRoute({super.key});
  @override
  Widget build(BuildContext context) => const Scaffold(
      body: Center(child: Text('Transactions'))
  );
}

@RoutePage()
class AnalyticsTabRoute extends StatelessWidget {
  const AnalyticsTabRoute({super.key});
  @override
  Widget build(BuildContext context) => const Scaffold(
      body: Center(child: Text('Analytics'))
  );
}

@RoutePage()
class PredictionsTabRoute extends StatelessWidget {
  const PredictionsTabRoute({super.key});
  @override
  Widget build(BuildContext context) => const Scaffold(
      body: Center(child: Text('Predictions'))
  );
}

@RoutePage()
class ProfileTabRoute extends StatelessWidget {
  const ProfileTabRoute({super.key});
  @override
  Widget build(BuildContext context) => const Scaffold(
      body: Center(child: Text('Profile'))
  );
}

@RoutePage()
class SettingsRoute extends StatelessWidget {
  const SettingsRoute({super.key});
  @override
  Widget build(BuildContext context) => const Scaffold(
      body: Center(child: Text('Settings'))
  );
}

@RoutePage()
class SecurityRoute extends StatelessWidget {
  const SecurityRoute({super.key});
  @override
  Widget build(BuildContext context) => const Scaffold(
      body: Center(child: Text('Security'))
  );
}

@RoutePage()
class NotificationsRoute extends StatelessWidget {
  const NotificationsRoute({super.key});
  @override
  Widget build(BuildContext context) => const Scaffold(
      body: Center(child: Text('Notifications'))
  );
}

@RoutePage()
class PreferencesRoute extends StatelessWidget {
  const PreferencesRoute({super.key});
  @override
  Widget build(BuildContext context) => const Scaffold(
      body: Center(child: Text('Preferences'))
  );
}

@RoutePage()
class TransactionDetailRoute extends StatelessWidget {
  const TransactionDetailRoute({super.key, required this.id});
  final String id;

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: Text('Transaction $id')),
    body: const Center(child: Text('Transaction Details')),
  );
}

@RoutePage()
class EditProfileRoute extends StatelessWidget {
  const EditProfileRoute({super.key});
  @override
  Widget build(BuildContext context) => const Scaffold(
    body: Center(child: Text('Edit Profile')),
  );
}

@RoutePage()
class AddTransactionRoute extends StatelessWidget {
  const AddTransactionRoute({super.key});
  @override
  Widget build(BuildContext context) => const Scaffold(
    body: Center(child: Text('Add Transaction')),
  );
}

@RoutePage()
class ResetPasswordRoute extends StatelessWidget {
  const ResetPasswordRoute({super.key, required this.token});
  final String token;

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Reset Password')),
    body: Center(child: Text('Reset Password Token: $token')),
  );
}

@RoutePage()
class VerifyEmailRoute extends StatelessWidget {
  const VerifyEmailRoute({super.key, required this.token});
  final String token;

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Verify Email')),
    body: Center(child: Text('Verify Email Token: $token')),
  );
}