import 'package:flutter/material.dart';

class CustomAppBar extends StatelessWidget implements PreferredSizeWidget {

  const CustomAppBar({
    super.key,
    required this.title,
    this.leading,
    this.actions,
    this.automaticallyImplyLeading = true,
    this.backgroundColor,
    this.titleColor,
    this.elevation = 0,
    this.centerTitle = true,
    this.titleStyle,
    this.onBackPressed,
  });
  final String title;
  final Widget? leading;
  final List<Widget>? actions;
  final bool automaticallyImplyLeading;
  final Color? backgroundColor;
  final Color? titleColor;
  final double elevation;
  final bool centerTitle;
  final TextStyle? titleStyle;
  final VoidCallback? onBackPressed;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return AppBar(
      title: Text(
        title,
        style:
            titleStyle ??
            TextStyle(
              color: titleColor ?? theme.colorScheme.onSurface,
              fontSize: 18,
              fontWeight: FontWeight.w600,
            ),
      ),
      leading: leading ?? _buildBackButton(context),
      actions: actions,
      automaticallyImplyLeading: automaticallyImplyLeading,
      backgroundColor: backgroundColor ?? theme.colorScheme.surface,
      elevation: elevation,
      centerTitle: centerTitle,
      surfaceTintColor: Colors.transparent,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.only(
          bottomLeft: Radius.circular(16),
          bottomRight: Radius.circular(16),
        ),
      ),
    );
  }

  Widget? _buildBackButton(BuildContext context) {
    if (!automaticallyImplyLeading) return null;

    return IconButton(
      icon: Icon(
        Icons.arrow_back_ios_rounded,
        color: titleColor ?? Theme.of(context).colorScheme.onSurface,
        size: 20,
      ),
      onPressed: onBackPressed ?? () => Navigator.of(context).pop(),
    );
  }

  @override
  Size get preferredSize => const Size.fromHeight(kToolbarHeight);
}

class CustomSliverAppBar extends StatelessWidget {

  const CustomSliverAppBar({
    super.key,
    required this.title,
    this.leading,
    this.actions,
    this.floating = false,
    this.pinned = true,
    this.snap = false,
    this.backgroundColor,
    this.expandedHeight = 120,
    this.flexibleSpace,
  });
  final String title;
  final Widget? leading;
  final List<Widget>? actions;
  final bool floating;
  final bool pinned;
  final bool snap;
  final Color? backgroundColor;
  final double expandedHeight;
  final Widget? flexibleSpace;

  @override
  Widget build(BuildContext context) {
    return SliverAppBar(
      title: Text(
        title,
        style: const TextStyle(fontSize: 18, fontWeight: FontWeight.w600),
      ),
      leading: leading,
      actions: actions,
      floating: floating,
      pinned: pinned,
      snap: snap,
      backgroundColor: backgroundColor ?? Theme.of(context).colorScheme.surface,
      expandedHeight: expandedHeight,
      flexibleSpace: flexibleSpace ?? _buildFlexibleSpace(context),
      surfaceTintColor: Colors.transparent,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.only(
          bottomLeft: Radius.circular(16),
          bottomRight: Radius.circular(16),
        ),
      ),
    );
  }

  Widget _buildFlexibleSpace(BuildContext context) {
    return FlexibleSpaceBar(
      background: Container(
        decoration: BoxDecoration(
          gradient: LinearGradient(
            begin: Alignment.topCenter,
            end: Alignment.bottomCenter,
            colors: [
              Theme.of(context).colorScheme.primary.withOpacity(0.1),
              Theme.of(context).colorScheme.surface,
            ],
          ),
        ),
      ),
    );
  }
}
