package com.kom2.motiondiary.util

import java.util.Locale

/**
 * AppLanguage
 *
 * アプリで使用する言語定義。
 *
 * code   : 言語コード（DataStoreなどに保存する値）
 * locale : AndroidのLocale（表示やフォーマットで使用）
 */
enum class AppLanguage(

    val code: String,
    val locale: Locale

) {

    // 日本語
    JA(
        "ja",
        Locale.JAPAN
    ),

    // 英語
    EN(
        "en",
        Locale.ENGLISH
    )
}

/**
 * String → AppLanguage 変換
 *
 * DataStoreなどから取得した言語コードを
 * アプリ内部の AppLanguage に変換する。
 *
 * null または不明な値の場合は
 * デフォルトで日本語を返す。
 */
fun String?.toAppLanguage(): AppLanguage =
    when (this) {

        // 英語
        AppLanguage.EN.code ->
            AppLanguage.EN

        // それ以外（null含む）は日本語
        else ->
            AppLanguage.JA
    }
