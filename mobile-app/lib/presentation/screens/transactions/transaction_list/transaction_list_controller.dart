import 'dart:async';
import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';
import 'package:finance_tracker_mobile/domain/entities/transaction.dart';
import 'package:finance_tracker_mobile/domain/usecases/transaction/get_transactions_usecase.dart';
import 'package:finance_tracker_mobile/domain/usecases/transaction/delete_transaction_usecase.dart';
import 'package:intl/intl.dart';
import 'package:dartz/dartz.dart';

// Rename the usecase classes to match actual names
import 'package:finance_tracker_mobile/domain/usecases/transaction/get_transactions_usecase.dart'
    as get_pkg;
import 'package:finance_tracker_mobile/domain/usecases/transaction/delete_transaction_usecase.dart'
    as delete_pkg;

enum TransactionListState { initial, loading, loaded, error }

class TransactionListController extends ChangeNotifier {
  TransactionListController({
    required this.getTransactionsUsecase,
    required this.deleteTransactionUsecase,
  });

  final get_pkg.GetTransactionsUseCase getTransactionsUsecase;
  final delete_pkg.DeleteTransactionUseCase deleteTransactionUsecase;

  TransactionListState _state = TransactionListState.initial;
  TransactionListState get state => _state;

  List<Transaction> _transactions = [];
  List<Transaction> get transactions => _transactions;

  List<Transaction> _filteredTransactions = [];
  List<Transaction> get filteredTransactions => _filteredTransactions;

  String? _error;
  String? get error => _error;

  // Filter options
  String? _selectedCategory;
  String? get selectedCategory => _selectedCategory;

  TransactionType? _selectedType;
  TransactionType? get selectedType => _selectedType;

  DateTimeRange? _dateRange;
  DateTimeRange? get dateRange => _dateRange;

  // Sort options
  String _sortBy = 'Date (Newest)';
  String get sortBy => _sortBy;

  // Search
  String _searchQuery = '';
  String get searchQuery => _searchQuery;

  @override
  void dispose() {
    _debounceTimer?.cancel();
    super.dispose();
  }

  Timer? _debounceTimer;

  Future<void> loadTransactions() async {
    _state = TransactionListState.loading;
    _error = null;
    notifyListeners();

    try {
      final result = await getTransactionsUsecase.execute(
        const get_pkg.GetTransactionsParams(),
      );
      result.fold(
        (failure) {
          _state = TransactionListState.error;
          _error = failure.toString();
          _transactions = [];
          _filteredTransactions = [];
        },
        (transactions) {
          _state = TransactionListState.loaded;
          _transactions = transactions;
          _filteredTransactions = List.from(transactions);
          applySort();
        },
      );
    } catch (e) {
      _state = TransactionListState.error;
      _error = e.toString();
      _transactions = [];
      _filteredTransactions = [];
    } finally {
      notifyListeners();
    }
  }

  Future<void> refreshTransactions() async {
    await loadTransactions();
  }

  void applyFilters() {
    var filtered = List<Transaction>.from(_transactions);

    // Category filter
    if (_selectedCategory != null && _selectedCategory!.isNotEmpty) {
      filtered = filtered
          .where(
            (t) =>
                (t.categoryId ?? '').toLowerCase() ==
                _selectedCategory!.toLowerCase(),
          )
          .toList();
    }

    // Type filter (Income/Expense)
    if (_selectedType != null) {
      if (_selectedType == TransactionType.income) {
        filtered = filtered
            .where((t) => t.type == TransactionType.income)
            .toList();
      } else if (_selectedType == TransactionType.expense) {
        filtered = filtered
            .where((t) => t.type == TransactionType.expense)
            .toList();
      }
    }

    // Date range filter
    if (_dateRange != null) {
      filtered = filtered.where((t) {
        return t.date.isAfter(
              _dateRange!.start.subtract(const Duration(days: 1)),
            ) &&
            t.date.isBefore(_dateRange!.end.add(const Duration(days: 1)));
      }).toList();
    }

    // Search filter
    if (_searchQuery.isNotEmpty) {
      filtered = filtered.where((t) {
        return (t.description ?? '').toLowerCase().contains(
              _searchQuery.toLowerCase(),
            ) ||
            (t.categoryId ?? '').toLowerCase().contains(
              _searchQuery.toLowerCase(),
            ) ||
            (t.description ?? '').toLowerCase().contains(
              _searchQuery.toLowerCase(),
            );
      }).toList();
    }

    _filteredTransactions = filtered;
    applySort();
    notifyListeners();
  }

