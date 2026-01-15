import 'package:flutter/material.dart';

/// Extensions for BuildContext
extension ContextExtensions on BuildContext {
  // ============================================================================
  // THEME
  // ============================================================================

  /// Get theme data
  ThemeData get theme => Theme.of(this);

  /// Get text theme
  TextTheme get textTheme => theme.textTheme;

  /// Get color scheme
  ColorScheme get colorScheme => theme.colorScheme;

  /// Get primary color
  Color get primaryColor => theme.primaryColor;

  /// Get accent color (secondary color)
  Color get accentColor => colorScheme.secondary;

  /// Get background color
  Color get backgroundColor => colorScheme.surface;

  /// Get surface color
  Color get surfaceColor => colorScheme.surface;

  /// Get error color
  Color get errorColor => colorScheme.error;

  /// Check if dark mode
  bool get isDarkMode => theme.brightness == Brightness.dark;

  /// Check if light mode
  bool get isLightMode => theme.brightness == Brightness.light;

  // ============================================================================
  // TEXT STYLES
  // ============================================================================

  /// Display large text style
  TextStyle? get displayLarge => textTheme.displayLarge;

  /// Display medium text style
  TextStyle? get displayMedium => textTheme.displayMedium;

  /// Display small text style
  TextStyle? get displaySmall => textTheme.displaySmall;

  /// Headline large text style
  TextStyle? get headlineLarge => textTheme.headlineLarge;

  /// Headline medium text style
  TextStyle? get headlineMedium => textTheme.headlineMedium;

  /// Headline small text style
  TextStyle? get headlineSmall => textTheme.headlineSmall;

  /// Title large text style
  TextStyle? get titleLarge => textTheme.titleLarge;

  /// Title medium text style
  TextStyle? get titleMedium => textTheme.titleMedium;

  /// Title small text style
  TextStyle? get titleSmall => textTheme.titleSmall;

  /// Body large text style
  TextStyle? get bodyLarge => textTheme.bodyLarge;

  /// Body medium text style
  TextStyle? get bodyMedium => textTheme.bodyMedium;

  /// Body small text style
  TextStyle? get bodySmall => textTheme.bodySmall;

  /// Label large text style
  TextStyle? get labelLarge => textTheme.labelLarge;

  /// Label medium text style
  TextStyle? get labelMedium => textTheme.labelMedium;

  /// Label small text style
  TextStyle? get labelSmall => textTheme.labelSmall;

  // ============================================================================
  // MEDIA QUERY
  // ============================================================================

  /// Get media query data
  MediaQueryData get mediaQuery => MediaQuery.of(this);

  /// Get screen size
  Size get screenSize => mediaQuery.size;

  /// Get screen width
  double get screenWidth => screenSize.width;

  /// Get screen height
  double get screenHeight => screenSize.height;

  /// Get screen orientation
  Orientation get orientation => mediaQuery.orientation;

  /// Check if portrait orientation
  bool get isPortrait => orientation == Orientation.portrait;

  /// Check if landscape orientation
  bool get isLandscape => orientation == Orientation.landscape;

  /// Get device pixel ratio
  double get devicePixelRatio => mediaQuery.devicePixelRatio;

  /// Get text scale factor
  double get textScaleFactor => mediaQuery.textScaleFactor;

  /// Get view padding (safe area)
  EdgeInsets get viewPadding => mediaQuery.viewPadding;

  /// Get view insets (keyboard, etc.)
  EdgeInsets get viewInsets => mediaQuery.viewInsets;

  /// Get padding (safe area + system UI)
  EdgeInsets get padding => mediaQuery.padding;

  /// Check if keyboard is visible
  bool get isKeyboardVisible => viewInsets.bottom > 0;

  // ============================================================================
  // RESPONSIVE HELPERS
  // ============================================================================

  /// Check if small screen (phone)
  bool get isSmallScreen => screenWidth < 600;

  /// Check if medium screen (tablet)
  bool get isMediumScreen => screenWidth >= 600 && screenWidth < 1200;

  /// Check if large screen (desktop)
  bool get isLargeScreen => screenWidth >= 1200;

  /// Check if mobile (phone in portrait)
  bool get isMobile => isSmallScreen && isPortrait;

  /// Check if tablet
  bool get isTablet => isMediumScreen;

  /// Check if desktop
  bool get isDesktop => isLargeScreen;

