import 'package:flutter/material.dart';

mixin LoadingMixin<T extends StatefulWidget> on State<T> {
  bool _isLoading = false;
  String? _loadingMessage;
  bool _isSubmitting = false;
  final Map<String, bool> _loadingStates = {};

  bool get isLoading => _isLoading;
  String? get loadingMessage => _loadingMessage;
  bool get isSubmitting => _isSubmitting;
  bool get hasAnyLoading =>
      _isLoading ||
          _isSubmitting ||
          _loadingStates.values.any((state) => state);

  void showLoading({String? message}) {
    if (mounted) {
      setState(() {
        _isLoading = true;
        _loadingMessage = message;
      });
    }
  }

  void hideLoading() {
    if (mounted) {
      setState(() {
        _isLoading = false;
        _loadingMessage = null;
      });
    }
  }

  void showSubmitting() {
    if (mounted) {
      setState(() {
        _isSubmitting = true;
      });
    }
  }

  void hideSubmitting() {
    if (mounted) {
      setState(() {
        _isSubmitting = false;
      });
    }
  }

  void setLoadingState(String key, bool isLoading) {
    if (mounted) {
      setState(() {
        _loadingStates[key] = isLoading;
      });
    }
  }

  bool getLoadingState(String key) {
    return _loadingStates[key] ?? false;
  }

  void clearAllLoading() {
    if (mounted) {
      setState(() {
        _isLoading = false;
        _isSubmitting = false;
        _loadingMessage = null;
        _loadingStates.clear();
      });
    }
  }

  Future<R> runWithLoading<R>(
      Future<R> Function() action, {
        String? loadingMessage,
        bool showSubmittingIndicator = false,
      }) async {
    try {
      if (showSubmittingIndicator) {
        showSubmitting();
      } else {
        showLoading(message: loadingMessage);
      }

      final result = await action();

      if (showSubmittingIndicator) {
        hideSubmitting();
      } else {
        hideLoading();
      }

      return result;
    } catch (e) {
      if (showSubmittingIndicator) {
        hideSubmitting();
      } else {
        hideLoading();
      }
      rethrow;
    }
  }

  Future<R> runWithStateLoading<R>(
      String key,
      Future<R> Function() action,
      ) async {
    try {
      setLoadingState(key, true);
      final result = await action();
      setLoadingState(key, false);
      return result;
    } catch (e) {
      setLoadingState(key, false);
      rethrow;
    }
  }

  Widget buildLoadingOverlay() {
    if (!hasAnyLoading) return const SizedBox.shrink();

    return Container(
      color: Colors.black.withOpacity(0.5),
      child: Center(child: _buildLoadingContent()),
    );
  }

  Widget _buildLoadingContent() {
    if (_isLoading) {
      return _buildLoadingDialog();
    } else if (_isSubmitting) {
      return _buildSubmittingIndicator();
    } else {
      // Check for any specific loading states
      final loadingKeys = _loadingStates.keys.where(
            (key) => _loadingStates[key] == true,
      );
      if (loadingKeys.isNotEmpty) {
        return _buildMultiLoadingDialog(loadingKeys.toList());
      }
      return const SizedBox.shrink();
    }
  }

  Widget _buildLoadingDialog() {
    return Container(
      padding: const EdgeInsets.all(24),
      decoration: BoxDecoration(
        color: Theme.of(context).colorScheme.surface,
        borderRadius: BorderRadius.circular(16),
      ),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          const CircularProgressIndicator(),
          if (_loadingMessage != null) ...[
            const SizedBox(height: 16),
            Text(
              _loadingMessage!,
              style: TextStyle(color: Theme.of(context).colorScheme.onSurface),
            ),
          ],
        ],
      ),
    );
  }

  Widget _buildSubmittingIndicator() {
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: Theme.of(context).colorScheme.surface,
        borderRadius: BorderRadius.circular(12),
      ),
      child: const Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          SizedBox(
            width: 20,
            height: 20,
            child: CircularProgressIndicator(strokeWidth: 2),
          ),
          SizedBox(width: 12),
          Text('Submitting...'),
        ],
      ),
    );
  }

  Widget _buildMultiLoadingDialog(List<String> loadingKeys) {
    return Container(
      padding: const EdgeInsets.all(24),
      decoration: BoxDecoration(
        color: Theme.of(context).colorScheme.surface,
        borderRadius: BorderRadius.circular(16),
      ),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          const CircularProgressIndicator(),
          const SizedBox(height: 16),
          Text(
            'Processing ${loadingKeys.length} operation${loadingKeys.length > 1 ? 's' : ''}',
            style: TextStyle(color: Theme.of(context).colorScheme.onSurface),
          ),
          if (loadingKeys.length == 1) ...[
            const SizedBox(height: 8),
            Text(
              loadingKeys.first,
              style: TextStyle(
                fontSize: 12,
                color: Theme.of(context).colorScheme.onSurface.withOpacity(0.7),
              ),
            ),
          ],
        ],
      ),
    );
  }

  Widget buildLoadingButton({
    required Widget child,
    required VoidCallback? onPressed,
    bool isLoading = false,
    String loadingText = 'Loading...',
  }) {
    return ElevatedButton(
      onPressed: isLoading ? null : onPressed,
      child: isLoading
          ? Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          const SizedBox(
            width: 16,
            height: 16,
            child: CircularProgressIndicator(strokeWidth: 2),
          ),
          const SizedBox(width: 8),
          Text(loadingText),
        ],
      )
          : child,
    );
  }

  Widget buildLoadingIndicator({String? message}) {
    return Center(
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          const CircularProgressIndicator(),
          if (message != null) ...[
            const SizedBox(height: 16),
            Text(
              message,
              style: TextStyle(
                color: Theme.of(context).colorScheme.onSurface.withOpacity(0.7),
              ),
            ),
          ],
        ],
      ),
    );
  }
}

