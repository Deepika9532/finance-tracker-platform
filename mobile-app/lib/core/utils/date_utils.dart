import 'package:intl/intl.dart';

/// Date utilities for date manipulation and formatting
class DateUtils {
  // ============================================================================
  // DATE FORMATTING
  // ============================================================================

  /// Format date with custom pattern
  static String format(DateTime date, String pattern) {
    final formatter = DateFormat(pattern);
    return formatter.format(date);
  }

  /// Format date as "MMM dd, yyyy" (e.g., "Jan 15, 2024")
  static String formatMedium(DateTime date) {
    return DateFormat('MMM dd, yyyy').format(date);
  }

  /// Format date as "MMMM dd, yyyy" (e.g., "January 15, 2024")
  static String formatLong(DateTime date) {
    return DateFormat('MMMM dd, yyyy').format(date);
  }

  /// Format date as "MM/dd/yyyy"
  static String formatShort(DateTime date) {
    return DateFormat('MM/dd/yyyy').format(date);
  }

  /// Format date as ISO 8601 string
  static String formatIso8601(DateTime date) {
    return date.toIso8601String();
  }

  /// Format time as "hh:mm a" (e.g., "02:30 PM")
  static String formatTime12Hour(DateTime time) {
    return DateFormat('hh:mm a').format(time);
  }

  /// Format time as "HH:mm" (e.g., "14:30")
  static String formatTime24Hour(DateTime time) {
    return DateFormat('HH:mm').format(time);
  }

  /// Format date and time
  static String formatDateTime(DateTime dateTime) {
    return DateFormat('MMM dd, yyyy hh:mm a').format(dateTime);
  }

  // ============================================================================
  // RELATIVE TIME FORMATTING
  // ============================================================================

  /// Get relative time string (e.g., "2 hours ago", "in 3 days")
  static String getRelativeTime(DateTime dateTime) {
    final now = DateTime.now();
    final difference = now.difference(dateTime);

    if (difference.isNegative) {
      // Future dates
      final futureDiff = dateTime.difference(now);

      if (futureDiff.inSeconds < 60) {
        return 'in ${futureDiff.inSeconds} seconds';
      } else if (futureDiff.inMinutes < 60) {
        return 'in ${futureDiff.inMinutes} minutes';
      } else if (futureDiff.inHours < 24) {
        return 'in ${futureDiff.inHours} hours';
      } else if (futureDiff.inDays < 7) {
        return 'in ${futureDiff.inDays} days';
      } else if (futureDiff.inDays < 30) {
        return 'in ${(futureDiff.inDays / 7).floor()} weeks';
      } else if (futureDiff.inDays < 365) {
        return 'in ${(futureDiff.inDays / 30).floor()} months';
      } else {
        return 'in ${(futureDiff.inDays / 365).floor()} years';
      }
    }

    // Past dates
    if (difference.inSeconds < 60) {
      return 'just now';
    } else if (difference.inMinutes < 60) {
      return '${difference.inMinutes} minutes ago';
    } else if (difference.inHours < 24) {
      return '${difference.inHours} hours ago';
    } else if (difference.inDays < 7) {
      return '${difference.inDays} days ago';
    } else if (difference.inDays < 30) {
      return '${(difference.inDays / 7).floor()} weeks ago';
    } else if (difference.inDays < 365) {
      return '${(difference.inDays / 30).floor()} months ago';
    } else {
      return '${(difference.inDays / 365).floor()} years ago';
    }
  }

  /// Get time ago (short version)
  static String getTimeAgo(DateTime dateTime) {
    final now = DateTime.now();
    final difference = now.difference(dateTime);

    if (difference.inSeconds < 60) {
      return 'now';
    } else if (difference.inMinutes < 60) {
      return '${difference.inMinutes}m';
    } else if (difference.inHours < 24) {
      return '${difference.inHours}h';
    } else if (difference.inDays < 7) {
      return '${difference.inDays}d';
    } else if (difference.inDays < 365) {
      return '${(difference.inDays / 7).floor()}w';
    } else {
      return '${(difference.inDays / 365).floor()}y';
    }
  }

  // ============================================================================
  // DATE MANIPULATION
  // ============================================================================

  /// Add days to date
  static DateTime addDays(DateTime date, int days) {
    return date.add(Duration(days: days));
  }

  /// Subtract days from date
  static DateTime subtractDays(DateTime date, int days) {
    return date.subtract(Duration(days: days));
  }

  /// Add months to date
  static DateTime addMonths(DateTime date, int months) {
    return DateTime(date.year, date.month + months, date.day);
  }

  /// Subtract months from date
  static DateTime subtractMonths(DateTime date, int months) {
    return DateTime(date.year, date.month - months, date.day);
  }

