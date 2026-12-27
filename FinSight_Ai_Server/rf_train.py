# =========================================================
# STUDENT EXPENDITURE CLASSIFICATION USING RANDOM FOREST
# =========================================================


# =========================================================
# 1. IMPORT LIBRARIES
# =========================================================

import pandas as pd
import numpy as np

from sklearn.model_selection import train_test_split
from sklearn.preprocessing import LabelEncoder
from sklearn.ensemble import RandomForestClassifier
from sklearn.metrics import accuracy_score, classification_report
from sklearn.model_selection import GridSearchCV



# =========================================================
# 2. READ DATASET
# =========================================================

# Read Excel dataset
# df = pd.read_excel("student_expenditure_synthetic_dataset_5000.xlsx")


import pandas as pd 
df = pd.read_csv("data/student_expenditure_synthetic_dataset_5000.csv")

print("First 5 Rows")
print(df.head())

print("\nDataset Shape")
print(df.shape)



# =========================================================
# 3. CONVERT CATEGORICAL DATA INTO NUMERICAL
# =========================================================

# Copy dataset
data = df.copy()

categorical_columns = [
    "day_type",
    "outing_today",
    "exam_week",
    "expenditure_class"
]
label_encoders = {}

for col in categorical_columns:
    le = LabelEncoder()
    data[col] = le.fit_transform(data[col])
    label_encoders[col] = le

# Convert date into datetime
data['date'] = pd.to_datetime(
    data['date'],
    format='%d-%m-%y'
)

# Extract useful features from date
data['year'] = data['date'].dt.year
data['month'] = data['date'].dt.month
data['day'] = data['date'].dt.day
data['dayofweek'] = data['date'].dt.dayofweek

# Drop original date column
data.drop("date", axis=1, inplace=True)

print("\nEncoded Dataset")
print(data.head())


# =========================================================
# 4. SPLIT FEATURES AND LABEL
# =========================================================


X = data.drop(
    ["expenditure_class", "grand_total_expenditure"],
    axis=1
)
y = data["expenditure_class"]

# =========================================================
# 5. SPLIT TRAIN AND TEST DATASET
# =========================================================

X_train, X_test, y_train, y_test = train_test_split(
    X,
    y,
    test_size=0.2,
    random_state=42,
    stratify=y
)

print("\nTrain Shape:", X_train.shape)
print("Test Shape:", X_test.shape)



# =========================================================
# 6. GRID SEARCH FOR BEST HYPERPARAMETERS
# =========================================================

param_grid = {
    'n_estimators': [100, 200],
    'max_depth': [10, 20, None],
    'min_samples_split': [2, 5],
    'min_samples_leaf': [1, 2],
    'criterion': ['gini', 'entropy']
}

rf = RandomForestClassifier(random_state=42)

grid_search = GridSearchCV(
    estimator=rf,
    param_grid=param_grid,
    cv=3,
    scoring='accuracy',
    n_jobs=-1,
    verbose=2
)

print("\nRunning Grid Search...")
grid_search.fit(X_train, y_train)

# Best parameters
print("\nBest Hyperparameters")
print(grid_search.best_params_)



# =========================================================
# 7. TRAIN FINAL MODEL USING BEST PARAMETERS
# =========================================================

best_rf = grid_search.best_estimator_

best_rf.fit(X_train, y_train)



# =========================================================
# 8. TRAIN ACCURACY
# =========================================================

train_predictions = best_rf.predict(X_train)

train_accuracy = accuracy_score(y_train, train_predictions)

print("\n===================================")
print("TRAIN ACCURACY")
print("===================================")
print("Train Accuracy:", round(train_accuracy * 100, 2), "%")



# =========================================================
# 9. TEST ACCURACY
# =========================================================

test_predictions = best_rf.predict(X_test)

test_accuracy = accuracy_score(y_test, test_predictions)

print("\n===================================")
print("TEST ACCURACY")
print("===================================")
print("Test Accuracy:", round(test_accuracy * 100, 2), "%")
import joblib
import joblib

# ==========================================
# SAVE RANDOM FOREST MODEL
# ==========================================

joblib.dump(
    best_rf,
    "models/rf_model.pkl"
)

# ==========================================
# SAVE ALL LABEL ENCODERS
# ==========================================

joblib.dump(
    label_encoders["expenditure_class"],
    "models/rf_label_encoder.pkl"
)

joblib.dump(
    label_encoders["day_type"],
    "models/day_type_encoder.pkl"
)

joblib.dump(
    label_encoders["outing_today"],
    "models/outing_encoder.pkl"
)

joblib.dump(
    label_encoders["exam_week"],
    "models/exam_encoder.pkl"
)

print("\n===================================")
print("MODELS SAVED")
print("===================================")
print("✓ Random Forest Model")
print("✓ Expenditure Label Encoder")
print("✓ Day Type Encoder")
print("✓ Outing Encoder")
print("✓ Exam Week Encoder")

# =========================================================
# 10. CLASSIFICATION REPORT
# =========================================================

print("\n===================================")
print("CLASSIFICATION REPORT")
print("===================================")

target_names = label_encoders['expenditure_class'].classes_

print(
    classification_report(
        y_test,
        test_predictions,
        target_names=target_names
    )
)



# =========================================================
# 11. TEST WITH NEW RECORDS
# =========================================================

print("\n===================================")
print("NEW DATA PREDICTION")
print("===================================")

# To predict 3 new records

new_data = pd.DataFrame({

    'pocket_money': [40, 70, 25],

    'wallet_balance': [50, 120, 10],

    'outing_today': ['no', 'yes', 'no'],

    'exam_week': ['yes', 'no', 'yes'],

    'breakfast_cost': [4, 10, 2],

    'lunch_cost': [8, 18, 5],

    'dinner_cost': [10, 20, 6],

    'snack_cost': [3, 12, 1],

    'transport_cost': [5, 15, 2],

    'academic_cost': [8, 2, 12],

    'entertainment_cost': [0, 40, 0],

    'miscellaneous_cost': [2, 20, 1],

    'year': [2026, 2026, 2026],

    'month': [5, 5, 5],

    'day': [10, 11, 12],

    'dayofweek': [0, 5, 2],

    'day_type': ['weekday', 'weekend', 'weekday']

})

# Encode categorical features

# Encode categorical features

new_data['outing_today'] = label_encoders[
    'outing_today'
].transform(new_data['outing_today'])

new_data['exam_week'] = label_encoders[
    'exam_week'
].transform(new_data['exam_week'])

new_data['day_type'] = label_encoders[
    'day_type'
].transform(new_data['day_type'])

# IMPORTANT
# Force same column order as training

new_data = new_data[X_train.columns]

# Predict

predictions = best_rf.predict(new_data)

# Decode prediction labels

predicted_labels = label_encoders[
    'expenditure_class'
].inverse_transform(predictions)

# Display predictions

results = new_data.copy()

results['Predicted_Expenditure_Class'] = predicted_labels

print("\nPrediction Results")
print(results[['Predicted_Expenditure_Class']])

# Predict
predictions = best_rf.predict(new_data)

# Decode prediction labels
predicted_labels = label_encoders['expenditure_class'].inverse_transform(predictions)

# Display predictions
new_data['Predicted_Expenditure_Class'] = predicted_labels

print(new_data)

# =========================================================
# END
# =========================================================