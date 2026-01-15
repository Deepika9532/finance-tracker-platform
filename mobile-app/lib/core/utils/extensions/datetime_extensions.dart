/// Extensions for DateTime class
extension DateTimeExtensions on DateTime {
  // ============================================================================
  // COMPARISON
  // ============================================================================

  /// Check if date is today
  bool get isToday {
    final now = DateTime.now();
    return year == now.year && month == now.month && day == now.day;
  }

  /// Check if date is yesterday
  bool get isYesterday {
    final yesterday = DateTime.now().subtract(const Duration(days: 1));
    return year == yesterday.year &&
        month == yesterday.month &&
        day == yesterday.day;
  }

  /// Check if date is tomorrow
  bool get isTomorrow {
    final tomorrow = DateTime.now().add(const Duration(days: 1));
    return year == tomorrow.year &&
        month == tomorrow.month &&
        day == tomorrow.day;
  }

  /// Check if date is in current week
  bool get isThisWeek {
    final now = DateTime.now();
    final startOfWeek = now.subtract(Duration(days: now.weekday - 1));
    final endOfWeek = startOfWeek.add(const Duration(days: 6));

    return isAfter(startOfWeek.subtract(const Duration(days: 1))) &&
        isBefore(endOfWeek.add(const Duration(days: 1)));
  }

  /// Check if date is in current month
  bool get isThisMonth {
    final now = DateTime.now();
    return year == now.year && month == now.month;
  }

  /// Check if date is in current year
  bool get isThisYear => year == DateTime.now().year;

  /// Check if date is in the past
  bool get isPast => isBefore(DateTime.now());

  /// Check if date is in the future
  bool get isFuture => isAfter(DateTime.now());

  /// Check if date is weekend
  bool get isWeekend =>
      weekday == DateTime.saturday || weekday == DateTime.sunday;

  /// Check if date is weekday
  bool get isWeekday => !isWeekend;

  /// Check if same day as another date
  bool isSameDay(DateTime other) {
    return year == other.year && month == other.month && day == other.day;
  }

  /// Check if same month as another date
  bool isSameMonth(DateTime other) {
    return year == other.year && month == other.month;
  }

  /// Check if same year as another date
  bool isSameYear(DateTime other) {
    return year == other.year;
  }

  // ============================================================================
  // DATE MANIPULATION
  // ============================================================================

  /// Add years
  DateTime addYears(int years) {
    return DateTime(
      year + years,
      month,
      day,
      hour,
      minute,
      second,
      millisecond,
      microsecond,
    );
  }

  /// Add months
  DateTime addMonths(int months) {
    int newYear = year;
    int newMonth = month + months;

    while (newMonth > 12) {
      newMonth -= 12;
      newYear++;
    }

    while (newMonth < 1) {
      newMonth += 12;
      newYear--;
    }

    return DateTime(
      newYear,
      newMonth,
      day,
      hour,
      minute,
      second,
      millisecond,
      microsecond,
    );
  }

  /// Add weeks
  DateTime addWeeks(int weeks) {
    return add(Duration(days: weeks * 7));
  }

  /// Subtract years
  DateTime subtractYears(int years) => addYears(-years);

  /// Subtract months
  DateTime subtractMonths(int months) => addMonths(-months);

  /// Subtract weeks
  DateTime subtractWeeks(int weeks) => addWeeks(-weeks);

  // ============================================================================
  // START/END OF PERIODS
  // ============================================================================

  /// Get start of day (00:00:00)
  DateTime get startOfDay => DateTime(year, month, day);

  /// Get end of day (23:59:59.999)
  DateTime get endOfDay => DateTime(year, month, day, 23, 59, 59, 999);

  /// Get start of week (Monday 00:00:00)
  DateTime get startOfWeek {
    final daysToSubtract = weekday - 1;
    return subtract(Duration(days: daysToSubtract)).startOfDay;
  }

  /// Get end of week (Sunday 23:59:59.999)
  DateTime get endOfWeek {
    final daysToAdd = 7 - weekday;
    return add(Duration(days: daysToAdd)).endOfDay;
  }

  /// Get start of month
  DateTime get startOfMonth => DateTime(year, month, 1);

  /// Get end of month
  DateTime get endOfMonth => DateTime(year, month + 1, 0, 23, 59, 59, 999);

