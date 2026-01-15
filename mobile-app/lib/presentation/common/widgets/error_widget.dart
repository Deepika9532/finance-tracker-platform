import 'package:flutter/material.dart';

class ErrorWidget extends StatelessWidget {

  const ErrorWidget({
    super.key,
    required this.message,
    this.details,
    this.onRetry,
    this.icon,
    this.iconSize = 48,
    this.spacing = 16,
    this.showDetails = false,
  });
  final String message;
  final String? details;
  final VoidCallback? onRetry;
  final IconData? icon;
  final double iconSize;
  final double spacing;
  final bool showDetails;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return Center(
      child: Padding(
        padding: const EdgeInsets.all(24),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Icon(
              icon ?? Icons.error_outline_rounded,
              size: iconSize,
              color: theme.colorScheme.error,
            ),
            SizedBox(height: spacing),
            Text(
              message,
              style: TextStyle(
                fontSize: 16,
                fontWeight: FontWeight.w600,
                color: theme.colorScheme.onSurface,
              ),
              textAlign: TextAlign.center,
            ),
            if (details != null && showDetails) ...[
              SizedBox(height: spacing / 2),
              Text(
                details!,
                style: TextStyle(
                  fontSize: 14,
                  color: theme.colorScheme.onSurface.withOpacity(0.7),
                ),
                textAlign: TextAlign.center,
              ),
            ],
            if (onRetry != null) ...[
              SizedBox(height: spacing),
              ElevatedButton(
                onPressed: onRetry,
                style: ElevatedButton.styleFrom(
                  backgroundColor: theme.colorScheme.primary,
                  foregroundColor: theme.colorScheme.onPrimary,
                  padding: const EdgeInsets.symmetric(
                    horizontal: 24,
                    vertical: 12,
                  ),
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(12),
                  ),
                ),
                child: const Text('Try Again'),
              ),
            ],
          ],
        ),
      ),
    );
  }
}

class ErrorScreen extends StatelessWidget {

  const ErrorScreen({
    super.key,
    required this.title,
    required this.message,
    this.onRetry,
    this.action,
  });
  final String title;
  final String message;
  final VoidCallback? onRetry;
  final Widget? action;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return Scaffold(
      body: SafeArea(
        child: Padding(
          padding: const EdgeInsets.all(24),
          child: Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Icon(
                Icons.warning_amber_rounded,
                size: 64,
                color: theme.colorScheme.error,
              ),
              const SizedBox(height: 24),
              Text(
                title,
                style: TextStyle(
                  fontSize: 24,
                  fontWeight: FontWeight.w700,
                  color: theme.colorScheme.onSurface,
                ),
                textAlign: TextAlign.center,
              ),
              const SizedBox(height: 12),
              Text(
                message,
                style: TextStyle(
                  fontSize: 16,
                  color: theme.colorScheme.onSurface.withOpacity(0.7),
                ),
                textAlign: TextAlign.center,
              ),
              const SizedBox(height: 32),
              if (onRetry != null)
                ElevatedButton(
                  onPressed: onRetry,
                  style: ElevatedButton.styleFrom(
                    backgroundColor: theme.colorScheme.primary,
                    foregroundColor: theme.colorScheme.onPrimary,
                    padding: const EdgeInsets.symmetric(
                      horizontal: 32,
                      vertical: 16,
                    ),
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(12),
                    ),
                  ),
                  child: const Text('Retry'),
                ),
              if (action != null) ...[const SizedBox(height: 16), action!],
            ],
          ),
        ),
      ),
    );
  }
}

class NetworkErrorWidget extends StatelessWidget {

  const NetworkErrorWidget({
    super.key,
    required this.onRetry,
    this.customMessage,
  });
  final VoidCallback onRetry;
  final String? customMessage;

  @override
  Widget build(BuildContext context) {
    return ErrorWidget(
      message: customMessage ?? 'Network Error',
      details: 'Please check your internet connection and try again.',
      onRetry: onRetry,
      icon: Icons.wifi_off_rounded,
    );
  }
}

class ServerErrorWidget extends StatelessWidget {

  const ServerErrorWidget({super.key, required this.onRetry, this.errorCode});
  final VoidCallback onRetry;
  final String? errorCode;

  @override
  Widget build(BuildContext context) {
    return ErrorWidget(
      message: 'Server Error',
      details: errorCode != null
          ? 'Error code: $errorCode'
          : 'Something went wrong on our end. Please try again later.',
      onRetry: onRetry,
      icon: Icons.cloud_off_rounded,
    );
  }
}

class PermissionErrorWidget extends StatelessWidget {

  const PermissionErrorWidget({
    super.key,
    required this.permission,
    required this.onRequestPermission,
  });
  final String permission;
  final VoidCallback onRequestPermission;

  @override
  Widget build(BuildContext context) {
    return ErrorWidget(
      message: 'Permission Required',
      details: 'This app needs $permission permission to function properly.',
      onRetry: onRequestPermission,
      icon: Icons.lock_outline_rounded,
    );
  }
}
