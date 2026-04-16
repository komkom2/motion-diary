package com.kom2.motiondiary.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
/**
 * Typography
 *
 * アプリ全体で使用する文字スタイルの定義。
 * MaterialTheme.typography から参照される。
 */
val Typography = Typography(

    /**
     * 通常本文テキスト
     *
     * 主にメッセージ本文や説明テキストなどで使用される。
     */
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default, // デフォルトフォント
        fontWeight = FontWeight.Normal,  // 通常太さ
        fontSize = 16.sp,                // フォントサイズ
        lineHeight = 24.sp,              // 行間
        letterSpacing = 0.5.sp           // 文字間隔
    )

    /*
     * 以下はMaterialのデフォルトスタイルを上書きする場合に使用する。
     * 現在はコメントアウトされているため未使用。
     *
     * titleLarge
     * → 画面タイトルなど
     *
     * labelSmall
     * → 小さなラベル文字
     */

    /*
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),

    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
    */
)