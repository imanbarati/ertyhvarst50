package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.example.R

enum class CropType(
    val displayName: String,
    val persianDisplayName: String,
    val persianName: String,
    val shortCode: String,
    val kcalPerKg: Int,
    val baseYieldKgPerTierPerCycle: Float,
    val waterLitersPerTierDaily: Float,
    val recommendedTiers: Int,
    val storageMonths: String,
    val storageMonthsFa: String,
    val daysToHarvest: Int,
    val droughtPriorityTier: Int, // 1 = Water FIRST, 2 = Reduced water, 3 = Pause in severe cuts
    @DrawableRes val imageRes: Int?
) {
    POTATO(
        displayName = "Potatoes",
        persianDisplayName = "سیب‌زمینی",
        persianName = "Sib-zamini",
        shortCode = "P",
        kcalPerKg = 770,
        baseYieldKgPerTierPerCycle = 2.8f,
        waterLitersPerTierDaily = 1.6f,
        recommendedTiers = 4,
        storageMonths = "6–9 mo",
        storageMonthsFa = "۶ تا ۹ ماه",
        daysToHarvest = 95,
        droughtPriorityTier = 1,
        imageRes = R.drawable.img_potato_box_1798538892638
    ),
    ONION(
        displayName = "Onions",
        persianDisplayName = "پیاز",
        persianName = "Piaz",
        shortCode = "O",
        kcalPerKg = 400,
        baseYieldKgPerTierPerCycle = 3.8f,
        waterLitersPerTierDaily = 1.1f,
        recommendedTiers = 4,
        storageMonths = "8–10 mo",
        storageMonthsFa = "۸ تا ۱۰ ماه",
        daysToHarvest = 110,
        droughtPriorityTier = 2,
        imageRes = R.drawable.img_onion_box_1798538926286
    ),
    TOMATO(
        displayName = "Tomatoes",
        persianDisplayName = "گوجه‌فرنگی",
        persianName = "Gojeh-farangi",
        shortCode = "T",
        kcalPerKg = 180,
        baseYieldKgPerTierPerCycle = 5.4f,
        waterLitersPerTierDaily = 2.3f,
        recommendedTiers = 3,
        storageMonths = "12+ mo (paste)",
        storageMonthsFa = "+۱۲ ماه (رب)",
        daysToHarvest = 75,
        droughtPriorityTier = 3,
        imageRes = R.drawable.img_tomato_box_1798538968268
    ),
    BEANS(
        displayName = "Dried Beans",
        persianDisplayName = "لوبیا خشک",
        persianName = "Lubia",
        shortCode = "B",
        kcalPerKg = 3400,
        baseYieldKgPerTierPerCycle = 0.75f,
        waterLitersPerTierDaily = 0.9f,
        recommendedTiers = 3,
        storageMonths = "24+ mo (dry)",
        storageMonthsFa = "+۲۴ ماه (خشک)",
        daysToHarvest = 85,
        droughtPriorityTier = 1,
        imageRes = null
    ),
    SQUASH(
        displayName = "Winter Squash",
        persianDisplayName = "کدو تنبل",
        persianName = "Kadu-tanbal",
        shortCode = "S",
        kcalPerKg = 340,
        baseYieldKgPerTierPerCycle = 4.2f,
        waterLitersPerTierDaily = 1.3f,
        recommendedTiers = 2,
        storageMonths = "6–8 mo",
        storageMonthsFa = "۶ تا ۸ ماه",
        daysToHarvest = 100,
        droughtPriorityTier = 2,
        imageRes = null
    ),
    COMPOST(
        displayName = "Compost",
        persianDisplayName = "کمپوست",
        persianName = "Kood",
        shortCode = "C",
        kcalPerKg = 0,
        baseYieldKgPerTierPerCycle = 0f,
        waterLitersPerTierDaily = 0.5f,
        recommendedTiers = 2,
        storageMonths = "Ongoing",
        storageMonthsFa = "مداوم",
        daysToHarvest = 60,
        droughtPriorityTier = 3,
        imageRes = null
    ),
    EMPTY(
        displayName = "Open Slot",
        persianDisplayName = "خالی",
        persianName = "Khali",
        shortCode = "·",
        kcalPerKg = 0,
        baseYieldKgPerTierPerCycle = 0f,
        waterLitersPerTierDaily = 0f,
        recommendedTiers = 1,
        storageMonths = "—",
        storageMonthsFa = "—",
        daysToHarvest = 0,
        droughtPriorityTier = 3,
        imageRes = null
    );

    fun localizedName(isPersian: Boolean): String = if (isPersian) persianDisplayName else displayName
    fun localizedStorage(isPersian: Boolean): String = if (isPersian) storageMonthsFa else storageMonths

    fun nextRecommendedRotation(): CropType = when (this) {
        POTATO -> BEANS
        BEANS -> ONION
        ONION -> TOMATO
        TOMATO -> BEANS
        SQUASH -> POTATO
        COMPOST -> COMPOST
        EMPTY -> POTATO
    }
}