  void applySort() {
    final sorted = List<Transaction>.from(_filteredTransactions);

    switch (_sortBy) {
      case 'Date (Newest)':
        sorted.sort((a, b) => b.date.compareTo(a.date));
        break;
      case 'Date (Oldest)':
        sorted.sort((a, b) => a.date.compareTo(b.date));
        break;
      case 'Amount (High to Low)':
        sorted.sort((a, b) => b.amount.abs().compareTo(a.amount.abs()));
        break;
      case 'Amount (Low to High)':
        sorted.sort((a, b) => a.amount.abs().compareTo(b.amount.abs()));
        break;
      case 'Category':
        sorted.sort(
          (a, b) => (a.categoryId ?? '').compareTo(b.categoryId ?? ''),
        );
        break;
    }

    _filteredTransactions = sorted;
    notifyListeners();
  }

  // Group transactions by date
  List<Map<String, dynamic>> get groupedTransactions {
    final groups = <String, List<Transaction>>{};

    for (var transaction in _filteredTransactions) {
      final dateKey = _getDateLabel(transaction.date);
      if (!groups.containsKey(dateKey)) {
        groups[dateKey] = [];
      }
      groups[dateKey]!.add(transaction);
    }

    return groups.entries.map((entry) {
      return {'date': entry.key, 'transactions': entry.value};
    }).toList();
  }

  String _getDateLabel(DateTime date) {
    final now = DateTime.now();
    final today = DateTime(now.year, now.month, now.day);
    final yesterday = today.subtract(const Duration(days: 1));
    final transactionDate = DateTime(date.year, date.month, date.day);

    if (transactionDate == today) {
      return 'Today';
    } else if (transactionDate == yesterday) {
      return 'Yesterday';
    } else if (now.difference(transactionDate).inDays < 7) {
      return DateFormat('EEEE').format(date);
    } else {
      return DateFormat('MMMM dd, yyyy').format(date);
    }
  }

  // Filter management
  bool hasActiveFilters() {
    return _selectedCategory != null ||
        _selectedType != null ||
        _dateRange != null;
  }

  void clearCategoryFilter() {
    _selectedCategory = null;
    applyFilters();
  }

  void clearTypeFilter() {
    _selectedType = null;
    applyFilters();
  }

  void clearDateFilter() {
    _dateRange = null;
    applyFilters();
  }

  void clearAllFilters() {
    _selectedCategory = null;
    _selectedType = null;
    _dateRange = null;
    _searchQuery = '';
    applyFilters();
  }

  void setSelectedCategory(String? category) {
    _selectedCategory = category;
    applyFilters();
  }

  void setSelectedType(TransactionType? type) {
    _selectedType = type;
    applyFilters();
  }

  void setDateRange(DateTimeRange? range) {
    _dateRange = range;
    applyFilters();
  }

  void setSearchQuery(String query) {
    _searchQuery = query;
    // Debounce the search
    _debounceTimer?.cancel();
    _debounceTimer = Timer(const Duration(milliseconds: 300), () {
      applyFilters();
    });
  }

  void setSortBy(String sortBy) {
    _sortBy = sortBy;
    applySort();
  }

  Future<void> deleteTransaction(String transactionId) async {
    final result = await deleteTransactionUsecase.execute(
      delete_pkg.DeleteTransactionParams(transactionId: transactionId),
    );
    result.fold(
      (failure) {
        _state = TransactionListState.error;
        _error = failure.toString();
      },
      (success) {
        // Reload transactions after successful deletion
        loadTransactions();
      },
    );
  }
}
