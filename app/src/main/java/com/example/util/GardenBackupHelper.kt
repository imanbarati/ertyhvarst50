package com.example.util

import com.example.data.CropType
import com.example.data.GardenMetrics
import com.example.data.IranClimateZone
import com.example.data.UserGardenSettings
import com.example.data.local.BuildChecklistEntity
import com.example.data.local.DailyTaskEntity
import com.example.data.local.GardenStackEntity
import com.example.data.local.HarvestEntryEntity
import com.example.data.local.PantryItemEntity
import com.example.ui.i18n.AppLanguage
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

data class FullGardenBackup(
    val settings: UserGardenSettings,
    val stacks: List<GardenStackEntity>,
    val tasks: List<DailyTaskEntity>,
    val harvests: List<HarvestEntryEntity>,
    val pantry: List<PantryItemEntity>,
    val checklist: List<BuildChecklistEntity>
)

object GardenBackupHelper {

    fun buildShareSummaryText(
        settings: UserGardenSettings,
        metrics: GardenMetrics,
        isPersian: Boolean
    ): String {
        val todayJalali = JalaliDate.today().format(isPersian)
        val waterToday = if (settings.droughtMode) metrics.droughtWaterLiters else metrics.dailyWaterLiters
        return if (isPersian) {
            buildString {
                appendLine("🌱 برنامه باغچه طبقاتی برداشت ۵۰ ($todayJalali)")
                appendLine("منطقه: ${settings.climateZone.persianDisplayName} | مساحت: ${JalaliDate.toPersianDigits(settings.courtyardAreaSqm)} متر مربع")
                appendLine("تعداد ستون: ${JalaliDate.toPersianDigits(metrics.totalStacks)} (${JalaliDate.toPersianDigits(metrics.totalBoxes)} جعبه روی هم)")
                appendLine("برداشت سالانه تخمینی: ${JalaliDate.toPersianDigits(metrics.totalKgPerYear.roundToInt())} کیلوگرم")
                appendLine("• سیب‌زمینی: ${JalaliDate.toPersianDigits(metrics.potatoKgPerYear.roundToInt())} ک‌گ")
                appendLine("• پیاز: ${JalaliDate.toPersianDigits(metrics.onionKgPerYear.roundToInt())} ک‌گ")
                appendLine("• گوجه‌فرنگی: ${JalaliDate.toPersianDigits(metrics.tomatoKgPerYear.roundToInt())} ک‌گ")
                appendLine("• لوبیا خشک: ${JalaliDate.toPersianDigits(metrics.beansKgPerYear.roundToInt())} ک‌گ")
                appendLine("• کدو تنبل: ${JalaliDate.toPersianDigits(metrics.squashKgPerYear.roundToInt())} ک‌گ")
                appendLine("انرژی روزانه: ${JalaliDate.toPersianDigits(metrics.dailyKcal)} کیلوکالری")
                appendLine("نیاز آبی روزانه: ${JalaliDate.toPersianDigits(waterToday)} لیتر${if (settings.droughtMode) " (حالت کم‌آبی)" else ""}")
                appendLine("ذخیره فعلی انبار: ${JalaliDate.toPersianDigits(metrics.pantryTotalKg.roundToInt())} ک‌گ (${JalaliDate.toPersianDigits(metrics.pantryDaysForFamily)} روز جیره خانواده)")
                appendLine("هشدار گرما: ${settings.climateZone.heatAlertFa}")
            }
        } else {
            buildString {
                appendLine("Harvest50 Stacked Box Plan ($todayJalali)")
                appendLine("Region: ${settings.climateZone.displayName} | Area: ${settings.courtyardAreaSqm} m²")
                appendLine("Layout: ${metrics.totalStacks} towers (${metrics.totalBoxes} stacked boxes, ${metrics.effectiveGrowingSqm.roundToInt()} m² soil)")
                appendLine("Est. Annual Yield: ${metrics.totalKgPerYear.roundToInt()} kg/yr (${metrics.dailyKcal} kcal/day)")
                appendLine("- Potatoes: ${metrics.potatoKgPerYear.roundToInt()} kg/yr")
                appendLine("- Onions: ${metrics.onionKgPerYear.roundToInt()} kg/yr")
                appendLine("- Tomatoes: ${metrics.tomatoKgPerYear.roundToInt()} kg/yr")
                appendLine("- Dried Beans: ${metrics.beansKgPerYear.roundToInt()} kg/yr")
                appendLine("- Winter Squash: ${metrics.squashKgPerYear.roundToInt()} kg/yr")
                appendLine("Water Budget: $waterToday L/day${if (settings.droughtMode) " (Drought Survival Mode)" else ""}")
                appendLine("Pantry Reserve: ${metrics.pantryTotalKg.roundToInt()} kg (${metrics.pantryDaysForFamily} family ration days)")
                appendLine("Tip: ${settings.climateZone.heatAlert}")
            }
        }
    }

