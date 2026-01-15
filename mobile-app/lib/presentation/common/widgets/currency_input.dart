import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

class CurrencyInputFormatter extends TextInputFormatter {

  CurrencyInputFormatter({this.currencySymbol = '\$', this.decimalDigits = 2});
  final String currencySymbol;
  final int decimalDigits;

  @override
  TextEditingValue formatEditUpdate(
    TextEditingValue oldValue,
    TextEditingValue newValue,
  ) {
    if (newValue.text.isEmpty) {
      return newValue.copyWith(text: '');
    }

    // Allow only numbers and one decimal point
    final regEx = RegExp(r'^\d*\.?\d*$');
    if (!regEx.hasMatch(newValue.text)) {
      return oldValue;
    }

    // Split into integer and decimal parts
    final parts = newValue.text.split('.');
    if (parts.length > 2) {
      return oldValue;
    }

    // Format integer part with commas
    String integerPart = parts[0];
    if (integerPart.isNotEmpty) {
      integerPart = _formatWithCommas(integerPart);
    }

    // Format decimal part
    String decimalPart = '';
    if (parts.length == 2 && parts[1].isNotEmpty) {
      decimalPart = parts[1];
      if (decimalPart.length > decimalDigits) {
        decimalPart = decimalPart.substring(0, decimalDigits);
      }
      decimalPart = '.$decimalPart';
    }

    final formattedText = '$currencySymbol$integerPart$decimalPart';

    // Calculate new cursor position
    int cursorPosition = newValue.selection.baseOffset;
    final oldText = oldValue.text.replaceAll(RegExp(r'[^\d.]'), '');
    final newText = newValue.text.replaceAll(RegExp(r'[^\d.]'), '');

    if (oldText.length < newText.length) {
      // Character added
      final addedChar = newText.substring(oldText.length, oldText.length + 1);
      if (addedChar == '.') {
        cursorPosition += currencySymbol.length + 1;
      } else {
        cursorPosition += currencySymbol.length;
      }
    } else if (oldText.length > newText.length) {
      // Character removed
      cursorPosition = cursorPosition.clamp(
        currencySymbol.length,
        formattedText.length,
      );
    }

    return TextEditingValue(
      text: formattedText,
      selection: TextSelection.collapsed(offset: cursorPosition),
    );
  }

  String _formatWithCommas(String number) {
    final reversed = number.split('').reversed.join('');
    final chunks = <String>[];
    for (int i = 0; i < reversed.length; i += 3) {
      final end = i + 3;
      chunks.add(
        reversed.substring(i, end < reversed.length ? end : reversed.length),
      );
    }
    return chunks.join(',').split('').reversed.join('');
  }

  static double? parseCurrency(String currencyText) {
    if (currencyText.isEmpty) return null;

    // Remove currency symbol and commas
    final cleaned = currencyText.replaceAll(RegExp(r'[^\d.]'), '');

    if (cleaned.isEmpty) return null;

    return double.tryParse(cleaned);
  }
}

class CurrencyInput extends StatefulWidget {

  const CurrencyInput({
    super.key,
    this.controller,
    required this.labelText,
    this.hintText,
    this.initialValue,
    this.onChanged,
    this.errorText,
    this.enabled = true,
    this.focusNode,
    this.textInputAction,
    this.autoFocus = false,
    this.currencySymbol = '\$',
    this.decimalDigits = 2,
    this.fillColor,
    this.filled = false,
  });
  final TextEditingController? controller;
  final String labelText;
  final String? hintText;
  final double? initialValue;
  final ValueChanged<double?>? onChanged;
  final String? errorText;
  final bool enabled;
  final FocusNode? focusNode;
  final TextInputAction? textInputAction;
  final bool autoFocus;
  final String currencySymbol;
  final int decimalDigits;
  final Color? fillColor;
  final bool filled;

  @override
  _CurrencyInputState createState() => _CurrencyInputState();
}

