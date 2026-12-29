package com.example.ui.i18n

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.util.JalaliDate

enum class AppLanguage(val code: String, val label: String) {
    EN("en", "EN"),
    FA("fa", "فارسی")
}

@Immutable
data class UiText(val en: String, val fa: String) {
    fun get(isPersian: Boolean): String = if (isPersian) fa else en
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.EN }

fun AppLanguage.isPersian(): Boolean = this == AppLanguage.FA

fun formatNum(value: Int, isPersian: Boolean): String =
    if (isPersian) JalaliDate.toPersianDigits(value) else value.toString()

fun formatDecimal(value: Float, isPersian: Boolean, decimals: Int = 1): String {
    val formatted = String.format("%.${decimals}f", value)
    return if (isPersian) JalaliDate.toPersianDigits(formatted) else formatted
}

object Strings {
    val appName = UiText("Harvest50", "برداشت ۵۰")
    val navHome = UiText("Home", "خانه")
    val navPlan = UiText("50m² Plan", "نقشه ۵۰ متر")
    val navGuide = UiText("Crops & Build", "کشت و ساخت")
    val navTasks = UiText("Tasks & Pantry", "کارها و انبار")
    val navTools = UiText("Tools", "ابزار")

    // Tools Screen
    val toolsTitle = UiText("Calc, Sensors & Habitat", "محاسبه‌گر، سنسور و فضا")
    val toolsSub = UiText("Exact soil volume, live phone sensors & indoor survival pods", "محاسبه دقیق خاک، سنسورهای گوشی و کشت فضایی/سرپوشیده")
    val tabCalc = UiText("Soil Calc", "محاسبه خاک")
    val tabSensors = UiText("Sensors", "سنسورها")
    val tabHabitat = UiText("Moon / Indoor", "ماه / داخلی")
    val calcBoxPreset = UiText("Box Size Preset", "ابعاد استاندارد جعبه")
    val calcExactSoil = UiText("Total Soil Volume", "حجم کل خاک مورد نیاز")
    val calcYieldEst = UiText("Potato / Onion / Tomato Yield", "تخمین برداشت سیب‌زمینی، پیاز، گوجه")
    val sensorsLight = UiText("Light Meter (Lux)", "سنجش نور (لوکس)")
    val sensorsCompass = UiText("South-Sun Compass", "قطب‌نمای نور جنوب")
    val sensorsLevel = UiText("Crate Stack Level", "تراز عمودی جعبه‌ها")
    val sensorsClimate = UiText("Device Environment Sensors", "سنسورهای محیطی گوشی")
    val habitatTitle = UiText("Closed-Loop Indoor & Space Pod", "کشت سرپوشیده و کپسول ماه/مریخ")

    // Hero
    val heroEyebrow = UiText("50 m² STACKED BOX SYSTEM • OFFLINE", "سامانه جعبه‌های طبقاتی ۵۰ متری • آفلاین")
    val heroTitle = UiText("Mass-Produce Fresh Food at Home", "تولید انبوه غذای تازه در حیاط خانه")
    val offlineBadge = UiText("Offline Resilience", "تاب‌آوری آفلاین")
    val droughtMode = UiText("Drought Survival Mode", "حالت بقا در خشکسالی")
    val droughtActiveNote = UiText(
        "Water cuts active: priority switched to Tier-1 tubers & legumes, daily budget reduced by ~38%.",
        "جیره‌بندی آب فعال است: اولویت با سیب‌زمینی و حبوبات است و مصرف آب ~۳۸٪ کاهش یافته."
    )
    val normalWaterNote = UiText(
        "Tap to prioritize critical crops and cut water use during water shortages.",
        "برای اولویت‌بندی محصولات حیاتی در زمان کم‌آبی یا قطعی آب فعال کنید."
    )