  /// Get responsive value based on screen size
  T responsive<T>({required T mobile, T? tablet, T? desktop}) {
    if (isLargeScreen && desktop != null) return desktop;
    if (isMediumScreen && tablet != null) return tablet;
    return mobile;
  }

  /// Get value as percentage of screen width
  double widthPercent(double percent) => screenWidth * (percent / 100);

  /// Get value as percentage of screen height
  double heightPercent(double percent) => screenHeight * (percent / 100);

  // ============================================================================
  // NAVIGATION
  // ============================================================================

  /// Get navigator
  NavigatorState get navigator => Navigator.of(this);

  /// Push route
  Future<T?> push<T>(Widget page) {
    return navigator.push<T>(MaterialPageRoute(builder: (_) => page));
  }

  /// Push named route
  Future<T?> pushNamed<T>(String routeName, {Object? arguments}) {
    return navigator.pushNamed<T>(routeName, arguments: arguments);
  }

  /// Push replacement
  Future<T?> pushReplacement<T, TO>(Widget page) {
    return navigator.pushReplacement<T, TO>(
      MaterialPageRoute(builder: (_) => page),
    );
  }

  /// Push and remove until
  Future<T?> pushAndRemoveUntil<T>(
    Widget page,
    bool Function(Route<dynamic>) predicate,
  ) {
    return navigator.pushAndRemoveUntil<T>(
      MaterialPageRoute(builder: (_) => page),
      predicate,
    );
  }

  /// Pop route
  void pop<T>([T? result]) {
    navigator.pop<T>(result);
  }

  /// Pop until
  void popUntil(bool Function(Route<dynamic>) predicate) {
    navigator.popUntil(predicate);
  }

  /// Pop to root
  void popToRoot() {
    navigator.popUntil((route) => route.isFirst);
  }

  /// Check if can pop
  bool get canPop => navigator.canPop();

  /// Maybe pop (pop if can pop)
  Future<bool> maybePop<T>([T? result]) {
    return navigator.maybePop<T>(result);
  }

  // ============================================================================
  // DIALOGS & BOTTOM SHEETS
  // ============================================================================

  /// Show dialog
  Future<T?> showCustomDialog<T>({
    required Widget child,
    bool barrierDismissible = true,
    Color? barrierColor,
  }) {
    return showDialog<T>(
      context: this,
      barrierDismissible: barrierDismissible,
      barrierColor: barrierColor,
      builder: (_) => child,
    );
  }

  /// Show alert dialog
  Future<T?> showAlertDialog<T>({
    String? title,
    String? content,
    List<Widget>? actions,
  }) {
    return showDialog<T>(
      context: this,
      builder: (_) => AlertDialog(
        title: title != null ? Text(title) : null,
        content: content != null ? Text(content) : null,
        actions: actions,
      ),
    );
  }

  /// Show bottom sheet
  Future<T?> showBottomSheetDialog<T>(Widget child) {
    return showModalBottomSheet<T>(context: this, builder: (_) => child);
  }

  /// Show snackbar
  void showSnackBar(
    String message, {
    Duration duration = const Duration(seconds: 3),
    SnackBarAction? action,
  }) {
    ScaffoldMessenger.of(this).showSnackBar(
      SnackBar(content: Text(message), duration: duration, action: action),
    );
  }

  /// Show error snackbar
  void showErrorSnackBar(String message) {
    ScaffoldMessenger.of(this).showSnackBar(
      SnackBar(
        content: Text(message),
        backgroundColor: errorColor,
        duration: const Duration(seconds: 4),
      ),
    );
  }

  /// Show success snackbar
  void showSuccessSnackBar(String message) {
    ScaffoldMessenger.of(this).showSnackBar(
      SnackBar(
        content: Text(message),
        backgroundColor: Colors.green,
        duration: const Duration(seconds: 3),
      ),
    );
  }

  // ============================================================================
  // FOCUS
  // ============================================================================

  /// Unfocus (dismiss keyboard)
  void unfocus() {
    FocusScope.of(this).unfocus();
  }

  /// Request focus for a node
  void requestFocus(FocusNode node) {
    FocusScope.of(this).requestFocus(node);
  }

  /// Get current focus node
  FocusNode? get currentFocus => FocusScope.of(this).focusedChild;

  /// Check if has focus
  bool get hasFocus => FocusScope.of(this).hasFocus;

  // ============================================================================
  // SCAFFOLD
  // ============================================================================

