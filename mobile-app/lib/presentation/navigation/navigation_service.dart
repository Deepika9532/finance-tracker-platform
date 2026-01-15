import 'package:auto_route/auto_route.dart';
import 'package:flutter/material.dart';
import 'package:finance_tracker_mobile/presentation/navigation/app_router.dart';

class NavigationService {
  factory NavigationService() => _instance;
  NavigationService._internal();
  static final NavigationService _instance = NavigationService._internal();

  static GlobalKey<NavigatorState> _navigatorKey = GlobalKey<NavigatorState>();

  static void initialize({required GlobalKey<NavigatorState> navigKey}) {
    _navigatorKey = navigKey;
  }

  // Get the navigator state
  NavigatorState? get _navigator => _navigatorKey.currentState;

  // Navigation methods
  Future<T?> push<T>(PageRouteInfo route) async {
    return _navigator?.push<T>(
          MaterialPageRoute<T>(builder: (_) => const SizedBox.shrink()),
        ) ??
        Future.value(null);
  }

  Future<void> replace<T>(PageRouteInfo route) async {
    if (_navigator != null) {
      await _navigator!.pushReplacement(
        MaterialPageRoute(builder: (_) => const SizedBox.shrink()),
      );
    }
  }

  Future<void> pushAndPopUntil(
    PageRouteInfo route, {
    required bool Function(Route) predicate,
  }) async {
    _navigator?.pushAndRemoveUntil(
      MaterialPageRoute(builder: (_) => const SizedBox.shrink()),
      predicate,
    );
  }

  void pop<T>([T? result]) {
    _navigator?.pop<T>(result);
  }

  Future<bool> maybePop<T>([T? result]) async {
    return _navigator?.maybePop<T>(result) ?? Future.value(false);
  }

  Future<bool> popUntil(bool Function(Route<dynamic>) predicate) async {
    while (_navigator!.canPop()) {
      final currentRoute = _navigator!.overlay!.context
          .findRootAncestorStateOfType<NavigatorState>()
          ?.widget
          .pages
          .last;
      if (currentRoute != null && predicate(currentRoute as Route<dynamic>)) {
        break;
      }
      pop();
    }
    return true;
  }

  void replaceAll(List<PageRouteInfo> routes) {
    // This would need to rebuild the entire navigator stack
    // For now, just pop to root and push the first route
    if (routes.isNotEmpty) {
      _navigator?.popUntil((route) => route.isFirst);
    }
  }

  // Named navigation
  Future<void> navigateNamed(
    String path, {
    bool includePrefixMatches = false,
  }) async {
    // Use Navigator's navigate named
    await _navigator?.pushNamed(path);
  }

  // Bottom navigation (simplified - requires custom implementation)
  void navigateToTab(int index) {
    // This requires a custom TabRouter implementation
    // For now, navigate to specific routes
    switch (index) {
      case 0:
        push(const TransactionsTabRoute());
        break;
      case 1:
        push(const AnalyticsTabRoute());
        break;
      case 2:
        push(const PredictionsTabRoute());
        break;
      case 3:
        push(const ProfileTabRoute());
        break;
    }
  }

  // Deep linking
  Future<void> handleDeepLink(String url) async {
    try {
      final uri = Uri.parse(url);

      // Extract path and parameters
      final path = uri.path;
      final params = uri.queryParameters;

      // Map deep links to routes
      final route = _mapDeepLinkToRoute(path, params);

      if (route != null) {
        await push(route);
      }
    } catch (e) {
      debugPrint('Deep link error: $e');
    }
  }

  PageRouteInfo? _mapDeepLinkToRoute(String path, Map<String, String> params) {
    // Map deep link paths to routes
    switch (path) {
      case '/transaction':
        final id = params['id'];
        if (id != null) {
          return TransactionDetailRoute(id: id);
        }
        break;
      case '/reset-password':
        final token = params['token'];
        if (token != null) {
          return ResetPasswordRoute(token: token);
        }
        break;
      case '/verify-email':
        final token = params['token'];
        if (token != null) {
          return VerifyEmailRoute(token: token);
        }
        break;
    }

    return null;
  }

