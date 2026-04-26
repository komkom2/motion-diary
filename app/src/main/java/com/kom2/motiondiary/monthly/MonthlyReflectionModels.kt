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
                "sad（悲しい）: 0%",
                "angry（怒り）: 0%",
                "normal（普通）: 0%",
                "content（まあまあ）: 0%",
                "happy（すごく良い）: 0%"
            )
        }

        return listOf(
            "sad（悲しい）: ${blue * 100 / total}%",
            "angry（怒り）: ${purple * 100 / total}%",
            "normal（普通）: ${pink * 100 / total}%",
            "content（まあまあ）: ${orange * 100 / total}%",
            "happy（すごく良い）: ${yellow * 100 / total}%"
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