  /// Add years to date
  static DateTime addYears(DateTime date, int years) {
    return DateTime(date.year + years, date.month, date.day);
  }

  /// Subtract years from date
  static DateTime subtractYears(DateTime date, int years) {
    return DateTime(date.year - years, date.month, date.day);
  }

  /// Get start of day (00:00:00)
  static DateTime startOfDay(DateTime date) {
    return DateTime(date.year, date.month, date.day);
  }

  /// Get end of day (23:59:59)
  static DateTime endOfDay(DateTime date) {
    return DateTime(date.year, date.month, date.day, 23, 59, 59, 999);
  }

  /// Get start of week (Monday)
  static DateTime startOfWeek(DateTime date) {
    final monday = date.subtract(Duration(days: date.weekday - 1));
    return startOfDay(monday);
  }

  /// Get end of week (Sunday)
  static DateTime endOfWeek(DateTime date) {
    final sunday = date.add(Duration(days: 7 - date.weekday));
    return endOfDay(sunday);
  }

  /// Get start of month
  static DateTime startOfMonth(DateTime date) {
    return DateTime(date.year, date.month, 1);
  }

  /// Get end of month
  static DateTime endOfMonth(DateTime date) {
    final nextMonth = DateTime(date.year, date.month + 1, 1);
    final lastDay = nextMonth.subtract(const Duration(days: 1));
    return endOfDay(lastDay);
  }

  /// Get start of year
  static DateTime startOfYear(DateTime date) {
    return DateTime(date.year, 1, 1);
  }

  /// Get end of year
  static DateTime endOfYear(DateTime date) {
    return DateTime(date.year, 12, 31, 23, 59, 59, 999);
  }

  // ============================================================================
  // DATE COMPARISON
  // ============================================================================

  /// Check if date is today
  static bool isToday(DateTime date) {
    final now = DateTime.now();
    return date.year == now.year &&
        date.month == now.month &&
        date.day == now.day;
  }

  /// Check if date is yesterday
  static bool isYesterday(DateTime date) {
    final yesterday = DateTime.now().subtract(const Duration(days: 1));
    return date.year == yesterday.year &&
        date.month == yesterday.month &&
        date.day == yesterday.day;
  }

  /// Check if date is tomorrow
  static bool isTomorrow(DateTime date) {
    final tomorrow = DateTime.now().add(const Duration(days: 1));
    return date.year == tomorrow.year &&
        date.month == tomorrow.month &&
        date.day == tomorrow.day;
  }

  /// Check if date is in the past
  static bool isPast(DateTime date) {
    return date.isBefore(DateTime.now());
  }

  /// Check if date is in the future
  static bool isFuture(DateTime date) {
    return date.isAfter(DateTime.now());
  }

  /// Check if date is in current week
  static bool isThisWeek(DateTime date) {
    final now = DateTime.now();
    final weekStart = startOfWeek(now);
    final weekEnd = endOfWeek(now);
    return date.isAfter(weekStart) && date.isBefore(weekEnd);
  }

  /// Check if date is in current month
  static bool isThisMonth(DateTime date) {
    final now = DateTime.now();
    return date.year == now.year && date.month == now.month;
  }

  /// Check if date is in current year
  static bool isThisYear(DateTime date) {
    final now = DateTime.now();
    return date.year == now.year;
  }

  /// Check if two dates are on the same day
  static bool isSameDay(DateTime date1, DateTime date2) {
    return date1.year == date2.year &&
        date1.month == date2.month &&
        date1.day == date2.day;
  }

  /// Check if date is a weekend
  static bool isWeekend(DateTime date) {
    return date.weekday == DateTime.saturday || date.weekday == DateTime.sunday;
  }

  /// Check if date is a weekday
  static bool isWeekday(DateTime date) {
    return !isWeekend(date);
  }

  // ============================================================================
  // DATE RANGE
  // ============================================================================

  /// Get days between two dates
  static int daysBetween(DateTime start, DateTime end) {
    final startDate = startOfDay(start);
    final endDate = startOfDay(end);
    return endDate.difference(startDate).inDays;
  }

  /// Get list of dates between start and end
  static List<DateTime> getDateRange(DateTime start, DateTime end) {
    final dates = <DateTime>[];
    var current = start;

    while (current.isBefore(end) || isSameDay(current, end)) {
      dates.add(current);
      current = current.add(const Duration(days: 1));
    }

    return dates;
  }

  /// Get months between two dates
  static int monthsBetween(DateTime start, DateTime end) {
    return (end.year - start.year) * 12 + end.month - start.month;
  }

  /// Get years between two dates
  static int yearsBetween(DateTime start, DateTime end) {
    return end.year - start.year;
  }

  // ============================================================================
  // PARSING
  // ============================================================================

