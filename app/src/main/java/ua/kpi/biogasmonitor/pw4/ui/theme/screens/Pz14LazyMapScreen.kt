package ua.kpi.biogasmonitor.pw4.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ua.kpi.biogasmonitor.pw4.model.BiogasSampleData
import ua.kpi.biogasmonitor.pw4.model.BiogasUnit

@Composable
fun Pz14LazyMapScreen() {
    var level by remember { mutableStateOf(PzLevel.ADVANCED) }
    val units = remember { BiogasSampleData.units }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            "ПЗ № 14: LazyColumn, Card та інтерактивна схема",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PzLevel.entries.forEach { item ->
                FilterChip(
                    selected = level == item,
                    onClick = { level = item },
                    label = { Text(item.title, maxLines = 1) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        when (level) {
            PzLevel.BASIC -> Pz14BasicList(units)
            PzLevel.MEDIUM -> Pz14MediumCards(units)
            PzLevel.ADVANCED -> Pz14AdvancedSplitMap(units)
        }
    }
}

@Composable
private fun Pz14BasicList(units: List<BiogasUnit>) {
    Text("Список біогазових установок (LazyColumn):", fontWeight = FontWeight.Bold)
    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items(units, key = { it.id }) { unit ->
            Text(
                text = "${unit.name} — ${unit.fermentationType}",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            )
            HorizontalDivider()
        }
    }
}

@Composable
private fun Pz14MediumCards(units: List<BiogasUnit>) {
    var selectedUnit by remember { mutableStateOf<BiogasUnit?>(null) }

    if (selectedUnit == null) {
        Text("Інтерактивні картки установок (натисніть для деталей):", fontWeight = FontWeight.Bold)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(units, key = { it.id }) { unit ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedUnit = unit },
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(unit.name, fontWeight = FontWeight.Bold)
                        Text("Режим: ${unit.fermentationType} • Вихід: ${unit.dailyBiogasM3} м³/добу")
                        Text(unit.description, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    } else {
        val u = selectedUnit!!
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Детальна інформація про установку", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Назва: ${u.name}", fontWeight = FontWeight.Bold)
                Text("Тип ферментації: ${u.fermentationType}")
                Text("Опис: ${u.description}")
                Text("Добовий вихід біогазу: ${u.dailyBiogasM3} м³/добу")
                Text("Концентрація CH₄: ${u.methanePercent} %")
                Text("Температура реактора: ${u.temperatureC} °C")
                Text("Координати: ${u.latitude}, ${u.longitude}")
                Button(onClick = { selectedUnit = null }) {
                    Text("Назад до списку")
                }
            }
        }
    }
}

@Composable
private fun Pz14AdvancedSplitMap(units: List<BiogasUnit>) {
    var selectedUnit by remember { mutableStateOf<BiogasUnit?>(units.first()) }

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Ліва частина: LazyColumn із картками
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(units, key = { it.id }) { unit ->
                val isSelected = unit.id == selectedUnit?.id
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedUnit = unit },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color(0xFFD1E8FF) else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(Modifier.padding(10.dp)) {
                        Text(unit.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text(unit.fermentationType, style = MaterialTheme.typography.bodySmall)
                        Text("${unit.dailyBiogasM3} м³/добу", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // Права частина: інтерактивна карта-схема маркерів
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(Color(0xFFF3F6F9), shape = MaterialTheme.shapes.medium)
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Мапа об'єктів (маркери)", fontWeight = FontWeight.Bold)
            units.forEach { unit ->
                val isSelected = unit.id == selectedUnit?.id
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedUnit = unit },
                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White,
                    shape = MaterialTheme.shapes.small,
                    shadowElevation = 2.dp
                ) {
                    Column(Modifier.padding(8.dp)) {
                        Text(
                            text = "📍 ${unit.name}",
                            color = if (isSelected) Color.White else Color.Black,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "${unit.latitude}, ${unit.longitude}",
                            color = if (isSelected) Color.White.copy(alpha = 0.9f) else Color.Gray,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            selectedUnit?.let { sel ->
                HorizontalDivider()
                Text(
                    text = "Вибрано: ${sel.name} (${sel.methanePercent}% CH₄)",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}