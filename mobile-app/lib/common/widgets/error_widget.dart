import 'package:flutter/material.dart' hide ErrorWidget;

class ErrorWidget extends StatelessWidget {

  const ErrorWidget({
    super.key,
    required this.message,
    this.onRetry,
    this.icon,
    this.iconSize,
    this.spacing,
  });
  final String message;
  final VoidCallback? onRetry;
  final IconData? icon;
  final double? iconSize;
  final double? spacing;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: Colors.red.withOpacity(0.1),
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: Colors.red.withOpacity(0.3)),
      ),
      child: Row(
        children: [
          Icon(
            icon ?? Icons.error_outline_rounded,
            color: Colors.red,
            size: iconSize ?? 24,
          ),
          SizedBox(width: spacing ?? 12),
          Expanded(
            child: Text(
              message,
              style: const TextStyle(color: Colors.red),
            ),
          ),
          if (onRetry != null)
            IconButton(
              icon: const Icon(Icons.close, size: 20),
              onPressed: onRetry,
              padding: EdgeInsets.zero,
              constraints: const BoxConstraints(),
            ),
        ],
      ),
    );
  }
}