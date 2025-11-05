package com.ajudi46.healthplanner.ui

import android.app.Activity
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ajudi46.healthplanner.ui.auth.SignInRoute
import com.ajudi46.healthplanner.ui.dashboard.DashboardRoute
import com.ajudi46.healthplanner.ui.onboarding.OnboardingScreen
import com.ajudi46.healthplanner.ui.theme.HealthPlannerTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.shape.CircleShape
import coil.compose.AsyncImage
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(activity: Activity) {
    HealthPlannerTheme {
        val nav = rememberNavController()
        val menuExpanded = remember { mutableStateOf(false) }
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("Health Planner") },
                    actions = {
                        val user = FirebaseAuth.getInstance().currentUser
                        if (user != null) {
                            val photoUrl = user.photoUrl
                            Box {
                                IconButton(onClick = { menuExpanded.value = true }) {
                                    AsyncImage(
                                        model = photoUrl,
                                        contentDescription = "Profile",
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .padding(2.dp)
                                    )
                                }
                                DropdownMenu(expanded = menuExpanded.value, onDismissRequest = { menuExpanded.value = false }) {
                                    DropdownMenuItem(
                                        text = { Text("Logout") },
                                        onClick = {
                                            menuExpanded.value = false
                                            FirebaseAuth.getInstance().signOut()
                                            // Also sign out Google
                                            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).requestEmail().build()
                                            GoogleSignIn.getClient(activity, gso).signOut()
                                            nav.navigate("signin") { popUpTo("signin") { inclusive = true } }
                                        }
                                    )
                                }
                            }
                        }
                    }
                )
            }
        ) { inner ->
            NavHost(
                navController = nav,
                startDestination = "signin",
                modifier = Modifier.padding(inner)
            ) {
                composable("signin") {
                    SignInRoute(
                        activity = activity,
                        onSignedIn = {
                            val uid = FirebaseAuth.getInstance().currentUser?.uid
                            if (uid == null) {
                                nav.navigate("signin") { popUpTo("signin") { inclusive = true } }
                                return@SignInRoute
                            }
                            Firebase.firestore.collection("profiles").document(uid).get()
                                .addOnSuccessListener { doc ->
                                    val hasProfile = doc.exists() && doc.getDouble("weightKg") != null && doc.getLong("heightCm") != null
                                    if (hasProfile) {
                                        nav.navigate("dashboard") { popUpTo("signin") { inclusive = true } }
                                    } else {
                                        nav.navigate("onboarding") { popUpTo("signin") { inclusive = true } }
                                    }
                                }
                                .addOnFailureListener {
                                    nav.navigate("onboarding") { popUpTo("signin") { inclusive = true } }
                                }
                        }
                    )
                }
                composable("onboarding") {
                    OnboardingScreen(onSave = { weightKg, heightCm ->
                        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@OnboardingScreen
                        val data = hashMapOf(
                            "weightKg" to weightKg,
                            "heightCm" to heightCm
                        )
                        Firebase.firestore.collection("profiles").document(uid).set(data)
                            .addOnSuccessListener { nav.navigate("dashboard") { popUpTo("signin") { inclusive = true } } }
                            .addOnFailureListener { e ->
                                Log.e("Firestore", "Profile save failed", e)
                                Toast.makeText(activity, "Save failed: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                    })
                }
                composable("dashboard") {
                    DashboardRoute(onGoToOnboarding = { nav.navigate("onboarding") })
                }
            }
        }
    }
}


