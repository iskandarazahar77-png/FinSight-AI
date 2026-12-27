# =========================================================
# STUDENT EXPENDITURE ANALYSIS
# =========================================================

# =========================================================
# 1. IMPORT LIBRARIES
# =========================================================

import pandas as pd
import numpy as np
import matplotlib.pyplot as plt

from sklearn.preprocessing import StandardScaler
from sklearn.cluster import KMeans



# =========================================================
# 2. READ DATASET
# =========================================================

# df = pd.read_excel("student_expenditure_synthetic_dataset_5000.xlsx")

import pandas as pd 
df = pd.read_csv("data/student_expenditure_synthetic_dataset_5000.csv") 

print("===================================")
print("FIRST 5 ROWS")
print("===================================")
print(df.head())




# =========================================================
# 3. DATE PROCESSING
# =========================================================

df['date'] = pd.to_datetime(df['date'])

df['month'] = df['date'].dt.month




# =========================================================
# 4. MONTHLY DESCRIPTIVE STATISTICS
# =========================================================

monthly_stats = df.groupby('month')[
    'grand_total_expenditure'
].agg([
    'mean',
    'median',
    'min',
    'max',
    'std'
])

print("\n===================================")
print("MONTHLY DESCRIPTIVE STATISTICS")
print("===================================")

print(monthly_stats)




# =========================================================
# 5. VISUALIZATION OF MONTHLY MEAN EXPENDITURE
# =========================================================

monthly_mean = df.groupby('month')[
    'grand_total_expenditure'
].mean()

plt.figure(figsize=(10,6))

plt.plot(
    monthly_mean.index,
    monthly_mean.values,
    marker='o'
)

plt.title("Average Monthly Expenditure")

plt.xlabel("Month")

plt.ylabel("Average Expenditure")

plt.xticks(range(1,13))

plt.grid(True)

plt.show()




# =========================================================
# 6. DISTRIBUTION ANALYSIS
# =========================================================

plt.figure(figsize=(10,6))

plt.hist(
    df['grand_total_expenditure'],
    bins=30
)

plt.title("Distribution of Grand Total Expenditure")

plt.xlabel("Grand Total Expenditure")

plt.ylabel("Frequency")

plt.show()




# =========================================================
# 7. BOXPLOT ANALYSIS BY MONTH
# =========================================================

monthly_data = []

for m in range(1,13):
    monthly_data.append(
        df[df['month'] == m]['grand_total_expenditure']
    )

plt.figure(figsize=(12,6))

plt.boxplot(monthly_data)

plt.title("Monthly Expenditure Distribution")

plt.xlabel("Month")

plt.ylabel("Grand Total Expenditure")

plt.xticks(range(1,13))

plt.show()




# =========================================================
# 8. K-MEANS CLUSTERING
# =========================================================

# Features for clustering

cluster_features = [

    'breakfast_cost',
    'lunch_cost',
    'dinner_cost',
    'snack_cost',
    'transport_cost',
    'academic_cost',
    'entertainment_cost',
    'miscellaneous_cost',
    'grand_total_expenditure'

]

X = df[cluster_features]



# =========================================================
# 9. NORMALIZATION
# =========================================================

scaler = StandardScaler()

X_scaled = scaler.fit_transform(X)




# =========================================================
# 10. APPLY K-MEANS
# =========================================================

kmeans = KMeans(
    n_clusters=3,
    random_state=42
)

clusters = kmeans.fit_predict(X_scaled)
import joblib

joblib.dump(
    kmeans,
    "models/kmeans_model.pkl"
)

joblib.dump(
    scaler,
    "models/kmeans_scaler.pkl"
)

print("\nKMeans Model Saved")

df['cluster'] = clusters

print("\n===================================")
print("CLUSTER COUNTS")
print("===================================")

print(df['cluster'].value_counts())




# =========================================================
# 11. CLUSTER MEAN ANALYSIS
# =========================================================

cluster_summary = df.groupby('cluster')[
    cluster_features
].mean()

print("\n===================================")
print("CLUSTER SUMMARY")
print("===================================")

print(cluster_summary)




# =========================================================
# 12. SCATTER PLOT OF CLUSTERS
# =========================================================

plt.figure(figsize=(10,6))

for cluster_id in range(3):

    cluster_data = df[df['cluster'] == cluster_id]

    plt.scatter(
        cluster_data['entertainment_cost'],
        cluster_data['grand_total_expenditure'],
        label=f'Cluster {cluster_id}'
    )

plt.title("K-Means Clustering")

plt.xlabel("Entertainment Cost")

plt.ylabel("Grand Total Expenditure")

plt.legend()

plt.show()




# =========================================================
# 13. RADAR CHART FOR CLUSTER COMPARISON
# =========================================================

# Radar chart features

radar_features = [

    'breakfast_cost',
    'lunch_cost',
    'dinner_cost',
    'transport_cost',
    'academic_cost',
    'entertainment_cost',
    'miscellaneous_cost'

]

# Calculate cluster averages

radar_data = df.groupby('cluster')[
    radar_features
].mean()

# Number of variables

num_vars = len(radar_features)

# Create angles

angles = np.linspace(
    0,
    2 * np.pi,
    num_vars,
    endpoint=False
).tolist()

# Complete loop

angles += angles[:1]

# Create figure

fig, ax = plt.subplots(
    figsize=(8,8),
    subplot_kw=dict(polar=True)
)

# Plot each cluster

for cluster_id in radar_data.index:

    values = radar_data.loc[cluster_id].tolist()

    values += values[:1]

    ax.plot(
        angles,
        values,
        linewidth=2,
        label=f'Cluster {cluster_id}'
    )

    ax.fill(
        angles,
        values,
        alpha=0.1
    )

# Labels

ax.set_xticks(angles[:-1])

ax.set_xticklabels(radar_features)

plt.title("Radar Chart of 3 Expenditure Clusters")

plt.legend(
    loc='upper right',
    bbox_to_anchor=(1.3, 1.1)
)

plt.show()




# =========================================================
# 14. OPTIONAL CLUSTER INTERPRETATION
# =========================================================

print("\n===================================")
print("CLUSTER INTERPRETATION")
print("===================================")

for cluster_id in radar_data.index:

    avg_total = radar_data.loc[cluster_id].mean()

    print(f"\nCluster {cluster_id}")

    if avg_total < 8:
        print("Low Spending Group")

    elif avg_total < 15:
        print("Moderate Spending Group")

    else:
        print("High Spending Group")

        print("\n===================================")
print("NEW USER PERSONA")
print("===================================")

new_user = pd.DataFrame({

    'breakfast_cost': [5],
    'lunch_cost': [10],
    'dinner_cost': [12],
    'snack_cost': [3],
    'transport_cost': [5],
    'academic_cost': [4],
    'entertainment_cost': [8],
    'miscellaneous_cost': [2],
    'grand_total_expenditure': [49]

})

new_user_scaled = scaler.transform(new_user)

cluster_id = kmeans.predict(
    new_user_scaled
)[0]

persona_map = {
    0: "Budget Saver",
    1: "Balanced Spender",
    2: "Lifestyle Spender"
}

print(
    "Persona:",
    persona_map.get(cluster_id, "Unknown")
)

# =========================================================
# END
# =========================================================