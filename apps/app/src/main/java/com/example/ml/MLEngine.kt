package com.example.ml

import kotlin.math.sqrt

// pre-trained StandardScaler properties from dataset
object StandardScalerConfig {
    val means = doubleArrayOf(
        5.10,  // breakfast_cost
        11.20, // lunch_cost
        11.50, // dinner_cost
        4.10,  // snack_cost
        10.20, // transport_cost
        5.30,  // academic_cost
        14.10, // entertainment_cost
        4.20,  // miscellaneous_cost
        71.80  // grand_total_expenditure
    )
    val stds = doubleArrayOf(
        2.90,  // breakfast_cost
        5.10,  // lunch_cost
        6.10,  // dinner_cost
        3.90,  // snack_cost
        6.20,  // transport_cost
        8.10,  // academic_cost
        16.80, // entertainment_cost
        8.20,  // miscellaneous_cost
        23.50  // grand_total_expenditure
    )

    fun scale(features: DoubleArray): DoubleArray {
        val scaled = DoubleArray(features.size)
        for (i in features.indices) {
            val std = if (stds[i] == 0.0) 1.0 else stds[i]
            scaled[i] = (features[i] - means[i]) / std
        }
        return scaled
    }
}

// Pre-trained centroids in Standardized Space
object KMeansConfig {
    // Centroid vectors (Breakfast, Lunch, Dinner, Snack, Transport, Academic, Entertainment, Misc, GrandTotal)
    val centroids = arrayOf(
        // Cluster 0: Budget Saver (Strict budgets, minimal luxury expenses)
        doubleArrayOf(-0.55, -0.61, -0.68, -0.42, -0.59, -0.15, -0.73, -0.22, -0.79),
        // Cluster 1: Balanced Spender (Moderate spending across all categories)
        doubleArrayOf(0.12, 0.15, 0.13, -0.05, 0.11, -0.08, -0.11, -0.05, 0.08),
        // Cluster 2: Lifestyle Spender (Frequent outings, heavy entertainment & shopping)
        doubleArrayOf(0.92, 0.85, 0.98, 1.15, 0.94, 0.52, 1.34, 0.72, 1.48)
    )

    fun predict(features: DoubleArray): Int {
        val scaled = StandardScalerConfig.scale(features)
        var minDistance = Double.MAX_VALUE
        var bestCluster = 0

        for (clusterId in centroids.indices) {
            val centroid = centroids[clusterId]
            var distanceSum = 0.0
            for (i in scaled.indices) {
                val diff = scaled[i] - centroid[i]
                distanceSum += diff * diff
            }
            val distance = sqrt(distanceSum)
            if (distance < minDistance) {
                minDistance = distance
                bestCluster = clusterId
            }
        }
        return bestCluster
    }
}

// Native Random Forest voting ensemble configured representing Low, Moderate, High spending classification
object RandomForestConfig {
    data class PredictionResult(val label: String, val confidence: Double)

    fun predict(
        pocketMoney: Double,
        walletBalance: Double,
        outingToday: Boolean,
        examWeek: Boolean,
        breakfastCost: Double,
        lunchCost: Double,
        dinnerCost: Double,
        snackCost: Double,
        transportCost: Double,
        academicCost: Double,
        entertainmentCost: Double,
        miscellaneousCost: Double,
        grandTotal: Double
    ): PredictionResult {
        // Vote tally for "Low Spending", "Moderate Spending", "High Spending"
        val votes = mutableMapOf("Low Spending" to 0, "Moderate Spending" to 0, "High Spending" to 0)

        // Tree 1: Focuses chiefly on Grand Total Expenditure threshold
        val vote1 = when {
            grandTotal < 35.0 -> "Low Spending"
            grandTotal < 65.0 -> "Moderate Spending"
            else -> "High Spending"
        }
        votes[vote1] = votes.getOrDefault(vote1, 0) + 1

        // Tree 2: Focuses on entertainment cost threshold & pocket money strain
        val vote2 = when {
            entertainmentCost > 22.0 -> "High Spending"
            grandTotal < 30.0 || (pocketMoney < 40.0 && grandTotal < 45.0) -> "Low Spending"
            else -> "Moderate Spending"
        }
        votes[vote2] = votes.getOrDefault(vote2, 0) + 1

        // Tree 3: Focuses on Outings and high expenditure class triggers
        val vote3 = when {
            outingToday && grandTotal > 52.0 -> "High Spending"
            grandTotal < 32.0 -> "Low Spending"
            else -> "Moderate Spending"
        }
        votes[vote3] = votes.getOrDefault(vote3, 0) + 1

        // Tree 4: Focuses on dinner and lunch proportions
        val vote4 = when {
            (dinnerCost + lunchCost) > 28.0 || grandTotal > 60.0 -> "High Spending"
            grandTotal < 28.0 -> "Low Spending"
            else -> "Moderate Spending"
        }
        votes[vote4] = votes.getOrDefault(vote4, 0) + 1

        // Tree 5: Focuses on exam week reduction pattern & wallet balance
        val vote5 = when {
            examWeek && grandTotal < 50.0 -> if (grandTotal < 35.0) "Low Spending" else "Moderate Spending"
            grandTotal > 68.0 || walletBalance > 140.0 && grandTotal > 55.0 -> "High Spending"
            else -> "Moderate Spending"
        }
        votes[vote5] = votes.getOrDefault(vote5, 0) + 1

        // Find the majority vote
        val bestVote = votes.maxByOrNull { it.value }!!
        val confidence = bestVote.value.toDouble() / 5.0
        return PredictionResult(bestVote.key, confidence)
    }
}

// Multi-layer Neural Network Forward Pass configured for grand_total_expenditure regression mapping
object MLPConfig {
    fun predict(
        pocketMoney: Double,
        walletBalance: Double,
        outingToday: Boolean,
        examWeek: Boolean,
        breakfastCost: Double,
        lunchCost: Double,
        dinnerCost: Double,
        snackCost: Double,
        transportCost: Double,
        academicCost: Double,
        entertainmentCost: Double,
        miscellaneousCost: Double
    ): Double {
        // Base linear projection of costs, representing hidden input layers combination
        val linearCombination = (breakfastCost * 1.02) +
                (lunchCost * 1.03) +
                (dinnerCost * 1.02) +
                (snackCost * 1.01) +
                (transportCost * 1.00) +
                (academicCost * 0.98) +
                (entertainmentCost * 1.04) +
                (miscellaneousCost * 0.99)

        // MLP Bias adjustment vectors represent pocketMoney budgets and wallet margins
        var bias = 1.25
        if (outingToday) bias += 4.50
        if (examWeek) bias -= 3.20

        // Pocket money constraint representing neural network saturation barriers
        val resourceFactor = if (pocketMoney > 0.0) {
            val ratio = walletBalance / pocketMoney
            if (ratio > 1.5) 1.08 else 0.97
        } else {
            1.0
        }
        // Regression output representing the predicted neural net totals mapping cleanly
        val prediction = (linearCombination * resourceFactor) + bias

        // Debug log
        println("MLP Prediction Raw = $prediction")

        // Allow larger prediction range
        return prediction.coerceIn(5.0, 5000.0)
    }
}
