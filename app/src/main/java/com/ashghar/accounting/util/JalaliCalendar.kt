package com.ashghar.accounting.util

import java.util.Calendar
import java.util.Date
import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone

object JalaliCalendar {
    private const val GREGORIAN_EPOCH = 1721425.5
    private const val JALALI_EPOCH = 1948320.5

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
        return gregorianToJalali(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH),
            cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), cal.get(Calendar.SECOND))
    }

    fun gregorianToJalali(gYear: Int, gMonth: Int, gDay: Int, hour: Int = 0, minute: Int = 0, second: Int = 0): JalaliDate {
        val julianDay = gregorianToJulianDay(gYear, gMonth, gDay)
        val jalali = julianDayToJalali(julianDay)
        return JalaliDate(jalali[0], jalali[1], jalali[2], hour, minute, second)
    }

    fun jalaliToGregorian(jYear: Int, jMonth: Int, jDay: Int): Date {
        val julianDay = jalaliToJulianDay(jYear, jMonth, jDay)
        val gregorian = julianDayToGregorian(julianDay)
        val cal = GregorianCalendar(gregorian[0], gregorian[1] - 1, gregorian[2])
        cal.timeZone = TimeZone.getTimeZone("UTC")
        return cal.time
    }

    fun jalaliToGregorian(date: JalaliDate): Date = jalaliToGregorian(date.year, date.month, date.day)

    fun getMonthName(month: Int): String = if (month in 1..12) persianMonthNames[month - 1] else ""
    fun getDayName(dayOfWeek: Int): String = if (dayOfWeek in 0..6) persianDayNames[dayOfWeek] else ""

    fun getDaysInMonth(year: Int, month: Int): Int {
        return if (isLeapYear(year)) leapMonthLengths[month - 1] else monthLengths[month - 1]
    }

    fun isLeapYear(year: Int): Boolean {
        val breaks = intArrayOf(
            -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181, 1210, 1635, 2060, 2097,
            2192, 2262, 2324, 2394, 2456, 3178
        )
        var jump = 0
        for (b in breaks) {
            if (year >= b) jump++
            else break
        }
        val leap = (year - jump) % 33
        return leap in setOf(1, 5, 9, 13, 17, 22, 26, 30)
    }

    private fun gregorianToJulianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = y / 100
        val b = 2 - a + a / 4
        return (365.25 * (y + 4716)).toInt() + (30.6001 * (m + 1)).toInt() + day + b - 1524.5
    }

    private fun julianDayToGregorian(jd: Double): IntArray {
        val jdInt = (jd + 0.5).toInt()
        val f = jd + 0.5 - jdInt
        var a = jdInt
        if (a > 2299160) {
            val alpha = ((a - 1867216.25) / 36524.25).toInt()
            a += 1 + alpha - alpha / 4
        }
        val b = a + 1524
        val c = ((b - 122.1) / 365.25).toInt()
        val d = (365.25 * c).toInt()
        val e = ((b - d) / 30.6001).toInt()
        val day = b - d - (30.6001 * e).toInt()
        val month = if (e < 14) e - 1 else e - 13
        val year = if (month > 2) c - 4716 else c - 4715
        return intArrayOf(year, month, day)
    }

    private fun jalaliToJulianDay(year: Int, month: Int, day: Int): Double {
        val epbase = year - 474
        val epyear = 474 + epbase % 2820
        var dayOfYear = day
        if (month <= 7) dayOfYear += (month - 1) * 31 else dayOfYear += 186 + (month - 7) * 30
        return dayOfYear + (epyear * 682 - 110) / 2816 + (epbase / 2820) * 1029983 + JALALI_EPOCH - 1
    }

    private fun julianDayToJalali(jd: Double): IntArray {
        val jdInt = (jd + 0.5).toInt()
        val depoch = jdInt - JALALI_EPOCH.toInt()
        val cycle = depoch / 1029983
        var cyear = depoch % 1029983
        var ycycle: Int
        if (cyear == 1029982) {
            ycycle = 2820
        } else {
            var aux1 = cyear / 366
            var aux2 = cyear % 366
            ycycle = (2134 * aux1 + 2816 * aux2 + 2815) / 1028522 + aux1 + 1
        }
        val year = ycycle + 2820 * cycle + 474
        var yday = if (ycycle == 2820) 366 else cyear - ((ycycle - 1) * 682 + 110) / 2816
        var month: Int
        var day: Int
        if (yday <= 186) {
            month = (yday - 1) / 31 + 1
            day = (yday - 1) % 31 + 1
        } else {
            yday -= 186
            month = (yday - 1) / 30 + 7
            day = (yday - 1) % 30 + 1
        }
        return intArrayOf(year, month, day)
    }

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
        val parts = input.split("/".toRegex()).map { it.toIntOrNull() }.filterNotNull().toList()
        if (parts.size >= 3) {
            return JalaliDate(parts[0], parts[1], parts[2])
        }
        return null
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