  /// Get scaffold messenger
  ScaffoldMessengerState get scaffoldMessenger => ScaffoldMessenger.of(this);

  /// Get scaffold
  ScaffoldState? get scaffold {
    try {
      return Scaffold.of(this);
    } catch (e) {
      return null;
    }
  }

  /// Open drawer
  void openDrawer() {
    scaffold?.openDrawer();
  }

  /// Open end drawer
  void openEndDrawer() {
    scaffold?.openEndDrawer();
  }

  /// Close drawer
  void closeDrawer() {
    if (scaffold?.hasDrawer ?? false) {
      Navigator.of(this).pop();
    }
  }

  // ============================================================================
  // INHERITED WIDGETS & PROVIDERS
  // ============================================================================

  /// Find ancestor widget of type T
  T? findAncestor<T extends Widget>() {
    return findAncestorWidgetOfExactType<T>();
  }

  /// Find ancestor state of type T
  T? findAncestorState<T extends State>() {
    return findAncestorStateOfType<T>();
  }

  /// Find root ancestor state of type T
  T? findRootAncestorState<T extends State>() {
    return findRootAncestorStateOfType<T>();
  }

  // ============================================================================
  // FORM
  // ============================================================================

  /// Get form state
  FormState? get form {
    try {
      return Form.of(this);
    } catch (e) {
      return null;
    }
  }

  /// Validate form
  bool validateForm() {
    return form?.validate() ?? false;
  }

  /// Save form
  void saveForm() {
    form?.save();
  }

  /// Reset form
  void resetForm() {
    form?.reset();
  }

  // ============================================================================
  // UTILITIES
  // ============================================================================

  /// Get locale
  Locale get locale => Localizations.localeOf(this);

  /// Get language code
  String get languageCode => locale.languageCode;

  /// Get country code
  String? get countryCode => locale.countryCode;

  /// Check if RTL (right-to-left)
  bool get isRTL => Directionality.of(this) == TextDirection.rtl;

  /// Check if LTR (left-to-right)
  bool get isLTR => !isRTL;

  /// Get text direction
  TextDirection get textDirection => Directionality.of(this);

  /// Show loading dialog
  void showLoadingDialog() {
    showDialog(
      context: this,
      barrierDismissible: false,
      builder: (_) => const Center(child: CircularProgressIndicator()),
    );
  }

  /// Hide loading dialog
  void hideLoadingDialog() {
    if (canPop) pop();
  }

  /// Show confirmation dialog
  Future<bool> showConfirmationDialog({
    String? title,
    String? message,
    String confirmText = 'Confirm',
    String cancelText = 'Cancel',
  }) async {
    final result = await showDialog<bool>(
      context: this,
      builder: (_) => AlertDialog(
        title: title != null ? Text(title) : null,
        content: message != null ? Text(message) : null,
        actions: [
          TextButton(
            onPressed: () => Navigator.of(this).pop(false),
            child: Text(cancelText),
          ),
          TextButton(
            onPressed: () => Navigator.of(this).pop(true),
            child: Text(confirmText),
          ),
        ],
      ),
    );

    return result ?? false;
  }

  /// Delay execution
  Future<void> delay(Duration duration) {
    return Future.delayed(duration);
  }
}

/// Extension for adding gaps/spacing
extension ContextSpacingExtension on BuildContext {
  /// Vertical spacing based on screen height
  SizedBox get verticalSpaceSmall => SizedBox(height: screenHeight * 0.01);
  SizedBox get verticalSpaceMedium => SizedBox(height: screenHeight * 0.02);
  SizedBox get verticalSpaceLarge => SizedBox(height: screenHeight * 0.03);
  SizedBox get verticalSpaceExtraLarge => SizedBox(height: screenHeight * 0.05);

  /// Horizontal spacing based on screen width
  SizedBox get horizontalSpaceSmall => SizedBox(width: screenWidth * 0.01);
  SizedBox get horizontalSpaceMedium => SizedBox(width: screenWidth * 0.02);
  SizedBox get horizontalSpaceLarge => SizedBox(width: screenWidth * 0.03);
  SizedBox get horizontalSpaceExtraLarge => SizedBox(width: screenWidth * 0.05);

  /// Fixed vertical spacing
  SizedBox verticalSpace(double height) => SizedBox(height: height);

  /// Fixed horizontal spacing
  SizedBox horizontalSpace(double width) => SizedBox(width: width);
}