mixin AsyncOperationMixin<T extends StatefulWidget> on State<T>, LoadingMixin<T> {
  Future<void> executeWithLoading(
      Future<void> Function() operation, {
        String? loadingMessage,
        VoidCallback? onSuccess,
        Function(dynamic error)? onError,
      }) async {
    try {
      showLoading(message: loadingMessage);
      await operation();
      hideLoading();
      onSuccess?.call();
    } catch (e) {
      hideLoading();
      if (onError != null) {
        onError(e);
      } else {
        // Default error handling
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text('Error: ${e.toString()}'),
            backgroundColor: Colors.red,
          ),
        );
      }
    }
  }

  Future<R> executeWithLoadingAndReturn<R>(
      Future<R> Function() operation, {
        String? loadingMessage,
        Function(R result)? onSuccess,
        Function(dynamic error)? onError,
      }) async {
    try {
      showLoading(message: loadingMessage);
      final result = await operation();
      hideLoading();
      onSuccess?.call(result);
      return result;
    } catch (e) {
      hideLoading();
      if (onError != null) {
        onError(e);
        rethrow;
      } else {
        // Default error handling
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text('Error: ${e.toString()}'),
            backgroundColor: Colors.red,
          ),
        );
        rethrow;
      }
    }
  }

  Future<void> executeWithConfirmation(
      String confirmationMessage,
      Future<void> Function() operation, {
        String? loadingMessage,
        String confirmText = 'Yes',
        String cancelText = 'No',
      }) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Confirmation'),
        content: Text(confirmationMessage),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(context).pop(false),
            child: Text(cancelText),
          ),
          ElevatedButton(
            onPressed: () => Navigator.of(context).pop(true),
            child: Text(confirmText),
          ),
        ],
      ),
    );

    if (confirmed == true) {
      await executeWithLoading(operation, loadingMessage: loadingMessage);
    }
  }
}