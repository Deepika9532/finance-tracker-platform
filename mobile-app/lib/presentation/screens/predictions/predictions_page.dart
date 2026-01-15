import 'package:flutter/material.dart';
import 'package:auto_route/auto_route.dart';
import 'package:finance_tracker_mobile/presentation/screens/predictions/predictions_screen.dart';

@RoutePage()
class PredictionsTabPage extends StatelessWidget {
  const PredictionsTabPage({super.key});

  @override
  Widget build(BuildContext context) {
    return const PredictionsScreen(showBackButton: false);
  }
}
