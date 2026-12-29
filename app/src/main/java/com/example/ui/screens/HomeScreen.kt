package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CropType
import com.example.data.IranClimateZone
import com.example.ui.components.BundledImage
import com.example.ui.components.HonestSecurityNoteCard
import com.example.ui.components.MetricStatCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.cropAccentColor
import com.example.ui.components.cropSoftColor
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.Strings
import com.example.ui.i18n.formatDecimal
import com.example.ui.i18n.formatNum
import com.example.ui.i18n.isPersian
import com.example.ui.theme.DroughtBg
import com.example.ui.theme.DroughtRed
import com.example.util.JalaliDate
import com.example.viewmodel.GardenUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: GardenUiState,
    onSelectClimateZone: (IranClimateZone) -> Unit,
    onSetFamilySize: (Int) -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleDroughtMode: () -> Unit,
    onBuildShareText: () -> String,
    onOpenPlan: () -> Unit,
    onOpenCropGuide: (CropType) -> Unit,
    onOpenBuildGuide: () -> Unit,
    onOpenPantry: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenTools: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isFa = LocalAppLanguage.current.isPersian()
    val context = LocalContext.current
    var showRegionSheet by remember { mutableStateOf(false) }
    val zone = state.settings.climateZone
    val metrics = state.metrics
    val drought = state.settings.droughtMode
    val todayJalali = remember(isFa) { JalaliDate.today().format(isFa) }
    val activeWaterLiters = if (drought) metrics.droughtWaterLiters else metrics.dailyWaterLiters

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
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Editorial Banner with Language Switcher & Jalali Date
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10.5f)
                        .clip(RoundedCornerShape(26.dp))
                ) {
                    BundledImage(
                        resId = R.drawable.img_hero_garden_1798538890961,
                        contentDescription = "Iranian courtyard garden with stacked boxes",
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.35f),
                                        Color.Black.copy(alpha = 0.15f),
                                        Color(0xFF15120E).copy(alpha = 0.90f)
                                    )
                                )
                            )
                    )

                    // Top bar: Region pill + Language Toggle pill
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.testTag("climate_zone_chip"),
                            shape = RoundedCornerShape(50.dp),
                            color = Color(0xFF1A1612).copy(alpha = 0.78f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                            onClick = { showRegionSheet = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = "Change climate zone",
                                    tint = Color(0xFFF4CC7C),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = zone.localizedName(isFa),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier.testTag("language_toggle_chip"),
                            shape = RoundedCornerShape(50.dp),
                            color = Color(0xFF1E5631).copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            onClick = onToggleLanguage
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Translate,
                                    contentDescription = "Switch language",
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (isFa) "EN" else "فارسی",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // Bottom hero typography + Shamsi Date
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = Color(0xFFF4CC7C),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = todayJalali,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFF4CC7C)
                            )
                        }
                        Text(
                            text = Strings.heroTitle.get(isFa),
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White
                        )
                        Text(
                            text = if (isFa) {
                                "${formatNum(metrics.totalStacks, true)} ستون (${formatNum(metrics.totalBoxes, true)} جعبه) • سیب‌زمینی، پیاز، گوجه، لوبیا و کدو"
                            } else {
                                "${metrics.totalStacks} towers (${metrics.totalBoxes} boxes) • Potatoes, Onions, Tomatoes, Beans & Squash"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }

                // Drought Survival Mode Toggle Banner
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("drought_mode_card"),
                    shape = RoundedCornerShape(20.dp),
                    color = if (drought) DroughtBg else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (drought) 1.5.dp else 1.dp,
                        color = if (drought) DroughtRed else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (drought) DroughtRed else Color(0xFFE1F1F7)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.WaterDrop,
                                contentDescription = null,
                                tint = if (drought) Color.White else Color(0xFF1F6F8B),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = Strings.droughtMode.get(isFa),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (drought) DroughtRed else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (drought) Strings.droughtActiveNote.get(isFa) else Strings.normalWaterNote.get(isFa),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (drought) DroughtRed.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = drought,
                            onCheckedChange = { onToggleDroughtMode() },
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = DroughtRed
                            ),
                            modifier = Modifier.testTag("drought_mode_switch")
                        )
                    }
                }

                // 2x2 Key Resilience Metrics
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onOpenTools(0) },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("home_quick_calc"),
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Calculate, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(Strings.tabCalc.get(isFa), style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onOpenTools(1) },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("home_quick_sensors"),
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Sensors, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(Strings.tabSensors.get(isFa), style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onOpenTools(2) },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("home_quick_habitat"),
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Icon(Icons.Rounded.RocketLaunch, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(Strings.tabHabitat.get(isFa), style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                }

                // 2x2 Metrics Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricStatCard(
                        label = Strings.annualYield.get(isFa),
                        value = formatNum(metrics.totalKgPerYear.roundToInt(), isFa),
                        unit = if (isFa) "ک‌گ/سال" else "kg/yr",
                        icon = Icons.Rounded.Agriculture,
                        accentColor = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.weight(1f)
                    )
                    MetricStatCard(
                        label = Strings.stackedSoil.get(isFa),
                        value = formatNum(metrics.effectiveGrowingSqm.roundToInt(), isFa),
                        unit = if (isFa) "م² (${formatNum(metrics.totalBoxes, true)})" else "m² (${metrics.totalBoxes} box)",
                        icon = Icons.Rounded.Layers,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricStatCard(
                        label = Strings.foodEnergy.get(isFa),
                        value = formatNum(metrics.dailyKcal, isFa),
                        unit = if (isFa) "کالری/روز" else "kcal/day",
                        icon = Icons.Rounded.Bolt,
                        accentColor = MaterialTheme.colorScheme.tertiary,
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.weight(1f)
                    )
                    MetricStatCard(
                        label = Strings.waterNeed.get(isFa),
                        value = formatNum(activeWaterLiters, isFa),
                        unit = if (isFa) "لیتر/روز" else "L/day",
                        icon = Icons.Rounded.WaterDrop,
                        accentColor = if (drought) DroughtRed else Color(0xFF1F6F8B),
                        containerColor = if (drought) DroughtBg else MaterialTheme.colorScheme.surface,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Pantry Reserve Ration Strip
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenPantry() }
                        .testTag("home_pantry_card"),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.tertiary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Inventory2, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${Strings.pantryReserve.get(isFa)}: ${formatNum(metrics.pantryDaysForFamily, isFa)} ${Strings.daysOfRations.get(isFa)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = if (isFa) {
                                    "${formatDecimal(metrics.pantryTotalKg, true)} ک‌گ ذخیره • ${formatNum(metrics.pantryTotalKcal.toInt(), true)} کیلوکالری برای ${formatNum(state.settings.familySize, true)} نفر"
                                } else {
                                    "${formatDecimal(metrics.pantryTotalKg, false)} kg stored • ${metrics.pantryTotalKcal} kcal for ${state.settings.familySize} people"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open pantry rations",
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }

                // Family Security Progress Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.People, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                Text(
                                    text = "${Strings.familyCoverage.get(isFa)} (${formatNum(state.settings.familySize, isFa)})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Text(
                                text = "${formatNum(metrics.vegSecurityPercentForFamily, isFa)}%",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (metrics.vegSecurityPercentForFamily / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                            strokeCap = StrokeCap.Round
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onOpenPlan,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("home_open_plan_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(Icons.Rounded.GridView, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(Strings.navPlan.get(isFa), maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = onOpenTasks,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("home_open_tasks_button"),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("${formatNum(state.completedTasksCount, isFa)}/${formatNum(state.totalTasksCount, isFa)}")
                            }
                        }
                    }
                }

                // Regional Climate Card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showRegionSheet = true }
                        .testTag("region_alert_card"),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.secondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                                }
                                Column {
                                    Text(zone.localizedName(isFa), style = MaterialTheme.typography.titleMedium)
                                    Text(zone.localizedCities(isFa), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Text(Strings.change.get(isFa), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                        }
                        Text(zone.localizedPlanting(isFa), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                        Text("${zone.localizedAlert(isFa)} ${zone.localizedShade(isFa)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                // Core + Companion 5 Crops Section
                SectionHeader(
                    title = Strings.coreCrops.get(isFa),
                    subtitle = Strings.coreCropsSub.get(isFa)
                )

                val cropList = listOf(
                    Triple(CropType.POTATO, metrics.cropStackCounts[CropType.POTATO] ?: 0, metrics.potatoKgPerYear),
                    Triple(CropType.BEANS, metrics.cropStackCounts[CropType.BEANS] ?: 0, metrics.beansKgPerYear),
                    Triple(CropType.ONION, metrics.cropStackCounts[CropType.ONION] ?: 0, metrics.onionKgPerYear),
                    Triple(CropType.SQUASH, metrics.cropStackCounts[CropType.SQUASH] ?: 0, metrics.squashKgPerYear),
                    Triple(CropType.TOMATO, metrics.cropStackCounts[CropType.TOMATO] ?: 0, metrics.tomatoKgPerYear)
                )

                cropList.forEach { (crop, stackCount, kgPerYear) ->
                    CropOverviewCard(
                        crop = crop,
                        stacksCount = stackCount,
                        yieldKgPerYear = kgPerYear,
                        isPersian = isFa,
                        droughtMode = drought,
                        onClick = { onOpenCropGuide(crop) }
                    )
                }

                // Build Checklist CTA
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenBuildGuide() }
                        .testTag("open_build_blueprint_card"),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "${Strings.buildCtaTitle.get(isFa)} (${formatNum(state.completedBuildCount, isFa)}/${formatNum(state.totalBuildCount, isFa)})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = Strings.buildCtaSub.get(isFa),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Open build checklist", tint = MaterialTheme.colorScheme.secondary)
                    }
                }

                // Offline Share Summary Button
                OutlinedButton(
                    onClick = {
                        val shareText = onBuildShareText()
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, Strings.sharePlan.get(isFa)))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("home_share_plan_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(Strings.shareNeighborText.get(isFa))
                }

                HonestSecurityNoteCard(text = Strings.honestNote.get(isFa))
            }
        }
    }

    if (showRegionSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showRegionSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (isFa) "اقلیم ایران و تعداد خانواده" else "Iran Climate Zone & Family",
                    style = MaterialTheme.typography.headlineMedium
                )
                IranClimateZone.entries.forEach { option ->
                    val isSelected = option == zone
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("zone_option_${option.name.lowercase()}"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                        onClick = { onSelectClimateZone(option) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(option.localizedName(isFa), style = MaterialTheme.typography.titleMedium)
                            Text(option.localizedCities(isFa), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(Strings.householdSize.get(isFa), style = MaterialTheme.typography.titleMedium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onSetFamilySize(state.settings.familySize - 1) }) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease household size")
                            }
                            Text(formatNum(state.settings.familySize, isFa), style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 8.dp))
                            IconButton(onClick = { onSetFamilySize(state.settings.familySize + 1) }) {
                                Icon(Icons.Rounded.Add, contentDescription = "Increase household size")
                            }
                        }
                    }
                }
                Button(onClick = { showRegionSheet = false }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Text(Strings.saveClose.get(isFa))
                }
            }
        }
    }
}

