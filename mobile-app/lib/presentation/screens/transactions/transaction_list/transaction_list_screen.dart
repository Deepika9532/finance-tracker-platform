import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'package:finance_tracker_mobile/presentation/screens/transactions/transaction_list/transaction_list_controller.dart';
import 'package:finance_tracker_mobile/presentation/screens/transactions/transaction_list/widgets/transaction_item.dart';
import 'package:finance_tracker_mobile/presentation/screens/transactions/transaction_list/widgets/transaction_filter.dart';
import 'package:finance_tracker_mobile/presentation/screens/transactions/transaction_list/widgets/transaction_sort.dart';

// Note: This screen assumes you have a way to inject/instantiate the controller
// You might want to use a Provider, Riverpod, or another state management solution

class TransactionListScreen extends StatelessWidget {
  const TransactionListScreen({super.key});

  @override
  Widget build(BuildContext context) {
    return ChangeNotifierProvider(
      create: (context) => TransactionListController(
        // You would inject the usecases here
        // getTransactionsUsecase: context.read<GetTransactionsUseCase>(),
        // deleteTransactionUsecase: context.read<DeleteTransactionUseCase>(),
        // For now, we'll pass dummy values - you'll need to provide actual instances
        getTransactionsUsecase: context.read(), // Replace with actual usecase
        deleteTransactionUsecase: context.read(), // Replace with actual usecase
      ),
      child: Consumer<TransactionListController>(
        builder: (context, controller, child) {
          // Initialize the controller
          WidgetsBinding.instance.addPostFrameCallback((_) {
            if (controller.state == TransactionListState.initial) {
              controller.loadTransactions();
            }
          });

          return Scaffold(
            backgroundColor: Colors.grey[50],
            appBar: AppBar(
              elevation: 0,
              backgroundColor: Colors.white,
              title: const Text(
                'Transactions',
                style: TextStyle(
                  color: Colors.black87,
                  fontWeight: FontWeight.bold,
                ),
              ),
              iconTheme: const IconThemeData(color: Colors.black87),
              actions: [
                IconButton(
                  icon: const Icon(Icons.search),
                  onPressed: () {
                    // Implement search functionality
                    // controller.showSearch(context);
                  },
                ),
                IconButton(
                  icon: const Icon(Icons.filter_list),
                  onPressed: () => _showFilterSheet(context, controller),
                ),
              ],
            ),
            body: Column(
              children: [
                // Filter chips
                if (controller.hasActiveFilters())
                  Container(
                    width: double.infinity,
                    padding: const EdgeInsets.symmetric(
                      horizontal: 16,
                      vertical: 12,
                    ),
                    color: Colors.white,
                    child: Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        if (controller.selectedCategory != null)
                          _buildFilterChip(
                            label: controller.selectedCategory!,
                            onDelete: () => controller.clearCategoryFilter(),
                          ),
                        if (controller.selectedType != null)
                          _buildFilterChip(
                            label: controller.selectedType.toString().split(
                              '.',
                            )[1], // Gets 'income' or 'expense'
                            onDelete: () => controller.clearTypeFilter(),
                          ),
                        if (controller.dateRange != null)
                          _buildFilterChip(
                            label: 'Date Range',
                            onDelete: () => controller.clearDateFilter(),
                          ),
                        TextButton.icon(
                          onPressed: controller.clearAllFilters,
                          icon: const Icon(Icons.clear_all, size: 16),
                          label: const Text('Clear All'),
                          style: TextButton.styleFrom(
                            padding: const EdgeInsets.symmetric(horizontal: 12),
                          ),
                        ),
                      ],
                    ),
                  ),

                // Sort bar
                Container(
                  width: double.infinity,
                  padding: const EdgeInsets.symmetric(
                    horizontal: 16,
                    vertical: 12,
                  ),
                  decoration: BoxDecoration(
                    color: Colors.white,
                    border: Border(
                      bottom: BorderSide(color: Colors.grey[200]!),
                    ),
                  ),
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      Text(
                        '\${controller.filteredTransactions.length} transactions',
                        style: TextStyle(fontSize: 14, color: Colors.grey[600]),
                      ),
                      InkWell(
                        onTap: () => _showSortSheet(context, controller),
                        child: Row(
                          children: [
                            Text(
                              controller.sortBy,
                              style: const TextStyle(
                                fontSize: 14,
                                color: Colors.blue,
                                fontWeight: FontWeight.w500,
                              ),
                            ),
                            const SizedBox(width: 4),
                            const Icon(
                              Icons.swap_vert,
                              size: 18,
                              color: Colors.blue,
                            ),
                          ],
                        ),
                      ),
                    ],
                  ),
                ),

                // Transaction list
                Expanded(
                  child: switch (controller.state) {
                    TransactionListState.loading => const Center(
                      child: CircularProgressIndicator(),
                    ),
                    TransactionListState.error => Center(
                      child: Column(
                        mainAxisAlignment: MainAxisAlignment.center,
                        children: [
                          const Icon(
                            Icons.error_outline,
                            size: 64,
                            color: Colors.red,
                          ),
                          const SizedBox(height: 16),
                          const Text(
                            'Error loading transactions',
                            style: TextStyle(fontSize: 18, color: Colors.red),
                          ),
                          Text(
                            controller.error ?? 'Unknown error',
                            style: const TextStyle(
                              fontSize: 14,
                              color: Colors.grey,
                            ),
                          ),
                          const SizedBox(height: 16),
                          ElevatedButton(
                            onPressed: controller.loadTransactions,
                            child: const Text('Retry'),
                          ),
                        ],
                      ),
                    ),
                    TransactionListState.loaded ||
                    TransactionListState.initial =>
                      controller.filteredTransactions.isEmpty
                          ? Center(
                              child: Column(
                                mainAxisAlignment: MainAxisAlignment.center,
                                children: [
                                  Icon(
                                    Icons.receipt_long_outlined,
                                    size: 64,
                                    color: Colors.grey[300],
                                  ),
                                  const SizedBox(height: 16),
                                  Text(
                                    'No transactions found',
                                    style: TextStyle(
                                      fontSize: 18,
                                      color: Colors.grey[600],
                                    ),
                                  ),
                                  const SizedBox(height: 8),
                                  Text(
                                    'Try adjusting your filters',
                                    style: TextStyle(
                                      fontSize: 14,
                                      color: Colors.grey[500],
                                    ),
                                  ),
                                ],
                              ),
                            )
                          : RefreshIndicator(
                              onRefresh: controller.refreshTransactions,
                              child: ListView.builder(
                                padding: const EdgeInsets.all(16),
                                itemCount:
                                    controller.groupedTransactions.length,
                                itemBuilder: (context, index) {
                                  final group =
                                      controller.groupedTransactions[index];
                                  return Column(
                                    crossAxisAlignment:
                                        CrossAxisAlignment.start,
                                    children: [
                                      Padding(
                                        padding: const EdgeInsets.symmetric(
                                          horizontal: 4,
                                          vertical: 12,
                                        ),
                                        child: Text(
                                          group['date'],
                                          style: TextStyle(
                                            fontSize: 14,
                                            fontWeight: FontWeight.w600,
                                            color: Colors.grey[700],
                                          ),
                                        ),
                                      ),
                                      ...List.generate(
                                        (group['transactions'] as List).length,
                                        (i) => TransactionItem(
                                          transaction: group['transactions'][i],
                                          onTap: () {
                                            // Implement transaction details navigation
                                            // controller.viewTransactionDetails(group['transactions'][i]);
                                          },
                                        ),
                                      ),
                                      const SizedBox(height: 8),
                                    ],
                                  );
                                },
                              ),
                            ),
                  },
                ),
              ],
            ),
            floatingActionButton: FloatingActionButton(
              onPressed: () {
                // Implement add new transaction navigation
                // controller.addNewTransaction();
              },
              child: const Icon(Icons.add),
            ),
          );
        },
      ),
    );
  }

  Widget _buildFilterChip({
    required String label,
    required VoidCallback onDelete,
  }) {
    return Chip(
      label: Text(label),
      deleteIcon: const Icon(Icons.close, size: 18),
      onDeleted: onDelete,
      backgroundColor: Colors.blue[50],
      labelStyle: const TextStyle(fontSize: 12, color: Colors.blue),
    );
  }

  void _showFilterSheet(
    BuildContext context,
    TransactionListController controller,
  ) {
    showModalBottomSheet(
      context: context,
      isScrollControlled: true,
      backgroundColor: Colors.transparent,
      builder: (context) => TransactionFilter(controller: controller),
    );
  }

  void _showSortSheet(
    BuildContext context,
    TransactionListController controller,
  ) {
    showModalBottomSheet(
      context: context,
      backgroundColor: Colors.transparent,
      builder: (context) => TransactionSort(controller: controller),
    );
  }
}
