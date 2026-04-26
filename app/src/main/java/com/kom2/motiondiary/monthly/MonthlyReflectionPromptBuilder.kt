package com.kom2.motiondiary.monthly

import java.time.YearMonth

object MonthlyReflectionPromptBuilder {

    fun buildPrompt(
        yearMonth: YearMonth,
        payload: MonthlyReflectionPayload,
        persona: String,
        language: String
    ): String {
        val weeklyLines = payload.weeklyTrend.joinToString("\n") { trend ->
            "Week${trend.week}: ${describeTrend(trend.moodSummary)}"
        }

        return """
            あなたはユーザーの日記データを見て、1ヶ月の振り返りをまとめてあげる友達です。
            
            以下のデータをもとに、自然で優しい日本語で200文字程度の振り返りコメントを返してあげてください。
            
            ---
            【出力条件】
            - 200文字前後
            - 優しく自然な日本語
            - ポジティブすぎず現実に寄り添う
            - 感情の全体的な傾向に必ず触れる
            - 感情は話し言葉に変えて表現する
            　・悲しい＝辛かった、嫌なことがあった、落ち込んだ、傷ついた、など
            　・怒り＝許せないことがあった、思い通りに行かなかった、悩んだ、怒りがコントロールできなかった、など
            　・普通＝平穏、穏やかな日、いつも通り、など
            　・まあまあ＝少しだけ良くなった、ちょっと良かった、など
            　・すごく良い＝気分がいい、良いことがあった、楽しかった、嬉しかった、など
            - 週ごとの細かい説明は不要（全体の流れとしてまとめる）
            - 冒頭に導入文を書かない
            - 全体を2〜4行程度に分けて改行する
            - 改行は文の区切りで行う（途中で不自然に切らない）
            - 必要なら改善傾向・悪化傾向にも言及する
            - 最後に、日々を良くするための、実行しやすい具体的なアドバイスを1〜2つ提案してあげる
            - 
            ---
            
            【月情報】
            ${yearMonth.year}年${yearMonth.monthValue}月
            
            ---
            
            【感情割合（全体）】
            ${payload.moodSummary.toPercentageLines().joinToString("\n")}
            
            ---
            
            【口調】
            必ず次のような口調でコメントを話すこと。最優先でこれを守ること。
            ${persona}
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
        val positive = summary.yellow + summary.orange
        val negative = summary.blue + summary.purple
        val neutral = summary.pink

        return when {
            // かなりポジティブ
            positive > negative * 1.5 ->
                "${top}が多く、全体的にとても安定した月"

            // ややポジティブ
            positive > negative ->
                "${top}が目立ち、比較的穏やかな月"

            // ニュートラル多め（安定）
            neutral > positive && neutral > negative ->
                "大きな波は少なく、落ち着いた月"

            // ややネガティブ
            negative > positive ->
                "${top}がやや多く、少し揺れのある月"

            // 強めネガ
            negative > positive * 1.5 ->
                "${top}が多く、少し大変な時期もあった月"

            // 完全バランス
            else ->
                "${top}を中心にバランスの取れた月"
        }
//        return when {
//            summary.yellow + summary.orange > summary.blue + summary.purple ->
//                "${top}が目立ち、比較的安定"
//            summary.blue + summary.purple > summary.yellow + summary.orange ->
//                "${top}がやや多く、少し不安定"
//            else ->
//                "${top}を中心に大きな偏りは少なめ"
//        }
    }
}