  // Route utilities
  String get currentPath {
    final location = _navigator?.widget.pages.isNotEmpty ?? false
        ? _navigator!.widget.pages.last.name
        : '/';
    return location ?? '/';
  }

  String get currentRoute {
    return _navigator?.overlay?.context
            .findRootAncestorStateOfType<NavigatorState>()
            ?.widget
            .pages
            .last
            .name ??
        '';
  }

  bool get canPop {
    return _navigator?.canPop() ?? false;
  }

  List<String> get stack {
    // This requires access to the navigator's route stack
    // For now, return an empty list until we implement proper route tracking
    return [];
  }

  // Dialog navigation
  Future<T?> showAppDialog<T>({
    required WidgetBuilder builder,
    bool barrierDismissible = true,
    Color? barrierColor,
    String? barrierLabel,
    bool useSafeArea = true,
    RouteSettings? routeSettings,
    Offset? anchorPoint,
  }) {
    return showDialog<T>(
      context: _navigatorKey.currentContext!,
      builder: builder,
      barrierDismissible: barrierDismissible,
      barrierColor: barrierColor,
      barrierLabel: barrierLabel,
      useSafeArea: useSafeArea,
      routeSettings: routeSettings,
      anchorPoint: anchorPoint,
    );
  }

  Future<T?> showBottomSheet<T>({
    required WidgetBuilder builder,
    Color? backgroundColor,
    double? elevation,
    ShapeBorder? shape,
    Clip? clipBehavior,
    BoxConstraints? constraints,
    Color? barrierColor,
    bool isScrollControlled = false,
    bool useRootNavigator = false,
    bool isDismissible = true,
    bool enableDrag = true,
    AnimationController? transitionAnimationController,
    Offset? anchorPoint,
  }) {
    return showModalBottomSheet<T>(
      context: _navigatorKey.currentContext!,
      builder: builder,
      backgroundColor: backgroundColor,
      elevation: elevation,
      shape: shape,
      clipBehavior: clipBehavior,
      constraints: constraints,
      barrierColor: barrierColor,
      isScrollControlled: isScrollControlled,
      useRootNavigator: useRootNavigator,
      isDismissible: isDismissible,
      enableDrag: enableDrag,
      transitionAnimationController: transitionAnimationController,
      anchorPoint: anchorPoint,
    );
  }

  // Snackbar
  void showSnackBar({
    required String message,
    Color? backgroundColor,
    Duration duration = const Duration(seconds: 4),
    SnackBarAction? action,
    double? width,
    EdgeInsetsGeometry? padding,
    ShapeBorder? shape,
    Animation<double>? animation,
    void Function()? onVisible,
    DismissDirection dismissDirection = DismissDirection.down,
  }) {
    ScaffoldMessenger.of(_navigatorKey.currentContext!).showSnackBar(
      SnackBar(
        content: Text(message),
        backgroundColor: backgroundColor,
        duration: duration,
        action: action,
        width: width,
        padding: padding,
        shape: shape,
        animation: animation,
        onVisible: onVisible,
        dismissDirection: dismissDirection,
      ),
    );
  }

  // Navigation observers
  void addObserver(NavigatorObserver observer) {
    // Note: AutoRoute handles observers differently
    // Add observers when creating the router
  }

  void removeObserver(NavigatorObserver observer) {
    // Note: AutoRoute handles observers differently
  }

  // Back button handling
  Future<bool> onWillPop({bool Function()? customHandler}) async {
    if (customHandler != null) {
      return customHandler();
    }

    if (canPop) {
      pop();
      return false;
    }

    return true;
  }

  // Clear navigation stack
  void clearStackAndNavigate(PageRouteInfo route) {
    replaceAll([route]);
  }

  // Get context
  BuildContext get context => _navigatorKey.currentContext!;

  // Check current route
  bool isCurrentRoute(String routeName) {
    return currentRoute == routeName;
  }

  bool isInRoutePath(String routePath) {
    return currentPath.contains(routePath);
  }

  // Navigation history
  List<String> getNavigationHistory() {
    return stack;
  }

  void goBackToRoute(String routeName) {
    popUntil((route) => route.settings.name == routeName);
  }

