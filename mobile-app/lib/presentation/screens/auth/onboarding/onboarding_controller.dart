import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';

class OnboardingController {

  OnboardingController({this.onPageUpdate});
  // Page controller for PageView
  final PageController pageController = PageController();

  // Current page index
  int _currentPage = 0;
  int get currentPage => _currentPage;

  // Callback for updating UI
  final Function(int)? onPageUpdate;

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
    onPageUpdate?.call(index);
  }

  // Navigate to next page or complete onboarding
  void nextPage(BuildContext context) {
    if (_currentPage < onboardingPages.length - 1) {
      pageController.nextPage(
        duration: const Duration(milliseconds: 300),
        curve: Curves.easeInOut,
      );
    } else {
      completeOnboarding(context);
    }
  }

  // Skip onboarding
  void skipOnboarding(BuildContext context) {
    completeOnboarding(context);
  }

  // Complete onboarding and navigate to main app
  Future<void> completeOnboarding(BuildContext context) async {
    // Save onboarding completion status
    final prefs = await SharedPreferences.getInstance();
    await prefs.setBool('onboarding_completed', true);

    // Navigate to login or home screen
    if (context.mounted) {
      // Using named routes
      Navigator.of(context).pushReplacementNamed('/login');

      // Or using direct navigation:
      // Navigator.of(context).pushReplacement(
      //   MaterialPageRoute(builder: (context) => const LoginPage()),
      // );
    }
  }

  // Dispose resources
  void dispose() {
    pageController.dispose();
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