@Composable
private fun CropOverviewCard(
    crop: CropType,
    stacksCount: Int,
    yieldKgPerYear: Float,
    isPersian: Boolean,
    droughtMode: Boolean,
    onClick: () -> Unit
) {
    val accent = cropAccentColor(crop)
    val softBg = cropSoftColor(crop)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("home_crop_card_${crop.name.lowercase()}"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (droughtMode && crop.droughtPriorityTier == 1) 1.5.dp else 1.dp,
            color = if (droughtMode && crop.droughtPriorityTier == 1) DroughtRed.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (crop.imageRes != null) {
                BundledImage(
                    resId = crop.imageRes,
                    contentDescription = crop.localizedName(isPersian),
                    modifier = Modifier
                        .size(width = 88.dp, height = 74.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(width = 88.dp, height = 74.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(softBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = crop.shortCode,
                        style = MaterialTheme.typography.displayMedium,
                        color = accent
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(crop.localizedName(isPersian), style = MaterialTheme.typography.titleMedium)
                    Surface(shape = RoundedCornerShape(50.dp), color = softBg) {
                        Text(
                            text = "${formatNum(yieldKgPerYear.roundToInt(), isPersian)} ${if (isPersian) "ک‌گ" else "kg/yr"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Text(
                    text = if (isPersian) {
                        "${formatNum(stacksCount, true)} ستون • ماندگاری ${crop.localizedStorage(true)}"
                    } else {
                        "$stacksCount towers • Stores ${crop.localizedStorage(false)}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${formatNum(crop.kcalPerKg, isPersian)} ${if (isPersian) "کالری/ک‌گ" else "kcal/kg"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                    if (droughtMode) {
                        val pLabel = when (crop.droughtPriorityTier) {
                            1 -> if (isPersian) "اولویت آب ۱" else "WATER #1"
                            2 -> if (isPersian) "آب کم" else "HALF WATER"
                            else -> if (isPersian) "کاهش شدید" else "PAUSE"
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (crop.droughtPriorityTier == 1) DroughtBg else MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = pLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (crop.droughtPriorityTier == 1) DroughtRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