    fun exportToJson(backup: FullGardenBackup): String {
        val root = JSONObject()
        root.put("version", 2)
        root.put("exportedAt", JalaliDate.today().format(false))

        val settingsObj = JSONObject().apply {
            put("climateZone", backup.settings.climateZone.name)
            put("courtyardAreaSqm", backup.settings.courtyardAreaSqm)
            put("defaultMaxTiers", backup.settings.defaultMaxTiers)
            put("familySize", backup.settings.familySize)
            put("language", backup.settings.language.name)
            put("droughtMode", backup.settings.droughtMode)
            put("remindersEnabled", backup.settings.remindersEnabled)
            put("reminderHour", backup.settings.reminderHour)
            put("reminderMinute", backup.settings.reminderMinute)
        }
        root.put("settings", settingsObj)

        val stacksArr = JSONArray()
        backup.stacks.forEach { s ->
            stacksArr.put(
                JSONObject().apply {
                    put("code", s.code)
                    put("rowIdx", s.rowIdx)
                    put("colIdx", s.colIdx)
                    put("cropTypeName", s.cropTypeName)
                    put("tiers", s.tiers)
                    put("stageName", s.stageName)
                    put("plantedDayOffset", s.plantedDayOffset)
                    put("wateredToday", s.wateredToday)
                    put("notes", s.notes)
                }
            )
        }
        root.put("stacks", stacksArr)

        val tasksArr = JSONArray()
        backup.tasks.forEach { t ->
            tasksArr.put(
                JSONObject().apply {
                    put("title", t.title)
                    put("subtitle", t.subtitle)
                    put("categoryName", t.categoryName)
                    put("cropTypeName", t.cropTypeName ?: JSONObject.NULL)
                    put("isDone", t.isDone)
                    put("isCustom", t.isCustom)
                    put("lastUpdatedDate", t.lastUpdatedDate)
                }
            )
        }
        root.put("tasks", tasksArr)

        val harvestsArr = JSONArray()
        backup.harvests.forEach { h ->
            harvestsArr.put(
                JSONObject().apply {
                    put("cropTypeName", h.cropTypeName)
                    put("weightKg", h.weightKg.toDouble())
                    put("stackCode", h.stackCode)
                    put("dateStr", h.dateStr)
                    put("note", h.note)
                }
            )
        }
        root.put("harvests", harvestsArr)

        val pantryArr = JSONArray()
        backup.pantry.forEach { p ->
            pantryArr.put(
                JSONObject().apply {
                    put("cropTypeName", p.cropTypeName)
                    put("name", p.name)
                    put("quantityKg", p.quantityKg.toDouble())
                    put("kcalPerKg", p.kcalPerKg)
                    put("storageMethod", p.storageMethod)
                    put("shelfLifeMonths", p.shelfLifeMonths)
                    put("storedDateStr", p.storedDateStr)
                }
            )
        }
        root.put("pantry", pantryArr)

        val checkArr = JSONArray()
        backup.checklist.forEach { c ->
            checkArr.put(
                JSONObject().apply {
                    put("title", c.title)
                    put("quantityLabel", c.quantityLabel)
                    put("category", c.category)
                    put("swapTip", c.swapTip)
                    put("isCompleted", c.isCompleted)
                }
            )
        }
        root.put("checklist", checkArr)

        return root.toString(2)
    }

