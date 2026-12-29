package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.CropType
import com.example.data.TaskCategory
import com.example.data.local.DailyTaskEntity
import com.example.data.local.HarvestEntryEntity
import com.example.data.local.PantryItemEntity
import com.example.ui.components.CropPillBadge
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
import com.example.viewmodel.GardenUiState
import com.example.viewmodel.GardenViewModel
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    state: GardenUiState,
    subTabIndex: Int,
    onSelectSubTab: (Int) -> Unit,
    onToggleTask: (DailyTaskEntity) -> Unit,
    onAddTask: (String, String, TaskCategory, CropType?) -> Unit,
    onDeleteTask: (DailyTaskEntity) -> Unit,
    onResetTasks: () -> Unit,
    onAddHarvest: (CropType, Float, String, String) -> Unit,
    onDeleteHarvest: (HarvestEntryEntity) -> Unit,
    onAddWaterLog: (Int, String) -> Unit,
    onAddPantryItem: (CropType, String, Float, Int, String, Int) -> Unit,
    onAdjustPantryQty: (PantryItemEntity, Float) -> Unit,
    onDeletePantryItem: (PantryItemEntity) -> Unit,
    onSetReminders: (Boolean, Int, Int) -> Unit,
    onTestReminder: () -> Unit,
    onExportJson: suspend () -> String,
    onImportJson: suspend (String) -> Boolean,
    onBuildShareText: () -> String,
    modifier: Modifier = Modifier
) {
    val isFa = LocalAppLanguage.current.isPersian()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showAddTaskSheet by remember { mutableStateOf(false) }
    var showAddHarvestSheet by remember { mutableStateOf(false) }
    var showAddPantrySheet by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onSetReminders(true, state.settings.reminderHour, state.settings.reminderMinute)
            Toast.makeText(context, if (isFa) "یادآور آفلاین فعال شد" else "Offline dawn reminder enabled", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, if (isFa) "مجوز اعلان رد شد" else "Notification permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    val createBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = onExportJson()
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                }.onSuccess {
                    Toast.makeText(context, if (isFa) "پشتیبان JSON ذخیره شد" else "Backup saved successfully", Toast.LENGTH_SHORT).show()
                }.onFailure {
                    Toast.makeText(context, if (isFa) "خطا در ذخیره فایل" else "Failed to save backup", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val openBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val text = runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }.getOrNull()
                if (text != null && onImportJson(text)) {
                    Toast.makeText(context, if (isFa) "اطلاعات با موفقیت بازیابی شد" else "Garden data restored!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, if (isFa) "فایل پشتیبان نامعتبر است" else "Invalid backup JSON file", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val waterTarget = (if (state.settings.droughtMode) state.metrics.droughtWaterLiters else state.metrics.dailyWaterLiters).coerceAtLeast(1)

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
                    title = Strings.tasksHeader.get(isFa),
                    subtitle = if (isFa) "ذخیره محلی ۱۰۰٪ آفلاین روی گوشی شما" else "100% offline local storage on your device"
                )

                // 3 Sub-Tabs
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        Strings.tabCare.get(isFa),
                        Strings.tabPantry.get(isFa),
                        Strings.tabAlerts.get(isFa)
                    ).forEachIndexed { idx, label ->
                        FilterChip(
                            selected = subTabIndex == idx,
                            onClick = { onSelectSubTab(idx) },
                            label = { Text(label) },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("tasks_subtab_$idx"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                when (subTabIndex) {
                    0 -> {
                        // DAILY CARE + WATER + HARVEST LEDGER
                        val taskProgress = if (state.totalTasksCount > 0) state.completedTasksCount.toFloat() / state.totalTasksCount else 0f
                        val waterProgress = (state.todayWaterTotalLiters.toFloat() / waterTarget).coerceIn(0f, 1f)

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = if (state.settings.droughtMode) DroughtBg else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (state.settings.droughtMode) DroughtRed.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(Strings.tabCare.get(isFa), style = MaterialTheme.typography.titleMedium)
                                    Text("${formatNum(state.completedTasksCount, isFa)}/${formatNum(state.totalTasksCount, isFa)}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                }
                                LinearProgressIndicator(
                                    progress = { taskProgress },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                    color = MaterialTheme.colorScheme.primary,
                                    strokeCap = StrokeCap.Round
                                )
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = if (state.settings.droughtMode) DroughtRed else Color(0xFF1F6F8B), modifier = Modifier.size(18.dp))
                                        Text(Strings.waterUsedToday.get(isFa), style = MaterialTheme.typography.titleSmall)
                                    }
                                    Text(
                                        "${formatNum(state.todayWaterTotalLiters, isFa)} / ${formatNum(waterTarget, isFa)} L",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (state.todayWaterTotalLiters > waterTarget || state.settings.droughtMode) DroughtRed else Color(0xFF1F6F8B)
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { waterProgress },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                    color = if (state.settings.droughtMode) DroughtRed else Color(0xFF1F6F8B),
                                    strokeCap = StrokeCap.Round
                                )
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(20, 50, 100).forEach { liters ->
                                        OutlinedButton(
                                            onClick = { onAddWaterLog(liters, "Drip log") },
                                            modifier = Modifier.weight(1f).height(48.dp)
                                        ) {
                                            Text("+${formatNum(liters, isFa)} L")
                                        }
                                    }
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = onResetTasks) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(Strings.newDay.get(isFa))
                            }
                            OutlinedButton(onClick = { showAddTaskSheet = true }, modifier = Modifier.height(48.dp).testTag("add_task_button")) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(Strings.addTask.get(isFa))
                            }
                        }

                        state.tasks.forEach { task ->
                            TaskRowCard(task, isFa, onToggle = { onToggleTask(task) }, onDelete = if (task.isCustom) { { onDeleteTask(task) } } else null)
                        }

                        Spacer(Modifier.height(6.dp))
                        SectionHeader(
                            title = if (isFa) "دفتر برداشت واقعی" else "Harvest Ledger",
                            trailing = {
                                Button(
                                    onClick = { showAddHarvestSheet = true },
                                    modifier = Modifier.height(48.dp).testTag("log_harvest_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                                ) {
                                    Icon(Icons.Rounded.Agriculture, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(Strings.logHarvest.get(isFa))
                                }
                            }
                        )
                        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)) {
                            Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text(if (isFa) "کل برداشت ثبت‌شده" else "Total Harvested", style = MaterialTheme.typography.labelMedium)
                                    Text("${formatDecimal(state.harvestedTotalKg, isFa)} kg", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(if (isFa) "کالری ثبت‌شده" else "Calories Saved", style = MaterialTheme.typography.labelMedium)
                                    Text("${formatNum(state.harvestedKcal.toInt(), isFa)} kcal", style = MaterialTheme.typography.titleLarge)
                                }
                            }
                        }
                        state.harvests.forEach { entry ->
                            val crop = GardenViewModel.parseCrop(entry.cropTypeName)
                            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                                Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            CropPillBadge(crop)
                                            Text("${formatDecimal(entry.weightKg, isFa)} kg", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        }
                                        Text("${entry.dateStr} • ${entry.stackCode}${if (entry.note.isNotBlank()) " • ${entry.note}" else ""}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { onDeleteHarvest(entry) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete harvest")
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        // PANTRY & FOOD STORAGE RATION TRACKER
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.78f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Rounded.Inventory2, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                                        Text(Strings.pantryReserve.get(isFa), style = MaterialTheme.typography.titleMedium)
                                    }
                                    Text(
                                        "${formatNum(state.metrics.pantryDaysForFamily, isFa)} ${Strings.daysOfRations.get(isFa)}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.tertiary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = if (isFa) {
                                        "مجموع ذخیره: ${formatDecimal(state.metrics.pantryTotalKg, true)} ک‌گ • ${formatNum(state.metrics.pantryTotalKcal.toInt(), true)} کیلوکالری برای خانواده ${formatNum(state.settings.familySize, true)} نفره (مبنا: ۲۰۰۰ کالری/نفر/روز)"
                                    } else {
                                        "Total stored: ${formatDecimal(state.metrics.pantryTotalKg, false)} kg • ${state.metrics.pantryTotalKcal} kcal for family of ${state.settings.familySize} (2,000 kcal/person/day)"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Button(
                                    onClick = { showAddPantrySheet = true },
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_pantry_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(Strings.addPantryItem.get(isFa))
                                }
                            }
                        }

                        state.pantryItems.forEach { item ->
                            val crop = GardenViewModel.parseCrop(item.cropTypeName)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.name, style = MaterialTheme.typography.titleMedium)
                                            Text("${item.storageMethod} • ${formatNum(item.shelfLifeMonths, isFa)} ${if (isFa) "ماه" else "mo"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        IconButton(onClick = { onDeletePantryItem(item) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete pantry item")
                                        }
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Surface(shape = RoundedCornerShape(10.dp), color = cropSoftColor(crop)) {
                                            Text(
                                                "${formatNum((item.quantityKg * item.kcalPerKg).roundToInt(), isFa)} kcal",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = cropAccentColor(crop),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(onClick = { onAdjustPantryQty(item, -1f) }) {
                                                Icon(Icons.Rounded.Remove, contentDescription = "Use 1 kg")
                                            }
                                            Text("${formatDecimal(item.quantityKg, isFa)} kg", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            IconButton(onClick = { onAdjustPantryQty(item, +1f) }) {
                                                Icon(Icons.Rounded.Add, contentDescription = "Add 1 kg")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        // OFFLINE REMINDERS + SHARE SUMMARY + JSON BACKUP & RESTORE
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Column {
                                            Text(Strings.reminderTitle.get(isFa), style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                if (isFa) "هر روز ساعت ${formatNum(state.settings.reminderHour, true)}:۰۰" else "Daily at ${String.format("%02d:%02d", state.settings.reminderHour, state.settings.reminderMinute)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Switch(
                                        checked = state.settings.remindersEnabled,
                                        onCheckedChange = { enable ->
                                            if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                                                if (granted) onSetReminders(true, state.settings.reminderHour, 0)
                                                else notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            } else {
                                                onSetReminders(enable, state.settings.reminderHour, 0)
                                            }
                                        },
                                        modifier = Modifier.testTag("reminders_switch")
                                    )
                                }

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(5, 6, 7, 18).forEach { hr ->
                                        FilterChip(
                                            selected = state.settings.reminderHour == hr,
                                            onClick = { onSetReminders(state.settings.remindersEnabled, hr, 0) },
                                            label = { Text("${formatNum(hr, isFa)}:00") },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        )
                                    }
                                }

                                OutlinedButton(onClick = onTestReminder, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                                    Text(if (isFa) "ارسال اعلان آزمایشی" else "Send Test Notification Now")
                                }
                            }
                        }

                        // Offline Share & JSON Backup/Restore
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.Backup, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                    Text(Strings.backupJson.get(isFa), style = MaterialTheme.typography.titleMedium)
                                }
                                Text(
                                    text = if (isFa) {
                                        "برنامه باغچه، انبار، کارها و برداشت‌ها را به صورت فایل محلی ذخیره کنید یا خلاصه متنی را برای همسایه‌ها بفرستید."
                                    } else {
                                        "Export your full 50 m² garden, pantry rations & logs as a local JSON file, or send a plain-text summary offline via SMS/Bluetooth."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = {
                                        val shareText = onBuildShareText()
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, Strings.sharePlan.get(isFa)))
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("share_summary_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(Strings.shareNeighborText.get(isFa))
                                }
                                OutlinedButton(
                                    onClick = { createBackupLauncher.launch("harvest50_backup.json") },
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("export_json_button")
                                ) {
                                    Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(Strings.exportBackup.get(isFa))
                                }
                                OutlinedButton(
                                    onClick = { openBackupLauncher.launch(arrayOf("application/json", "text/plain")) },
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("import_json_button")
                                ) {
                                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(Strings.importBackup.get(isFa))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddTaskSheet) {
        AddTaskSheet(isFa, onDismiss = { showAddTaskSheet = false }) { title, sub, cat, crop ->
            onAddTask(title, sub, cat, crop)
            showAddTaskSheet = false
        }
    }
    if (showAddHarvestSheet) {
        AddHarvestSheet(isFa, onDismiss = { showAddHarvestSheet = false }) { crop, kg, code, note ->
            onAddHarvest(crop, kg, code, note)
            showAddHarvestSheet = false
        }
    }
    if (showAddPantrySheet) {
        AddPantrySheet(isFa, onDismiss = { showAddPantrySheet = false }) { crop, name, kg, kcal, storage, months ->
            onAddPantryItem(crop, name, kg, kcal, storage, months)
            showAddPantrySheet = false
        }
    }
}

