import 'package:flutter/material.dart';

enum ButtonType { primary, secondary, outline, text, danger, success }

enum ButtonSize { small, medium, large }

class CustomButton extends StatelessWidget {

  const CustomButton({
    super.key,
    required this.text,
    required this.onPressed,
    this.type = ButtonType.primary,
    this.size = ButtonSize.medium,
    this.isLoading = false,
    this.disabled = false,
    this.icon,
    this.trailingIcon,
    this.width,
    this.height,
    this.customColor,
    this.textStyle,
    this.padding,
    this.borderRadius,
  });
  final String text;
  final VoidCallback onPressed;
  final ButtonType type;
  final ButtonSize size;
  final bool isLoading;
  final bool disabled;
  final Widget? icon;
  final IconData? trailingIcon;
  final double? width;
  final double? height;
  final Color? customColor;
  final TextStyle? textStyle;
  final EdgeInsetsGeometry? padding;
  final BorderRadiusGeometry? borderRadius;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final isEnabled = !disabled && !isLoading;

    return SizedBox(
      width: width ?? _getWidth(size),
      height: height ?? _getHeight(size),
      child: ElevatedButton(
        onPressed: isEnabled ? onPressed : null,
        style: _buildButtonStyle(context),
        child: _buildChild(context),
      ),
    );
  }

  ButtonStyle _buildButtonStyle(BuildContext context) {
    final theme = Theme.of(context);
    Color backgroundColor;
    Color foregroundColor;
    Color disabledColor;

    switch (type) {
      case ButtonType.primary:
        backgroundColor = customColor ?? theme.colorScheme.primary;
        foregroundColor = theme.colorScheme.onPrimary;
        disabledColor = theme.colorScheme.onSurface.withOpacity(0.12);
        break;
      case ButtonType.secondary:
        backgroundColor = customColor ?? theme.colorScheme.secondary;
        foregroundColor = theme.colorScheme.onSecondary;
        disabledColor = theme.colorScheme.onSurface.withOpacity(0.12);
        break;
      case ButtonType.outline:
        backgroundColor = Colors.transparent;
        foregroundColor = customColor ?? theme.colorScheme.primary;
        disabledColor = theme.colorScheme.onSurface.withOpacity(0.12);
        return OutlinedButton.styleFrom(
          foregroundColor: foregroundColor,
          disabledForegroundColor: disabledColor,
          side: BorderSide(
            color: isEnabled ? foregroundColor : disabledColor,
            width: 1,
          ),
          backgroundColor: backgroundColor,
          padding: padding ?? _getPadding(size),
          shape: RoundedRectangleBorder(
            borderRadius:
                borderRadius ?? BorderRadius.circular(_getBorderRadius(size)),
          ),
          textStyle: textStyle ?? _getTextStyle(size),
        );
      case ButtonType.text:
        backgroundColor = Colors.transparent;
        foregroundColor = customColor ?? theme.colorScheme.primary;
        disabledColor = theme.colorScheme.onSurface.withOpacity(0.38);
        return TextButton.styleFrom(
          foregroundColor: foregroundColor,
          disabledForegroundColor: disabledColor,
          backgroundColor: backgroundColor,
          padding: padding ?? _getPadding(size),
          shape: RoundedRectangleBorder(
            borderRadius:
                borderRadius ?? BorderRadius.circular(_getBorderRadius(size)),
          ),
          textStyle: textStyle ?? _getTextStyle(size),
        );
      case ButtonType.danger:
        backgroundColor = customColor ?? theme.colorScheme.error;
        foregroundColor = theme.colorScheme.onError;
        disabledColor = theme.colorScheme.onSurface.withOpacity(0.12);
        break;
      case ButtonType.success:
        backgroundColor = customColor ?? Colors.green;
        foregroundColor = Colors.white;
        disabledColor = theme.colorScheme.onSurface.withOpacity(0.12);
        break;
    }

    return ElevatedButton.styleFrom(
      backgroundColor: backgroundColor,
      foregroundColor: foregroundColor,
      disabledBackgroundColor: disabledColor,
      disabledForegroundColor: theme.colorScheme.onSurface.withOpacity(0.38),
      padding: padding ?? _getPadding(size),
      shape: RoundedRectangleBorder(
        borderRadius:
            borderRadius ?? BorderRadius.circular(_getBorderRadius(size)),
      ),
      textStyle: textStyle ?? _getTextStyle(size),
    );
  }

  Widget _buildChild(BuildContext context) {
    if (isLoading) {
      return SizedBox(
        width: 20,
        height: 20,
        child: CircularProgressIndicator(
          strokeWidth: 2,
          color: _getLoaderColor(context),
        ),
      );
    }

    final children = <Widget>[];

    if (icon != null) {
      children.add(icon!);
      children.add(const SizedBox(width: 8));
    }

    children.add(Text(text, style: textStyle ?? _getTextStyle(size)));

    if (trailingIcon != null) {
      children.add(const SizedBox(width: 8));
      children.add(Icon(trailingIcon, size: _getIconSize(size)));
    }

    return Row(mainAxisSize: MainAxisSize.min, children: children);
  }

  Color _getLoaderColor(BuildContext context) {
    switch (type) {
      case ButtonType.outline:
      case ButtonType.text:
        return Theme.of(context).colorScheme.primary;
      default:
        return Theme.of(context).colorScheme.onPrimary;
    }
  }

  double _getWidth(ButtonSize size) {
    switch (size) {
      case ButtonSize.small:
        return 80;
      case ButtonSize.medium:
        return 140;
      case ButtonSize.large:
        return double.infinity;
    }
  }

  double _getHeight(ButtonSize size) {
    switch (size) {
      case ButtonSize.small:
        return 36;
      case ButtonSize.medium:
        return 48;
      case ButtonSize.large:
        return 56;
    }
  }

  EdgeInsets _getPadding(ButtonSize size) {
    switch (size) {
      case ButtonSize.small:
        return const EdgeInsets.symmetric(horizontal: 16, vertical: 8);
      case ButtonSize.medium:
        return const EdgeInsets.symmetric(horizontal: 24, vertical: 12);
      case ButtonSize.large:
        return const EdgeInsets.symmetric(horizontal: 32, vertical: 16);
    }
  }

  double _getBorderRadius(ButtonSize size) {
    switch (size) {
      case ButtonSize.small:
        return 8;
      case ButtonSize.medium:
        return 12;
      case ButtonSize.large:
        return 16;
    }
  }

  TextStyle _getTextStyle(ButtonSize size) {
    switch (size) {
      case ButtonSize.small:
        return const TextStyle(fontSize: 12, fontWeight: FontWeight.w500);
      case ButtonSize.medium:
        return const TextStyle(fontSize: 14, fontWeight: FontWeight.w600);
      case ButtonSize.large:
        return const TextStyle(fontSize: 16, fontWeight: FontWeight.w600);
    }
  }

  double _getIconSize(ButtonSize size) {
    switch (size) {
      case ButtonSize.small:
        return 14;
      case ButtonSize.medium:
        return 16;
      case ButtonSize.large:
        return 18;
    }
  }

  bool get isEnabled => !disabled && !isLoading;
}

class CustomIconButton extends StatelessWidget {

  const CustomIconButton({
    super.key,
    required this.icon,
    required this.onPressed,
    this.size = 40,
    this.color,
    this.backgroundColor,
    this.disabled = false,
    this.tooltip,
    this.iconSize = 20,
  });
  final IconData icon;
  final VoidCallback onPressed;
  final double size;
  final Color? color;
  final Color? backgroundColor;
  final bool disabled;
  final String? tooltip;
  final double iconSize;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final button = Container(
      width: size,
      height: size,
      decoration: BoxDecoration(
        color: backgroundColor ?? theme.colorScheme.surface,
        borderRadius: BorderRadius.circular(size / 2),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withOpacity(0.1),
            blurRadius: 8,
            offset: const Offset(0, 2),
          ),
        ],
      ),
      child: IconButton(
        onPressed: disabled ? null : onPressed,
        icon: Icon(
          icon,
          size: iconSize,
          color: color ?? theme.colorScheme.primary,
        ),
        padding: EdgeInsets.zero,
        constraints: BoxConstraints.tight(Size(size, size)),
      ),
    );

    if (tooltip != null) {
      return Tooltip(message: tooltip!, child: button);
    }

    return button;
  }
}
