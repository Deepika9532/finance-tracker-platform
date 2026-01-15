import 'package:auto_route/auto_route.dart';
import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:finance_tracker_mobile/services/auth_service.dart';
import 'package:finance_tracker_mobile/presentation/navigation/app_router.dart';

/// Guard to protect routes that require authentication
class AuthGuard extends AutoRouteGuard {
  final AuthService _authService;

  AuthGuard() : _authService = AuthService();

  @override
  void onNavigation(NavigationResolver resolver, StackRouter router) {
    final isAuthenticated = _authService.isAuthenticated;

    if (isAuthenticated) {
      // User is authenticated, allow navigation
      resolver.next(true);
    } else {
      // User is not authenticated, redirect to login
      resolver.next(false);
      router.replace(const LoginRoute());

      // Show message after a short delay to ensure context is available
      Future.delayed(const Duration(milliseconds: 100), () {
        final context = router.navigatorKey.currentContext;
        if (context != null && context.mounted) {
          ScaffoldMessenger.of(context).showSnackBar(
            const SnackBar(
              content: Text('Please login to continue'),
              backgroundColor: Colors.orange,
              duration: Duration(seconds: 3),
            ),
          );
        }
      });
    }
  }
}

/// Guard to protect routes that should only be accessible to guests (non-authenticated users)
class GuestGuard extends AutoRouteGuard {
  GuestGuard() : _authService = AuthService();
  final AuthService _authService;

  @override
  void onNavigation(NavigationResolver resolver, StackRouter router) {
    final isAuthenticated = _authService.isAuthenticated;

    if (!isAuthenticated) {
      // User is not authenticated, allow navigation
      resolver.next(true);
    } else {
      // User is already authenticated, redirect to dashboard
      resolver.next(false);
      router.replace(const DashboardRoute());
    }
  }
}

/// Guard to handle onboarding flow
class OnboardingGuard extends AutoRouteGuard {
  @override
  void onNavigation(NavigationResolver resolver, StackRouter router) {
    SharedPreferences.getInstance().then((prefs) {
      final hasCompletedOnboarding =
          prefs.getBool('onboarding_completed') ?? false;

      if (!hasCompletedOnboarding) {
        // User hasn't completed onboarding, allow navigation
        resolver.next(true);
      } else {
        // User has completed onboarding, redirect based on auth status
        final authService = AuthService();
        final isAuthenticated = authService.isAuthenticated;
        resolver.next(false);
        if (isAuthenticated) {
          // Redirect authenticated users to dashboard
          router.replace(const DashboardRoute());
        } else {
          // Redirect guests to login
          router.replace(const LoginRoute());
        }
      }
    });
  }
}

/// Guard to protect routes based on user roles
class RoleGuard extends AutoRouteGuard {
  RoleGuard({required this.allowedRoles}) : _authService = AuthService();
  final List<String> allowedRoles;
  final AuthService _authService;

  @override
  void onNavigation(NavigationResolver resolver, StackRouter router) {
    final isAuthenticated = _authService.isAuthenticated;

    if (!isAuthenticated) {
      // User is not authenticated, redirect to login
      resolver.next(false);
      router.replace(const LoginRoute());
      return;
    }

    // Check if user has required role
    // TODO: Implement actual role checking logic
    // Example: _authService.getUserRole().then((userRole) {
    //   final hasPermission = allowedRoles.contains(userRole);
    // });

    const hasPermission = true; // Replace with actual role check

    if (hasPermission) {
      // User has permission, allow navigation
      resolver.next(true);
    } else {
      // User doesn't have permission, redirect to dashboard
      resolver.next(false);
      router.replace(const DashboardRoute());

      // Show unauthorized message
      Future.delayed(const Duration(milliseconds: 100), () {
        final context = router.navigatorKey.currentContext;
        if (context != null && context.mounted) {
          ScaffoldMessenger.of(context).showSnackBar(
            const SnackBar(
              content: Text('You do not have permission to access this page'),
              backgroundColor: Colors.red,
              duration: const Duration(seconds: 3),
            ),
          );
        }
      });
    }
  }
}

/// Guard to redirect to maintenance screen when app is in maintenance mode
class MaintenanceGuard extends AutoRouteGuard {
  @override
  void onNavigation(NavigationResolver resolver, StackRouter router) {
    SharedPreferences.getInstance().then((prefs) {
      final isMaintenance = prefs.getBool('maintenance_mode') ?? false;

      if (!isMaintenance) {
        // App is not in maintenance mode, allow navigation
        resolver.next(true);
      } else {
        // App is in maintenance mode, redirect to maintenance screen
        resolver.next(false);
        router.replace(MaintenanceRoute());
      }
    });
  }
}

