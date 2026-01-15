import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'package:finance_tracker_mobile/app/providers/onboarding_provider.dart';

/// Provider-based Onboarding Screen
///
/// To use this, wrap your app with ChangeNotifierProvider:
///
/// ```dart
/// void main() {
///   runApp(
///     ChangeNotifierProvider(
///       create: (_) => OnboardingProvider(),
///       child: MyApp(),
///     ),
///   );
/// }
/// ```
class OnboardingScreenProvider extends StatelessWidget {
  const OnboardingScreenProvider({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: SafeArea(
        child: Column(
          children: [
            // Skip button
            Padding(
              padding: const EdgeInsets.all(16.0),
              child: Align(
                alignment: Alignment.topRight,
                child: Consumer<OnboardingProvider>(
                  builder: (context, provider, child) {
                    return TextButton(
                      onPressed: () => provider.skipOnboarding(context),
                      child: Text(
                        'Skip',
                        style: TextStyle(
                          fontSize: 16,
                          color: Colors.grey[600],
                          fontWeight: FontWeight.w500,
                        ),
                      ),
                    );
                  },
                ),
              ),
            ),

            // PageView for onboarding content
            Expanded(
              child: Consumer<OnboardingProvider>(
                builder: (context, provider, child) {
                  return PageView.builder(
                    controller: provider.pageController,
                    onPageChanged: provider.onPageChanged,
                    itemCount: provider.onboardingPages.length,
                    itemBuilder: (context, index) {
                      final page = provider.onboardingPages[index];
                      return Padding(
                        padding: const EdgeInsets.symmetric(horizontal: 24.0),
                        child: Column(
                          mainAxisAlignment: MainAxisAlignment.center,
                          children: [
                            // Image/Icon
                            Container(
                              height: 300,
                              width: 300,
                              decoration: BoxDecoration(
                                color: page.color.withOpacity(0.1),
                                borderRadius: BorderRadius.circular(20),
                              ),
                              child: Icon(
                                page.icon,
                                size: 150,
                                color: page.color,
                              ),
                            ),
                            const SizedBox(height: 50),

                            // Title
                            Text(
                              page.title,
                              textAlign: TextAlign.center,
                              style: const TextStyle(
                                fontSize: 28,
                                fontWeight: FontWeight.bold,
                                color: Colors.black87,
                              ),
                            ),
                            const SizedBox(height: 20),

                            // Description
                            Text(
                              page.description,
                              textAlign: TextAlign.center,
                              style: TextStyle(
                                fontSize: 16,
                                color: Colors.grey[600],
                                height: 1.5,
                              ),
                            ),
                          ],
                        ),
                      );
                    },
                  );
                },
              ),
            ),

            // Page indicators and navigation
            Padding(
              padding: const EdgeInsets.all(24.0),
              child: Consumer<OnboardingProvider>(
                builder: (context, provider, child) {
                  return Column(
                    children: [
                      // Page indicators
                      Row(
                        mainAxisAlignment: MainAxisAlignment.center,
                        children: List.generate(
                          provider.onboardingPages.length,
                              (index) => AnimatedContainer(
                            duration: const Duration(milliseconds: 300),
                            margin: const EdgeInsets.symmetric(horizontal: 4),
                            height: 8,
                            width: provider.currentPage == index ? 24 : 8,
                            decoration: BoxDecoration(
                              color: provider.currentPage == index
                                  ? Theme.of(context).primaryColor
                                  : Colors.grey[300],
                              borderRadius: BorderRadius.circular(4),
                            ),
                          ),
                        ),
                      ),
                      const SizedBox(height: 40),

                      // Next/Get Started button
                      SizedBox(
                        width: double.infinity,
                        height: 56,
                        child: ElevatedButton(
                          onPressed: () => provider.nextPage(context),
                          style: ElevatedButton.styleFrom(
                            backgroundColor: Theme.of(context).primaryColor,
                            foregroundColor: Colors.white,
                            shape: RoundedRectangleBorder(
                              borderRadius: BorderRadius.circular(16),
                            ),
                            elevation: 0,
                          ),
                          child: Text(
                            provider.currentPage ==
                                provider.onboardingPages.length - 1
                                ? 'Get Started'
                                : 'Next',
                            style: const TextStyle(
                              fontSize: 18,
                              fontWeight: FontWeight.w600,
                            ),
                          ),
                        ),
                      ),
                    ],
                  );
                },
              ),
            ),
          ],
        ),
      ),
    );
  }
}