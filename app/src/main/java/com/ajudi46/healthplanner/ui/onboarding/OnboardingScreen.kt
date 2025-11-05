package com.ajudi46.healthplanner.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun OnboardingScreen(
    onSave: (weightKg: Double, heightCm: Int) -> Unit
) {
    val weight = remember { mutableStateOf("") }
    val height = remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Tell us about you", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(value = weight.value, onValueChange = { weight.value = it }, label = { Text("Current weight (kg)") })
        OutlinedTextField(value = height.value, onValueChange = { height.value = it }, label = { Text("Height (cm)") })
        Button(
            enabled = weight.value.isNotBlank() && height.value.isNotBlank(),
            onClick = { onSave(weight.value.toDouble(), height.value.toInt()) }
        ) { Text("Save") }
    }
}


