package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

data class SurveyData(
    val pocketMoney: Double,
    val dailySpending: Double,
    val eatOutside: String,
    val entertainment: Double,
    val transport: String,
    val savingRate: Int
)

@Composable
fun OnboardingScreen(onSubmit: (SurveyData) -> Unit) {
    var pocketMoney by remember { mutableStateOf("") }
    var dailySpending by remember { mutableStateOf("") }
    var entertainment by remember { mutableStateOf("") }
    var eatOutside by remember { mutableStateOf("1-3 times/week") }
    var transport by remember { mutableStateOf("Public Transport") }
    var savingRate by remember { mutableStateOf(10) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(Modifier.height(40.dp))

        Text(
            text = "Welcome to FinSight AI",
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
            color = Primary
        )

        Text(
            text = "Let's build your financial profile.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary
        )

        Spacer(Modifier.height(32.dp))

        PremiumCard {
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                OutlinedTextField(
                    value = pocketMoney,
                    onValueChange = { pocketMoney = it },
                    label = { Text("Monthly Pocket Money (RM)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = dailySpending,
                    onValueChange = { dailySpending = it },
                    label = { Text("Average Daily Spending (RM)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = entertainment,
                    onValueChange = { entertainment = it },
                    label = { Text("Monthly Entertainment (RM)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Text("How often do you eat outside?", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
        
        PremiumCard(elevation = 1.dp) {
            Column {
                listOf("Rarely", "1-3 times/week", "4-6 times/week", "Everyday").forEach { option ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = eatOutside == option, onClick = { eatOutside = option }, colors = RadioButtonDefaults.colors(selectedColor = Primary))
                        Text(option, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Text("Saving Percentage: $savingRate%", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
        Slider(
            value = savingRate.toFloat(),
            onValueChange = { savingRate = it.toInt() },
            valueRange = 0f..50f,
            colors = SliderDefaults.colors(thumbColor = Primary, activeTrackColor = Primary)
        )

        Spacer(Modifier.height(40.dp))

        Button(
            onClick = {
                val data = SurveyData(
                    pocketMoney = pocketMoney.toDoubleOrNull() ?: 0.0,
                    dailySpending = dailySpending.toDoubleOrNull() ?: 0.0,
                    eatOutside = eatOutside,
                    entertainment = entertainment.toDoubleOrNull() ?: 0.0,
                    transport = transport,
                    savingRate = savingRate
                )
                onSubmit(data)
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Primary)
        ) {
            Text("Generate My AI Profile", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        Spacer(Modifier.height(40.dp))
    }
}
