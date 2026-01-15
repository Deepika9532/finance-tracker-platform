import 'package:flutter/material.dart';
import 'package:finance_tracker_mobile/presentation/common/widgets/custom_button.dart';
import 'package:finance_tracker_mobile/presentation/common/widgets/custom_text_field.dart';

class LoginForm extends StatefulWidget {

  const LoginForm({
    super.key,
    required this.formKey,
    required this.emailController,
    required this.passwordController,
    required this.isLoading,
    required this.onLoginPressed,
    this.emailError,
    this.passwordError,
  });
  final GlobalKey<FormState> formKey;
  final TextEditingController emailController;
  final TextEditingController passwordController;
  final bool isLoading;
  final VoidCallback onLoginPressed;
  final String? emailError;
  final String? passwordError;

  @override
  State<LoginForm> createState() => _LoginFormState();
}

class _LoginFormState extends State<LoginForm> {
  bool _obscurePassword = true;
  bool _rememberMe = false;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return Form(
      key: widget.formKey,
      child: Column(
        children: [
          // Email Field
          CustomTextField(
            controller: widget.emailController,
            labelText: 'Email Address',
            hintText: 'Enter your email',
            keyboardType: TextInputType.emailAddress,
            textInputAction: TextInputAction.next,
            prefixIcon: Icon(
              Icons.email_rounded,
              color: theme.colorScheme.onSurface.withOpacity(0.5),
              size: 20,
            ),
            validator: _validateEmail,
            errorText: widget.emailError,
            onChanged: (_) => _clearFieldError('email'),
          ),

          const SizedBox(height: 16),

          // Password Field
          CustomTextField(
            controller: widget.passwordController,
            labelText: 'Password',
            hintText: 'Enter your password',
            obscureText: _obscurePassword,
            textInputAction: TextInputAction.done,
            prefixIcon: Icon(
              Icons.lock_rounded,
              color: theme.colorScheme.onSurface.withOpacity(0.5),
              size: 20,
            ),
            suffixIcon: IconButton(
              onPressed: () {
                setState(() {
                  _obscurePassword = !_obscurePassword;
                });
              },
              icon: Icon(
                _obscurePassword
                    ? Icons.visibility_off_rounded
                    : Icons.visibility_rounded,
                color: theme.colorScheme.onSurface.withOpacity(0.5),
                size: 20,
              ),
            ),
            validator: _validatePassword,
            errorText: widget.passwordError,
            onChanged: (_) => _clearFieldError('password'),
            onSubmitted: (_) => _submitForm(),
          ),

          const SizedBox(height: 16),

          // Remember Me & Forgot Password
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              // Remember Me
              Row(
                children: [
                  SizedBox(
                    width: 24,
                    height: 24,
                    child: Checkbox(
                      value: _rememberMe,
                      onChanged: (value) {
                        setState(() {
                          _rememberMe = value ?? false;
                        });
                      },
                      shape: RoundedRectangleBorder(
                        borderRadius: BorderRadius.circular(4),
                      ),
                      materialTapTargetSize: MaterialTapTargetSize.shrinkWrap,
                    ),
                  ),
                  const SizedBox(width: 8),
                  Text(
                    'Remember me',
                    style: TextStyle(
                      fontSize: 14,
                      color: theme.colorScheme.onSurface.withOpacity(0.7),
                    ),
                  ),
                ],
              ),

              // Forgot Password
              TextButton(
                onPressed: () {
                  Navigator.of(context).pushNamed('/forgot-password');
                },
                style: TextButton.styleFrom(
                  padding: EdgeInsets.zero,
                  minimumSize: Size.zero,
                  tapTargetSize: MaterialTapTargetSize.shrinkWrap,
                ),
                child: Text(
                  'Forgot Password?',
                  style: TextStyle(
                    fontSize: 14,
                    color: theme.colorScheme.primary,
                    fontWeight: FontWeight.w500,
                  ),
                ),
              ),
            ],
          ),

          const SizedBox(height: 32),

          // Login Button - FIXED: Handle nullable callback properly
          CustomButton(
            text: 'Sign In',
            onPressed: widget.isLoading ? () {} : _submitForm, // Changed from null to empty function
            type: ButtonType.primary,
            size: ButtonSize.large,
            isLoading: widget.isLoading,
            width: double.infinity,
          ),

          const SizedBox(height: 24),

          // Divider with "OR"
          _buildDivider(theme),
        ],
      ),
    );
  }

  Widget _buildDivider(ThemeData theme) {
    return Row(
      children: [
        Expanded(
          child: Divider(
            color: theme.colorScheme.outline.withOpacity(0.3),
            thickness: 1,
          ),
        ),
        Padding(
          padding: const EdgeInsets.symmetric(horizontal: 16),
          child: Text(
            'Or continue with',
            style: TextStyle(
              fontSize: 14,
              color: theme.colorScheme.onSurface.withOpacity(0.5),
            ),
          ),
        ),
        Expanded(
          child: Divider(
            color: theme.colorScheme.outline.withOpacity(0.3),
            thickness: 1,
          ),
        ),
      ],
    );
  }

  String? _validateEmail(String? value) {
    if (value == null || value.isEmpty) {
      return 'Email is required';
    }

    final emailRegex = RegExp(r'^[a-zA-Z0-9.]+@[a-zA-Z0-9]+\.[a-zA-Z]+');

    if (!emailRegex.hasMatch(value)) {
      return 'Please enter a valid email address';
    }

    return null;
  }

  String? _validatePassword(String? value) {
    if (value == null || value.isEmpty) {
      return 'Password is required';
    }

    if (value.length < 6) {
      return 'Password must be at least 6 characters';
    }

    return null;
  }

  void _clearFieldError(String field) {
    // This would typically notify the controller
    // For now, we'll just handle it locally
  }

  void _submitForm() {
    if (widget.formKey.currentState?.validate() ?? false) {
      widget.onLoginPressed();
    }
  }
}

