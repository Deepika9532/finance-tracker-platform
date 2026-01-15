enum RecurrencePattern { daily, weekly, biWeekly, monthly, quarterly, yearly }

extension RecurrencePatternExtension on RecurrencePattern {
  String get name {
    switch (this) {
      case RecurrencePattern.daily:
        return 'DAILY';
      case RecurrencePattern.weekly:
        return 'WEEKLY';
      case RecurrencePattern.biWeekly:
        return 'BI_WEEKLY';
      case RecurrencePattern.monthly:
        return 'MONTHLY';
      case RecurrencePattern.quarterly:
        return 'QUARTERLY';
      case RecurrencePattern.yearly:
        return 'YEARLY';
    }
  }

  Map<String, dynamic> toJson() {
    return {'pattern': name};
  }

  static RecurrencePattern fromString(String pattern) {
    switch (pattern.toUpperCase()) {
      case 'DAILY':
        return RecurrencePattern.daily;
      case 'WEEKLY':
        return RecurrencePattern.weekly;
      case 'BI_WEEKLY':
        return RecurrencePattern.biWeekly;
      case 'MONTHLY':
        return RecurrencePattern.monthly;
      case 'QUARTERLY':
        return RecurrencePattern.quarterly;
      case 'YEARLY':
        return RecurrencePattern.yearly;
      default:
        throw ArgumentError('Invalid recurrence pattern: $pattern');
    }
  }
}
