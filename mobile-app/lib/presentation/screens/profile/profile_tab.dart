import 'package:auto_route/auto_route.dart';
import 'package:flutter/material.dart';

import 'profile_page.dart';

@RoutePage(name: 'ProfileTabRoute')
class ProfileTab extends StatelessWidget {
  const ProfileTab({super.key});

  @override
  Widget build(BuildContext context) {
    return const ProfileTabPage();
  }
}
