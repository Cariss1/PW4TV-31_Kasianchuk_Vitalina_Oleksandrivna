package ua.kpi.biogasmonitor.pw4.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import ua.kpi.biogasmonitor.pw4.model.BiogasSampleData
import ua.kpi.biogasmonitor.pw4.model.BiogasUnit

@Composable
fun Pz16GpsMapScreen() {
    val context = LocalContext.current
    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    // Ініціалізація конфігурації osmdroid
    LaunchedEffect(Unit) {
        Configuration.getInstance().userAgentValue = context.packageName
    }

    val allUnits = remember { BiogasSampleData.units }
    var selectedType by remember { mutableStateOf("Всі") }
    var sortByYieldAsc by remember { mutableStateOf(false) }
    var selectedUnit by remember { mutableStateOf<BiogasUnit?>(allUnits.first()) }

    // Координати користувача (GPS)
    var userGeoPoint by remember { mutableStateOf(GeoPoint(50.4501, 30.5234)) }
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var locationStatus by remember {
        mutableStateOf(if (hasLocationPermission) "GPS активний (Київ)" else "Очікування дозволу GPS...")
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasLocationPermission = isGranted
        if (isGranted) {
            try {
                fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
                    if (loc != null) {
                        userGeoPoint = GeoPoint(loc.latitude, loc.longitude)
                        locationStatus = "GPS: ${"%.4f".format(loc.latitude)}, ${"%.4f".format(loc.longitude)}"
                    } else {
                        locationStatus = "GPS увімкнено (координати за замовчуванням: Київ)"
                    }
                }
            } catch (_: SecurityException) {
            }
        } else {
            locationStatus = "Дозвіл GPS відхилено (використано базові координати)"
        }
    }

    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        } else {
            try {
                fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
                    if (loc != null) {
                        userGeoPoint = GeoPoint(loc.latitude, loc.longitude)
                        locationStatus = "GPS: ${"%.4f".format(loc.latitude)}, ${"%.4f".format(loc.longitude)}"
                    }
                }
            } catch (_: SecurityException) {
            }
        }
    }

    val filteredUnits by remember(allUnits, selectedType, sortByYieldAsc) {
        derivedStateOf {
            allUnits
                .filter { selectedType == "Всі" || it.fermentationType == selectedType }
                .sortedBy { if (sortByYieldAsc) it.dailyBiogasM3 else -it.dailyBiogasM3 }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            "ПЗ № 16: GPS та інтерактивна карта біогазових установок",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = locationStatus,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary
        )

        // Панель фільтрації та сортування
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("Всі", "Термофільний", "Мезофільний").forEach { type ->
                FilterChip(
                    selected = selectedType == type,
                    onClick = { selectedType = type },
                    label = { Text(type, style = MaterialTheme.typography.labelSmall) }
                )
            }
            Spacer(Modifier.weight(1f))
            Button(
                onClick = { sortByYieldAsc = !sortByYieldAsc },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(if (sortByYieldAsc) "м³ ↑" else "м³ ↓", style = MaterialTheme.typography.labelSmall)
            }
        }

        // Двосторонній макет: ліворуч LazyColumn, праворуч карта з маркерами
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(0.38f)
                    .fillMaxHeight()
                    .background(Color(0xFFF1F3F6), shape = MaterialTheme.shapes.small)
                    .padding(4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filteredUnits, key = { it.id }) { unit ->
                    val isSelected = unit.id == selectedUnit?.id
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedUnit = unit },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFFBBDEFB) else Color.White
                        )
                    ) {
                        Column(Modifier.padding(8.dp)) {
                            Text(unit.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                            Text("${unit.fermentationType} • ${unit.status}", style = MaterialTheme.typography.labelSmall)
                            Text("${unit.dailyBiogasM3} м³/добу", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // Інтерактивна карта OpenStreetMap
            AndroidView(
                modifier = Modifier
                    .weight(0.62f)
                    .fillMaxHeight(),
                factory = { ctx ->
                    MapView(ctx).apply {
                        setTileSource(TileSourceFactory.MAPNIK)
                        setMultiTouchControls(true)
                        controller.setZoom(11.0)
                        controller.setCenter(userGeoPoint)
                    }
                },
                update = { mapView ->
                    mapView.overlays.clear()

                    // Маркер поточної позиції користувача (GPS)
                    val userMarker = Marker(mapView).apply {
                        position = userGeoPoint
                        title = "Ви тут (GPS)"
                        snippet = "Поточне розташування оператора"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    }
                    mapView.overlays.add(userMarker)

                    // Маркери біогазових установок
                    filteredUnits.forEach { unit ->
                        val isSelected = unit.id == selectedUnit?.id
                        val marker = Marker(mapView).apply {
                            position = GeoPoint(unit.latitude, unit.longitude)
                            title = unit.name
                            snippet = "${unit.fermentationType} • ${unit.status} | ${unit.dailyBiogasM3} м³/добу (CH₄: ${unit.methanePercent}%)"
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            setOnMarkerClickListener { m, _ ->
                                selectedUnit = unit
                                m.showInfoWindow()
                                true
                            }
                        }
                        mapView.overlays.add(marker)
                        if (isSelected) {
                            marker.showInfoWindow()
                        }
                    }

                    // Фокусування камери карти на вибраній установці
                    selectedUnit?.let { sel ->
                        mapView.controller.animateTo(GeoPoint(sel.latitude, sel.longitude))
                    }
                    mapView.invalidate()
                }
            )
        }
    }
}