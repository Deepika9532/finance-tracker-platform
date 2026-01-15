import 'package:flutter/material.dart';

/// A loading indicator widget for the app
/// Can be customized with different sizes, colors, and labels

class AppLoader extends StatelessWidget {
  const AppLoader({super.key, this.size = 40.0, this.color, this.label});

  /// Size of the loading indicator
  final double size;

  /// Color of the loading indicator
  final Color? color;

  /// Optional label to display below the loader
  final String? label;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final loader = SizedBox(
      width: size,
      height: size,
      child: CircularProgressIndicator(
        strokeWidth: 3.0,
        valueColor: AlwaysStoppedAnimation<Color>(color ?? theme.primaryColor),
      ),
    );

    if (label != null) {
      return Center(
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            loader,
            const SizedBox(height: 16),
            Text(label!, style: theme.textTheme.bodyMedium),
          ],
        ),
      );
    }

    return Center(child: loader);
  }
}