/// Guard to check if app update is required
class UpdateRequiredGuard extends AutoRouteGuard {
  @override
  void onNavigation(NavigationResolver resolver, StackRouter router) {
    SharedPreferences.getInstance().then((prefs) {
      // TODO: Get current version from package_info_plus
      // import 'package:package_info_plus/package_info_plus.dart';
      // PackageInfo.fromPlatform().then((packageInfo) {
      //   final currentVersion = packageInfo.version;
      // });

      const currentVersion =
          '1.0.0'; // Replace with actual version from PackageInfo
      final minRequiredVersion = prefs.getString('min_app_version') ?? '1.0.0';

      final isUpdateRequired =
          _compareVersions(currentVersion, minRequiredVersion) < 0;

      if (!isUpdateRequired) {
        // App version is sufficient, allow navigation
        resolver.next(true);
      } else {
        // App needs update, redirect to update screen
        resolver.next(false);
        router.replace(UpdateRequiredRoute());
      }
    });
  }

  /// Compare two version strings (e.g., "1.2.3" vs "1.3.0")
  /// Returns: -1 if version1 < version2, 0 if equal, 1 if version1 > version2
  int _compareVersions(String version1, String version2) {
    final v1 = version1.split('.').map(int.parse).toList();
    final v2 = version2.split('.').map(int.parse).toList();

    for (int i = 0; i < v1.length; i++) {
      if (i >= v2.length) return 1;
      if (v1[i] > v2[i]) return 1;
      if (v1[i] < v2[i]) return -1;
    }

    return v2.length > v1.length ? -1 : 0;
  }
}

/// Guard to check email verification status
class EmailVerificationGuard extends AutoRouteGuard {
  EmailVerificationGuard() : _authService = AuthService();
  final AuthService _authService;

  @override
  void onNavigation(NavigationResolver resolver, StackRouter router) {
    final isAuthenticated = _authService.isAuthenticated;

    if (!isAuthenticated) {
      // User is not authenticated, redirect to login
      resolver.next(false);
      router.replace(const LoginRoute());
      return;
    }

    // TODO: Check if user's email is verified
    // _authService.isEmailVerified().then((isEmailVerified) {
    //   if (isEmailVerified) {
    //     resolver.next(true);
    //   } else {
    //     resolver.next(false);
    //     router.replace(const VerifyEmailRoute(token: 'pending'));
    //   }
    // });

    const isEmailVerified = true; // Replace with actual check

    if (isEmailVerified) {
      // Email is verified, allow navigation
      resolver.next(true);
    } else {
      // Email is not verified, redirect to verification screen
      resolver.next(false);
      router.replace(
        VerifyEmailRoute(token: 'pending'),
      ); // Note: VerifyEmailRoute may not accept const

      Future.delayed(const Duration(milliseconds: 100), () {
        final context = router.navigatorKey.currentContext;
        if (context != null && context.mounted) {
          ScaffoldMessenger.of(context).showSnackBar(
            const SnackBar(
              content: Text('Please verify your email to continue'),
              backgroundColor: Colors.orange,
              duration: const Duration(seconds: 3),
            ),
          );
        }
      });
    }
  }
}

/// Guard to check subscription status (for premium features)
class SubscriptionGuard extends AutoRouteGuard {
  SubscriptionGuard() : _authService = AuthService();
  final AuthService _authService;

  @override
  void onNavigation(NavigationResolver resolver, StackRouter router) {
    final isAuthenticated = _authService.isAuthenticated;

    if (!isAuthenticated) {
      resolver.next(false);
      router.replace(const LoginRoute());
      return;
    }

    // TODO: Check if user has active subscription
    // _authService.hasActiveSubscription().then((hasSubscription) {
    //   if (hasSubscription) {
    //     resolver.next(true);
    //   } else {
    //     resolver.next(false);
    //     router.replace(const DashboardRoute());
    //   }
    // });

    const hasSubscription = true; // Replace with actual check

    if (hasSubscription) {
      resolver.next(true);
    } else {
      // Redirect to subscription/upgrade page
      resolver.next(false);
      router.replace(const DashboardRoute());

      Future.delayed(const Duration(milliseconds: 100), () {
        final context = router.navigatorKey.currentContext;
        if (context != null && context.mounted) {
          ScaffoldMessenger.of(context).showSnackBar(
            const SnackBar(
              content: Text('This feature requires a premium subscription'),
              backgroundColor: Colors.blue,
              duration: const Duration(seconds: 3),
            ),
          );
        }
      });
    }
  }
}