  /// Get start of year
  DateTime get startOfYear => DateTime(year, 1, 1);

  /// Get end of year
  DateTime get endOfYear => DateTime(year, 12, 31, 23, 59, 59, 999);

  // ============================================================================
  // TIME OF DAY
  // ============================================================================

  /// Check if morning (6 AM - 12 PM)
  bool get isMorning => hour >= 6 && hour < 12;

  /// Check if afternoon (12 PM - 5 PM)
  bool get isAfternoon => hour >= 12 && hour < 17;

  /// Check if evening (5 PM - 9 PM)
  bool get isEvening => hour >= 17 && hour < 21;

  /// Check if night (9 PM - 6 AM)
  bool get isNight => hour >= 21 || hour < 6;

  /// Get time of day period
  String get timeOfDayPeriod {
    if (isMorning) return 'Morning';
    if (isAfternoon) return 'Afternoon';
    if (isEvening) return 'Evening';
    return 'Night';
  }

  // ============================================================================
  // FORMATTING HELPERS
  // ============================================================================

  /// Get day name (Monday, Tuesday, etc.)
  String get dayName {
    const days = [
      'Monday',
      'Tuesday',
      'Wednesday',
      'Thursday',
      'Friday',
      'Saturday',
      'Sunday',
    ];
    return days[weekday - 1];
  }

