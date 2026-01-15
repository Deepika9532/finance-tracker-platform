import 'package:flutter/material.dart';

class CustomDatePicker extends StatefulWidget {

  const CustomDatePicker({
    super.key,
    this.initialDate,
    this.firstDate,
    this.lastDate,
    required this.onDateSelected,
    this.labelText,
    this.hintText = 'Select date',
    this.enabled = true,
    this.textStyle,
    this.border,
    this.fillColor,
    this.filled = false,
  });
  final DateTime? initialDate;
  final DateTime? firstDate;
  final DateTime? lastDate;
  final ValueChanged<DateTime> onDateSelected;
  final String? labelText;
  final String? hintText;
  final bool enabled;
  final TextStyle? textStyle;
  final InputBorder? border;
  final Color? fillColor;
  final bool filled;

  @override
  _CustomDatePickerState createState() => _CustomDatePickerState();
}

class _CustomDatePickerState extends State<CustomDatePicker> {
  late DateTime _selectedDate;

  @override
  void initState() {
    super.initState();
    _selectedDate = widget.initialDate ?? DateTime.now();
  }

  Future<void> _selectDate(BuildContext context) async {
    if (!widget.enabled) return;

    final theme = Theme.of(context);
    final now = DateTime.now();
    final firstDate = widget.firstDate ?? DateTime(now.year - 100);
    final lastDate = widget.lastDate ?? DateTime(now.year + 100);

    final DateTime? picked = await showDatePicker(
      context: context,
      initialDate: _selectedDate,
      firstDate: firstDate,
      lastDate: lastDate,
      builder: (BuildContext context, Widget? child) {
        return Theme(
          data: theme.copyWith(
            colorScheme: theme.colorScheme.copyWith(
              primary: theme.colorScheme.primary,
            ), dialogTheme: DialogThemeData(backgroundColor: theme.colorScheme.surface),
          ),
          child: child!,
        );
      },
    );

    if (picked != null && picked != _selectedDate) {
      setState(() {
        _selectedDate = picked;
      });
      widget.onDateSelected(picked);
    }
  }

  String _formatDate(DateTime date) {
    return '${date.day}/${date.month}/${date.year}';
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        if (widget.labelText != null) ...[
          Text(
            widget.labelText!,
            style: TextStyle(
              fontSize: 14,
              fontWeight: FontWeight.w500,
              color: theme.colorScheme.onSurface.withOpacity(0.7),
            ),
          ),
          const SizedBox(height: 8),
        ],
        InkWell(
          onTap: () => _selectDate(context),
          borderRadius: BorderRadius.circular(12),
          child: Container(
            padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
            decoration: BoxDecoration(
              color:
                  widget.fillColor ??
                  (widget.filled ? theme.colorScheme.surface : null),
              borderRadius: BorderRadius.circular(12),
              border:
                  widget.border as Border? ??
                  Border.all(color: theme.colorScheme.outline.withOpacity(0.3)),
            ),
            child: Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Text(
                  _formatDate(_selectedDate),
                  style:
                      widget.textStyle ??
                      TextStyle(
                        fontSize: 16,
                        color: widget.enabled
                            ? theme.colorScheme.onSurface
                            : theme.colorScheme.onSurface.withOpacity(0.5),
                      ),
                ),
                Icon(
                  Icons.calendar_today_rounded,
                  size: 20,
                  color: widget.enabled
                      ? theme.colorScheme.primary
                      : theme.colorScheme.onSurface.withOpacity(0.3),
                ),
              ],
            ),
          ),
        ),
      ],
    );
  }
}

class DateRangePicker extends StatefulWidget {

  const DateRangePicker({
    super.key,
    this.initialDateRange,
    required this.onDateRangeSelected,
    this.labelText,
    this.hintText = 'Select date range',
    this.enabled = true,
    this.textStyle,
  });
  final DateTimeRange? initialDateRange;
  final ValueChanged<DateTimeRange> onDateRangeSelected;
  final String? labelText;
  final String? hintText;
  final bool enabled;
  final TextStyle? textStyle;

  @override
  _DateRangePickerState createState() => _DateRangePickerState();
}

class _DateRangePickerState extends State<DateRangePicker> {
  late DateTimeRange _selectedDateRange;

