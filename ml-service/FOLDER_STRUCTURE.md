# ML Service Folder Structure

## Root Level
```
ml-service/
├── Dockerfile
├── poetry.lock
├── pyproject.toml
├── requirements.txt
├── README.md
├── .gitignore
├── src/
│   ├── api/
│   ├── core/
│   ├── data/
│   ├── models/
│   ├── services/
│   └── main.py
├── tests/
├── notebooks/
├── data/
├── models/
└── config/
```

## Source Code (`src/`)
```
src/
├── api/                    # API endpoints (FastAPI)
│   ├── routes/
│   │   ├── predictions.py
│   │   └── feedback.py
│   ├── schemas/            # Pydantic schemas
│   │   ├── prediction.py
│   │   └── feedback.py
│   └── dependencies.py     # API dependencies
├── data/                   # Data processing and loading
│   ├── data_loader.py
│   └── preprocessing.py
├── models/                 # ML model definitions
│   ├── transaction_classifier.py
│   └── spending_forecaster.py
├── training/               # Model training scripts
│   ├── train_classifier.py
│   └── train_forecaster.py
├── inference/              # Model inference logic
│   └── predictor.py
├── services/               # Business logic services
│   └── prediction_service.py
└── main.py                 # Application entry point
```
