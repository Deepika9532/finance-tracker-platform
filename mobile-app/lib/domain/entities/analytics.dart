import 'package:equatable/equatable.dart';
import 'package:finance_tracker_mobile/domain/entities/analytics_period.dart';

class SpendingByCategory extends Equatable {

  const SpendingByCategory({
    required this.period,
    required this.categories,
    required this.totalSpending,
    required this.startDate,
    required this.endDate,
  });

  factory SpendingByCategory.fromJson(Map<String, dynamic> json) {
    return SpendingByCategory(
      period: AnalyticsPeriod.values.firstWhere(
        (e) => e.name == json['period'],
        orElse: () => AnalyticsPeriod.monthly,
      ),
      categories: (json['categories'] as List)
          .map((e) => CategorySpending.fromJson(e as Map<String, dynamic>))
          .toList(),
      totalSpending: (json['total_spending'] as num).toDouble(),
      startDate: DateTime.parse(json['start_date'] as String),
      endDate: DateTime.parse(json['end_date'] as String),
    );
  }
  final AnalyticsPeriod period;
  final List<CategorySpending> categories;
  final double totalSpending;
  final DateTime startDate;
  final DateTime endDate;

  List<CategorySpending> get topCategories {
    return categories.toList()..sort((a, b) => b.amount.compareTo(a.amount));
  }

  @override
  List<Object?> get props => [
    period,
    categories,
    totalSpending,
    startDate,
    endDate,
  ];
}

class CategorySpending extends Equatable {

  const CategorySpending({
    required this.categoryId,
    required this.categoryName,
    required this.amount,
    required this.percentage,
    required this.transactionCount,
    required this.color,
  });

  factory CategorySpending.fromJson(Map<String, dynamic> json) {
    return CategorySpending(
      categoryId: json['category_id'] as String,
      categoryName: json['category_name'] as String,
      amount: (json['amount'] as num).toDouble(),
      percentage: (json['percentage'] as num).toDouble(),
      transactionCount: json['transaction_count'] as int,
      color: json['color'] as String,
    );
  }
  final String categoryId;
  final String categoryName;
  final double amount;
  final double percentage;
  final int transactionCount;
  final String color;

  @override
  List<Object?> get props => [
    categoryId,
    categoryName,
    amount,
    percentage,
    transactionCount,
    color,
  ];
}

class MonthlySummary extends Equatable {

  const MonthlySummary({
    required this.year,
    required this.month,
    required this.totalIncome,
    required this.totalExpenses,
    required this.netSavings,
    required this.savingsRate,
    required this.categorySummaries,
    required this.largestTransactions,
  });

  factory MonthlySummary.fromJson(Map<String, dynamic> json) {
    return MonthlySummary(
      year: json['year'] as int,
      month: json['month'] as int,
      totalIncome: (json['total_income'] as num).toDouble(),
      totalExpenses: (json['total_expenses'] as num).toDouble(),
      netSavings: (json['net_savings'] as num).toDouble(),
      savingsRate: (json['savings_rate'] as num).toDouble(),
      categorySummaries: (json['category_summaries'] as List)
          .map(
            (e) => MonthlyCategorySummary.fromJson(e as Map<String, dynamic>),
          )
          .toList(),
      largestTransactions: (json['largest_transactions'] as List)
          .map((e) => MonthlyTransaction.fromJson(e as Map<String, dynamic>))
          .toList(),
    );
  }
  final int year;
  final int month;
  final double totalIncome;
  final double totalExpenses;
  final double netSavings;
  final double savingsRate;
  final List<MonthlyCategorySummary> categorySummaries;
  final List<MonthlyTransaction> largestTransactions;

  DateTime get date => DateTime(year, month);

  @override
  List<Object?> get props => [
    year,
    month,
    totalIncome,
    totalExpenses,
    netSavings,
    savingsRate,
    categorySummaries,
    largestTransactions,
  ];
}

class MonthlyCategorySummary extends Equatable {

