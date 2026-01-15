import 'package:flutter/material.dart';

class SocialLoginButtons extends StatelessWidget {

  const SocialLoginButtons({
    super.key,
    required this.onGoogleLogin,
    required this.onAppleLogin,
    required this.onFacebookLogin,
    this.isLoading = false,
  });
  final VoidCallback onGoogleLogin;
  final VoidCallback onAppleLogin;
  final VoidCallback onFacebookLogin;
  final bool isLoading;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final isDark = theme.brightness == Brightness.dark;

    return Column(
      children: [
        // Social Login Buttons
        Row(
          children: [
            Expanded(
              child: SocialLoginButton(
                text: 'Google',
                icon: Icons.g_mobiledata_rounded,
                color: isDark ? Colors.white : Colors.black,
                backgroundColor: isDark ? Colors.grey[800]! : Colors.grey[50]!,
                borderColor: isDark ? Colors.grey[700]! : Colors.grey[300]!,
                onPressed: isLoading ? null : onGoogleLogin,
              ),
            ),
            const SizedBox(width: 12),
            Expanded(
              child: SocialLoginButton(
                text: 'Apple',
                icon: Icons.apple_rounded,
                color: isDark ? Colors.white : Colors.black,
                backgroundColor: isDark ? Colors.grey[800]! : Colors.black,
                borderColor: isDark ? Colors.grey[700]! : Colors.black,
                onPressed: isLoading ? null : onAppleLogin,
              ),
            ),
            const SizedBox(width: 12),
            Expanded(
              child: SocialLoginButton(
                text: 'Facebook',
                icon: Icons.facebook_rounded,
                color: Colors.white,
                backgroundColor: const Color(0xFF1877F2),
                borderColor: const Color(0xFF1877F2),
                onPressed: isLoading ? null : onFacebookLogin,
              ),
            ),
          ],
        ),

        const SizedBox(height: 16),

        // Privacy Policy and Terms
        Text(
          'By continuing, you agree to our Terms of Service and Privacy Policy',
          textAlign: TextAlign.center,
          style: TextStyle(
            fontSize: 12,
            color: theme.colorScheme.onSurface.withOpacity(0.6),
          ),
        ),
      ],
    );
  }
}

class SocialLoginButton extends StatelessWidget {

  const SocialLoginButton({
    super.key,
    required this.text,
    required this.icon,
    required this.color,
    required this.backgroundColor,
    required this.borderColor,
    this.onPressed,
    this.isLoading = false,
  });
  final String text;
  final IconData icon;
  final Color color;
  final Color backgroundColor;
  final Color borderColor;
  final VoidCallback? onPressed;
  final bool isLoading;

  @override
  Widget build(BuildContext context) {
    return OutlinedButton(
      onPressed: isLoading ? null : onPressed,
      style: OutlinedButton.styleFrom(
        backgroundColor: backgroundColor,
        foregroundColor: color,
        side: BorderSide(color: borderColor, width: 1),
        padding: const EdgeInsets.symmetric(vertical: 12),
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
        textStyle: const TextStyle(fontSize: 14, fontWeight: FontWeight.w500),
      ),
      child: isLoading
          ? SizedBox(
        width: 20,
        height: 20,
        child: CircularProgressIndicator(strokeWidth: 2, color: color),
      )
          : Row(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Icon(icon, size: 20, color: color),
          const SizedBox(width: 8),
          Text(text),
        ],
      ),
    );
  }
}

class SocialLoginGrid extends StatelessWidget {

  const SocialLoginGrid({
    super.key,
    required this.options,
    this.isLoading = false,
  });
  final List<SocialLoginOption> options;
  final bool isLoading;

  @override
  Widget build(BuildContext context) {
    return GridView.builder(
      shrinkWrap: true,
      physics: const NeverScrollableScrollPhysics(),
      gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
        crossAxisCount: 3,
        crossAxisSpacing: 12,
        mainAxisSpacing: 12,
        childAspectRatio: 1.2,
      ),
      itemCount: options.length,
      itemBuilder: (context, index) {
        final option = options[index];
        return SocialLoginGridButton(option: option, isLoading: isLoading);
      },
    );
  }
}

