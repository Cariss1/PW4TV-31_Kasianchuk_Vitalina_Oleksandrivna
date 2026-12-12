package ua.kpi.biogasmonitor.pw4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import ua.kpi.biogasmonitor.pw4.screens.*
import ua.kpi.biogasmonitor.pw4.ui.theme.BiogasMonitorApp_PW4Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BiogasMonitorApp_PW4Theme {
                var selectedTab by remember { mutableIntStateOf(0) }
                val tabs = listOf("ПЗ №13", "ПЗ №14", "ПЗ №15", "ПЗ №16")

                Scaffold(
                    topBar = {
                        Column(modifier = Modifier.statusBarsPadding()) {
                            TabRow(selectedTabIndex = selectedTab) {
                                tabs.forEachIndexed { index, title ->
                                    Tab(
                                        selected = selectedTab == index,
                                        onClick = { selectedTab = index },
                                        text = { Text(title, maxLines = 1) }
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (selectedTab) {
                            0 -> Pz13FlowScreen()
                            1 -> Pz14LazyMapScreen()
                            2 -> Pz15FilterSortScreen()
                            3 -> Pz16GpsMapScreen()
                        }
                    }
                }
            }
        }
    }
}