  @override
  void initState() {
    super.initState();
    final now = DateTime.now();
    final startDate = now.subtract(const Duration(days: 30));
    _selectedDateRange =
        widget.initialDateRange ?? DateTimeRange(start: startDate, end: now);
  }

  Future<void> _selectDateRange(BuildContext context) async {
    if (!widget.enabled) return;

    final theme = Theme.of(context);
    final now = DateTime.now();
    final firstDate = DateTime(now.year - 100);
    final lastDate = DateTime(now.year + 100);

    final DateTimeRange? picked = await showDateRangePicker(
      context: context,
      initialDateRange: _selectedDateRange,
      firstDate: firstDate,
      lastDate: lastDate,
      builder: (BuildContext context, Widget? child) {
        return Theme(
          data: theme.copyWith(
            colorScheme: theme.colorScheme.copyWith(
              primary: theme.colorScheme.primary,
            ), dialogTheme: DialogThemeData(backgroundColor: theme.colorScheme.surface),
          ),
          child: child!,
        );
      },
    );

    if (picked != null && picked != _selectedDateRange) {
      setState(() {
        _selectedDateRange = picked;
      });
      widget.onDateRangeSelected(picked);
    }
  }

  String _formatDateRange(DateTimeRange range) {
    return '${_formatDate(range.start)} - ${_formatDate(range.end)}';
  }

  String _formatDate(DateTime date) {
    return '${date.day}/${date.month}/${date.year}';
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        if (widget.labelText != null) ...[
          Text(
            widget.labelText!,
            style: TextStyle(
              fontSize: 14,
              fontWeight: FontWeight.w500,
              color: theme.colorScheme.onSurface.withOpacity(0.7),
            ),
          ),
          const SizedBox(height: 8),
        ],
        InkWell(
          onTap: () => _selectDateRange(context),
          borderRadius: BorderRadius.circular(12),
          child: Container(
            padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
            decoration: BoxDecoration(
              color: theme.colorScheme.surface,
              borderRadius: BorderRadius.circular(12),
              border: Border.all(
                color: theme.colorScheme.outline.withOpacity(0.3),
              ),
            ),
            child: Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Text(
                  _formatDateRange(_selectedDateRange),
                  style:
                      widget.textStyle ??
                      TextStyle(
                        fontSize: 16,
                        color: widget.enabled
                            ? theme.colorScheme.onSurface
                            : theme.colorScheme.onSurface.withOpacity(0.5),
                      ),
                ),
                Icon(
                  Icons.date_range_rounded,
                  size: 20,
                  color: widget.enabled
                      ? theme.colorScheme.primary
                      : theme.colorScheme.onSurface.withOpacity(0.3),
                ),
              ],
            ),
          ),
        ),
      ],
    );
  }
}

class MonthYearPicker extends StatefulWidget {

  const MonthYearPicker({
    super.key,
    this.initialDate,
    required this.onDateSelected,
    this.labelText,
    this.enabled = true,
  });
  final DateTime? initialDate;
  final ValueChanged<DateTime> onDateSelected;
  final String? labelText;
  final bool enabled;

  @override
  _MonthYearPickerState createState() => _MonthYearPickerState();
}

class _MonthYearPickerState extends State<MonthYearPicker> {
  late DateTime _selectedDate;

  @override
  void initState() {
    super.initState();
    _selectedDate = widget.initialDate ?? DateTime.now();
  }

