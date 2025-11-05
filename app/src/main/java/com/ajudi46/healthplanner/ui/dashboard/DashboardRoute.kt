package com.ajudi46.healthplanner.ui.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

@Composable
fun DashboardRoute(onGoToOnboarding: () -> Unit) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid
    val weight = remember { mutableStateOf<Double?>(null) }
    val height = remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(uid) {
        if (uid != null) {
            Firebase.firestore.collection("profiles").document(uid).get()
                .addOnSuccessListener { doc ->
                    weight.value = doc.getDouble("weightKg")
                    height.value = doc.getLong("heightCm")?.toInt()
                }
        }
    }

    DashboardScreen(
        weightKg = (weight.value ?: 0.0),
        heightCm = (height.value ?: 0),
        onGoToOnboarding = onGoToOnboarding
    )
}