class _CurrencyInputState extends State<CurrencyInput> {
  late TextEditingController _controller;
  late FocusNode _focusNode;
  bool _hasFocus = false;

  @override
  void initState() {
    super.initState();
    _controller = widget.controller ?? TextEditingController();
    _focusNode = widget.focusNode ?? FocusNode();
    _focusNode.addListener(_onFocusChange);

    if (widget.initialValue != null) {
      _setInitialValue();
    }
  }

  @override
  void didUpdateWidget(CurrencyInput oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (widget.controller != oldWidget.controller) {
      _controller = widget.controller ?? _controller;
    }
    if (widget.initialValue != oldWidget.initialValue) {
      _setInitialValue();
    }
  }

  void _setInitialValue() {
    if (widget.initialValue != null) {
      final formatter = CurrencyInputFormatter(
        currencySymbol: widget.currencySymbol,
        decimalDigits: widget.decimalDigits,
      );
      final formatted = formatter.formatEditUpdate(
        const TextEditingValue(),
        TextEditingValue(text: widget.initialValue!.toString()),
      );
      _controller.text = formatted.text;
    }
  }

  void _onFocusChange() {
    setState(() {
      _hasFocus = _focusNode.hasFocus;
    });

    if (!_focusNode.hasFocus) {
      _formatOnUnfocus();
    }
  }

  void _formatOnUnfocus() {
    final text = _controller.text;
    if (text.isNotEmpty) {
      final value = CurrencyInputFormatter.parseCurrency(text);
      if (value != null) {
        final formatter = CurrencyInputFormatter(
          currencySymbol: widget.currencySymbol,
          decimalDigits: widget.decimalDigits,
        );
        final formatted = formatter.formatEditUpdate(
          const TextEditingValue(),
          TextEditingValue(text: value.toString()),
        );
        _controller.text = formatted.text;
      }
    }
  }

  void _onChanged(String text) {
    final value = CurrencyInputFormatter.parseCurrency(text);
    if (widget.onChanged != null) {
      widget.onChanged!(value);
    }
  }

  @override
  void dispose() {
    _focusNode.removeListener(_onFocusChange);
    if (widget.focusNode == null) {
      _focusNode.dispose();
    }
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final hasError = widget.errorText != null && widget.errorText!.isNotEmpty;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          widget.labelText,
          style: TextStyle(
            fontSize: 14,
            fontWeight: FontWeight.w500,
            color: theme.colorScheme.onSurface.withOpacity(0.7),
          ),
        ),
        const SizedBox(height: 8),
        Container(
          decoration: BoxDecoration(
            color:
                widget.fillColor ??
                (widget.filled ? theme.colorScheme.surface : null),
            borderRadius: BorderRadius.circular(12),
            border: Border.all(
              color: hasError
                  ? theme.colorScheme.error
                  : _hasFocus
                  ? theme.colorScheme.primary
                  : theme.colorScheme.outline.withOpacity(0.3),
              width: _hasFocus || hasError ? 2 : 1,
            ),
          ),
          child: TextField(
            controller: _controller,
            focusNode: _focusNode,
            enabled: widget.enabled,
            autofocus: widget.autoFocus,
            textInputAction: widget.textInputAction,
            keyboardType: const TextInputType.numberWithOptions(decimal: true),
            inputFormatters: [
              CurrencyInputFormatter(
                currencySymbol: widget.currencySymbol,
                decimalDigits: widget.decimalDigits,
              ),
              FilteringTextInputFormatter.allow(RegExp(r'[\d\.]')),
            ],
            onChanged: _onChanged,
            style: TextStyle(
              fontSize: 16,
              color: widget.enabled
                  ? theme.colorScheme.onSurface
                  : theme.colorScheme.onSurface.withOpacity(0.5),
            ),
            decoration: InputDecoration(
              hintText: widget.hintText ?? '0.00',
              border: InputBorder.none,
              contentPadding: const EdgeInsets.symmetric(
                horizontal: 16,
                vertical: 12,
              ),
              hintStyle: TextStyle(
                fontSize: 16,
                color: theme.colorScheme.onSurface.withOpacity(0.5),
              ),
              errorText: null,
              errorStyle: const TextStyle(height: 0),
            ),
          ),
        ),
        if (hasError) ...[
          const SizedBox(height: 4),
          Text(
            widget.errorText!,
            style: TextStyle(fontSize: 12, color: theme.colorScheme.error),
          ),
        ],
      ],
    );
  }
}

