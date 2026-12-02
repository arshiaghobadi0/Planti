package com.arshiaexplains.planti.domain.date

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.floor

data class GregorianDate(val year: Int, val month: Int, val day: Int)

data class JalaliDate(val year: Int, val month: Int, val day: Int)

/**
 * Pure, API-24-compatible, timezone-safe calendar and date engine supporting
 * Gregorian (English/LTR) and Solar Hijri / Jalali (Persian/RTL) calendars.
 *
 * All stored dates use integer [epochDay] (days since 1970-01-01) to prevent
 * DST or timezone offset drift when traveling or switching locales.
 */
object PlantiCalendarEngine {

    private val persianMonths = listOf(
        "فروردین", "اردیبهشت", "خرداد",
        "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر",
        "دی", "بهمن", "اسفند"
    )

    private val englishMonths = listOf(
        "January", "February", "March",
        "April", "May", "June",
        "July", "August", "September",
        "October", "November", "December"
    )

    private val englishMonthsShort = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    // Day-of-week index from epochDay: 0=Thu, 1=Fri, 2=Sat, 3=Sun, 4=Mon, 5=Tue, 6=Wed
    // Convert to ISO-like or Calendar weekday: 0=Sat, 1=Sun, 2=Mon, 3=Tue, 4=Wed, 5=Thu, 6=Fri
    private val persianWeekdaysShort = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
    private val persianWeekdaysFull = listOf(
        "شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه"
    )

    // Sunday-first for English: 0=Sun..6=Sat
    private val englishWeekdaysShort = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    private val englishWeekdaysFull = listOf(
        "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"
    )

    /**
     * Exact civil date to epoch day (days since 1970-01-01) using Howard Hinnant's algorithm.
     */
    fun gregorianToEpochDay(year: Int, month: Int, day: Int): Long {
        val y = year.toLong() - if (month <= 2) 1L else 0L
        val era = (if (y >= 0) y else y - 399L) / 400L
        val yoe = y - era * 400L // [0, 399]
        val m = month.toLong()
        val doy = (153L * (m + if (m > 2) -3L else 9L) + 2L) / 5L + day.toLong() - 1L // [0, 365]
        val doe = yoe * 365L + yoe / 4L - yoe / 100L + doy // [0, 146096]
        return era * 146097L + doe - 719468L
    }

