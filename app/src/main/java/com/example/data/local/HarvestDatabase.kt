package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.CropType
import com.example.data.GrowthStage
import com.example.data.TaskCategory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Database(
    entities = [
        GardenStackEntity::class,
        DailyTaskEntity::class,
        HarvestEntryEntity::class,
        WaterLogEntity::class,
        PantryItemEntity::class,
        BuildChecklistEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class HarvestDatabase : RoomDatabase() {
    abstract fun gardenDao(): GardenDao

    companion object {
        @Volatile
        private var INSTANCE: HarvestDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `pantry_items` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `cropTypeName` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `quantityKg` REAL NOT NULL,
                        `kcalPerKg` INTEGER NOT NULL,
                        `storageMethod` TEXT NOT NULL,
                        `shelfLifeMonths` INTEGER NOT NULL,
                        `storedDateStr` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `build_checklist` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `quantityLabel` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `swapTip` TEXT NOT NULL,
                        `isCompleted` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getDatabase(context: Context): HarvestDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HarvestDatabase::class.java,
                    "harvest50_offline.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }

        fun todayString(): String {
            return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        }

        fun buildDefault50m2Stacks(maxTiers: Int = 4): List<GardenStackEntity> {
            val rowLabels = listOf("A", "B", "C", "D")
            val clampedTiers = maxTiers.coerceIn(2, 5)
            // 4 rows x 7 cols = 28 stack footprints (10m x 5m courtyard):
            // 11 Potato towers, 6 Onion racks, 4 Tomato trellises, 3 Dried Bean towers, 2 Squash arches, 2 Compost bins
            val layout = listOf(
                listOf(CropType.POTATO, CropType.POTATO, CropType.POTATO, CropType.POTATO, CropType.POTATO, CropType.POTATO, CropType.SQUASH),
                listOf(CropType.POTATO, CropType.POTATO, CropType.POTATO, CropType.POTATO, CropType.POTATO, CropType.BEANS, CropType.BEANS),
                listOf(CropType.ONION, CropType.ONION, CropType.ONION, CropType.ONION, CropType.ONION, CropType.ONION, CropType.BEANS),
                listOf(CropType.TOMATO, CropType.TOMATO, CropType.TOMATO, CropType.TOMATO, CropType.SQUASH, CropType.COMPOST, CropType.COMPOST)
            )
            val result = mutableListOf<GardenStackEntity>()
            for (r in 0 until 4) {
                for (c in 0 until 7) {
                    val crop = layout[r][c]
                    val tiers = when (crop) {
                        CropType.POTATO -> clampedTiers
                        CropType.ONION -> clampedTiers
                        CropType.TOMATO -> clampedTiers.coerceAtMost(3)
                        CropType.BEANS -> clampedTiers.coerceAtMost(3)
                        CropType.SQUASH -> 2
                        CropType.COMPOST -> 2
                        CropType.EMPTY -> 1
                    }
                    val stage = when {
                        crop == CropType.COMPOST -> GrowthStage.FLOWERING
                        crop == CropType.POTATO && c < 3 -> GrowthStage.FLOWERING
                        crop == CropType.POTATO -> GrowthStage.SPROUTING
                        crop == CropType.ONION && c < 2 -> GrowthStage.READY
                        crop == CropType.ONION -> GrowthStage.SPROUTING
                        crop == CropType.BEANS -> GrowthStage.SPROUTING
                        crop == CropType.SQUASH -> GrowthStage.PLANTED
                        crop == CropType.TOMATO && c < 2 -> GrowthStage.FLOWERING
                        else -> GrowthStage.PLANTED
                    }
                    val plantedDays = when (stage) {
                        GrowthStage.READY -> 108
                        GrowthStage.FLOWERING -> 64
                        GrowthStage.SPROUTING -> 34
                        GrowthStage.PLANTED -> 12
                        GrowthStage.PLANNED -> 0
                    }
                    val note = when (crop) {
                        CropType.POTATO -> "Layered hilling tower • leave 10 cm green top"
                        CropType.ONION -> "Staggered shallow rack • 10 cm bulb grid"
                        CropType.TOMATO -> "Deep double-crate + 2.2 m vertical pole"
                        CropType.BEANS -> "High-protein dry beans • nitrogen fixer"
                        CropType.SQUASH -> "Train vine overhead above 70 cm aisle"
                        CropType.COMPOST -> "Kitchen scraps + dry leaves + damp soil"
                        CropType.EMPTY -> ""
                    }
                    result.add(
                        GardenStackEntity(
                            code = "${rowLabels[r]}${c + 1}",
                            rowIdx = r,
                            colIdx = c,
                            cropTypeName = crop.name,
                            tiers = tiers,
                            stageName = stage.name,
                            plantedDayOffset = plantedDays,
                            wateredToday = c % 3 == 0 && crop != CropType.COMPOST,
                            notes = note
                        )
                    )
                }
            }
            return result
        }

        fun buildDefaultDailyTasks(): List<DailyTaskEntity> {
            val today = todayString()
            return listOf(
                DailyTaskEntity(
                    title = "Dawn deep drip watering",
                    subtitle = "Water soil directly before 07:30 AM to cut evaporation loss.",
                    categoryName = TaskCategory.WATER.name,
                    lastUpdatedDate = today
                ),
                DailyTaskEntity(
                    title = "Hill potato shoots (Row A–B)",
                    subtitle = "If shoots exceed 20 cm, add next crate & loose compost layer.",
                    categoryName = TaskCategory.HILLING.name,
                    cropTypeName = CropType.POTATO.name,
                    lastUpdatedDate = today
                ),
                DailyTaskEntity(
                    title = "Train climbing beans & check pods",
                    subtitle = "Guide Lubia vines upward on vertical twine; pinch dry lower leaves.",
                    categoryName = TaskCategory.PRUNING.name,
                    cropTypeName = CropType.BEANS.name,
                    lastUpdatedDate = today
                ),
                DailyTaskEntity(
                    title = "Check onion crate airflow & dryness",
                    subtitle = "Keep bulb shoulders dry; pinch early flower stalks.",
                    categoryName = TaskCategory.WATER.name,
                    cropTypeName = CropType.ONION.name,
                    lastUpdatedDate = today
                ),
                DailyTaskEntity(
                    title = "Prune tomato suckers & sling squash",
                    subtitle = "Pinch side shoots on Row D; support swelling squash in cloth slings.",
                    categoryName = TaskCategory.PRUNING.name,
                    cropTypeName = CropType.TOMATO.name,
                    lastUpdatedDate = today
                ),
                DailyTaskEntity(
                    title = "Check overhead 35–40% shade cloth",
                    subtitle = "Tighten canopy ties if afternoon forecast passes 33°C.",
                    categoryName = TaskCategory.SHADE.name,
                    lastUpdatedDate = today
                ),
                DailyTaskEntity(
                    title = "Turn compost bins D6–D7",
                    subtitle = "Layer shredded cardboard & veg peels for future hilling soil.",
                    categoryName = TaskCategory.HILLING.name,
                    cropTypeName = CropType.COMPOST.name,
                    lastUpdatedDate = today
                )
            )
        }

        fun buildDefaultPantryItems(): List<PantryItemEntity> {
            val today = todayString()
            return listOf(
                PantryItemEntity(
                    cropTypeName = CropType.POTATO.name,
                    name = "Cured Potatoes (Dark Boxes)",
                    quantityKg = 18.0f,
                    kcalPerKg = 770,
                    storageMethod = "Cool dark slatted crate (8–12°C)",
                    shelfLifeMonths = 7,
                    storedDateStr = today
                ),
                PantryItemEntity(
                    cropTypeName = CropType.ONION.name,
                    name = "Braided Dry Onions",
                    quantityKg = 10.0f,
                    kcalPerKg = 400,
                    storageMethod = "Hung in dry shaded breeze",
                    shelfLifeMonths = 9,
                    storedDateStr = today
                ),
                PantryItemEntity(
                    cropTypeName = CropType.BEANS.name,
                    name = "Dried Beans (Lubia Chiti)",
                    quantityKg = 8.0f,
                    kcalPerKg = 3400,
                    storageMethod = "Sealed jars with dry bay leaf",
                    shelfLifeMonths = 24,
                    storedDateStr = today
                ),
                PantryItemEntity(
                    cropTypeName = CropType.TOMATO.name,
                    name = "Homemade Rob-e Gojeh Paste",
                    quantityKg = 4.0f,
                    kcalPerKg = 820,
                    storageMethod = "Salted glass jar with oil top seal",
                    shelfLifeMonths = 12,
                    storedDateStr = today
                )
            )
        }

        fun buildDefaultChecklistItems(): List<BuildChecklistEntity> {
            return listOf(
                BuildChecklistEntity(title = "Collect slatted wooden crates", quantityLabel = "105–112 crates", category = "CRATES", swapTip = "Fruit market crates (jabeh miveh) or scrap pallets"),
                BuildChecklistEntity(title = "Gather base bricks / blocks", quantityLabel = "56–60 bricks", category = "CRATES", swapTip = "Flat courtyard stones or broken concrete tiles"),
                BuildChecklistEntity(title = "Line crate sides for soil retention", quantityLabel = "~65 m² liner", category = "CRATES", swapTip = "Brown cardboard or old jute/rice sacks (guni)"),
                BuildChecklistEntity(title = "Cut vertical poles & twine", quantityLabel = "24 poles + 2 rolls", category = "CRATES", swapTip = "Bamboo, poplar branches, or rebar rods"),
                BuildChecklistEntity(title = "Mix loamy topsoil base", quantityLabel = "50% of volume", category = "SOIL", swapTip = "Clean yard soil sifted of stones"),
                BuildChecklistEntity(title = "Source aged manure / compost", quantityLabel = "30% of volume", category = "SOIL", swapTip = "Well-aged sheep/cow manure or kitchen compost"),
                BuildChecklistEntity(title = "Add coarse sand & dry leaves", quantityLabel = "20% of volume", category = "SOIL", swapTip = "River sand + crushed autumn leaves + wood ash"),
                BuildChecklistEntity(title = "Set up 200L gravity water drum", quantityLabel = "1 barrel raised 1 m", category = "WATER", swapTip = "Plastic drum or elevated roof tank"),
                BuildChecklistEntity(title = "Lay drip tubing & bottle spikes", quantityLabel = "45 m 16mm hose", category = "WATER", swapTip = "Punctured 2L soda bottles buried beside roots"),
                BuildChecklistEntity(title = "Install overhead 35–40% shade net", quantityLabel = "45–50 m² canopy", category = "SHADE", swapTip = "White cotton bedsheets or reed mats (hasir)")
            )
        }
    }
}
