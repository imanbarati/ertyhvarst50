package com.example.ui.screens.tools

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.RocketLaunch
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CropType
import com.example.data.GardenMetrics
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.Strings
import com.example.ui.i18n.formatDecimal
import com.example.ui.i18n.formatNum
import com.example.ui.i18n.isPersian
import com.example.ui.theme.OasisGreen
import com.example.ui.theme.SaffronOchre
import com.example.ui.theme.TomatoCrimson
import kotlin.math.roundToInt

private enum class HabitatPreset(
    val labelEn: String,
    val labelFa: String,
    val gravityLabel: String,
    val footprintM2: Float,
    val verticalTiers: Int,
    val waterRecyclePct: Int,
    val ledHoursPerDay: Int,
    val targetPpfd: String,
    val noteEn: String,
    val noteFa: String
) {
    EARTH_50(
        labelEn = "50m² Courtyard",
        labelFa = "حیاط ۵۰ متری",
        gravityLabel = "1.00 g",
        footprintM2 = 50f,
        verticalTiers = 4,
        waterRecyclePct = 45,
        ledHoursPerDay = 0,
        targetPpfd = "Natural Sun",
        noteEn = "Outdoor sunlight with 35–40% summer shade net, drip drum & compost loop.",
        noteFa = "نور طبیعی با سایه‌بان تابستانی ۳۵ تا ۴۰٪، آبیاری قطره‌ای و چرخه کمپوست."
    ),
    INDOOR_4(
        labelEn = "4m² Indoor / Balcony",
        labelFa = "فضای بسته ۴ متری",
        gravityLabel = "1.00 g",
        footprintM2 = 4f,
        verticalTiers = 5,
        waterRecyclePct = 82,
        ledHoursPerDay = 14,
        targetPpfd = "450–650 µmol",
        noteEn = "Compact apartment rack using vertical LED bars, coco-perlite mix, drip catch trays & hand-pollination for tomatoes.",
        noteFa = "قفسه عمودی آپارتمانی با چراغ رشد LED، بستر سبک، سینی برگشت آب و گرده‌افشانی دستی گوجه."
    ),
    MOON_POD(
        labelEn = "Moon Pod (Regolith)",
        labelFa = "کپسول ماه",
        gravityLabel = "0.165 g",
        footprintM2 = 12f,
        verticalTiers = 6,
        waterRecyclePct = 95,
        ledHoursPerDay = 14,
        targetPpfd = "550–750 µmol",
        noteEn = "Pressurized lunar habitat: 14-day lunar night demands LED arrays, sealed root chambers to keep water from floating, washed regolith + composted waste.",
        noteFa = "زیستگاه فشرده ماه: شب ۱۴ روزه نیاز به LED دارد؛ محفظه بسته ریشه و بازیافت ۹۵٪ آب حیاتی است."
    ),
    MARS_DOME(
        labelEn = "Mars Dome",
        labelFa = "گنبد مریخ",
        gravityLabel = "0.38 g",
        footprintM2 = 24f,
        verticalTiers = 5,
        waterRecyclePct = 92,
        ledHoursPerDay = 16,
        targetPpfd = "600–800 µmol",
        noteEn = "Martian sunlight is ~43% of Earth: hybrid translucent dome + red/blue LEDs. Must wash toxic perchlorates from soil before growing potatoes & beans.",
        noteFa = "نور خورشید در مریخ ۴۳٪ زمین است؛ ترکیب نور طبیعی و LED و شست‌وشوی نمک‌های پرکلرات خاک الزامی است."
    )
}

