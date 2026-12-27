import pandas as pd
import joblib

from sklearn.model_selection import train_test_split
from sklearn.ensemble import RandomForestClassifier
from sklearn.metrics import accuracy_score
from sklearn.metrics import classification_report
from sklearn.metrics import confusion_matrix

# ==========================
# LOAD DATASET
# ==========================

df = pd.read_csv(
    "data/student_expenditure_synthetic_dataset_5000.csv"
)

# ==========================
# FEATURES
# ==========================

features = [
    "pocket_money",
    "wallet_balance",
    "outing_today",
    "exam_week",
    "breakfast_cost",
    "lunch_cost",
    "dinner_cost",
    "snack_cost",
    "transport_cost",
    "academic_cost",
    "entertainment_cost",
    "miscellaneous_cost"
]

X = df[features]

# ==========================
# TARGET
# ==========================

y = df["expenditure_class"]

# ==========================
# TRAIN TEST SPLIT
# ==========================

X_train, X_test, y_train, y_test = train_test_split(
    X,
    y,
    test_size=0.2,
    random_state=42
)

# ==========================
# RANDOM FOREST
# ==========================

rf = RandomForestClassifier(
    n_estimators=100,
    random_state=42
)

rf.fit(
    X_train,
    y_train
)

pred = rf.predict(X_test)

# ==========================
# RESULTS
# ==========================

accuracy = accuracy_score(
    y_test,
    pred
)

print("\n====================")
print("RANDOM FOREST")
print("====================")

print("\nAccuracy:")
print(accuracy)

print("\nClassification Report:")
print(classification_report(
    y_test,
    pred
))

print("\nConfusion Matrix:")
print(confusion_matrix(
    y_test,
    pred
))

# ==========================
# SAVE MODEL
# ==========================

joblib.dump(
    rf,
    "models/rf_model.pkl"
)

print("\nModel Saved.")