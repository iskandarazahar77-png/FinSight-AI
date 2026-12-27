# =========================================================
# STUDENT EXPENDITURE REGRESSION USING MLP REGRESSOR
# CLEAN VERSION (NO DATA LEAKAGE)
# =========================================================

# =========================================================
# 1. IMPORT LIBRARIES
# =========================================================

import pandas as pd
import numpy as np

from sklearn.model_selection import train_test_split
from sklearn.preprocessing import LabelEncoder
from sklearn.preprocessing import StandardScaler

from sklearn.neural_network import MLPRegressor

from sklearn.metrics import (
    mean_absolute_error,
    mean_squared_error,
    r2_score
)

from sklearn.model_selection import GridSearchCV




# =========================================================
# 2. READ DATASET
# =========================================================

df = pd.read_csv(
    "data/student_expenditure_synthetic_dataset_5000.csv")


print("===================================")
print("FIRST 5 ROWS")
print("===================================")
print(df.head())



# =========================================================
# 3. CONVERT CATEGORICAL DATA INTO NUMERICAL
# =========================================================

data = df.copy()

# =========================================================
# IMPORTANT:
# REMOVE expenditure_class
# TO AVOID DATA LEAKAGE
# =========================================================

categorical_columns = [
    "day_type",
    "outing_today",
    "exam_week"
]

# Store encoders
label_encoders = {}

# Encode categorical features
for col in categorical_columns:

    le = LabelEncoder()

    data[col] = le.fit_transform(data[col])

    label_encoders[col] = le

# =========================================================
# PROCESS DATE
# =========================================================

data['date'] = pd.to_datetime(
    data['date'],
    format='%d-%m-%y'
)

data['year'] = data['date'].dt.year
data['month'] = data['date'].dt.month
data['day'] = data['date'].dt.day
data['dayofweek'] = data['date'].dt.dayofweek

# Drop original date
data.drop("date", axis=1, inplace=True)

# =========================================================
# REMOVE expenditure_class
# =========================================================

data.drop("expenditure_class", axis=1, inplace=True)

print("\n===================================")
print("ENCODED DATASET")
print("===================================")
print(data.head())




# =========================================================
# 4. FEATURES AND TARGET
# =========================================================

# =========================================================
# TARGET
# =========================================================

y = data["grand_total_expenditure"]

# =========================================================
# FEATURES
# =========================================================

X = data.drop("grand_total_expenditure", axis=1)




# =========================================================
# 5. TRAIN TEST SPLIT
# =========================================================

X_train, X_test, y_train, y_test = train_test_split(

    X,
    y,

    test_size=0.2,

    random_state=42
)

print("\n===================================")
print("TRAIN TEST SHAPE")
print("===================================")

print("X_train:", X_train.shape)
print("X_test :", X_test.shape)



# =========================================================
# 6. FEATURE SCALING
# =========================================================
# VERY IMPORTANT FOR MLP
# =========================================================

scaler = StandardScaler()

X_train_scaled = scaler.fit_transform(X_train)

X_test_scaled = scaler.transform(X_test)



# =========================================================
# 7. GRID SEARCH
# =========================================================

param_grid = {

    'hidden_layer_sizes': [
        (32,),
        (64,),
        (64,32)
    ],

    'activation': [
        'relu',
        'tanh'
    ],

    'solver': [
        'adam'
    ],

    'learning_rate_init': [
        0.001,
        0.0005
    ],

    'max_iter': [
        1000
    ]
}

mlp = MLPRegressor(
    random_state=42
)

grid_search = GridSearchCV(

    estimator=mlp,

    param_grid=param_grid,

    cv=3,

    scoring='r2',

    n_jobs=-1,

    verbose=2
)

print("\n===================================")
print("RUNNING GRID SEARCH")
print("===================================")

grid_search.fit(
    X_train_scaled,
    y_train
)




# =========================================================
# 8. BEST PARAMETERS
# =========================================================

print("\n===================================")
print("BEST PARAMETERS")
print("===================================")

print(grid_search.best_params_)




# =========================================================
# 9. FINAL MODEL
# =========================================================

best_mlp = grid_search.best_estimator_

best_mlp.fit(
    X_train_scaled,
    y_train
)



# =========================================================
# 10. TRAIN PERFORMANCE
# =========================================================

train_predictions = best_mlp.predict(
    X_train_scaled
)

# =========================================================
# OPTIONAL:
# LIMIT PREDICTION RANGE
# =========================================================

train_predictions = np.clip(
    train_predictions,
    0,
    150
)

train_r2 = r2_score(
    y_train,
    train_predictions
)

train_mae = mean_absolute_error(
    y_train,
    train_predictions
)

train_rmse = np.sqrt(
    mean_squared_error(
        y_train,
        train_predictions
    )
)

print("\n===================================")
print("TRAIN PERFORMANCE")
print("===================================")

print("Train R2 Score :", round(train_r2, 4))
print("Train MAE      :", round(train_mae, 4))
print("Train RMSE     :", round(train_rmse, 4))

# =========================================================
# 11. TEST PERFORMANCE
# =========================================================

test_predictions = best_mlp.predict(
    X_test_scaled
)

# =========================================================
# LIMIT OUTPUT RANGE
# =========================================================

test_predictions = np.clip(
    test_predictions,
    0,
    150
)

test_r2 = r2_score(
    y_test,
    test_predictions
)

test_mae = mean_absolute_error(
    y_test,
    test_predictions
)

test_rmse = np.sqrt(
    mean_squared_error(
        y_test,
        test_predictions
    )
)

print("\n===================================")
print("TEST PERFORMANCE")
print("===================================")

print("Test R2 Score :", round(test_r2, 4))
print("Test MAE      :", round(test_mae, 4))
print("Test RMSE     :", round(test_rmse, 4))
import joblib

joblib.dump(
    best_mlp,
    "models/mlp_model.pkl"
)

joblib.dump(
    scaler,
    "models/mlp_scaler.pkl"
)

print("\nMLP Model Saved")





# =========================================================
# 12. PREDICT NEW DATA
# =========================================================

print("\n===================================")
print("NEW DATA PREDICTION")
print("===================================")

# =========================================================
# IMPORTANT:
# REMOVE expenditure_class
# =========================================================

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

# =========================================================
# ENCODE CATEGORICAL FEATURES
# =========================================================

new_data['outing_today'] = label_encoders[
    'outing_today'
].transform(
    new_data['outing_today']
)

new_data['exam_week'] = label_encoders[
    'exam_week'
].transform(
    new_data['exam_week']
)

new_data['day_type'] = label_encoders[
    'day_type'
].transform(
    new_data['day_type']
)

# =========================================================
# SCALE NEW DATA
# =========================================================
print("TRAIN COLUMNS")
print(X_train.columns.tolist())

print("NEW DATA COLUMNS")
print(new_data.columns.tolist())

new_data = new_data[X_train.columns]

new_data_scaled = scaler.transform(
    new_data
)

# =========================================================
# PREDICTION
# =========================================================

predicted_total = best_mlp.predict(
    new_data_scaled
)

# =========================================================
# LIMIT PREDICTION RANGE
# =========================================================

predicted_total = np.clip(
    predicted_total,
    0,
    500
)

# =========================================================
# DISPLAY RESULT
# =========================================================

new_data['Predicted_Grand_Total'] = predicted_total

print(new_data)

# =========================================================
# END
# =========================================================