class LoginFormWithBiometrics extends StatefulWidget {

  const LoginFormWithBiometrics({
    super.key,
    required this.formKey,
    required this.emailController,
    required this.passwordController,
    required this.isLoading,
    required this.onLoginPressed,
    required this.onBiometricLogin,
    this.biometricAvailable = false,
    this.biometricType = 'fingerprint',
  });
  final GlobalKey<FormState> formKey;
  final TextEditingController emailController;
  final TextEditingController passwordController;
  final bool isLoading;
  final VoidCallback onLoginPressed;
  final VoidCallback onBiometricLogin;
  final bool biometricAvailable;
  final String biometricType;

  @override
  State<LoginFormWithBiometrics> createState() =>
      _LoginFormWithBiometricsState();
}

class _LoginFormWithBiometricsState extends State<LoginFormWithBiometrics> {
  bool _obscurePassword = true;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return Column(
      children: [
        Form(
          key: widget.formKey,
          child: Column(
            children: [
              // Email Field
              CustomTextField(
                controller: widget.emailController,
                labelText: 'Email Address',
                hintText: 'Enter your email',
                keyboardType: TextInputType.emailAddress,
                textInputAction: TextInputAction.next,
                prefixIcon: Icon(
                  Icons.email_rounded,
                  color: theme.colorScheme.onSurface.withOpacity(0.5),
                  size: 20,
                ),
              ),

              const SizedBox(height: 16),

              // Password Field
              CustomTextField(
                controller: widget.passwordController,
                labelText: 'Password',
                hintText: 'Enter your password',
                obscureText: _obscurePassword,
                textInputAction: TextInputAction.done,
                prefixIcon: Icon(
                  Icons.lock_rounded,
                  color: theme.colorScheme.onSurface.withOpacity(0.5),
                  size: 20,
                ),
                suffixIcon: IconButton(
                  onPressed: () {
                    setState(() {
                      _obscurePassword = !_obscurePassword;
                    });
                  },
                  icon: Icon(
                    _obscurePassword
                        ? Icons.visibility_off_rounded
                        : Icons.visibility_rounded,
                    color: theme.colorScheme.onSurface.withOpacity(0.5),
                    size: 20,
                  ),
                ),
                onSubmitted: (_) => _submitForm(),
              ),
            ],
          ),
        ),

        const SizedBox(height: 24),

        // Biometric Login Button
        if (widget.biometricAvailable)
          Column(
            children: [
              // FIXED: Handle nullable callback properly
              CustomButton(
                text: 'Sign in with ${widget.biometricType}',
                onPressed: widget.isLoading ? () {} : widget.onBiometricLogin,
                type: ButtonType.outline,
                size: ButtonSize.large,
                icon: Icon(
                  widget.biometricType == 'face'
                      ? Icons.face_rounded
                      : Icons.fingerprint_rounded,
                ),
                width: double.infinity,
              ),
              const SizedBox(height: 16),
              Text(
                'or',
                style: TextStyle(
                  fontSize: 14,
                  color: theme.colorScheme.onSurface.withOpacity(0.5),
                ),
              ),
              const SizedBox(height: 16),
            ],
          ),

        // Login Button - FIXED: Handle nullable callback properly
        CustomButton(
          text: 'Sign In',
          onPressed: widget.isLoading ? () {} : _submitForm,
          type: ButtonType.primary,
          size: ButtonSize.large,
          isLoading: widget.isLoading,
          width: double.infinity,
        ),
      ],
    );
  }

  void _submitForm() {
    if (widget.formKey.currentState?.validate() ?? false) {
      widget.onLoginPressed();
    }
  }
}