  const MonthlyCategorySummary({
    required this.categoryId,
    required this.categoryName,
    required this.amount,
    required this.percentage,
    required this.budgetAmount,
    required this.budgetUtilization,
  });

  factory MonthlyCategorySummary.fromJson(Map<String, dynamic> json) {
    return MonthlyCategorySummary(
      categoryId: json['category_id'] as String,
      categoryName: json['category_name'] as String,
      amount: (json['amount'] as num).toDouble(),
      percentage: (json['percentage'] as num).toDouble(),
      budgetAmount: (json['budget_amount'] as num).toDouble(),
      budgetUtilization: (json['budget_utilization'] as num).toDouble(),
    );
  }
  final String categoryId;
  final String categoryName;
  final double amount;
  final double percentage;
  final double budgetAmount;
  final double budgetUtilization;

  bool get isOverBudget => budgetUtilization > 100;

  @override
  List<Object?> get props => [
    categoryId,
    categoryName,
    amount,
    percentage,
    budgetAmount,
    budgetUtilization,
  ];
}

class MonthlyTransaction extends Equatable {

  const MonthlyTransaction({
    required this.id,
    required this.title,
    required this.amount,
    required this.categoryName,
    required this.date,
  });

  factory MonthlyTransaction.fromJson(Map<String, dynamic> json) {
    return MonthlyTransaction(
      id: json['id'] as String,
      title: json['title'] as String,
      amount: (json['amount'] as num).toDouble(),
      categoryName: json['category_name'] as String,
      date: DateTime.parse(json['date'] as String),
    );
  }
  final String id;
  final String title;
  final double amount;
  final String categoryName;
  final DateTime date;

  @override
  List<Object?> get props => [id, title, amount, categoryName, date];
}

class YearlySummary extends Equatable {

  const YearlySummary({
    required this.year,
    required this.totalIncome,
    required this.totalExpenses,
    required this.netSavings,
    required this.averageMonthlySavings,
    required this.monthlyBreakdown,
    required this.comparison,
  });

  factory YearlySummary.fromJson(Map<String, dynamic> json) {
    return YearlySummary(
      year: json['year'] as int,
      totalIncome: (json['total_income'] as num).toDouble(),
      totalExpenses: (json['total_expenses'] as num).toDouble(),
      netSavings: (json['net_savings'] as num).toDouble(),
      averageMonthlySavings: (json['average_monthly_savings'] as num)
          .toDouble(),
      monthlyBreakdown: (json['monthly_breakdown'] as List)
          .map((e) => MonthlyBreakdown.fromJson(e as Map<String, dynamic>))
          .toList(),
      comparison: YearlyComparison.fromJson(
        json['comparison'] as Map<String, dynamic>,
      ),
    );
  }
  final int year;
  final double totalIncome;
  final double totalExpenses;
  final double netSavings;
  final double averageMonthlySavings;
  final List<MonthlyBreakdown> monthlyBreakdown;
  final YearlyComparison comparison;

  double get savingsRate {
    return totalIncome > 0 ? (netSavings / totalIncome) * 100 : 0;
  }

  @override
  List<Object?> get props => [
    year,
    totalIncome,
    totalExpenses,
    netSavings,
    averageMonthlySavings,
    monthlyBreakdown,
    comparison,
  ];
}

class MonthlyBreakdown extends Equatable {

  const MonthlyBreakdown({
    required this.month,
    required this.income,
    required this.expenses,
    required this.savings,
  });

  factory MonthlyBreakdown.fromJson(Map<String, dynamic> json) {
    return MonthlyBreakdown(
      month: json['month'] as int,
      income: (json['income'] as num).toDouble(),
      expenses: (json['expenses'] as num).toDouble(),
      savings: (json['savings'] as num).toDouble(),
    );
  }
  final int month;
  final double income;
  final double expenses;
  final double savings;

  @override
  List<Object?> get props => [month, income, expenses, savings];
}

