package ua.kpi.biogasmonitor.pw4.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import ua.kpi.biogasmonitor.pw4.model.BiogasSampleData
import ua.kpi.biogasmonitor.pw4.model.BiogasUnit

class BiogasListViewModel : ViewModel() {
    private val _units = mutableStateListOf<BiogasUnit>().apply {
        addAll(BiogasSampleData.units)
    }

    var searchQuery by mutableStateOf("")
        private set

    var filterFermentationType by mutableStateOf<String?>(null) // null = Всі
        private set

    var filterStatus by mutableStateOf<String?>(null) // null = Всі статуси
        private set

    var sortBy by mutableStateOf("Yield") // Name, Type, Yield, Methane, Date
        private set

    val filteredUnits: List<BiogasUnit>
        get() {
            var result = _units.toList()

            // Фільтр за режимом ферментації (Мезофільний / Термофільний)
            filterFermentationType?.let { type ->
                result = result.filter { it.fermentationType.equals(type, ignoreCase = true) }
            }

            // Фільтр за статусом роботи (Активна / Обслуговування)
            filterStatus?.let { st ->
                result = result.filter { it.status.equals(st, ignoreCase = true) }
            }

            // Пошук за назвою або описом
            if (searchQuery.isNotBlank()) {
                result = result.filter {
                    it.name.contains(searchQuery, ignoreCase = true) ||
                            it.description.contains(searchQuery, ignoreCase = true)
                }
            }

            // Сортування за обраним критерієм
            result = when (sortBy) {
                "Name" -> result.sortedBy { it.name }
                "Type" -> result.sortedBy { it.fermentationType }
                "Yield" -> result.sortedByDescending { it.dailyBiogasM3 }
                "Methane" -> result.sortedByDescending { it.methanePercent }
                "Date" -> result.sortedByDescending { it.lastUpdate }
                else -> result
            }
            return result
        }

    fun updateSearchQuery(query: String) {
        searchQuery = query
    }

    fun updateFilterType(type: String?) {
        filterFermentationType = type
    }

    fun updateFilterStatus(status: String?) {
        filterStatus = status
    }

    fun updateSortBy(criteria: String) {
        sortBy = criteria
    }
}