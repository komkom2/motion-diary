package com.kom2.motiondiary.monthly

import java.time.YearMonth

object MonthlyReflectionPromptBuilder {

    fun buildPrompt(
        yearMonth: YearMonth,
        payload: MonthlyReflectionPayload
    ): String {
        val weeklyLines = payload.weeklyTrend.joinToString("\n") { trend ->
            "Week${trend.week}: ${describeTrend(trend.moodSummary)}"
        }

        return """
            あなたはユーザーの日記データを分析して、1ヶ月の振り返りコメントを作成するアシスタントです。
            
            以下のデータをもとに、自然で優しい日本語で200文字程度の振り返りコメントを作成してください。
            
            ---
            【出力条件】
            - 200文字前後
            - 優しく自然な日本語
            - ポジティブすぎず現実に寄り添う
            - 感情の傾向に必ず触れる
            - 必要なら改善傾向・悪化傾向・週ごとの違いにも言及する
            - 説教っぽくしない
            ---
            
            【月情報】
            ${yearMonth.year}年${yearMonth.monthValue}月
            
            ---
            
            【感情割合（全体）】
            ${payload.moodSummary.toPercentageLines().joinToString("\n")}
            
            ---
            
            【週ごとの傾向】
            $weeklyLines
            
            ---
            
            【タスク】
            上記を踏まえて、この1ヶ月の振り返りコメントを作成してください。
        """.trimIndent()
    }

    private fun describeTrend(summary: MoodSummary): String {
        if (summary.total() == 0) return "記録なし"

        val pairs = listOf(
            "blue" to summary.blue,
            "purple" to summary.purple,
            "pink" to summary.pink,
            "orange" to summary.orange,
            "yellow" to summary.yellow
        )
        val sorted = pairs.sortedByDescending { it.second }
        val top = sorted.filter { it.second > 0 }.take(2).joinToString("と") { it.first }

        return when {
            summary.yellow + summary.orange > summary.blue + summary.purple ->
                "${top}が目立ち、比較的安定"
            summary.blue + summary.purple > summary.yellow + summary.orange ->
                "${top}がやや多く、少し不安定"
            else ->
                "${top}を中心に大きな偏りは少なめ"
        }
    }
}
