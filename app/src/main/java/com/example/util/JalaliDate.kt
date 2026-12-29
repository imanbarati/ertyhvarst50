package com.example.util

import java.util.Calendar

data class JalaliDate(
    val year: Int,
    val month: Int,
    val day: Int
) {
    fun monthNameEn(): String = monthNamesEn.getOrElse(month - 1) { "" }
    fun monthNameFa(): String = monthNamesFa.getOrElse(month - 1) { "" }

    fun format(isPersian: Boolean): String = if (isPersian) {
        "${toPersianDigits(day)} ${monthNameFa()} ${toPersianDigits(year)}"
    } else {
        "$day ${monthNameEn()} $year"
    }

    fun formatShort(isPersian: Boolean): String = if (isPersian) {
        "${toPersianDigits(day)} ${monthNameFa()}"
    } else {
        "$day ${monthNameEn()}"
    }

    companion object {
        private val monthNamesEn = listOf(
            "Farvardin", "Ordibehesht", "Khordad",
            "Tir", "Mordad", "Shahrivar",
            "Mehr", "Aban", "Azar",
            "Dey", "Bahman", "Esfand"
        )
        private val monthNamesFa = listOf(
            "فروردین", "اردیبهشت", "خرداد",
            "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر",
            "دی", "بهمن", "اسفند"
        )

        private val gDaysInMonth = intArrayOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        private val jDaysInMonth = intArrayOf(31, 31, 31, 31, 31, 31, 30, 30, 30, 30, 30, 29)

        fun today(): JalaliDate {
            val cal = Calendar.getInstance()
            return fromGregorian(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        fun addDaysFromToday(days: Int): JalaliDate {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, days)
            return fromGregorian(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        // Standard accurate Gregorian -> Solar Hijri (Jalali) conversion
        fun fromGregorian(gYear: Int, gMonth: Int, gDay: Int): JalaliDate {
            val gy = gYear - 1600
            val gm = gMonth - 1
            val gd = gDay - 1

            var gDayNo = 365 * gy + (gy + 3) / 4 - (gy + 99) / 100 + (gy + 399) / 400
            for (i in 0 until gm) gDayNo += gDaysInMonth[i]
            if (gm > 1 && ((gy % 4 == 0 && gy % 100 != 0) || (gy % 400 == 0))) {
                gDayNo++
            }
            gDayNo += gd

            var jDayNo = gDayNo - 79
            val jNp = jDayNo / 12053
            jDayNo %= 12053

            var jy = 979 + 33 * jNp + 4 * (jDayNo / 1461)
            jDayNo %= 1461

            if (jDayNo >= 366) {
                jy += (jDayNo - 1) / 365
                jDayNo = (jDayNo - 1) % 365
            }

            var jm = 0
            while (jm < 11 && jDayNo >= jDaysInMonth[jm]) {
                jDayNo -= jDaysInMonth[jm]
                jm++
            }
            val jd = jDayNo + 1
            return JalaliDate(jy, jm + 1, jd)
        }

        fun toPersianDigits(value: Any): String {
            val persian = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
            return value.toString().map { ch ->
                if (ch in '0'..'9') persian[ch - '0'] else ch
            }.joinToString("")
        }
    }
}