class SocialLoginGridButton extends StatelessWidget {

  const SocialLoginGridButton({
    super.key,
    required this.option,
    this.isLoading = false,
  });
  final SocialLoginOption option;
  final bool isLoading;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return OutlinedButton(
      onPressed: isLoading ? null : option.onPressed,
      style: OutlinedButton.styleFrom(
        backgroundColor: option.backgroundColor ?? theme.colorScheme.surface,
        foregroundColor: option.color ?? theme.colorScheme.onSurface,
        side: BorderSide(
          color:
          option.borderColor ?? theme.colorScheme.outline.withOpacity(0.3),
          width: 1,
        ),
        padding: const EdgeInsets.all(12),
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
      ),
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          isLoading
              ? SizedBox(
            width: 20,
            height: 20,
            child: CircularProgressIndicator(
              strokeWidth: 2,
              color: option.color ?? theme.colorScheme.onSurface,
            ),
          )
              : option.icon != null
              ? Icon(
            option.icon,
            size: 24,
            color: option.color ?? theme.colorScheme.onSurface,
          )
              : option.image != null
              ? Image.asset(
            option.image!,
            width: 24,
            height: 24,
            color: option.color,
          )
              : const SizedBox.shrink(),
          if (option.showLabel) ...[
            const SizedBox(height: 8),
            Text(
              option.label,
              style: TextStyle(
                fontSize: 10,
                color: option.color ?? theme.colorScheme.onSurface,
              ),
              textAlign: TextAlign.center,
            ),
          ],
        ],
      ),
    );
  }
}

class SocialLoginOption {

  const SocialLoginOption({
    required this.label,
    this.icon,
    this.image,
    this.color,
    this.backgroundColor,
    this.borderColor,
    required this.onPressed,
    this.showLabel = true,
  });
  final String label;
  final IconData? icon;
  final String? image;
  final Color? color;
  final Color? backgroundColor;
  final Color? borderColor;
  final VoidCallback onPressed;
  final bool showLabel;
}

class SocialLoginData {
  static List<SocialLoginOption> get commonOptions => [
    SocialLoginOption(
      label: 'Google',
      icon: Icons.g_mobiledata_rounded,
      backgroundColor: Colors.white,
      borderColor: Colors.grey[300],
      color: Colors.black,
      onPressed: () {},
    ),
    SocialLoginOption(
      label: 'Apple',
      icon: Icons.apple_rounded,
      backgroundColor: Colors.black,
      color: Colors.white,
      onPressed: () {},
    ),
    SocialLoginOption(
      label: 'Facebook',
      icon: Icons.facebook_rounded,
      backgroundColor: const Color(0xFF1877F2),
      color: Colors.white,
      onPressed: () {},
    ),
    // FIXED: Changed Icons.twitter_rounded to alternate_email (X/Twitter alternative)
    SocialLoginOption(
      label: 'Twitter',
      icon: Icons.alternate_email, // Changed from twitter_rounded
      backgroundColor: const Color(0xFF1DA1F2),
      color: Colors.white,
      onPressed: () {},
    ),
    SocialLoginOption(
      label: 'Microsoft',
      icon: Icons.window_rounded,
      backgroundColor: const Color(0xFF00A4EF),
      color: Colors.white,
      onPressed: () {},
    ),
    SocialLoginOption(
      label: 'GitHub',
      icon: Icons.code_rounded,
      backgroundColor: Colors.black,
      color: Colors.white,
      onPressed: () {},
    ),
  ];

  static List<SocialLoginOption> get financeAppOptions => [
    SocialLoginOption(
      label: 'Google',
      icon: Icons.g_mobiledata_rounded,
      onPressed: () {},
    ),
    SocialLoginOption(
      label: 'Apple',
      icon: Icons.apple_rounded,
      onPressed: () {},
    ),
    SocialLoginOption(
      label: 'Bank',
      icon: Icons.account_balance_rounded,
      onPressed: () {},
    ),
  ];
}