@Composable
fun HabitatSurvivalView(
    metrics: GardenMetrics,
    familySize: Int,
    modifier: Modifier = Modifier
) {
    val isFa = LocalAppLanguage.current.isPersian()
    var preset by remember { mutableStateOf(HabitatPreset.MOON_POD) }

    // Real nutrition-grounded survival triad ("Don't Starve" style Energy / Immunity / Freshness)
    val energyPct = ((metrics.dailyKcal.toFloat() / (familySize * 2000f).coerceAtLeast(2000f)) * 100f).coerceIn(0f, 100f)
    val immunityPct = (((metrics.tomatoKgPerYear + metrics.onionKgPerYear + metrics.squashKgPerYear) / (familySize * 90f).coerceAtLeast(90f)) * 100f).coerceIn(0f, 100f)
    val moraleFreshPct = (((metrics.totalStacks.coerceAtMost(28) / 28f) * 65f) + (if (metrics.pantryDaysForFamily >= 14) 35f else metrics.pantryDaysForFamily * 2.5f)).coerceIn(0f, 100f)

    // Closed-loop pod sizing estimates
    val usableArea = preset.footprintM2 * 0.65f
    val growAreaStacked = usableArea * preset.verticalTiers
    val rawWaterLPerDay = growAreaStacked * 2.2f
    val netWaterLostLPerDay = rawWaterLPerDay * (1f - preset.waterRecyclePct / 100f)
    val estPodKgPerYear = growAreaStacked * 11.5f
    val estLedWatts = if (preset.ledHoursPerDay == 0) 0 else (growAreaStacked * 32f).roundToInt()

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Closed-Loop Survival Triad (Energy / Immunity / Fresh Morale)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    if (isFa) "سه ستون بقا (تغذیه واقعی)" else "Household Survival Triad",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    if (isFa) {
                        "الهام‌گرفته از بازی‌های بقا، اما بر پایه تغذیه واقعی: کالری (انرژی)، ویتامین و ایمنی (سلامت)، و غذای تازه و تنوع (روحیه)."
                    } else {
                        "Don't-Starve-inspired survival gauges powered by real nutrition from your active stacked boxes & stored pantry rations."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TriadBarRow(
                    icon = Icons.Rounded.Bolt,
                    label = if (isFa) "انرژی / کالری (سیب‌زمینی و لوبیا)" else "Hunger / Energy (Potatoes & Beans)",
                    percent = energyPct,
                    color = SaffronOchre,
                    isFa = isFa
                )
                TriadBarRow(
                    icon = Icons.Rounded.Favorite,
                    label = if (isFa) "سلامت / ایمنی (گوجه، پیاز، کدو)" else "Health / Immunity (Tomato, Onion, Squash)",
                    percent = immunityPct,
                    color = TomatoCrimson,
                    isFa = isFa
                )
                TriadBarRow(
                    icon = Icons.Rounded.Mood,
                    label = if (isFa) "روحیه / تازگی و ذخیره انبار" else "Morale / Freshness & Reserve",
                    percent = moraleFreshPct,
                    color = OasisGreen,
                    isFa = isFa
                )
            }
        }

        // Habitat Preset Selector (Earth / Tight Indoor / Moon / Mars)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.RocketLaunch, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Text(Strings.habitatTitle.get(isFa), style = MaterialTheme.typography.titleMedium)
                }

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HabitatPreset.entries.forEach { option ->
                        FilterChip(
                            selected = preset == option,
                            onClick = { preset = option },
                            label = { Text(if (isFa) option.labelFa else option.labelEn) },
                            modifier = Modifier.minimumInteractiveComponentSize(),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Text(
                    if (isFa) preset.noteFa else preset.noteEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HabitatMetricBox(
                        label = if (isFa) "جاذبه" else "Gravity",
                        value = preset.gravityLabel,
                        modifier = Modifier.weight(1f)
                    )
                    HabitatMetricBox(
                        label = if (isFa) "سطح عمودی" else "Stacked Area",
                        value = "${formatDecimal(growAreaStacked, isFa, 0)} m²",
                        modifier = Modifier.weight(1f)
                    )
                    HabitatMetricBox(
                        label = if (isFa) "برداشت/سال" else "Est. Yield",
                        value = "${formatNum(estPodKgPerYear.roundToInt(), isFa)} kg",
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HabitatMetricBox(
                        label = if (isFa) "بازیافت آب" else "Water Loop",
                        value = "${formatNum(preset.waterRecyclePct, isFa)}%",
                        modifier = Modifier.weight(1f)
                    )
                    HabitatMetricBox(
                        label = if (isFa) "آب تازه روزانه" else "Net Water/d",
                        value = "${formatDecimal(netWaterLostLPerDay, isFa, 1)} L",
                        modifier = Modifier.weight(1f)
                    )
                    HabitatMetricBox(
                        label = if (isFa) "نور LED" else "LED Hours",
                        value = if (preset.ledHoursPerDay == 0) "Sun" else "${preset.ledHoursPerDay}h",
                        modifier = Modifier.weight(1f)
                    )
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.LightMode, contentDescription = null, tint = SaffronOchre, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (preset.ledHoursPerDay == 0) {
                                if (isFa) "تأمین نور خورشید طبیعی • بدون نیاز به برق" else "Powered by natural sunlight • Zero grow-light electricity"
                            } else {
                                if (isFa) "هدف نوری: ${preset.targetPpfd} • توان تقریبی LED: ${formatNum(estLedWatts, true)} وات" else "Target PPFD: ${preset.targetPpfd} • Approx LED load: $estLedWatts W"
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        // Tight Indoor / Off-World Protocol Checklist
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    if (isFa) "اصول کلیدی کشت در فضای بسته و بسیار کوچک" else "Zero-Waste Indoor & Off-World Rules",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                val bullets = if (isFa) listOf(
                    "• گرده‌افشانی دستی گوجه: بدون باد یا زنبور، هر روز صبح شاخه‌های گل‌دار را آرام تکان دهید.",
                    "• استفاده از ارقام پاکوتاه (Dwarf) برای فضای زیر ۱.۸ متر تا نیاز به هرس سنگین کاهش یابد.",
                    "• چرخه بسته آب: رطوبت تبخیرشده برگ‌ها روی دیواره سرد جمع و دوباره پای ریشه هدایت می‌شود.",
                    "• ترکیب نور ۶۶۰ نانومتر (قرمز) + آبی برای غده‌زایی سیب‌زمینی و میوه‌دهی گوجه."
                ) else listOf(
                    "• Hand-pollinate tomatoes: With no wind or bees indoors, gently vibrate flowering trusses every morning.",
                    "• Choose compact cultivars: Dwarf/determinate potatoes & bush beans double yield inside <2 m ceiling height.",
                    "• Condensate recovery: Sealed rooms capture leaf transpiration water and return 90%+ straight to root trays.",
                    "• Spectrum ratio: Red (660 nm) + Blue (450 nm) full-spectrum LEDs trigger potato tuberization & heavy fruit set."
                )
                bullets.forEach { b ->
                    Text(b, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
    }
}

@Composable
private fun TriadBarRow(icon: ImageVector, label: String, percent: Float, color: Color, isFa: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(modifier = Modifier.size(22.dp).clip(CircleShape).background(color.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(13.dp))
                }
                Text(label, style = MaterialTheme.typography.labelMedium)
            }
            Text("${formatNum(percent.roundToInt(), isFa)}%", style = MaterialTheme.typography.labelLarge, color = color, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { (percent / 100f).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.15f),
            strokeCap = StrokeCap.Round
        )
    }
}

@Composable
private fun HabitatMetricBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