enum class IranClimateZone(
    val displayName: String,
    val persianDisplayName: String,
    val citiesExample: String,
    val citiesExampleFa: String,
    val cyclesMultiplier: Float,
    val waterMultiplier: Float,
    val shadeNetAdvice: String,
    val shadeNetAdviceFa: String,
    val onionDayLength: String,
    val plantingWindow: String,
    val plantingWindowFa: String,
    val heatAlert: String,
    val heatAlertFa: String
) {
    CENTRAL_PLATEAU(
        displayName = "Central Plateau",
        persianDisplayName = "فلات مرکزی",
        citiesExample = "Tehran, Isfahan, Yazd, Qom",
        citiesExampleFa = "تهران، اصفهان، یزد، قم",
        cyclesMultiplier = 1.65f,
        waterMultiplier = 1.25f,
        shadeNetAdvice = "Use 35–40% shade cloth from Khordad to Shahrivar (May–Sep).",
        shadeNetAdviceFa = "از خرداد تا شهریور از توری سایه‌بان ۳۵ تا ۴۰٪ استفاده کنید.",
        onionDayLength = "Intermediate-day onions (e.g., Tarom, Dorcheh).",
        plantingWindow = "Esfand–Farvardin (Mar) & Shahrivar (Sep) autumn cycle.",
        plantingWindowFa = "اسفند تا فروردین (بهاره) و شهریور (کشت پاییزه).",
        heatAlert = "Dry heat >35°C halts potato tubers & drops tomato flowers — water at dawn.",
        heatAlertFa = "گرمای بالای ۳۵ درجه غده‌زایی سیب‌زمینی را متوقف می‌کند؛ سحر آبیاری کنید."
    ),
    CASPIAN_NORTH(
        displayName = "Caspian North",
        persianDisplayName = "شمال و خزر",
        citiesExample = "Rasht, Sari, Gorgan, Anzali",
        citiesExampleFa = "رشت، ساری، گرگان، انزلی",
        cyclesMultiplier = 1.75f,
        waterMultiplier = 0.80f,
        shadeNetAdvice = "Keep 60 cm crate gaps for airflow against fungal blight.",
        shadeNetAdviceFa = "فاصله ۶۰ سانتی بین ردیف‌ها برای جلوگیری از قارچ و بلایت الزامی است.",
        onionDayLength = "Long-day to intermediate onions (elevated drainage essential).",
        plantingWindow = "Esfand–Ordibehesht (Mar–May) & late summer succession.",
        plantingWindowFa = "اسفند تا اردیبهشت و کشت دوم اواخر تابستان.",
        heatAlert = "High humidity: avoid wetting leaves and lift boxes on bricks.",
        heatAlertFa = "رطوبت بالا: برگ‌ها را خیس نکنید و جعبه‌ها را روی آجر بگذارید."
    ),
    WESTERN_MOUNTAIN(
        displayName = "Western Mountains",
        persianDisplayName = "کوهستان غرب",
        citiesExample = "Tabriz, Kermanshah, Hamedan, Sanandaj",
        citiesExampleFa = "تبریز، کرمانشاه، همدان، سنندج",
        cyclesMultiplier = 1.20f,
        waterMultiplier = 0.95f,
        shadeNetAdvice = "Light 20% shade only in peak Tir–Mordad (Jul–Aug).",
        shadeNetAdviceFa = "تنها در اوج تیر و مرداد سایه‌بان سبک ۲۰٪ نصب کنید.",
        onionDayLength = "Long-day storage onions (Azarshahr Red, golden types).",
        plantingWindow = "Farvardin–Ordibehesht (Apr–May) after last frost.",
        plantingWindowFa = "فروردین تا اردیبهشت پس از رفع سرمازدگی آخر بهار.",
        heatAlert = "Cold nights until Ordibehesht: drape clear plastic sheets over stacks.",
        heatAlertFa = "شب‌های سرد تا اردیبهشت: روی جعبه‌ها پلاستیک شفاف بکشید."
    ),
    SOUTHERN_HOT(
        displayName = "Southern Hot",
        persianDisplayName = "جنوب گرمسیر",
        citiesExample = "Shiraz, Ahvaz, Bushehr, Bandar Abbas",
        citiesExampleFa = "شیراز، اهواز، بوشهر، بندرعباس",
        cyclesMultiplier = 1.90f,
        waterMultiplier = 1.50f,
        shadeNetAdvice = "Mandatory 40–50% shade cloth + straw mulch 8 cm deep.",
        shadeNetAdviceFa = "سایه‌بان ۴۰ تا ۵۰٪ و مالچ کاه ۸ سانتی کاملاً ضروری است.",
        onionDayLength = "Short-day onions (Ramhormoz, local red/white types).",
        plantingWindow = "Mehr–Aban (Oct–Nov) prime cool season & Bahman (Feb).",
        plantingWindowFa = "مهر و آبان (فصل اصلی خنک) و بهمن‌ماه.",
        heatAlert = "Avoid midday planting Apr–Sep; harvest spring potatoes before peak heat.",
        heatAlertFa = "از کاشت میانه روز فروردین تا شهریور پرهیز کنید؛ برداشت بهاره پیش از گرما."
    );

    fun localizedName(isPersian: Boolean): String = if (isPersian) persianDisplayName else displayName
    fun localizedCities(isPersian: Boolean): String = if (isPersian) citiesExampleFa else citiesExample
    fun localizedPlanting(isPersian: Boolean): String = if (isPersian) plantingWindowFa else plantingWindow
    fun localizedAlert(isPersian: Boolean): String = if (isPersian) heatAlertFa else heatAlert
    fun localizedShade(isPersian: Boolean): String = if (isPersian) shadeNetAdviceFa else shadeNetAdvice
}

