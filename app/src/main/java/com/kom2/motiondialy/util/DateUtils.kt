package com.kom2.motiondialy.util

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

object DateUtils {

    private val formatter = DateTimeFormatter.ofPattern("yyyyMMdd")

    fun todayAsInt(): Int = LocalDate.now().toInt()

    fun LocalDate.toInt(): Int = format(formatter).toIntOrNull() ?: 0

    fun Int.toLocalDate(): LocalDate? {
        val s = toString()
        if (s.length != 8) return null
        return try {
            LocalDate.parse(s, formatter)
        } catch (e: Exception) {
            null
        }
    }

    fun formatForDisplay(dateInt: Int): String {
        val d = dateInt.toLocalDate() ?: return dateInt.toString()
        return "${d.monthValue}/${d.dayOfMonth}"
    }

    fun formatDateFull(dateInt: Int): String {
        val d = dateInt.toLocalDate() ?: return dateInt.toString()
        return d.format(DateTimeFormatter.ISO_LOCAL_DATE)
    }

    /** All days in a month as Int (YYYYMMDD), for calendar grid */
    fun daysInMonth(yearMonth: YearMonth): List<Int> {
        val start = yearMonth.atDay(1)
        val end = yearMonth.atEndOfMonth()
        return generateSequence(start) { it.plusDays(1) }
            .takeWhile { !it.isAfter(end) }
            .map { it.toInt() }
            .toList()
    }

    /** Get several months for vertical calendar (e.g. past 12 months + future 2) */
    fun monthsFromInstall(installYearMonthInt: Int, monthsAhead: Int = 12): List<YearMonth> {
        val start = yearMonthIntToYearMonth(installYearMonthInt) ?: YearMonth.now()
        return (0..monthsAhead).map { start.plusMonths(it.toLong()) }
    }

    /** Calendar row: 7 cells per row. Null = empty cell (padding). Int = date YYYYMMDD. */
    fun calendarCellsForMonth(yearMonth: YearMonth): List<Int?> {
        val days = daysInMonth(yearMonth)
        val firstDay = yearMonth.atDay(1)
        val weekStartOffset = firstDay.dayOfWeek.value % 7 // Sunday=0, Monday=1, ...
        return List(weekStartOffset) { null } + days.map { it }
    }

    fun isToday(dateInt: Int): Boolean = dateInt == todayAsInt()

    fun YearMonth.toInt(): Int = (year * 100) + monthValue

    fun yearMonthIntToYearMonth(value: Int): YearMonth? {
        val year = value / 100
        val month = value % 100
        if (year !in 1900..3000) return null
        if (month !in 1..12) return null
        return try {
            YearMonth.of(year, month)
        } catch (e: Exception) {
            null
        }
    }
}