class YearlyComparison extends Equatable {

  const YearlyComparison({
    required this.incomeChange,
    required this.expensesChange,
    required this.savingsChange,
    required this.isPositive,
  });

  factory YearlyComparison.fromJson(Map<String, dynamic> json) {
    return YearlyComparison(
      incomeChange: (json['income_change'] as num).toDouble(),
      expensesChange: (json['expenses_change'] as num).toDouble(),
      savingsChange: (json['savings_change'] as num).toDouble(),
      isPositive: json['is_positive'] as bool,
    );
  }
  final double incomeChange;
  final double expensesChange;
  final double savingsChange;
  final bool isPositive;

  @override
  List<Object?> get props => [
    incomeChange,
    expensesChange,
    savingsChange,
    isPositive,
  ];
}

class SpendingTrend extends Equatable {

  const SpendingTrend({
    required this.period,
    required this.dailySpending,
    required this.averageDailySpending,
    required this.trendPercentage,
    required this.direction,
    required this.startDate,
    required this.endDate,
  });

  factory SpendingTrend.fromJson(Map<String, dynamic> json) {
    return SpendingTrend(
      period: AnalyticsPeriod.values.firstWhere(
        (e) => e.name == json['period'],
        orElse: () => AnalyticsPeriod.daily,
      ),
      dailySpending: (json['daily_spending'] as List)
          .map((e) => DailySpending.fromJson(e as Map<String, dynamic>))
          .toList(),
      averageDailySpending: (json['average_daily_spending'] as num).toDouble(),
      trendPercentage: (json['trend_percentage'] as num).toDouble(),
      direction: TrendDirection.values.firstWhere(
        (e) => e.name == json['direction'],
        orElse: () => TrendDirection.stable,
      ),
      startDate: DateTime.parse(json['start_date'] as String),
      endDate: DateTime.parse(json['end_date'] as String),
    );
  }
  final AnalyticsPeriod period;
  final List<DailySpending> dailySpending;
  final double averageDailySpending;
  final double trendPercentage;
  final TrendDirection direction;
  final DateTime startDate;
  final DateTime endDate;

  @override
  List<Object?> get props => [
    period,
    dailySpending,
    averageDailySpending,
    trendPercentage,
    direction,
    startDate,
    endDate,
  ];
}

class DailySpending extends Equatable {

  const DailySpending({
    required this.date,
    required this.amount,
    required this.transactionCount,
  });

  factory DailySpending.fromJson(Map<String, dynamic> json) {
    return DailySpending(
      date: DateTime.parse(json['date'] as String),
      amount: (json['amount'] as num).toDouble(),
      transactionCount: json['transaction_count'] as int,
    );
  }
  final DateTime date;
  final double amount;
  final int transactionCount;

  @override
  List<Object?> get props => [date, amount, transactionCount];
}

class BudgetVsActual extends Equatable {

  const BudgetVsActual({
    required this.budgetId,
    required this.budgetName,
    required this.budgetAmount,
    required this.actualSpending,
    required this.variance,
    required this.variancePercentage,
    required this.categoryComparisons,
    required this.periodStart,
    required this.periodEnd,
  });

  factory BudgetVsActual.fromJson(Map<String, dynamic> json) {
    return BudgetVsActual(
      budgetId: json['budget_id'] as String,
      budgetName: json['budget_name'] as String,
      budgetAmount: (json['budget_amount'] as num).toDouble(),
      actualSpending: (json['actual_spending'] as num).toDouble(),
      variance: (json['variance'] as num).toDouble(),
      variancePercentage: (json['variance_percentage'] as num).toDouble(),
      categoryComparisons: (json['category_comparisons'] as List)
          .map((e) => CategoryComparison.fromJson(e as Map<String, dynamic>))
          .toList(),
      periodStart: DateTime.parse(json['period_start'] as String),
      periodEnd: DateTime.parse(json['period_end'] as String),
    );
  }
  final String budgetId;
  final String budgetName;
  final double budgetAmount;
  final double actualSpending;
  final double variance;
  final double variancePercentage;
  final List<CategoryComparison> categoryComparisons;
  final DateTime periodStart;
  final DateTime periodEnd;

