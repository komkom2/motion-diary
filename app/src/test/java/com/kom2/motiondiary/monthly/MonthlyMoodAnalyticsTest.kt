package com.kom2.motiondiary.monthly

import com.kom2.motiondiary.data.local.entity.DayEmotion
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth

class MonthlyMoodAnalyticsTest {

    @Test
    fun buildPayload_groupsMonthlyAndWeeklyMoodCounts() {
        val payload = MonthlyMoodAnalytics.buildPayload(
            yearMonth = YearMonth.of(2026, 4),
            emotions = listOf(
                DayEmotion(date = 20260401, colorInt = 0),
                DayEmotion(date = 20260402, colorInt = 1),
                DayEmotion(date = 20260409, colorInt = 4),
                DayEmotion(date = 20260410, colorInt = 4),
                DayEmotion(date = 20260501, colorInt = 4)
            )
        )

        assertEquals("2026-04", payload.month)
        assertEquals(1, payload.moodSummary.blue)
        assertEquals(1, payload.moodSummary.purple)
        assertEquals(2, payload.moodSummary.yellow)
        assertEquals(5, payload.weeklyTrend.size)
        assertEquals(1, payload.weeklyTrend[0].moodSummary.blue)
        assertEquals(2, payload.weeklyTrend[1].moodSummary.yellow)
    }

    @Test
    fun buildPrompt_containsCoreSections() {
        val payload = MonthlyReflectionPayload(
            month = "2026-04",
            moodSummary = MoodSummary(blue = 1, purple = 1, pink = 2, orange = 3, yellow = 3),
            weeklyTrend = listOf(
                WeeklyTrend(week = 1, moodSummary = MoodSummary(blue = 1)),
                WeeklyTrend(week = 2, moodSummary = MoodSummary(yellow = 2))
            )
        )

        val prompt = MonthlyReflectionPromptBuilder.buildPrompt(
            YearMonth.of(2026, 4),
            payload,
            "優しくて落ち着いた人",
            "ja"
        )

        assertTrue(prompt.contains("2026年4月"))
        assertTrue(prompt.contains("blue（悲しい）"))
        assertTrue(prompt.contains("Week1"))
        assertTrue(prompt.contains("この1ヶ月の振り返りコメントを作成してください"))
    }
}