/// Guard to prevent access during certain time periods
class TimeBasedGuard extends AutoRouteGuard {
  TimeBasedGuard({required this.startTime, required this.endTime});
  final TimeOfDay startTime;
  final TimeOfDay endTime;

  @override
  void onNavigation(NavigationResolver resolver, StackRouter router) {
    final now = TimeOfDay.now();
    final currentMinutes = now.hour * 60 + now.minute;
    final startMinutes = startTime.hour * 60 + startTime.minute;
    final endMinutes = endTime.hour * 60 + endTime.minute;

    final isWithinTimeRange =
        currentMinutes >= startMinutes && currentMinutes <= endMinutes;

    if (isWithinTimeRange) {
      resolver.next(true);
    } else {
      resolver.next(false);
      router.replace(DashboardRoute());

      Future.delayed(const Duration(milliseconds: 100), () {
        final context = router.navigatorKey.currentContext;
        if (context != null && context.mounted) {
          ScaffoldMessenger.of(context).showSnackBar(
            SnackBar(
              content: Text(
                'This feature is only available between '
                '${startTime.format(context)} and ${endTime.format(context)}',
              ),
              backgroundColor: Colors.orange,
              duration: const Duration(seconds: 3),
            ),
          );
        }
      });
    }
  }
}

/// Guard to check network connectivity
class NetworkGuard extends AutoRouteGuard {
  @override
  void onNavigation(NavigationResolver resolver, StackRouter router) {
    // TODO: Implement actual network check
    // You can use connectivity_plus package for this
    // import 'package:connectivity_plus/connectivity_plus.dart';
    // Connectivity().checkConnectivity().then((connectivityResult) {
    //   final hasNetwork = connectivityResult != ConnectivityResult.none;
    //   if (hasNetwork) {
    //     resolver.next(true);
    //   } else {
    //     resolver.next(false);
    //     router.replace(DashboardRoute());
    //   }
    // });

    const hasNetwork = true; // Replace with actual network check

    if (hasNetwork) {
      resolver.next(true);
    } else {
      resolver.next(false);
      router.replace(DashboardRoute());

      Future.delayed(const Duration(milliseconds: 100), () {
        final context = router.navigatorKey.currentContext;
        if (context != null && context.mounted) {
          ScaffoldMessenger.of(context).showSnackBar(
            const SnackBar(
              content: Text('This feature requires an internet connection'),
              backgroundColor: Colors.red,
              duration: Duration(seconds: 3),
            ),
          );
        }
      });
    }
  }
}

/// Guard to check device biometric availability (for sensitive operations)
class BiometricGuard extends AutoRouteGuard {
  @override
  void onNavigation(NavigationResolver resolver, StackRouter router) {
    // TODO: Implement biometric check
    // You can use local_auth package for this
    // import 'package:local_auth/local_auth.dart';
    // final localAuth = LocalAuthentication();
    // localAuth.canCheckBiometrics.then((canCheckBiometrics) {
    //   if (canCheckBiometrics) {
    //     localAuth.authenticate(
    //       localizedReason: 'Please authenticate to access this feature',
    //       options: const AuthenticationOptions(
    //         biometricOnly: true,
    //         stickyAuth: true,
    //       ),
    //     ).then((isAuthenticated) {
    //       if (isAuthenticated) {
    //         resolver.next(true);
    //       } else {
    //         resolver.next(false);
    //         router.replace(DashboardRoute());
    //       }
    //     });
    //   } else {
    //     resolver.next(false);
    //     router.replace(DashboardRoute());
    //   }
    // });

    const isBiometricAuthenticated = true; // Replace with actual check

    if (isBiometricAuthenticated) {
      resolver.next(true);
    } else {
      resolver.next(false);
      router.replace(DashboardRoute());

      Future.delayed(const Duration(milliseconds: 100), () {
        final context = router.navigatorKey.currentContext;
        if (context != null && context.mounted) {
          ScaffoldMessenger.of(context).showSnackBar(
            const SnackBar(
              content: Text('Biometric authentication required'),
              backgroundColor: Colors.red,
              duration: Duration(seconds: 3),
            ),
          );
        }
      });
    }
  }
}
