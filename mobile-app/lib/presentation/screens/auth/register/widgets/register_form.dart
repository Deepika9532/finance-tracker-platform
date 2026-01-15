import 'package:flutter/material.dart';
import 'package:finance_tracker_mobile/presentation/common/widgets/custom_button.dart';
import 'package:finance_tracker_mobile/presentation/common/widgets/custom_text_field.dart';

class RegisterForm extends StatefulWidget {

  const RegisterForm({
    super.key,
    required this.formKey,
    required this.nameController,
    required this.emailController,
    required this.passwordController,
    required this.confirmPasswordController,
    required this.phoneController,
    required this.isLoading,
    required this.onRegisterPressed,
    this.nameError,
    this.emailError,
    this.passwordError,
    this.confirmPasswordError,
    this.phoneError,
  });
  final GlobalKey<FormState> formKey;
  final TextEditingController nameController;
  final TextEditingController emailController;
  final TextEditingController passwordController;
  final TextEditingController confirmPasswordController;
  final TextEditingController phoneController;
  final bool isLoading;
  final VoidCallback onRegisterPressed;
  final String? nameError;
  final String? emailError;
  final String? passwordError;
  final String? confirmPasswordError;
  final String? phoneError;

  @override
  State<RegisterForm> createState() => _RegisterFormState();
}

