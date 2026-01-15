import 'package:equatable/equatable.dart';

enum AnalyticsPeriod {
  daily('Daily'),
  weekly('Weekly'),
  monthly('Monthly'),
  quarterly('Quarterly'),
  yearly('Yearly'),
  custom('Custom');

  final String displayName;
  const AnalyticsPeriod(this.displayName);

  DateTime getStartDate(DateTime referenceDate) {
    final now = DateTime.now();
    switch (this) {
      case AnalyticsPeriod.daily:
        return DateTime(
          referenceDate.year,
          referenceDate.month,
          referenceDate.day,
        );
      case AnalyticsPeriod.weekly:
        return referenceDate.subtract(
          Duration(days: referenceDate.weekday - 1),
        );
      case AnalyticsPeriod.monthly:
        return DateTime(referenceDate.year, referenceDate.month, 1);
      case AnalyticsPeriod.quarterly:
        final quarter = ((referenceDate.month - 1) / 3).floor();
        return DateTime(referenceDate.year, quarter * 3 + 1, 1);
      case AnalyticsPeriod.yearly:
        return DateTime(referenceDate.year, 1, 1);
      case AnalyticsPeriod.custom:
        return referenceDate;
    }
  }

  DateTime getEndDate(DateTime referenceDate) {
    final start = getStartDate(referenceDate);
    switch (this) {
      case AnalyticsPeriod.daily:
        return DateTime(start.year, start.month, start.day, 23, 59, 59);
      case AnalyticsPeriod.weekly:
        return start
            .add(const Duration(days: 6, hours: 23, minutes: 59, seconds: 59));
      case AnalyticsPeriod.monthly:
        final nextMonth = DateTime(start.year, start.month + 1, 1);
        return nextMonth.subtract(const Duration(seconds: 1));
      case AnalyticsPeriod.quarterly:
        final quarter = ((start.month - 1) / 3).floor();
        final nextQuarter = DateTime(start.year, quarter * 3 + 4, 1);
        return nextQuarter.subtract(const Duration(seconds: 1));
      case AnalyticsPeriod.yearly:
        return DateTime(start.year + 1, 1, 1)
            .subtract(const Duration(seconds: 1));
      case AnalyticsPeriod.custom:
        return referenceDate;
    }
  }

  String formatDate(DateTime date) {
    switch (this) {
      case AnalyticsPeriod.daily:
        return '${date.day}/${date.month}/${date.year}';
      case AnalyticsPeriod.weekly:
        final endDate = date.add(const Duration(days: 6));
        return '${date.day}/${date.month} - ${endDate.day}/${endDate.month}';
      case AnalyticsPeriod.monthly:
        return '${_getMonthName(date.month)} ${date.year}';
      case AnalyticsPeriod.quarterly:
        final quarter = ((date.month - 1) / 3).floor() + 1;
        return 'Q$quarter ${date.year}';
      case AnalyticsPeriod.yearly:
        return date.year.toString();
      case AnalyticsPeriod.custom:
        return '${date.day}/${date.month}/${date.year}';
    }
  }

  String _getMonthName(int month) {
    const months = [
      'January',
      'February',
      'March',
      'April',
      'May',
      'June',
      'July',
      'August',
      'September',
      'October',
      'November',
      'December'
    ];
    return months[month - 1];
  }

  static AnalyticsPeriod fromString(String value) {
    return AnalyticsPeriod.values.firstWhere(
      (e) => e.name == value.toLowerCase(),
      orElse: () => AnalyticsPeriod.monthly,
    );
  }
}

class DateRange extends Equatable {

  const DateRange({
    required this.startDate,
    required this.endDate,
    required this.period,
  });

  factory DateRange.last30Days() {
    final now = DateTime.now();
    final thirtyDaysAgo = now.subtract(const Duration(days: 30));
    return DateRange(
      startDate: thirtyDaysAgo,
      endDate: now,
      period: AnalyticsPeriod.custom,
    );
  }

  factory DateRange.thisMonth() {
    final now = DateTime.now();
    return DateRange(
      startDate: DateTime(now.year, now.month, 1),
      endDate: now,
      period: AnalyticsPeriod.monthly,
    );
  }

  factory DateRange.thisYear() {
    final now = DateTime.now();
    return DateRange(
      startDate: DateTime(now.year, 1, 1),
      endDate: now,
      period: AnalyticsPeriod.yearly,
    );
  }

  factory DateRange.fromPeriod(AnalyticsPeriod period) {
    final now = DateTime.now();
    return DateRange(
      startDate: period.getStartDate(now),
      endDate: period.getEndDate(now),
      period: period,
    );
  }
  final DateTime startDate;
  final DateTime endDate;
  final AnalyticsPeriod period;

  int get daysBetween => endDate.difference(startDate).inDays;

  bool contains(DateTime date) {
    return date.isAfter(startDate) && date.isBefore(endDate);
  }

  @override
  List<Object?> get props => [startDate, endDate, period];
}
