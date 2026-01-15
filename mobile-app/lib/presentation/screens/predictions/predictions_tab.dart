import 'package:auto_route/auto_route.dart';
import 'package:flutter/material.dart';

import 'package:finance_tracker_mobile/presentation/screens/predictions/predictions_page.dart';

@RoutePage(name: 'PredictionsTabRoute')
class PredictionsTab extends StatelessWidget {
  const PredictionsTab({super.key});

  @override
  Widget build(BuildContext context) {
    return const PredictionsTabPage();
  }
}
