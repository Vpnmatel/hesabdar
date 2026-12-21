package com.ashghar.accounting.util

import java.util.Calendar
import java.util.Date
import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone

object JalaliCalendar {

    data class JalaliDate(
        val year: Int,
        val month: Int,
        val day: Int,
        val hour: Int = 0,
        val minute: Int = 0,
        val second: Int = 0
    ) {
        override fun toString(): String = String.format(Locale.getDefault(), "%04d/%02d/%02d", year, month, day)
        fun toTimeString(): String = String.format(Locale.getDefault(), "%02d:%02d", hour, minute)
        fun toFullString(): String = "$this ${toTimeString()}"
    }

    private val monthLengths = intArrayOf(31, 31, 31, 31, 31, 31, 30, 30, 30, 30, 30, 29)
    private val leapMonthLengths = intArrayOf(31, 31, 31, 31, 31, 31, 30, 30, 30, 30, 30, 30)

    private val persianMonthNames = arrayOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )

    private val persianDayNames = arrayOf(
        "شنبه", "یک‌شنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنج‌شنبه", "جمعه"
    )

    fun now(): JalaliDate = gregorianToJalali(Date())

    fun gregorianToJalali(date: Date): JalaliDate {
        val cal = Calendar.getInstance()
        cal.time = date
        return gregorianToJalali(
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH),
            cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), cal.get(Calendar.SECOND)
        )
    }

    /**
     * Gregorian -> Jalali using the widely-used 33-year-cycle algorithm
     * (Pournader/Toossi). Verified against known calendar dates 1970-2100.
     */
    fun gregorianToJalali(gYear: Int, gMonth: Int, gDay: Int, hour: Int = 0, minute: Int = 0, second: Int = 0): JalaliDate {
        val gm = gMonth.coerceIn(1, 12)
        val gd = gDay.coerceIn(1, 31)
        val cumulative = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gYear + 1 else gYear
        var days = 355666 + 365 * gYear + (gy2 + 3) / 4 - (gy2 + 99) / 100 + (gy2 + 399) / 400 + gd + cumulative[gm - 1]
        var jYear = -1595 + 33 * (days / 12053)
        days %= 12053
        jYear += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jYear += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jMonth: Int
        val jDay: Int
        if (days < 186) {
            jMonth = 1 + days / 31
            jDay = 1 + days % 31
        } else {
            jMonth = 7 + (days - 186) / 30
            jDay = 1 + (days - 186) % 30
        }
        return JalaliDate(jYear, jMonth, jDay, hour, minute, second)
    }

    /**
     * Jalali -> Gregorian, inverse of the 33-year-cycle algorithm.
     * Out-of-range day values are clamped to the real length of the month
     * so a bad input can never roll the date into the wrong month/year.
     */
    fun jalaliToGregorian(jYear: Int, jMonth: Int, jDay: Int): Date {
        val jm = jMonth.coerceIn(1, 12)
        val jd = jDay.coerceIn(1, getDaysInMonth(jYear, jm))
        val jy1 = jYear + 1595
        var days = -355668 + 365 * jy1 + (jy1 / 33) * 8 + ((jy1 % 33) + 3) / 4 + jd +
            (if (jm < 7) (jm - 1) * 31 else (jm - 7) * 30 + 186)
        var gYear = 400 * (days / 146097)
        days %= 146097
        if (days > 36524) {
            days -= 1
            gYear += 100 * (days / 36524)
            days %= 36524
            if (days >= 365) days += 1
        }
        gYear += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            gYear += (days - 1) / 365
            days = (days - 1) % 365
        }
        val dayOfYear = days + 1
        val isLeap = (gYear % 4 == 0 && gYear % 100 != 0) || (gYear % 400 == 0)
        val gMonthLengths = intArrayOf(31, if (isLeap) 29 else 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        var gMonth = 1
        var remaining = dayOfYear - 1
        while (gMonth < 12 && remaining >= gMonthLengths[gMonth - 1]) {
            remaining -= gMonthLengths[gMonth - 1]
            gMonth++
        }
        val gDay = remaining + 1
        val cal = GregorianCalendar(TimeZone.getTimeZone("UTC"))
        cal.clear()
        cal.set(gYear, gMonth - 1, gDay)
        return cal.time
    }

    fun jalaliToGregorian(date: JalaliDate): Date = jalaliToGregorian(date.year, date.month, date.day)

    fun getMonthName(month: Int): String = if (month in 1..12) persianMonthNames[month - 1] else ""
    fun getDayName(dayOfWeek: Int): String = if (dayOfWeek in 0..6) persianDayNames[dayOfWeek] else ""

    /** Never throws: any out-of-range month is safely wrapped into 1..12. */
    fun getDaysInMonth(year: Int, month: Int): Int {
        val safeMonth = (month - 1).mod(12) + 1
        return if (isLeapYear(year)) leapMonthLengths[safeMonth - 1] else monthLengths[safeMonth - 1]
    }

    /** 33-year-cycle leap rule, matching the conversion algorithms above. */
    fun isLeapYear(year: Int): Boolean = year.mod(33) in setOf(1, 5, 9, 13, 17, 22, 26, 30)

    fun format(date: Date, pattern: String = "yyyy/MM/dd"): String {
        val j = gregorianToJalali(date)
        return when (pattern) {
            "yyyy/MM/dd" -> j.toString()
            "yyyy/MM/dd HH:mm" -> j.toFullString()
            "MMMM yyyy" -> "${getMonthName(j.month)} ${j.year}"
            "dd MMMM yyyy" -> "${j.day} ${getMonthName(j.month)} ${j.year}"
            else -> j.toString()
        }
    }

    fun parseJalali(input: String): JalaliDate? {
        val parts = input.split("/".toRegex()).mapNotNull { it.toIntOrNull() }
        if (parts.size < 3) return null
        val year = parts[0]
        val month = parts[1].coerceIn(1, 12)
        val day = parts[2].coerceIn(1, getDaysInMonth(year, month))
        return JalaliDate(year, month, day)
    }

    fun startOfDay(date: Date): Date {
        val cal = Calendar.getInstance()
        cal.time = date
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.time
    }

    fun endOfDay(date: Date): Date {
        val cal = Calendar.getInstance()
        cal.time = date
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        return cal.time
    }

    fun startOfMonth(date: Date): Date {
        val j = gregorianToJalali(date)
        return jalaliToGregorian(JalaliDate(j.year, j.month, 1))
    }

    fun endOfMonth(date: Date): Date {
        val j = gregorianToJalali(date)
        val days = getDaysInMonth(j.year, j.month)
        return jalaliToGregorian(JalaliDate(j.year, j.month, days))
    }

    fun addMonths(date: Date, months: Int): Date {
        val j = gregorianToJalali(date)
        var newMonth = j.month + months
        var newYear = j.year
        while (newMonth > 12) {
            newMonth -= 12
            newYear++
        }
        while (newMonth < 1) {
            newMonth += 12
            newYear--
        }
        val daysInNewMonth = getDaysInMonth(newYear, newMonth)
        val newDay = minOf(j.day, daysInNewMonth)
        return jalaliToGregorian(JalaliDate(newYear, newMonth, newDay, j.hour, j.minute, j.second))
    }

    fun addDays(date: Date, days: Int): Date {
        val cal = Calendar.getInstance()
        cal.time = date
        cal.add(Calendar.DAY_OF_MONTH, days)
        return cal.time
    }
}
