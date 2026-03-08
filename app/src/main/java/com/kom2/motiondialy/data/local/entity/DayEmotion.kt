package com.kom2.motiondialy.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
/**
 * DayEmotion
 *
 * 日付ごとの感情カラーを保存するデータクラス（Room Entity）
 * 「その日の気分カラー」を1日につき1つ保存するためのテーブル。
 */
@Entity(tableName = "day_emotions")
data class DayEmotion(

    /**
     * 日付（YYYYMMDD形式）
     *
     * 例:
     * 20260308
     *
     * 1日につき1レコードなので PrimaryKey にしている
     */
    @PrimaryKey
    val date: Int,

    /**
     * 感情カラー
     *
     * AndroidのColorをInt形式で保存
     * 例:
     * Color.Blue.toArgb()
     */
    val colorInt: Int
)
