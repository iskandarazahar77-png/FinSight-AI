package com.example.firebase

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirestoreManager {

    private val db = FirebaseFirestore.getInstance()


    // =========================
    // SAVE TRANSACTION
    // =========================
    suspend fun saveTransaction(
        uid: String,
        transaction: Map<String, Any>
    ) {

        Log.d(
            "FIRESTORE",
            "Saving transaction for UID: $uid"
        )

        db.collection("users")
            .document(uid)
            .collection("transactions")
            .add(transaction)
            .await()

        Log.d(
            "FIRESTORE",
            "Transaction saved successfully"
        )
    }


    // =========================
    // SAVE ONBOARDING PROFILE
    // =========================
    suspend fun saveUserProfile(
        uid: String,
        profile: UserProfile
    ) {

        db.collection("users")
            .document(uid)
            .collection("profile")
            .document("info")
            .set(profile)
            .await()


        Log.d(
            "FIRESTORE",
            "User profile saved"
        )
    }


    // =========================
    // CHECK ONBOARDING STATUS
    // =========================
    suspend fun hasCompletedOnboarding(
        uid: String
    ): Boolean {

        val snapshot = db
            .collection("users")
            .document(uid)
            .collection("profile")
            .document("info")
            .get()
            .await()


        return snapshot.exists()
    }
}