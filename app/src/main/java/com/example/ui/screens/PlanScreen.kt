package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.ZoomOutMap
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CropType
import com.example.data.GrowthStage
import com.example.data.local.GardenStackEntity
import com.example.ui.components.CropPillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.cropAccentColor
import com.example.ui.components.cropSoftColor
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.Strings
import com.example.ui.i18n.formatDecimal
import com.example.ui.i18n.formatNum
import com.example.ui.i18n.isPersian
import com.example.ui.theme.BeanOlive
import com.example.ui.theme.DroughtBg
import com.example.ui.theme.DroughtRed
import com.example.ui.theme.OasisGreen
import com.example.ui.theme.OnionPlum
import com.example.ui.theme.PotatoGold
import com.example.ui.theme.SquashAmber
import com.example.ui.theme.TomatoCrimson
import com.example.util.JalaliDate
import com.example.viewmodel.GardenUiState
import com.example.viewmodel.GardenViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanScreen(
    state: GardenUiState,
    onSaveStack: (GardenStackEntity, CropType, Int, GrowthStage, Int, Boolean, String) -> Unit,
    onSetAreaSqm: (Int) -> Unit,
    onSetMaxTiers: (Int) -> Unit,
    onAutoOptimize: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isFa = LocalAppLanguage.current.isPersian()
    val drought = state.settings.droughtMode
    var viewMode by remember { mutableIntStateOf(0) } // 0=Map, 1=Side Elevation, 2=Rotation
    var selectedElevationRow by remember { mutableIntStateOf(0) }
    var editingStack by remember { mutableStateOf<GardenStackEntity?>(null) }
    var showZoomDialog by remember { mutableStateOf(false) }

    val rowLabels = if (isFa) {
        listOf("ردیف A • سیب‌زمینی/کدو", "ردیف B • سیب‌زمینی/لوبیا", "ردیف C • پیاز/لوبیا", "ردیف D • گوجه/کمپوست")
    } else {
        listOf("A • Potato / Squash", "B • Potato / Beans", "C • Onion / Beans", "D • Tomato / Compost")
    }

    val groupedRows = remember(state.stacks) {
        (0..3).map { r ->
            state.stacks.filter { it.rowIdx == r }.sortedBy { it.colIdx }
        }
    }

    val approxWidthM = remember(state.settings.courtyardAreaSqm) {
        val ratio = kotlin.math.sqrt(state.settings.courtyardAreaSqm / 50f)
        formatDecimal(10f * ratio, isFa, 1)
    }
    val approxDepthM = remember(state.settings.courtyardAreaSqm) {
        val ratio = kotlin.math.sqrt(state.settings.courtyardAreaSqm / 50f)
        formatDecimal(5f * ratio, isFa, 1)
    }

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
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(
                    title = if (isFa) {
                        "نقشه ${formatNum(state.settings.courtyardAreaSqm, true)} متری طبقاتی"
                    } else {
                        "${state.settings.courtyardAreaSqm} m² Stacked Blueprint"
                    },
                    subtitle = "$approxWidthM m × $approxDepthM m • ${formatNum(state.metrics.totalBoxes, isFa)} ${if (isFa) "جعبه" else "boxes"} • ${formatNum(state.metrics.effectiveGrowingSqm.roundToInt(), isFa)} m²",
                    trailing = {
                        OutlinedButton(
                            onClick = { showZoomDialog = true },
                            modifier = Modifier.height(48.dp).testTag("plan_zoom_button"),
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            Icon(Icons.Rounded.ZoomOutMap, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(Strings.zoomMap.get(isFa), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                )

                // 3-Mode Toggle (Top-Down Map / Side View / Rotation)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = viewMode == 0,
                        onClick = { viewMode = 0 },
                        label = { Text(Strings.topDownMap.get(isFa)) },
                        leadingIcon = { Icon(Icons.Rounded.GridView, contentDescription = null, modifier = Modifier.size(17.dp)) },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("plan_topdown_toggle"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White
                        )
                    )
                    FilterChip(
                        selected = viewMode == 1,
                        onClick = { viewMode = 1 },
                        label = { Text(Strings.sideView.get(isFa)) },
                        leadingIcon = { Icon(Icons.Rounded.Layers, contentDescription = null, modifier = Modifier.size(17.dp)) },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("plan_sideview_toggle"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White
                        )
                    )
                    FilterChip(
                        selected = viewMode == 2,
                        onClick = { viewMode = 2 },
                        label = { Text(Strings.rotationView.get(isFa)) },
                        leadingIcon = { Icon(Icons.Rounded.Loop, contentDescription = null, modifier = Modifier.size(17.dp)) },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("plan_rotation_toggle"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BeanOlive,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White
                        )
                    )
                }

                // Crop Legend
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        CropType.POTATO,
                        CropType.BEANS,
                        CropType.ONION,
                        CropType.SQUASH,
                        CropType.TOMATO,
                        CropType.COMPOST
                    ).forEach { crop ->
                        val count = state.metrics.cropStackCounts[crop] ?: 0
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = cropSoftColor(crop),
                            border = BorderStroke(1.dp, cropAccentColor(crop).copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(Modifier.size(7.dp).clip(CircleShape).background(cropAccentColor(crop)))
                                Text(
                                    text = "${crop.localizedName(isFa)} (${formatNum(count, isFa)})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cropAccentColor(crop)
                                )
                            }
                        }
                    }
                }

                when (viewMode) {
                    0 -> {
                        // Top-Down Courtyard Grid with Days-Left Countdown
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = if (drought) DroughtRed else Color(0xFF1F6F8B), modifier = Modifier.size(16.dp))
                                        Text(
                                            text = if (drought) {
                                                if (isFa) "اولویت آبیاری: #۱ سیب‌زمینی و لوبیا" else "Drought Mode: Water #1 Potato & Beans"
                                            } else {
                                                if (isFa) "بشکه ۲۰۰ لیتری ← خط قطره‌ای" else "200L Gravity Drum → Main Drip Line"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (drought) DroughtRed else Color(0xFF1F6F8B)
                                        )
                                    }
                                    Text(Strings.tapToEdit.get(isFa), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }

                                val hScroll = rememberScrollState()
                                Column(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(hScroll),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    groupedRows.forEachIndexed { rowIdx, rowStacks ->
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            rowStacks.forEach { stack ->
                                                StackGridCell(
                                                    stack = stack,
                                                    isPersian = isFa,
                                                    droughtMode = drought,
                                                    isLarge = false,
                                                    onClick = { editingStack = stack }
                                                )
                                            }
                                        }
                                        if (rowIdx == 0 || rowIdx == 2) {
                                            Box(
                                                modifier = Modifier
                                                    .width(490.dp)
                                                    .height(18.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(MaterialTheme.colorScheme.surfaceContainerLow),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = if (isFa) "━━━  راهرو ۷۰ سانتی + لوله آبیاری قطره‌ای  ━━━" else "━━━  70 cm sunlit aisle & drip pipe  ━━━",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontSize = 9.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f))
                                        .padding(vertical = 6.dp, horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (isFa) "آفتاب جنوب • کدو و گوجه روی داربست مرتفع تا سایه روی سیب‌زمینی نیفتد" else "SOUTH SUN • Tall tomatoes & squash on north/edge frame",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 9.sp,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    1 -> {
                        // Side Elevation Cross-Section
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (isFa) "نمای برش عمودی جعبه‌های روی هم" else "Vertical Box Stack Cross-Section",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    rowLabels.forEachIndexed { idx, label ->
                                        FilterChip(
                                            selected = selectedElevationRow == idx,
                                            onClick = { selectedElevationRow = idx },
                                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        )
                                    }
                                }
                                val activeRowStacks = groupedRows.getOrNull(selectedElevationRow).orEmpty()
                                StackedElevationCanvas(
                                    stacks = activeRowStacks,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(250.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color(0xFFFAF6EE))
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    activeRowStacks.forEach { stack ->
                                        val crop = GardenViewModel.parseCrop(stack.cropTypeName)
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = cropSoftColor(crop),
                                            modifier = Modifier.minimumInteractiveComponentSize().clickable { editingStack = stack }
                                        ) {
                                            Text(
                                                text = "${stack.code}: ${formatNum(stack.tiers, isFa)}×",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = cropAccentColor(crop),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        // Multi-Season Crop Rotation View Per Row
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (isFa) "برنامه تناوب کشت چندفصلی" else "Multi-Season Crop Rotation Plan",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = if (isFa) {
                                        "برای جلوگیری از بلایت و کم‌قوت شدن خاک، هرگز سیب‌زمینی و گوجه را پشت سر هم در یک جعبه نکارید. لوبیا نیتروژن خاک را برمی‌گرداند."
                                    } else {
                                        "Never follow Potatoes with Tomatoes (same blight family). Planting Dried Beans next restores nitrogen naturally with zero fertilizer cost."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                groupedRows.forEachIndexed { rIdx, rowStacks ->
                                    val dominant = rowStacks
                                        .map { GardenViewModel.parseCrop(it.cropTypeName) }
                                        .filter { it != CropType.EMPTY && it != CropType.COMPOST }
                                        .groupingBy { it }
                                        .eachCount()
                                        .maxByOrNull { it.value }?.key ?: CropType.POTATO
                                    val season2 = dominant.nextRecommendedRotation()
                                    val season3 = season2.nextRecommendedRotation()

                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerLow
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(rowLabels[rIdx], style = MaterialTheme.typography.titleSmall)
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                CropPillBadge(dominant)
                                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                                CropPillBadge(season2)
                                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                                CropPillBadge(season3)
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(if (isFa) "فصل جاری" else "Current", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text(if (isFa) "فصل بعد" else "Next Cycle", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text(if (isFa) "سال دوم" else "Year 2", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Space & Stacking Calculator
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(Strings.spaceCalc.get(isFa), style = MaterialTheme.typography.titleMedium)
                        Column {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(Strings.courtyardArea.get(isFa), style = MaterialTheme.typography.bodySmall)
                                Text("${formatNum(state.settings.courtyardAreaSqm, isFa)} m²", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                            Slider(
                                value = state.settings.courtyardAreaSqm.toFloat(),
                                onValueChange = { onSetAreaSqm(it.roundToInt()) },
                                valueRange = 15f..100f,
                                steps = 16
                            )
                        }
                        Column {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(Strings.boxesPerTower.get(isFa), style = MaterialTheme.typography.bodySmall)
                                Text("${formatNum(state.settings.defaultMaxTiers, isFa)} (${formatNum(state.settings.defaultMaxTiers * 22, isFa)} cm)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                            }
                            Slider(
                                value = state.settings.defaultMaxTiers.toFloat(),
                                onValueChange = { onSetMaxTiers(it.roundToInt()) },
                                valueRange = 2f..5f,
                                steps = 2
                            )
                        }
                        Button(
                            onClick = { onAutoOptimize(state.settings.defaultMaxTiers) },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("auto_optimize_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(Strings.autoOptimize.get(isFa))
                        }
                    }
                }
            }
        }
    }

    if (showZoomDialog) {
        Dialog(
            onDismissRequest = { showZoomDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize().padding(12.dp),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isFa) "نمای کامل نقشه ۵۰ متر مربع" else "Full-Screen 50 m² Blueprint",
                            style = MaterialTheme.typography.titleLarge
                        )
                        IconButton(onClick = { showZoomDialog = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close zoom view")
                        }
                    }
                    val vScroll = rememberScrollState()
                    val hScroll = rememberScrollState()
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(vScroll)
                            .horizontalScroll(hScroll),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        groupedRows.forEachIndexed { rIdx, rowStacks ->
                            Text(rowLabels[rIdx], style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                rowStacks.forEach { stack ->
                                    StackGridCell(
                                        stack = stack,
                                        isPersian = isFa,
                                        droughtMode = drought,
                                        isLarge = true,
                                        onClick = {
                                            showZoomDialog = false
                                            editingStack = stack
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingStack?.let { stack ->
        StackEditBottomSheet(
            stack = stack,
            state = state,
            isPersian = isFa,
            onDismiss = { editingStack = null },
            onSave = { crop, tiers, stage, offsetDays, watered, notes ->
                onSaveStack(stack, crop, tiers, stage, offsetDays, watered, notes)
                editingStack = null
            }
        )
    }
}

@Composable
private fun StackGridCell(
    stack: GardenStackEntity,
    isPersian: Boolean,
    droughtMode: Boolean,
    isLarge: Boolean,
    onClick: () -> Unit
) {
    val crop = GardenViewModel.parseCrop(stack.cropTypeName)
    val accent = cropAccentColor(crop)
    val softBg = cropSoftColor(crop)
    val daysLeft = GardenViewModel.daysLeftForStack(stack)
    val isReady = daysLeft == 0 && crop != CropType.EMPTY && crop != CropType.COMPOST
    val cellW = if (isLarge) 98.dp else 64.dp
    val cellH = if (isLarge) 92.dp else 72.dp

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .width(cellW)
            .height(cellH)
            .clip(RoundedCornerShape(12.dp))
            .background(softBg)
            .clickable { onClick() }
            .testTag("stack_cell_${stack.code}")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRoundRect(
                color = if (droughtMode && crop.droughtPriorityTier == 1) DroughtRed else accent.copy(alpha = 0.55f),
                topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
                cornerRadius = CornerRadius(12.dp.toPx()),
                style = Stroke(width = if (droughtMode && crop.droughtPriorityTier == 1) 2.2.dp.toPx() else 1.4.dp.toPx())
            )
            val barCount = stack.tiers.coerceIn(1, 5)
            val barTop = size.height - 8.dp.toPx()
            val barWidth = (size.width - 14.dp.toPx()) / barCount
            for (i in 0 until barCount) {
                drawRoundRect(
                    color = accent.copy(alpha = if (crop == CropType.EMPTY) 0.2f else 0.85f),
                    topLeft = Offset(7.dp.toPx() + i * barWidth + 1.dp.toPx(), barTop),
                    size = Size((barWidth - 2.dp.toPx()).coerceAtLeast(3.dp.toPx()), 4.dp.toPx()),
                    cornerRadius = CornerRadius(2.dp.toPx())
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 5.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(stack.code, style = MaterialTheme.typography.labelSmall, fontSize = if (isLarge) 11.sp else 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (droughtMode && crop.droughtPriorityTier == 1) {
                    Text("#1", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = DroughtRed, fontWeight = FontWeight.Bold)
                } else if (stack.wateredToday && crop != CropType.EMPTY) {
                    Icon(Icons.Rounded.WaterDrop, contentDescription = "Watered today", tint = Color(0xFF1F6F8B), modifier = Modifier.size(10.dp))
                }
            }
            Text(
                text = if (isLarge) crop.localizedName(isPersian) else crop.shortCode,
                style = if (isLarge) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleLarge,
                color = accent,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val countdownText = when {
                crop == CropType.EMPTY -> "—"
                crop == CropType.COMPOST -> "${formatNum(stack.tiers, isPersian)}×"
                isReady -> Strings.readyNow.get(isPersian)
                else -> "${formatNum(daysLeft, isPersian)}${if (isPersian) "ر" else "d"}"
            }
            Text(
                text = if (isLarge && crop != CropType.EMPTY && crop != CropType.COMPOST) {
                    if (isReady) Strings.readyNow.get(isPersian) else "${formatNum(daysLeft, isPersian)} ${Strings.daysLeft.get(isPersian)}"
                } else {
                    "${formatNum(stack.tiers, isPersian)}× • $countdownText"
                },
                style = MaterialTheme.typography.labelSmall,
                fontSize = if (isLarge) 10.sp else 8.sp,
                color = if (isReady) OasisGreen else accent,
                fontWeight = if (isReady) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                modifier = Modifier.padding(bottom = 7.dp)
            )
        }
    }
}

@Composable
private fun StackedElevationCanvas(
    stacks: List<GardenStackEntity>,
    modifier: Modifier = Modifier
) {
    val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f) }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val groundY = h - 28.dp.toPx()
        val shadeY = 18.dp.toPx()

        drawLine(Color(0xFF8C7D68), Offset(12.dp.toPx(), shadeY), Offset(w - 12.dp.toPx(), shadeY), 3.dp.toPx(), pathEffect = dashEffect)
        drawLine(Color(0xFF7B654B), Offset(14.dp.toPx(), shadeY), Offset(14.dp.toPx(), groundY), 4.dp.toPx())
        drawLine(Color(0xFF7B654B), Offset(w - 14.dp.toPx(), shadeY), Offset(w - 14.dp.toPx(), groundY), 4.dp.toPx())

        drawRect(Color(0xFFD9C9B2), Offset(0f, groundY), Size(w, h - groundY))
        drawLine(Color(0xFF8E7A62), Offset(0f, groundY), Offset(w, groundY), 2.dp.toPx())

        if (stacks.isEmpty()) return@Canvas
        val count = stacks.size
        val slotW = (w - 40.dp.toPx()) / count
        val boxW = (slotW * 0.78f).coerceAtMost(46.dp.toPx())
        val brickH = 6.dp.toPx()
        val tierH = 24.dp.toPx()

        stacks.forEachIndexed { idx, stack ->
            val crop = GardenViewModel.parseCrop(stack.cropTypeName)
            val centerX = 20.dp.toPx() + slotW * idx + slotW / 2f
            val left = centerX - boxW / 2f

            drawRect(Color(0xFFB85C3A), Offset(left + 2.dp.toPx(), groundY - brickH), Size(10.dp.toPx(), brickH))
            drawRect(Color(0xFFB85C3A), Offset(left + boxW - 12.dp.toPx(), groundY - brickH), Size(10.dp.toPx(), brickH))

            val woodColor = when (crop) {
                CropType.POTATO -> Color(0xFFA9743E)
                CropType.ONION -> Color(0xFF9E5A47)
                CropType.TOMATO -> Color(0xFF8F4934)
                CropType.BEANS -> Color(0xFF4B704D)
                CropType.SQUASH -> Color(0xFFA86128)
                CropType.COMPOST -> Color(0xFF4F6B4E)
                CropType.EMPTY -> Color(0xFFCCC4B8)
            }
            val soilColor = Color(0xFF3E2B1E)

            when (crop) {
                CropType.TOMATO, CropType.BEANS -> {
                    val baseH = tierH * 1.9f
                    val baseTop = groundY - brickH - baseH
                    drawRoundRect(woodColor, Offset(left, baseTop), Size(boxW, baseH), CornerRadius(3.dp.toPx()))
                    drawRect(soilColor, Offset(left + 3.dp.toPx(), baseTop + 2.dp.toPx()), Size(boxW - 6.dp.toPx(), 6.dp.toPx()))
                    drawLine(Color(0xFF7B5E3C), Offset(centerX - boxW * 0.3f, baseTop), Offset(centerX, shadeY + 6.dp.toPx()), 2.5.dp.toPx())
                    drawLine(Color(0xFF7B5E3C), Offset(centerX + boxW * 0.3f, baseTop), Offset(centerX, shadeY + 6.dp.toPx()), 2.5.dp.toPx())
                    val dotColor = if (crop == CropType.TOMATO) TomatoCrimson else BeanOlive
                    for (step in 0..5) {
                        val ly = baseTop - 16.dp.toPx() - step * 18.dp.toPx()
                        if (ly > shadeY + 14.dp.toPx()) {
                            drawCircle(OasisGreen.copy(alpha = 0.85f), 8.dp.toPx(), Offset(centerX + (if (step % 2 == 0) -6f else 6f), ly))
                            drawCircle(dotColor, 4.dp.toPx(), Offset(centerX + (if (step % 2 == 0) 5f else -5f), ly + 3f))
                        }
                    }
                }
                CropType.SQUASH -> {
                    val baseH = tierH * 1.7f
                    val baseTop = groundY - brickH - baseH
                    drawRoundRect(woodColor, Offset(left, baseTop), Size(boxW, baseH), CornerRadius(3.dp.toPx()))
                    drawLine(Color(0xFF7B5E3C), Offset(centerX, baseTop), Offset(centerX, shadeY + 6.dp.toPx()), 2.5.dp.toPx())
                    drawCircle(SquashAmber, 8.dp.toPx(), Offset(centerX + 5.dp.toPx(), baseTop - 30.dp.toPx()))
                    drawCircle(OasisGreen, 9.dp.toPx(), Offset(centerX - 6.dp.toPx(), baseTop - 18.dp.toPx()))
                    drawCircle(OasisGreen, 8.dp.toPx(), Offset(centerX + 4.dp.toPx(), baseTop - 52.dp.toPx()))
                }
                CropType.EMPTY -> Unit
                else -> {
                    val tiers = stack.tiers.coerceIn(1, 5)
                    var topY = groundY - brickH
                    for (t in 0 until tiers) {
                        val y = topY - tierH
                        drawRoundRect(woodColor, Offset(left, y), Size(boxW, tierH - 2.dp.toPx()), CornerRadius(3.dp.toPx()))
                        drawLine(Color.White.copy(alpha = 0.25f), Offset(left + 2.dp.toPx(), y + 4.dp.toPx()), Offset(left + boxW - 2.dp.toPx(), y + 4.dp.toPx()), 1.dp.toPx())
                        if (crop == CropType.ONION) {
                            drawRect(soilColor, Offset(left + 2.dp.toPx(), y), Size(boxW - 4.dp.toPx(), 4.dp.toPx()))
                            for (s in 0..2) {
                                val sx = left + 8.dp.toPx() + s * (boxW - 16.dp.toPx()) / 2f
                                drawLine(Color(0xFF42854B), Offset(sx, y), Offset(sx + (s - 1) * 4f, y - 9.dp.toPx()), 2.dp.toPx(), StrokeCap.Round)
                            }
                        }
                        topY = y
                    }
                    if (crop == CropType.POTATO) {
                        val path = Path().apply {
                            moveTo(left, topY)
                            quadraticTo(centerX, topY - 24.dp.toPx(), left + boxW, topY)
                            close()
                        }
                        drawPath(path, OasisGreen)
                        drawCircle(PotatoGold, 4.dp.toPx(), Offset(centerX - 6.dp.toPx(), topY + 12.dp.toPx()))
                        drawCircle(PotatoGold, 3.5.dp.toPx(), Offset(centerX + 8.dp.toPx(), topY + 26.dp.toPx()))
                    } else if (crop == CropType.COMPOST) {
                        drawRoundRect(Color(0xFF2F422D), Offset(left + 2.dp.toPx(), topY - 4.dp.toPx()), Size(boxW - 4.dp.toPx(), 6.dp.toPx()), CornerRadius(3.dp.toPx()))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StackEditBottomSheet(
    stack: GardenStackEntity,
    state: GardenUiState,
    isPersian: Boolean,
    onDismiss: () -> Unit,
    onSave: (CropType, Int, GrowthStage, Int, Boolean, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCrop by remember { mutableStateOf(GardenViewModel.parseCrop(stack.cropTypeName)) }
    var tiers by remember { mutableIntStateOf(stack.tiers.coerceIn(1, 5)) }
    var stage by remember { mutableStateOf(GardenViewModel.parseStage(stack.stageName)) }
    var plantedDaysAgo by remember { mutableIntStateOf(stack.plantedDayOffset) }
    var wateredToday by remember { mutableStateOf(stack.wateredToday) }
    var notes by remember { mutableStateOf(stack.notes) }

    val estYieldKg = selectedCrop.baseYieldKgPerTierPerCycle * tiers * state.settings.climateZone.cyclesMultiplier
    val daysRemaining = (selectedCrop.daysToHarvest - plantedDaysAgo).coerceAtLeast(0)
    val harvestJalali = remember(selectedCrop, plantedDaysAgo, isPersian) {
        JalaliDate.addDaysFromToday(daysRemaining).formatShort(isPersian)
    }
    val nextActionText = when {
        selectedCrop == CropType.EMPTY -> if (isPersian) "انتخاب محصول" else "Assign a crop"
        daysRemaining == 0 && selectedCrop != CropType.COMPOST -> if (isPersian) "قطع آبیاری و برداشت" else "Stop water & harvest"
        selectedCrop == CropType.POTATO && stage == GrowthStage.SPROUTING -> if (isPersian) "افزودن جعبه طبقه بعد و خاک‌دهی" else "Add next crate & hill compost"
        selectedCrop == CropType.TOMATO -> if (isPersian) "هرس پاجوش‌ها و آبیاری پای ریشه" else "Prune suckers & base water"
        selectedCrop == CropType.BEANS -> if (isPersian) "هدایت ساقه روی نخ عمودی" else "Train climbing vines upward"
        selectedCrop == CropType.SQUASH -> if (isPersian) "آویزان کردن کدو در پارچه" else "Sling growing fruit on trellis"
        else -> if (isPersian) "بررسی رطوبت و نور صبحگاهی" else "Check moisture & airflow"
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("${if (isPersian) "ستون" else "Stack"} ${stack.code}", style = MaterialTheme.typography.headlineMedium)
                    if (selectedCrop != CropType.EMPTY && selectedCrop != CropType.COMPOST) {
                        Text(
                            text = if (isPersian) {
                                "برداشت: $harvestJalali (${formatNum(daysRemaining, true)} روز مانده) • ${formatDecimal(estYieldKg, true)} ک‌گ/سال"
                            } else {
                                "Harvest: $harvestJalali ($daysRemaining d left) • ${formatDecimal(estYieldKg, false)} kg/yr"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = cropAccentColor(selectedCrop),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                CropPillBadge(selectedCrop)
            }

            if (selectedCrop != CropType.EMPTY) {
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)) {
                    Text(
                        text = "${Strings.nextAction.get(isPersian)}: $nextActionText • ${if (isPersian) "تناوب بعدی" else "Rotate to"}: ${selectedCrop.nextRecommendedRotation().localizedName(isPersian)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CropType.entries.forEach { crop ->
                    FilterChip(
                        selected = selectedCrop == crop,
                        onClick = {
                            selectedCrop = crop
                            if (crop != CropType.EMPTY && tiers == 1) tiers = crop.recommendedTiers
                        },
                        label = { Text(crop.localizedName(isPersian)) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
            }

            if (selectedCrop != CropType.EMPTY) {
                Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(Strings.boxesPerTower.get(isPersian), style = MaterialTheme.typography.titleSmall)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (tiers > 1) tiers-- }) { Icon(Icons.Rounded.Remove, contentDescription = "Decrease tiers") }
                            Text(formatNum(tiers, isPersian), style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 6.dp))
                            IconButton(onClick = { if (tiers < 5) tiers++ }) { Icon(Icons.Rounded.Add, contentDescription = "Increase tiers") }
                        }
                    }
                }

                if (selectedCrop != CropType.COMPOST) {
                    Column {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (isPersian) "روزهای سپری‌شده از کاشت" else "Days since planted", style = MaterialTheme.typography.labelMedium)
                            Text("${formatNum(plantedDaysAgo, isPersian)} / ${formatNum(selectedCrop.daysToHarvest, isPersian)}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = plantedDaysAgo.toFloat(),
                            onValueChange = { plantedDaysAgo = it.roundToInt() },
                            valueRange = 0f..selectedCrop.daysToHarvest.toFloat()
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GrowthStage.entries.forEach { st ->
                        FilterChip(
                            selected = stage == st,
                            onClick = {
                                stage = st
                                plantedDaysAgo = (selectedCrop.daysToHarvest * st.progressFraction).roundToInt()
                            },
                            label = { Text(st.localizedLabel(isPersian)) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isPersian) "امروز آبیاری شد" else "Watered Today", style = MaterialTheme.typography.titleSmall)
                    Switch(checked = wateredToday, onCheckedChange = { wateredToday = it })
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(if (isPersian) "یادداشت" else "Notes") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(48.dp)) { Text(if (isPersian) "لغو" else "Cancel") }
                Button(
                    onClick = { onSave(selectedCrop, tiers, stage, plantedDaysAgo, wateredToday, notes) },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("stack_save_button")
                ) { Text(if (isPersian) "ذخیره" else "Save") }
            }
        }
    }
}
