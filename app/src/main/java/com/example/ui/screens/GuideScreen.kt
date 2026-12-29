package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.CropGuideData
import com.example.data.CropType
import com.example.data.IranAgronomyData
import com.example.data.IranClimateZone
import com.example.data.local.BuildChecklistEntity
import com.example.ui.components.BundledImage
import com.example.ui.components.SectionHeader
import com.example.ui.components.cropAccentColor
import com.example.ui.components.cropSoftColor
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.Strings
import com.example.ui.i18n.formatNum
import com.example.ui.i18n.isPersian
import com.example.ui.theme.DroughtBg
import com.example.ui.theme.DroughtRed
import com.example.ui.theme.OasisGreen
import com.example.ui.theme.SaffronOchre
import com.example.ui.theme.Terracotta

@Composable
fun GuideScreen(
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    activeZone: IranClimateZone,
    buildChecklist: List<BuildChecklistEntity>,
    completedGuideSteps: Set<String>,
    onToggleGuideStep: (String) -> Unit,
    onToggleBuildItem: (BuildChecklistEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val isFa = LocalAppLanguage.current.isPersian()
    val tabs = listOf(
        CropType.POTATO.localizedName(isFa),
        CropType.ONION.localizedName(isFa),
        CropType.TOMATO.localizedName(isFa),
        CropType.BEANS.localizedName(isFa),
        CropType.SQUASH.localizedName(isFa),
        Strings.buildSoilTab.get(isFa)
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SectionHeader(
                    title = Strings.playbookTitle.get(isFa),
                    subtitle = "${activeZone.localizedName(isFa)} (${activeZone.localizedCities(isFa)})"
                )

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEachIndexed { idx, label ->
                        val chipColor = when (idx) {
                            0 -> cropAccentColor(CropType.POTATO)
                            1 -> cropAccentColor(CropType.ONION)
                            2 -> cropAccentColor(CropType.TOMATO)
                            3 -> cropAccentColor(CropType.BEANS)
                            4 -> cropAccentColor(CropType.SQUASH)
                            else -> OasisGreen
                        }
                        FilterChip(
                            selected = selectedIndex == idx,
                            onClick = { onSelectIndex(idx) },
                            label = { Text(label) },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("guide_tab_$idx"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = chipColor,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                when (selectedIndex) {
                    0 -> IranAgronomyData.cropGuides[CropType.POTATO]?.let { CropGuideBody(it, activeZone, completedGuideSteps, onToggleGuideStep, isFa) }
                    1 -> IranAgronomyData.cropGuides[CropType.ONION]?.let { CropGuideBody(it, activeZone, completedGuideSteps, onToggleGuideStep, isFa) }
                    2 -> IranAgronomyData.cropGuides[CropType.TOMATO]?.let { CropGuideBody(it, activeZone, completedGuideSteps, onToggleGuideStep, isFa) }
                    3 -> IranAgronomyData.cropGuides[CropType.BEANS]?.let { CropGuideBody(it, activeZone, completedGuideSteps, onToggleGuideStep, isFa) }
                    4 -> IranAgronomyData.cropGuides[CropType.SQUASH]?.let { CropGuideBody(it, activeZone, completedGuideSteps, onToggleGuideStep, isFa) }
                    else -> BuildChecklistAndSoilBody(buildChecklist, onToggleBuildItem, isFa)
                }
            }
        }
    }
}

@Composable
private fun CropGuideBody(
    guide: CropGuideData,
    zone: IranClimateZone,
    completedSteps: Set<String>,
    onToggleStep: (String) -> Unit,
    isFa: Boolean
) {
    val accent = cropAccentColor(guide.cropType)
    val softBg = cropSoftColor(guide.cropType)
    val doneStepsCount = guide.steps.count { "${guide.cropType.name}_${it.stepNumber}" in completedSteps }
    val stepProgress = if (guide.steps.isNotEmpty()) doneStepsCount.toFloat() / guide.steps.size else 0f

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (guide.cropType.imageRes != null) {
            Box(
                modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(24.dp))
            ) {
                BundledImage(resId = guide.cropType.imageRes, contentDescription = guide.headline, modifier = Modifier.fillMaxSize())
                Box(
                    modifier = Modifier.fillMaxSize().background(
                        Brush.verticalGradient(listOf(Color.Transparent, Color(0xFF1A1410).copy(alpha = 0.85f)))
                    )
                )
                Column(modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                    Text(
                        text = "${guide.cropType.localizedName(isFa)} • ${formatNum(guide.cropType.kcalPerKg, isFa)} kcal/kg",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFF4CC7C)
                    )
                    Text(guide.headline, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                }
            }
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = softBg,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "${guide.cropType.localizedName(isFa)} • ${formatNum(guide.cropType.kcalPerKg, isFa)} kcal/kg • Priority #${guide.cropType.droughtPriorityTier}",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                    Text(guide.headline, style = MaterialTheme.typography.headlineMedium, color = accent)
                }
            }
        }

        Text(guide.summary, style = MaterialTheme.typography.bodyLarge)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            GuideSpecRow(Icons.Rounded.Straighten, "Spacing", guide.targetSpacing, accent, softBg)
            GuideSpecRow(Icons.Rounded.LocalFlorist, "Soil Depth", guide.soilDepth, accent, softBg)
            GuideSpecRow(Icons.Rounded.WaterDrop, "Water Rule", guide.waterRule, Color(0xFF1F6F8B), Color(0xFFE1F1F7))
            GuideSpecRow(Icons.Rounded.Inventory2, "Storage", guide.storageTip, OasisGreen, MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
        }

        // Iran Climate Zone Matrix
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    if (isFa) "بهینه‌سازی اقلیم ${zone.localizedName(true)}" else "${zone.displayName} Optimization",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(guide.iranVarietyNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onTertiaryContainer)
                Text(
                    "• ${if (isFa) "زمان کاشت" else "Planting"}: ${zone.localizedPlanting(isFa)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    "• ${if (isFa) "سایه‌بان" else "Heat Shield"}: ${zone.localizedShade(isFa)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    "• ${if (isFa) "بازده تخمینی" else "Zone Yield Multiplier"}: ${zone.cyclesMultiplier}x/yr • ${if (isFa) "مصرف آب" else "Water"}: ${zone.waterMultiplier}x",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(Strings.stepsTitle.get(isFa), style = MaterialTheme.typography.titleLarge)
            Text(
                "${formatNum(doneStepsCount, isFa)}/${formatNum(guide.steps.size, isFa)}",
                style = MaterialTheme.typography.titleSmall,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
        LinearProgressIndicator(
            progress = { stepProgress },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
            color = accent,
            trackColor = softBg,
            strokeCap = StrokeCap.Round
        )

        guide.steps.forEach { step ->
            val stepKey = "${guide.cropType.name}_${step.stepNumber}"
            val isDone = stepKey in completedSteps
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleStep(stepKey) }
                    .testTag("guide_step_$stepKey"),
                shape = RoundedCornerShape(18.dp),
                color = if (isDone) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (isDone) accent.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (isDone) "Step done" else "Mark step complete",
                        tint = if (isDone) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(26.dp)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "${step.stepNumber}. ${step.title}",
                            style = MaterialTheme.typography.titleMedium,
                            textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                        )
                        Text(step.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Surface(shape = RoundedCornerShape(8.dp), color = softBg) {
                            Text("Tip: ${step.metricTip}", style = MaterialTheme.typography.labelSmall, color = accent, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                    Text(Strings.avoidMistakes.get(isFa), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                }
                guide.commonMistakes.forEach { mistake ->
                    Text("• $mistake", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }
        }
    }
}

@Composable
private fun BuildChecklistAndSoilBody(
    checklist: List<BuildChecklistEntity>,
    onToggleItem: (BuildChecklistEntity) -> Unit,
    isFa: Boolean
) {
    val doneCount = checklist.count { it.isCompleted }
    val totalCount = checklist.size.coerceAtLeast(1)
    val progress = doneCount.toFloat() / totalCount

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Step-by-Step Build Progress Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Construction, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(Strings.buildSoilTab.get(isFa), style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        "${formatNum(doneCount, isFa)}/${formatNum(totalCount, isFa)}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(5.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surface,
                    strokeCap = StrokeCap.Round
                )
            }
        }

        checklist.forEach { item ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleItem(item) }
                    .testTag("build_item_${item.id}"),
                shape = RoundedCornerShape(18.dp),
                color = if (item.isCompleted) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (item.isCompleted) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = if (item.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (item.isCompleted) "Acquired" else "Mark acquired",
                        tint = if (item.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(6.dp))
                            Surface(shape = RoundedCornerShape(50.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                                Text(item.quantityLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                            }
                        }
                        Text("Cheap swap: ${item.swapTip}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // DIY Soil Mix Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(Strings.soilRecipeTitle.get(isFa), style = MaterialTheme.typography.titleLarge)
                Row(modifier = Modifier.fillMaxWidth().height(16.dp).clip(RoundedCornerShape(8.dp))) {
                    Box(modifier = Modifier.weight(0.50f).fillMaxSize().background(Color(0xFF7B5B3E)))
                    Box(modifier = Modifier.weight(0.30f).fillMaxSize().background(OasisGreen))
                    Box(modifier = Modifier.weight(0.15f).fillMaxSize().background(SaffronOchre))
                    Box(modifier = Modifier.weight(0.05f).fillMaxSize().background(Terracotta))
                }
                val barColors = listOf(Color(0xFF7B5B3E), OasisGreen, SaffronOchre, Terracotta)
                IranAgronomyData.diySoilRecipe.forEachIndexed { idx, layer ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                        Box(modifier = Modifier.padding(top = 4.dp).size(10.dp).clip(CircleShape).background(barColors[idx]))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${layer.partPercent}% ${layer.ingredient}", style = MaterialTheme.typography.titleSmall)
                            Text(layer.purpose, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Drought Emergency Plan
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = DroughtBg,
            border = BorderStroke(1.dp, DroughtRed.copy(alpha = 0.35f))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = DroughtRed)
                    Text(Strings.droughtGuideTitle.get(isFa), style = MaterialTheme.typography.titleMedium, color = DroughtRed)
                }
                IranAgronomyData.droughtEmergencyRules.forEach { (title, body) ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(title, style = MaterialTheme.typography.titleSmall, color = DroughtRed)
                        Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        // Persian Calendar
        Text(Strings.seasonalCalendar.get(isFa), style = MaterialTheme.typography.titleLarge)
        IranAgronomyData.defaultSeasonalTips.forEach { (season, tip) ->
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(season, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                    Text(tip, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun GuideSpecRow(icon: ImageVector, label: String, value: String, accent: Color, bgColor: Color) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = bgColor.copy(alpha = 0.72f)) {
        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = accent)
                Text(value, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
