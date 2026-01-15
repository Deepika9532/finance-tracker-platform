import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';

/// Provider-based version of OnboardingController
/// Add this to pubspec.yaml: provider: ^6.1.1
class OnboardingProvider extends ChangeNotifier {
  // Page controller for PageView
  final PageController pageController = PageController();

  // Current page index
  int _currentPage = 0;
  int get currentPage => _currentPage;

  // Onboarding page data model
  final List<OnboardingPage> onboardingPages = [
    OnboardingPage(
      title: 'Welcome to Finance Tracker',
      description:
      'Take control of your finances with smart tracking and insights that help you make better financial decisions.',
      icon: Icons.waving_hand_rounded,
      color: Colors.blue,
    ),
    OnboardingPage(
      title: 'Track Your Expenses',
      description:
      'Easily track all your expenses and income in one place. See where your money goes with intuitive categorization.',
      icon: Icons.account_balance_wallet_rounded,
      color: Colors.green,
    ),
    OnboardingPage(
      title: 'Smart Analytics',
      description:
      'Get detailed insights into your spending patterns with beautiful charts and analytics.',
      icon: Icons.analytics_rounded,
      color: Colors.orange,
    ),
    OnboardingPage(
      title: 'Secure & Private',
      description:
      'Your financial data is encrypted and secure. Your privacy is our top priority.',
      icon: Icons.security_rounded,
      color: Colors.purple,
    ),
  ];

  // Update current page when user swipes
  void onPageChanged(int index) {
    _currentPage = index;
    notifyListeners(); // Notify UI to rebuild
  }

  // Navigate to next page or complete onboarding
  Future<void> nextPage(BuildContext context) async {
    if (_currentPage < onboardingPages.length - 1) {
      await pageController.nextPage(
        duration: const Duration(milliseconds: 300),
        curve: Curves.easeInOut,
      );
    } else {
      await completeOnboarding(context);
    }
  }

  // Skip onboarding
  Future<void> skipOnboarding(BuildContext context) async {
    await completeOnboarding(context);
  }

  // Complete onboarding and navigate to main app
  Future<void> completeOnboarding(BuildContext context) async {
    // Save onboarding completion status
    final prefs = await SharedPreferences.getInstance();
    await prefs.setBool('onboarding_completed', true);

    // Navigate to login or home screen
    if (context.mounted) {
      Navigator.of(context).pushReplacementNamed('/login');
    }
  }

  @override
  void dispose() {
    pageController.dispose();
    super.dispose();
  }
}

// Data model for onboarding pages
class OnboardingPage {

  OnboardingPage({
    required this.title,
    required this.description,
    required this.icon,
    required this.color,
  });
  final String title;
  final String description;
  final IconData icon;
  final Color color;
}