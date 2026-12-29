package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GardenDao {
    // Stacks
    @Query("SELECT * FROM garden_stacks ORDER BY rowIdx ASC, colIdx ASC")
    fun observeStacks(): Flow<List<GardenStackEntity>>

    @Query("SELECT * FROM garden_stacks ORDER BY rowIdx ASC, colIdx ASC")
    suspend fun getAllStacksOnce(): List<GardenStackEntity>

    @Query("SELECT COUNT(*) FROM garden_stacks")
    suspend fun getStackCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStacks(stacks: List<GardenStackEntity>)

    @Update
    suspend fun updateStack(stack: GardenStackEntity)

    @Query("DELETE FROM garden_stacks")
    suspend fun clearAllStacks()

    // Tasks
    @Query("SELECT * FROM daily_tasks ORDER BY isDone ASC, id ASC")
    fun observeTasks(): Flow<List<DailyTaskEntity>>

    @Query("SELECT * FROM daily_tasks ORDER BY id ASC")
    suspend fun getAllTasksOnce(): List<DailyTaskEntity>

    @Query("SELECT COUNT(*) FROM daily_tasks")
    suspend fun getTaskCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<DailyTaskEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: DailyTaskEntity)

    @Update
    suspend fun updateTask(task: DailyTaskEntity)

    @Delete
    suspend fun deleteTask(task: DailyTaskEntity)

    @Query("DELETE FROM daily_tasks")
    suspend fun clearAllTasks()

    @Query("UPDATE daily_tasks SET isDone = 0, lastUpdatedDate = :dateStr")
    suspend fun resetAllTasksForNewDay(dateStr: String)

    // Harvests
    @Query("SELECT * FROM harvest_entries ORDER BY id DESC")
    fun observeHarvests(): Flow<List<HarvestEntryEntity>>

    @Query("SELECT * FROM harvest_entries ORDER BY id ASC")
    suspend fun getAllHarvestsOnce(): List<HarvestEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHarvest(entry: HarvestEntryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHarvests(entries: List<HarvestEntryEntity>)

    @Delete
    suspend fun deleteHarvest(entry: HarvestEntryEntity)

    @Query("DELETE FROM harvest_entries")
    suspend fun clearAllHarvests()

    // Water Logs
    @Query("SELECT * FROM water_logs WHERE dateStr = :dateStr ORDER BY id DESC")
    fun observeWaterLogsForDate(dateStr: String): Flow<List<WaterLogEntity>>

    @Query("SELECT * FROM water_logs ORDER BY id DESC LIMIT 30")
    fun observeRecentWaterLogs(): Flow<List<WaterLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterLog(log: WaterLogEntity)

    // Pantry Items (Food Storage Rations)
    @Query("SELECT * FROM pantry_items ORDER BY quantityKg DESC, id DESC")
    fun observePantryItems(): Flow<List<PantryItemEntity>>

    @Query("SELECT * FROM pantry_items ORDER BY id ASC")
    suspend fun getAllPantryOnce(): List<PantryItemEntity>

    @Query("SELECT COUNT(*) FROM pantry_items")
    suspend fun getPantryCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPantryItems(items: List<PantryItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPantryItem(item: PantryItemEntity)

    @Update
    suspend fun updatePantryItem(item: PantryItemEntity)

    @Delete
    suspend fun deletePantryItem(item: PantryItemEntity)

    @Query("DELETE FROM pantry_items")
    suspend fun clearAllPantry()

    // Build Checklist
    @Query("SELECT * FROM build_checklist ORDER BY id ASC")
    fun observeBuildChecklist(): Flow<List<BuildChecklistEntity>>

    @Query("SELECT * FROM build_checklist ORDER BY id ASC")
    suspend fun getAllBuildItemsOnce(): List<BuildChecklistEntity>

    @Query("SELECT COUNT(*) FROM build_checklist")
    suspend fun getBuildChecklistCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBuildItems(items: List<BuildChecklistEntity>)

    @Update
    suspend fun updateBuildItem(item: BuildChecklistEntity)

    @Query("DELETE FROM build_checklist")
    suspend fun clearAllBuildItems()
}
