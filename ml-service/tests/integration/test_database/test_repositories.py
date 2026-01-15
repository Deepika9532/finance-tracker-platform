import pytest
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker
from database.connection import DatabaseConnection
from database.models.prediction_model import PredictionModel
from database.models.training_run_model import TrainingRunModel
from database.models.feedback_model import FeedbackModel
from database.repositories.prediction_repository import PredictionRepository
from database.repositories.training_repository import TrainingRepository
from database.repositories.feedback_repository import FeedbackRepository


@pytest.fixture
def db_connection():
    """Create a database connection for testing."""
    # Using SQLite in-memory database for testing
    connection = DatabaseConnection("sqlite:///./test_db.sqlite")
    connection.create_tables()
    return connection


@pytest.fixture
def db_session(db_connection):
    """Create a database session for testing."""
    session = db_connection.SessionLocal()
    yield session
    session.close()


@pytest.fixture
def prediction_repo(db_session):
    """Create a prediction repository instance."""
    return PredictionRepository(db_session)


@pytest.fixture
def training_repo(db_session):
    """Create a training repository instance."""
    return TrainingRepository(db_session)


@pytest.fixture
def feedback_repo(db_session):
    """Create a feedback repository instance."""
    return FeedbackRepository(db_session)


class TestPredictionRepository:
    """Integration tests for the PredictionRepository."""
    
    def test_create_prediction(self, prediction_repo):
        """Test creating a prediction record."""
        prediction_data = {
            'user_id': 'test_user_123',
            'model_type': 'spending_predictor',
            'model_version': '1.0.0',
            'input_features': '{"amount": 100.0, "category": "food"}',
            'predicted_value': 120.5,
            'confidence_score': 0.95
        }
        
        prediction = prediction_repo.create_prediction(**prediction_data)
        
        assert prediction.id is not None
        assert prediction.user_id == 'test_user_123'
        assert prediction.model_type == 'spending_predictor'
        assert prediction.confidence_score == 0.95
    
    def test_get_prediction_by_id(self, prediction_repo):
        """Test retrieving a prediction by ID."""
        # First create a prediction
        prediction_data = {
            'user_id': 'test_user_456',
            'model_type': 'category_classifier',
            'model_version': '1.0.0',
            'input_features': '{"amount": 50.0, "description": "grocery"}',
            'predicted_category': 'food',
            'confidence_score': 0.88
        }
        
        created_prediction = prediction_repo.create_prediction(**prediction_data)
        retrieved_prediction = prediction_repo.get_prediction_by_id(created_prediction.id)
        
        assert retrieved_prediction is not None
        assert retrieved_prediction.id == created_prediction.id
        assert retrieved_prediction.user_id == 'test_user_456'
        assert retrieved_prediction.predicted_category == 'food'
    
    def test_get_predictions_by_user(self, prediction_repo):
        """Test retrieving predictions by user."""
        # Create multiple predictions for the same user
        user_id = 'test_user_789'
        for i in range(3):
            prediction_repo.create_prediction(
                user_id=user_id,
                model_type='spending_predictor',
                model_version='1.0.0',
                input_features=f'{{"amount": {100+i*10}}}',
                predicted_value=110.0 + i * 5,
                confidence_score=0.90 + i * 0.02
            )
        
        predictions = prediction_repo.get_predictions_by_user(user_id, limit=10)
        
        assert len(predictions) == 3
        assert all(p.user_id == user_id for p in predictions)
        assert all(p.model_type == 'spending_predictor' for p in predictions)
    
    def test_update_prediction(self, prediction_repo):
        """Test updating a prediction record."""
        # Create a prediction
        original_data = {
            'user_id': 'test_user_update',
            'model_type': 'anomaly_detector',
            'model_version': '1.0.0',
            'input_features': '{"amount": 1000.0}',
            'is_anomaly': False,
            'confidence_score': 0.60
        }
        
        prediction = prediction_repo.create_prediction(**original_data)
        
        # Update the prediction
        updated_prediction = prediction_repo.update_prediction(
            prediction.id,
            is_anomaly=True,
            confidence_score=0.95
        )
        
        assert updated_prediction is not None
        assert updated_prediction.is_anomaly is True
        assert updated_prediction.confidence_score == 0.95
    
    def test_delete_prediction(self, prediction_repo):
        """Test deleting a prediction record."""
        # Create a prediction
        prediction = prediction_repo.create_prediction(
            user_id='test_user_delete',
            model_type='spending_predictor',
            model_version='1.0.0',
            input_features='{"amount": 200.0}',
            predicted_value=220.0,
            confidence_score=0.85
        )
        
        # Delete the prediction
        result = prediction_repo.delete_prediction(prediction.id)
        
        assert result is True
        
        # Verify it's gone
        retrieved = prediction_repo.get_prediction_by_id(prediction.id)
        assert retrieved is None
    
    def test_prediction_statistics(self, prediction_repo):
        """Test getting prediction statistics."""
        # Create some predictions
        for i in range(5):
            prediction_repo.create_prediction(
                user_id=f'test_user_stat_{i}',
                model_type='spending_predictor',
                model_version='1.0.0',
                input_features='{"amount": 100.0}',
                predicted_value=100.0 + i * 10,
                confidence_score=0.80 + i * 0.04,
                processed=(i % 2 == 0)  # Alternate processed status
            )
        
        stats = prediction_repo.get_prediction_statistics()
        
        assert 'total_predictions' in stats
        assert 'unique_users' in stats
        assert 'avg_confidence' in stats
        assert 'processed_predictions' in stats
        assert 'unprocessed_predictions' in stats
        
        assert stats['total_predictions'] == 5
        assert stats['unique_users'] == 5
        assert 0.80 <= stats['avg_confidence'] <= 1.0  # Average of 0.80, 0.84, 0.88, 0.92, 0.96
        assert stats['processed_predictions'] == 3  # 0, 2, 4
        assert stats['unprocessed_predictions'] == 2  # 1, 3


