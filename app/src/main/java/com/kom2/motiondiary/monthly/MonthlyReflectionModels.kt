package com.kom2.motiondiary.monthly

data class MoodSummary(
    val blue: Int = 0,
    val purple: Int = 0,
    val pink: Int = 0,
    val orange: Int = 0,
    val yellow: Int = 0
) {
    fun total(): Int = blue + purple + pink + orange + yellow

    fun toPercentageLines(): List<String> {
        val total = total()
        if (total == 0) {
            return listOf(
                "blue（悲しい）: 0%",
                "purple（怒り）: 0%",
                "pink（普通）: 0%",
                "orange（ちょっと良い）: 0%",
                "yellow（すごく良い）: 0%"
            )
        }

        return listOf(
            "blue（悲しい）: ${blue * 100 / total}%",
            "purple（怒り）: ${purple * 100 / total}%",
            "pink（普通）: ${pink * 100 / total}%",
            "orange（ちょっと良い）: ${orange * 100 / total}%",
            "yellow（すごく良い）: ${yellow * 100 / total}%"
        )
    }
}

data class WeeklyTrend(
    val week: Int,
    val moodSummary: MoodSummary
)

data class MonthlyReflectionPayload(
    val month: String,
    val moodSummary: MoodSummary,
    val weeklyTrend: List<WeeklyTrend>
)

data class MonthlyReflectionRequest(
    val prompt: String,
    val payload: MonthlyReflectionPayload
)

data class MonthlyReflectionResponse(
    val comment: String
)

data class MonthlyReflectionCard(
    val title: String,
    val comment: String
)
