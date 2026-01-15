import 'package:flutter/material.dart';

// Import your screens here
// Example:
// import '../features/home/presentation/pages/home_page.dart';
// import '../features/profile/presentation/pages/profile_page.dart';
// import '../features/auth/presentation/pages/login_page.dart';

class AppRoutes {
  // Navigator Key for global navigation
  static final GlobalKey<NavigatorState> navigatorKey =
      GlobalKey<NavigatorState>();

  // Route Names
  static const String initial = '/';
  static const String home = '/home';
  static const String login = '/login';
  static const String register = '/register';
  static const String profile = '/profile';
  static const String settings = '/settings';
  static const String details = '/details';
  static const String splash = '/splash';
  static const String onboarding = '/onboarding';
  static const String forgotPassword = '/forgot-password';
  static const String resetPassword = '/reset-password';
  static const String editProfile = '/edit-profile';
  static const String notifications = '/notifications';
  static const String search = '/search';
  static const String about = '/about';
  static const String help = '/help';
  static const String termsOfService = '/terms-of-service';
  static const String privacyPolicy = '/privacy-policy';

  // Static Routes Map
  static Map<String, WidgetBuilder> get routes {
    return {
      initial: (context) =>
          const Placeholder(), // Replace with your initial page
      // home: (context) => const HomePage(),
      // login: (context) => const LoginPage(),
      // register: (context) => const RegisterPage(),
      // profile: (context) => const ProfilePage(),
      // settings: (context) => const SettingsPage(),
      // Add more static routes here
    };
  }

  // Generate Route for dynamic routing with arguments
  static Route<dynamic>? onGenerateRoute(RouteSettings settings) {
    switch (settings.name) {
      case details:
        // Example: Handle route with arguments
        final args = settings.arguments as Map<String, dynamic>?;
        return MaterialPageRoute(
          builder: (context) =>
              const Placeholder(), // Replace with DetailsPage(args)
          settings: settings,
        );

      case editProfile:
        return MaterialPageRoute(
          builder: (context) =>
              const Placeholder(), // Replace with EditProfilePage()
          settings: settings,
        );

      // Add more dynamic routes here

      default:
        return null;
    }
  }

  // Unknown Route Handler
  static Route<dynamic> onUnknownRoute(RouteSettings settings) {
    return MaterialPageRoute(
      builder: (context) => const NotFoundPage(),
      settings: settings,
    );
  }

  // Navigation Helper Methods

  /// Navigate to a named route
  static Future<T?>? navigateTo<T>(String routeName, {Object? arguments}) {
    return navigatorKey.currentState?.pushNamed<T>(
      routeName,
      arguments: arguments,
    );
  }

  /// Navigate and replace current route
  static Future<T?>? navigateToAndReplace<T>(
    String routeName, {
    Object? arguments,
  }) {
    return navigatorKey.currentState?.pushReplacementNamed<T, dynamic>(
      routeName,
      arguments: arguments,
    );
  }

  /// Navigate and remove all previous routes
  static Future<T?>? navigateToAndRemoveUntil<T>(
    String routeName, {
    Object? arguments,
    bool Function(Route<dynamic>)? predicate,
  }) {
    return navigatorKey.currentState?.pushNamedAndRemoveUntil<T>(
      routeName,
      predicate ?? (route) => false,
      arguments: arguments,
    );
  }

  /// Pop current route
  static void pop<T>([T? result]) {
    navigatorKey.currentState?.pop<T>(result);
  }

  /// Pop until a specific route
  static void popUntil(String routeName) {
    navigatorKey.currentState?.popUntil(ModalRoute.withName(routeName));
  }

  /// Check if can pop
  static bool canPop() {
    return navigatorKey.currentState?.canPop() ?? false;
  }

  /// Navigate with Material page route
  static Future<T?>? navigateToPage<T>(Widget page) {
    return navigatorKey.currentState?.push<T>(
      MaterialPageRoute(builder: (context) => page),
    );
  }

  /// Navigate with custom page route
  static Future<T?>? navigateToPageWithTransition<T>(
    Widget page, {
    RouteTransitionsBuilder? transitionsBuilder,
    Duration transitionDuration = const Duration(milliseconds: 300),
  }) {
    return navigatorKey.currentState?.push<T>(
      PageRouteBuilder(
        pageBuilder: (context, animation, secondaryAnimation) => page,
        transitionsBuilder:
            transitionsBuilder ??
            (context, animation, secondaryAnimation, child) {
              return FadeTransition(opacity: animation, child: child);
            },
        transitionDuration: transitionDuration,
      ),
    );
  }

  /// Navigate with slide transition
  static Future<T?>? navigateToPageWithSlide<T>(
    Widget page, {
    AxisDirection direction = AxisDirection.left,
  }) {
    Offset beginOffset;
    switch (direction) {
      case AxisDirection.up:
        beginOffset = const Offset(0.0, 1.0);
        break;
      case AxisDirection.down:
        beginOffset = const Offset(0.0, -1.0);
        break;
      case AxisDirection.left:
        beginOffset = const Offset(1.0, 0.0);
        break;
      case AxisDirection.right:
        beginOffset = const Offset(-1.0, 0.0);
        break;
    }

    return navigatorKey.currentState?.push<T>(
      PageRouteBuilder(
        pageBuilder: (context, animation, secondaryAnimation) => page,
        transitionsBuilder: (context, animation, secondaryAnimation, child) {
          return SlideTransition(
            position: Tween<Offset>(begin: beginOffset, end: Offset.zero)
                .animate(
                  CurvedAnimation(parent: animation, curve: Curves.easeInOut),
                ),
            child: child,
          );
        },
      ),
    );
  }

  /// Show modal bottom sheet with route
  static Future<T?> showBottomSheetRoute<T>(
    BuildContext context,
    Widget child, {
    bool isDismissible = true,
    bool enableDrag = true,
    Color? backgroundColor,
  }) {
    return showModalBottomSheet<T>(
      context: context,
      isDismissible: isDismissible,
      enableDrag: enableDrag,
      backgroundColor: backgroundColor,
      isScrollControlled: true,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(16)),
      ),
      builder: (context) => child,
    );
  }

  /// Show dialog route
  static Future<T?> showDialogRoute<T>(
    BuildContext context,
    Widget child, {
    bool barrierDismissible = true,
  }) {
    return showDialog<T>(
      context: context,
      barrierDismissible: barrierDismissible,
      builder: (context) => child,
    );
  }
}

// 404 Not Found Page
class NotFoundPage extends StatelessWidget {
  const NotFoundPage({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Page Not Found')),
      body: Center(
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            const Icon(Icons.error_outline, size: 80, color: Colors.red),
            const SizedBox(height: 24),
            const Text(
              '404',
              style: TextStyle(fontSize: 48, fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 16),
            const Text(
              'Page Not Found',
              style: TextStyle(fontSize: 24, fontWeight: FontWeight.w500),
            ),
            const SizedBox(height: 8),
            const Padding(
              padding: EdgeInsets.symmetric(horizontal: 32),
              child: Text(
                'The page you are looking for does not exist.',
                textAlign: TextAlign.center,
                style: TextStyle(fontSize: 16),
              ),
            ),
            const SizedBox(height: 32),
            ElevatedButton.icon(
              onPressed: () {
                AppRoutes.navigateToAndRemoveUntil(AppRoutes.initial);
              },
              icon: const Icon(Icons.home),
              label: const Text('Go to Home'),
            ),
          ],
        ),
      ),
    );
  }
}