    fun parseFromJson(rawJson: String): FullGardenBackup? {
        return runCatching {
            val root = JSONObject(rawJson)
            val sObj = root.optJSONObject("settings")
            val zone = sObj?.optString("climateZone")?.let {
                runCatching { IranClimateZone.valueOf(it) }.getOrNull()
            } ?: IranClimateZone.CENTRAL_PLATEAU
            val lang = sObj?.optString("language")?.let {
                runCatching { AppLanguage.valueOf(it) }.getOrNull()
            } ?: AppLanguage.EN

            val settings = UserGardenSettings(
                climateZone = zone,
                courtyardAreaSqm = (sObj?.optInt("courtyardAreaSqm", 50) ?: 50).coerceIn(15, 120),
                defaultMaxTiers = (sObj?.optInt("defaultMaxTiers", 4) ?: 4).coerceIn(2, 5),
                familySize = (sObj?.optInt("familySize", 4) ?: 4).coerceIn(1, 12),
                language = lang,
                droughtMode = sObj?.optBoolean("droughtMode", false) ?: false,
                remindersEnabled = sObj?.optBoolean("remindersEnabled", false) ?: false,
                reminderHour = (sObj?.optInt("reminderHour", 6) ?: 6).coerceIn(4, 21),
                reminderMinute = (sObj?.optInt("reminderMinute", 0) ?: 0).coerceIn(0, 59)
            )

            val stacks = mutableListOf<GardenStackEntity>()
            root.optJSONArray("stacks")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    stacks.add(
                        GardenStackEntity(
                            code = o.optString("code", "A${i + 1}"),
                            rowIdx = o.optInt("rowIdx", i / 7).coerceIn(0, 3),
                            colIdx = o.optInt("colIdx", i % 7).coerceIn(0, 6),
                            cropTypeName = o.optString("cropTypeName", CropType.EMPTY.name),
                            tiers = o.optInt("tiers", 1).coerceIn(1, 5),
                            stageName = o.optString("stageName", "PLANNED"),
                            plantedDayOffset = o.optInt("plantedDayOffset", 0),
                            wateredToday = o.optBoolean("wateredToday", false),
                            notes = o.optString("notes", "")
                        )
                    )
                }
            }

            val tasks = mutableListOf<DailyTaskEntity>()
            root.optJSONArray("tasks")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val cropOpt = if (o.isNull("cropTypeName")) null else o.optString("cropTypeName")
                    tasks.add(
                        DailyTaskEntity(
                            title = o.optString("title", "Task"),
                            subtitle = o.optString("subtitle", ""),
                            categoryName = o.optString("categoryName", "WATER"),
                            cropTypeName = cropOpt,
                            isDone = o.optBoolean("isDone", false),
                            isCustom = o.optBoolean("isCustom", false),
                            lastUpdatedDate = o.optString("lastUpdatedDate", "")
                        )
                    )
                }
            }

            val harvests = mutableListOf<HarvestEntryEntity>()
            root.optJSONArray("harvests")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    harvests.add(
                        HarvestEntryEntity(
                            cropTypeName = o.optString("cropTypeName", CropType.POTATO.name),
                            weightKg = o.optDouble("weightKg", 0.0).toFloat(),
                            stackCode = o.optString("stackCode", "Garden"),
                            dateStr = o.optString("dateStr", ""),
                            note = o.optString("note", "")
                        )
                    )
                }
            }

            val pantry = mutableListOf<PantryItemEntity>()
            root.optJSONArray("pantry")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    pantry.add(
                        PantryItemEntity(
                            cropTypeName = o.optString("cropTypeName", CropType.POTATO.name),
                            name = o.optString("name", "Stored Food"),
                            quantityKg = o.optDouble("quantityKg", 0.0).toFloat(),
                            kcalPerKg = o.optInt("kcalPerKg", 400),
                            storageMethod = o.optString("storageMethod", ""),
                            shelfLifeMonths = o.optInt("shelfLifeMonths", 6),
                            storedDateStr = o.optString("storedDateStr", "")
                        )
                    )
                }
            }

            val checklist = mutableListOf<BuildChecklistEntity>()
            root.optJSONArray("checklist")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    checklist.add(
                        BuildChecklistEntity(
                            title = o.optString("title", "Item"),
                            quantityLabel = o.optString("quantityLabel", ""),
                            category = o.optString("category", "CRATES"),
                            swapTip = o.optString("swapTip", ""),
                            isCompleted = o.optBoolean("isCompleted", false)
                        )
                    )
                }
            }

            FullGardenBackup(settings, stacks, tasks, harvests, pantry, checklist)
        }.getOrNull()
    }
}
