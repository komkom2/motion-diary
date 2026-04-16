package com.kom2.motiondiary.util

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
/**
 * DateUtils
 *
 * 日付を扱うユーティリティクラス
 *
 * 主な役割
 * ・LocalDate ↔ Int(YYYYMMDD) 変換
 * ・表示用フォーマット
 * ・カレンダー用の日付生成
 */
object DateUtils {

    // 日付フォーマット（YYYYMMDD）
    private val formatter = DateTimeFormatter.ofPattern("yyyyMMdd")

    /**
     * 今日の日付を Int（YYYYMMDD）形式で取得
     */
    fun todayAsInt(): Int = LocalDate.now().toInt()

    /**
     * LocalDate → Int（YYYYMMDD）変換
     */
    fun LocalDate.toInt(): Int =
        format(formatter).toIntOrNull() ?: 0

    /**
     * Int（YYYYMMDD） → LocalDate 変換
     *
     * 不正な値の場合は null を返す
     */
    fun Int.toLocalDate(): LocalDate? {
        val s = toString()

        // 8桁でなければ不正
        if (s.length != 8) return null

        return try {
            LocalDate.parse(s, formatter)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * 日付を画面表示用フォーマットに変換
     *
     * 例: 20260308 → 3/8
     */
    fun formatForDisplay(dateInt: Int): String {
        val d = dateInt.toLocalDate() ?: return dateInt.toString()
        return "${d.monthValue}/${d.dayOfMonth}"
    }

    /**
     * 日付をフルフォーマットで表示
     *
     * 例: 20260308 → 2026-03-08
     */
    fun formatDateFull(dateInt: Int): String {
        val d = dateInt.toLocalDate() ?: return dateInt.toString()
        return d.format(DateTimeFormatter.ISO_LOCAL_DATE)
    }

    /**
     * 指定した月の日付一覧を取得
     *
     * 例: 2026年3月 → [20260301, 20260302 ...]
     *
     * カレンダー表示のために使用
     */
    fun daysInMonth(yearMonth: YearMonth): List<Int> {

        val start = yearMonth.atDay(1)
        val end = yearMonth.atEndOfMonth()

        return generateSequence(start) { it.plusDays(1) }
            .takeWhile { !it.isAfter(end) }
            .map { it.toInt() }
            .toList()
    }

    /**
     * インストール月から数ヶ月分のYearMonth一覧を取得
     *
     * カレンダーの縦スクロール表示で使用
     *
     * @param installYearMonthInt インストール年月（YYYYMM）
     * @param monthsAhead 何ヶ月先まで表示するか
     */
    fun monthsFromInstall(
        installYearMonthInt: Int,
        monthsAhead: Int = 12
    ): List<YearMonth> {

        val start =
            yearMonthIntToYearMonth(installYearMonthInt)
                ?: YearMonth.now()

        return (0..monthsAhead)
            .map { start.plusMonths(it.toLong()) }
    }

    /**
     * カレンダー表示用セル生成
     *
     * 1行7セルのカレンダーグリッドを作る
     *
     * null = 空セル（前月の余白）
     * Int = 日付（YYYYMMDD）
     */
    fun calendarCellsForMonth(yearMonth: YearMonth): List<Int?> {

        val days = daysInMonth(yearMonth)

        val firstDay = yearMonth.atDay(1)

        // 曜日オフセット（Sunday=0）
        val weekStartOffset = firstDay.dayOfWeek.value % 7

        return List(weekStartOffset) { null } +
                days.map { it }
    }

    /**
     * 指定日が今日かどうか
     */
    fun isToday(dateInt: Int): Boolean =
        dateInt == todayAsInt()

    /**
     * YearMonth → Int（YYYYMM）変換
     */
    fun YearMonth.toInt(): Int =
        (year * 100) + monthValue

    /**
     * Int（YYYYMM） → YearMonth 変換
     *
     * 不正な値の場合は null
     */
    fun yearMonthIntToYearMonth(value: Int): YearMonth? {

        val year = value / 100
        val month = value % 100

        // 年の範囲チェック
        if (year !in 1900..3000) return null

        // 月の範囲チェック
        if (month !in 1..12) return null

        return try {
            YearMonth.of(year, month)
        } catch (e: Exception) {
            null
        }
    }
}