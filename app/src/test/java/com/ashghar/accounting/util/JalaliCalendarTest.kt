package com.ashghar.accounting.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.Date
import java.util.GregorianCalendar
import java.util.TimeZone

class JalaliCalendarTest {

    private fun gregorian(year: Int, month: Int, day: Int): Date {
        val cal = GregorianCalendar(TimeZone.getTimeZone("UTC"))
        cal.clear()
        cal.set(year, month - 1, day)
        return cal.time
    }

    private fun fields(date: Date): List<Int> {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.time = date
        return listOf(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    @Test
    fun knownConversions() {
        assertEquals(JalaliCalendar.JalaliDate(1405, 10, 1), JalaliCalendar.gregorianToJalali(gregorian(2026, 12, 22)))
        assertEquals(JalaliCalendar.JalaliDate(1405, 1, 1), JalaliCalendar.gregorianToJalali(gregorian(2026, 3, 21)))
        assertEquals(JalaliCalendar.JalaliDate(1404, 1, 1), JalaliCalendar.gregorianToJalali(gregorian(2025, 3, 21)))
        assertEquals(JalaliCalendar.JalaliDate(1403, 12, 30), JalaliCalendar.gregorianToJalali(gregorian(2025, 3, 20)))
        assertEquals(JalaliCalendar.JalaliDate(1403, 1, 1), JalaliCalendar.gregorianToJalali(gregorian(2024, 3, 20)))
        assertEquals(JalaliCalendar.JalaliDate(1378, 10, 11), JalaliCalendar.gregorianToJalali(gregorian(2000, 1, 1)))
    }

    @Test
    fun reverseConversions() {
        assertEquals(listOf(2026, 12, 22), fields(JalaliCalendar.jalaliToGregorian(1405, 10, 1)))
        assertEquals(listOf(2025, 3, 20), fields(JalaliCalendar.jalaliToGregorian(1403, 12, 30)))
        assertEquals(listOf(2024, 3, 20), fields(JalaliCalendar.jalaliToGregorian(1403, 1, 1)))
    }

    @Test
    fun roundTripAcrossDecades() {
        val start = GregorianCalendar(TimeZone.getTimeZone("UTC"))
        start.clear()
        start.set(1970, 0, 1)
        val end = GregorianCalendar(TimeZone.getTimeZone("UTC"))
        end.clear()
        end.set(2100, 11, 31)
        var checked = 0
        while (start.before(end)) {
            val d = start.time
            val j = JalaliCalendar.gregorianToJalali(d)
            assertEquals("round-trip failed at $d", fields(d), fields(JalaliCalendar.jalaliToGregorian(j.year, j.month, j.day)))
            checked++
            start.add(Calendar.DAY_OF_MONTH, 97)
        }
        assertTrue(checked > 400)
    }

    @Test
    fun monthLengths() {
        assertEquals(31, JalaliCalendar.getDaysInMonth(1405, 1))
        assertEquals(30, JalaliCalendar.getDaysInMonth(1405, 7))
        assertEquals(29, JalaliCalendar.getDaysInMonth(1405, 12))
        assertEquals(30, JalaliCalendar.getDaysInMonth(1403, 12))
        assertTrue(JalaliCalendar.isLeapYear(1403))
        assertTrue(JalaliCalendar.isLeapYear(1399))
        assertFalse(JalaliCalendar.isLeapYear(1404))
        assertFalse(JalaliCalendar.isLeapYear(1405))
    }

    @Test
    fun outOfRangeMonthNeverCrashes() {
        // Regression: the old code crashed with ArrayIndexOutOfBoundsException
        // (length=12; index=17091) on startup because the conversion was broken.
        assertEquals(31, JalaliCalendar.getDaysInMonth(1879, 17092))
        assertEquals(29, JalaliCalendar.getDaysInMonth(1405, 0))
        assertEquals(31, JalaliCalendar.getDaysInMonth(1405, 13))
        assertEquals(30, JalaliCalendar.getDaysInMonth(1405, -5))
    }

    @Test
    fun monthBoundaries() {
        assertEquals(listOf(2026, 12, 22), fields(JalaliCalendar.startOfMonth(gregorian(2026, 12, 22))))
        assertEquals(listOf(2025, 3, 20), fields(JalaliCalendar.endOfMonth(gregorian(2025, 3, 5))))
        assertEquals(listOf(2026, 3, 20), fields(JalaliCalendar.endOfMonth(gregorian(2026, 3, 10))))
    }
}