  Future<void> _showMonthYearPicker(BuildContext context) async {
    if (!widget.enabled) return;

    final theme = Theme.of(context);
    final now = DateTime.now();

    final monthNames = [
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

    int selectedYear = _selectedDate.year;
    int selectedMonth = _selectedDate.month;

    await showDialog(
      context: context,
      builder: (context) {
        return AlertDialog(
          backgroundColor: theme.colorScheme.surface,
          surfaceTintColor: Colors.transparent,
          title: Text(
            'Select Month & Year',
            style: TextStyle(
              fontSize: 18,
              fontWeight: FontWeight.w600,
              color: theme.colorScheme.onSurface,
            ),
          ),
          content: SizedBox(
            width: 300,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                // Year selection
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    IconButton(
                      onPressed: selectedYear > 2000
                          ? () => setState(() {
                              selectedYear--;
                            })
                          : null,
                      icon: Icon(
                        Icons.chevron_left_rounded,
                        color: theme.colorScheme.primary,
                      ),
                    ),
                    Text(
                      selectedYear.toString(),
                      style: TextStyle(
                        fontSize: 20,
                        fontWeight: FontWeight.w700,
                        color: theme.colorScheme.onSurface,
                      ),
                    ),
                    IconButton(
                      onPressed: selectedYear < now.year
                          ? () => setState(() {
                              selectedYear++;
                            })
                          : null,
                      icon: Icon(
                        Icons.chevron_right_rounded,
                        color: theme.colorScheme.primary,
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 16),
                // Month selection grid
                GridView.builder(
                  shrinkWrap: true,
                  gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                    crossAxisCount: 3,
                    childAspectRatio: 1.5,
                    mainAxisSpacing: 8,
                    crossAxisSpacing: 8,
                  ),
                  itemCount: 12,
                  itemBuilder: (context, index) {
                    final month = index + 1;
                    final isSelected = selectedMonth == month;
                    final isCurrentMonth =
                        now.year == selectedYear && now.month == month;

                    return InkWell(
                      onTap: () {
                        setState(() {
                          selectedMonth = month;
                        });
                      },
                      borderRadius: BorderRadius.circular(8),
                      child: Container(
                        decoration: BoxDecoration(
                          color: isSelected
                              ? theme.colorScheme.primary
                              : isCurrentMonth
                              ? theme.colorScheme.primary.withOpacity(0.1)
                              : theme.colorScheme.surface,
                          borderRadius: BorderRadius.circular(8),
                          border: Border.all(
                            color: isSelected
                                ? theme.colorScheme.primary
                                : theme.colorScheme.outline.withOpacity(0.1),
                          ),
                        ),
                        alignment: Alignment.center,
                        child: Text(
                          monthNames[index],
                          style: TextStyle(
                            fontSize: 12,
                            fontWeight: isSelected
                                ? FontWeight.w600
                                : FontWeight.normal,
                            color: isSelected
                                ? theme.colorScheme.onPrimary
                                : theme.colorScheme.onSurface,
                          ),
                        ),
                      ),
                    );
                  },
                ),
              ],
            ),
          ),
          actions: [
            TextButton(
              onPressed: () => Navigator.of(context).pop(),
              child: const Text('Cancel'),
            ),
            ElevatedButton(
              onPressed: () {
                final newDate = DateTime(selectedYear, selectedMonth);
                setState(() {
                  _selectedDate = newDate;
                });
                widget.onDateSelected(newDate);
                Navigator.of(context).pop();
              },
              child: const Text('Select'),
            ),
          ],
        );
      },
    );
  }

  String _formatDate(DateTime date) {
    final monthNames = [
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
    return '${monthNames[date.month - 1]} ${date.year}';
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        if (widget.labelText != null) ...[
          Text(
            widget.labelText!,
            style: TextStyle(
              fontSize: 14,
              fontWeight: FontWeight.w500,
              color: theme.colorScheme.onSurface.withOpacity(0.7),
            ),
          ),
          const SizedBox(height: 8),
        ],
        InkWell(
          onTap: () => _showMonthYearPicker(context),
          borderRadius: BorderRadius.circular(12),
          child: Container(
            padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
            decoration: BoxDecoration(
              color: theme.colorScheme.surface,
              borderRadius: BorderRadius.circular(12),
              border: Border.all(
                color: theme.colorScheme.outline.withOpacity(0.3),
              ),
            ),
            child: Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Text(
                  _formatDate(_selectedDate),
                  style: TextStyle(
                    fontSize: 16,
                    color: widget.enabled
                        ? theme.colorScheme.onSurface
                        : theme.colorScheme.onSurface.withOpacity(0.5),
                  ),
                ),
                Icon(
                  Icons.calendar_month_rounded,
                  size: 20,
                  color: widget.enabled
                      ? theme.colorScheme.primary
                      : theme.colorScheme.onSurface.withOpacity(0.3),
                ),
              ],
            ),
          ),
        ),
      ],
    );
  }
}

class QuickDateSelector extends StatelessWidget {

