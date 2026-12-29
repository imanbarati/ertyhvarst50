package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.Strings
import com.example.ui.i18n.isPersian
import com.example.ui.screens.tools.HabitatSurvivalView
import com.example.ui.screens.tools.SensorSuiteView
import com.example.ui.screens.tools.SoilYieldCalculatorView
import com.example.viewmodel.GardenUiState

@Composable
fun ToolsScreen(
    state: GardenUiState,
    subTabIndex: Int,
    onSelectSubTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isFa = LocalAppLanguage.current.isPersian()
    val tabs = listOf(
        Triple(0, Strings.tabCalc.get(isFa), Icons.Rounded.Calculate),
        Triple(1, Strings.tabSensors.get(isFa), Icons.Rounded.Sensors),
        Triple(2, Strings.tabHabitat.get(isFa), Icons.Rounded.RocketLaunch)
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(
                    title = Strings.toolsTitle.get(isFa),
                    subtitle = Strings.toolsSub.get(isFa)
                )

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEach { (idx, label, icon) ->
                        FilterChip(
                            selected = subTabIndex == idx,
                            onClick = { onSelectSubTab(idx) },
                            label = { Text(label) },
                            leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(17.dp)) },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("tools_subtab_$idx"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = when (idx) {
                                    0 -> MaterialTheme.colorScheme.primary
                                    1 -> MaterialTheme.colorScheme.tertiary
                                    else -> MaterialTheme.colorScheme.secondary
                                },
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            )
                        )
                    }
                }

                when (subTabIndex) {
                    0 -> SoilYieldCalculatorView(
                        zone = state.settings.climateZone,
                        defaultAreaSqm = state.settings.courtyardAreaSqm,
                        defaultTiers = state.settings.defaultMaxTiers
                    )
                    1 -> SensorSuiteView()
                    else -> HabitatSurvivalView(
                        metrics = state.metrics,
                        familySize = state.settings.familySize
                    )
                }
            }
        }
    }
}
