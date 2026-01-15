import 'package:finance_tracker_mobile/app/routes.dart';
import 'package:finance_tracker_mobile/app/theme/app_theme.dart';
import 'package:finance_tracker_mobile/app/theme/dark_theme.dart';
import 'package:flutter/material.dart';

void main() {
  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Finance Tracker',
      debugShowCheckedModeBanner: false,

      // Theme Configuration
      theme: AppTheme.lightTheme,
      darkTheme: DarkTheme.theme,
      themeMode: ThemeMode.system,

      // Routing Configuration
      initialRoute: AppRoutes.initial,
      routes: AppRoutes.routes,
      onGenerateRoute: AppRoutes.onGenerateRoute,
      onUnknownRoute: AppRoutes.onUnknownRoute,

      // Navigator Configuration
      navigatorKey: AppRoutes.navigatorKey,

      // Locale Configuration
      supportedLocales: const [Locale('en', 'US'), Locale('es', 'ES')],

      // Builder for additional configuration
      builder: (context, child) {
        return MediaQuery(
          data: MediaQuery.of(
            context,
          ).copyWith(textScaler: const TextScaler.linear(1.0)),
          child: child!,
        );
      },
    );
  }
}

// Alternative StatefulWidget version with theme switching capability
class MyAppStateful extends StatefulWidget {
  const MyAppStateful({super.key});

  @override
  State<MyAppStateful> createState() => _MyAppStatefulState();
}

class _MyAppStatefulState extends State<MyAppStateful> {
  ThemeMode _themeMode = ThemeMode.system;

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Finance Tracker',
      debugShowCheckedModeBanner: false,

      // Theme Configuration
      theme: AppTheme.lightTheme,
      darkTheme: DarkTheme.theme,
      themeMode: _themeMode,

      // Routing Configuration
      initialRoute: AppRoutes.initial,
      routes: AppRoutes.routes,
      onGenerateRoute: AppRoutes.onGenerateRoute,
      onUnknownRoute: AppRoutes.onUnknownRoute,

      // Navigator Configuration
      navigatorKey: AppRoutes.navigatorKey,

      // Locale Configuration
      supportedLocales: const [Locale('en', 'US'), Locale('es', 'ES')],

      // Builder for additional configuration
      builder: (context, child) {
        return MediaQuery(
          data: MediaQuery.of(
            context,
          ).copyWith(textScaler: const TextScaler.linear(1.0)),
          child: child!,
        );
      },
    );
  }
}

// Theme Manager for accessing theme toggle function
class ThemeManager {
  factory ThemeManager() => _instance;
  ThemeManager._internal();
  static final ThemeManager _instance = ThemeManager._internal();

  final ValueNotifier<ThemeMode> themeModeNotifier = ValueNotifier(
    ThemeMode.system,
  );

  void toggleTheme(ThemeMode mode) {
    themeModeNotifier.value = mode;
  }

  ThemeMode get currentTheme => themeModeNotifier.value;
}

// App with ThemeManager integration
class MyAppWithThemeManager extends StatelessWidget {
  const MyAppWithThemeManager({super.key});

  @override
  Widget build(BuildContext context) {
    return ValueListenableBuilder<ThemeMode>(
      valueListenable: ThemeManager().themeModeNotifier,
      builder: (context, themeMode, child) {
        return MaterialApp(
          title: 'Finance Tracker',
          debugShowCheckedModeBanner: false,

          // Theme Configuration
          theme: AppTheme.lightTheme,
          darkTheme: DarkTheme.theme,
          themeMode: themeMode,

          // Routing Configuration
          initialRoute: AppRoutes.initial,
          routes: AppRoutes.routes,
          onGenerateRoute: AppRoutes.onGenerateRoute,
          onUnknownRoute: AppRoutes.onUnknownRoute,

          // Navigator Configuration
          navigatorKey: AppRoutes.navigatorKey,

          // Locale Configuration
          supportedLocales: const [Locale('en', 'US'), Locale('es', 'ES')],

          // Builder for additional configuration
          builder: (context, child) {
            return MediaQuery(
              data: MediaQuery.of(
                context,
              ).copyWith(textScaler: const TextScaler.linear(1.0)),
              child: child!,
            );
          },
        );
      },
    );
  }
}