  const QuickDateSelector({
    super.key,
    required this.onDateRangeSelected,
    this.selectedRange,
    this.options = const [
      QuickDateOption.today,
      QuickDateOption.yesterday,
      QuickDateOption.thisWeek,
      QuickDateOption.lastWeek,
      QuickDateOption.thisMonth,
      QuickDateOption.lastMonth,
      QuickDateOption.thisYear,
      QuickDateOption.last30Days,
      QuickDateOption.last90Days,
    ],
  });
  final ValueChanged<DateTimeRange> onDateRangeSelected;
  final DateTimeRange? selectedRange;
  final List<QuickDateOption> options;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return Wrap(
      spacing: 8,
      runSpacing: 8,
      children: options
          .map(
            (option) => FilterChip(
              label: Text(option.displayName),
              selected: _isSelected(option),
              onSelected: (selected) {
                if (selected) {
                  onDateRangeSelected(_getDateRange(option));
                }
              },
              backgroundColor: theme.colorScheme.surface,
              selectedColor: theme.colorScheme.primary.withOpacity(0.1),
              labelStyle: TextStyle(
                color: _isSelected(option)
                    ? theme.colorScheme.primary
                    : theme.colorScheme.onSurface.withOpacity(0.7),
                fontWeight: _isSelected(option)
                    ? FontWeight.w600
                    : FontWeight.normal,
              ),
              shape: RoundedRectangleBorder(
                borderRadius: BorderRadius.circular(16),
                side: BorderSide(
                  color: _isSelected(option)
                      ? theme.colorScheme.primary
                      : theme.colorScheme.outline.withOpacity(0.2),
                ),
              ),
            ),
          )
          .toList(),
    );
  }

  bool _isSelected(QuickDateOption option) {
    if (selectedRange == null) return false;
    final expectedRange = _getDateRange(option);
    return selectedRange!.start == expectedRange.start &&
        selectedRange!.end == expectedRange.end;
  }

  DateTimeRange _getDateRange(QuickDateOption option) {
    final now = DateTime.now();
    switch (option) {
      case QuickDateOption.today:
        final start = DateTime(now.year, now.month, now.day);
        return DateTimeRange(start: start, end: now);
      case QuickDateOption.yesterday:
        final yesterday = now.subtract(const Duration(days: 1));
        final start = DateTime(yesterday.year, yesterday.month, yesterday.day);
        final end = DateTime(
          now.year,
          now.month,
          now.day,
        ).subtract(const Duration(seconds: 1));
        return DateTimeRange(start: start, end: end);
      case QuickDateOption.thisWeek:
        final start = now.subtract(Duration(days: now.weekday - 1));
        return DateTimeRange(start: start, end: now);
      case QuickDateOption.lastWeek:
        final lastWeek = now.subtract(const Duration(days: 7));
        final start = lastWeek.subtract(Duration(days: lastWeek.weekday - 1));
        final end = DateTime(
          now.year,
          now.month,
          now.day,
        ).subtract(Duration(days: now.weekday));
        return DateTimeRange(start: start, end: end);
      case QuickDateOption.thisMonth:
        final start = DateTime(now.year, now.month, 1);
        return DateTimeRange(start: start, end: now);
      case QuickDateOption.lastMonth:
        final lastMonth = DateTime(now.year, now.month - 1, 1);
        final start = DateTime(lastMonth.year, lastMonth.month, 1);
        final end = DateTime(
          now.year,
          now.month,
          1,
        ).subtract(const Duration(seconds: 1));
        return DateTimeRange(start: start, end: end);
      case QuickDateOption.thisYear:
        final start = DateTime(now.year, 1, 1);
        return DateTimeRange(start: start, end: now);
      case QuickDateOption.last30Days:
        final start = now.subtract(const Duration(days: 30));
        return DateTimeRange(start: start, end: now);
      case QuickDateOption.last90Days:
        final start = now.subtract(const Duration(days: 90));
        return DateTimeRange(start: start, end: now);
      case QuickDateOption.custom:
        return DateTimeRange(start: now, end: now);
    }
  }
}

enum QuickDateOption {
  today('Today'),
  yesterday('Yesterday'),
  thisWeek('This Week'),
  lastWeek('Last Week'),
  thisMonth('This Month'),
  lastMonth('Last Month'),
  thisYear('This Year'),
  last30Days('Last 30 Days'),
  last90Days('Last 90 Days'),
  custom('Custom');

  final String displayName;
  const QuickDateOption(this.displayName);
}
