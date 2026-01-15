import 'package:flutter/material.dart';
import 'package:get/get.dart';

class AddTransactionController extends GetxController {
  final RxString transactionType = 'Expense'.obs;
  final RxBool isSaving = false.obs;

  // Form controllers
  final titleController = TextEditingController();
  final amountController = TextEditingController();
  final descriptionController = TextEditingController();

  // Selected values
  final Rx<DateTime> selectedDate = DateTime.now().obs;
  final RxString selectedCategory = ''.obs;
  final RxString selectedCategoryIcon = ''.obs;
  final Rx<Color> selectedCategoryColor = Colors.blue.obs;

  // Form validation
  final formKey = GlobalKey<FormState>();

  // Categories
  final List<Map<String, dynamic>> expenseCategories = [
    {'name': 'Food', 'icon': Icons.restaurant, 'color': Colors.green},
    {
      'name': 'Transportation',
      'icon': Icons.directions_car,
      'color': Colors.blue,
    },
    {'name': 'Shopping', 'icon': Icons.shopping_bag, 'color': Colors.orange},
    {'name': 'Entertainment', 'icon': Icons.movie, 'color': Colors.purple},
    {'name': 'Utilities', 'icon': Icons.lightbulb, 'color': Colors.amber},
    {'name': 'Health', 'icon': Icons.favorite, 'color': Colors.red},
    {'name': 'Education', 'icon': Icons.school, 'color': Colors.indigo},
    {'name': 'Travel', 'icon': Icons.flight, 'color': Colors.teal},
    {'name': 'Others', 'icon': Icons.more_horiz, 'color': Colors.grey},
  ];

  final List<Map<String, dynamic>> incomeCategories = [
    {
      'name': 'Salary',
      'icon': Icons.account_balance_wallet,
      'color': Colors.blue,
    },
    {'name': 'Freelance', 'icon': Icons.work, 'color': Colors.purple},
    {'name': 'Investment', 'icon': Icons.trending_up, 'color': Colors.green},
    {'name': 'Gift', 'icon': Icons.card_giftcard, 'color': Colors.pink},
    {'name': 'Bonus', 'icon': Icons.monetization_on, 'color': Colors.amber},
    {'name': 'Others', 'icon': Icons.more_horiz, 'color': Colors.grey},
  ];

  List<Map<String, dynamic>> get currentCategories {
    return transactionType.value == 'Expense'
        ? expenseCategories
        : incomeCategories;
  }

  @override
  void onInit() {
    super.onInit();
    // Reset category when type changes
    ever(transactionType, (_) {
      selectedCategory.value = '';
    });
  }

  // Select date
  Future<void> selectDate(BuildContext context) async {
    final DateTime? picked = await showDatePicker(
      context: context,
      initialDate: selectedDate.value,
      firstDate: DateTime(2020),
      lastDate: DateTime.now(),
    );

    if (picked != null) {
      selectedDate.value = picked;
    }
  }

  // Select category
  void selectCategory(Map<String, dynamic> category) {
    selectedCategory.value = category['name'];
    selectedCategoryIcon.value = category['icon'].toString();
    selectedCategoryColor.value = category['color'];
  }

  // Validate and save transaction
  Future<void> saveTransaction() async {
    if (!formKey.currentState!.validate()) {
      return;
    }

    if (selectedCategory.value.isEmpty) {
      Get.snackbar(
        'Error',
        'Please select a category',
        snackPosition: SnackPosition.BOTTOM,
        backgroundColor: Colors.red[100],
      );
      return;
    }

    if (amountController.text.isEmpty) {
      Get.snackbar(
        'Error',
        'Please enter an amount',
        snackPosition: SnackPosition.BOTTOM,
        backgroundColor: Colors.red[100],
      );
      return;
    }

    isSaving.value = true;

    try {
      // Simulate API call
      await Future.delayed(const Duration(seconds: 1));

      final amount = double.parse(amountController.text);
      final finalAmount = transactionType.value == 'Expense' ? -amount : amount;

      // Here you would typically save to database/API
      print('Saving transaction:');
      print('Title: ${titleController.text}');
      print('Amount: $finalAmount');
      print('Category: ${selectedCategory.value}');
      print('Date: ${selectedDate.value}');
      print('Description: ${descriptionController.text}');

      Get.back(result: true);

      Get.snackbar(
        'Success',
        'Transaction added successfully',
        snackPosition: SnackPosition.BOTTOM,
        backgroundColor: Colors.green[100],
        duration: const Duration(seconds: 2),
      );
    } catch (e) {
      Get.snackbar(
        'Error',
        'Failed to save transaction: $e',
        snackPosition: SnackPosition.BOTTOM,
        backgroundColor: Colors.red[100],
      );
    } finally {
      isSaving.value = false;
    }
  }

  @override
  void onClose() {
    titleController.dispose();
    amountController.dispose();
    descriptionController.dispose();
    super.onClose();
  }
}
