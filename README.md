# FinSight AI

An AI-powered personal finance application designed to help students understand their spending habits, explore financial behaviour patterns, and make more informed day-to-day money decisions.

> **Project status:** In development

## Overview

FinSight AI brings together a mobile application, a Python prediction API, Firebase data storage, and machine-learning models.

### Core Capabilities

- Personal finance and transaction tracking.
- Spending analysis across everyday expense categories.
- Financial behaviour segmentation using K-Means clustering.
- Prediction workflows powered by Random Forest and Multi-Layer Perceptron (MLP) models.
- Backend API built with FastAPI.
- Firebase Firestore integration for user profiles and transaction records.
- Gemini integration in the mobile application.

## Technology Stack

| Area | Technologies |
|---|---|
| Mobile application | Android, Kotlin, Gradle |
| Backend API | Python, FastAPI, Uvicorn |
| Machine learning | Scikit-learn, Pandas, NumPy, Joblib |
| Data storage | Firebase Admin SDK, Cloud Firestore |
| AI integration | Google Gemini API |

## Repository Structure

```text
FinSight-AI/
├── apps/                  # Mobile application
├── FinSight_Ai_Server/    # FastAPI and machine-learning backend
│   ├── data/
│   ├── models/
│   ├── server.py
│   ├── train.py
│   ├── rf_train.py
│   ├── mlp_train.py
│   └── kmeans_train.py
├── finsight_design_system.md
└── implementation_plan.md
```

## Backend Setup

### 1. Create and activate a virtual environment

```bash
python -m venv .venv
```

Windows PowerShell: `.venv\\Scripts\\Activate.ps1`

macOS/Linux: `source .venv/bin/activate`

### 2. Install dependencies

```bash
pip install -r FinSight_Ai_Server/requirements.txt
```

### 3. Configure Firebase credentials

Provide a Firebase service-account JSON file in the backend runtime environment using the filename expected by the server configuration: `serviceAccountKey.json`.

**Never commit service-account credentials, API keys, private datasets, or other secrets.**

### 4. Run the API

From the `FinSight_Ai_Server` directory:

```bash
uvicorn server:app --reload
```

When running locally, FastAPI interactive documentation is available at `/docs`.

> Model artifacts are loaded by the backend at startup. Ensure the required model files are available in the configured `models/` directory before running the API.

## Mobile App Setup

1. Open the `apps/` project in Android Studio.
2. Configure the required Gemini API key locally using the provided `.env.example` as a reference.
3. Sync the Gradle project.
4. Run the application on an Android emulator or physical device.

Do not commit local environment files or production credentials.

## Notes

- This is an active development project; setup details and features may evolve.
- Review training data and generated model artifacts for size, licensing, and privacy before public release.
- Do not use real personal financial records in sample datasets or screenshots.

## Author

**Iskandar**  
Computer Science (Big Data) Undergraduate | AI & Data Analytics
