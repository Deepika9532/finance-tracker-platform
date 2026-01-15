import 'package:flutter/material.dart';
import 'package:get/get.dart';

class CreateBudgetController extends GetxController {
  final formKey = GlobalKey<FormState>();
  final amountController = TextEditingController();
  final descriptionController = TextEditingController();

  final RxString selectedCategory = ''.obs;
  final RxString selectedPeriod = 'Monthly'.obs;
  final Rx<DateTime> startDate = DateTime.now().obs;
  final Rx<DateTime> endDate = DateTime.now().add(const Duration(days: 30)).obs;
  final RxBool enableAlerts = true.obs;
  final RxDouble alertThreshold = 80.0.obs;
  final RxBool isSaving = false.obs;

  final List<Map<String, dynamic>> categories = [
    {'name': 'Food', 'icon': Icons.restaurant, 'color': Colors.green},
    {'name': 'Transportation', 'icon': Icons.directions_car, 'color': Colors.blue},
    {'name': 'Entertainment', 'icon': Icons.movie, 'color': Colors.purple},
    {'name': 'Shopping', 'icon': Icons.shopping_bag, 'color': Colors.orange},
    {'name': 'Health', 'icon': Icons.fitness_center, 'color': Colors.teal},
    {'name': 'Utilities', 'icon': Icons.lightbulb, 'color': Colors.amber},
  ];

  final List<String> periods = ['Weekly', 'Monthly', 'Quarterly', 'Yearly'];

  @override
  void onClose() {
    amountController.dispose();
    descriptionController.dispose();
    super.onClose();
  }

  void selectCategory(Map<String, dynamic> category) {
    selectedCategory.value = category['name'];
  }

  Future<void> selectStartDate(BuildContext context) async {
    final picked = await showDatePicker(
      context: context,
      initialDate: startDate.value,
      firstDate: DateTime.now().subtract(const Duration(days: 365)),
      lastDate: DateTime.now().add(const Duration(days: 365)),
    );
    if (picked != null) {
      startDate.value = picked;
      // Auto-adjust end date based on period
      if (selectedPeriod.value == 'Monthly') {
        endDate.value = picked.add(const Duration(days: 30));
      }
    }
  }

  void applyTemplate(String category, double amount) {
    selectedCategory.value = category;
    amountController.text = amount.toString();
  }

  Future<void> saveBudget() async {
    if (amountController.text.isEmpty) {
      Get.snackbar('Error', 'Please enter a budget amount');
      return;
    }
    if (selectedCategory.value.isEmpty) {
      Get.snackbar('Error', 'Please select a category');
      return;
    }

    isSaving.value = true;
    try {
      // Simulate API call
      await Future.delayed(const Duration(milliseconds: 1000));

      Get.back(result: true);
      Get.snackbar(
        'Success',
        'Budget created successfully',
        snackPosition: SnackPosition.BOTTOM,
        backgroundColor: Colors.green[100],
      );
    } catch (e) {
      Get.snackbar(
        'Error',
        'Failed to create budget: $e',
        snackPosition: SnackPosition.BOTTOM,
        backgroundColor: Colors.red[100],
      );
    } finally {
      isSaving.value = false;
    }
  }
}