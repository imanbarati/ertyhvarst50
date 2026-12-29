package com.example.ui.screens.tools

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CropType
import com.example.data.IranClimateZone
import com.example.ui.components.MetricStatCard
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.Strings
import com.example.ui.i18n.formatDecimal
import com.example.ui.i18n.formatNum
import com.example.ui.i18n.isPersian
import com.example.ui.theme.OasisGreen
import com.example.ui.theme.OnionPlum
import com.example.ui.theme.OnionSoft
import com.example.ui.theme.PotatoGold
import com.example.ui.theme.PotatoSoft
import com.example.ui.theme.SaffronOchre
import com.example.ui.theme.Terracotta
import com.example.ui.theme.TomatoCrimson
import com.example.ui.theme.TomatoSoft
import kotlin.math.floor
import kotlin.math.roundToInt

private data class BoxPreset(val label: String, val lengthCm: Int, val widthCm: Int, val heightCm: Int)

@Composable
fun SoilYieldCalculatorView(
    zone: IranClimateZone,
    defaultAreaSqm: Int,
    defaultTiers: Int,
    modifier: Modifier = Modifier
) {
    val isFa = LocalAppLanguage.current.isPersian()

    val presets = remember(isFa) {
        listOf(
            BoxPreset(if (isFa) "استاندارد ۸۰×۶۰×۲۲" else "Crate 80×60×22", 80, 60, 22),
            BoxPreset(if (isFa) "بالکن ۶۰×۴۰×۲۰" else "Indoor 60×40×20", 60, 40, 20),
            BoxPreset(if (isFa) "عمیق ۱۰۰×۶۰×۲۸" else "Deep 100×60×28", 100, 60, 28)
        )
    }

    var areaSqm by remember(defaultAreaSqm) { mutableIntStateOf(defaultAreaSqm.coerceIn(4, 100)) }
    var lengthCm by remember { mutableIntStateOf(80) }
    var widthCm by remember { mutableIntStateOf(60) }
    var heightCm by remember { mutableIntStateOf(22) }
    var tiersPerStack by remember(defaultTiers) { mutableIntStateOf(defaultTiers.coerceIn(1, 5)) }
    var potatoShare by remember { mutableFloatStateOf(0.55f) }
    var onionShare by remember { mutableFloatStateOf(0.25f) }

    val tomatoShare = (1f - potatoShare - onionShare).coerceAtLeast(0.05f)

    // Usable footprint = ~62% after walking aisles & airflow gaps (70cm corridors)
    val boxFootprintM2 = (lengthCm / 100f) * (widthCm / 100f)
    val slotFootprintM2 = boxFootprintM2 * 1.32f // spacing & edge clearance
    val usableAreaM2 = areaSqm * 0.62f
    val maxStacks = floor(usableAreaM2 / slotFootprintM2.coerceAtLeast(0.15f)).toInt().coerceAtLeast(1)
    val totalBoxes = maxStacks * tiersPerStack

    // Soil volume per box filled ~88% (leave rim for drip/mulch)
    val soilLitersPerBox = (lengthCm * widthCm * (heightCm * 0.88f)) / 1000f
    val totalSoilLiters = soilLitersPerBox * totalBoxes
    val totalSoilM3 = totalSoilLiters / 1000f
    val soilBags25L = kotlin.math.ceil(totalSoilLiters / 25f).toInt()

    // Estimated wood plank perimeter length per box (3 horizontal slats + corner posts)
    val perimeterM = 2f * ((lengthCm + widthCm) / 100f)
    val totalTimberMeters = perimeterM * 2.5f * totalBoxes

    // Exact area-weighted yield calculations for Potatoes, Onions, Tomatoes
    val scaleFromStandardBox = (boxFootprintM2 / 0.48f).coerceIn(0.35f, 2.2f)
    val potatoBoxes = (totalBoxes * potatoShare).roundToInt()
    val onionBoxes = (totalBoxes * onionShare).roundToInt()
    val tomatoBoxes = (totalBoxes - potatoBoxes - onionBoxes).coerceAtLeast(0)

    val potatoKgYr = potatoBoxes * CropType.POTATO.baseYieldKgPerTierPerCycle * scaleFromStandardBox * zone.cyclesMultiplier
    val onionKgYr = onionBoxes * CropType.ONION.baseYieldKgPerTierPerCycle * scaleFromStandardBox * zone.cyclesMultiplier
    val tomatoKgYr = tomatoBoxes * CropType.TOMATO.baseYieldKgPerTierPerCycle * scaleFromStandardBox * zone.cyclesMultiplier
    val totalKgYr = potatoKgYr + onionKgYr + tomatoKgYr
    val totalKcalYr = (
        potatoKgYr * CropType.POTATO.kcalPerKg +
            onionKgYr * CropType.ONION.kcalPerKg +
            tomatoKgYr * CropType.TOMATO.kcalPerKg
        ).toLong()
    val dailyKcal = (totalKcalYr / 365L).toInt()

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Preset Chips
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(Strings.calcBoxPreset.get(isFa), style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { preset ->
                        FilterChip(
                            selected = lengthCm == preset.lengthCm && widthCm == preset.widthCm && heightCm == preset.heightCm,
                            onClick = {
                                lengthCm = preset.lengthCm
                                widthCm = preset.widthCm
                                heightCm = preset.heightCm
                            },
                            label = { Text(preset.label) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }

                CalcSliderRow(
                    label = if (isFa) "مساحت فضا (متر مربع)" else "Growing Space Area",
                    valueText = "${formatNum(areaSqm, isFa)} m²",
                    value = areaSqm.toFloat(),
                    range = 4f..100f,
                    onValueChange = { areaSqm = it.roundToInt() },
                    tag = "calc_area_slider"
                )
                CalcSliderRow(
                    label = if (isFa) "طول جعبه" else "Box Length",
                    valueText = "${formatNum(lengthCm, isFa)} cm",
                    value = lengthCm.toFloat(),
                    range = 40f..140f,
                    onValueChange = { lengthCm = (it / 5f).roundToInt() * 5 }
                )
                CalcSliderRow(
                    label = if (isFa) "عرض جعبه" else "Box Width",
                    valueText = "${formatNum(widthCm, isFa)} cm",
                    value = widthCm.toFloat(),
                    range = 30f..90f,
                    onValueChange = { widthCm = (it / 5f).roundToInt() * 5 }
                )
                CalcSliderRow(
                    label = if (isFa) "ارتفاع هر جعبه" else "Box Height",
                    valueText = "${formatNum(heightCm, isFa)} cm",
                    value = heightCm.toFloat(),
                    range = 15f..35f,
                    onValueChange = { heightCm = it.roundToInt() }
                )
                CalcSliderRow(
                    label = if (isFa) "تعداد طبقه روی هم" else "Stacked Tiers High",
                    valueText = "${formatNum(tiersPerStack, isFa)} (${formatNum(tiersPerStack * heightCm, isFa)} cm)",
                    value = tiersPerStack.toFloat(),
                    range = 1f..5f,
                    onValueChange = { tiersPerStack = it.roundToInt() }
                )
            }
        }

        // Key Computed Outputs
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricStatCard(
                label = Strings.calcExactSoil.get(isFa),
                value = formatDecimal(totalSoilM3, isFa, 2),
                unit = "m³ (${formatNum(totalSoilLiters.roundToInt(), isFa)} L)",
                icon = Icons.Rounded.Layers,
                accentColor = MaterialTheme.colorScheme.secondary,
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.weight(1f)
            )
            MetricStatCard(
                label = if (isFa) "تعداد جعبه / ستون" else "Total Boxes",
                value = formatNum(totalBoxes, isFa),
                unit = "${formatNum(maxStacks, isFa)} ${if (isFa) "ستون" else "stacks"}",
                icon = Icons.Rounded.Straighten,
                accentColor = MaterialTheme.colorScheme.primary,
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.weight(1f)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricStatCard(
                label = Strings.annualYield.get(isFa),
                value = formatNum(totalKgYr.roundToInt(), isFa),
                unit = "kg/yr",
                icon = Icons.Rounded.Agriculture,
                accentColor = OasisGreen,
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.weight(1f)
            )
            MetricStatCard(
                label = Strings.foodEnergy.get(isFa),
                value = formatNum(dailyKcal, isFa),
                unit = "kcal/day",
                icon = Icons.Rounded.Bolt,
                accentColor = SaffronOchre,
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.weight(1f)
            )
        }

        // Crop Allocation & Exact Yield Breakdown
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(Strings.calcYieldEst.get(isFa), style = MaterialTheme.typography.titleMedium)

                CalcSliderRow(
                    label = "${CropType.POTATO.localizedName(isFa)} (${formatNum((potatoShare * 100).roundToInt(), isFa)}%)",
                    valueText = "${formatNum(potatoBoxes, isFa)} ${if (isFa) "جعبه" else "box"}",
                    value = potatoShare,
                    range = 0.25f..0.75f,
                    onValueChange = {
                        potatoShare = it
                        if (potatoShare + onionShare > 0.92f) onionShare = 0.92f - potatoShare
                    }
                )
                CalcSliderRow(
                    label = "${CropType.ONION.localizedName(isFa)} (${formatNum((onionShare * 100).roundToInt(), isFa)}%)",
                    valueText = "${formatNum(onionBoxes, isFa)} ${if (isFa) "جعبه" else "box"}",
                    value = onionShare,
                    range = 0.10f..0.55f,
                    onValueChange = {
                        onionShare = it.coerceAtMost(0.92f - potatoShare)
                    }
                )

                // Proportion bar
                Row(modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp))) {
                    Box(Modifier.weight(potatoShare).fillMaxSize().background(PotatoGold))
                    Box(Modifier.weight(onionShare).fillMaxSize().background(OnionPlum))
                    Box(Modifier.weight(tomatoShare).fillMaxSize().background(TomatoCrimson))
                }

                CropCalcResultRow(CropType.POTATO.localizedName(isFa), potatoBoxes, potatoKgYr, PotatoGold, PotatoSoft, isFa)
                CropCalcResultRow(CropType.ONION.localizedName(isFa), onionBoxes, onionKgYr, OnionPlum, OnionSoft, isFa)
                CropCalcResultRow(CropType.TOMATO.localizedName(isFa), tomatoBoxes, tomatoKgYr, TomatoCrimson, TomatoSoft, isFa)
            }
        }

        // Exact DIY Soil Mix Quantities & Wood Lumber Estimate
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    if (isFa) "مقادیر دقیق خاک و چوب برای ${formatNum(totalBoxes, true)} جعبه" else "Exact Soil Mix & Timber Needed",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text("• ${if (isFa) "خاک باغچه (۵۰٪)" else "Loamy topsoil (50%)"}: ${formatNum((totalSoilLiters * 0.50f).roundToInt(), isFa)} L")
                Text("• ${if (isFa) "کمپوست / کود پوسیده (۳۰٪)" else "Aged compost / manure (30%)"}: ${formatNum((totalSoilLiters * 0.30f).roundToInt(), isFa)} L")
                Text("• ${if (isFa) "شن درشت یا مقوا (۱۵٪)" else "Coarse sand / fiber (15%)"}: ${formatNum((totalSoilLiters * 0.15f).roundToInt(), isFa)} L")
                Text("• ${if (isFa) "برگ خشک، خاکستر چوب (۵٪)" else "Leaves, ash & eggshell (5%)"}: ${formatNum((totalSoilLiters * 0.05f).roundToInt(), isFa)} L")
                Text(
                    text = if (isFa) {
                        "معادل ≈ ${formatNum(soilBags25L, true)} کیسه ۲۵ لیتری • چوب مورد نیاز: ≈ ${formatNum(totalTimberMeters.roundToInt(), true)} متر طولی"
                    } else {
                        "≈ $soilBags25L standard 25L bags • Est. wood slats: ≈ ${totalTimberMeters.roundToInt()} linear meters"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = if (isFa) {
                        "حجم هر جعبه: ${formatDecimal(soilLitersPerBox, true)} لیتر (${formatNum(lengthCm, true)}×${formatNum(widthCm, true)}×${formatNum(heightCm, true)} سانتی‌متر)"
                    } else {
                        "Per box fill volume: ${formatDecimal(soilLitersPerBox, false)} L (${lengthCm}×${widthCm}×${heightCm} cm at 88% fill)"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun CalcSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    tag: String? = null
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text(valueText, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            modifier = if (tag != null) Modifier.testTag(tag) else Modifier
        )
    }
}

@Composable
private fun CropCalcResultRow(name: String, boxes: Int, kgYr: Float, accent: Color, softBg: Color, isFa: Boolean) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), color = softBg) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("$name (${formatNum(boxes, isFa)})", style = MaterialTheme.typography.titleSmall, color = accent)
            Text("${formatNum(kgYr.roundToInt(), isFa)} kg/yr", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = accent)
        }
    }
}
