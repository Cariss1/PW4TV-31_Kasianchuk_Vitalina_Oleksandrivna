package ua.kpi.biogasmonitor.pw4.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlin.random.Random

enum class PzLevel(val title: String) {
    BASIC("Базовий рівень"),
    MEDIUM("Середній рівень"),
    ADVANCED("Просунутий рівень")
}

// Холодний потік датчика виходу біогазу (м³/год)
fun getBiogasSensorColdFlow(): Flow<Float> = flow {
    while (true) {
        delay(1000)
        val yieldM3h = 15f + Random.nextFloat() * 35f // від 15 до 50 м³/год
        emit(yieldM3h)
    }
}

// Гарячий потік датчика витрати газу (SharedFlow) із вбудованим перезапуском при збої
fun getBiogasHotFlow(onRetry: (Int, Throwable) -> Unit = { _, _ -> }): Flow<Float> = flow {
    var tick = 0
    while (true) {
        delay(1000)
        tick++
        if (tick % 8 == 0) {
            throw IllegalStateException("Короткочасний збій витратоміра ДВ-1")
        }
        emit(20f + Random.nextFloat() * 30f)
    }
}
    .retryWhen { cause, attempt ->
        onRetry(attempt.toInt() + 1, cause)
        delay(1000)
        true
    }
    .shareIn(
        scope = CoroutineScope(Dispatchers.Default),
        started = SharingStarted.Lazily,
        replay = 1
    )

// Гарячий потік прогнозної моделі метантенка (SharedFlow)
fun getBiogasForecastHotFlow(): Flow<Float> = flow {
    while (true) {
        delay(1500)
        emit(18f + Random.nextFloat() * 25f)
    }
}.shareIn(
    scope = CoroutineScope(Dispatchers.Default),
    started = SharingStarted.Lazily,
    replay = 1
)

@Composable
fun Pz13FlowScreen() {
    var level by remember { mutableStateOf(PzLevel.ADVANCED) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "ПЗ № 13: Coroutines та Flow (Біогазова установка)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // Перемикач рівнів складності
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
            PzLevel.BASIC -> Pz13BasicSection()
            PzLevel.MEDIUM -> Pz13MediumSection()
            PzLevel.ADVANCED -> Pz13AdvancedSection()
        }
    }
}

@Composable
private fun Pz13BasicSection() {
    var biogasYield by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        getBiogasSensorColdFlow().collect { value ->
            biogasYield = value
        }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Базовий рівень: Холодний Flow датчика метантенка", fontWeight = FontWeight.Bold)
            Text("Поточний вихід біогазу: ${"%.2f".format(biogasYield)} м³/год")
            Text("Джерело: холодний потік flow { emit(...) } з інтервалом 1 с")
        }
    }
}

@Composable
private fun Pz13MediumSection() {
    var pureMethane by remember { mutableFloatStateOf(0f) }
    var status by remember { mutableStateOf("Очікування даних з реактора...") }
    val flowSource = remember { getBiogasSensorColdFlow() }

    LaunchedEffect(Unit) {
        flowSource
            .map { rawBiogas -> rawBiogas * 0.63f } // Розрахунок чистого метану CH4 (63%)
            .filter { ch4 -> ch4 > 10f }             // Відсіювання малих значень < 10 м³/год
            .catch { e -> status = "Помилка потоку: ${e.message}" }
            .collect { ch4 ->
                pureMethane = ch4
                status = "Дані трансформовано (map + filter) успішно"
            }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Середній рівень: Трансформація та фільтрація Flow", fontWeight = FontWeight.Bold)
            Text("Вихід чистого метану (CH₄, 63%): ${"%.2f".format(pureMethane)} м³/год")
            Text("Статус: $status")
        }
    }
}

@Composable
private fun Pz13AdvancedSection() {
    var sensorYield by remember { mutableFloatStateOf(0f) }
    var forecastYield by remember { mutableFloatStateOf(0f) }
    var totalComplexYield by remember { mutableFloatStateOf(0f) }
    var retryCount by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("Підключення до гарячих потоків...") }

    val sensorFlow = remember {
        getBiogasHotFlow { attempt, cause ->
            retryCount = attempt
            status = "Збій (${cause.message}). Повтор #$retryCount через 1 с..."
        }
    }
    val forecastFlow = remember { getBiogasForecastHotFlow() }

    LaunchedEffect(Unit) {
        combine(sensorFlow, forecastFlow) { sensor, forecast ->
            sensor to forecast
        }.collect { (sensor, forecast) ->
            sensorYield = sensor
            forecastYield = forecast
            totalComplexYield = sensor + forecast
            status = "Гарячі потоки SharedFlow об'єднано через combine"
        }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Просунутий рівень: Combine гарячих потоків + RetryWhen", fontWeight = FontWeight.Bold)
            Text("Датчик реактора МТ-1: ${"%.2f".format(sensorYield)} м³/год")
            Text("Прогнозна модель МТ-2: ${"%.2f".format(forecastYield)} м³/год")
            Text(
                "Сумарний виробіток комплексу: ${"%.2f".format(totalComplexYield)} м³/год",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text("Кількість автовідновлень (retryWhen): $retryCount")
            Text("Статус: $status")
        }
    }
}