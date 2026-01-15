import 'package:flutter/material.dart';
import 'package:auto_route/auto_route.dart';

@RoutePage()
class VerifyEmailPage extends StatelessWidget {

  const VerifyEmailPage({
    super.key,
    @pathParam required this.token,
  });
  final String token;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Verify Email')),
      body: Center(child: Text('Verify Email - Token: $token')),
    );
  }
}