  bool get isOverBudget => actualSpending > budgetAmount;

  @override
  List<Object?> get props => [
    budgetId,
    budgetName,
    budgetAmount,
    actualSpending,
    variance,
    variancePercentage,
    categoryComparisons,
    periodStart,
    periodEnd,
  ];
}

class CategoryComparison extends Equatable {

  const CategoryComparison({
    required this.categoryId,
    required this.categoryName,
    required this.budgetAmount,
    required this.actualSpending,
    required this.variance,
    required this.variancePercentage,
  });

  factory CategoryComparison.fromJson(Map<String, dynamic> json) {
    return CategoryComparison(
      categoryId: json['category_id'] as String,
      categoryName: json['category_name'] as String,
      budgetAmount: (json['budget_amount'] as num).toDouble(),
      actualSpending: (json['actual_spending'] as num).toDouble(),
      variance: (json['variance'] as num).toDouble(),
      variancePercentage: (json['variance_percentage'] as num).toDouble(),
    );
  }
  final String categoryId;
  final String categoryName;
  final double budgetAmount;
  final double actualSpending;
  final double variance;
  final double variancePercentage;

  bool get isOverBudget => actualSpending > budgetAmount;

  @override
  List<Object?> get props => [
    categoryId,
    categoryName,
    budgetAmount,
    actualSpending,
    variance,
    variancePercentage,
  ];
}

class IncomeVsExpense extends Equatable {

  const IncomeVsExpense({
    required this.period,
    required this.totalIncome,
    required this.totalExpenses,
    required this.balance,
    required this.periodComparisons,
    required this.startDate,
    required this.endDate,
  });

  factory IncomeVsExpense.fromJson(Map<String, dynamic> json) {
    return IncomeVsExpense(
      period: AnalyticsPeriod.values.firstWhere(
        (e) => e.name == json['period'],
        orElse: () => AnalyticsPeriod.monthly,
      ),
      totalIncome: (json['total_income'] as num).toDouble(),
      totalExpenses: (json['total_expenses'] as num).toDouble(),
      balance: (json['balance'] as num).toDouble(),
      periodComparisons: (json['period_comparisons'] as List)
          .map((e) => PeriodComparison.fromJson(e as Map<String, dynamic>))
          .toList(),
      startDate: DateTime.parse(json['start_date'] as String),
      endDate: DateTime.parse(json['end_date'] as String),
    );
  }
  final AnalyticsPeriod period;
  final double totalIncome;
  final double totalExpenses;
  final double balance;
  final List<PeriodComparison> periodComparisons;
  final DateTime startDate;
  final DateTime endDate;

  double get savingsRate {
    return totalIncome > 0 ? (balance / totalIncome) * 100 : 0;
  }

  @override
  List<Object?> get props => [
    period,
    totalIncome,
    totalExpenses,
    balance,
    periodComparisons,
    startDate,
    endDate,
  ];
}

class PeriodComparison extends Equatable {

  const PeriodComparison({
    required this.period,
    required this.income,
    required this.expenses,
    required this.balance,
  });

  factory PeriodComparison.fromJson(Map<String, dynamic> json) {
    return PeriodComparison(
      period: DateTime.parse(json['period'] as String),
      income: (json['income'] as num).toDouble(),
      expenses: (json['expenses'] as num).toDouble(),
      balance: (json['balance'] as num).toDouble(),
    );
  }
  final DateTime period;
  final double income;
  final double expenses;
  final double balance;

  @override
  List<Object?> get props => [period, income, expenses, balance];
}

enum TrendDirection {
  increasing('Increasing'),
  decreasing('Decreasing'),
  stable('Stable');

  final String displayName;
  const TrendDirection(this.displayName);
}
