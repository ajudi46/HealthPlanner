package com.ajudi46.healthplanner.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.pow

@Composable
fun DashboardScreen(
    weightKg: Double,
    heightCm: Int,
    onGoToOnboarding: () -> Unit
) {
    val bmi = bmiOf(weightKg, heightCm)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors()) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Your profile", style = MaterialTheme.typography.titleLarge)
                Text("Weight: ${"%.1f".format(weightKg)} kg", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Height: $heightCm cm", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(
                Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text("BMI", style = MaterialTheme.typography.titleLarge)
                Text(
                    String.format("%.1f", bmi),
                    style = MaterialTheme.typography.displaySmall
                )
                Text(
                    "This is sample data. You can update during onboarding.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(onClick = onGoToOnboarding) { Text("Go to onboarding") }
            }
        }
    }
}

private fun bmiOf(weightKg: Double, heightCm: Int): Double {
    val h = heightCm / 100.0
    return weightKg / h.pow(2.0)
}


