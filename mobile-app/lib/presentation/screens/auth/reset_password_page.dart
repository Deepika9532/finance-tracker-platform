import 'package:flutter/material.dart';
import 'package:auto_route/auto_route.dart';

@RoutePage()
class ResetPasswordPage extends StatelessWidget {

  const ResetPasswordPage({
    super.key,
    @pathParam required this.token,
  });
  final String token;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Reset Password')),
      body: Center(child: Text('Reset Password - Token: $token')),
    );
  }
}