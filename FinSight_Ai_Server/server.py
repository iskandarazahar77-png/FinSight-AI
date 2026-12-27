from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
import pandas as pd
import joblib
import logging
from datetime import datetime

import firebase_admin
from firebase_admin import credentials
from firebase_admin import firestore


# =========================================================
# LOGGING
# =========================================================

logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s - %(levelname)s - %(message)s"
)

logger = logging.getLogger("FinSightAI")


# =========================================================
# FIREBASE
# =========================================================

if not firebase_admin._apps:

    cred = credentials.Certificate(
        "serviceAccountKey.json"
    )

    firebase_admin.initialize_app(cred)

db = firestore.client()

logger.info("Firebase Connected")


# =========================================================
# FASTAPI
# =========================================================

app = FastAPI(
    title="FinSight AI Server",
    description="FinSight AI Prediction Server",
    version="3.0.0"
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


# =========================================================
# LOAD MODELS
# =========================================================

logger.info("Loading AI Models...")

rf_model = joblib.load("models/rf_model.pkl")
rf_encoder = joblib.load("models/rf_label_encoder.pkl")

mlp_model = joblib.load("models/mlp_model.pkl")
mlp_scaler = joblib.load("models/mlp_scaler.pkl")

kmeans_model = joblib.load("models/kmeans_model.pkl")
kmeans_scaler = joblib.load("models/kmeans_scaler.pkl")


# RF encoders
day_encoder = joblib.load(
    "models/day_type_encoder.pkl"
)

outing_encoder = joblib.load(
    "models/outing_encoder.pkl"
)

exam_encoder = joblib.load(
    "models/exam_encoder.pkl"
)

logger.info("All Models Loaded Successfully")


# =========================================================
# REQUEST MODEL
# =========================================================

class PredictRequest(BaseModel):

    uid: str


# =========================================================
# HOME
# =========================================================

@app.get("/")
def home():

    return {

        "message": "FinSight AI Server",

        "version": "3.0.0"

    }


# =========================================================
# HEALTH
# =========================================================

@app.get("/health")
def health():

    return {

        "status": "online",

        "firebase": "connected",

        "random_forest": "loaded",

        "mlp": "loaded",

        "kmeans": "loaded"

    }


# =========================================================
# FIREBASE
# =========================================================

def get_transactions(uid: str):

    docs = (

        db.collection("users")

        .document(uid)

        .collection("transactions")

        .stream()

    )

    transactions = []

    for doc in docs:

        item = doc.to_dict()

        item["id"] = doc.id

        transactions.append(item)

    return transactions


def get_profile(uid: str):

    doc = (

        db.collection("users")

        .document(uid)

        .collection("profile")

        .document("info")

        .get()

    )

    if doc.exists:

        return doc.to_dict()

    return {}

    # =========================================================
# FEATURE ENGINEERING
# =========================================================

RF_COLUMNS = [
    "day_type",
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
    "miscellaneous_cost",
    "year",
    "month",
    "day",
    "dayofweek"
]


def build_features(profile, transactions):

    # ======================================
    # FOOD
    # ======================================

    breakfast = 0.0
    lunch = 0.0
    dinner = 0.0
    snack = 0.0

    # ======================================
    # OTHER CATEGORIES
    # ======================================

    transport = 0.0
    academic = 0.0
    entertainment = 0.0
    miscellaneous = 0.0

    income = 0.0
    expense = 0.0

    # ======================================
    # FILTER CURRENT MONTH
    # ======================================

    now = datetime.now()
    filtered_transactions = []

    for tx in transactions:
        try:
            tx_date = datetime.strptime(
                tx.get("date", ""),
                "%Y-%m-%d"
            )

            if (
                tx_date.year == now.year and
                tx_date.month == now.month
            ):
                filtered_transactions.append(tx)

        except Exception:
            continue

    # ======================================
    # LOOP FILTERED TRANSACTIONS
    # ======================================

    for tx in filtered_transactions:

        amount = float(tx.get("amount", 0))

        category = str(tx.get("category", ""))

        sub = str(tx.get("subCategory", ""))

        tx_type = str(tx.get("type", "Expense"))

        if tx_type.lower() == "income":
            income += amount
        else:
            expense += amount

        if category == "Food":

            if sub == "Breakfast":
                breakfast += amount

            elif sub == "Lunch":
                lunch += amount

            elif sub == "Dinner":
                dinner += amount

            elif sub == "Snack":
                snack += amount

            else:
                lunch += amount

        elif category == "Transport":
            transport += amount

        elif category in ["Education", "Academic"]:
            academic += amount

        elif category == "Entertainment":
            entertainment += amount

        elif category in [
            "Others",
            "Misc",
            "Shopping",
            "Healthcare",
            "Bills"
        ]:
            miscellaneous += amount

    # ======================================
    # WALLET BALANCE
    # ======================================

    wallet_balance = income - expense

    # ======================================
    # PROFILE
    # ======================================

    pocket_money = float(

        profile.get(

            "monthlyPocketMoney",

            1500

        )

    )

    # ======================================
    # DATE
    # ======================================

    now = datetime.now()

    year = now.year
    month = now.month
    day = now.day
    dayofweek = now.weekday()

    weekday_text = (
        "weekend"
        if dayofweek >= 5
        else "weekday"
    )

    # ======================================
    # OPTIONAL FLAGS
    # ======================================

    outing_text = "no"

    exam_text = "no"

    # ======================================
    # ENCODE
    # ======================================

    day_type = int(

        day_encoder.transform(

            [weekday_text]

        )[0]

    )

    outing_today = int(

        outing_encoder.transform(

            [outing_text]

        )[0]

    )

    exam_week = int(

        exam_encoder.transform(

            [exam_text]

        )[0]

    )

    # ======================================
    # BUILD FEATURES
    # ======================================

    features = {

        "pocket_money": pocket_money,

        "wallet_balance": wallet_balance,

        "outing_today": outing_today,

        "exam_week": exam_week,

        "breakfast_cost": breakfast,

        "lunch_cost": lunch,

        "dinner_cost": dinner,

        "snack_cost": snack,

        "transport_cost": transport,

        "academic_cost": academic,

        "entertainment_cost": entertainment,

        "miscellaneous_cost": miscellaneous,

        "year": year,

        "month": month,

        "day": day,

        "dayofweek": dayofweek,

        "day_type": day_type

    }

    return features


# =========================================================
# BUILD RANDOM FOREST INPUT
# =========================================================

def build_rf_dataframe(features):

    df = pd.DataFrame([features])

    df = df[RF_COLUMNS]

    return df


# =========================================================
# BUILD KMEANS INPUT
# =========================================================

def build_cluster_dataframe(features):

    total = (

        features["breakfast_cost"]

        + features["lunch_cost"]

        + features["dinner_cost"]

        + features["snack_cost"]

        + features["transport_cost"]

        + features["academic_cost"]

        + features["entertainment_cost"]

        + features["miscellaneous_cost"]

    )

    cluster_df = pd.DataFrame([{

        "breakfast_cost":
            features["breakfast_cost"],

        "lunch_cost":
            features["lunch_cost"],

        "dinner_cost":
            features["dinner_cost"],

        "snack_cost":
            features["snack_cost"],

        "transport_cost":
            features["transport_cost"],

        "academic_cost":
            features["academic_cost"],

        "entertainment_cost":
            features["entertainment_cost"],

        "miscellaneous_cost":
            features["miscellaneous_cost"],

        "grand_total_expenditure":
            total

    }])

    return cluster_df

    # =========================================================
# AI PREDICTION ENDPOINT
# =========================================================

@app.post("/predict")
def predict(request: PredictRequest):

    try:

        logger.info(f"Prediction request: {request.uid}")

        # ==========================================
        # GET DATA FROM FIREBASE
        # ==========================================

        profile = get_profile(request.uid)

        transactions = get_transactions(request.uid)

        if len(transactions) == 0:

            raise HTTPException(
                status_code=404,
                detail="No transactions found."
            )

        # ==========================================
        # FEATURE ENGINEERING
        # ==========================================

        features = build_features(
            profile,
            transactions
        )

        rf_df = build_rf_dataframe(features)

        cluster_df = build_cluster_dataframe(features)

        # ==========================================
        # RANDOM FOREST
        # ==========================================

        logger.debug(rf_model.feature_names_in_)
        logger.debug(rf_df.columns.tolist())

        rf_prediction = rf_model.predict(rf_df)[0]
        rf_probabilities = rf_model.predict_proba(rf_df)[0]
        rf_confidence = round(max(rf_probabilities) * 100)

        spending_class = rf_encoder.inverse_transform(
            [rf_prediction]
        )[0]
        

        # ==========================================
        # MLP
        # ==========================================

        scaled = mlp_scaler.transform(
            rf_df
        )

        future_spending = float(

            mlp_model.predict(

                scaled

            )[0]

        )

        # ==========================================
        # KMEANS
        # ==========================================

        cluster_scaled = kmeans_scaler.transform(
            cluster_df
        )

        cluster = int(

            kmeans_model.predict(
                cluster_scaled
            )[0]

        )

        # ==========================================
        # PERSONA
        # ==========================================

        persona_map = {

            0: {

                "name": "Budget Saver",

                "description":
                "You manage your money carefully and prioritize saving."

            },

            1: {

                "name": "Balanced Spender",

                "description":
                "You maintain a healthy balance between spending and saving."

            },

            2: {

                "name": "Lifestyle Spender",

                "description":
                "You enjoy experiences and may need better spending control."

            }

        }

        persona = persona_map.get(

            cluster,

            {

                "name": "Unknown",

                "description":
                "No persona available."

            }

        )

        # ==========================================
        # ADVICE
        # ==========================================

        advice_map = {

            "Low":
            "Excellent spending discipline. Continue your current habits.",

            "Moderate":
            "Your spending is balanced. Try increasing your savings slightly.",

            "High":
            "Your spending is high. Reduce unnecessary expenses and review your budget."

        }

        advice = advice_map.get(

            spending_class,

            "Keep tracking your expenses."

        )

        # ==========================================
        # HEALTH SCORE
        # ==========================================

        total_expense = (

            features["breakfast_cost"] +
            features["lunch_cost"] +
            features["dinner_cost"] +
            features["snack_cost"] +
            features["transport_cost"] +
            features["academic_cost"] +
            features["entertainment_cost"] +
            features["miscellaneous_cost"]

        )

        pocket_money = max(
            features["pocket_money"],
            1
        )

        ratio = total_expense / pocket_money

        health_score = max(
            0,
            min(
                100,
                round(
                    100 - (ratio * 50)
                )
            )
        )

        # ==========================================
        # RISK
        # ==========================================

        if spending_class == "High":

            risk = "High"

        elif spending_class == "Moderate":

            risk = "Medium"

        else:

            risk = "Low"

        logger.info("Prediction completed successfully")

        # ==========================================
        # RESPONSE
        # ==========================================

        return {

            "spending_class": spending_class,

            "future_spending": round(
                future_spending,
                2
            ),

            "persona": persona["name"],

            "persona_description":
            persona["description"],

            "advice": advice,

            "risk": risk,

            "health_score": health_score,

            "rf_confidence": rf_confidence,

        }

    except HTTPException:
        raise

    except Exception as e:

        logger.exception(e)

        raise HTTPException(

            status_code=500,

            detail=str(e)

        )