    /**
     * Exact epoch day to Gregorian date using Howard Hinnant's inverse algorithm.
     */
    fun epochDayToGregorian(epochDay: Long): GregorianDate {
        val z = epochDay + 719468L
        val era = (if (z >= 0) z else z - 146096L) / 146097L
        val doe = z - era * 146097L // [0, 146096]
        val yoe = (doe - doe / 1460L + doe / 36524L - doe / 146096L) / 365L // [0, 399]
        val y = yoe + era * 400L
        val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L) // [0, 365]
        val mp = (5L * doy + 2L) / 153L // [0, 11]
        val d = doy - (153L * mp + 2L) / 5L + 1L // [1, 31]
        val m = mp + if (mp < 10L) 3L else -9L // [1, 12]
        val finalYear = y + if (m <= 2L) 1L else 0L
        return GregorianDate(finalYear.toInt(), m.toInt(), d.toInt())
    }

    /**
     * Exact Gregorian to Solar Hijri (Jalali / Shamsi) conversion.
     * Verified against standard astronomical Persian calendar tables (e.g. 2024-03-20 -> 1403/01/01).
     */
    fun gregorianToJalali(gYear: Int, gMonth: Int, gDay: Int): JalaliDate {
        val gDaysInMonth = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gMonth > 2) gYear + 1 else gYear
        var days = 355666 + (365 * gYear) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) +
            ((gy2 + 399) / 400) + gDay + gDaysInMonth[gMonth - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return JalaliDate(jy, jm, jd)
    }

    /**
     * Exact Solar Hijri (Jalali / Shamsi) to Gregorian conversion.
     */
    fun jalaliToGregorian(jYear: Int, jMonth: Int, jDay: Int): GregorianDate {
        val jy = jYear + 1595
        var days = -355668 + (365 * jy) + ((jy / 33) * 8) + (((jy % 33) + 3) / 4) + jDay +
            if (jMonth < 7) (jMonth - 1) * 31 else ((jMonth - 7) * 30) + 186
        var gy = 400 * (days / 146097)
        days %= 146097
        if (days > 36524) {
            gy += 100 * (--days / 36524)
            days %= 36524
            if (days >= 365) days++
        }
        gy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            gy += (days - 1) / 365
            days = (days - 1) % 365
        }
        var gd = days + 1
        val isLeap = (gy % 4 == 0 && gy % 100 != 0) || (gy % 400 == 0)
        val salA = intArrayOf(0, 31, if (isLeap) 29 else 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        var gm = 1
        while (gm <= 12 && gd > salA[gm]) {
            gd -= salA[gm]
            gm++
        }
        return GregorianDate(gy, gm, gd)
    }

    fun epochDayToJalali(epochDay: Long): JalaliDate {
        val g = epochDayToGregorian(epochDay)
        return gregorianToJalali(g.year, g.month, g.day)
    }

    fun jalaliToEpochDay(year: Int, month: Int, day: Int): Long {
        val g = jalaliToGregorian(year, month, day)
        return gregorianToEpochDay(g.year, g.month, g.day)
    }

    fun isGregorianLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    fun isJalaliLeapYear(jYear: Int): Boolean {
        val nextStart = jalaliToEpochDay(jYear + 1, 1, 1)
        val thisStart = jalaliToEpochDay(jYear, 1, 1)
        return (nextStart - thisStart) == 366L
    }

    fun gregorianDaysInMonth(year: Int, month: Int): Int = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isGregorianLeapYear(year)) 29 else 28
        else -> 30
    }

    fun jalaliDaysInMonth(year: Int, month: Int): Int = when (month) {
        in 1..6 -> 31
        in 7..11 -> 30
        12 -> if (isJalaliLeapYear(year)) 30 else 29
        else -> 30
    }

    fun todayEpochDay(
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        return gregorianToEpochDay(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun currentMinutesOfDay(
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Int {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    fun currentHourOfDay(
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Int {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        return cal.get(Calendar.HOUR_OF_DAY)
    }

    /**
     * Converts a local [epochDay] + [minutesOfDay] to an exact epoch millisecond instant
     * in the given [timeZone].
     */
    fun toEpochMillis(
        epochDay: Long,
        minutesOfDay: Int,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val g = epochDayToGregorian(epochDay)
        val clampedMinutes = minutesOfDay.coerceIn(0, 1439)
        val cal = Calendar.getInstance(timeZone).apply {
            clear()
            set(Calendar.YEAR, g.year)
            set(Calendar.MONTH, g.month - 1)
            set(Calendar.DAY_OF_MONTH, g.day)
            set(Calendar.HOUR_OF_DAY, clampedMinutes / 60)
            set(Calendar.MINUTE, clampedMinutes % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    /**
     * Advances [epochDay] by [months] in either Jalali or Gregorian calendar, clamping
     * end-of-month dates gracefully.
     */
    fun addMonths(epochDay: Long, months: Int, useJalali: Boolean): Long {
        return if (useJalali) {
            val j = epochDayToJalali(epochDay)
            val totalMonths = (j.year * 12) + (j.month - 1) + months
            val newYear = floor(totalMonths / 12.0).toInt()
            val newMonth = ((totalMonths % 12) + 12) % 12 + 1
            val clampedDay = j.day.coerceAtMost(jalaliDaysInMonth(newYear, newMonth))
            jalaliToEpochDay(newYear, newMonth, clampedDay)
        } else {
            val g = epochDayToGregorian(epochDay)
            val totalMonths = (g.year * 12) + (g.month - 1) + months
            val newYear = floor(totalMonths / 12.0).toInt()
            val newMonth = ((totalMonths % 12) + 12) % 12 + 1
            val clampedDay = g.day.coerceAtMost(gregorianDaysInMonth(newYear, newMonth))
            gregorianToEpochDay(newYear, newMonth, clampedDay)
        }
    }

    /**
     * Returns 0=Sunday .. 6=Saturday for English calendars.
     */
    fun dayOfWeekSundayFirst(epochDay: Long): Int {
        // 1970-01-01 (epochDay=0) was Thursday (index 4 in Sun=0..Sat=6)
        return (((epochDay + 4L) % 7L) + 7L).toInt() % 7
    }

    /**
     * Returns 0=Saturday .. 6=Friday for Persian Jalali calendars.
     */
    fun dayOfWeekSaturdayFirst(epochDay: Long): Int {
        // 1970-01-01 (epochDay=0) was Thursday (index 5 in Sat=0..Fri=6)
        return (((epochDay + 5L) % 7L) + 7L).toInt() % 7
    }

    fun weekdayHeaders(isPersian: Boolean): List<String> =
        if (isPersian) persianWeekdaysShort else englishWeekdaysShort

    fun monthName(month: Int, isPersian: Boolean): String {
        val index = (month - 1).coerceIn(0, 11)
        return if (isPersian) persianMonths[index] else englishMonths[index]
    }

    fun formatMonthYear(year: Int, month: Int, isPersian: Boolean): String {
        val label = "${monthName(month, isPersian)} $year"
        return localizeDigits(label, isPersian)
    }

    fun formatFullDate(epochDay: Long, isPersian: Boolean): String {
        return if (isPersian) {
            val j = epochDayToJalali(epochDay)
            val weekday = persianWeekdaysFull[dayOfWeekSaturdayFirst(epochDay)]
            localizeDigits("$weekday، ${j.day} ${monthName(j.month, true)} ${j.year}", true)
        } else {
            val g = epochDayToGregorian(epochDay)
            val weekday = englishWeekdaysFull[dayOfWeekSundayFirst(epochDay)]
            "$weekday, ${englishMonths[g.month - 1]} ${g.day}, ${g.year}"
        }
    }

    fun formatShortDate(epochDay: Long, isPersian: Boolean): String {
        return if (isPersian) {
            val j = epochDayToJalali(epochDay)
            localizeDigits("${j.day} ${monthName(j.month, true)}", true)
        } else {
            val g = epochDayToGregorian(epochDay)
            "${englishMonthsShort[g.month - 1]} ${g.day}"
        }
    }

    fun formatCompactNumericDate(epochDay: Long, isPersian: Boolean): String {
        return if (isPersian) {
            val j = epochDayToJalali(epochDay)
            localizeDigits(
                "${j.year}/${j.month.toString().padStart(2, '0')}/${j.day.toString().padStart(2, '0')}",
                true
            )
        } else {
            val g = epochDayToGregorian(epochDay)
            "${g.year}-${g.month.toString().padStart(2, '0')}-${g.day.toString().padStart(2, '0')}"
        }
    }

    fun formatWeekdayShort(epochDay: Long, isPersian: Boolean): String {
        return if (isPersian) {
            persianWeekdaysShort[dayOfWeekSaturdayFirst(epochDay)]
        } else {
            englishWeekdaysShort[dayOfWeekSundayFirst(epochDay)]
        }
    }

    fun formatTime(minutesOfDay: Int, isPersian: Boolean): String {
        val clamped = minutesOfDay.coerceIn(0, 1439)
        val hour = clamped / 60
        val minute = clamped % 60
        val formatted = "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
        return localizeDigits(formatted, isPersian)
    }

    fun formatNumber(value: Int, isPersian: Boolean): String =
        localizeDigits(value.toString(), isPersian)

    fun formatPercent(value: Int, isPersian: Boolean): String =
        if (isPersian) localizeDigits("٪$value", true) else "$value%"

    fun localizeDigits(input: String, isPersian: Boolean): String {
        if (!isPersian) return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(('۰'.code + (ch - '0')).toChar())
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    /**
     * Returns calendar grid cells for a given year/month in either Jalali or Gregorian.
     * Leading null entries pad the first row to align with the locale's first day of week.
     */
    fun buildMonthGrid(year: Int, month: Int, isPersian: Boolean): List<Long?> {
        val firstDayEpoch = if (isPersian) {
            jalaliToEpochDay(year, month, 1)
        } else {
            gregorianToEpochDay(year, month, 1)
        }
        val daysCount = if (isPersian) {
            jalaliDaysInMonth(year, month)
        } else {
            gregorianDaysInMonth(year, month)
        }
        val leadingBlanks = if (isPersian) {
            dayOfWeekSaturdayFirst(firstDayEpoch)
        } else {
            dayOfWeekSundayFirst(firstDayEpoch)
        }
        val cells = ArrayList<Long?>(leadingBlanks + daysCount)
        repeat(leadingBlanks) { cells.add(null) }
        for (offset in 0 until daysCount) {
            cells.add(firstDayEpoch + offset)
        }
        while (cells.size % 7 != 0) {
            cells.add(null)
        }
        return cells
    }

    fun dayNumberInLocale(epochDay: Long, isPersian: Boolean): Int {
        return if (isPersian) {
            epochDayToJalali(epochDay).day
        } else {
            epochDayToGregorian(epochDay).day
        }
    }

    fun yearMonthOf(epochDay: Long, isPersian: Boolean): Pair<Int, Int> {
        return if (isPersian) {
            val j = epochDayToJalali(epochDay)
            j.year to j.month
        } else {
            val g = epochDayToGregorian(epochDay)
            g.year to g.month
        }
    }

    fun shiftMonth(year: Int, month: Int, delta: Int): Pair<Int, Int> {
        val total = (year * 12) + (month - 1) + delta
        val newYear = floor(total / 12.0).toInt()
        val newMonth = ((total % 12) + 12) % 12 + 1
        return newYear to newMonth
    }
}
