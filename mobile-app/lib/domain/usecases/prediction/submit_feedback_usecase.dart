import 'package:dartz/dartz.dart';
import 'package:finance_tracker_mobile/domain/repositories/prediction_repository.dart';
import 'package:finance_tracker_mobile/core/error/failures.dart';

class SubmitFeedbackUseCase {

  SubmitFeedbackUseCase(this.repository);
  final PredictionRepository repository;

  Future<Either<Failure, void>> execute(SubmitFeedbackParams params) async {
    // Validate feedback
    final validationResult = _validateFeedback(params);
    if (validationResult != null) {
      return Left(validationResult);
    }

    // Process feedback
    await _processFeedback(params);

    // Log feedback submission
    await _logFeedbackSubmission(params);

    // Invalidate predictions cache if accuracy is low
    if (params.accuracyRating <= 3) {
      await _invalidatePredictionCache();
    }

    return const Right(null);
  }

  ValidationFailure? _validateFeedback(SubmitFeedbackParams params) {
    if (params.feedbackType.isEmpty) {
      return const ValidationFailure(message: 'Feedback type is required');
    }

    if (params.accuracyRating < 1 || params.accuracyRating > 5) {
      return const ValidationFailure(message: 'Accuracy rating must be between 1 and 5');
    }

    if (params.comments != null && params.comments!.length > 1000) {
      return const ValidationFailure(message: 'Comments cannot exceed 1000 characters');
    }

    return null;
  }

  Future<void> _processFeedback(SubmitFeedbackParams params) async {
    // Process feedback for model improvement
    // This could involve:
    // 1. Storing feedback in database
    // 2. Updating model accuracy metrics
    // 3. Triggering model retraining if needed

    final feedbackData = {
      'feedback_type': params.feedbackType,
      'accuracy_rating': params.accuracyRating,
      'comments': params.comments,
      'prediction_id': params.predictionId,
      'actual_value': params.actualValue,
      'predicted_value': params.predictedValue,
      'submitted_at': DateTime.now().toIso8601String(),
      'user_id': params.userId,
    };

    // Store feedback (implementation would depend on your data layer)
    await _storeFeedback(feedbackData);

    // Update model accuracy
    await _updateModelAccuracy(params);
  }

  Future<void> _storeFeedback(Map<String, dynamic> feedbackData) async {
    // Implementation would store feedback in database or send to API
  }

  Future<void> _updateModelAccuracy(SubmitFeedbackParams params) async {
    // Update model accuracy metrics based on feedback
    // This could involve:
    // 1. Calculating new accuracy score
    // 2. Storing accuracy metrics
    // 3. Triggering alerts if accuracy drops below threshold
  }

  Future<void> _logFeedbackSubmission(SubmitFeedbackParams params) async {
    // Log feedback submission for analytics
  }

  Future<void> _invalidatePredictionCache() async {
    // Invalidate prediction cache to force fresh predictions
  }
}

class SubmitFeedbackParams {

  const SubmitFeedbackParams({
    required this.feedbackType,
    required this.accuracyRating,
    this.comments,
    this.predictionId,
    this.actualValue,
    this.predictedValue,
    required this.userId,
  });
  final String feedbackType;
  final int accuracyRating;
  final String? comments;
  final String? predictionId;
  final double? actualValue;
  final double? predictedValue;
  final String userId;
}