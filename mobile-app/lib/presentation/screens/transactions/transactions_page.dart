import 'package:auto_route/auto_route.dart';
import 'package:flutter/material.dart';

@RoutePage(name: 'TransactionsTabRoute')
class TransactionsTab extends StatelessWidget {
  const TransactionsTab({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Transactions')),
      body: const TransactionsPage(),
      floatingActionButton: FloatingActionButton(
        onPressed: () {
          // Navigate to add transaction page
          // context.router.push(const AddTransactionRoute());
        },
        child: const Icon(Icons.add),
      ),
    );
  }
}

// Your existing TransactionsPage widget
class TransactionsPage extends StatelessWidget {
  const TransactionsPage({super.key});

  @override
  Widget build(BuildContext context) {
    return const Center(child: Text('Transactions Content'));
  }
}