enum class GrowthStage(val label: String, val labelFa: String, val progressFraction: Float) {
    PLANNED("Planned", "برنامه‌ریزی", 0.08f),
    PLANTED("Planted", "کاشته‌شده", 0.25f),
    SPROUTING("Sprouting", "جوانه‌زده", 0.48f),
    FLOWERING("Hilling / Fruit", "خاک‌دهی/میوه", 0.75f),
    READY("Harvest Ready", "آماده برداشت", 1.0f);

    fun localizedLabel(isPersian: Boolean): String = if (isPersian) labelFa else label
}

enum class TaskCategory(val label: String, val labelFa: String) {
    WATER("Water", "آبیاری"),
    HILLING("Hilling / Soil", "خاک‌دهی"),
    PRUNING("Pruning", "هرس"),
    SHADE("Heat & Shade", "سایه‌بان"),
    HARVEST("Harvest", "برداشت");

    fun localizedLabel(isPersian: Boolean): String = if (isPersian) labelFa else label
}

@Immutable
data class GardenMetrics(
    val totalStacks: Int,
    val totalBoxes: Int,
    val effectiveGrowingSqm: Float,
    val potatoKgPerYear: Float,
    val onionKgPerYear: Float,
    val tomatoKgPerYear: Float,
    val beansKgPerYear: Float,
    val squashKgPerYear: Float,
    val totalKgPerYear: Float,
    val totalKcalPerYear: Long,
    val dailyKcal: Int,
    val dailyWaterLiters: Int,
    val droughtWaterLiters: Int,
    val cropStackCounts: Map<CropType, Int>,
    val compostStacks: Int,
    val personDaysOfFullCalories: Int,
    val vegSecurityPercentForFamily: Int,
    val pantryTotalKg: Float,
    val pantryTotalKcal: Long,
    val pantryDaysForFamily: Int
)

@Immutable
data class CropGuideStep(
    val stepNumber: Int,
    val title: String,
    val detail: String,
    val metricTip: String
)

@Immutable
data class CropGuideData(
    val cropType: CropType,
    val headline: String,
    val summary: String,
    val targetSpacing: String,
    val soilDepth: String,
    val waterRule: String,
    val storageTip: String,
    val iranVarietyNote: String,
    val steps: List<CropGuideStep>,
    val commonMistakes: List<String>
)

@Immutable
data class MaterialItem(
    val name: String,
    val quantityFor50m2: String,
    val lowCostAlternative: String
)

@Immutable
data class SoilLayer(
    val partPercent: Int,
    val ingredient: String,
    val purpose: String
)
