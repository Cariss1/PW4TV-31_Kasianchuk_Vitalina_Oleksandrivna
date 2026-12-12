package ua.kpi.biogasmonitor.pw4.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ua.kpi.biogasmonitor.pw4.model.BiogasUnit
import ua.kpi.biogasmonitor.pw4.viewmodel.BiogasListViewModel

@Composable
fun Pz15FilterSortScreen(viewModel: BiogasListViewModel = viewModel()) {
    var selectedUnit by remember { mutableStateOf<BiogasUnit?>(null) }
    val list = viewModel.filteredUnits

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            "ПЗ № 15: Пошук, фільтрація та сортування (ViewModel)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // Поле пошуку за назвою
        OutlinedTextField(
            value = viewModel.searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            label = { Text("Пошук установки за назвою чи сировиною") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Рівень 1 фільтрації: режим ферментації
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("Всі" to null, "Термофільний" to "Термофільний", "Мезофільний" to "Мезофільний")
                .forEach { (label, value) ->
                    FilterChip(
                        selected = viewModel.filterFermentationType == value,
                        onClick = { viewModel.updateFilterType(value) },
                        label = { Text(label) }
                    )
                }
        }

        // Рівень 2 фільтрації: статус роботи
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("Усі статуси" to null, "Активна" to "Активна", "Обслуговування" to "Обслуговування")
                .forEach { (label, value) ->
                    FilterChip(
                        selected = viewModel.filterStatus == value,
                        onClick = { viewModel.updateFilterStatus(value) },
                        label = { Text(label) }
                    )
                }
        }

        // Сортування за критеріями
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "Вихід (м³)" to "Yield",
                "Метан (%)" to "Methane",
                "Назва" to "Name",
                "Режим" to "Type",
                "Дата" to "Date"
            ).forEach { (label, key) ->
                Button(
                    onClick = { viewModel.updateSortBy(key) },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    colors = if (viewModel.sortBy == key)
                        ButtonDefaults.buttonColors()
                    else
                        ButtonDefaults.outlinedButtonColors()
                ) {
                    Text(label, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        if (list.isEmpty()) {
            Text(
                "За вказаними критеріями біогазових установок не знайдено.",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 12.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(list, key = { it.id }) { unit ->
                    val isSelected = selectedUnit?.id == unit.id
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedUnit = if (isSelected) null else unit },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFFDCEEFB) else MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(unit.name, fontWeight = FontWeight.Bold)
                            Text("Режим: ${unit.fermentationType} • Статус: ${unit.status}")
                            Text("Вихід біогазу: ${unit.dailyBiogasM3} м³/добу • CH₄: ${unit.methanePercent}% • T: ${unit.temperatureC} °C")
                            Text("Оновлено: ${unit.lastUpdate}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        selectedUnit?.let { sel ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(Modifier.padding(10.dp)) {
                    Text("Обрана установка: ${sel.name}", fontWeight = FontWeight.Bold)
                    Text(sel.description, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}