class CurrencyDisplay extends StatelessWidget {

  const CurrencyDisplay({
    super.key,
    required this.amount,
    this.currencySymbol = '\$',
    this.style,
    this.color,
    this.showPositiveSign = false,
    this.showNegativeSign = true,
    this.decimalDigits = 2,
    this.compact = false,
  });
  final double amount;
  final String currencySymbol;
  final TextStyle? style;
  final Color? color;
  final bool showPositiveSign;
  final bool showNegativeSign;
  final int decimalDigits;
  final bool compact;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final isNegative = amount < 0;
    final isZero = amount == 0;
    final absoluteAmount = amount.abs();

    String formattedAmount;
    if (compact && absoluteAmount >= 1000) {
      formattedAmount = _formatCompact(absoluteAmount);
    } else {
      formattedAmount = absoluteAmount.toStringAsFixed(decimalDigits);
    }

    // Add commas for thousands
    final parts = formattedAmount.split('.');
    final integerPart = _addCommas(parts[0]);
    formattedAmount = parts.length > 1
        ? '$integerPart.${parts[1]}'
        : integerPart;

    // Build the display text
    String displayText = '';

    if (showNegativeSign && isNegative) {
      displayText += '-';
    } else if (showPositiveSign && !isNegative && !isZero) {
      displayText += '+';
    }

    displayText += '$currencySymbol$formattedAmount';

    return Text(
      displayText,
      style:
          style?.copyWith(color: _getColor(context)) ??
          TextStyle(
            fontSize: 16,
            fontWeight: FontWeight.w600,
            color: _getColor(context),
          ),
    );
  }

  Color _getColor(BuildContext context) {
    if (color != null) return color!;
    final theme = Theme.of(context);
    if (amount > 0) return Colors.green;
    if (amount < 0) return Colors.red;
    return theme.colorScheme.onSurface;
  }

  String _addCommas(String number) {
    final reversed = number.split('').reversed.join('');
    final chunks = <String>[];
    for (int i = 0; i < reversed.length; i += 3) {
      final end = i + 3;
      chunks.add(
        reversed.substring(i, end < reversed.length ? end : reversed.length),
      );
    }
    return chunks.join(',').split('').reversed.join('');
  }

  String _formatCompact(double amount) {
    if (amount >= 1000000000) {
      return '${(amount / 1000000000).toStringAsFixed(1)}B';
    } else if (amount >= 1000000) {
      return '${(amount / 1000000).toStringAsFixed(1)}M';
    } else if (amount >= 1000) {
      return '${(amount / 1000).toStringAsFixed(1)}K';
    }
    return amount.toStringAsFixed(decimalDigits);
  }
}

class CurrencyInputWithLabel extends StatelessWidget {

  const CurrencyInputWithLabel({
    super.key,
    required this.label,
    this.value,
    this.onChanged,
    this.errorText,
    this.enabled = true,
    this.currencySymbol = '\$',
    this.hintText,
  });
  final String label;
  final double? value;
  final ValueChanged<double?>? onChanged;
  final String? errorText;
  final bool enabled;
  final String currencySymbol;
  final String? hintText;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          label,
          style: const TextStyle(fontSize: 14, fontWeight: FontWeight.w500),
        ),
        const SizedBox(height: 8),
        CurrencyInput(
          labelText: '',
          hintText: hintText ?? '0.00',
          initialValue: value,
          onChanged: onChanged,
          errorText: errorText,
          enabled: enabled,
          currencySymbol: currencySymbol,
        ),
      ],
    );
  }
}
