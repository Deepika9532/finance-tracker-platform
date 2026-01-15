import 'package:auto_route/annotations.dart';
import 'package:auto_route/auto_route.dart';
import 'package:finance_tracker_mobile/presentation/navigation/route_guards.dart';

// Core Screens
import 'package:finance_tracker_mobile/presentation/screens/splash/splash_page.dart';
import 'package:finance_tracker_mobile/presentation/screens/onboarding/onboarding_page.dart';
import 'package:finance_tracker_mobile/presentation/screens/dashboard/dashboard_page.dart';

// Authentication Screens
import 'package:finance_tracker_mobile/presentation/screens/auth/login_page.dart';
import 'package:finance_tracker_mobile/presentation/screens/auth/register/register_page.dart';
import 'package:finance_tracker_mobile/presentation/screens/auth/forgot_password_page.dart';
import 'package:finance_tracker_mobile/presentation/screens/auth/reset_password_page.dart';
import 'package:finance_tracker_mobile/presentation/screens/auth/verify_email_page.dart';

// Main Feature Screens
import 'package:finance_tracker_mobile/presentation/screens/transactions/transactions_page.dart';
import 'package:finance_tracker_mobile/presentation/screens/transactions/transaction_detail_page.dart';
import 'package:finance_tracker_mobile/presentation/screens/analytics/analytics_page.dart';
import 'package:finance_tracker_mobile/presentation/screens/predictions/predictions_page.dart';
import 'package:finance_tracker_mobile/presentation/screens/profile/profile_page.dart';
import 'package:finance_tracker_mobile/presentation/screens/profile/edit_profile_page.dart';

// Settings Screens
import 'package:finance_tracker_mobile/presentation/screens/settings/settings_page.dart';
import 'package:finance_tracker_mobile/presentation/screens/settings/security_page.dart';
import 'package:finance_tracker_mobile/presentation/screens/settings/notifications/notifications_page.dart';
import 'package:finance_tracker_mobile/presentation/screens/settings/preferences/preferences_page.dart';

// System Screens
import 'package:finance_tracker_mobile/presentation/system/maintenance_page.dart';
import 'package:finance_tracker_mobile/presentation/system/update_required_page.dart';

part 'app_router.gr.dart';

/// Router configuration for the Finance Tracker application
///
/// This class defines all the routes and navigation structure for the app.
/// It uses AutoRoute to generate type-safe navigation and handles route
/// guards for protected routes.
@AutoRouterConfig(replaceInRouteName: 'Page,Route')
class AppRouter extends _$AppRouter {
  @override
  List<AutoRoute> get routes => [
    /// Initial splash screen that determines the user's entry point
    AutoRoute(page: SplashRoute.page, path: '/', initial: true),

    /// Onboarding flow for new users
    AutoRoute(
      page: OnboardingRoute.page,
      path: '/onboarding',
      guards: [OnboardingGuard()],
    ),

    /// Authentication routes (public access)
    AutoRoute(page: LoginRoute.page, path: '/login', guards: [GuestGuard()]),
    AutoRoute(
      page: RegisterRoute.page,
      path: '/register',
      guards: [GuestGuard()],
    ),
    AutoRoute(
      page: ForgotPasswordRoute.page,
      path: '/forgot-password',
      guards: [GuestGuard()],
    ),
    AutoRoute(
      page: ResetPasswordRoute.page,
      path: '/reset-password/:token',
      guards: [GuestGuard()],
    ),
    AutoRoute(page: VerifyEmailRoute.page, path: '/verify-email/:token'),

    /// Main dashboard with tabbed navigation
    /// Contains protected routes that require authentication
    AutoRoute(
      page: DashboardRoute.page,
      path: '/dashboard',
      guards: [AuthGuard()],
      children: [
        // Transactions tab - default tab when dashboard opens
        AutoRoute(
          page: TransactionsTabRoute.page,
          path: 'transactions',
          initial: true,
        ),
        // Analytics tab
        AutoRoute(page: AnalyticsTabRoute.page, path: 'analytics'),
        // Predictions tab
        AutoRoute(page: PredictionsTabRoute.page, path: 'predictions'),
        // Profile tab
        AutoRoute(page: ProfileTabRoute.page, path: 'profile'),
      ],
    ),

    /// Settings routes
    AutoRoute(
      page: SettingsRoute.page,
      path: '/settings',
      guards: [AuthGuard()],
    ),
    AutoRoute(
      page: SecurityRoute.page,
      path: '/settings/security',
      guards: [AuthGuard()],
    ),
    AutoRoute(
      page: NotificationsRoute.page,
      path: '/settings/notifications',
      guards: [AuthGuard()],
    ),
    AutoRoute(
      page: PreferencesRoute.page,
      path: '/settings/preferences',
      guards: [AuthGuard()],
    ),

    /// Transaction-related routes
    AutoRoute(
      page: TransactionDetailRoute.page,
      path: '/transaction/:id',
      guards: [AuthGuard()],
    ),
    AutoRoute(
      page: AddTransactionRoute.page,
      path: '/transaction/add',
      guards: [AuthGuard()],
    ),

    /// Profile management routes
    AutoRoute(
      page: EditProfileRoute.page,
      path: '/profile/edit',
      guards: [AuthGuard()],
    ),

    /// System-level routes
    AutoRoute(page: MaintenanceRoute.page, path: '/maintenance'),
    AutoRoute(page: UpdateRequiredRoute.page, path: '/update-required'),
  ];
}

class _$AppRouter {}
