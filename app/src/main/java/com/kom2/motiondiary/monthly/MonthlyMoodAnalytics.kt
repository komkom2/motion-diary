package com.kom2.motiondiary.monthly

import com.kom2.motiondiary.data.local.entity.DayEmotion
import com.kom2.motiondiary.util.DateUtils.toLocalDate
import java.time.YearMonth

object MonthlyMoodAnalytics {

    fun buildPayload(
        yearMonth: YearMonth,
        emotions: List<DayEmotion>
    ): MonthlyReflectionPayload {
        val filtered = emotions.filter { emotion ->
            emotion.date.toLocalDate()?.let { date ->
                date.year == yearMonth.year && date.monthValue == yearMonth.monthValue
            } == true
        }

        val overall = filtered.toMoodSummary()
        val weekCount = ((yearMonth.lengthOfMonth() - 1) / 7) + 1
        val weekly = (1..weekCount).map { week ->
            WeeklyTrend(
                week = week,
                moodSummary = filtered
                    .filter { emotion ->
                        emotion.date.toLocalDate()?.dayOfMonth?.let { day ->
                            ((day - 1) / 7) + 1 == week
                        } == true
                    }
                    .toMoodSummary()
            )
        }

        return MonthlyReflectionPayload(
            month = "%04d-%02d".format(yearMonth.year, yearMonth.monthValue),
            moodSummary = overall,
            weeklyTrend = weekly
        )
    }

    private fun List<DayEmotion>.toMoodSummary(): MoodSummary {
        var blue = 0
        var purple = 0
        var pink = 0
        var orange = 0
        var yellow = 0

        forEach { emotion ->
            when (emotion.colorInt) {
                0 -> blue += 1
                1 -> purple += 1
                2 -> pink += 1
                3 -> orange += 1
                4 -> yellow += 1
            }
        }

        return MoodSummary(
            blue = blue,
            purple = purple,
            pink = pink,
            orange = orange,
            yellow = yellow
        )
    }
}
