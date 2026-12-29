package com.example.viewmodel

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CropType
import com.example.data.GardenMetrics
import com.example.data.GardenPreferences
import com.example.data.GardenRepository
import com.example.data.GrowthStage
import com.example.data.IranClimateZone
import com.example.data.TaskCategory
import com.example.data.UserGardenSettings
import com.example.data.local.BuildChecklistEntity
import com.example.data.local.DailyTaskEntity
import com.example.data.local.GardenStackEntity
import com.example.data.local.HarvestDatabase
import com.example.data.local.HarvestEntryEntity
import com.example.data.local.PantryItemEntity
import com.example.data.local.WaterLogEntity
import com.example.ui.i18n.AppLanguage
import com.example.util.GardenBackupHelper
import com.example.util.GardenReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class AppTab(val route: String) {
    HOME("home"),
    PLAN("plan"),
    GUIDE("guide"),
    TASKS("tasks"),
    TOOLS("tools")
}

@Immutable
data class GardenUiState(
    val isLoading: Boolean = true,
    val settings: UserGardenSettings = UserGardenSettings(),
    val stacks: List<GardenStackEntity> = emptyList(),
    val tasks: List<DailyTaskEntity> = emptyList(),
    val harvests: List<HarvestEntryEntity> = emptyList(),
    val pantryItems: List<PantryItemEntity> = emptyList(),
    val buildChecklist: List<BuildChecklistEntity> = emptyList(),
    val todayWaterLogs: List<WaterLogEntity> = emptyList(),
    val todayWaterTotalLiters: Int = 0,
    val harvestedTotalKg: Float = 0f,
    val harvestedKcal: Long = 0L,
    val harvestedByCropKg: Map<CropType, Float> = emptyMap(),
    val metrics: GardenMetrics = GardenMetrics(
        totalStacks = 0, totalBoxes = 0, effectiveGrowingSqm = 0f,
        potatoKgPerYear = 0f, onionKgPerYear = 0f, tomatoKgPerYear = 0f,
        beansKgPerYear = 0f, squashKgPerYear = 0f,
        totalKgPerYear = 0f, totalKcalPerYear = 0L, dailyKcal = 0,
        dailyWaterLiters = 0, droughtWaterLiters = 0,
        cropStackCounts = emptyMap(), compostStacks = 0,
        personDaysOfFullCalories = 0, vegSecurityPercentForFamily = 0,
        pantryTotalKg = 0f, pantryTotalKcal = 0L, pantryDaysForFamily = 0
    ),
    val completedTasksCount: Int = 0,
    val totalTasksCount: Int = 0,
    val completedBuildCount: Int = 0,
    val totalBuildCount: Int = 0
)

private data class CoreTuple(
    val stacks: List<GardenStackEntity>,
    val tasks: List<DailyTaskEntity>,
    val harvests: List<HarvestEntryEntity>,
    val waterLogs: List<WaterLogEntity>,
    val settings: UserGardenSettings
)

class GardenViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val database = HarvestDatabase.getDatabase(application)
    private val preferences = GardenPreferences(application)
    private val repository = GardenRepository(database.gardenDao(), preferences)

    private val _guideCropIndex = MutableStateFlow(0)
    val guideCropIndex: StateFlow<Int> = _guideCropIndex

    private val _tasksSubTab = MutableStateFlow(0) // 0=Care, 1=Pantry, 2=Alerts&Backup
    val tasksSubTab: StateFlow<Int> = _tasksSubTab

    private val _toolsSubTab = MutableStateFlow(0) // 0=Calc, 1=Sensors, 2=Habitat
    val toolsSubTab: StateFlow<Int> = _toolsSubTab

    private val _currentTab = MutableStateFlow(AppTab.HOME)
    val currentTab: StateFlow<AppTab> = _currentTab

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    val uiState: StateFlow<GardenUiState> = combine(
        combine(
            repository.stacks,
            repository.tasks,
            repository.harvests,
            repository.todayWaterLogs(),
            repository.settings
        ) { stacks, tasks, harvests, waterLogs, settings ->
            CoreTuple(stacks, tasks, harvests, waterLogs, settings)
        },
        repository.pantryItems,
        repository.buildChecklist
    ) { core, pantry, checklist ->
        buildUiState(core, pantry, checklist)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GardenUiState(isLoading = true)
    )

    private fun buildUiState(
        tuple: CoreTuple,
        pantry: List<PantryItemEntity>,
        checklist: List<BuildChecklistEntity>
    ): GardenUiState {
        val metrics = calculateMetrics(tuple.stacks, tuple.settings, pantry)
        val harvestedByCrop = mutableMapOf(
            CropType.POTATO to 0f,
            CropType.ONION to 0f,
            CropType.TOMATO to 0f,
            CropType.BEANS to 0f,
            CropType.SQUASH to 0f
        )
        var totalHarvestKg = 0f
        var totalHarvestKcal = 0L
        tuple.harvests.forEach { entry ->
            val crop = parseCrop(entry.cropTypeName)
            if (crop in harvestedByCrop) {
                harvestedByCrop[crop] = (harvestedByCrop[crop] ?: 0f) + entry.weightKg
                totalHarvestKg += entry.weightKg
                totalHarvestKcal += (entry.weightKg * crop.kcalPerKg).toLong()
            }
        }
        val waterToday = tuple.waterLogs.sumOf { it.litersUsed }
        return GardenUiState(
            isLoading = false,
            settings = tuple.settings,
            stacks = tuple.stacks,
            tasks = tuple.tasks,
            harvests = tuple.harvests,
            pantryItems = pantry,
            buildChecklist = checklist,
            todayWaterLogs = tuple.waterLogs,
            todayWaterTotalLiters = waterToday,
            harvestedTotalKg = totalHarvestKg,
            harvestedKcal = totalHarvestKcal,
            harvestedByCropKg = harvestedByCrop,
            metrics = metrics,
            completedTasksCount = tuple.tasks.count { it.isDone },
            totalTasksCount = tuple.tasks.size,
            completedBuildCount = checklist.count { it.isCompleted },
            totalBuildCount = checklist.size
        )
    }

    private fun calculateMetrics(
        stacks: List<GardenStackEntity>,
        settings: UserGardenSettings,
        pantry: List<PantryItemEntity>
    ): GardenMetrics {
        val areaScale = settings.courtyardAreaSqm / 50f
        val zone = settings.climateZone
        var potatoKg = 0f
        var onionKg = 0f
        var tomatoKg = 0f
        var beansKg = 0f
        var squashKg = 0f
        var totalBoxes = 0
        var activeStacks = 0
        var compostStacks = 0
        var dailyWater = 0f
        var droughtWater = 0f
        val counts = mutableMapOf<CropType, Int>()

        stacks.forEach { stack ->
            val crop = parseCrop(stack.cropTypeName)
            if (crop != CropType.EMPTY) {
                activeStacks++
                totalBoxes += stack.tiers
                counts[crop] = (counts[crop] ?: 0) + 1
                val baseWater = stack.tiers * crop.waterLitersPerTierDaily * zone.waterMultiplier
                dailyWater += baseWater
                droughtWater += when (crop.droughtPriorityTier) {
                    1 -> baseWater * 0.78f
                    2 -> baseWater * 0.52f
                    else -> baseWater * 0.25f
                }
                val yieldKg = stack.tiers * crop.baseYieldKgPerTierPerCycle * zone.cyclesMultiplier
                when (crop) {
                    CropType.POTATO -> potatoKg += yieldKg
                    CropType.ONION -> onionKg += yieldKg
                    CropType.TOMATO -> tomatoKg += yieldKg
                    CropType.BEANS -> beansKg += yieldKg
                    CropType.SQUASH -> squashKg += yieldKg
                    CropType.COMPOST -> compostStacks++
                    CropType.EMPTY -> Unit
                }
            }
        }

        val sPotato = potatoKg * areaScale
        val sOnion = onionKg * areaScale
        val sTomato = tomatoKg * areaScale
        val sBeans = beansKg * areaScale
        val sSquash = squashKg * areaScale
        val sWater = (dailyWater * areaScale).roundToInt()
        val sDroughtWater = (droughtWater * areaScale).roundToInt()
        val totalKg = sPotato + sOnion + sTomato + sBeans + sSquash
        val effectiveSqm = totalBoxes * 0.48f * areaScale

        val totalKcal = (
            sPotato * CropType.POTATO.kcalPerKg +
                sOnion * CropType.ONION.kcalPerKg +
                sTomato * CropType.TOMATO.kcalPerKg +
                sBeans * CropType.BEANS.kcalPerKg +
                sSquash * CropType.SQUASH.kcalPerKg
            ).toLong()
        val dailyKcal = (totalKcal / 365L).toInt()
        val personDays = (totalKcal / 2000L).toInt()

        val familyVegNeedKg = settings.familySize * 146f
        val vegSecurity = if (familyVegNeedKg > 0f) {
            ((totalKg / familyVegNeedKg) * 100f).roundToInt().coerceIn(0, 200)
        } else 0

        val pantryKg = pantry.sumOf { it.quantityKg.toDouble() }.toFloat()
        val pantryKcal = pantry.sumOf { (it.quantityKg * it.kcalPerKg).toLong() }
        val dailyFamilyKcal = (settings.familySize * 2000L).coerceAtLeast(2000L)
        val pantryDays = (pantryKcal / dailyFamilyKcal).toInt()

        return GardenMetrics(
            totalStacks = activeStacks,
            totalBoxes = (totalBoxes * areaScale).roundToInt(),
            effectiveGrowingSqm = effectiveSqm,
            potatoKgPerYear = sPotato,
            onionKgPerYear = sOnion,
            tomatoKgPerYear = sTomato,
            beansKgPerYear = sBeans,
            squashKgPerYear = sSquash,
            totalKgPerYear = totalKg,
            totalKcalPerYear = totalKcal,
            dailyKcal = dailyKcal,
            dailyWaterLiters = sWater,
            droughtWaterLiters = sDroughtWater,
            cropStackCounts = counts,
            compostStacks = compostStacks,
            personDaysOfFullCalories = personDays,
            vegSecurityPercentForFamily = vegSecurity,
            pantryTotalKg = pantryKg,
            pantryTotalKcal = pantryKcal,
            pantryDaysForFamily = pantryDays
        )
    }

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun selectTasksSubTab(index: Int) {
        _tasksSubTab.value = index.coerceIn(0, 2)
    }

    fun selectToolsSubTab(index: Int) {
        _toolsSubTab.value = index.coerceIn(0, 2)
    }

    fun openToolsTab(subTab: Int) {
        _toolsSubTab.value = subTab.coerceIn(0, 2)
        _currentTab.value = AppTab.TOOLS
    }

    fun toggleGuideStep(stepKey: String) {
        viewModelScope.launch { repository.toggleGuideStep(stepKey) }
    }

    fun openGuideForCrop(crop: CropType) {
        _guideCropIndex.value = when (crop) {
            CropType.POTATO -> 0
            CropType.ONION -> 1
            CropType.TOMATO -> 2
            CropType.BEANS -> 3
            CropType.SQUASH -> 4
            else -> 5
        }
        _currentTab.value = AppTab.GUIDE
    }

    fun selectGuideIndex(index: Int) {
        _guideCropIndex.value = index.coerceIn(0, 5)
    }

    fun toggleLanguage() {
        val next = if (uiState.value.settings.language == AppLanguage.EN) AppLanguage.FA else AppLanguage.EN
        viewModelScope.launch { repository.setLanguage(next) }
    }

    fun toggleDroughtMode() {
        val next = !uiState.value.settings.droughtMode
        viewModelScope.launch {
            repository.setDroughtMode(next)
            val s = uiState.value.settings
            if (s.remindersEnabled) {
                GardenReminderScheduler.scheduleDailyReminder(
                    appContext, s.reminderHour, s.reminderMinute, s.language == AppLanguage.FA, next
                )
            }
        }
    }

    fun setReminders(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.setReminders(enabled, hour, minute)
            val s = uiState.value.settings
            if (enabled) {
                GardenReminderScheduler.scheduleDailyReminder(
                    appContext, hour, minute, s.language == AppLanguage.FA, s.droughtMode
                )
            } else {
                GardenReminderScheduler.cancelDailyReminder(appContext)
            }
        }
    }

    fun testReminderNow() {
        val s = uiState.value.settings
        GardenReminderScheduler.sendTestNotification(appContext, s.language == AppLanguage.FA, s.droughtMode)
    }

    fun setClimateZone(zone: IranClimateZone) {
        viewModelScope.launch { repository.setClimateZone(zone) }
    }

    fun setCourtyardArea(areaSqm: Int) {
        viewModelScope.launch { repository.setCourtyardArea(areaSqm) }
    }

    fun setDefaultMaxTiers(tiers: Int) {
        viewModelScope.launch { repository.setDefaultMaxTiers(tiers) }
    }

    fun setFamilySize(size: Int) {
        viewModelScope.launch { repository.setFamilySize(size) }
    }

    fun saveStackUpdate(
        stack: GardenStackEntity,
        crop: CropType,
        tiers: Int,
        stage: GrowthStage,
        plantedDayOffset: Int,
        wateredToday: Boolean,
        notes: String
    ) {
        viewModelScope.launch {
            repository.updateStack(
                stack.copy(
                    cropTypeName = crop.name,
                    tiers = if (crop == CropType.EMPTY) 1 else tiers.coerceIn(1, 5),
                    stageName = stage.name,
                    plantedDayOffset = plantedDayOffset.coerceAtLeast(0),
                    wateredToday = wateredToday,
                    notes = notes.trim()
                )
            )
        }
    }

    fun autoOptimizeLayout(maxTiers: Int) {
        viewModelScope.launch {
            repository.setDefaultMaxTiers(maxTiers)
            repository.autoOptimizeStacks(maxTiers)
        }
    }

    fun toggleTask(task: DailyTaskEntity) {
        viewModelScope.launch { repository.toggleTask(task) }
    }

    fun addCustomTask(title: String, subtitle: String, category: TaskCategory, crop: CropType?) {
        if (title.isBlank()) return
        viewModelScope.launch { repository.addCustomTask(title, subtitle, category, crop) }
    }

    fun deleteTask(task: DailyTaskEntity) {
        viewModelScope.launch { repository.deleteTask(task) }
    }

    fun resetDailyTasks() {
        viewModelScope.launch { repository.resetDailyTasks() }
    }

    fun addHarvest(crop: CropType, weightKg: Float, stackCode: String, note: String) {
        if (weightKg <= 0f) return
        viewModelScope.launch { repository.addHarvest(crop, weightKg, stackCode, note) }
    }

    fun deleteHarvest(entry: HarvestEntryEntity) {
        viewModelScope.launch { repository.deleteHarvest(entry) }
    }

    fun addWaterLog(liters: Int, note: String) {
        if (liters <= 0) return
        viewModelScope.launch { repository.addWaterLog(liters, note) }
    }

    fun addPantryItem(
        crop: CropType,
        name: String,
        quantityKg: Float,
        kcalPerKg: Int,
        storageMethod: String,
        shelfLifeMonths: Int
    ) {
        if (name.isBlank() || quantityKg <= 0f) return
        viewModelScope.launch {
            repository.addPantryItem(crop, name, quantityKg, kcalPerKg, storageMethod, shelfLifeMonths)
        }
    }

    fun adjustPantryQty(item: PantryItemEntity, deltaKg: Float) {
        viewModelScope.launch { repository.adjustPantryQuantity(item, deltaKg) }
    }

    fun deletePantryItem(item: PantryItemEntity) {
        viewModelScope.launch { repository.deletePantryItem(item) }
    }

    fun toggleBuildChecklistItem(item: BuildChecklistEntity) {
        viewModelScope.launch { repository.toggleBuildItem(item) }
    }

    suspend fun exportBackupJson(): String {
        val snapshot = repository.buildBackupSnapshot()
        return GardenBackupHelper.exportToJson(snapshot)
    }

    suspend fun importBackupJson(rawJson: String): Boolean {
        val parsed = GardenBackupHelper.parseFromJson(rawJson) ?: return false
        repository.restoreFromBackup(parsed)
        return true
    }

    fun buildShareSummaryText(): String {
        val current = uiState.value
        return GardenBackupHelper.buildShareSummaryText(
            settings = current.settings,
            metrics = current.metrics,
            isPersian = current.settings.language == AppLanguage.FA
        )
    }

    companion object {
        fun parseCrop(name: String): CropType =
            runCatching { CropType.valueOf(name) }.getOrDefault(CropType.EMPTY)

        fun parseStage(name: String): GrowthStage =
            runCatching { GrowthStage.valueOf(name) }.getOrDefault(GrowthStage.PLANNED)

        fun parseTaskCategory(name: String): TaskCategory =
            runCatching { TaskCategory.valueOf(name) }.getOrDefault(TaskCategory.WATER)

        fun daysLeftForStack(stack: GardenStackEntity): Int {
            val crop = parseCrop(stack.cropTypeName)
            if (crop == CropType.EMPTY || crop == CropType.COMPOST) return 0
            val stage = parseStage(stack.stageName)
            if (stage == GrowthStage.READY) return 0
            return (crop.daysToHarvest - stack.plantedDayOffset).coerceAtLeast(0)
        }
    }
}
