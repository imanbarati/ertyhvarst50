package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "garden_stacks")
data class GardenStackEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val code: String,
    val rowIdx: Int,
    val colIdx: Int,
    val cropTypeName: String,
    val tiers: Int,
    val stageName: String,
    val plantedDayOffset: Int = 0,
    val wateredToday: Boolean = false,
    val notes: String = ""
)

@Entity(tableName = "daily_tasks")
data class DailyTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val subtitle: String,
    val categoryName: String,
    val cropTypeName: String? = null,
    val isDone: Boolean = false,
    val isCustom: Boolean = false,
    val lastUpdatedDate: String = ""
)

@Entity(tableName = "harvest_entries")
data class HarvestEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cropTypeName: String,
    val weightKg: Float,
    val stackCode: String,
    val dateStr: String,
    val note: String = ""
)

@Entity(tableName = "water_logs")
data class WaterLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateStr: String,
    val litersUsed: Int,
    val note: String = ""
)

@Entity(tableName = "pantry_items")
data class PantryItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cropTypeName: String,
    val name: String,
    val quantityKg: Float,
    val kcalPerKg: Int,
    val storageMethod: String,
    val shelfLifeMonths: Int,
    val storedDateStr: String
)

@Entity(tableName = "build_checklist")
data class BuildChecklistEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val quantityLabel: String,
    val category: String, // "CRATES", "SOIL", "WATER", "SHADE"
    val swapTip: String,
    val isCompleted: Boolean = false
)
