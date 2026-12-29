package com.example.ui.screens.tools

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.Strings
import com.example.ui.i18n.formatDecimal
import com.example.ui.i18n.formatNum
import com.example.ui.i18n.isPersian
import com.example.ui.sensors.rememberGardenSensorSnapshot
import com.example.ui.theme.DroughtRed
import com.example.ui.theme.OasisGreen
import com.example.ui.theme.SaffronOchre
import com.example.ui.theme.Terracotta
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun SensorSuiteView(modifier: Modifier = Modifier) {
    val isFa = LocalAppLanguage.current.isPersian()
    val sensor = rememberGardenSensorSnapshot()

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Real Light Sensor (Lux) for Sun vs Indoor LED
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.LightMode, contentDescription = null, tint = SaffronOchre)
                        Text(Strings.sensorsLight.get(isFa), style = MaterialTheme.typography.titleMedium)
                    }
                    SensorStatusChip(available = sensor.hasLightSensor, isFa = isFa)
                }

                if (sensor.hasLightSensor) {
                    val lux = sensor.lightLux.roundToInt()
                    val verdict = when {
                        lux >= 20000 -> if (isFa) "آفتاب کامل • عالی برای گوجه، سیب‌زمینی و پیاز" else "Full Sun • Ideal for Tomatoes, Potatoes & Onions"
                        lux >= 8000 -> if (isFa) "نیم‌سایه • مناسب پیاز و سبزی برگی (گوجه نیاز به نور بیشتر دارد)" else "Partial Sun • Good for Onions/Greens; add light for Tomatoes"
                        lux >= 1500 -> if (isFa) "نور داخلی کم • برای کشت آپارتمانی/کپسول از LED کامل استفاده کنید" else "Low Indoor Light • Add full-spectrum grow LEDs for tubers/fruit"
                        else -> if (isFa) "تاریک / سایه سنگین • مناسب انبار سیب‌زمینی و پیاز، نه رشد" else "Dark Spot • Good for potato/onion curing storage, not growing"
                    }
                    Text(
                        text = "${formatNum(lux, isFa)} lux",
                        style = MaterialTheme.typography.displayMedium,
                        color = SaffronOchre
                    )
                    LinearProgressIndicator(
                        progress = { (sensor.lightLux / 35000f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                        color = if (lux >= 15000) OasisGreen else SaffronOchre,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        strokeCap = StrokeCap.Round
                    )
                    Text(verdict, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Text(
                        text = if (isFa) "سنسور نور سخت‌افزاری روی این گوشی/شبیه‌ساز موجود نیست." else "No hardware light sensor detected on this device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 2. Real Compass + Box Level side-by-side cards
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            // South-Sun Compass
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Explore, contentDescription = null, tint = Terracotta, modifier = Modifier.size(16.dp))
                        Text(if (isFa) "قطب‌نما" else "Compass", style = MaterialTheme.typography.titleSmall)
                    }
                    if (sensor.hasCompass) {
                        Canvas(modifier = Modifier.size(110.dp)) {
                            val r = size.minDimension / 2f - 4.dp.toPx()
                            val c = Offset(size.width / 2f, size.height / 2f)
                            drawCircle(Color(0xFFF3EEE3), r, c)
                            drawCircle(Terracotta.copy(alpha = 0.5f), r, c, style = Stroke(2.dp.toPx()))
                            // Rotate needle opposite to phone azimuth so red points North, orange points South sun
                            rotate(degrees = -sensor.azimuthDeg, pivot = c) {
                                // North pointer
                                drawLine(Terracotta, c, Offset(c.x, c.y - r + 10.dp.toPx()), 4.dp.toPx(), StrokeCap.Round)
                                // South sun pointer
                                drawLine(SaffronOchre, c, Offset(c.x, c.y + r - 10.dp.toPx()), 4.dp.toPx(), StrokeCap.Round)
                            }
                            drawCircle(Color(0xFF1F1B16), 5.dp.toPx(), c)
                        }
                        Text(
                            text = "${formatNum(sensor.azimuthDeg.roundToInt(), isFa)}° ${if (isFa) sensor.cardinalDirectionFa else sensor.cardinalDirection}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isFa) "نارنجی = خورشید جنوب" else "Gold = South Sun",
                            style = MaterialTheme.typography.labelSmall,
                            color = SaffronOchre
                        )
                    } else {
                        Text(
                            if (isFa) "قطب‌نما موجود نیست" else "Unavailable",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Crate Stack Level Bubble
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (sensor.isStackLevel) 1.5.dp else 1.dp,
                    color = if (sensor.isStackLevel) OasisGreen else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(if (isFa) "تراز جعبه" else "Box Level", style = MaterialTheme.typography.titleSmall)
                    if (sensor.hasAccelerometer) {
                        Canvas(modifier = Modifier.size(110.dp)) {
                            val r = size.minDimension / 2f - 4.dp.toPx()
                            val c = Offset(size.width / 2f, size.height / 2f)
                            drawCircle(Color(0xFFF3EEE3), r, c)
                            drawCircle(if (sensor.isStackLevel) OasisGreen else DroughtRed, r, c, style = Stroke(2.dp.toPx()))
                            drawCircle(Color.Gray.copy(alpha = 0.4f), r * 0.28f, c, style = Stroke(1.dp.toPx()))
                            val maxOffset = r - 12.dp.toPx()
                            val bx = (c.x + (sensor.rollDeg / 25f).coerceIn(-1f, 1f) * maxOffset)
                            val by = (c.y + (sensor.pitchDeg / 25f).coerceIn(-1f, 1f) * maxOffset)
                            drawCircle(if (sensor.isStackLevel) OasisGreen else SaffronOchre, 10.dp.toPx(), Offset(bx, by))
                        }
                        Text(
                            text = if (sensor.isStackLevel) {
                                if (isFa) "کاملاً تراز ✓" else "LEVEL ✓"
                            } else {
                                "P ${formatDecimal(sensor.pitchDeg, isFa, 0)}° R ${formatDecimal(sensor.rollDeg, isFa, 0)}°"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = if (sensor.isStackLevel) OasisGreen else DroughtRed,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isFa) "برای چیدمان ۴ طبقه" else "Safe 4-tier stack",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            if (isFa) "شتاب‌سنج موجود نیست" else "Unavailable",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 3. Hardware Microclimate Sensors (Honest availability display)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(Strings.sensorsClimate.get(isFa), style = MaterialTheme.typography.titleMedium)
                EnvironmentSensorRow(
                    icon = Icons.Rounded.Thermostat,
                    label = if (isFa) "دمای محیط" else "Ambient Temperature",
                    valueText = if (sensor.hasTempSensor) "${formatDecimal(sensor.ambientTempC, isFa, 1)} °C" else null,
                    isFa = isFa
                )
                EnvironmentSensorRow(
                    icon = Icons.Rounded.WaterDrop,
                    label = if (isFa) "رطوبت نسبی" else "Relative Humidity",
                    valueText = if (sensor.hasHumiditySensor) "${formatDecimal(sensor.relativeHumidityPct, isFa, 0)} %" else null,
                    isFa = isFa
                )
                EnvironmentSensorRow(
                    icon = Icons.Rounded.Speed,
                    label = if (isFa) "فشار هوا (بارومتر)" else "Barometric Pressure",
                    valueText = if (sensor.hasPressureSensor) "${formatDecimal(sensor.pressureHpa, isFa, 0)} hPa" else null,
                    isFa = isFa
                )
                Text(
                    text = if (isFa) {
                        "همه خوانش‌ها مستقیماً از سخت‌افزار گوشی شما هستند. اگر سنسوری روی گوشی نباشد، مقدار جعلی نمایش داده نمی‌شود."
                    } else {
                        "All values stream live from real device hardware. Missing sensors are reported honestly with zero simulated readings."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Positioning Advice Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
        ) {
            Text(
                text = if (isFa) {
                    "راهنمای استفاده در حیاط یا فضای بسته: گوشی را صاف روی جعبه پایینی بگذارید تا تراز سبز شود، سپس با قطب‌نما، گوجه‌فرنگی‌های بلند را در لبه شمالی قرار دهید تا نور جنوب را از سیب‌زمینی و پیاز نگیرند."
                } else {
                    "Quick field check: Lay phone flat on each base crate until Level turns green (<2.5°). Face the compass South so tall tomato trellises go on the North edge and never shade lower potato or onion tiers."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.padding(14.dp)
            )
        }
    }
}

@Composable
private fun EnvironmentSensorRow(
    icon: ImageVector,
    label: String,
    valueText: String?,
    isFa: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
        if (valueText != null) {
            Text(valueText, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = OasisGreen)
        } else {
            SensorStatusChip(available = false, isFa = isFa)
        }
    }
}

@Composable
private fun SensorStatusChip(available: Boolean, isFa: Boolean) {
    Surface(
        shape = RoundedCornerShape(50.dp),
        color = if (available) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Text(
            text = when {
                available && isFa -> "زنده"
                available -> "Live"
                isFa -> "موجود نیست"
                else -> "Not on device"
            },
            style = MaterialTheme.typography.labelSmall,
            color = if (available) OasisGreen else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
