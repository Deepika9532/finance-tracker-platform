import 'package:auto_route/auto_route.dart';
import 'package:flutter/material.dart';

import 'transactions_page.dart';

@RoutePage(name: 'TransactionsTabRoute')
class TransactionsTab extends StatelessWidget {
  const TransactionsTab({super.key});

  @override
  Widget build(BuildContext context) {
    return const TransactionsPage();
  }
}