class TestTrainingRepository:
    """Integration tests for the TrainingRepository."""
    
    def test_create_training_run(self, training_repo):
        """Test creating a training run record."""
        training_data = {
            'run_id': 'run_test_123',
            'model_type': 'spending_predictor',
            'model_version': '1.0.0',
            'dataset_name': 'financial_transactions_q1',
            'train_size': 1000,
            'validation_size': 200,
            'test_size': 200,
            'hyperparameters': '{"n_estimators": 100, "max_depth": 10}',
            'status': 'completed',
            'train_accuracy': 0.92,
            'validation_accuracy': 0.89,
            'test_accuracy': 0.87
        }
        
        training_run = training_repo.create_training_run(**training_data)
        
        assert training_run.id is not None
        assert training_run.run_id == 'run_test_123'
        assert training_run.model_type == 'spending_predictor'
        assert training_run.status == 'completed'
        assert training_run.train_accuracy == 0.92
    
    def test_get_training_run_by_id(self, training_repo):
        """Test retrieving a training run by ID."""
        # First create a training run
        training_data = {
            'run_id': 'run_test_456',
            'model_type': 'category_classifier',
            'model_version': '1.0.0',
            'status': 'running'
        }
        
        created_run = training_repo.create_training_run(**training_data)
        retrieved_run = training_repo.get_training_run_by_id(created_run.id)
        
        assert retrieved_run is not None
        assert retrieved_run.id == created_run.id
        assert retrieved_run.run_id == 'run_test_456'
        assert retrieved_run.model_type == 'category_classifier'
    
    def test_get_training_runs_by_model_type(self, training_repo):
        """Test retrieving training runs by model type."""
        # Create multiple training runs for the same model type
        model_type = 'spending_predictor'
        for i in range(3):
            training_repo.create_training_run(
                run_id=f'run_sp_{i}',
                model_type=model_type,
                model_version='1.0.0',
                status='completed',
                train_accuracy=0.85 + i * 0.02
            )
        
        runs = training_repo.get_training_runs_by_model_type(model_type, limit=10)
        
        assert len(runs) == 3
        assert all(r.model_type == model_type for r in runs)
        assert all(r.status == 'completed' for r in runs)
    
    def test_update_training_run(self, training_repo):
        """Test updating a training run record."""
        # Create a training run
        original_data = {
            'run_id': 'run_test_update',
            'model_type': 'anomaly_detector',
            'model_version': '1.0.0',
            'status': 'running'
        }
        
        training_run = training_repo.create_training_run(**original_data)
        
        # Update the training run
        updated_run = training_repo.update_training_run(
            training_run.id,
            status='completed',
            validation_accuracy=0.92,
            test_accuracy=0.89
        )
        
        assert updated_run is not None
        assert updated_run.status == 'completed'
        assert updated_run.validation_accuracy == 0.92
        assert updated_run.test_accuracy == 0.89
    
    def test_get_best_training_run(self, training_repo):
        """Test getting the best training run for a model type."""
        model_type = 'spending_predictor'
        
        # Create training runs with different accuracies
        training_repo.create_training_run(
            run_id='run_best',
            model_type=model_type,
            model_version='1.0.0',
            status='completed',
            validation_accuracy=0.95
        )
        
        training_repo.create_training_run(
            run_id='run_worst',
            model_type=model_type,
            model_version='1.0.0',
            status='completed',
            validation_accuracy=0.75
        )
        
        training_repo.create_training_run(
            run_id='run_middle',
            model_type=model_type,
            model_version='1.0.0',
            status='completed',
            validation_accuracy=0.85
        )
        
        best_run = training_repo.get_best_training_run(model_type, 'validation_accuracy')
        
        assert best_run is not None
        assert best_run.run_id == 'run_best'
        assert best_run.validation_accuracy == 0.95