    // Metrics
    val annualYield = UiText("Annual Yield", "برداشت سالانه")
    val stackedSoil = UiText("Stacked Soil", "خاک طبقاتی")
    val foodEnergy = UiText("Food Energy", "انرژی غذایی")
    val waterNeed = UiText("Water Need", "نیاز آبی")
    val pantryReserve = UiText("Pantry Reserve", "ذخیره انبار")
    val daysOfRations = UiText("days rations", "روز ذخیره")
    val familyCoverage = UiText("Fresh Veg Coverage", "پوشش سبزیجات خانواده")
    val coreCrops = UiText("Core & Companion Crops", "محصولات اصلی و همراه")
    val coreCropsSub = UiText(
        "High-calorie potatoes, storage onions, tomatoes, beans & squash",
        "سیب‌زمینی پرکالری، پیاز ماندگار، گوجه، لوبیا و کدو تنبل"
    )
    val buildCtaTitle = UiText("Box Build, Soil & Step Checklist", "لیست ساخت جعبه‌ها و خاک")
    val buildCtaSub = UiText(
        "Check off crates, bricks, burlap, drip drum & shade net as you build.",
        "پیشرفت تهیه جعبه، آجر، گونی، بشکه آبیاری قطره‌ای و سایه‌بان را ثبت کنید."
    )
    val honestNote = UiText(
        "Realistic food planning: Adding dried beans & winter squash alongside potatoes, onions, and tomatoes dramatically lifts calories and protein. Pair with stored flour/rice/lentils for full year-round survival.",
        "برنامه‌ریزی واقعی: افزودن لوبیا خشک و کدو تنبل کنار سیب‌زمینی، پیاز و گوجه، کالری و پروتئین را به‌شدت بالا می‌برد. برای تأمین کامل سال، با آرد، برنج و عدس ذخیره شده ترکیب کنید."
    )
    val change = UiText("Change", "تغییر")
    val saveClose = UiText("Save & Close", "ذخیره و بستن")
    val householdSize = UiText("Household Size", "تعداد اعضای خانواده")
    val sharePlan = UiText("Share Plan", "اشتراک‌گذاری برنامه")
    val backupJson = UiText("Backup / Restore", "پشتیبان / بازیابی")

    // Plan
    val topDownMap = UiText("Top-Down Map", "نقشه بالا")
    val sideView = UiText("Side View", "نمای برش")
    val rotationView = UiText("Rotation", "تناوب کشت")
    val zoomMap = UiText("Zoom Map", "بزرگ‌نمایی")
    val tapToEdit = UiText("Tap any stack to edit", "برای ویرایش روی هر ستون بزنید")
    val autoOptimize = UiText("Auto-Optimize 50m²", "چیدمان بهینه ۵۰ متری")
    val daysLeft = UiText("d left", "روز مانده")
    val readyNow = UiText("READY", "آماده")
    val nextAction = UiText("Next", "بعدی")
    val spaceCalc = UiText("Space & Stacking Calculator", "محاسبه‌گر فضا و ارتفاع")
    val courtyardArea = UiText("Courtyard / Rooftop Area", "مساحت حیاط یا پشت‌بام")
    val boxesPerTower = UiText("Boxes Stacked Per Tower", "تعداد جعبه روی هم")

    // Guide
    val playbookTitle = UiText("Iran Stacked-Box Playbook", "راهنمای کامل کشت طبقاتی ایران")
    val buildSoilTab = UiText("Build Checklist", "چک‌لیست ساخت")
    val stepsTitle = UiText("Step-by-Step Stacking Method", "روش گام‌به‌گام روی هم چیدن")
    val avoidMistakes = UiText("Avoid These Yield Killers", "از این اشتباهات پرهیز کنید")
    val soilRecipeTitle = UiText("DIY High-Yield Box Soil Recipe", "فرمول خاک ارزان و پرمحصول")
    val seasonalCalendar = UiText("Iran Seasonal Calendar (Solar Hijri)", "تقویم فصلی کشت ایران (شمسی)")
    val droughtGuideTitle = UiText("Emergency Water & Drought Plan", "راهنمای اضطراری خشکسالی و کم‌آبی")

    // Tasks & Pantry
    val tasksHeader = UiText("Care, Reminders & Pantry", "کارها، یادآور و انبار")
    val tabCare = UiText("Daily Care", "کار روزانه")
    val tabPantry = UiText("Pantry Rations", "ذخیره انبار")
    val tabAlerts = UiText("Alerts & Backup", "یادآور و پشتیبان")
    val waterUsedToday = UiText("Water Used Today", "آب مصرفی امروز")
    val logHarvest = UiText("Log Harvest", "ثبت برداشت")
    val addTask = UiText("Task", "کار جدید")
    val newDay = UiText("New Day", "روز جدید")
    val addPantryItem = UiText("Add Ration", "افزودن ذخیره")
    val exportBackup = UiText("Export JSON Backup", "خروجی پشتیبان JSON")
    val importBackup = UiText("Restore JSON Backup", "بازیابی پشتیبان JSON")
    val shareNeighborText = UiText("Share Text Summary Offline", "ارسال خلاصه متنی آفلاین")
    val reminderTitle = UiText("Offline Dawn Reminders", "یادآور آفلاین سحرگاهی")
}