  /// Parse date string with format
  static DateTime? parse(String dateString, String format) {
    try {
      final formatter = DateFormat(format);
      return formatter.parse(dateString);
    } catch (e) {
      return null;
    }
  }

  /// Parse ISO 8601 string
  static DateTime? parseIso8601(String dateString) {
    try {
      return DateTime.parse(dateString);
    } catch (e) {
      return null;
    }
  }

  // ============================================================================
  // AGE CALCULATION
  // ============================================================================

  /// Calculate age from birth date
  static int calculateAge(DateTime birthDate) {
    final now = DateTime.now();
    int age = now.year - birthDate.year;

    if (now.month < birthDate.month ||
        (now.month == birthDate.month && now.day < birthDate.day)) {
      age--;
    }

    return age;
  }

  /// Get next birthday
  static DateTime getNextBirthday(DateTime birthDate) {
    final now = DateTime.now();
    var nextBirthday = DateTime(now.year, birthDate.month, birthDate.day);

    if (nextBirthday.isBefore(now)) {
      nextBirthday = DateTime(now.year + 1, birthDate.month, birthDate.day);
    }

    return nextBirthday;
  }

  // ============================================================================
  // UTILITY
  // ============================================================================

  /// Get day name (Monday, Tuesday, etc.)
  static String getDayName(DateTime date) {
    return DateFormat('EEEE').format(date);
  }

  /// Get short day name (Mon, Tue, etc.)
  static String getShortDayName(DateTime date) {
    return DateFormat('EEE').format(date);
  }

  /// Get month name (January, February, etc.)
  static String getMonthName(DateTime date) {
    return DateFormat('MMMM').format(date);
  }

  /// Get short month name (Jan, Feb, etc.)
  static String getShortMonthName(DateTime date) {
    return DateFormat('MMM').format(date);
  }

  /// Get number of days in month
  static int getDaysInMonth(int year, int month) {
    return DateTime(year, month + 1, 0).day;
  }

  /// Check if year is leap year
  static bool isLeapYear(int year) {
    return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
  }

  /// Get quarter of year (1-4)
  static int getQuarter(DateTime date) {
    return ((date.month - 1) / 3).floor() + 1;
  }

  /// Get week of year
  static int getWeekOfYear(DateTime date) {
    final firstDayOfYear = DateTime(date.year, 1, 1);
    final daysSinceFirstDay = date.difference(firstDayOfYear).inDays;
    return ((daysSinceFirstDay + firstDayOfYear.weekday) / 7).ceil();
  }
}

/// Extension on DateTime for convenience methods
extension DateTimeExtensions on DateTime {
  /// Format with pattern
  String format(String pattern) => DateUtils.format(this, pattern);

  /// Format as medium date
  String formatMedium() => DateUtils.formatMedium(this);

  /// Format as long date
  String formatLong() => DateUtils.formatLong(this);

  /// Format as short date
  String formatShort() => DateUtils.formatShort(this);

  /// Get relative time
  String getRelativeTime() => DateUtils.getRelativeTime(this);

  /// Get time ago
  String getTimeAgo() => DateUtils.getTimeAgo(this);

  /// Check if today
  bool get isToday => DateUtils.isToday(this);

  /// Check if yesterday
  bool get isYesterday => DateUtils.isYesterday(this);

  /// Check if tomorrow
  bool get isTomorrow => DateUtils.isTomorrow(this);

  /// Check if in the past
  bool get isPast => DateUtils.isPast(this);

  /// Check if in the future
  bool get isFuture => DateUtils.isFuture(this);

  /// Check if weekend
  bool get isWeekend => DateUtils.isWeekend(this);

  /// Check if weekday
  bool get isWeekday => DateUtils.isWeekday(this);

  /// Get start of day
  DateTime get startOfDay => DateUtils.startOfDay(this);

  /// Get end of day
  DateTime get endOfDay => DateUtils.endOfDay(this);

  /// Get start of week
  DateTime get startOfWeek => DateUtils.startOfWeek(this);

  /// Get end of week
  DateTime get endOfWeek => DateUtils.endOfWeek(this);

  /// Get start of month
  DateTime get startOfMonth => DateUtils.startOfMonth(this);

  /// Get end of month
  DateTime get endOfMonth => DateUtils.endOfMonth(this);

  /// Get start of year
  DateTime get startOfYear => DateUtils.startOfYear(this);

  /// Get end of year
  DateTime get endOfYear => DateUtils.endOfYear(this);

  /// Get day name
  String get dayName => DateUtils.getDayName(this);

  /// Get short day name
  String get shortDayName => DateUtils.getShortDayName(this);

  /// Get month name
  String get monthName => DateUtils.getMonthName(this);

  /// Get short month name
  String get shortMonthName => DateUtils.getShortMonthName(this);
}
