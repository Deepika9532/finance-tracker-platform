import 'package:flutter/material.dart';
import 'package:auto_route/auto_route.dart';
import 'package:finance_tracker_mobile/presentation/screens/auth/register/register_screen.dart';

/// This is the AutoRoute-compatible page wrapper
/// The @RoutePage() annotation makes this compatible with AutoRoute code generation
@RoutePage()
class RegisterPage extends StatelessWidget {
  const RegisterPage({super.key});

  @override
  Widget build(BuildContext context) {
    // Delegate to the actual screen implementation
    return const RegisterScreen();
  }
}