class TestFeedbackRepository:
    """Integration tests for the FeedbackRepository."""
    
    def test_create_feedback(self, feedback_repo):
        """Test creating a feedback record."""
        feedback_data = {
            'user_id': 'test_user_feedback',
            'prediction_id': 1,
            'model_type': 'spending_predictor',
            'feedback_type': 'correction',
            'is_correct': False,
            'corrected_value': 150.0,
            'comment': 'Prediction was too low',
            'rating': 2.0
        }
        
        feedback = feedback_repo.create_feedback(**feedback_data)
        
        assert feedback.id is not None
        assert feedback.user_id == 'test_user_feedback'
        assert feedback.model_type == 'spending_predictor'
        assert feedback.feedback_type == 'correction'
        assert feedback.is_correct is False
        assert feedback.corrected_value == 150.0
    
    def test_get_feedback_by_user(self, feedback_repo):
        """Test retrieving feedback by user."""
        user_id = 'test_user_feedback_2'
        
        # Create multiple feedback records for the same user
        for i in range(3):
            feedback_repo.create_feedback(
                user_id=user_id,
                prediction_id=i + 1,
                model_type='category_classifier',
                feedback_type='rating',
                rating=4.0 - i * 0.5  # 4.0, 3.5, 3.0
            )
        
        feedback_list = feedback_repo.get_feedback_by_user(user_id, limit=10)
        
        assert len(feedback_list) == 3
        assert all(f.user_id == user_id for f in feedback_list)
        assert all(f.model_type == 'category_classifier' for f in feedback_list)
    
    def test_get_feedback_by_prediction_id(self, feedback_repo):
        """Test retrieving feedback by prediction ID."""
        prediction_id = 999
        
        # Create feedback for the same prediction
        for i in range(2):
            feedback_repo.create_feedback(
                user_id=f'test_user_{i}',
                prediction_id=prediction_id,
                model_type='spending_predictor',
                feedback_type='comment',
                comment=f'Comment {i}'
            )
        
        feedback_list = feedback_repo.get_feedback_by_prediction_id(prediction_id)
        
        assert len(feedback_list) == 2
        assert all(f.prediction_id == prediction_id for f in feedback_list)
    
    def test_update_feedback(self, feedback_repo):
        """Test updating a feedback record."""
        # Create a feedback record
        original_feedback = feedback_repo.create_feedback(
            user_id='test_user_update_feedback',
            prediction_id=100,
            model_type='anomaly_detector',
            feedback_type='correction',
            is_correct=True,
            comment='Original comment'
        )
        
        # Update the feedback
        updated_feedback = feedback_repo.update_feedback(
            original_feedback.id,
            is_correct=False,
            comment='Updated comment',
            rating=3.5
        )
        
        assert updated_feedback is not None
        assert updated_feedback.is_correct is False
        assert updated_feedback.comment == 'Updated comment'
        assert updated_feedback.rating == 3.5
    
    def test_feedback_statistics(self, feedback_repo):
        """Test getting feedback statistics."""
        # Create various types of feedback
        for i in range(5):
            feedback_type = 'correction' if i < 2 else 'rating' if i < 4 else 'comment'
            feedback_repo.create_feedback(
                user_id=f'test_user_stat_{i}',
                prediction_id=i + 1,
                model_type='spending_predictor' if i % 2 == 0 else 'category_classifier',
                feedback_type=feedback_type,
                rating=4.0 if feedback_type == 'rating' else None
            )
        
        stats = feedback_repo.get_feedback_statistics()
        
        assert 'total_feedback' in stats
        assert 'unique_users' in stats
        assert 'corrections' in stats
        assert 'ratings' in stats
        assert 'comments' in stats
        assert 'avg_rating' in stats
        assert 'model_type_distribution' in stats
        
        assert stats['total_feedback'] == 5
        assert stats['unique_users'] == 5
        assert stats['corrections'] == 2
        assert stats['ratings'] == 2
        assert stats['comments'] == 1
        assert stats['avg_rating'] == 4.0  # Only the rating feedback has ratings
        assert 'spending_predictor' in stats['model_type_distribution']
        assert 'category_classifier' in stats['model_type_distribution']