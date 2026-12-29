package com.example.data

import com.example.data.local.BuildChecklistEntity
import com.example.data.local.DailyTaskEntity
import com.example.data.local.GardenDao
import com.example.data.local.GardenStackEntity
import com.example.data.local.HarvestDatabase
import com.example.data.local.HarvestEntryEntity
import com.example.data.local.PantryItemEntity
import com.example.data.local.WaterLogEntity
import com.example.ui.i18n.AppLanguage
import com.example.util.FullGardenBackup
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class GardenRepository(
    private val dao: GardenDao,
    private val preferences: GardenPreferences
) {
    val stacks: Flow<List<GardenStackEntity>> = dao.observeStacks()
    val tasks: Flow<List<DailyTaskEntity>> = dao.observeTasks()
    val harvests: Flow<List<HarvestEntryEntity>> = dao.observeHarvests()
    val pantryItems: Flow<List<PantryItemEntity>> = dao.observePantryItems()
    val buildChecklist: Flow<List<BuildChecklistEntity>> = dao.observeBuildChecklist()
    val recentWaterLogs: Flow<List<WaterLogEntity>> = dao.observeRecentWaterLogs()
    val settings: Flow<UserGardenSettings> = preferences.settingsFlow

    fun todayWaterLogs(): Flow<List<WaterLogEntity>> =
        dao.observeWaterLogsForDate(HarvestDatabase.todayString())

    suspend fun ensureSeeded() {
        if (dao.getStackCount() == 0) {
            dao.insertStacks(HarvestDatabase.buildDefault50m2Stacks(maxTiers = 4))
        }
        if (dao.getTaskCount() == 0) {
            dao.insertTasks(HarvestDatabase.buildDefaultDailyTasks())
        }
        if (dao.getPantryCount() == 0) {
            dao.insertPantryItems(HarvestDatabase.buildDefaultPantryItems())
        }
        if (dao.getBuildChecklistCount() == 0) {
            dao.insertBuildItems(HarvestDatabase.buildDefaultChecklistItems())
        }
    }

    suspend fun updateStack(stack: GardenStackEntity) = dao.updateStack(stack)

    suspend fun autoOptimizeStacks(maxTiers: Int) {
        dao.clearAllStacks()
        dao.insertStacks(HarvestDatabase.buildDefault50m2Stacks(maxTiers = maxTiers))
    }

    suspend fun toggleTask(task: DailyTaskEntity) {
        dao.updateTask(
            task.copy(
                isDone = !task.isDone,
                lastUpdatedDate = HarvestDatabase.todayString()
            )
        )
    }

    suspend fun addCustomTask(title: String, subtitle: String, category: TaskCategory, crop: CropType?) {
        dao.insertTask(
            DailyTaskEntity(
                title = title.trim(),
                subtitle = subtitle.trim().ifEmpty { "Custom courtyard garden task." },
                categoryName = category.name,
                cropTypeName = crop?.name,
                isDone = false,
                isCustom = true,
                lastUpdatedDate = HarvestDatabase.todayString()
            )
        )
    }

    suspend fun deleteTask(task: DailyTaskEntity) = dao.deleteTask(task)

    suspend fun resetDailyTasks() = dao.resetAllTasksForNewDay(HarvestDatabase.todayString())

    suspend fun addHarvest(crop: CropType, weightKg: Float, stackCode: String, note: String) {
        dao.insertHarvest(
            HarvestEntryEntity(
                cropTypeName = crop.name,
                weightKg = weightKg,
                stackCode = stackCode.trim().ifEmpty { "Garden" },
                dateStr = HarvestDatabase.todayString(),
                note = note.trim()
            )
        )
    }

    suspend fun deleteHarvest(entry: HarvestEntryEntity) = dao.deleteHarvest(entry)

    suspend fun addWaterLog(liters: Int, note: String) {
        dao.insertWaterLog(
            WaterLogEntity(
                dateStr = HarvestDatabase.todayString(),
                litersUsed = liters,
                note = note.trim()
            )
        )
    }

    // Pantry
    suspend fun addPantryItem(
        crop: CropType,
        name: String,
        quantityKg: Float,
        kcalPerKg: Int,
        storageMethod: String,
        shelfLifeMonths: Int
    ) {
        dao.insertPantryItem(
            PantryItemEntity(
                cropTypeName = crop.name,
                name = name.trim(),
                quantityKg = quantityKg,
                kcalPerKg = kcalPerKg,
                storageMethod = storageMethod.trim(),
                shelfLifeMonths = shelfLifeMonths.coerceIn(1, 60),
                storedDateStr = HarvestDatabase.todayString()
            )
        )
    }

    suspend fun adjustPantryQuantity(item: PantryItemEntity, deltaKg: Float) {
        val nextQty = (item.quantityKg + deltaKg).coerceAtLeast(0f)
        dao.updatePantryItem(item.copy(quantityKg = nextQty))
    }

    suspend fun deletePantryItem(item: PantryItemEntity) = dao.deletePantryItem(item)

    // Build checklist
    suspend fun toggleBuildItem(item: BuildChecklistEntity) {
        dao.updateBuildItem(item.copy(isCompleted = !item.isCompleted))
    }

    // Settings
    suspend fun setClimateZone(zone: IranClimateZone) = preferences.setClimateZone(zone)
    suspend fun setCourtyardArea(areaSqm: Int) = preferences.setCourtyardArea(areaSqm)
    suspend fun setDefaultMaxTiers(tiers: Int) = preferences.setDefaultMaxTiers(tiers)
    suspend fun setFamilySize(size: Int) = preferences.setFamilySize(size)
    suspend fun setLanguage(language: AppLanguage) = preferences.setLanguage(language)
    suspend fun setDroughtMode(enabled: Boolean) = preferences.setDroughtMode(enabled)
    suspend fun setReminders(enabled: Boolean, hour: Int, minute: Int) =
        preferences.setReminders(enabled, hour, minute)
    suspend fun toggleGuideStep(stepKey: String) = preferences.toggleGuideStep(stepKey)

    // Backup & Restore
    suspend fun buildBackupSnapshot(): FullGardenBackup {
        return FullGardenBackup(
            settings = preferences.settingsFlow.first(),
            stacks = dao.getAllStacksOnce(),
            tasks = dao.getAllTasksOnce(),
            harvests = dao.getAllHarvestsOnce(),
            pantry = dao.getAllPantryOnce(),
            checklist = dao.getAllBuildItemsOnce()
        )
    }

    suspend fun restoreFromBackup(backup: FullGardenBackup) {
        preferences.setClimateZone(backup.settings.climateZone)
        preferences.setCourtyardArea(backup.settings.courtyardAreaSqm)
        preferences.setDefaultMaxTiers(backup.settings.defaultMaxTiers)
        preferences.setFamilySize(backup.settings.familySize)
        preferences.setLanguage(backup.settings.language)
        preferences.setDroughtMode(backup.settings.droughtMode)
        preferences.setReminders(
            backup.settings.remindersEnabled,
            backup.settings.reminderHour,
            backup.settings.reminderMinute
        )

        if (backup.stacks.isNotEmpty()) {
            dao.clearAllStacks()
            dao.insertStacks(backup.stacks)
        }
        if (backup.tasks.isNotEmpty()) {
            dao.clearAllTasks()
            dao.insertTasks(backup.tasks)
        }
        dao.clearAllHarvests()
        if (backup.harvests.isNotEmpty()) {
            dao.insertHarvests(backup.harvests)
        }
        dao.clearAllPantry()
        if (backup.pantry.isNotEmpty()) {
            dao.insertPantryItems(backup.pantry)
        }
        if (backup.checklist.isNotEmpty()) {
            dao.clearAllBuildItems()
            dao.insertBuildItems(backup.checklist)
        }
    }
}
