package ua.kpi.biogasmonitor.pw4.model

import java.time.LocalDate

// Модель біогазової установки (метантенка) для ПЗ 14, 15, 16
data class BiogasUnit(
    val id: Int,
    val name: String,                // Наприклад: "Метантенк МТ-1 (Київ)"
    val fermentationType: String,    // "Мезофільний" або "Термофільний"
    val description: String,         // Короткий опис процесу та сировини
    val latitude: Double,            // Географічна широта
    val longitude: Double,           // Географічна довгота
    val dailyBiogasM3: Double,       // Добовий вихід біогазу (м³/добу)
    val methanePercent: Double,      // Вміст метану CH4 (%)
    val temperatureC: Double,        // Робоча температура (°C)
    val status: String,              // "Активна" або "Обслуговування"
    val lastUpdate: LocalDate        // Дата останнього оновлення телеметрії
)

// Тестовий набір біогазових установок по Україні для ПЗ 14–16
object BiogasSampleData {
    val units = listOf(
        BiogasUnit(
            id = 1,
            name = "Метантенк МТ-1 (Київ-Північ)",
            fermentationType = "Термофільний",
            description = "Переробка органічних відходів агрокомплексу, 54 °C",
            latitude = 50.4862,
            longitude = 30.4912,
            dailyBiogasM3 = 520.0,
            methanePercent = 64.5,
            temperatureC = 54.2,
            status = "Активна",
            lastUpdate = LocalDate.of(2026, 12, 12)
        ),
        BiogasUnit(
            id = 2,
            name = "БГУ-2 «Оболонь-Біо»",
            fermentationType = "Мезофільний",
            description = "Когенерація електроенергії та тепла з силосу",
            latitude = 50.5015,
            longitude = 30.5085,
            dailyBiogasM3 = 380.0,
            methanePercent = 60.8,
            temperatureC = 38.5,
            status = "Активна",
            lastUpdate = LocalDate.of(2026, 12, 11)
        ),
        BiogasUnit(
            id = 3,
            name = "Реактор РБ-3 (Бортничі)",
            fermentationType = "Термофільний",
            description = "Анаеробне зброджування мулового осаду",
            latitude = 50.3915,
            longitude = 30.6780,
            dailyBiogasM3 = 690.0,
            methanePercent = 66.2,
            temperatureC = 55.0,
            status = "Активна",
            lastUpdate = LocalDate.of(2026, 12, 12)
        ),
        BiogasUnit(
            id = 4,
            name = "Біокомплекс БК-4 (Вишгород)",
            fermentationType = "Мезофільний",
            description = "Біометановий модуль очищення газу",
            latitude = 50.5830,
            longitude = 30.4860,
            dailyBiogasM3 = 295.0,
            methanePercent = 58.4,
            temperatureC = 37.1,
            status = "Обслуговування",
            lastUpdate = LocalDate.of(2026, 12, 9)
        ),
        BiogasUnit(
            id = 5,
            name = "Метантенк МТ-5 (Бровари)",
            fermentationType = "Термофільний",
            description = "Високопродуктивний реактор птахофабрики",
            latitude = 50.5110,
            longitude = 30.7905,
            dailyBiogasM3 = 610.0,
            methanePercent = 65.0,
            temperatureC = 53.8,
            status = "Активна",
            lastUpdate = LocalDate.of(2026, 12, 10)
        )
    )
}