@Composable
private fun TaskRowCard(task: DailyTaskEntity, isFa: Boolean, onToggle: () -> Unit, onDelete: (() -> Unit)?) {
    val crop = task.cropTypeName?.let { GardenViewModel.parseCrop(it) }
    val category = GardenViewModel.parseTaskCategory(task.categoryName)
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onToggle() }.testTag("task_row_${task.id}"),
        shape = RoundedCornerShape(18.dp),
        color = if (task.isDone) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (task.isDone) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(
                imageVector = if (task.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = if (task.isDone) "Done" else "Mark done",
                tint = if (task.isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(task.title, style = MaterialTheme.typography.titleSmall, textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None)
                Text(task.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(category.localizedLabel(isFa), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    if (crop != null && crop != CropType.EMPTY) Text("• ${crop.localizedName(isFa)}", style = MaterialTheme.typography.labelSmall, color = cropAccentColor(crop))
                }
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete) { Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete task") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTaskSheet(isFa: Boolean, onDismiss: () -> Unit, onSave: (String, String, TaskCategory, CropType?) -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(TaskCategory.WATER) }
    var selectedCrop by remember { mutableStateOf<CropType?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(Strings.addTask.get(isFa), style = MaterialTheme.typography.headlineMedium)
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Details") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TaskCategory.entries.forEach { cat -> FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.localizedLabel(isFa)) }) }
            }
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(null, CropType.POTATO, CropType.ONION, CropType.TOMATO, CropType.BEANS, CropType.SQUASH).forEach { c ->
                    FilterChip(selected = selectedCrop == c, onClick = { selectedCrop = c }, label = { Text(c?.localizedName(isFa) ?: "All") })
                }
            }
            Button(onClick = { onSave(title, subtitle, category, selectedCrop) }, enabled = title.isNotBlank(), modifier = Modifier.fillMaxWidth().height(48.dp)) { Text("Save") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddHarvestSheet(isFa: Boolean, onDismiss: () -> Unit, onSave: (CropType, Float, String, String) -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var crop by remember { mutableStateOf(CropType.POTATO) }
    var weightText by remember { mutableStateOf("") }
    var stackCode by remember { mutableStateOf("A1") }
    var note by remember { mutableStateOf("") }
    val kg = weightText.toFloatOrNull() ?: 0f

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(Strings.logHarvest.get(isFa), style = MaterialTheme.typography.headlineMedium)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(CropType.POTATO, CropType.ONION, CropType.TOMATO, CropType.BEANS, CropType.SQUASH).forEach { item ->
                    FilterChip(selected = crop == item, onClick = { crop = item }, label = { Text(item.localizedName(isFa)) })
                }
            }
            OutlinedTextField(
                value = weightText,
                onValueChange = { if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d*$"))) weightText = it },
                label = { Text("Weight (kg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(value = stackCode, onValueChange = { stackCode = it }, label = { Text("Stack code") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Button(onClick = { onSave(crop, kg, stackCode, note) }, enabled = kg > 0f, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text("Save") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddPantrySheet(isFa: Boolean, onDismiss: () -> Unit, onSave: (CropType, String, Float, Int, String, Int) -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var crop by remember { mutableStateOf(CropType.BEANS) }
    var name by remember { mutableStateOf("Dried Beans (Lubia)") }
    var qtyText by remember { mutableStateOf("5") }
    var storage by remember { mutableStateOf("Sealed glass jars") }
    var months by remember { mutableIntStateOf(18) }
    val kg = qtyText.toFloatOrNull() ?: 0f

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(Strings.addPantryItem.get(isFa), style = MaterialTheme.typography.headlineMedium)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(CropType.POTATO, CropType.ONION, CropType.TOMATO, CropType.BEANS, CropType.SQUASH).forEach { item ->
                    FilterChip(
                        selected = crop == item,
                        onClick = {
                            crop = item
                            name = item.localizedName(isFa)
                            months = when (item) {
                                CropType.BEANS -> 24
                                CropType.TOMATO -> 12
                                CropType.ONION -> 9
                                CropType.SQUASH -> 7
                                else -> 7
                            }
                        },
                        label = { Text(item.localizedName(isFa)) }
                    )
                }
            }
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Item name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(
                value = qtyText,
                onValueChange = { if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d*$"))) qtyText = it },
                label = { Text("Quantity (kg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(value = storage, onValueChange = { storage = it }, label = { Text("Storage method") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Button(
                onClick = {
                    val kcal = if (crop == CropType.TOMATO) 820 else crop.kcalPerKg
                    onSave(crop, name, kg, kcal, storage, months)
                },
                enabled = name.isNotBlank() && kg > 0f,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Save to Pantry")
            }
        }
    }
}