class _RegisterFormState extends State<RegisterForm> {
  bool _obscurePassword = true;
  bool _obscureConfirmPassword = true;
  bool _acceptTerms = false;
  bool _subscribeToNewsletter = false;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return Form(
      key: widget.formKey,
      child: Column(
        children: [
          // Name Field
          CustomTextField(
            controller: widget.nameController,
            labelText: 'Full Name',
            hintText: 'Enter your full name',
            keyboardType: TextInputType.name,
            textInputAction: TextInputAction.next,
            prefixIcon: Icon(
              Icons.person_rounded,
              color: theme.colorScheme.onSurface.withOpacity(0.5),
              size: 20,
            ),
            validator: _validateName,
            errorText: widget.nameError,
            onChanged: (_) => _clearFieldError('name'),
          ),

          const SizedBox(height: 16),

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

          // Phone Field (Optional)
          CustomTextField(
            controller: widget.phoneController,
            labelText: 'Phone Number (Optional)',
            hintText: 'Enter your phone number',
            keyboardType: TextInputType.phone,
            textInputAction: TextInputAction.next,
            prefixIcon: Icon(
              Icons.phone_rounded,
              color: theme.colorScheme.onSurface.withOpacity(0.5),
              size: 20,
            ),
            validator: _validatePhone,
            errorText: widget.phoneError,
            onChanged: (_) => _clearFieldError('phone'),
          ),

          const SizedBox(height: 16),

          // Password Field
          CustomTextField(
            controller: widget.passwordController,
            labelText: 'Password',
            hintText: 'Create a strong password',
            obscureText: _obscurePassword,
            textInputAction: TextInputAction.next,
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
          ),

          const SizedBox(height: 16),

          // Password Strength Indicator
          _buildPasswordStrength(theme),

          const SizedBox(height: 16),

          // Confirm Password Field
          CustomTextField(
            controller: widget.confirmPasswordController,
            labelText: 'Confirm Password',
            hintText: 'Re-enter your password',
            obscureText: _obscureConfirmPassword,
            textInputAction: TextInputAction.done,
            prefixIcon: Icon(
              Icons.lock_outline_rounded,
              color: theme.colorScheme.onSurface.withOpacity(0.5),
              size: 20,
            ),
            suffixIcon: IconButton(
              onPressed: () {
                setState(() {
                  _obscureConfirmPassword = !_obscureConfirmPassword;
                });
              },
              icon: Icon(
                _obscureConfirmPassword
                    ? Icons.visibility_off_rounded
                    : Icons.visibility_rounded,
                color: theme.colorScheme.onSurface.withOpacity(0.5),
                size: 20,
              ),
            ),
            validator: (value) =>
                _validateConfirmPassword(value, widget.passwordController.text),
            errorText: widget.confirmPasswordError,
            onChanged: (_) => _clearFieldError('confirmPassword'),
            onSubmitted: (_) => _submitForm(),
          ),

          const SizedBox(height: 24),

          // Terms and Conditions Checkbox
          Row(
            children: [
              SizedBox(
                width: 24,
                height: 24,
                child: Checkbox(
                  value: _acceptTerms,
                  onChanged: (value) {
                    setState(() {
                      _acceptTerms = value ?? false;
                    });
                  },
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(4),
                  ),
                  materialTapTargetSize: MaterialTapTargetSize.shrinkWrap,
                ),
              ),
              const SizedBox(width: 8),
              Expanded(
                child: GestureDetector(
                  onTap: () {
                    // Navigate to terms screen
                  },
                  child: RichText(
                    text: TextSpan(
                      style: TextStyle(
                        fontSize: 14,
                        color: theme.colorScheme.onSurface.withOpacity(0.7),
                      ),
                      children: [
                        const TextSpan(text: 'I agree to the '),
                        TextSpan(
                          text: 'Terms of Service',
                          style: TextStyle(
                            color: theme.colorScheme.primary,
                            fontWeight: FontWeight.w500,
                          ),
                        ),
                        const TextSpan(text: ' and '),
                        TextSpan(
                          text: 'Privacy Policy',
                          style: TextStyle(
                            color: theme.colorScheme.primary,
                            fontWeight: FontWeight.w500,
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
              ),
            ],
          ),

          const SizedBox(height: 16),

          // Newsletter Checkbox
          Row(
            children: [
              SizedBox(
                width: 24,
                height: 24,
                child: Checkbox(
                  value: _subscribeToNewsletter,
                  onChanged: (value) {
                    setState(() {
                      _subscribeToNewsletter = value ?? false;
                    });
                  },
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(4),
                  ),
                  materialTapTargetSize: MaterialTapTargetSize.shrinkWrap,
                ),
              ),
              const SizedBox(width: 8),
              Expanded(
                child: Text(
                  'Subscribe to newsletter for tips and updates',
                  style: TextStyle(
                    fontSize: 14,
                    color: theme.colorScheme.onSurface.withOpacity(0.7),
                  ),
                ),
              ),
            ],
          ),

          const SizedBox(height: 32),

          // Register Button
          CustomButton(
            text: 'Create Account',
            onPressed: _acceptTerms && !widget.isLoading ? _submitForm : () {},
            type: ButtonType.primary,
            size: ButtonSize.large,
            isLoading: widget.isLoading,
            width: double.infinity,
          ),
        ],
      ),
    );
  }

  Widget _buildPasswordStrength(ThemeData theme) {
    final password = widget.passwordController.text;
    final strength = _calculatePasswordStrength(password);
    final strengthText = _getStrengthText(strength);
    final color = _getStrengthColor(strength, theme);

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Row(
          children: [
            Expanded(
              child: LinearProgressIndicator(
                value: strength / 4,
                backgroundColor: theme.colorScheme.surface,
                color: color,
                borderRadius: BorderRadius.circular(4),
                minHeight: 4,
              ),
            ),
            const SizedBox(width: 8),
            Text(
              strengthText,
              style: TextStyle(
                fontSize: 12,
                color: color,
                fontWeight: FontWeight.w500,
              ),
            ),
          ],
        ),
        const SizedBox(height: 4),
        Text(
          'Use 8+ characters with letters, numbers, and symbols',
          style: TextStyle(
            fontSize: 10,
            color: theme.colorScheme.onSurface.withOpacity(0.5),
          ),
        ),
      ],
    );
  }

  int _calculatePasswordStrength(String password) {
    int strength = 0;

    if (password.length >= 8) strength++;
    if (RegExp(r'[A-Z]').hasMatch(password)) strength++;
    if (RegExp(r'[a-z]').hasMatch(password)) strength++;
    if (RegExp(r'[0-9]').hasMatch(password)) strength++;
    if (RegExp(r'[!@#$%^&*(),.?":{}|<>]').hasMatch(password)) strength++;

    return strength.clamp(0, 4);
  }

  String _getStrengthText(int strength) {
    switch (strength) {
      case 0:
        return 'Weak';
      case 1:
        return 'Fair';
      case 2:
        return 'Good';
      case 3:
        return 'Strong';
      case 4:
        return 'Very Strong';
      default:
        return 'Weak';
    }
  }

  Color _getStrengthColor(int strength, ThemeData theme) {
    switch (strength) {
      case 0:
      case 1:
        return Colors.red;
      case 2:
        return Colors.orange;
      case 3:
        return Colors.green;
      case 4:
        return Colors.green.shade800;
      default:
        return theme.colorScheme.error;
    }
  }

  String? _validateName(String? value) {
    if (value == null || value.isEmpty) {
      return 'Name is required';
    }

    if (value.length < 2) {
      return 'Name must be at least 2 characters';
    }

    return null;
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

  String? _validatePhone(String? value) {
    if (value == null || value.isEmpty) {
      return null; // Phone is optional
    }

    final phoneRegex = RegExp(r'^[0-9]{10,15}$');

    if (!phoneRegex.hasMatch(value)) {
      return 'Please enter a valid phone number';
    }

    return null;
  }

  String? _validatePassword(String? value) {
    if (value == null || value.isEmpty) {
      return 'Password is required';
    }

    if (value.length < 8) {
      return 'Password must be at least 8 characters';
    }

    if (!RegExp(r'[A-Z]').hasMatch(value)) {
      return 'Password must contain at least one uppercase letter';
    }

    if (!RegExp(r'[a-z]').hasMatch(value)) {
      return 'Password must contain at least one lowercase letter';
    }

    if (!RegExp(r'[0-9]').hasMatch(value)) {
      return 'Password must contain at least one number';
    }

    return null;
  }

  String? _validateConfirmPassword(String? value, String password) {
    if (value == null || value.isEmpty) {
      return 'Please confirm your password';
    }

    if (value != password) {
      return 'Passwords do not match';
    }

    return null;
  }

  void _clearFieldError(String field) {
    // This would typically notify the controller
    // For now, we'll just handle it locally
  }

  void _submitForm() {
    if (widget.formKey.currentState?.validate() ?? false) {
      widget.onRegisterPressed();
    }
  }
}