  // Analytics tracking
  void trackNavigation(String screenName, {Map<String, dynamic>? parameters}) {
    // Integrate with analytics service
    debugPrint('Navigated to: $screenName');
    if (parameters != null) {
      debugPrint('Parameters: $parameters');
    }
  }
}

// Extension for easier navigation
extension NavigationExtensions on BuildContext {
  NavigationService get navigation => NavigationService();

  // AppRouter get router => NavigationService._appRouter; // Temporarily commented out until router is properly handled

  void navigateTo(PageRouteInfo route) {
    NavigationService().push(route);
  }

  void replaceWith(PageRouteInfo route) {
    NavigationService().replace(route);
  }

  void goBack<T>([T? result]) {
    NavigationService().pop(result);
  }

  void showMessage(String message, {bool isError = false}) {
    NavigationService().showSnackBar(
      message: message,
      backgroundColor: isError ? Colors.red : Colors.green,
    );
  }
}

// Navigation animations
class NavigationAnimations {
  static Route<T> fadeTransition<T>(Widget page) {
    return PageRouteBuilder<T>(
      pageBuilder: (context, animation, secondaryAnimation) => page,
      transitionsBuilder: (context, animation, secondaryAnimation, child) {
        return FadeTransition(opacity: animation, child: child);
      },
      transitionDuration: const Duration(milliseconds: 300),
    );
  }

  static Route<T> slideTransition<T>(
    Widget page, {
    SlideDirection direction = SlideDirection.rightToLeft,
  }) {
    return PageRouteBuilder<T>(
      pageBuilder: (context, animation, secondaryAnimation) => page,
      transitionsBuilder: (context, animation, secondaryAnimation, child) {
        const begin = Offset(1.0, 0.0);
        const end = Offset.zero;
        const curve = Curves.easeInOut;

        var tween = Tween(
          begin: begin,
          end: end,
        ).chain(CurveTween(curve: curve));

        if (direction == SlideDirection.leftToRight) {
          tween = Tween(
            begin: const Offset(-1.0, 0.0),
            end: Offset.zero,
          ).chain(CurveTween(curve: curve));
        } else if (direction == SlideDirection.bottomToTop) {
          tween = Tween(
            begin: const Offset(0.0, 1.0),
            end: Offset.zero,
          ).chain(CurveTween(curve: curve));
        } else if (direction == SlideDirection.topToBottom) {
          tween = Tween(
            begin: const Offset(0.0, -1.0),
            end: Offset.zero,
          ).chain(CurveTween(curve: curve));
        }

        return SlideTransition(position: animation.drive(tween), child: child);
      },
      transitionDuration: const Duration(milliseconds: 300),
    );
  }

  static Route<T> scaleTransition<T>(Widget page) {
    return PageRouteBuilder<T>(
      pageBuilder: (context, animation, secondaryAnimation) => page,
      transitionsBuilder: (context, animation, secondaryAnimation, child) {
        return ScaleTransition(
          scale: Tween<double>(begin: 0.0, end: 1.0).animate(
            CurvedAnimation(parent: animation, curve: Curves.fastOutSlowIn),
          ),
          child: child,
        );
      },
      transitionDuration: const Duration(milliseconds: 300),
    );
  }

  static Route<T> rotationTransition<T>(Widget page) {
    return PageRouteBuilder<T>(
      pageBuilder: (context, animation, secondaryAnimation) => page,
      transitionsBuilder: (context, animation, secondaryAnimation, child) {
        return RotationTransition(
          turns: Tween<double>(begin: 0.0, end: 1.0).animate(
            CurvedAnimation(parent: animation, curve: Curves.easeInOut),
          ),
          child: child,
        );
      },
      transitionDuration: const Duration(milliseconds: 500),
    );
  }
}

// Route arguments
class RouteArguments {

  RouteArguments(this.data);
  final Map<String, dynamic> data;

  T? get<T>(String key) {
    return data[key] as T?;
  }

  bool has(String key) {
    return data.containsKey(key);
  }
}

enum SlideDirection { rightToLeft, leftToRight, bottomToTop, topToBottom }