  /// Get short day name (Mon, Tue, etc.)
  String get shortDayName {
    const days = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];
    return days[weekday - 1];
  }

  /// Get month name (January, February, etc.)
  String get monthName {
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
      'December',
    ];
    return months[month - 1];
  }

  /// Get short month name (Jan, Feb, etc.)
  String get shortMonthName {
    const months = [
      'Jan',
      'Feb',
      'Mar',
      'Apr',
      'May',
      'Jun',
      'Jul',
      'Aug',
      'Sep',
      'Oct',
      'Nov',
      'Dec',
    ];
    return months[month - 1];
  }

  /// Get formatted date (Jan 15, 2024)
  String get formatted => '$shortMonthName $day, $year';

  /// Get formatted time (02:30 PM)
  String get formattedTime {
    final hour12 = hour > 12 ? hour - 12 : (hour == 0 ? 12 : hour);
    final period = hour >= 12 ? 'PM' : 'AM';
    final minuteStr = minute.toString().padLeft(2, '0');
    return '$hour12:$minuteStr $period';
  }

  /// Get formatted time (24-hour)
  String get formattedTime24 {
    final hourStr = hour.toString().padLeft(2, '0');
    final minuteStr = minute.toString().padLeft(2, '0');
    return '$hourStr:$minuteStr';
  }

  // ============================================================================
  // RELATIVE TIME
  // ============================================================================

  /// Get relative time string (e.g., "2 hours ago", "in 3 days")
  String get relativeTime {
    final now = DateTime.now();
    final difference = now.difference(this);

    if (difference.isNegative) {
      // Future dates
      final futureDiff = this.difference(now);

      if (futureDiff.inSeconds < 60) {
        return 'in ${futureDiff.inSeconds} seconds';
      } else if (futureDiff.inMinutes < 60) {
        return 'in ${futureDiff.inMinutes} minutes';
      } else if (futureDiff.inHours < 24) {
        return 'in ${futureDiff.inHours} hours';
      } else if (futureDiff.inDays < 7) {
        return 'in ${futureDiff.inDays} days';
      } else if (futureDiff.inDays < 30) {
        final weeks = (futureDiff.inDays / 7).floor();
        return 'in $weeks ${weeks == 1 ? 'week' : 'weeks'}';
      } else if (futureDiff.inDays < 365) {
        final months = (futureDiff.inDays / 30).floor();
        return 'in $months ${months == 1 ? 'month' : 'months'}';
      } else {
        final years = (futureDiff.inDays / 365).floor();
        return 'in $years ${years == 1 ? 'year' : 'years'}';
      }
    } else {
      // Past dates
      if (difference.inSeconds < 60) {
        return 'just now';
      } else if (difference.inMinutes < 60) {
        final minutes = difference.inMinutes;
        return '$minutes ${minutes == 1 ? 'minute' : 'minutes'} ago';
      } else if (difference.inHours < 24) {
        final hours = difference.inHours;
        return '$hours ${hours == 1 ? 'hour' : 'hours'} ago';
      } else if (difference.inDays < 7) {
        final days = difference.inDays;
        return '$days ${days == 1 ? 'day' : 'days'} ago';
      } else if (difference.inDays < 30) {
        final weeks = (difference.inDays / 7).floor();
        return '$weeks ${weeks == 1 ? 'week' : 'weeks'} ago';
      } else if (difference.inDays < 365) {
        final months = (difference.inDays / 30).floor();
        return '$months ${months == 1 ? 'month' : 'months'} ago';
      } else {
        final years = (difference.inDays / 365).floor();
        return '$years ${years == 1 ? 'year' : 'years'} ago';
      }
    }
  }

  /// Get short relative time (e.g., "2h", "3d")
  String get shortRelativeTime {
    final now = DateTime.now();
    final difference = now.difference(this);

    if (difference.inSeconds < 60) {
      return '${difference.inSeconds}s';
    } else if (difference.inMinutes < 60) {
      return '${difference.inMinutes}m';
    } else if (difference.inHours < 24) {
      return '${difference.inHours}h';
    } else if (difference.inDays < 7) {
      return '${difference.inDays}d';
    } else if (difference.inDays < 30) {
      return '${(difference.inDays / 7).floor()}w';
    } else if (difference.inDays < 365) {
      return '${(difference.inDays / 30).floor()}mo';
    } else {
      return '${(difference.inDays / 365).floor()}y';
    }
  }

  // ============================================================================
  // AGE CALCULATION
  // ============================================================================

  /// Calculate age from this date (as birth date)
  int get age {
    final today = DateTime.now();
    int calculatedAge = today.year - year;

    if (today.month < month || (today.month == month && today.day < day)) {
      calculatedAge--;
    }

    return calculatedAge;
  }

  // ============================================================================
  // UTILITIES
  // ============================================================================

  /// Get number of days in month
  int get daysInMonth => DateTime(year, month + 1, 0).day;

  /// Check if leap year
  bool get isLeapYear {
    return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
  }

  /// Get quarter of year (1-4)
  int get quarter => ((month - 1) / 3).floor() + 1;

  /// Get week of year
  int get weekOfYear {
    final firstDayOfYear = DateTime(year, 1, 1);
    final days = difference(firstDayOfYear).inDays;
    return ((days + firstDayOfYear.weekday) / 7).ceil();
  }

  /// Days until this date
  int get daysUntil => difference(DateTime.now()).inDays;

  /// Days since this date
  int get daysSince => DateTime.now().difference(this).inDays;

  /// Get timestamp in milliseconds
  int get timestamp => millisecondsSinceEpoch;

  /// Get timestamp in seconds
  int get timestampSeconds => (millisecondsSinceEpoch / 1000).floor();

  /// Copy with new values
  DateTime copyWith({
    int? year,
    int? month,
    int? day,
    int? hour,
    int? minute,
    int? second,
    int? millisecond,
    int? microsecond,
  }) {
    return DateTime(
      year ?? this.year,
      month ?? this.month,
      day ?? this.day,
      hour ?? this.hour,
      minute ?? this.minute,
      second ?? this.second,
      millisecond ?? this.millisecond,
      microsecond ?? this.microsecond,
    );
  }

  /// Set time of day
  DateTime setTime(int hour, int minute, [int second = 0]) {
    return DateTime(year, month, day, hour, minute, second);
  }

  /// Get difference in days (ignoring time)
  int daysDifference(DateTime other) {
    final thisDate = DateTime(year, month, day);
    final otherDate = DateTime(other.year, other.month, other.day);
    return thisDate.difference(otherDate).inDays;
  }

  /// Check if date is between two dates
  bool isBetween(DateTime start, DateTime end) {
    return isAfter(start) && isBefore(end);
  }

  /// Get closest date from list
  DateTime? closestFrom(List<DateTime> dates) {
    if (dates.isEmpty) return null;

    DateTime? closest;
    Duration? shortestDiff;

    for (final date in dates) {
      final diff = difference(date).abs();
      if (shortestDiff == null || diff < shortestDiff) {
        shortestDiff = diff;
        closest = date;
      }
    }

    return closest;
  }
}
